package com.example.data

import com.example.data.local.ActivityLogEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CertificateEntity
import com.example.data.local.ChallengeProgressEntity
import com.example.data.local.CybernexDao
import com.example.data.local.LabProgressEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.StudentMistakeEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.VideoProgressEntity
import com.example.domain.Achievement
import com.example.domain.ChallengesCurriculum
import com.example.domain.LearningStats
import com.example.domain.PracticalLabsCurriculum
import com.example.domain.TheoryCurriculum
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID
import kotlin.math.roundToInt

data class CybernexDashboardData(
    val preferences: UserPreferences,
    val stats: LearningStats,
    val lessonProgressMap: Map<String, LessonProgressEntity>,
    val labProgressMap: Map<String, LabProgressEntity>,
    val challengeProgressMap: Map<String, ChallengeProgressEntity>,
    val bookmarks: List<BookmarkEntity>,
    val recentActivity: List<ActivityLogEntity>,
    val achievements: List<Achievement>,
    val certificates: List<CertificateEntity>,
    val recentMistakes: List<StudentMistakeEntity> = emptyList(),
    val videoProgressMap: Map<String, VideoProgressEntity> = emptyMap()
)

class CybernexRepository(
    private val dao: CybernexDao,
    private val prefsRepo: UserPreferencesRepository
) {

    private val progressCombined = combine(
        dao.observeLessonProgress(),
        dao.observeLabProgress(),
        dao.observeChallengeProgress(),
        dao.observeBookmarks(),
        dao.observeRecentActivity()
    ) { lessons, labs, challenges, bookmarks, activities ->
        ProgressBundle(lessons, labs, challenges, bookmarks, activities)
    }

    val dashboardDataFlow: Flow<CybernexDashboardData> = combine(
        prefsRepo.preferencesFlow,
        progressCombined,
        dao.observeCertificates(),
        dao.observeRecentMistakes(),
        dao.observeVideoProgress()
    ) { prefs, bundle, certs, mistakes, videos ->
        val totalLessons = TheoryCurriculum.lessons.size
        val totalLabs = PracticalLabsCurriculum.labs.size
        val totalChallenges = ChallengesCurriculum.challenges.size

        val lessonMap = bundle.lessons.associateBy { it.lessonId }
        val labMap = bundle.labs.associateBy { it.labId }
        val challengeMap = bundle.challenges.associateBy { it.challengeId }

        val completedLessons = bundle.lessons.count { it.completed }
        val completedLabs = bundle.labs.count { it.completed }
        val completedChallenges = bundle.challenges.count { it.completed }

        // 80% Practical (Labs + Challenges) and 20% Theory weighting
        val theoryRatio = if (totalLessons > 0) completedLessons.toFloat() / totalLessons else 0f
        val practicalUnitsTotal = totalLabs + totalChallenges
        val practicalUnitsDone = completedLabs + completedChallenges
        val practicalRatio = if (practicalUnitsTotal > 0) {
            practicalUnitsDone.toFloat() / practicalUnitsTotal
        } else 0f

        val theoryPercent = (theoryRatio * 100f).roundToInt().coerceIn(0, 100)
        val practicalPercent = (practicalRatio * 100f).roundToInt().coerceIn(0, 100)
        val overallPercent = ((practicalRatio * 0.80f + theoryRatio * 0.20f) * 100f)
            .roundToInt()
            .coerceIn(0, 100)

        val avgQuiz = if (bundle.lessons.isNotEmpty()) {
            val scores = bundle.lessons.mapNotNull {
                if (it.totalQuestions > 0) (it.quizScore * 100f / it.totalQuestions) else null
            }
            if (scores.isNotEmpty()) scores.average().roundToInt() else 0
        } else 0

        val totalXp = (completedLessons * 50) +
            bundle.labs.sumOf { it.bestScore } +
            bundle.challenges.sumOf { it.score }

        val achievements = computeAchievements(
            completedLessons = completedLessons,
            completedLabs = completedLabs,
            completedChallenges = completedChallenges,
            totalLessons = totalLessons,
            totalLabs = totalLabs,
            perfectQuizzes = bundle.lessons.count { it.totalQuestions > 0 && it.quizScore == it.totalQuestions }
        )

        val stats = LearningStats(
            overallProgressPercent = overallPercent,
            practicalProgressPercent = practicalPercent,
            theoryProgressPercent = theoryPercent,
            completedLabsCount = completedLabs,
            totalLabsCount = totalLabs,
            completedLessonsCount = completedLessons,
            totalLessonsCount = totalLessons,
            completedChallengesCount = completedChallenges,
            totalChallengesCount = totalChallenges,
            totalXp = totalXp,
            unlockedBadgesCount = achievements.count { it.isUnlocked },
            averageQuizScorePercent = avgQuiz
        )

        CybernexDashboardData(
            preferences = prefs,
            stats = stats,
            lessonProgressMap = lessonMap,
            labProgressMap = labMap,
            challengeProgressMap = challengeMap,
            bookmarks = bundle.bookmarks,
            recentActivity = bundle.activities,
            achievements = achievements,
            certificates = certs,
            recentMistakes = mistakes,
            videoProgressMap = videos.associateBy { it.videoId }
        )
    }

    private fun computeAchievements(
        completedLessons: Int,
        completedLabs: Int,
        completedChallenges: Int,
        totalLessons: Int,
        totalLabs: Int,
        perfectQuizzes: Int
    ): List<Achievement> = listOf(
        Achievement(
            id = "ach_first_step",
            title = "First Recon",
            description = "Complete your first theory lesson or practical lab",
            badgeCode = "01",
            isUnlocked = (completedLessons + completedLabs) >= 1
        ),
        Achievement(
            id = "ach_quiz_ace",
            title = "Precision Analyst",
            description = "Score 100% on any theory lesson quiz",
            badgeCode = "02",
            isUnlocked = perfectQuizzes >= 1
        ),
        Achievement(
            id = "ach_lab_apprentice",
            title = "Hands-On Operator",
            description = "Complete 5 practical cybersecurity labs",
            badgeCode = "03",
            isUnlocked = completedLabs >= 5
        ),
        Achievement(
            id = "ach_challenger",
            title = "Threat Hunter",
            description = "Solve 5 cyber challenges",
            badgeCode = "04",
            isUnlocked = completedChallenges >= 5
        ),
        Achievement(
            id = "ach_theory_master",
            title = "Theory Scholar",
            description = "Complete all 10 theory modules (20% track)",
            badgeCode = "05",
            isUnlocked = completedLessons >= totalLessons && totalLessons > 0
        ),
        Achievement(
            id = "ach_practical_master",
            title = "Lab Specialist",
            description = "Complete all 15 interactive labs (80% track)",
            badgeCode = "06",
            isUnlocked = completedLabs >= totalLabs && totalLabs > 0
        )
    )

    suspend fun recordLessonCompletion(
        lessonId: String,
        title: String,
        quizScore: Int,
        totalQuestions: Int,
        learnerName: String
    ) {
        val now = System.currentTimeMillis()
        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = true,
                quizScore = quizScore,
                totalQuestions = totalQuestions,
                completedAt = now
            )
        )
        dao.insertActivity(
            ActivityLogEntity(
                title = "Completed: $title ($quizScore/$totalQuestions)",
                category = "Theory",
                xpEarned = 50,
                timestamp = now
            )
        )
        checkAndIssueCertificates(learnerName)
    }

    suspend fun recordLabCompletion(
        labId: String,
        title: String,
        score: Int,
        challengesSolved: Int,
        totalChallenges: Int,
        learnerName: String
    ) {
        val now = System.currentTimeMillis()
        dao.upsertLabProgress(
            LabProgressEntity(
                labId = labId,
                completed = true,
                bestScore = score,
                challengesSolved = challengesSolved,
                totalChallenges = totalChallenges,
                completedAt = now
            )
        )
        dao.insertActivity(
            ActivityLogEntity(
                title = "Lab Cleared: $title (+$score pts)",
                category = "Practical Lab",
                xpEarned = score,
                timestamp = now
            )
        )
        checkAndIssueCertificates(learnerName)
    }

    suspend fun recordChallengeCompletion(
        challengeId: String,
        title: String,
        score: Int,
        isDaily: Boolean,
        dateKey: String,
        learnerName: String
    ) {
        val now = System.currentTimeMillis()
        dao.upsertChallengeProgress(
            ChallengeProgressEntity(
                challengeId = challengeId,
                completed = true,
                score = score,
                attempts = 1,
                completedAt = now
            )
        )
        dao.insertActivity(
            ActivityLogEntity(
                title = "Challenge Solved: $title",
                category = if (isDaily) "Daily Challenge" else "Challenge",
                xpEarned = score,
                timestamp = now
            )
        )
        if (isDaily) {
            prefsRepo.markDailyChallengeDone(dateKey)
        }
        checkAndIssueCertificates(learnerName)
    }

    private suspend fun checkAndIssueCertificates(learnerName: String) {
        val completedLessons = dao.getCompletedLessonCount()
        val completedLabs = dao.getCompletedLabCount()
        issueCertificatesIfEligible(learnerName, completedLessons, completedLabs)
    }

    suspend fun issueCertificatesIfEligible(
        learnerName: String,
        completedLessons: Int,
        completedLabs: Int
    ) {
        val totalLessons = TheoryCurriculum.lessons.size
        val totalLabs = PracticalLabsCurriculum.labs.size
        val now = System.currentTimeMillis()

        if (completedLessons >= totalLessons && totalLessons > 0) {
            if (dao.getCertificateByPath("THEORY_TRACK") == null) {
                dao.insertCertificate(
                    CertificateEntity(
                        certRef = generateCertRef(),
                        pathKey = "THEORY_TRACK",
                        learnerName = learnerName,
                        learningPath = "Cybersecurity Theory Foundations (20% Track)",
                        issuedAt = now
                    )
                )
            }
        }
        if (completedLabs >= totalLabs && totalLabs > 0) {
            if (dao.getCertificateByPath("PRACTICAL_TRACK") == null) {
                dao.insertCertificate(
                    CertificateEntity(
                        certRef = generateCertRef(),
                        pathKey = "PRACTICAL_TRACK",
                        learnerName = learnerName,
                        learningPath = "Hands-On Practical Security Labs (80% Track)",
                        issuedAt = now
                    )
                )
            }
        }
        if (completedLessons >= totalLessons && completedLabs >= totalLabs) {
            if (dao.getCertificateByPath("FULL_MASTERY") == null) {
                dao.insertCertificate(
                    CertificateEntity(
                        certRef = generateCertRef(),
                        pathKey = "FULL_MASTERY",
                        learnerName = learnerName,
                        learningPath = "CYBER GUARD Complete Defensive Security Track",
                        issuedAt = now
                    )
                )
            }
        }
    }

    private fun generateCertRef(): String {
        val short = UUID.randomUUID().toString().substring(0, 8).uppercase()
        return "CG-$short"
    }

    suspend fun toggleBookmark(
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        currentlyBookmarked: Boolean
    ) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(itemId)
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    itemId = itemId,
                    itemType = itemType,
                    title = title,
                    subtitle = subtitle,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun syncWithCloud(
        uid: String,
        userSummary: com.example.auth.AuthUserSummary,
        localData: CybernexDashboardData,
        cloudRepo: com.example.data.cloud.CloudSyncRepository
    ): Result<com.example.data.cloud.SyncSummary> =
        cloudRepo.syncWithCloud(
            expectedUid = uid,
            userSummary = userSummary,
            localData = localData,
            dao = dao,
            prefsRepo = prefsRepo
        )

    suspend fun recordStudentMistake(
        sourceType: String,
        topicTitle: String,
        questionPrompt: String,
        studentAnswer: String,
        verdict: String,
        summaryFeedback: String
    ) {
        val id = "m_${(topicTitle + questionPrompt).hashCode().toUInt()}_${System.currentTimeMillis()}"
        dao.insertStudentMistake(
            StudentMistakeEntity(
                id = id,
                sourceType = sourceType.take(24),
                topicTitle = topicTitle.take(100),
                questionPrompt = questionPrompt.take(180),
                studentAnswer = studentAnswer.take(160),
                verdict = verdict.take(32),
                summaryFeedback = summaryFeedback.take(240),
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveVideoWatchProgress(
        videoId: String,
        positionMs: Long,
        durationMs: Long,
        existingProgress: VideoProgressEntity?
    ) {
        val safeDuration = durationMs.coerceAtLeast(1L)
        val safePos = positionMs.coerceIn(0L, safeDuration)
        val completedByWatch = existingProgress?.completed == true || (safePos.toFloat() / safeDuration >= 0.9f)
        dao.upsertVideoProgress(
            VideoProgressEntity(
                videoId = videoId,
                completed = completedByWatch,
                lastPositionMs = safePos,
                durationMs = durationMs.coerceAtLeast(existingProgress?.durationMs ?: 0L),
                quizScore = existingProgress?.quizScore ?: 0,
                totalQuestions = existingProgress?.totalQuestions ?: 0,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordVideoQuizCompletion(
        videoId: String,
        title: String,
        quizScore: Int,
        totalQuestions: Int,
        existingProgress: VideoProgressEntity?
    ) {
        val now = System.currentTimeMillis()
        dao.upsertVideoProgress(
            VideoProgressEntity(
                videoId = videoId,
                completed = true,
                lastPositionMs = existingProgress?.lastPositionMs ?: 0L,
                durationMs = existingProgress?.durationMs ?: 0L,
                quizScore = maxOf(quizScore, existingProgress?.quizScore ?: 0),
                totalQuestions = totalQuestions,
                updatedAt = now
            )
        )
        dao.insertActivity(
            ActivityLogEntity(
                title = "Video Theory: $title ($quizScore/$totalQuestions)",
                category = "Video Theory",
                xpEarned = 40,
                timestamp = now
            )
        )
    }

    suspend fun clearLearningMemory() {
        dao.clearAllChatMessages()
        dao.clearAllStudentMistakes()
    }

    suspend fun updateLearnerName(name: String) = prefsRepo.updateLearnerName(name)
    suspend fun updateSelectedLevel(level: String) = prefsRepo.updateSelectedLevel(level)
    suspend fun updateThemeMode(mode: AppThemeMode) = prefsRepo.updateThemeMode(mode)
    suspend fun updateReduceMotion(enabled: Boolean) = prefsRepo.updateReduceMotion(enabled)
    suspend fun updateTutorLanguage(code: String) = prefsRepo.updateTutorLanguage(code)
    suspend fun updateTutorScriptVariant(variant: String) = prefsRepo.updateTutorScriptVariant(variant)
    suspend fun updateTutorVoiceGender(gender: com.example.data.local.TutorVoiceGender) =
        prefsRepo.updateTutorVoiceGender(gender)
    suspend fun updateTutorVoiceStyle(style: com.example.data.local.TutorVoiceStyle) =
        prefsRepo.updateTutorVoiceStyle(style)
    suspend fun updateTutorSpeechRate(rate: Float) = prefsRepo.updateTutorSpeechRate(rate)
    suspend fun updateLowEndClassroomMode(enabled: Boolean) =
        prefsRepo.updateLowEndClassroomMode(enabled)
    suspend fun updateAiAutoSpeak(enabled: Boolean) = prefsRepo.updateAiAutoSpeak(enabled)
    suspend fun updateActiveAiSessionId(sessionId: String) = prefsRepo.updateActiveAiSessionId(sessionId)

    suspend fun resetAllProgress() {
        dao.clearLessons()
        dao.clearLabs()
        dao.clearChallenges()
        dao.clearBookmarks()
        dao.clearActivity()
        dao.clearCertificates()
        dao.clearAllChatMessages()
        dao.clearAllStudentMistakes()
        dao.clearVideos()
        prefsRepo.resetAllPreferences()
    }

    private data class ProgressBundle(
        val lessons: List<LessonProgressEntity>,
        val labs: List<LabProgressEntity>,
        val challenges: List<ChallengeProgressEntity>,
        val bookmarks: List<BookmarkEntity>,
        val activities: List<ActivityLogEntity>
    )
}
