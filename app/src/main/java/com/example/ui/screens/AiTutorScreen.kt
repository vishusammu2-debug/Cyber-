package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.AiConnectionHealth
import com.example.ai.CyberTutorViewModel
import com.example.ai.IndianLanguagesCatalog
import com.example.ai.TutorCategory
import com.example.ai.TutorMode
import com.example.ai.TutorSpeechController
import com.example.ai.TutorUiState
import com.example.ai.VoiceAvailability
import com.example.data.local.TutorVoiceGender
import com.example.data.local.UserPreferences
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.StatusPill
import com.example.ui.components.copyPlainText
import com.example.ui.theme.LocalCybernexVisuals

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    isOnline: Boolean,
    preferences: UserPreferences,
    isPowerSaveActive: Boolean,
    contextTopic: String?,
    contextSummary: String?,
    contextCategoryName: String?,
    onUpdateLanguage: (String) -> Unit,
    onUpdateScriptVariant: (String) -> Unit,
    onUpdateVoiceGender: (TutorVoiceGender) -> Unit,
    onUpdateSpeechRate: (Float) -> Unit,
    onToggleAiAutoSpeak: (Boolean) -> Unit = {},
    onUpdateActiveSessionId: (String) -> Unit = {},
    onBack: () -> Unit,
    tutorViewModel: CyberTutorViewModel = viewModel()
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val visuals = LocalCybernexVisuals.current
    val speechController = remember(context) { TutorSpeechController(context) }

    DisposableEffect(speechController) {
        onDispose { speechController.shutdown() }
    }

    LaunchedEffect(preferences.activeAiSessionId) {
        tutorViewModel.setSessionId(preferences.activeAiSessionId)
    }

    LaunchedEffect(contextTopic, contextSummary, contextCategoryName) {
        val cat = contextCategoryName?.let { name ->
            TutorCategory.entries.firstOrNull { it.name == name }
        }
        if (!contextTopic.isNullOrBlank() || cat != null) {
            tutorViewModel.setContext(contextTopic, contextSummary, cat)
        }
    }

    val messages by tutorViewModel.messages.collectAsStateWithLifecycle()
    val uiState by tutorViewModel.uiState.collectAsStateWithLifecycle()
    val selectedCategory by tutorViewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedMode by tutorViewModel.selectedMode.collectAsStateWithLifecycle()
    val activeTopic by tutorViewModel.lessonContextTitle.collectAsStateWithLifecycle()
    val detectedLang by tutorViewModel.detectedLanguage.collectAsStateWithLifecycle()
    val boardHighlights by tutorViewModel.boardHighlights.collectAsStateWithLifecycle()
    val recentMistakes by tutorViewModel.recentMistakes.collectAsStateWithLifecycle()
    val aiMetrics by tutorViewModel.aiMetrics.collectAsStateWithLifecycle()
    val speechState by speechController.state.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showMicRationaleDialog by remember { mutableStateOf(false) }
    var showMicDeniedBanner by remember { mutableStateOf(false) }
    var studioExpandedOverride by remember { mutableStateOf<Boolean?>(null) }
    var highlightedStep by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()

    val selectedLanguageObj = remember(preferences.tutorLanguageCode, detectedLang) {
        if (preferences.tutorLanguageCode == "auto") detectedLang
        else IndianLanguagesCatalog.findByCode(preferences.tutorLanguageCode)
    }

    LaunchedEffect(
        selectedLanguageObj,
        preferences.tutorVoiceGender,
        preferences.tutorVoiceStyle,
        preferences.tutorSpeechRate,
        speechState.isTtsInitialized
    ) {
        speechController.configureTtsVoice(
            language = selectedLanguageObj,
            gender = preferences.tutorVoiceGender,
            style = preferences.tutorVoiceStyle,
            rate = preferences.tutorSpeechRate
        )
    }

    LaunchedEffect(speechState.currentSentenceIndex) {
        if (speechState.isSpeaking && boardHighlights.isNotEmpty()) {
            highlightedStep = speechState.currentSentenceIndex % boardHighlights.size
        }
    }

    val isBusy = uiState is TutorUiState.Loading || uiState is TutorUiState.Streaming
    val latestTeacherMessage = messages.lastOrNull { !it.isUser }

    LaunchedEffect(messages.size, uiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun submit(text: String) {
        if (text.isBlank() || isBusy) return
        tutorViewModel.sendMessage(
            rawPrompt = text,
            isOnline = isOnline,
            preferredLanguageCode = preferences.tutorLanguageCode,
            scriptVariant = preferences.tutorScriptVariant,
            learnerLevel = preferences.selectedLevel,
            onReplyReady = { reply, lang ->
                if (preferences.aiAutoSpeak) {
                    speechController.speak(
                        text = reply,
                        language = lang,
                        gender = preferences.tutorVoiceGender,
                        style = preferences.tutorVoiceStyle,
                        rate = preferences.tutorSpeechRate
                    )
                }
            }
        )
        inputText = ""
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showMicDeniedBanner = false
            speechController.startListening(selectedLanguageObj) { spoken ->
                inputText = spoken
                submit(spoken)
            }
        } else {
            showMicDeniedBanner = true
        }
    }

    fun onMicButtonClicked() {
        if (speechState.isListening) {
            speechController.stopListening()
            return
        }
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            speechController.startListening(selectedLanguageObj) { spoken ->
                inputText = spoken
                submit(spoken)
            }
        } else {
            showMicRationaleDialog = true
        }
    }

    if (showMicRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showMicRationaleDialog = false },
            title = { Text("Voice Question Microphone") },
            text = {
                Text(
                    "Allow microphone access only when you tap the mic button to speak your question to the AI teacher. CYBER GUARD never records in the background. You can always type instead."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showMicRationaleDialog = false
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }) {
                    Text("Allow Microphone")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMicRationaleDialog = false }) {
                    Text("Type Instead")
                }
            }
        )
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selectedCode = preferences.tutorLanguageCode,
            selectedScript = preferences.tutorScriptVariant,
            voiceGender = preferences.tutorVoiceGender,
            autoSpeak = preferences.aiAutoSpeak,
            onSelectLanguage = { langCode ->
                onUpdateLanguage(langCode)
                val firstScript = IndianLanguagesCatalog.findByCode(langCode).scriptOptions.firstOrNull() ?: "Default"
                onUpdateScriptVariant(firstScript)
            },
            onSelectScript = onUpdateScriptVariant,
            onToggleGender = {
                val next = if (preferences.tutorVoiceGender == TutorVoiceGender.FEMALE) {
                    TutorVoiceGender.MALE
                } else {
                    TutorVoiceGender.FEMALE
                }
                onUpdateVoiceGender(next)
            },
            onToggleAutoSpeak = onToggleAiAutoSpeak,
            onDismiss = { showLanguageDialog = false }
        )
    }

    val reduceAnimations = preferences.reduceMotion || preferences.lowEndClassroomMode || isPowerSaveActive

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("4D AI Tutors", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${selectedLanguageObj.name} • ${preferences.tutorVoiceGender.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to lesson")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            speechController.stop()
                            tutorViewModel.startNewChat { newSid -> onUpdateActiveSessionId(newSid) }
                        },
                        modifier = Modifier.testTag("tutor_new_chat")
                    ) {
                        Icon(Icons.Filled.AddComment, contentDescription = "Start new chat")
                    }
                    IconButton(
                        onClick = { showLanguageDialog = true },
                        modifier = Modifier.testTag("tutor_language_button")
                    ) {
                        Icon(Icons.Filled.Language, contentDescription = "Choose Indian language & voice")
                    }
                    IconButton(
                        onClick = {
                            speechController.stop()
                            tutorViewModel.clearCurrentChat()
                        },
                        modifier = Modifier.testTag("tutor_clear_chat")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Clear current chat")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            val isCompactViewport = maxHeight < 580.dp
            val isStudioExpanded = studioExpandedOverride ?: !isCompactViewport

            Column(modifier = Modifier.fillMaxSize()) {
                // Connection + Voice Capability + Expand Controls Strip (stays slim on small screens)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val healthColor = when {
                        !isOnline -> visuals.amberAccent
                        aiMetrics.health == AiConnectionHealth.CONNECTED || aiMetrics.health == AiConnectionHealth.READY -> visuals.emeraldAccent
                        aiMetrics.health == AiConnectionHealth.RATE_LIMITED -> visuals.amberAccent
                        else -> visuals.crimsonAccent
                    }
                    val healthLabel = if (!isOnline) "Offline" else aiMetrics.health.label
                    StatusPill(text = healthLabel, accentColor = healthColor)

                    val voiceTag = when (speechState.voiceAvailability) {
                        is VoiceAvailability.Ready -> "Voice Ready"
                        is VoiceAvailability.TextOnlyFallback -> "Text-Only Mode"
                        VoiceAvailability.Checking -> "Voice Checking"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = voiceTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { studioExpandedOverride = !isStudioExpanded },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.testTag("tutor_studio_toggle")
                        ) {
                            Text(if (isStudioExpanded) "Compact" else "Studio", style = MaterialTheme.typography.labelSmall)
                            Icon(
                                imageVector = if (isStudioExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Toggle classroom studio controls",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (!isOnline) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(visuals.amberAccent.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.CloudOff, contentDescription = "Offline", tint = visuals.amberAccent, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Offline: saved chats & 15 offline labs stay active.",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (activeTopic != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(visuals.emeraldAccent.copy(alpha = 0.12f))
                            .border(1.dp, visuals.emeraldAccent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Context: $activeTopic",
                            style = MaterialTheme.typography.labelSmall,
                            color = visuals.emeraldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Resume Lesson",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable(onClick = onBack)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // 4D Interactive Classroom Header (Avatar + Interactive Teaching Board always visible)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TutorAvatar4DCanvas(
                            gender = preferences.tutorVoiceGender,
                            isSpeaking = speechState.isSpeaking,
                            isThinking = isBusy,
                            reduceMotion = reduceAnimations,
                            avatarSizeDp = if (isStudioExpanded) 68 else 46
                        )
                        if (isStudioExpanded) {
                            Text(
                                text = if (preferences.tutorVoiceGender == TutorVoiceGender.FEMALE) "Prof. Ananya" else "Prof. Arjun",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    ClassroomTeachingBoard(
                        category = selectedCategory,
                        mode = selectedMode,
                        effectiveLanguage = selectedLanguageObj,
                        highlights = boardHighlights,
                        highlightedStepIndex = highlightedStep,
                        onSelectStep = { highlightedStep = it },
                        compact = !isStudioExpanded,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Collapsible Categories, Modes & Full TTS Speech Control Bar
                if (isStudioExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TutorCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { tutorViewModel.selectCategory(cat) },
                                label = { Text(cat.displayName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TutorMode.entries.forEach { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { tutorViewModel.selectMode(mode) },
                                label = { Text(mode.displayName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    TutorSpeechControlBar(
                        speechState = speechState,
                        hasTeacherMessage = latestTeacherMessage != null,
                        onSpeakLatest = {
                            latestTeacherMessage?.let { msg ->
                                speechController.speak(
                                    text = msg.text,
                                    language = selectedLanguageObj,
                                    gender = preferences.tutorVoiceGender,
                                    style = preferences.tutorVoiceStyle,
                                    rate = speechState.currentRate
                                )
                            }
                        },
                        onPause = { speechController.pause() },
                        onResume = { speechController.resume() },
                        onStop = { speechController.stop() },
                        onRepeat = {
                            if (speechState.hasSpokenBefore) {
                                speechController.repeat()
                            } else {
                                latestTeacherMessage?.let { msg ->
                                    speechController.speak(
                                        text = msg.text,
                                        language = selectedLanguageObj,
                                        gender = preferences.tutorVoiceGender,
                                        style = preferences.tutorVoiceStyle,
                                        rate = speechState.currentRate
                                    )
                                }
                            }
                        },
                        onSlower = { onUpdateSpeechRate(speechController.adjustRate(-0.15f)) },
                        onFaster = { onUpdateSpeechRate(speechController.adjustRate(0.15f)) },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                    )
                }

                // Visible Mic Listening / Error Banner
                if (speechState.isListening) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(visuals.emeraldAccent.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = visuals.emeraldAccent)
                        Text(
                            text = "Listening in ${selectedLanguageObj.name}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = visuals.emeraldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { speechController.stopListening() }) {
                            Text("Stop")
                        }
                    }
                } else if (showMicDeniedBanner || speechState.sttError != null) {
                    Text(
                        text = speechState.sttError
                            ?: "Microphone permission denied. Type your question below anytime.",
                        style = MaterialTheme.typography.labelSmall,
                        color = visuals.amberAccent,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                }

                // Classroom Chat Conversation
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 310.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (msg.isUser) MaterialTheme.colorScheme.surfaceContainerHigh
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    )
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(10.dp)
                            ) {
                                if (!msg.isUser) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Teacher • ${msg.languageLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = visuals.emeraldAccent,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            IconButton(
                                                onClick = { copyPlainText(context, "CYBER GUARD Reply", msg.text) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.ContentCopy,
                                                    contentDescription = "Copy answer",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    if (speechState.isSpeaking) {
                                                        speechController.stop()
                                                    } else {
                                                        speechController.speak(
                                                            text = msg.text,
                                                            language = selectedLanguageObj,
                                                            gender = preferences.tutorVoiceGender,
                                                            style = preferences.tutorVoiceStyle,
                                                            rate = speechState.currentRate
                                                        )
                                                    }
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (speechState.isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = if (speechState.isSpeaking) "Stop speaking" else "Read answer aloud",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    when (val state = uiState) {
                        is TutorUiState.Loading -> {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(vertical = 6.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("Preparing explanation in ${selectedLanguageObj.name}...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        is TutorUiState.Streaming -> {
                            item {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 310.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainer)
                                        .border(1.dp, visuals.emeraldAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(text = state.partialText, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        is TutorUiState.Error -> {
                            item {
                                SilverCard(contentPadding = PaddingValues(12.dp)) {
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = visuals.crimsonAccent
                                    )
                                    if (!state.retryPrompt.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        SilverOutlinedButton(
                                            text = "Retry",
                                            icon = Icons.Filled.Replay,
                                            onClick = {
                                                tutorViewModel.retryLastMessage(
                                                    isOnline = isOnline,
                                                    preferredLanguageCode = preferences.tutorLanguageCode,
                                                    scriptVariant = preferences.tutorScriptVariant,
                                                    learnerLevel = preferences.selectedLevel
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth().testTag("tutor_retry_button")
                                        )
                                    }
                                }
                            }
                        }
                        TutorUiState.Idle -> Unit
                    }
                }

                // Friendly Student Action Chips (plus quick Speak / Stop / Memory badge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (recentMistakes.isNotEmpty()) {
                        AssistChip(
                            onClick = { submit("Review my recent mistakes and quiz me") },
                            enabled = !isBusy,
                            label = { Text("Review Mistakes (${recentMistakes.size})", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    listOf(
                        "Explain simpler",
                        "Give a real example",
                        "Step-by-step",
                        "Quiz me"
                    ).forEach { prompt ->
                        AssistChip(
                            onClick = { submit(prompt) },
                            enabled = !isBusy,
                            label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                // Question Input + Push-to-Talk Mic + Send (ALWAYS visible at bottom)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = ::onMicButtonClicked,
                        enabled = !isBusy && speechState.sttSupported,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_tutor_mic")
                    ) {
                        Icon(
                            imageVector = if (speechState.isListening) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = if (speechState.isListening) "Stop voice input" else "Ask by voice",
                            tint = if (speechState.isListening) visuals.emeraldAccent else MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Ask in ${selectedLanguageObj.name}...") },
                        singleLine = false,
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submit(inputText) }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_tutor_input")
                    )

                    IconButton(
                        onClick = { submit(inputText) },
                        enabled = inputText.isNotBlank() && !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_tutor_send")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send prompt",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    selectedCode: String,
    selectedScript: String,
    voiceGender: TutorVoiceGender,
    autoSpeak: Boolean,
    onSelectLanguage: (String) -> Unit,
    onSelectScript: (String) -> Unit,
    onToggleGender: () -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val visuals = LocalCybernexVisuals.current
    val currentLang = IndianLanguagesCatalog.findByCode(selectedCode)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Language & Voice Settings") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Voice: ${voiceGender.label}", style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = onToggleGender) {
                        Text(if (voiceGender == TutorVoiceGender.FEMALE) "Switch to Male" else "Switch to Female")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto-Speak New Replies", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = autoSpeak, onCheckedChange = onToggleAutoSpeak)
                }
                if (currentLang.scriptOptions.size > 1) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Script Preference", style = MaterialTheme.typography.labelSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        currentLang.scriptOptions.forEach { script ->
                            FilterChip(
                                selected = selectedScript == script,
                                onClick = { onSelectScript(script) },
                                label = { Text(script, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "All 22 Indian Languages + English & Regional Mixes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(IndianLanguagesCatalog.allSelectableLanguages, key = { it.code }) { lang ->
                        val isSelected = lang.code == selectedCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) visuals.emeraldAccent.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) visuals.emeraldAccent else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectLanguage(lang.code) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(lang.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.RecordVoiceOver,
                                    contentDescription = "Selected language",
                                    tint = visuals.emeraldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
