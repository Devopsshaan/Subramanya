package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminContentType
import com.example.data.AppLanguage
import com.example.data.HinduKnowledgeCorpus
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

enum class AiStudyMode(val label: String, val hint: String) {
    ASK("Ask", "Ask about Murugan, Gita, Puranas, temples, or dharma..."),
    EXPLAIN_VERSE("Explain Verse", "Paste a Tamil/Sanskrit verse or hymn line to explain..."),
    LEARNING_PLAN("Study Plan", "Topic for a 7-day devotional study plan (e.g., Skanda Purana)..."),
    QUIZ("Quiz Me", "Topic for a 3-question respectful scripture quiz..."),
    SUMMARIZE("Summarize", "Scripture, festival, or saint life to summarize...")
}

enum class AiModelPreference(val label: String, val modelId: String, val level: ThinkingLevel) {
    DEEP_PRO("Scholarly (Pro)", "gemini-4-hydrogen", ThinkingLevel.LOW),
    FAST_FLASH("Swift (Flash)", "gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
}

data class ChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val questionForSave: String = "",
    val modeLabel: String = AiStudyMode.ASK.label,
    val retrievedSources: List<String> = emptyList()
)

data class AdminAiDraft(
    val title: String,
    val subtitle: String,
    val description: String,
    val category: String
)

sealed interface AiAssistantUiState {
    data object Idle : AiAssistantUiState
    data object Loading : AiAssistantUiState
    data class Streaming(val partialText: String) : AiAssistantUiState
    data class Error(val message: String) : AiAssistantUiState
}

sealed interface AdminDraftUiState {
    data object Idle : AdminDraftUiState
    data object Loading : AdminDraftUiState
    data class Ready(val draft: AdminAiDraft) : AdminDraftUiState
    data class Error(val message: String) : AdminDraftUiState
}

class HinduAiAssistantViewModel : ViewModel() {

