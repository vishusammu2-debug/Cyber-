package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.AiBrainMetrics
import com.example.ai.AnswerEvaluationRequest
import com.example.ai.CyberGuardAiBrain
import com.example.ai.MistakeEvaluation
import com.example.ai.MistakeVerdict
import com.example.ai.VideoStudyPack
import com.example.auth.AuthUserSummary
import com.example.auth.SyncStatus
import com.example.core.NetworkMonitor
import com.example.core.PowerSaveHelper
import com.example.data.CybernexDashboardData
import com.example.data.CybernexRepository
import com.example.data.cloud.CloudSyncRepository
import com.example.data.local.CybernexDatabase
import com.example.data.local.TutorVoiceGender
import com.example.data.local.TutorVoiceStyle
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.domain.AdminVideoMetadata
import com.example.domain.ChallengesCurriculum
import com.example.domain.CyberChallenge
import com.example.domain.LearningStats
import com.example.domain.PracticalLab
import com.example.domain.PracticalLabsCurriculum
import com.example.domain.TheoryCurriculum
import com.example.domain.TheoryLesson
import com.example.domain.VideoLesson
import com.example.ui.theme.AppThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface CorrectionUiState {
    data object Idle : CorrectionUiState
    data object Evaluating : CorrectionUiState
    data class Result(val evaluation: MistakeEvaluation) : CorrectionUiState
    data class Error(val message: String, val fallbackApproach: String? = null) : CorrectionUiState
}

sealed interface VideoStudyPackUiState {
    data object Idle : VideoStudyPackUiState
    data object Loading : VideoStudyPackUiState
    data class Ready(val pack: VideoStudyPack) : VideoStudyPackUiState
    data class Error(val message: String) : VideoStudyPackUiState
}

