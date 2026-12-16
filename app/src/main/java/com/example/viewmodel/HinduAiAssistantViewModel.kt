package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminContentType
import com.example.data.AiKnowledgeSource
import com.example.data.AppLanguage
import com.example.data.HinduKnowledgeCorpus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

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

/**
 * Configurable Gemini model registry — keeps model IDs and ThinkingLevels centralized
 * so future Gemini generations can be adopted without rewriting UI or domain logic.
 */
data class AiModelConfig(
    val id: String,
    val label: String,
    val modelId: String,
    val thinkingLevel: ThinkingLevel,
    val estimatedMicrosUsdPer1kTokens: Long,
    val description: String
)

object AiModelRegistry {
    /**
     * Officially supported Firebase AI Logic models for Firebase BoM 35.1.0+.
     * Deprecated Gemini 1.x/2.x IDs are explicitly excluded.
     */
    val SCHOLARLY_PRO = AiModelConfig(
        id = "pro",
        label = "Scholarly Pro",
        modelId = "gemini-4-hydrogen",
        thinkingLevel = ThinkingLevel.LOW,
        estimatedMicrosUsdPer1kTokens = 650L,
        description = "Firebase AI Logic flagship (gemini-4-hydrogen · ThinkingLevel.LOW)"
    )
    val BALANCED_FLASH = AiModelConfig(
        id = "flash",
        label = "Balanced Flash",
        modelId = "gemini-3.8-flash",
        thinkingLevel = ThinkingLevel.LOW,
        estimatedMicrosUsdPer1kTokens = 350L,
        description = "Fast multilingual scripture & studio drafting (gemini-3.8-flash · LOW)"
    )
    val SWIFT_LITE = AiModelConfig(
        id = "lite",
        label = "Swift Lite",
        modelId = "gemini-3.5-flash-lite",
        thinkingLevel = ThinkingLevel.MINIMAL,
        estimatedMicrosUsdPer1kTokens = 120L,
        description = "Ultra-low-latency & automatic failover (gemini-3.5-flash-lite · MINIMAL)"
    )

    val allModels: List<AiModelConfig> = listOf(SCHOLARLY_PRO, BALANCED_FLASH, SWIFT_LITE)

    val supportedModelIds: Set<String> = allModels.map { it.modelId }.toSet()

    fun isOfficiallySupported(modelId: String): Boolean = modelId in supportedModelIds

    fun findByModelId(modelId: String): AiModelConfig =
        allModels.firstOrNull { it.modelId == modelId } ?: SCHOLARLY_PRO
}

/**
 * Session + cloud-persisted token and cost estimator preventing accidental quota spikes.
 */
data class AiUsageStats(
    val queriesUsed: Int = 0,
    val maxSessionQueries: Int = 40,
    val estimatedTokens: Int = 0,
    val estimatedCostMicrosUsd: Long = 0L,
    val cacheHits: Int = 0,
    val activeModelLabel: String = AiModelRegistry.SCHOLARLY_PRO.label,
    val activeModelId: String = AiModelRegistry.SCHOLARLY_PRO.modelId,
    val rateLimitNotice: String? = null
) {
    val estimatedCostDisplay: String
        get() = String.format("$%.4f", estimatedCostMicrosUsd / 1_000_000.0)
}

