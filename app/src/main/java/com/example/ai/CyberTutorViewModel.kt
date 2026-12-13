package com.example.ai

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AiChatMessageEntity
import com.example.data.local.CybernexDatabase
import com.example.data.local.StudentMistakeEntity
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "CyberTutorViewModel"

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val languageLabel: String = "English",
    val topicTitle: String? = null
)

sealed interface TutorUiState {
    data object Idle : TutorUiState
    data object Loading : TutorUiState
    data class Streaming(val partialText: String) : TutorUiState
    data class Error(val message: String, val retryPrompt: String? = null) : TutorUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class CyberTutorViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = CybernexDatabase.getInstance(application).cybernexDao()

    private val _sessionId = MutableStateFlow("session_primary")
    val sessionId: StateFlow<String> = _sessionId.asStateFlow()

    private val _selectedCategory = MutableStateFlow(TutorCategory.ETHICAL_CYBERSECURITY)
    val selectedCategory: StateFlow<TutorCategory> = _selectedCategory.asStateFlow()

    private val _selectedMode = MutableStateFlow(TutorMode.PERSONAL_TEACHER)
    val selectedMode: StateFlow<TutorMode> = _selectedMode.asStateFlow()

    private val _lessonContextTitle = MutableStateFlow<String?>(null)
    val lessonContextTitle: StateFlow<String?> = _lessonContextTitle.asStateFlow()

    private val _lessonContextSummary = MutableStateFlow<String?>(null)
    val lessonContextSummary: StateFlow<String?> = _lessonContextSummary.asStateFlow()

    private val _detectedLanguage = MutableStateFlow(IndianLanguagesCatalog.ENGLISH)
    val detectedLanguage: StateFlow<TutorLanguage> = _detectedLanguage.asStateFlow()

    private val _boardHighlights = MutableStateFlow(
        listOf(
            "One Shared AI Brain ready — no API key needed",
            "Ask by typing or mic in 22 Indian languages + English",
            "Follow-ups remember your current lesson & recent mistakes"
        )
    )
    val boardHighlights: StateFlow<List<String>> = _boardHighlights.asStateFlow()

    val recentMistakes: StateFlow<List<StudentMistakeEntity>> = dao.observeRecentMistakes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val aiMetrics: StateFlow<AiBrainMetrics> = CyberGuardAiBrain.metrics

    private val welcomeMessage = TutorChatMessage(
        id = "welcome_static",
        isUser = false,
        text = "Welcome to CYBER GUARD 4D AI Teacher! I share memory with your lessons, quizzes, and 15 practical labs. Ask anything in English or any of India's 22 scheduled languages.",
        languageLabel = "English"
    )

    val messages: StateFlow<List<TutorChatMessage>> = _sessionId
        .flatMapLatest { sid -> dao.observeChatSession(sid) }
        .map { rows ->
            if (rows.isEmpty()) listOf(welcomeMessage)
            else rows.map {
                TutorChatMessage(
                    id = it.id,
                    isUser = it.isUser,
                    text = it.text,
                    languageLabel = it.languageLabel,
                    topicTitle = it.topicTitle
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), listOf(welcomeMessage))

    private val _uiState = MutableStateFlow<TutorUiState>(TutorUiState.Idle)
    val uiState: StateFlow<TutorUiState> = _uiState.asStateFlow()

    private var lastSubmittedPrompt: String? = null

    fun setSessionId(sessionId: String) {
        if (sessionId.isNotBlank() && _sessionId.value != sessionId) {
            _sessionId.value = sessionId
        }
    }

    fun setContext(
        topicTitle: String?,
        contextSummary: String?,
        categoryHint: TutorCategory?
    ) {
        if (!topicTitle.isNullOrBlank()) {
            _lessonContextTitle.value = topicTitle
            _lessonContextSummary.value = contextSummary
        }
        if (categoryHint != null) {
            _selectedCategory.value = categoryHint
        }
        if (!topicTitle.isNullOrBlank()) {
            _boardHighlights.value = listOf(
                "Current Lesson: $topicTitle",
                contextSummary?.take(90) ?: "Ask for a simpler explanation or example",
                "Tap Back anytime to resume your lesson"
            )
        }
    }

    fun selectCategory(category: TutorCategory) {
        _selectedCategory.value = category
    }

    fun selectMode(mode: TutorMode) {
        _selectedMode.value = mode
    }

    fun resolveEffectiveLanguage(preferredCode: String, lastInput: String = ""): TutorLanguage {
        val selected = IndianLanguagesCatalog.findByCode(preferredCode)
        val effective = if (selected.code == "auto") {
            IndianLanguagesCatalog.detectLanguageFromText(lastInput, _detectedLanguage.value)
        } else {
            selected
        }
        _detectedLanguage.value = effective
        return effective
    }

    fun sendMessage(
        rawPrompt: String,
        isOnline: Boolean,
        preferredLanguageCode: String,
        scriptVariant: String,
        learnerLevel: String,
        skipUserBubbleInsert: Boolean = false,
        onReplyReady: ((String, TutorLanguage) -> Unit)? = null
    ) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isEmpty()) return
        if (_uiState.value is TutorUiState.Loading || _uiState.value is TutorUiState.Streaming) return

