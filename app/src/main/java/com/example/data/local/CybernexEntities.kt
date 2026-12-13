package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean,
    val quizScore: Int,
    val totalQuestions: Int,
    val completedAt: Long
)

@Entity(tableName = "lab_progress")
data class LabProgressEntity(
    @PrimaryKey val labId: String,
    val completed: Boolean,
    val bestScore: Int,
    val challengesSolved: Int,
    val totalChallenges: Int,
    val completedAt: Long
)

@Entity(tableName = "challenge_progress")
data class ChallengeProgressEntity(
    @PrimaryKey val challengeId: String,
    val completed: Boolean,
    val score: Int,
    val attempts: Int,
    val completedAt: Long
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // LESSON, LAB, CHALLENGE
    val title: String,
    val subtitle: String,
    val createdAt: Long
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val xpEarned: Int,
    val timestamp: Long
)

@Entity(tableName = "certificates")
data class CertificateEntity(
    @PrimaryKey val certRef: String,
    val pathKey: String, // THEORY_TRACK, PRACTICAL_TRACK, FULL_MASTERY
    val learnerName: String,
    val learningPath: String,
    val issuedAt: Long
)

@Entity(tableName = "ai_chat_messages")
data class AiChatMessageEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val isUser: Boolean,
    val text: String,
    val languageLabel: String,
    val topicTitle: String? = null,
    val timestamp: Long
)

@Entity(tableName = "student_mistakes")
data class StudentMistakeEntity(
    @PrimaryKey val id: String,
    val sourceType: String, // QUIZ, KNOWLEDGE_CHECK, CHALLENGE, LAB, VIDEO_QUIZ
    val topicTitle: String,
    val questionPrompt: String,
    val studentAnswer: String,
    val verdict: String, // PARTIALLY_CORRECT, NEEDS_CORRECTION
    val summaryFeedback: String,
    val timestamp: Long
)

@Entity(tableName = "video_progress")
data class VideoProgressEntity(
    @PrimaryKey val videoId: String,
    val completed: Boolean,
    val lastPositionMs: Long,
    val durationMs: Long,
    val quizScore: Int,
    val totalQuestions: Int,
    val updatedAt: Long
)