private fun FirebaseAuth.authSummaryFlow(): Flow<AuthUserSummary?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser?.let { AuthUserSummary.fromFirebaseUser(it) })
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database = CybernexDatabase.getInstance(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val repository = CybernexRepository(database.cybernexDao(), prefsRepo)
    private val networkMonitor = NetworkMonitor(application)

    private val cloudSyncRepo: CloudSyncRepository by lazy {
        val db = FirebaseFirestore.getInstance(application.getString(R.string.firestore_database_id))
        CloudSyncRepository(db = db, auth = Firebase.auth)
    }

    val isPowerSaveEnabled: Boolean = PowerSaveHelper.isBatterySaverEnabled(application)

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnlineFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = networkMonitor.isCurrentlyOnline()
        )

    val currentUser: StateFlow<AuthUserSummary?> = Firebase.auth.authSummaryFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = Firebase.auth.currentUser?.let { AuthUserSummary.fromFirebaseUser(it) }
        )

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.LocalOnly)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    val aiBrainMetrics: StateFlow<AiBrainMetrics> = CyberGuardAiBrain.metrics

    private val _correctionState = MutableStateFlow<CorrectionUiState>(CorrectionUiState.Idle)
    val correctionState: StateFlow<CorrectionUiState> = _correctionState.asStateFlow()

    private val _adminVideoMap = MutableStateFlow<Map<String, AdminVideoMetadata>>(emptyMap())
    private val _customVideoStreams = MutableStateFlow<Map<String, AdminVideoMetadata>>(emptyMap())
    val videoMetadataMap: StateFlow<Map<String, AdminVideoMetadata>> =
        combine(_adminVideoMap, _customVideoStreams) { admin, custom -> admin + custom }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyMap())

    private val _videoStudyPackMap = MutableStateFlow<Map<String, VideoStudyPackUiState>>(emptyMap())
    val videoStudyPackMap: StateFlow<Map<String, VideoStudyPackUiState>> = _videoStudyPackMap.asStateFlow()

    private var hasPendingChanges = false
    private var activeSyncJob: Job? = null
    private var activeCorrectionJob: Job? = null

    private val emptyDashboard = CybernexDashboardData(
        preferences = UserPreferences(),
        stats = LearningStats(
            overallProgressPercent = 0,
            practicalProgressPercent = 0,
            theoryProgressPercent = 0,
            completedLabsCount = 0,
            totalLabsCount = PracticalLabsCurriculum.labs.size,
            completedLessonsCount = 0,
            totalLessonsCount = TheoryCurriculum.lessons.size,
            completedChallengesCount = 0,
            totalChallengesCount = ChallengesCurriculum.challenges.size,
            totalXp = 0,
            unlockedBadgesCount = 0,
            averageQuizScorePercent = 0
        ),
        lessonProgressMap = emptyMap(),
        labProgressMap = emptyMap(),
        challengeProgressMap = emptyMap(),
        bookmarks = emptyList(),
        recentActivity = emptyList(),
        achievements = emptyList(),
        certificates = emptyList()
    )

    val dashboardState: StateFlow<CybernexDashboardData> = repository.dashboardDataFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyDashboard
        )

    init {
        viewModelScope.launch {
            combine(currentUser, isOnline) { user, online -> user to online }
                .collect { (user, online) ->
                    if (online) {
                        refreshAdminVideoLibrary()
                    }
                    if (user == null) {
                        activeSyncJob?.cancel()
                        _syncStatus.value = SyncStatus.LocalOnly
                    } else if (!online) {
                        if (hasPendingChanges || _syncStatus.value !is SyncStatus.Synced) {
                            _syncStatus.value = SyncStatus.OfflineQueued
                        }
                    } else if (hasPendingChanges || _syncStatus.value is SyncStatus.LocalOnly || _syncStatus.value is SyncStatus.OfflineQueued) {
                        triggerCloudSync()
                    }
                }
        }
    }

    fun refreshAdminVideoLibrary() {
        if (!isOnline.value) return
        viewModelScope.launch {
            val catalog = cloudSyncRepo.fetchAdminVideoLibrary()
            if (catalog.isNotEmpty()) {
                _adminVideoMap.value = catalog
            }
        }
    }

    fun setCustomVideoStream(videoId: String, streamUrl: String, captionsUrl: String? = null): String? {
        val trimmed = streamUrl.trim()
        if (trimmed.isEmpty()) {
            _customVideoStreams.value = _customVideoStreams.value - videoId
            return null
        }
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return "Please enter a secure HTTPS video stream URL (e.g., https://.../lesson.mp4 or .m3u8)."
        }
        val safeCaptions = captionsUrl?.trim()?.takeIf { it.startsWith("https://", ignoreCase = true) }
        _customVideoStreams.value = _customVideoStreams.value + (
            videoId to AdminVideoMetadata(
                videoId = videoId,
                streamUrl = trimmed,
                captionsUrl = safeCaptions,
                licenseLabel = "Custom Educator Stream",
                isActive = true
            )
        )
        return null
    }

    fun clearCorrectionState() {
        activeCorrectionJob?.cancel()
        _correctionState.value = CorrectionUiState.Idle
    }

    fun evaluateStudentAnswer(
        request: AnswerEvaluationRequest,
        onResult: ((MistakeEvaluation) -> Unit)? = null
    ) {
        activeCorrectionJob?.cancel()
        activeCorrectionJob = viewModelScope.launch {
            _correctionState.value = CorrectionUiState.Evaluating
            val result = CyberGuardAiBrain.evaluateStudentAnswer(
                request = request,
                isOnline = isOnline.value
            )
            result.fold(
                onSuccess = { evaluation ->
                    if (evaluation.verdict != MistakeVerdict.CORRECT) {
                        val summary = evaluation.whatWentWrong.ifBlank { evaluation.whyIncorrect }
                            .ifBlank { evaluation.correctApproach }
                        repository.recordStudentMistake(
                            sourceType = request.sourceType,
                            topicTitle = request.topicTitle,
                            questionPrompt = request.questionPrompt,
                            studentAnswer = request.studentAnswer,
                            verdict = evaluation.verdict.name,
                            summaryFeedback = summary
                        )
                        markDirtyAndSyncIfSignedIn()
                    }
                    _correctionState.value = CorrectionUiState.Result(evaluation)
                    onResult?.invoke(evaluation)
                },
                onFailure = { error ->
                    _correctionState.value = CorrectionUiState.Error(
                        message = error.message ?: "Could not reach AI Brain. Review the curriculum hint below.",
                        fallbackApproach = request.curriculumExplanation.ifBlank { request.referenceAnswer }
                    )
                }
            )
        }
    }

    fun generateVideoStudyPack(video: VideoLesson, forceRegenerate: Boolean = false) {
        val current = _videoStudyPackMap.value[video.id]
        if (!forceRegenerate && (current is VideoStudyPackUiState.Loading || current is VideoStudyPackUiState.Ready)) {
            return
        }
        viewModelScope.launch {
            _videoStudyPackMap.value = _videoStudyPackMap.value + (video.id to VideoStudyPackUiState.Loading)
            val prefs = dashboardState.value.preferences
            val result = CyberGuardAiBrain.generateVideoTheoryStudyPack(
                video = video,
                preferredLanguageCode = prefs.tutorLanguageCode,
                scriptVariant = prefs.tutorScriptVariant,
                studentLevel = prefs.selectedLevel,
                isOnline = isOnline.value
            )
            _videoStudyPackMap.value = _videoStudyPackMap.value + (
                video.id to result.fold(
                    onSuccess = { VideoStudyPackUiState.Ready(it) },
                    onFailure = { VideoStudyPackUiState.Error(it.message ?: "Unable to generate AI study pack.") }
                )
            )
        }
    }

    fun saveVideoWatchProgress(videoId: String, positionMs: Long, durationMs: Long) {
        viewModelScope.launch {
            val existing = dashboardState.value.videoProgressMap[videoId]
            repository.saveVideoWatchProgress(
                videoId = videoId,
                positionMs = positionMs,
                durationMs = durationMs,
                existingProgress = existing
            )
            if (durationMs > 0L && positionMs.toFloat() / durationMs >= 0.9f) {
                markDirtyAndSyncIfSignedIn()
            }
        }
    }

    fun completeVideoQuiz(video: VideoLesson, quizScore: Int, totalQuestions: Int) {
        viewModelScope.launch {
            val existing = dashboardState.value.videoProgressMap[video.id]
            repository.recordVideoQuizCompletion(
                videoId = video.id,
                title = video.title,
                quizScore = quizScore,
                totalQuestions = totalQuestions,
                existingProgress = existing
            )
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun refreshAuthUserSummary() {
        val user = Firebase.auth.currentUser?.let { AuthUserSummary.fromFirebaseUser(it) }
        if (user != null) {
            if (isOnline.value) {
                triggerCloudSync()
            } else {
                _syncStatus.value = SyncStatus.OfflineQueued
            }
        }
    }

    fun triggerCloudSync() {
        val user = Firebase.auth.currentUser?.let { AuthUserSummary.fromFirebaseUser(it) }
        if (user == null) {
            _syncStatus.value = SyncStatus.LocalOnly
            return
        }
        if (!isOnline.value) {
            hasPendingChanges = true
            _syncStatus.value = SyncStatus.OfflineQueued
            return
        }
        if (activeSyncJob?.isActive == true) return

        activeSyncJob = viewModelScope.launch {
            _syncStatus.value = SyncStatus.Syncing
            try {
                val result = repository.syncWithCloud(
                    uid = user.uid,
                    userSummary = user,
                    localData = dashboardState.value,
                    cloudRepo = cloudSyncRepo
                )
                result.fold(
                    onSuccess = { summary ->
                        hasPendingChanges = false
                        _syncStatus.value = SyncStatus.Synced(
                            lastSyncEpochMs = summary.lastSyncEpochMs,
                            syncedItemsCount = summary.uploadedCount + summary.downloadedCount
                        )
                    },
                    onFailure = { error ->
                        _syncStatus.value = SyncStatus.Error(
                            error.localizedMessage ?: "Cloud sync paused. Local progress remains safe."
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    suspend fun prepareForSignOut() {
        activeSyncJob?.cancel()
        activeSyncJob = null
        hasPendingChanges = false
        _syncStatus.value = SyncStatus.LocalOnly
    }

    private fun markDirtyAndSyncIfSignedIn() {
        if (Firebase.auth.currentUser == null) {
            _syncStatus.value = SyncStatus.LocalOnly
            return
        }
        hasPendingChanges = true
        if (isOnline.value) {
            triggerCloudSync()
        } else {
            _syncStatus.value = SyncStatus.OfflineQueued
        }
    }

    fun currentDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun dailyChallenge(): CyberChallenge {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return ChallengesCurriculum.getDailyChallenge(dayOfYear)
    }

    fun nextRecommendedLab(data: CybernexDashboardData): PracticalLab? =
        PracticalLabsCurriculum.labs.firstOrNull { data.labProgressMap[it.id]?.completed != true }

    fun nextRecommendedLesson(data: CybernexDashboardData): TheoryLesson? =
        TheoryCurriculum.lessons.firstOrNull { data.lessonProgressMap[it.id]?.completed != true }

    fun completeLesson(lesson: TheoryLesson, quizScore: Int, totalQuestions: Int) {
        viewModelScope.launch {
            val name = dashboardState.value.preferences.learnerName
            repository.recordLessonCompletion(
                lessonId = lesson.id,
                title = lesson.title,
                quizScore = quizScore,
                totalQuestions = totalQuestions,
                learnerName = name
            )
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun completeLab(lab: PracticalLab, score: Int, solved: Int, total: Int) {
        viewModelScope.launch {
            val name = dashboardState.value.preferences.learnerName
            repository.recordLabCompletion(
                labId = lab.id,
                title = lab.title,
                score = score,
                challengesSolved = solved,
                totalChallenges = total,
                learnerName = name
            )
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun completeChallenge(challenge: CyberChallenge, isDaily: Boolean) {
        viewModelScope.launch {
            val name = dashboardState.value.preferences.learnerName
            repository.recordChallengeCompletion(
                challengeId = challenge.id,
                title = challenge.title,
                score = challenge.points,
                isDaily = isDaily,
                dateKey = currentDateKey(),
                learnerName = name
            )
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun toggleBookmark(itemId: String, itemType: String, title: String, subtitle: String) {
        viewModelScope.launch {
            val exists = dashboardState.value.bookmarks.any { it.itemId == itemId }
            repository.toggleBookmark(itemId, itemType, title, subtitle, exists)
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun updateLearnerName(name: String) {
        viewModelScope.launch {
            repository.updateLearnerName(name)
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun updateSelectedLevel(level: String) {
        viewModelScope.launch {
            repository.updateSelectedLevel(level)
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun updateReduceMotion(enabled: Boolean) {
        viewModelScope.launch { repository.updateReduceMotion(enabled) }
    }

    fun updateTutorLanguage(code: String) {
        viewModelScope.launch {
            repository.updateTutorLanguage(code)
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun updateTutorScriptVariant(variant: String) {
        viewModelScope.launch { repository.updateTutorScriptVariant(variant) }
    }

    fun updateTutorVoiceGender(gender: TutorVoiceGender) {
        viewModelScope.launch {
            repository.updateTutorVoiceGender(gender)
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun updateTutorVoiceStyle(style: TutorVoiceStyle) {
        viewModelScope.launch {
            repository.updateTutorVoiceStyle(style)
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun updateTutorSpeechRate(rate: Float) {
        viewModelScope.launch {
            repository.updateTutorSpeechRate(rate)
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun updateLowEndClassroomMode(enabled: Boolean) {
        viewModelScope.launch { repository.updateLowEndClassroomMode(enabled) }
    }

    fun updateAiAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { repository.updateAiAutoSpeak(enabled) }
    }

    fun updateActiveAiSessionId(sessionId: String) {
        viewModelScope.launch { repository.updateActiveAiSessionId(sessionId) }
    }

    fun clearLearningMemory() {
        viewModelScope.launch {
            repository.clearLearningMemory()
            markDirtyAndSyncIfSignedIn()
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }
}
