package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.auth.AuthUserSummary
import com.example.data.CybernexDashboardData
import com.example.data.local.BookmarkEntity
import com.example.data.local.CertificateEntity
import com.example.data.local.ChallengeProgressEntity
import com.example.data.local.CybernexDao
import com.example.data.local.LabProgressEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.TutorVoiceGender
import com.example.data.local.TutorVoiceStyle
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.VideoProgressEntity
import com.example.domain.AdminVideoMetadata
import com.example.ui.theme.AppThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlin.math.max

data class SyncSummary(
    val uploadedCount: Int,
    val downloadedCount: Int,
    val lastSyncEpochMs: Long
)

/**
 * Pure conflict-resolution logic shared with unit tests.
 * Never overwrites newer local or cloud progress with older records, and preserves higher scores.
 */
object CloudMergeLogic {

    fun shouldAcceptCloudRecord(
        localEpochMs: Long?,
        localCompleted: Boolean,
        localScore: Int,
        cloudEpochMs: Long,
        cloudCompleted: Boolean,
        cloudScore: Int
    ): Boolean {
        if (localEpochMs == null) return true
        if (cloudCompleted && !localCompleted) return true
        if (!cloudCompleted && localCompleted) return false
        if (cloudScore > localScore && cloudEpochMs >= localEpochMs) return true
        return cloudEpochMs > localEpochMs && cloudScore >= localScore
    }

    fun shouldPushLocalRecord(
        localEpochMs: Long,
        localCompleted: Boolean,
        localScore: Int,
        cloudEpochMs: Long?,
        cloudCompleted: Boolean,
        cloudScore: Int
    ): Boolean {
        if (cloudEpochMs == null) return true
        if (localCompleted && !cloudCompleted) return true
        if (localScore > cloudScore) return true
        return localEpochMs > cloudEpochMs
    }