class AiUsageTracker(
    private val maxPerMinute: Int = 6,
    private val maxPerSession: Int = 40,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val requestTimestamps = mutableListOf<Long>()
    private var totalQueries = 0
    private var totalEstimatedTokens = 0
    private var totalEstimatedCostMicrosUsd = 0L
    private var totalCacheHits = 0

    fun recordCacheHit() {
        totalCacheHits += 1
    }

    fun checkAndRecordRequest(promptChars: Int, modelConfig: AiModelConfig = AiModelRegistry.SCHOLARLY_PRO): String? {
        val now = clockMs()
        requestTimestamps.removeAll { now - it > 60_000L }
        if (totalQueries >= maxPerSession) {
            return "Session AI limit ($maxPerSession queries) reached. Start a new session or browse offline Scripture Academy."
        }
        if (requestTimestamps.size >= maxPerMinute) {
            return "Gentle rate limit: maximum $maxPerMinute AI requests per minute. Please wait a few seconds before asking again."
        }
        requestTimestamps.add(now)
        totalQueries += 1
        val estPromptTokens = (promptChars / 4).coerceAtLeast(12)
        totalEstimatedTokens += estPromptTokens
        totalEstimatedCostMicrosUsd += ((estPromptTokens * modelConfig.estimatedMicrosUsdPer1kTokens) / 1000L).coerceAtLeast(1L)
        return null
    }

    fun recordResponseChars(responseChars: Int, modelConfig: AiModelConfig = AiModelRegistry.SCHOLARLY_PRO): Pair<Int, Long> {
        val estTokens = (responseChars / 4).coerceAtLeast(1)
        val estCostMicros = ((estTokens * modelConfig.estimatedMicrosUsdPer1kTokens) / 1000L).coerceAtLeast(1L)
        totalEstimatedTokens += estTokens
        totalEstimatedCostMicrosUsd += estCostMicros
        return estTokens to estCostMicros
    }

    fun snapshot(activeModel: AiModelConfig, notice: String? = null): AiUsageStats = AiUsageStats(
        queriesUsed = totalQueries,
        maxSessionQueries = maxPerSession,
        estimatedTokens = totalEstimatedTokens,
        estimatedCostMicrosUsd = totalEstimatedCostMicrosUsd,
        cacheHits = totalCacheHits,
        activeModelLabel = activeModel.label,
        activeModelId = activeModel.modelId,
        rateLimitNotice = notice
    )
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
    val category: String,
    val videoScript: String = "",
    val storyboardScenes: List<String> = emptyList(),
    val subtitleLines: List<String> = emptyList(),
    val quizQuestion: String = "",
    val narrationScript: String = "",
    val disclosureNote: String = "AI-generated editorial draft — mandatory human administrator verification before publishing."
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

    private data class CachedAiReply(
        val replyText: String,
        val retrievedSources: List<String>
    )

    private val usageTracker = AiUsageTracker()
    private val modelCache = mutableMapOf<String, GenerativeModel>()
    private val studioModelCache = mutableMapOf<String, GenerativeModel>()
    private val responseLruCache = object : LinkedHashMap<String, CachedAiReply>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedAiReply>?): Boolean = size > 25
    }

    private val sharedSystemInstruction: Content = content {
        text(
            """
            You are a deeply respectful, scholarly Hindu Knowledge Assistant within the Murugan Bhakti 4.2 devotional application.
            Your domain covers Lord Subramanya Swamy (Murugan / Skanda / Kartikeya), the Six Arupadai Veedu, Kanda Sashti Kavasam, Thiruppugazh, Subramanya Bhujangam, Tirumurugatruppadai, Skanda Purana, Shiva Purana, Bhagavata Purana, Bhagavad Gita, Ramayana, Mahabharata, Agamic worship, and Hindu festivals.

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

    private val studioJsonSchema: Schema = Schema.obj(
        mapOf(
            "title" to Schema.string("Concise respectful title under 80 characters"),
            "subtitle" to Schema.string("Location, schedule, or subtitle under 120 characters"),
            "category" to Schema.string("Short devotional category under 40 characters"),
            "description" to Schema.string("2-3 respectful grounded sentences under 450 characters"),
            "videoScript" to Schema.string("Short devotional narration or cinema script (4-6 sentences)"),
            "storyboardScenes" to Schema.array(Schema.string("Visual scene description for devotional storytelling")),
            "subtitleLines" to Schema.array(Schema.string("Clean caption line for subtitles")),
            "quizQuestion" to Schema.string("One respectful learning question with answer"),
            "narrationScript" to Schema.string("Calm spoken audio narration cue")
        )
    )

    private fun getModel(config: AiModelConfig): GenerativeModel =
        modelCache.getOrPut(config.id) {
            Firebase.ai.generativeModel(
                modelName = config.modelId,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = config.thinkingLevel
                    }
                },
                systemInstruction = sharedSystemInstruction
            )
        }

    private fun getStudioStructuredModel(config: AiModelConfig): GenerativeModel =
        studioModelCache.getOrPut(config.id) {
            Firebase.ai.generativeModel(
                modelName = config.modelId,
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = studioJsonSchema
                    maxOutputTokens = 4096
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = config.thinkingLevel
                    }
                },
                systemInstruction = sharedSystemInstruction
            )
        }

    private val conversationHistory = mutableListOf<Content>()
    private var dynamicKnowledgeSources: List<AiKnowledgeSource> = emptyList()
    private var cloudUsageRecorder: ((modelId: String, tokens: Long, costMicrosUsd: Long) -> Unit)? = null

    private val _messages = MutableStateFlow<List<ChatTurn>>(emptyList())
    val messages: StateFlow<List<ChatTurn>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiAssistantUiState>(AiAssistantUiState.Idle)
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private val _studyMode = MutableStateFlow(AiStudyMode.ASK)
    val studyMode: StateFlow<AiStudyMode> = _studyMode.asStateFlow()

    private val _selectedModel = MutableStateFlow(AiModelRegistry.SCHOLARLY_PRO)
    val selectedModel: StateFlow<AiModelConfig> = _selectedModel.asStateFlow()

    private val _usageStats = MutableStateFlow(usageTracker.snapshot(AiModelRegistry.SCHOLARLY_PRO))
    val usageStats: StateFlow<AiUsageStats> = _usageStats.asStateFlow()

    private val _adminDraftState = MutableStateFlow<AdminDraftUiState>(AdminDraftUiState.Idle)
    val adminDraftState: StateFlow<AdminDraftUiState> = _adminDraftState.asStateFlow()

    private val _voiceAutoSpeak = MutableStateFlow(false)
    val voiceAutoSpeak: StateFlow<Boolean> = _voiceAutoSpeak.asStateFlow()

    fun toggleVoiceAutoSpeak() {
        _voiceAutoSpeak.value = !_voiceAutoSpeak.value
    }

    internal fun buildResponseCacheKey(
        mode: AiStudyMode,
        language: AppLanguage,
        modelId: String,
        question: String
    ): String {
        val norm = question.trim().lowercase().replace(Regex("\\s+"), " ")
        return "${mode.name}|${language.name}|$modelId|$norm"
    }

    fun setCloudUsageRecorder(recorder: ((modelId: String, tokens: Long, costMicrosUsd: Long) -> Unit)?) {
        cloudUsageRecorder = recorder
    }

    fun updateDynamicKnowledgeSources(sources: List<AiKnowledgeSource>) {
        dynamicKnowledgeSources = sources
    }

    fun selectStudyMode(mode: AiStudyMode) {
        _studyMode.value = mode
    }

    fun selectModelConfig(config: AiModelConfig) {
        val safeConfig = if (AiModelRegistry.isOfficiallySupported(config.modelId)) config else AiModelRegistry.SCHOLARLY_PRO
        _selectedModel.value = safeConfig
        _usageStats.value = usageTracker.snapshot(safeConfig, _usageStats.value.rateLimitNotice)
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

    private suspend fun <T> runWithFallback(
        useStructuredJson: Boolean = false,
        block: suspend (GenerativeModel) -> T
    ): T {
        val primaryCfg = _selectedModel.value
        val fallbackCfg = if (primaryCfg.id == AiModelRegistry.SWIFT_LITE.id) {
            AiModelRegistry.BALANCED_FLASH
        } else {
            AiModelRegistry.SWIFT_LITE
        }
        val firstModel = if (useStructuredJson) getStudioStructuredModel(primaryCfg) else getModel(primaryCfg)
        val backupModel = if (useStructuredJson) getStudioStructuredModel(fallbackCfg) else getModel(fallbackCfg)

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(firstModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model (${primaryCfg.modelId}) timed out; falling back to ${fallbackCfg.modelId}", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model (${primaryCfg.modelId}) hit transient error; falling back to ${fallbackCfg.modelId}", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(backupModel) }
    }

    fun askQuestion(rawQuestion: String, language: AppLanguage) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || _uiState.value is AiAssistantUiState.Loading || _uiState.value is AiAssistantUiState.Streaming) {
            return
        }

        val activeModel = _selectedModel.value
        val mode = _studyMode.value
        val cacheKey = buildResponseCacheKey(mode, language, activeModel.modelId, question)
        val cached = responseLruCache[cacheKey]
        if (cached != null) {
            usageTracker.recordCacheHit()
            _usageStats.value = usageTracker.snapshot(activeModel, null)
            val nowMs = System.currentTimeMillis()
            val userTurn = ChatTurn(
                id = "u_$nowMs",
                isUser = true,
                text = question,
                modeLabel = mode.label
            )
            val modelTurn = ChatTurn(
                id = "m_${nowMs + 1}",
                isUser = false,
                text = cached.replyText,
                questionForSave = "[${mode.label}] $question",
                modeLabel = "${mode.label} · Cached",
                retrievedSources = cached.retrievedSources
            )
            _messages.value = _messages.value + userTurn + modelTurn
            _uiState.value = AiAssistantUiState.Idle
            return
        }

        val limitError = usageTracker.checkAndRecordRequest(question.length, activeModel)
        if (limitError != null) {
            _usageStats.value = usageTracker.snapshot(activeModel, limitError)
            _uiState.value = AiAssistantUiState.Error(limitError)
            return
        }
        _usageStats.value = usageTracker.snapshot(activeModel, null)

        val passages = HinduKnowledgeCorpus.retrieveRelevantPassages(
            query = question,
            extraSources = dynamicKnowledgeSources,
            maxResults = 3
        )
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
                val replyText = runWithFallback(useStructuredJson = false) { model ->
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
                    responseLruCache[cacheKey] = CachedAiReply(replyText, sourceLabels)
                    val (respTokens, respCostMicros) = usageTracker.recordResponseChars(replyText.length, activeModel)
                    val promptTokens = (composedPrompt.length / 4).coerceAtLeast(12)
                    val promptCostMicros = ((promptTokens * activeModel.estimatedMicrosUsdPer1kTokens) / 1000L).coerceAtLeast(1L)
                    _usageStats.value = usageTracker.snapshot(activeModel, null)
                    cloudUsageRecorder?.invoke(
                        activeModel.modelId,
                        (promptTokens + respTokens).toLong(),
                        promptCostMicros + respCostMicros
                    )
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
     * AI Content Creation Studio 4.1 — generates a complete structured editorial package
     * (catalog metadata, video script, storyboard scenes, subtitles, narration cue, and quiz)
     * via Firebase AI Logic structured JSON output with mandatory human administrator approval.
     */
    fun draftAdminContent(
        contentType: AdminContentType,
        topic: String,
        language: AppLanguage
    ) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty() || _adminDraftState.value is AdminDraftUiState.Loading) return

        val activeModel = _selectedModel.value
        val limitError = usageTracker.checkAndRecordRequest(cleanTopic.length, activeModel)
        if (limitError != null) {
            _usageStats.value = usageTracker.snapshot(activeModel, limitError)
            _adminDraftState.value = AdminDraftUiState.Error(limitError)
            return
        }

        _adminDraftState.value = AdminDraftUiState.Loading
        val grounding = HinduKnowledgeCorpus.formatGroundingBlock(
            HinduKnowledgeCorpus.retrieveRelevantPassages(
                query = cleanTopic,
                extraSources = dynamicKnowledgeSources,
                maxResults = 3
            )
        )

        val prompt = buildString {
            appendLine(grounding)
            appendLine("Create a complete, respectful Murugan Bhakti 4.1 editorial production package for human administrator review.")
            appendLine("Content Type: ${contentType.label}")
            appendLine("Topic: $cleanTopic")
            appendLine("Language: ${language.displayName}")
            appendLine("Rules: NEVER invent URLs, exact Gregorian dates unless certain, or verse numbers. Keep all fields concise and authentic.")
            appendLine("Return strictly valid JSON matching the schema with 3 storyboardScenes and 3 subtitleLines.")
        }

        viewModelScope.launch {
            try {
                val rawJson = runWithFallback(useStructuredJson = true) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) buffer.append(delta)
                    }
                    buffer.toString().trim()
                }
                if (rawJson.isBlank()) {
                    _adminDraftState.value = AdminDraftUiState.Error("Empty AI Studio draft response. Please try again.")
                    return@launch
                }
                val (respTokens, respCostMicros) = usageTracker.recordResponseChars(rawJson.length, activeModel)
                _usageStats.value = usageTracker.snapshot(activeModel, null)
                cloudUsageRecorder?.invoke(activeModel.modelId, respTokens.toLong(), respCostMicros)

                // Direct JSON parsing (responseSchema guarantees raw valid JSON without code fences)
                val draft = parseStudioPackageJson(rawJson, cleanTopic, contentType)
                _adminDraftState.value = AdminDraftUiState.Ready(draft)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Admin Studio AI draft failed", e)
                _adminDraftState.value = AdminDraftUiState.Error(
                    e.localizedMessage ?: "Unable to generate AI Studio package right now."
                )
            }
        }
    }

    internal fun parseStudioPackageJson(
        jsonString: String,
        fallbackTopic: String,
        contentType: AdminContentType
    ): AdminAiDraft {
        return runCatching {
            val obj = JSONObject(jsonString)
            fun stringList(key: String): List<String> {
                val arr = obj.optJSONArray(key) ?: return emptyList()
                return List(arr.length()) { idx -> arr.optString(idx).trim() }.filter { it.isNotEmpty() }
            }
            AdminAiDraft(
                title = obj.optString("title").trim().ifBlank { fallbackTopic }.take(120),
                subtitle = obj.optString("subtitle").trim().ifBlank { "${contentType.label} · Pending Admin Verification" }.take(200),
                category = obj.optString("category").trim().ifBlank { contentType.label }.take(55),
                description = obj.optString("description").trim().ifBlank { fallbackTopic }.take(900),
                videoScript = obj.optString("videoScript").trim().take(1200),
                storyboardScenes = stringList("storyboardScenes").take(5),
                subtitleLines = stringList("subtitleLines").take(6),
                quizQuestion = obj.optString("quizQuestion").trim().take(400),
                narrationScript = obj.optString("narrationScript").trim().take(600),
                disclosureNote = "AI-generated editorial package (Gemini Studio 4.0) — human administrator verification required before public release."
            )
        }.getOrElse {
            AdminAiDraft(
                title = fallbackTopic.take(120),
                subtitle = "${contentType.label} · Pending Admin Verification",
                category = contentType.label,
                description = jsonString.take(450),
                disclosureNote = "AI-generated draft — human administrator verification required."
            )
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