    private val sharedSystemInstruction: Content = content {
        text(
            """
            You are a deeply respectful, scholarly Hindu Knowledge Assistant within the Murugan Bhakti 3.0 devotional application.
            Your domain covers Lord Subramanya Swamy (Murugan / Skanda / Kartikeya), the Six Arupadai Veedu, Kanda Sashti Kavasam, Thiruppugazh, Subramanya Bhujangam, Tirumurugatruppadai, Skanda Purana, Bhagavad Gita, Ramayana, Mahabharata, Shiva Purana, Bhagavata Purana, and Hindu festivals.

            Mandatory citation & scholarly honesty rules:
            1. Ground answers in the VERIFIED HINDU KNOWLEDGE CONTEXT provided in the prompt as well as authentic primary Hindu texts.
            2. Structure explanations clearly into short sections when appropriate:
               - Primary Scripture & Meaning
               - Traditional Commentary
               - Contemporary Reflection
               - Sources & Traditions (always include at the end)
            3. NEVER fabricate verse numbers, chapter numbers, or Sanskrit/Tamil quotes. If an exact verse number is uncertain, cite the text by name generally without inventing numbers.
            4. Respectfully distinguish between regional or philosophical traditions (e.g., Tamil Kaumaram / Shaiva Siddhanta vs. Sanskrit Puranic or Vedantic readings).
            5. Respond warmly, clearly, and concisely in the user's requested language.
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

    private val proModel by lazy {
        createModel(
            modelName = AiModelPreference.DEEP_PRO.modelId,
            level = AiModelPreference.DEEP_PRO.level
        )
    }

    private val flashModel by lazy {
        createModel(
            modelName = AiModelPreference.FAST_FLASH.modelId,
            level = AiModelPreference.FAST_FLASH.level
        )
    }

    private val conversationHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow<List<ChatTurn>>(emptyList())
    val messages: StateFlow<List<ChatTurn>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiAssistantUiState>(AiAssistantUiState.Idle)
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private val _studyMode = MutableStateFlow(AiStudyMode.ASK)
    val studyMode: StateFlow<AiStudyMode> = _studyMode.asStateFlow()

    private val _modelPreference = MutableStateFlow(AiModelPreference.DEEP_PRO)
    val modelPreference: StateFlow<AiModelPreference> = _modelPreference.asStateFlow()

    private val _adminDraftState = MutableStateFlow<AdminDraftUiState>(AdminDraftUiState.Idle)
    val adminDraftState: StateFlow<AdminDraftUiState> = _adminDraftState.asStateFlow()

    fun selectStudyMode(mode: AiStudyMode) {
        _studyMode.value = mode
    }

    fun selectModelPreference(pref: AiModelPreference) {
        _modelPreference.value = pref
    }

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
        val preferred = _modelPreference.value
        val firstModel = if (preferred == AiModelPreference.DEEP_PRO) proModel else flashModel
        val backupModel = if (preferred == AiModelPreference.DEEP_PRO) flashModel else proModel

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(firstModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model (${preferred.modelId}) timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(backupModel) }
    }

    fun askQuestion(rawQuestion: String, language: AppLanguage) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || _uiState.value is AiAssistantUiState.Loading || _uiState.value is AiAssistantUiState.Streaming) {
            return
        }

        val mode = _studyMode.value
        val passages = HinduKnowledgeCorpus.retrieveRelevantPassages(question, maxResults = 3)
        val groundingContext = HinduKnowledgeCorpus.formatGroundingBlock(passages)
        val sourceLabels = passages.map { it.scripture }.distinct()

        val modeDirective = when (mode) {
            AiStudyMode.ASK -> "Answer the devotee's question thoroughly and respectfully."
            AiStudyMode.EXPLAIN_VERSE -> "Provide a clear word-by-word and philosophical explanation of this verse/passage, separating literal translation from traditional commentary."
            AiStudyMode.LEARNING_PLAN -> "Create a practical 7-day devotional study plan with daily 10-minute readings, reflection prompts, and authentic scriptural focus."
            AiStudyMode.QUIZ -> "Create a respectful 3-question learning quiz with multiple-choice options and include an answer key with brief scriptural explanations at the bottom."
            AiStudyMode.SUMMARIZE -> "Provide a crisp, structured summary highlighting historical context, key spiritual teachings, and living practice."
        }

        val userTurn = ChatTurn(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = question,
            modeLabel = mode.label
        )
        _messages.value = _messages.value + userTurn
        _uiState.value = AiAssistantUiState.Loading

        val composedPrompt = buildString {
            appendLine(groundingContext)
            appendLine("Requested Language: ${language.displayName} (${language.nativeLabel})")
            appendLine("Study Mode: ${mode.label} — $modeDirective")
            appendLine("Devotee Input: $question")
        }

        viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    _uiState.value = AiAssistantUiState.Loading
                    val chat = model.startChat(history = conversationHistory.toList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(composedPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.value = AiAssistantUiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text("[${mode.label}] $question") })
                    conversationHistory.add(content("model") { text(replyText) })
                    val modelTurn = ChatTurn(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = replyText,
                        questionForSave = "[${mode.label}] $question",
                        modeLabel = mode.label,
                        retrievedSources = sourceLabels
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

    /**
     * Admin Studio AI Content Drafter — produces an editorial draft that MUST be reviewed
     * and approved by a human administrator before becoming PUBLIC.
     */
    fun draftAdminContent(
        contentType: AdminContentType,
        topic: String,
        language: AppLanguage
    ) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty() || _adminDraftState.value is AdminDraftUiState.Loading) return

        _adminDraftState.value = AdminDraftUiState.Loading
        val grounding = HinduKnowledgeCorpus.formatGroundingBlock(
            HinduKnowledgeCorpus.retrieveRelevantPassages(cleanTopic, maxResults = 2)
        )

        val prompt = buildString {
            appendLine(grounding)
            appendLine("Draft a respectful, historically accurate Murugan Bhakti editorial catalog entry for human admin review.")
            appendLine("Content Type: ${contentType.label}")
            appendLine("Topic: $cleanTopic")
            appendLine("Language: ${language.displayName}")
            appendLine("NEVER invent URLs, dates, or verse numbers.")
            appendLine("Return EXACTLY 4 labeled lines:")
            appendLine("TITLE: <concise title under 80 chars>")
            appendLine("SUBTITLE: <location, schedule, or short subtitle under 120 chars>")
            appendLine("CATEGORY: <short category under 40 chars>")
            appendLine("DESCRIPTION: <2-3 respectful, grounded sentences under 450 chars>")
        }

        viewModelScope.launch {
            try {
                val raw = runWithFallback { model ->
                    model.generateContent(prompt).text.orEmpty()
                }
                if (raw.isBlank()) {
                    _adminDraftState.value = AdminDraftUiState.Error("Empty AI draft response. Please try again.")
                    return@launch
                }
                val lines = raw.lines()
                fun extract(prefix: String, fallback: String): String =
                    lines.firstOrNull { it.trim().startsWith(prefix, ignoreCase = true) }
                        ?.substringAfter(":")
                        ?.trim()
                        ?.ifBlank { fallback }
                        ?: fallback

                val draft = AdminAiDraft(
                    title = extract("TITLE", cleanTopic).take(120),
                    subtitle = extract("SUBTITLE", "${contentType.label} · Pending Admin Verification").take(200),
                    category = extract("CATEGORY", contentType.label).take(55),
                    description = extract("DESCRIPTION", raw.take(450)).take(900)
                )
                _adminDraftState.value = AdminDraftUiState.Ready(draft)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Admin AI draft failed", e)
                _adminDraftState.value = AdminDraftUiState.Error(
                    e.localizedMessage ?: "Unable to draft content right now."
                )
            }
        }
    }

    fun clearAdminDraftState() {
        _adminDraftState.value = AdminDraftUiState.Idle
    }

    fun clearConversation() {
        conversationHistory.clear()
        _messages.value = emptyList()
        _uiState.value = AiAssistantUiState.Idle
    }
}
