package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        LabProgressEntity::class,
        ChallengeProgressEntity::class,
        BookmarkEntity::class,
        ActivityLogEntity::class,
        CertificateEntity::class,
        AiChatMessageEntity::class,
        StudentMistakeEntity::class,
        VideoProgressEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class CybernexDatabase : RoomDatabase() {
    abstract fun cybernexDao(): CybernexDao

    companion object {
        @Volatile
        private var INSTANCE: CybernexDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_chat_messages` (
                        `id` TEXT NOT NULL,
                        `sessionId` TEXT NOT NULL,
                        `isUser` INTEGER NOT NULL,
                        `text` TEXT NOT NULL,
                        `languageLabel` TEXT NOT NULL,
                        `topicTitle` TEXT,
                        `timestamp` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `student_mistakes` (
                        `id` TEXT NOT NULL,
                        `sourceType` TEXT NOT NULL,
                        `topicTitle` TEXT NOT NULL,
                        `questionPrompt` TEXT NOT NULL,
                        `studentAnswer` TEXT NOT NULL,
                        `verdict` TEXT NOT NULL,
                        `summaryFeedback` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `video_progress` (
                        `videoId` TEXT NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `lastPositionMs` INTEGER NOT NULL,
                        `durationMs` INTEGER NOT NULL,
                        `quizScore` INTEGER NOT NULL,
                        `totalQuestions` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`videoId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): CybernexDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CybernexDatabase::class.java,
                    "cybernex_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
