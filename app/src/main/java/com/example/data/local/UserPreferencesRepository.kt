package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.cybernexDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cybernex_preferences"
)

enum class TutorVoiceGender(val label: String) {
    FEMALE("Female Teacher"),
    MALE("Male Teacher")
}

enum class TutorVoiceStyle(val label: String, val pitch: Float) {
    CLEAR_TEACHER("Clear & Confident", 1.0f),
    WARM_MENTOR("Warm & Patient", 0.95f),
    CONCISE_COACH("Energetic Coach", 1.05f)
}

data class UserPreferences(
    val learnerName: String = "CyberLearner",
    val selectedLevel: String = "Beginner",
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val reduceMotion: Boolean = false,
    val dailyChallengeCompletedDate: String = "",
    val tutorLanguageCode: String = "auto",
    val tutorScriptVariant: String = "Default",
    val tutorVoiceGender: TutorVoiceGender = TutorVoiceGender.FEMALE,
    val tutorVoiceStyle: TutorVoiceStyle = TutorVoiceStyle.CLEAR_TEACHER,
    val tutorSpeechRate: Float = 1.0f,
    val lowEndClassroomMode: Boolean = false,
    val aiAutoSpeak: Boolean = false,
    val activeAiSessionId: String = "session_primary"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LEARNER_NAME = stringPreferencesKey("learner_name")
        val SELECTED_LEVEL = stringPreferencesKey("selected_level")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val DAILY_CHALLENGE_DATE = stringPreferencesKey("daily_challenge_date")
        val TUTOR_LANGUAGE_CODE = stringPreferencesKey("tutor_language_code")
        val TUTOR_SCRIPT_VARIANT = stringPreferencesKey("tutor_script_variant")
        val TUTOR_VOICE_GENDER = stringPreferencesKey("tutor_voice_gender")
        val TUTOR_VOICE_STYLE = stringPreferencesKey("tutor_voice_style")
        val TUTOR_SPEECH_RATE = floatPreferencesKey("tutor_speech_rate")
        val LOW_END_CLASSROOM = booleanPreferencesKey("low_end_classroom")
        val AI_AUTO_SPEAK = booleanPreferencesKey("ai_auto_speak")
        val ACTIVE_AI_SESSION_ID = stringPreferencesKey("active_ai_session_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.cybernexDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val modeName = prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK.name
            val themeMode = AppThemeMode.entries.firstOrNull { it.name == modeName }
                ?: AppThemeMode.DARK
            val genderName = prefs[Keys.TUTOR_VOICE_GENDER] ?: TutorVoiceGender.FEMALE.name
            val voiceGender = TutorVoiceGender.entries.firstOrNull { it.name == genderName }
                ?: TutorVoiceGender.FEMALE
            val styleName = prefs[Keys.TUTOR_VOICE_STYLE] ?: TutorVoiceStyle.CLEAR_TEACHER.name
            val voiceStyle = TutorVoiceStyle.entries.firstOrNull { it.name == styleName }
                ?: TutorVoiceStyle.CLEAR_TEACHER
            val rate = (prefs[Keys.TUTOR_SPEECH_RATE] ?: 1.0f).coerceIn(0.65f, 1.45f)

            UserPreferences(
                learnerName = prefs[Keys.LEARNER_NAME]?.takeIf { it.isNotBlank() } ?: "CyberLearner",
                selectedLevel = prefs[Keys.SELECTED_LEVEL] ?: "Beginner",
                themeMode = themeMode,
                reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
                dailyChallengeCompletedDate = prefs[Keys.DAILY_CHALLENGE_DATE] ?: "",
                tutorLanguageCode = prefs[Keys.TUTOR_LANGUAGE_CODE] ?: "auto",
                tutorScriptVariant = prefs[Keys.TUTOR_SCRIPT_VARIANT] ?: "Default",
                tutorVoiceGender = voiceGender,
                tutorVoiceStyle = voiceStyle,
                tutorSpeechRate = rate,
                lowEndClassroomMode = prefs[Keys.LOW_END_CLASSROOM] ?: false,
                aiAutoSpeak = prefs[Keys.AI_AUTO_SPEAK] ?: false,
                activeAiSessionId = prefs[Keys.ACTIVE_AI_SESSION_ID]?.takeIf { it.isNotBlank() } ?: "session_primary"
            )
        }

    suspend fun updateLearnerName(name: String) {
        val sanitized = name.trim().take(32).ifBlank { "CyberLearner" }
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.LEARNER_NAME] = sanitized
        }
    }

    suspend fun updateSelectedLevel(level: String) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.SELECTED_LEVEL] = level
        }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun updateReduceMotion(enabled: Boolean) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.REDUCE_MOTION] = enabled
        }
    }

    suspend fun markDailyChallengeDone(dateKey: String) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.DAILY_CHALLENGE_DATE] = dateKey
        }
    }

    suspend fun updateTutorLanguage(code: String) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.TUTOR_LANGUAGE_CODE] = code
        }
    }

    suspend fun updateTutorScriptVariant(variant: String) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.TUTOR_SCRIPT_VARIANT] = variant
        }
    }

    suspend fun updateTutorVoiceGender(gender: TutorVoiceGender) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.TUTOR_VOICE_GENDER] = gender.name
        }
    }

    suspend fun updateTutorVoiceStyle(style: TutorVoiceStyle) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.TUTOR_VOICE_STYLE] = style.name
        }
    }

    suspend fun updateTutorSpeechRate(rate: Float) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.TUTOR_SPEECH_RATE] = rate.coerceIn(0.65f, 1.45f)
        }
    }

    suspend fun updateLowEndClassroomMode(enabled: Boolean) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.LOW_END_CLASSROOM] = enabled
        }
    }

    suspend fun updateAiAutoSpeak(enabled: Boolean) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.AI_AUTO_SPEAK] = enabled
        }
    }

    suspend fun updateActiveAiSessionId(sessionId: String) {
        context.cybernexDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_AI_SESSION_ID] = sessionId.ifBlank { "session_primary" }
        }
    }

    suspend fun resetAllPreferences() {
        context.cybernexDataStore.edit { prefs ->
            prefs.remove(Keys.DAILY_CHALLENGE_DATE)
            prefs[Keys.SELECTED_LEVEL] = "Beginner"
        }
    }
}
