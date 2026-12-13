package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CybernexDao {

    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE completed = 1")
    suspend fun getCompletedLessonCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LessonProgressEntity)

    @Query("SELECT * FROM lab_progress")
    fun observeLabProgress(): Flow<List<LabProgressEntity>>

    @Query("SELECT COUNT(*) FROM lab_progress WHERE completed = 1")
    suspend fun getCompletedLabCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLabProgress(entity: LabProgressEntity)

    @Query("SELECT * FROM challenge_progress")
    fun observeChallengeProgress(): Flow<List<ChallengeProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallengeProgress(entity: ChallengeProgressEntity)

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE itemId = :itemId")
    suspend fun deleteBookmark(itemId: String)

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 30")
    fun observeRecentActivity(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(log: ActivityLogEntity)

    @Query("SELECT * FROM certificates ORDER BY issuedAt DESC")
    fun observeCertificates(): Flow<List<CertificateEntity>>

    @Query("SELECT * FROM certificates WHERE pathKey = :pathKey LIMIT 1")
    suspend fun getCertificateByPath(pathKey: String): CertificateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(cert: CertificateEntity)

    // --- Shared AI Brain Learning Memory & Chat History ---

    @Query("SELECT * FROM ai_chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun observeChatSession(sessionId: String): Flow<List<AiChatMessageEntity>>

    @Query("SELECT * FROM ai_chat_messages ORDER BY timestamp DESC LIMIT 40")
    suspend fun getRecentChatMessages(): List<AiChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: AiChatMessageEntity)

    @Query("DELETE FROM ai_chat_messages WHERE sessionId = :sessionId")
    suspend fun clearChatSession(sessionId: String)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearAllChatMessages()

    @Query("SELECT * FROM student_mistakes ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentMistakes(): Flow<List<StudentMistakeEntity>>

    @Query("SELECT * FROM student_mistakes ORDER BY timestamp DESC LIMIT 10")
    suspend fun getRecentMistakesOnce(): List<StudentMistakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentMistake(mistake: StudentMistakeEntity)

    @Query("DELETE FROM student_mistakes")
    suspend fun clearAllStudentMistakes()

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessons()

    @Query("DELETE FROM lab_progress")
    suspend fun clearLabs()

    @Query("DELETE FROM challenge_progress")
    suspend fun clearChallenges()

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM activity_logs")
    suspend fun clearActivity()

    @Query("DELETE FROM certificates")
    suspend fun clearCertificates()

    @Query("SELECT * FROM video_progress")
    fun observeVideoProgress(): Flow<List<VideoProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideoProgress(entity: VideoProgressEntity)

    @Query("DELETE FROM video_progress")
    suspend fun clearVideos()
}
