package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.IndianLanguagesCatalog
import com.example.auth.AuthUserSummary
import com.example.auth.SyncStatus
import com.example.data.CybernexDashboardData
import com.example.data.local.TutorVoiceGender
import com.example.data.local.TutorVoiceStyle
import com.example.domain.DifficultyLevel
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalCybernexVisuals

@Composable
fun ProfileScreen(
    data: CybernexDashboardData,
    currentUser: AuthUserSummary?,
    syncStatus: SyncStatus,
    onOpenAccount: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenCertificates: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiTutor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalCybernexVisuals.current
    val stats = data.stats

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("profile_lazy_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SilverCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = "Learner Avatar",
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(data.preferences.learnerName, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${data.preferences.selectedLevel} Track • ${stats.totalXp} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val accountSubtitle = when {
                            currentUser?.email != null -> currentUser.email
                            currentUser?.phoneNumber != null -> currentUser.phoneNumber
                            else -> "Offline Local Profile"
                        }
                        Text(
                            text = accountSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = visuals.emeraldAccent
                        )
                    }
                    StatusPill("${stats.overallProgressPercent}%", visuals.emeraldAccent)
                }
            }
        }

        item {
            val syncSummary = when {
                currentUser == null -> "Sign in with Google or Phone OTP for Cloud Backup"
                syncStatus is SyncStatus.Synced -> "Cloud Sync active • ${syncStatus.syncedItemsCount} synced"
                syncStatus is SyncStatus.OfflineQueued -> "Offline: queued to sync automatically"
                syncStatus is SyncStatus.Syncing -> "Syncing with cloud..."
                else -> "Manage Google, Mobile OTP & Cloud Sync"
            }
            ProfileNavRow(
                title = "Account, Login & Cloud Sync",
                subtitle = syncSummary,
                icon = Icons.Filled.CloudSync,
                onClick = onOpenAccount,
                modifier = Modifier.testTag("profile_account_row")
            )
        }

        item {
            val completedVideos = data.videoProgressMap.values.count { it.completed }
            ProfileNavRow(
                title = "My Progress & Analytics",
                subtitle = "${stats.completedLabsCount} labs • ${stats.completedLessonsCount} lessons • $completedVideos videos",
                icon = Icons.Filled.Analytics,
                onClick = onOpenProgress
            )
        }
        item {
            ProfileNavRow(
                title = "Certificates",
                subtitle = "${data.certificates.size} educational certificates earned",
                icon = Icons.Filled.WorkspacePremium,
                onClick = onOpenCertificates
            )
        }
        item {
            ProfileNavRow(
                title = "Bookmarks & Badges",
                subtitle = "${data.bookmarks.size} saved • ${stats.unlockedBadgesCount} badges unlocked",
                icon = Icons.Filled.Bookmark,
                onClick = onOpenProgress
            )
        }
        item {
            ProfileNavRow(
                title = "4D AI Tutors (22 Languages)",
                subtitle = "Interactive multilingual cybersecurity teacher with voice controls",
                icon = Icons.Filled.SmartToy,
                onClick = onOpenAiTutor
            )
        }
        item {
            ProfileNavRow(
                title = "Settings & Preferences",
                subtitle = "Display name, tutor voice, language, theme & data reset",
                icon = Icons.Filled.Settings,
                onClick = onOpenSettings,
                modifier = Modifier.testTag("profile_settings_row")
            )
        }
    }
}