    fun buildDocId(itemType: String, itemKey: String): String {
        val sanitized = itemKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return "${itemType.lowercase()}_$sanitized".take(120)
    }
}

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUid(expectedUid: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google or mobile OTP before syncing to cloud.")
        check(uid == expectedUid) { "Active user changed during sync; aborting." }
        return uid
    }

    suspend fun syncWithCloud(
        expectedUid: String,
        userSummary: AuthUserSummary,
        localData: CybernexDashboardData,
        dao: CybernexDao,
        prefsRepo: UserPreferencesRepository
    ): Result<SyncSummary> {
        var currentPath = "users/$expectedUid"
        var currentOp = OperationType.GET
        return try {
            val uid = requireUid(expectedUid)
            val now = System.currentTimeMillis()
            var uploaded = 0
            var downloaded = 0

            // 1. Fetch & merge user profile document
            val userDocRef = db.collection("users").document(uid)
            currentPath = userDocRef.path
            currentOp = OperationType.GET
            val userSnap = userDocRef.get().await()
            val cloudUser = userSnap.toObject(
                UserAccountCloud::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val localPrefs = localData.preferences
            val localDisplayName = localPrefs.learnerName
                .takeIf { it != "CyberLearner" && it.isNotBlank() }
                ?: userSummary.displayName

            if (cloudUser == null) {
                val createModel = UserAccountCloud(
                    userId = uid,
                    displayName = localDisplayName,
                    email = userSummary.email,
                    phoneNumber = userSummary.phoneNumber,
                    learningLevel = localPrefs.selectedLevel.takeIf {
                        it in listOf("Beginner", "Intermediate", "Advanced")
                    } ?: "Beginner",
                    themeMode = localPrefs.themeMode.name,
                    tutorLanguageCode = localPrefs.tutorLanguageCode,
                    tutorVoiceGender = localPrefs.tutorVoiceGender.name,
                    tutorVoiceStyle = localPrefs.tutorVoiceStyle.name,
                    tutorSpeechRate = localPrefs.tutorSpeechRate.toDouble(),
                    totalXp = localData.stats.totalXp.toLong(),
                    updatedAtEpochMs = now
                )
                currentOp = OperationType.CREATE
                userDocRef.set(createModel.toCreateMap()).await()
                uploaded++
            } else {
                // Adopt cloud profile preferences when newer or if local name is still default
                if (localPrefs.learnerName == "CyberLearner" && cloudUser.displayName.isNotBlank()) {
                    prefsRepo.updateLearnerName(cloudUser.displayName)
                    downloaded++
                }
                if (cloudUser.updatedAtEpochMs > 0L && localData.stats.totalXp == 0) {
                    val safeLevel = cloudUser.learningLevel.takeIf {
                        it in listOf("Beginner", "Intermediate", "Advanced")
                    } ?: localPrefs.selectedLevel
                    prefsRepo.updateSelectedLevel(safeLevel)
                    AppThemeMode.entries.firstOrNull { it.name == cloudUser.themeMode }?.let {
                        prefsRepo.updateThemeMode(it)
                    }
                    if (cloudUser.tutorLanguageCode.isNotBlank()) {
                        prefsRepo.updateTutorLanguage(cloudUser.tutorLanguageCode)
                    }
                    TutorVoiceGender.entries.firstOrNull { it.name == cloudUser.tutorVoiceGender }?.let {
                        prefsRepo.updateTutorVoiceGender(it)
                    }
                    TutorVoiceStyle.entries.firstOrNull { it.name == cloudUser.tutorVoiceStyle }?.let {
                        prefsRepo.updateTutorVoiceStyle(it)
                    }
                    prefsRepo.updateTutorSpeechRate(cloudUser.tutorSpeechRate.toFloat())
                }

                // Always update summary metadata preserving createdAt
                val updateModel = UserAccountCloud(
                    userId = uid,
                    displayName = localDisplayName,
                    email = userSummary.email ?: cloudUser.email,
                    phoneNumber = userSummary.phoneNumber ?: cloudUser.phoneNumber,
                    learningLevel = localPrefs.selectedLevel.takeIf {
                        it in listOf("Beginner", "Intermediate", "Advanced")
                    } ?: "Beginner",
                    themeMode = localPrefs.themeMode.name,
                    tutorLanguageCode = localPrefs.tutorLanguageCode,
                    tutorVoiceGender = localPrefs.tutorVoiceGender.name,
                    tutorVoiceStyle = localPrefs.tutorVoiceStyle.name,
                    tutorSpeechRate = localPrefs.tutorSpeechRate.toDouble(),
                    totalXp = max(localData.stats.totalXp.toLong(), cloudUser.totalXp),
                    updatedAtEpochMs = now
                )
                currentOp = OperationType.UPDATE
                userDocRef.update(updateModel.toUpdateMap()).await()
                uploaded++
            }

            // 2. Fetch cloud progress subcollection (list query strictly scoped under users/{uid})
            val progressCol = userDocRef.collection("progress")
            currentPath = progressCol.path
            currentOp = OperationType.LIST
            val progressSnap = progressCol.get().await()
            val cloudItems = progressSnap.toObjects(
                ProgressItemCloud::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).associateBy { it.id }

            // 3. Merge Lessons
            for ((docId, item) in cloudItems.filterValues { it.itemType == "LESSON" }) {
                val local = localData.lessonProgressMap[item.itemKey]
                if (CloudMergeLogic.shouldAcceptCloudRecord(
                        localEpochMs = local?.completedAt,
                        localCompleted = local?.completed == true,
                        localScore = local?.quizScore ?: 0,
                        cloudEpochMs = item.updatedAtEpochMs,
                        cloudCompleted = item.completed,
                        cloudScore = item.score.toInt()
                    )
                ) {
                    dao.upsertLessonProgress(
                        LessonProgressEntity(
                            lessonId = item.itemKey,
                            completed = item.completed,
                            quizScore = item.score.toInt(),
                            totalQuestions = item.secondaryValue.toInt().coerceAtLeast(1),
                            completedAt = item.eventEpochMs
                        )
                    )
                    downloaded++
                }
                val _unused = docId
            }

            for ((lessonId, local) in localData.lessonProgressMap) {
                val docId = CloudMergeLogic.buildDocId("LESSON", lessonId)
                val cloud = cloudItems[docId]
                if (CloudMergeLogic.shouldPushLocalRecord(
                        localEpochMs = local.completedAt,
                        localCompleted = local.completed,
                        localScore = local.quizScore,
                        cloudEpochMs = cloud?.updatedAtEpochMs,
                        cloudCompleted = cloud?.completed == true,
                        cloudScore = cloud?.score?.toInt() ?: 0
                    )
                ) {
                    val payload = ProgressItemCloud(
                        userId = uid,
                        itemType = "LESSON",
                        itemKey = lessonId,
                        completed = local.completed,
                        score = local.quizScore.toLong(),
                        secondaryValue = local.totalQuestions.toLong(),
                        tertiaryValue = 0L,
                        title = lessonId,
                        subtitle = "Theory Lesson",
                        eventEpochMs = local.completedAt,
                        updatedAtEpochMs = local.completedAt
                    )
                    currentPath = "${progressCol.path}/$docId"
                    if (cloud == null) {
                        currentOp = OperationType.CREATE
                        progressCol.document(docId).set(payload.toCreateMap()).await()
                    } else {
                        currentOp = OperationType.UPDATE
                        progressCol.document(docId).update(payload.toUpdateMap()).await()
                    }
                    uploaded++
                }
            }

            // 4. Merge Practical Labs
            for ((_, item) in cloudItems.filterValues { it.itemType == "LAB" }) {
                val local = localData.labProgressMap[item.itemKey]
                if (CloudMergeLogic.shouldAcceptCloudRecord(
                        localEpochMs = local?.completedAt,
                        localCompleted = local?.completed == true,
                        localScore = local?.bestScore ?: 0,
                        cloudEpochMs = item.updatedAtEpochMs,
                        cloudCompleted = item.completed,
                        cloudScore = item.score.toInt()
                    )
                ) {
                    dao.upsertLabProgress(
                        LabProgressEntity(
                            labId = item.itemKey,
                            completed = item.completed,
                            bestScore = item.score.toInt(),
                            challengesSolved = item.secondaryValue.toInt(),
                            totalChallenges = item.tertiaryValue.toInt().coerceAtLeast(1),
                            completedAt = item.eventEpochMs
                        )
                    )
                    downloaded++
                }
            }

            for ((labId, local) in localData.labProgressMap) {
                val docId = CloudMergeLogic.buildDocId("LAB", labId)
                val cloud = cloudItems[docId]
                if (CloudMergeLogic.shouldPushLocalRecord(
                        localEpochMs = local.completedAt,
                        localCompleted = local.completed,
                        localScore = local.bestScore,
                        cloudEpochMs = cloud?.updatedAtEpochMs,
                        cloudCompleted = cloud?.completed == true,
                        cloudScore = cloud?.score?.toInt() ?: 0
                    )
                ) {
                    val payload = ProgressItemCloud(
                        userId = uid,
                        itemType = "LAB",
                        itemKey = labId,
                        completed = local.completed,
                        score = local.bestScore.toLong(),
                        secondaryValue = local.challengesSolved.toLong(),
                        tertiaryValue = local.totalChallenges.toLong(),
                        title = labId,
                        subtitle = "Practical Lab",
                        eventEpochMs = local.completedAt,
                        updatedAtEpochMs = local.completedAt
                    )
                    currentPath = "${progressCol.path}/$docId"
                    if (cloud == null) {
                        currentOp = OperationType.CREATE
                        progressCol.document(docId).set(payload.toCreateMap()).await()
                    } else {
                        currentOp = OperationType.UPDATE
                        progressCol.document(docId).update(payload.toUpdateMap()).await()
                    }
                    uploaded++
                }
            }

            // 5. Merge Challenges
            for ((_, item) in cloudItems.filterValues { it.itemType == "CHALLENGE" }) {
                val local = localData.challengeProgressMap[item.itemKey]
                if (CloudMergeLogic.shouldAcceptCloudRecord(
                        localEpochMs = local?.completedAt,
                        localCompleted = local?.completed == true,
                        localScore = local?.score ?: 0,
                        cloudEpochMs = item.updatedAtEpochMs,
                        cloudCompleted = item.completed,
                        cloudScore = item.score.toInt()
                    )
                ) {
                    dao.upsertChallengeProgress(
                        ChallengeProgressEntity(
                            challengeId = item.itemKey,
                            completed = item.completed,
                            score = item.score.toInt(),
                            attempts = item.secondaryValue.toInt().coerceAtLeast(1),
                            completedAt = item.eventEpochMs
                        )
                    )
                    downloaded++
                }
            }

            for ((chId, local) in localData.challengeProgressMap) {
                val docId = CloudMergeLogic.buildDocId("CHALLENGE", chId)
                val cloud = cloudItems[docId]
                if (CloudMergeLogic.shouldPushLocalRecord(
                        localEpochMs = local.completedAt,
                        localCompleted = local.completed,
                        localScore = local.score,
                        cloudEpochMs = cloud?.updatedAtEpochMs,
                        cloudCompleted = cloud?.completed == true,
                        cloudScore = cloud?.score?.toInt() ?: 0
                    )
                ) {
                    val payload = ProgressItemCloud(
                        userId = uid,
                        itemType = "CHALLENGE",
                        itemKey = chId,
                        completed = local.completed,
                        score = local.score.toLong(),
                        secondaryValue = local.attempts.toLong(),
                        tertiaryValue = 0L,
                        title = chId,
                        subtitle = "Cyber Challenge",
                        eventEpochMs = local.completedAt,
                        updatedAtEpochMs = local.completedAt
                    )
                    currentPath = "${progressCol.path}/$docId"
                    if (cloud == null) {
                        currentOp = OperationType.CREATE
                        progressCol.document(docId).set(payload.toCreateMap()).await()
                    } else {
                        currentOp = OperationType.UPDATE
                        progressCol.document(docId).update(payload.toUpdateMap()).await()
                    }
                    uploaded++
                }
            }

            // 6. Merge Bookmarks (additive union)
            val localBookmarks = localData.bookmarks.associateBy { it.itemId }
            for ((_, item) in cloudItems.filterValues { it.itemType == "BOOKMARK" }) {
                if (!localBookmarks.containsKey(item.itemKey)) {
                    dao.insertBookmark(
                        BookmarkEntity(
                            itemId = item.itemKey,
                            itemType = item.subtitle.substringBefore("|").ifBlank { "LESSON" },
                            title = item.title,
                            subtitle = item.subtitle.substringAfter("|", ""),
                            createdAt = item.eventEpochMs
                        )
                    )
                    downloaded++
                }
            }
            for (bm in localData.bookmarks) {
                val docId = CloudMergeLogic.buildDocId("BOOKMARK", bm.itemId)
                if (!cloudItems.containsKey(docId)) {
                    val payload = ProgressItemCloud(
                        userId = uid,
                        itemType = "BOOKMARK",
                        itemKey = bm.itemId,
                        completed = true,
                        score = 0L,
                        secondaryValue = 0L,
                        tertiaryValue = 0L,
                        title = bm.title,
                        subtitle = "${bm.itemType}|${bm.subtitle}",
                        eventEpochMs = bm.createdAt,
                        updatedAtEpochMs = bm.createdAt
                    )
                    currentPath = "${progressCol.path}/$docId"
                    currentOp = OperationType.CREATE
                    progressCol.document(docId).set(payload.toCreateMap()).await()
                    uploaded++
                }
            }

            // 7. Merge Certificates (never lose earned certificates)
            val localCertsByPath = localData.certificates.associateBy { it.pathKey }
            for ((_, item) in cloudItems.filterValues { it.itemType == "CERTIFICATE" }) {
                if (!localCertsByPath.containsKey(item.itemKey)) {
                    dao.insertCertificate(
                        CertificateEntity(
                            certRef = item.title.ifBlank { "CG-${uid.take(6).uppercase()}" },
                            pathKey = item.itemKey,
                            learnerName = localDisplayName,
                            learningPath = item.subtitle,
                            issuedAt = item.eventEpochMs
                        )
                    )
                    downloaded++
                }
            }
            for (cert in localData.certificates) {
                val docId = CloudMergeLogic.buildDocId("CERTIFICATE", cert.pathKey)
                if (!cloudItems.containsKey(docId)) {
                    val payload = ProgressItemCloud(
                        userId = uid,
                        itemType = "CERTIFICATE",
                        itemKey = cert.pathKey,
                        completed = true,
                        score = 100L,
                        secondaryValue = 0L,
                        tertiaryValue = 0L,
                        title = cert.certRef,
                        subtitle = cert.learningPath,
                        eventEpochMs = cert.issuedAt,
                        updatedAtEpochMs = cert.issuedAt
                    )
                    currentPath = "${progressCol.path}/$docId"
                    currentOp = OperationType.CREATE
                    progressCol.document(docId).set(payload.toCreateMap()).await()
                    uploaded++
                }
            }

            // 8. Merge Shared Learning Memory (recent non-sensitive mistake summaries)
            val localMistakeIds = localData.recentMistakes.associateBy { it.id }
            for ((_, item) in cloudItems.filterValues { it.itemType == "MEMORY" }) {
                if (!localMistakeIds.containsKey(item.itemKey)) {
                    dao.insertStudentMistake(
                        com.example.data.local.StudentMistakeEntity(
                            id = item.itemKey,
                            sourceType = "CLOUD_SYNC",
                            topicTitle = item.title,
                            questionPrompt = "",
                            studentAnswer = "",
                            verdict = "NEEDS_CORRECTION",
                            summaryFeedback = item.subtitle,
                            timestamp = item.eventEpochMs
                        )
                    )
                    downloaded++
                }
            }
            for (mistake in localData.recentMistakes.take(10)) {
                val docId = CloudMergeLogic.buildDocId("MEMORY", mistake.id)
                if (!cloudItems.containsKey(docId)) {
                    val payload = ProgressItemCloud(
                        userId = uid,
                        itemType = "MEMORY",
                        itemKey = mistake.id.take(80),
                        completed = false,
                        score = 0L,
                        secondaryValue = 0L,
                        tertiaryValue = 0L,
                        title = mistake.topicTitle.take(140),
                        subtitle = mistake.summaryFeedback.take(240),
                        eventEpochMs = mistake.timestamp,
                        updatedAtEpochMs = mistake.timestamp
                    )
                    currentPath = "${progressCol.path}/$docId"
                    currentOp = OperationType.CREATE
                    progressCol.document(docId).set(payload.toCreateMap()).await()
                    uploaded++
                }
            }

            // 9. Merge Video Theory Watch Progress & Quiz Scores
            for ((_, item) in cloudItems.filterValues { it.itemType == "VIDEO" }) {
                val local = localData.videoProgressMap[item.itemKey]
                if (CloudMergeLogic.shouldAcceptCloudRecord(
                        localEpochMs = local?.updatedAt,
                        localCompleted = local?.completed == true,
                        localScore = local?.quizScore ?: 0,
                        cloudEpochMs = item.updatedAtEpochMs,
                        cloudCompleted = item.completed,
                        cloudScore = item.score.toInt()
                    )
                ) {
                    dao.upsertVideoProgress(
                        VideoProgressEntity(
                            videoId = item.itemKey,
                            completed = item.completed,
                            lastPositionMs = item.secondaryValue.coerceAtLeast(0L) * 1000L,
                            durationMs = item.tertiaryValue.coerceAtLeast(0L) * 1000L,
                            quizScore = item.score.toInt(),
                            totalQuestions = 1,
                            updatedAt = item.eventEpochMs
                        )
                    )
                    downloaded++
                }
            }
            for ((videoId, local) in localData.videoProgressMap) {
                val docId = CloudMergeLogic.buildDocId("VIDEO", videoId)
                val cloud = cloudItems[docId]
                if (CloudMergeLogic.shouldPushLocalRecord(
                        localEpochMs = local.updatedAt,
                        localCompleted = local.completed,
                        localScore = local.quizScore,
                        cloudEpochMs = cloud?.updatedAtEpochMs,
                        cloudCompleted = cloud?.completed == true,
                        cloudScore = cloud?.score?.toInt() ?: 0
                    )
                ) {
                    val payload = ProgressItemCloud(
                        userId = uid,
                        itemType = "VIDEO",
                        itemKey = videoId,
                        completed = local.completed,
                        score = local.quizScore.toLong(),
                        secondaryValue = (local.lastPositionMs / 1000L).coerceIn(0L, 100_000L),
                        tertiaryValue = (local.durationMs / 1000L).coerceIn(0L, 100_000L),
                        title = videoId,
                        subtitle = "Video Theory",
                        eventEpochMs = local.updatedAt,
                        updatedAtEpochMs = local.updatedAt
                    )
                    currentPath = "${progressCol.path}/$docId"
                    if (cloud == null) {
                        currentOp = OperationType.CREATE
                        progressCol.document(docId).set(payload.toCreateMap()).await()
                    } else {
                        currentOp = OperationType.UPDATE
                        progressCol.document(docId).update(payload.toUpdateMap()).await()
                    }
                    uploaded++
                }
            }

            Result.success(
                SyncSummary(
                    uploadedCount = uploaded,
                    downloadedCount = downloaded,
                    lastSyncEpochMs = now
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, currentPath)
            Result.failure(e)
        }
    }

    /**
     * Fetches administrator-managed educational video streams from /video_library.
     * Returns empty map cleanly if offline or if no admin entries have been published yet.
     */
    suspend fun fetchAdminVideoLibrary(): Map<String, AdminVideoMetadata> {
        return try {
            val snap = db.collection("video_library").get().await()
            snap.documents.mapNotNull { doc ->
                val isActive = doc.getBoolean("isActive") ?: true
                val streamUrl = doc.getString("streamUrl")?.trim()?.takeIf {
                    it.startsWith("https://", ignoreCase = true)
                }
                if (!isActive || streamUrl == null) null
                else {
                    doc.id to AdminVideoMetadata(
                        videoId = doc.id,
                        streamUrl = streamUrl,
                        captionsUrl = doc.getString("captionsUrl")?.trim()?.takeIf {
                            it.startsWith("https://", ignoreCase = true)
                        },
                        licenseLabel = doc.getString("licenseLabel") ?: "Authorized Educational Video",
                        isActive = true
                    )
                }
            }.toMap()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
