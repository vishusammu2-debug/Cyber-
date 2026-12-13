package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.AuthUserSummary
import com.example.auth.CountryDialCode
import com.example.auth.PhoneAuthHelper
import com.example.auth.PhoneVerificationState
import com.example.auth.SupportedCountryCodes
import com.example.auth.SyncStatus
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.data.CybernexDashboardData
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCybernexVisuals
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountAuthScreen(
    currentUser: AuthUserSummary?,
    dashboardData: CybernexDashboardData,
    isOnline: Boolean,
    syncStatus: SyncStatus,
    onBack: () -> Unit,
    onAuthCompleted: () -> Unit,
    onTriggerSync: () -> Unit,
    onPrepareSignOut: suspend () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val phoneAuthHelper = remember { PhoneAuthHelper() }
    val visuals = LocalCybernexVisuals.current

    var googleLoading by remember { mutableStateOf(false) }
    var googleError by remember { mutableStateOf<String?>(null) }

    var selectedCountry by remember { mutableStateOf(SupportedCountryCodes.list.first()) }
    var showCountryMenu by remember { mutableStateOf(false) }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var phoneState by remember { mutableStateOf<PhoneVerificationState>(PhoneVerificationState.Idle) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(phoneState) {
        if (phoneState is PhoneVerificationState.CodeSent) {
            while (phoneState is PhoneVerificationState.CodeSent) {
                nowMs = System.currentTimeMillis()
                delay(1_000L)
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Sign Out?") },
            text = {
                Text("Signing out ends your cloud session, while all lessons, labs, quizzes, and certificates already saved locally on this device remain safe.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                            onBeforeSignOut = onPrepareSignOut,
                            onSignOutComplete = {}
                        )
                    }
                ) {
                    Text("Sign Out", color = visuals.crimsonAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account & Cloud Sync", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("account_auth_lazy_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Privacy Notice (Never asks for home address or location)
            item {
                SilverCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = visuals.emeraldAccent)
                        Text(
                            text = "Privacy First: CYBER GUARD uses Google OAuth & Firebase Mobile OTP. We never ask for Google passwords, home addresses, or location permissions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Signed-in Profile Card
            if (currentUser != null) {
                item {
                    SilverCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = "Account Profile",
                                modifier = Modifier.size(50.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dashboardData.preferences.learnerName.ifBlank { currentUser.displayName },
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${dashboardData.preferences.selectedLevel} • ${dashboardData.stats.totalXp} XP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = visuals.emeraldAccent
                                )
                                currentUser.creationTimestampMs?.let { ts ->
                                    val formatted = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(ts))
                                    Text(
                                        text = "Member since $formatted",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusPill("Verified", visuals.emeraldAccent, icon = Icons.Filled.CheckCircle)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        if (currentUser.email != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Gmail: ${currentUser.email}", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        if (currentUser.phoneNumber != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Mobile: ${currentUser.phoneNumber}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Cloud Backup & Sync Card
                item {
                    SilverCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val syncIcon = when (syncStatus) {
                                    is SyncStatus.Synced -> Icons.Filled.CloudDone
                                    is SyncStatus.Syncing -> Icons.Filled.CloudSync
                                    is SyncStatus.OfflineQueued -> Icons.Filled.CloudOff
                                    else -> Icons.Filled.Sync
                                }
                                Icon(
                                    syncIcon,
                                    contentDescription = null,
                                    tint = if (syncStatus is SyncStatus.Error) visuals.crimsonAccent else visuals.emeraldAccent
                                )
                                Text("Cloud Backup & Sync", style = MaterialTheme.typography.titleMedium)
                            }
                            StatusPill(
                                text = if (isOnline) "Online" else "Offline",
                                accentColor = if (isOnline) visuals.emeraldAccent else visuals.amberAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val statusText = when (syncStatus) {
                            SyncStatus.LocalOnly -> "Stored locally on device."
                            SyncStatus.OfflineQueued -> "Offline: progress is saved locally and queued to sync automatically when online."
                            SyncStatus.Syncing -> "Syncing lessons, labs, challenges, bookmarks, and certificates..."
                            is SyncStatus.Synced -> {
                                val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date(syncStatus.lastSyncEpochMs))
                                "Last synced at $timeStr (${syncStatus.syncedItemsCount} updates merged safely)."
                            }
                            is SyncStatus.Error -> syncStatus.message
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (syncStatus is SyncStatus.Error) visuals.crimsonAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SilverPrimaryButton(
                            text = if (syncStatus is SyncStatus.Syncing) "Syncing..." else "Sync Progress Now",
                            icon = Icons.Filled.Sync,
                            enabled = isOnline && syncStatus !is SyncStatus.Syncing,
                            onClick = onTriggerSync,
                            modifier = Modifier.fillMaxWidth().testTag("sync_now_button")
                        )
                    }
                }
            }

            // A. Google Account Sign-In / Link
            if (currentUser == null || currentUser.email == null) {
                item {
                    SilverCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (currentUser == null) "A. Sign in with Google" else "Link Google Account",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Uses secure Google Identity Credential Manager. Your Gmail is verified without entering or storing any Google password.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (googleError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = googleError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = visuals.crimsonAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SilverPrimaryButton(
                            text = if (googleLoading) "Connecting to Google..." else "Continue with Google",
                            icon = Icons.Filled.Lock,
                            enabled = !googleLoading && isOnline,
                            onClick = {
                                googleLoading = true
                                googleError = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        googleLoading = false
                                        onAuthCompleted()
                                    },
                                    onAuthError = { msg ->
                                        googleLoading = false
                                        googleError = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { googleLoading = false }
                                )
                            },
                            modifier = Modifier.fillMaxWidth().testTag("google_sign_in_button")
                        )
                        if (googleLoading) {
                            Spacer(modifier = Modifier.height(8.dp))
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        }
                    }
                }
            }

            // B. Mobile Number OTP Verification / Link
            if (currentUser == null || currentUser.phoneNumber == null) {
                item {
                    SilverCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (currentUser == null) "B. Verify Mobile Number (OTP)" else "Link Mobile Number (OTP)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Real SMS verification powered by Firebase Authentication (+91 India & international codes).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                OutlinedButton(
                                    onClick = { showCountryMenu = true },
                                    modifier = Modifier.height(56.dp)
                                ) {
                                    Text("${selectedCountry.isoCode} ${selectedCountry.dialCode}")
                                }
                                DropdownMenu(
                                    expanded = showCountryMenu,
                                    onDismissRequest = { showCountryMenu = false }
                                ) {
                                    SupportedCountryCodes.list.forEach { item: CountryDialCode ->
                                        DropdownMenuItem(
                                            text = { Text("${item.countryName} (${item.dialCode})") },
                                            onClick = {
                                                selectedCountry = item
                                                showCountryMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { raw ->
                                    phoneInput = raw.filter { it.isDigit() }.take(14)
                                },
                                label = { Text("Mobile number") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.weight(1f).testTag("phone_number_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        when (val pState = phoneState) {
                            PhoneVerificationState.Idle, is PhoneVerificationState.Error, is PhoneVerificationState.Verified -> {
                                if (pState is PhoneVerificationState.Error) {
                                    Text(pState.message, style = MaterialTheme.typography.bodySmall, color = visuals.crimsonAccent)
                                    Spacer(modifier = Modifier.height(6.dp))
                                } else if (pState is PhoneVerificationState.Verified) {
                                    Text("Verified: ${pState.phoneE164}", style = MaterialTheme.typography.bodySmall, color = visuals.emeraldAccent)
                                    Spacer(modifier = Modifier.height(6.dp))
                                }

                                SilverOutlinedButton(
                                    text = "Send OTP Code",
                                    enabled = isOnline,
                                    onClick = {
                                        val err = SupportedCountryCodes.validateLocalNumber(selectedCountry.dialCode, phoneInput)
                                        if (err != null) {
                                            phoneState = PhoneVerificationState.Error(err)
                                        } else {
                                            val e164 = SupportedCountryCodes.formatE164(selectedCountry.dialCode, phoneInput)
                                            phoneAuthHelper.startPhoneVerification(
                                                context = context,
                                                phoneE164 = e164,
                                                isResend = false,
                                                onStateChange = { newState ->
                                                    phoneState = newState
                                                    if (newState is PhoneVerificationState.Verified) {
                                                        onAuthCompleted()
                                                    }
                                                }
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("send_otp_button")
                                )
                            }

                            PhoneVerificationState.SendingCode, PhoneVerificationState.Verifying -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text(
                                        text = if (pState is PhoneVerificationState.SendingCode) "Requesting SMS OTP..." else "Verifying OTP...",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            is PhoneVerificationState.CodeSent -> {
                                val resendRemainingSec = ((pState.resendAvailableAtMs - nowMs) / 1000L).coerceAtLeast(0L)
                                val expiryRemainingSec = ((pState.expiresAtMs - nowMs) / 1000L).coerceAtLeast(0L)
                                Text(
                                    text = "OTP sent to ${pState.phoneE164} • Expires in ${expiryRemainingSec / 60}:${(expiryRemainingSec % 60).toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = visuals.emeraldAccent
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { otpInput = it.filter { ch -> ch.isDigit() }.take(6) },
                                    label = { Text("6-digit OTP") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    modifier = Modifier.fillMaxWidth().testTag("otp_code_input")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SilverPrimaryButton(
                                        text = "Verify OTP",
                                        enabled = otpInput.length == 6,
                                        onClick = {
                                            scope.launch {
                                                phoneState = PhoneVerificationState.Verifying
                                                val res = phoneAuthHelper.verifyOtpCode(
                                                    verificationId = pState.verificationId,
                                                    otpCode = otpInput,
                                                    phoneE164 = pState.phoneE164,
                                                    expiresAtMs = pState.expiresAtMs
                                                )
                                                phoneState = res
                                                if (res is PhoneVerificationState.Verified) {
                                                    onAuthCompleted()
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f).testTag("verify_otp_button")
                                    )
                                    SilverOutlinedButton(
                                        text = if (resendRemainingSec > 0) "Resend (${resendRemainingSec}s)" else "Resend OTP",
                                        enabled = resendRemainingSec == 0L && isOnline,
                                        onClick = {
                                            phoneAuthHelper.startPhoneVerification(
                                                context = context,
                                                phoneE164 = pState.phoneE164,
                                                isResend = true,
                                                onStateChange = { phoneState = it }
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (currentUser != null) {
                item {
                    SilverOutlinedButton(
                        text = "Sign Out of Cloud Account",
                        icon = Icons.AutoMirrored.Filled.Logout,
                        onClick = { showLogoutConfirm = true },
                        modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                    )
                }
            }
        }
    }
}