        val effectiveLang = resolveEffectiveLanguage(preferredLanguageCode, trimmed)
        val sid = _sessionId.value
        val activeTopic = _lessonContextTitle.value
        lastSubmittedPrompt = trimmed

        viewModelScope.launch {
            if (!skipUserBubbleInsert) {
                dao.insertChatMessage(
                    AiChatMessageEntity(
                        id = "u_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
                        sessionId = sid,
                        isUser = true,
                        text = trimmed,
                        languageLabel = effectiveLang.name,
                        topicTitle = activeTopic,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }

            _uiState.value = TutorUiState.Loading
            try {
                // Build conversation history from persisted Room session (Shared Learning Memory)
                val historyContents: List<Content> = messages.value
                    .filter { it.id != "welcome_static" }
                    .dropLast(if (skipUserBubbleInsert) 0 else 1)
                    .takeLast(12)
                    .map { msg ->
                        content(if (msg.isUser) "user" else "model") { text(msg.text) }
                    }

                val recentMistakesList = dao.getRecentMistakesOnce()
                val memorySnapshot = SharedLearningMemorySnapshot(
                    activeTopic = activeTopic,
                    activeSummary = _lessonContextSummary.value,
                    studentLevel = learnerLevel,
                    preferredLanguage = effectiveLang,
                    scriptVariant = scriptVariant,
                    recentMistakes = recentMistakesList
                )

                val result = CyberGuardAiBrain.streamChatReply(
                    rawPrompt = trimmed,
                    isOnline = isOnline,
                    category = _selectedCategory.value,
                    mode = _selectedMode.value,
                    memory = memorySnapshot,
                    history = historyContents,
                    onStreamingChunk = { partial ->
                        _uiState.value = TutorUiState.Streaming(partial)
                    }
                )

                result.fold(
                    onSuccess = { replyText ->
                        dao.insertChatMessage(
                            AiChatMessageEntity(
                                id = "m_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
                                sessionId = sid,
                                isUser = false,
                                text = replyText,
                                languageLabel = effectiveLang.name,
                                topicTitle = activeTopic,
                                timestamp = System.currentTimeMillis()
                            )
                        )
                        _boardHighlights.value = extractBoardHighlights(replyText, _selectedCategory.value)
                        _uiState.value = TutorUiState.Idle
                        onReplyReady?.invoke(replyText, effectiveLang)
                    },
                    onFailure = { error ->
                        _uiState.value = TutorUiState.Error(
                            message = error.message ?: "AI Brain could not respond.",
                            retryPrompt = trimmed
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error sending chat message", e)
                _uiState.value = TutorUiState.Error(
                    message = e.localizedMessage ?: "AI Brain encountered an error.",
                    retryPrompt = trimmed
                )
            }
        }
    }

    fun retryLastMessage(
        isOnline: Boolean,
        preferredLanguageCode: String,
        scriptVariant: String,
        learnerLevel: String,
        onReplyReady: ((String, TutorLanguage) -> Unit)? = null
    ) {
        val retryTarget = (_uiState.value as? TutorUiState.Error)?.retryPrompt ?: lastSubmittedPrompt ?: return
        sendMessage(
            rawPrompt = retryTarget,
            isOnline = isOnline,
            preferredLanguageCode = preferredLanguageCode,
            scriptVariant = scriptVariant,
            learnerLevel = learnerLevel,
            skipUserBubbleInsert = true,
            onReplyReady = onReplyReady
        )
    }

    fun startNewChat(onSessionCreated: (String) -> Unit) {
        val newSid = "session_${System.currentTimeMillis()}"
        _sessionId.value = newSid
        _uiState.value = TutorUiState.Idle
        onSessionCreated(newSid)
    }

    fun clearCurrentChat() {
        viewModelScope.launch {
            dao.clearChatSession(_sessionId.value)
            _uiState.value = TutorUiState.Idle
        }
    }

    fun clearAllLearningMemory() {
        viewModelScope.launch {
            dao.clearAllChatMessages()
            dao.clearAllStudentMistakes()
            _uiState.value = TutorUiState.Idle
        }
    }

    companion object {
        fun extractBoardHighlights(reply: String, category: TutorCategory): List<String> {
            val bullets = reply.lines()
                .map { it.trim() }
                .filter { it.startsWith("•") || it.startsWith("-") || it.startsWith("*") || Regex("^\\d+\\.").containsMatchIn(it) }
                .map { it.replace(Regex("^[•\\-*\\d.]+\\s*"), "").trim() }
                .filter { it.length in 8..110 }
                .take(4)

            if (bullets.isNotEmpty()) return bullets

            val sentences = TutorSpeechController.splitIntoSentences(
                TutorSpeechController.sanitizeForSpeech(reply)
            ).take(3).map { it.take(100) }

            return if (sentences.isNotEmpty()) sentences else category.diagramNodes
        }
    }
}
