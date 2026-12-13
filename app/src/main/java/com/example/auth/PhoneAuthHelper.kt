package com.example.auth

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

private const val TAG = "PhoneAuthHelper"
private const val OTP_RESEND_COOLDOWN_MS = 60_000L
private const val OTP_EXPIRY_MS = 300_000L

class PhoneAuthHelper {

    private var lastResendToken: PhoneAuthProvider.ForceResendingToken? = null

    fun startPhoneVerification(
        context: Context,
        phoneE164: String,
        isResend: Boolean = false,
        onStateChange: (PhoneVerificationState) -> Unit
    ) {
        val activity = context.findActivity()
        if (activity == null) {
            onStateChange(
                PhoneVerificationState.Error(
                    "Unable to launch mobile verification from a non-Activity context."
                )
            )
            return
        }

        onStateChange(PhoneVerificationState.SendingCode)

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Auto-retrieval or instant verification on device
                onStateChange(PhoneVerificationState.Verifying)
                signInOrLinkWithCredential(
                    credential = credential,
                    fallbackPhone = phoneE164,
                    onStateChange = onStateChange
                )
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w(TAG, "Phone verification failed: ${e.message}", e)
                val friendly = mapFirebasePhoneError(e)
                onStateChange(PhoneVerificationState.Error(friendly))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                lastResendToken = token
                val now = System.currentTimeMillis()
                onStateChange(
                    PhoneVerificationState.CodeSent(
                        verificationId = verificationId,
                        phoneE164 = phoneE164,
                        expiresAtMs = now + OTP_EXPIRY_MS,
                        resendAvailableAtMs = now + OTP_RESEND_COOLDOWN_MS
                    )
                )
            }
        }

        try {
            val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
                .setPhoneNumber(phoneE164)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)

            if (isResend && lastResendToken != null) {
                builder.setForceResendingToken(lastResendToken!!)
            }
            PhoneAuthProvider.verifyPhoneNumber(builder.build())
        } catch (e: Exception) {
            Log.e(TAG, "verifyPhoneNumber threw exception", e)
            onStateChange(PhoneVerificationState.Error(mapFirebasePhoneError(e)))
        }
    }

    suspend fun verifyOtpCode(
        verificationId: String,
        otpCode: String,
        phoneE164: String,
        expiresAtMs: Long
    ): PhoneVerificationState {
        val cleanOtp = otpCode.filter { it.isDigit() }
        if (cleanOtp.length != 6) {
            return PhoneVerificationState.Error("Enter the 6-digit OTP sent via SMS.")
        }
        if (System.currentTimeMillis() > expiresAtMs) {
            return PhoneVerificationState.Error("This OTP has expired. Tap Resend OTP to request a new code.")
        }

        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
            val currentUser = Firebase.auth.currentUser
            if (currentUser != null && currentUser.phoneNumber.isNullOrBlank()) {
                try {
                    currentUser.linkWithCredential(credential).await()
                } catch (_: FirebaseAuthUserCollisionException) {
                    Firebase.auth.signInWithCredential(credential).await()
                }
            } else {
                Firebase.auth.signInWithCredential(credential).await()
            }
            val verifiedNumber = Firebase.auth.currentUser?.phoneNumber ?: phoneE164
            PhoneVerificationState.Verified(verifiedNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "OTP verification failed", e)
            PhoneVerificationState.Error(mapFirebasePhoneError(e))
        }
    }

    private fun signInOrLinkWithCredential(
        credential: PhoneAuthCredential,
        fallbackPhone: String,
        onStateChange: (PhoneVerificationState) -> Unit
    ) {
        val currentUser = Firebase.auth.currentUser
        val task = if (currentUser != null && currentUser.phoneNumber.isNullOrBlank()) {
            currentUser.linkWithCredential(credential)
        } else {
            Firebase.auth.signInWithCredential(credential)
        }
        task.addOnSuccessListener {
            val number = Firebase.auth.currentUser?.phoneNumber ?: fallbackPhone
            onStateChange(PhoneVerificationState.Verified(number))
        }.addOnFailureListener { e ->
            if (e is FirebaseAuthUserCollisionException) {
                Firebase.auth.signInWithCredential(credential)
                    .addOnSuccessListener {
                        val number = Firebase.auth.currentUser?.phoneNumber ?: fallbackPhone
                        onStateChange(PhoneVerificationState.Verified(number))
                    }
                    .addOnFailureListener { inner ->
                        onStateChange(PhoneVerificationState.Error(mapFirebasePhoneError(inner)))
                    }
            } else {
                onStateChange(PhoneVerificationState.Error(mapFirebasePhoneError(e)))
            }
        }
    }

    private fun mapFirebasePhoneError(e: Exception): String {
        if (e is FirebaseAuthInvalidCredentialsException) {
            return "Incorrect or invalid OTP / phone number. Please check and try again."
        }
        if (e is FirebaseAuthException) {
            return when (e.errorCode) {
                "ERROR_INVALID_VERIFICATION_CODE" -> "Incorrect OTP code. Please verify the 6 digits and try again."
                "ERROR_SESSION_EXPIRED" -> "OTP expired. Please request a fresh verification code."
                "ERROR_TOO_MANY_REQUESTS", "ERROR_QUOTA_EXCEEDED" ->
                    "SMS quota or rate limit reached. Please wait a bit before requesting another OTP."
                "ERROR_OPERATION_NOT_ALLOWED" ->
                    "Phone Sign-In provider is not yet enabled in Firebase Console for this project. Enable Phone Auth in Firebase Authentication settings or sign in with Google."
                "ERROR_APP_NOT_AUTHORIZED" ->
                    "This app build is not authorized for Phone Auth SMS verification (requires release/Play Integrity or registered SHA fingerprint)."
                else -> e.localizedMessage ?: "Mobile verification failed (${e.errorCode})."
            }
        }
        val msg = e.localizedMessage.orEmpty()
        if ("BILLING_NOT_ENABLED" in msg || "operation is not allowed" in msg.lowercase()) {
            return "SMS Phone Auth requires enabling Phone Sign-In (and SMS quota) in Firebase Console. You can sign in immediately with Google."
        }
        return msg.ifBlank { "Mobile verification unavailable right now. Please try again or use Google Sign-In." }
    }
}
