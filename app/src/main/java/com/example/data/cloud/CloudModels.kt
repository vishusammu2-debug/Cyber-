package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccountCloud(
    val userId: String = "",
    val displayName: String = "CyberLearner",
    val email: String? = null,
    val phoneNumber: String? = null,
    val learningLevel: String = "Beginner",
    val themeMode: String = "DARK",
    val tutorLanguageCode: String = "auto",
    val tutorVoiceGender: String = "FEMALE",
    val tutorVoiceStyle: String = "CLEAR_TEACHER",
    val tutorSpeechRate: Double = 1.0,
    val totalXp: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to userId,
            "displayName" to displayName.take(40).ifBlank { "CyberLearner" },
            "email" to email?.takeIf { it.isNotBlank() }?.take(120),
            "phoneNumber" to phoneNumber?.takeIf { it.isNotBlank() }?.take(24),
            "learningLevel" to learningLevel,
            "themeMode" to themeMode,
            "tutorLanguageCode" to tutorLanguageCode.take(16).ifBlank { "auto" },
            "tutorVoiceGender" to tutorVoiceGender,
            "tutorVoiceStyle" to tutorVoiceStyle,
            "tutorSpeechRate" to tutorSpeechRate.coerceIn(0.5, 2.0),
            "totalXp" to totalXp.coerceAtLeast(0L),
            "updatedAtEpochMs" to updatedAtEpochMs.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "displayName" to displayName.take(40).ifBlank { "CyberLearner" },
            "email" to email?.takeIf { it.isNotBlank() }?.take(120),
            "phoneNumber" to phoneNumber?.takeIf { it.isNotBlank() }?.take(24),
            "learningLevel" to learningLevel,
            "themeMode" to themeMode,
            "tutorLanguageCode" to tutorLanguageCode.take(16).ifBlank { "auto" },
            "tutorVoiceGender" to tutorVoiceGender,
            "tutorVoiceStyle" to tutorVoiceStyle,
            "tutorSpeechRate" to tutorSpeechRate.coerceIn(0.5, 2.0),
            "totalXp" to totalXp.coerceAtLeast(0L),
            "updatedAtEpochMs" to updatedAtEpochMs.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class ProgressItemCloud(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "LESSON",
    val itemKey: String = "",
    val completed: Boolean = false,
    val score: Long = 0L,
    val secondaryValue: Long = 0L,
    val tertiaryValue: Long = 0L,
    val title: String = "",
    val subtitle: String = "",
    val eventEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "itemType" to itemType,
        "itemKey" to itemKey.take(80),
        "completed" to completed,
        "score" to score.coerceIn(0L, 100_000L),
        "secondaryValue" to secondaryValue.coerceIn(0L, 100_000L),
        "tertiaryValue" to tertiaryValue.coerceIn(0L, 100_000L),
        "title" to title.take(140),
        "subtitle" to subtitle.take(240),
        "eventEpochMs" to eventEpochMs.coerceAtLeast(0L),
        "updatedAtEpochMs" to updatedAtEpochMs.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "completed" to completed,
        "score" to score.coerceIn(0L, 100_000L),
        "secondaryValue" to secondaryValue.coerceIn(0L, 100_000L),
        "tertiaryValue" to tertiaryValue.coerceIn(0L, 100_000L),
        "title" to title.take(140),
        "subtitle" to subtitle.take(240),
        "eventEpochMs" to eventEpochMs.coerceAtLeast(0L),
        "updatedAtEpochMs" to updatedAtEpochMs.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
