package com.example.auth

import com.google.firebase.auth.FirebaseUser

data class AuthUserSummary(
    val uid: String,
    val displayName: String,
    val email: String?,
    val phoneNumber: String?,
    val photoUrl: String?,
    val creationTimestampMs: Long?,
    val providerIds: List<String>
) {
    companion object {
        fun fromFirebaseUser(user: FirebaseUser): AuthUserSummary {
            val providers = user.providerData
                .map { it.providerId }
                .filter { it != "firebase" }
                .distinct()
            val fallbackName = user.displayName
                ?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                ?: user.phoneNumber
                ?: "Cyber Guard Learner"

            return AuthUserSummary(
                uid = user.uid,
                displayName = fallbackName,
                email = user.email?.takeIf { it.isNotBlank() },
                phoneNumber = user.phoneNumber?.takeIf { it.isNotBlank() },
                photoUrl = user.photoUrl?.toString(),
                creationTimestampMs = user.metadata?.creationTimestamp,
                providerIds = providers
            )
        }
    }
}

data class CountryDialCode(
    val dialCode: String,
    val countryName: String,
    val isoCode: String
)

object SupportedCountryCodes {
    val list: List<CountryDialCode> = listOf(
        CountryDialCode("+91", "India", "IN"),
        CountryDialCode("+1", "United States / Canada", "US"),
        CountryDialCode("+44", "United Kingdom", "GB"),
        CountryDialCode("+65", "Singapore", "SG"),
        CountryDialCode("+971", "United Arab Emirates", "AE"),
        CountryDialCode("+61", "Australia", "AU"),
        CountryDialCode("+49", "Germany", "DE"),
        CountryDialCode("+81", "Japan", "JP")
    )

    fun formatE164(dialCode: String, rawPhone: String): String {
        val cleanDial = if (dialCode.startsWith("+")) dialCode else "+$dialCode"
        val digits = rawPhone.filter { it.isDigit() }
        return "$cleanDial$digits"
    }

    fun validateLocalNumber(dialCode: String, rawPhone: String): String? {
        val digits = rawPhone.filter { it.isDigit() }
        if (digits.isEmpty()) return "Enter your mobile number."
        if (dialCode == "+91" && digits.length != 10) {
            return "Indian mobile numbers (+91) must have 10 digits."
        }
        if (digits.length < 7 || digits.length > 14) {
            return "Enter a valid mobile number (7–14 digits)."
        }
        return null
    }
}

sealed interface PhoneVerificationState {
    data object Idle : PhoneVerificationState
    data object SendingCode : PhoneVerificationState
    data class CodeSent(
        val verificationId: String,
        val phoneE164: String,
        val expiresAtMs: Long,
        val resendAvailableAtMs: Long
    ) : PhoneVerificationState
    data object Verifying : PhoneVerificationState
    data class Verified(val phoneE164: String) : PhoneVerificationState
    data class Error(val message: String) : PhoneVerificationState
}

sealed interface SyncStatus {
    data object LocalOnly : SyncStatus
    data object OfflineQueued : SyncStatus
    data object Syncing : SyncStatus
    data class Synced(val lastSyncEpochMs: Long, val syncedItemsCount: Int) : SyncStatus
    data class Error(val message: String) : SyncStatus
}
