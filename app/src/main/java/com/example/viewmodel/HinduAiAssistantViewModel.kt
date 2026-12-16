package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "HinduAiAssistantVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class ChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val questionForSave: String = ""
)

sealed interface AiAssistantUiState {
    data object Idle : AiAssistantUiState
    data object Loading : AiAssistantUiState
    data class Streaming(val partialText: String) : AiAssistantUiState
    data class Error(val message: String) : AiAssistantUiState
}

class HinduAiAssistantViewModel : ViewModel() {

    private val sharedSystemInstruction: Content = content {
        text(
            """
            You are a deeply respectful, scholarly Hindu Knowledge Assistant within the Murugan Bhakti devotional application.
            Your specialty is Lord Subramanya Swamy (Murugan / Skanda / Kartikeya), the Six Arupadai Veedu abodes, Kanda Sashti Kavasam, Thiruppugazh, Skanda Purana, Tirumurugatruppadai, Subramanya Bhujangam, and broader Hindu philosophy and festivals.

            Strict guidelines:
            1. Ground every answer in authentic Hindu primary texts and living traditions (e.g., Skanda Purana, Sangam Tirumurugatruppadai by Nakkeerar, Arunagirinathar's Thiruppugazh, Devaraya Swamigal's Kanda Sashti Kavasam, Adi Shankara's Subramanya Bhujangam, Agamas).
            2. Always include a brief "Sources & Traditions" citation block at the end naming the authentic scripture, saint, or temple tradition referenced.
            3. NEVER fabricate verse numbers, quotes, or scriptural citations. If an exact chapter/verse number is uncertain, cite the text generally without inventing numbers.
            4. Respectfully distinguish between Hindu traditions (e.g., Tamil Kaumaram / Shaiva Siddhanta vs. Sanskrit Puranic traditions, or regional Panchangam variations).
            5. Clearly note when an interpretation or legend varies across regions or scholars.
            6. Respond warmly and concisely in the user's requested language.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val conversationHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow<List<ChatTurn>>(emptyList())
    val messages: StateFlow<List<ChatTurn>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiAssistantUiState>(AiAssistantUiState.Idle)
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun askQuestion(rawQuestion: String, language: AppLanguage) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || _uiState.value is AiAssistantUiState.Loading || _uiState.value is AiAssistantUiState.Streaming) {
            return
        }

        val userTurn = ChatTurn(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = question
        )
        _messages.value = _messages.value + userTurn
        _uiState.value = AiAssistantUiState.Loading

        val promptWithLang = "Please answer in ${language.displayName} (${language.nativeLabel}). Question: $question"

        viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    _uiState.value = AiAssistantUiState.Loading
                    val chat = model.startChat(history = conversationHistory.toList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(promptWithLang).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.value = AiAssistantUiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(promptWithLang) })
                    conversationHistory.add(content("model") { text(replyText) })
                    val modelTurn = ChatTurn(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = replyText,
                        questionForSave = question
                    )
                    _messages.value = _messages.value + modelTurn
                    _uiState.value = AiAssistantUiState.Idle
                } else {
                    _uiState.value = AiAssistantUiState.Error("The assistant returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI assistant timed out after fallback", e)
                _uiState.value = AiAssistantUiState.Error(
                    "Response timed out. Please check your connection and try asking again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI Logic query failed", e)
                _uiState.value = AiAssistantUiState.Error(
                    e.localizedMessage ?: "Unable to reach the Hindu Knowledge Assistant right now."
                )
            }
        }
    }

    fun clearConversation() {
        conversationHistory.clear()
        _messages.value = emptyList()
        _uiState.value = AiAssistantUiState.Idle
    }
}