@Composable
private fun ProfileNavRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SilverCard(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(">", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    data: CybernexDashboardData,
    isPowerSaveActive: Boolean,
    onBack: () -> Unit,
    onSaveName: (String) -> Unit,
    onSelectLevel: (String) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onSelectTutorLanguage: (String) -> Unit,
    onSelectTutorGender: (TutorVoiceGender) -> Unit,
    onSelectTutorStyle: (TutorVoiceStyle) -> Unit,
    onChangeTutorRate: (Float) -> Unit,
    onToggleLowEndClassroom: (Boolean) -> Unit,
    onToggleAiAutoSpeak: (Boolean) -> Unit = {},
    onClearLearningMemory: () -> Unit = {},
    onResetProgress: () -> Unit
) {
    BackHandler(onBack = onBack)

    var nameInput by remember(data.preferences.learnerName) { mutableStateOf(data.preferences.learnerName) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var savedBanner by remember { mutableStateOf(false) }
    var memoryClearedBanner by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearMemoryDialog by remember { mutableStateOf(false) }
    val visuals = LocalCybernexVisuals.current

    if (showClearMemoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearMemoryDialog = false },
            title = { Text("Clear AI Chat & Learning Memory?") },
            text = { Text("This clears all saved AI tutor chats and recent mistake review history stored for personalized feedback.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearLearningMemory()
                        memoryClearedBanner = true
                        showClearMemoryDialog = false
                    }
                ) {
                    Text("Clear Memory", color = visuals.crimsonAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearMemoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Local Progress?") },
            text = { Text("This clears all completed lessons, labs, quizzes, bookmarks, certificates, videos, and XP stored locally on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = visuals.crimsonAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", style = MaterialTheme.typography.titleMedium) },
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
                .testTag("settings_lazy_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SilverCard {
                    Text("Learner Display Name", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            nameError = null
                            savedBanner = false
                        },
                        isError = nameError != null,
                        label = { Text("Shown on dashboard & certificates") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_name_input")
                    )
                    if (nameError != null) {
                        Text(nameError!!, style = MaterialTheme.typography.bodySmall, color = visuals.crimsonAccent)
                    }
                    if (savedBanner) {
                        Text("Name saved locally.", style = MaterialTheme.typography.bodySmall, color = visuals.emeraldAccent)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SilverPrimaryButton(
                        text = "Save Display Name",
                        onClick = {
                            val trimmed = nameInput.trim()
                            if (trimmed.length < 2) {
                                nameError = "Please enter at least 2 characters."
                            } else {
                                onSaveName(trimmed)
                                savedBanner = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                SilverCard {
                    Text("Target Learning Level", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = data.preferences.selectedLevel == lvl.displayName,
                                onClick = { onSelectLevel(lvl.displayName) },
                                label = { Text(lvl.displayName) }
                            )
                        }
                    }
                }
            }

            // 4D AI Tutor Voice & Multilingual Settings
            item {
                SilverCard {
                    Text("4D AI Tutor Voice & Language", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Voice Teacher", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TutorVoiceGender.entries.forEach { gender ->
                            FilterChip(
                                selected = data.preferences.tutorVoiceGender == gender,
                                onClick = { onSelectTutorGender(gender) },
                                label = { Text(gender.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Voice Style", style = MaterialTheme.typography.labelSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TutorVoiceStyle.entries.forEach { style ->
                            FilterChip(
                                selected = data.preferences.tutorVoiceStyle == style,
                                onClick = { onSelectTutorStyle(style) },
                                label = { Text(style.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Speaking Speed: ${String.format("%.2f", data.preferences.tutorSpeechRate)}x",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Slider(
                        value = data.preferences.tutorSpeechRate,
                        onValueChange = onChangeTutorRate,
                        valueRange = 0.65f..1.45f
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Preferred Tutor Language (All 22 Scheduled Languages in Classroom)",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val quickLangs = listOf(
                            IndianLanguagesCatalog.AUTO_DETECT,
                            IndianLanguagesCatalog.ENGLISH
                        ) + IndianLanguagesCatalog.scheduledLanguages + IndianLanguagesCatalog.regionalMixOptions
                        quickLangs.forEach { lang ->
                            FilterChip(
                                selected = data.preferences.tutorLanguageCode == lang.code,
                                onClick = { onSelectTutorLanguage(lang.code) },
                                label = { Text(lang.name) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Low-End Classroom Mode", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Disable 4D avatar motion to save battery & stay fast on older devices",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = data.preferences.lowEndClassroomMode,
                            onCheckedChange = onToggleLowEndClassroom
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Speak AI Replies & Corrections", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Read tutor answers and mistake explanations aloud automatically",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = data.preferences.aiAutoSpeak,
                            onCheckedChange = onToggleAiAutoSpeak,
                            modifier = Modifier.testTag("settings_ai_autospeak_switch")
                        )
                    }
                }
            }

            item {
                SilverCard {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = data.preferences.themeMode == mode,
                                onClick = { onSelectTheme(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reduce Motion (Battery Mode)", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (isPowerSaveActive) "Android Battery Saver detected active" else "Minimize transition animations",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = data.preferences.reduceMotion,
                            onCheckedChange = onToggleReduceMotion
                        )
                    }
                }
            }

            item {
                SilverCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.SmartToy, contentDescription = null)
                        Text("Shared Learning Memory", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${data.recentMistakes.size} saved mistake notes across lessons, labs, quizzes, challenges, and videos. Your AI teacher uses these notes to tailor explanations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (memoryClearedBanner) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "AI chat and learning memory cleared.",
                            style = MaterialTheme.typography.bodySmall,
                            color = visuals.emeraldAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SilverOutlinedButton(
                        text = "Clear AI Chat & Learning Memory",
                        icon = Icons.Filled.DeleteForever,
                        onClick = { showClearMemoryDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_memory_button")
                    )
                }
            }

            item {
                SilverCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null)
                        Text("About CYBER GUARD", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CYBER GUARD — LEARN. DEFEND. PROTECT.\n100% Free defensive cybersecurity education. Offline local Room storage with optional Google/Mobile OTP cloud sync. Simulators are isolated and educational.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SilverOutlinedButton(
                    text = "Reset All Local Progress",
                    icon = Icons.Filled.DeleteForever,
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
