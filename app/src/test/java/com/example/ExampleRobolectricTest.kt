package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CybernexRepository
import com.example.data.local.CybernexDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.domain.PracticalLabsCurriculum
import com.example.domain.TheoryCurriculum
import com.example.domain.VideoCurriculumCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appName_matchesCyberGuard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Cyber Guard", context.getString(R.string.app_name))
    }

    @Test
    fun repository_persistsProgressBookmarksAndCertificates() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CybernexDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(context)
        val repo = CybernexRepository(db.cybernexDao(), prefs)

        try {
            TheoryCurriculum.lessons.forEach { lesson ->
                repo.recordLessonCompletion(lesson.id, lesson.title, 3, 3, "CyberTester")
            }
            val firstLab = PracticalLabsCurriculum.labs.first()
            repo.recordLabCompletion(firstLab.id, firstLab.title, 100, 3, 3, "CyberTester")
            repo.toggleBookmark(firstLab.id, "LAB", firstLab.title, firstLab.subtitle, false)

            val firstVideo = VideoCurriculumCatalog.videos.first()
            repo.saveVideoWatchProgress(firstVideo.id, 120_000L, 480_000L, null)
            repo.recordVideoQuizCompletion(firstVideo.id, firstVideo.title, 2, 2, null)
            repo.recordStudentMistake(
                sourceType = "QUIZ",
                topicTitle = "DNS Fundamentals",
                questionPrompt = "What port does DNS use?",
                studentAnswer = "Port 21",
                verdict = "NEEDS_CORRECTION",
                summaryFeedback = "Port 21 is FTP; DNS uses port 53."
            )

            val snapshot = repo.dashboardDataFlow.first()
            assertEquals(10, snapshot.stats.completedLessonsCount)
            assertEquals(100, snapshot.stats.theoryProgressPercent)
            assertEquals(1, snapshot.stats.completedLabsCount)
            assertEquals(1, snapshot.videoProgressMap.values.count { it.completed })
            assertEquals(1, snapshot.recentMistakes.size)
            assertEquals(1, snapshot.bookmarks.size)
            assertTrue(snapshot.certificates.any { it.pathKey == "THEORY_TRACK" })

            repo.clearLearningMemory()
            val afterMemoryClear = repo.dashboardDataFlow.first()
            assertEquals(0, afterMemoryClear.recentMistakes.size)
            assertEquals(1, afterMemoryClear.videoProgressMap.values.count { it.completed })

            repo.resetAllProgress()
            val afterReset = repo.dashboardDataFlow.first()
            assertEquals(0, afterReset.stats.completedLessonsCount)
            assertEquals(0, afterReset.stats.completedLabsCount)
            assertEquals(0, afterReset.videoProgressMap.values.count { it.completed })
            assertEquals(0, afterReset.bookmarks.size)
            assertEquals(0, afterReset.certificates.size)
        } finally {
            db.close()
        }
    }

    @Test
    fun navigationTabs_andTutorAccountFlows_renderCleanly() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("CYBER GUARD").assertIsDisplayed()

        // Navigate to 4D AI Tutors from Home
        composeRule.onNodeWithTag("home_ai_tutor_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("4D AI Tutors").assertIsDisplayed()
        composeRule.onNodeWithTag("tutor_classroom_board").assertIsDisplayed()
        composeRule.onNodeWithTag("tutor_new_chat").assertIsDisplayed()
        composeRule.onNodeWithTag("tutor_clear_chat").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_tutor_input").assertIsDisplayed()

        // Navigate back to Home -> Account & Cloud Sync
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_account_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Account & Cloud Sync").assertIsDisplayed()
        composeRule.onNodeWithTag("account_auth_lazy_list")
            .performScrollToNode(hasTestTag("google_sign_in_button"))
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
        composeRule.onNodeWithTag("account_auth_lazy_list")
            .performScrollToNode(hasTestTag("send_otp_button"))
        composeRule.onNodeWithTag("send_otp_button").assertIsDisplayed()

        // Back to Home and exercise bottom navigation + Lesson Ask Your Tutor + Video Theory
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_learn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Theory Foundations (20%)").assertIsDisplayed()
        composeRule.onNodeWithTag("lesson_card_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lesson_ask_tutor_button").assertIsDisplayed()

        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learn_tab_videos").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("video_card_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("video_theory_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("video_theory_screen")
            .performScrollToNode(hasTestTag("video_pause_ask_card"))
        composeRule.onNodeWithTag("video_pause_ask_card").assertIsDisplayed()
        composeRule.onNodeWithTag("video_theory_screen")
            .performScrollToNode(hasTestTag("video_ai_question_input"))
        composeRule.onNodeWithTag("video_ai_question_input").assertIsDisplayed()

        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_labs").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Practical Labs (80%)").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_challenges").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cyber Challenges").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_lazy_list")
            .performScrollToNode(hasTestTag("profile_settings_row"))
        composeRule.onNodeWithTag("profile_settings_row").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_name_input").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_list")
            .performScrollToNode(hasTestTag("settings_clear_memory_button"))
        composeRule.onNodeWithTag("settings_clear_memory_button").assertIsDisplayed()
    }
}
