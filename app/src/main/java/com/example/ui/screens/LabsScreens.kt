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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AnswerEvaluationRequest
import com.example.ai.IndianLanguagesCatalog
import com.example.ai.MistakeEvaluation
import com.example.ai.TutorSpeechController
import com.example.data.CybernexDashboardData
import com.example.domain.DifficultyLevel
import com.example.domain.LabEngineType
import com.example.domain.PracticalLab
import com.example.domain.PracticalLabsCurriculum
import com.example.ui.CorrectionUiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.MistakeCorrectionPanel
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.labs.ApiSecurityLabView
import com.example.ui.labs.CryptoPlaygroundLabView
import com.example.ui.labs.CtfPuzzlesLabView
import com.example.ui.labs.DigitalForensicsLabView
import com.example.ui.labs.FirewallConfigLabView
import com.example.ui.labs.IncidentResponseLabView
import com.example.ui.labs.IpDnsSimulatorLabView
import com.example.ui.labs.LinuxTerminalLabView
import com.example.ui.labs.LogAnalysisLabView
import com.example.ui.labs.NetworkScannerLabView
import com.example.ui.labs.PasswordAnalyzerLabView
import com.example.ui.labs.SecureCodingLabView
import com.example.ui.labs.SqlInjectionLabView
import com.example.ui.labs.WebHeadersAuditLabView
import com.example.ui.labs.XssDefenseLabView
import com.example.ui.theme.LocalCybernexVisuals

@Composable
fun LabsScreen(
    data: CybernexDashboardData,
    onOpenLab: (String) -> Unit,
    onToggleBookmark: (PracticalLab) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<DifficultyLevel?>(null) }
    val labs = remember(selectedFilter) {
        if (selectedFilter == null) PracticalLabsCurriculum.labs
        else PracticalLabsCurriculum.labs.filter { it.difficulty == selectedFilter }
    }
    val visuals = LocalCybernexVisuals.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Practical Labs (80%)", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "15 interactive, isolated simulators. Real hands-on defensive practice.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("All Labs (${PracticalLabsCurriculum.labs.size})") }
                )
                DifficultyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = selectedFilter == level,
                        onClick = { selectedFilter = level },
                        label = { Text(level.displayName) }
                    )
                }
            }
        }

        items(labs, key = { it.id }) { lab ->
            val progress = data.labProgressMap[lab.id]
            val isBookmarked = data.bookmarks.any { it.itemId == lab.id }

            SilverCard(
                onClick = { onOpenLab(lab.id) },
                modifier = Modifier.testTag("lab_card_${lab.orderNumber}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = null,
                            tint = visuals.emeraldAccent
                        )
                        Text(
                            text = "LAB ${lab.orderNumber.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        DifficultyBadge(lab.difficulty)
                    }
                    IconButton(onClick = { onToggleBookmark(lab) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark lab",
                            tint = if (isBookmarked) visuals.amberAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(lab.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lab.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (progress != null && progress.completed) {
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusPill(
                        text = "Completed • Score ${progress.bestScore}%",
                        accentColor = visuals.emeraldAccent,
                        icon = Icons.Filled.CheckCircle
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabWorkspaceScreen(
    labId: String,
    data: CybernexDashboardData,
    correctionState: CorrectionUiState = CorrectionUiState.Idle,
    onEvaluateAnswer: (AnswerEvaluationRequest, ((MistakeEvaluation) -> Unit)?) -> Unit = { _, _ -> },
    onClearCorrection: () -> Unit = {},
    onBack: () -> Unit,
    onToggleBookmark: (PracticalLab) -> Unit,
    onAskTutor: (PracticalLab) -> Unit,
    onLabCompleted: (PracticalLab, Int, Int, Int) -> Unit,
    onOpenNextLab: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val lab = PracticalLabsCurriculum.getLabById(labId)
    if (lab == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lab Not Found") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { pad ->
            Column(modifier = Modifier.padding(pad).padding(16.dp)) {
                Text("Could not find requested lab.")
            }
        }
        return
    }

    val context = LocalContext.current
    val visuals = LocalCybernexVisuals.current
    val speechController = remember(context) { TutorSpeechController(context) }
    val speechState by speechController.state.collectAsStateWithLifecycle()
    val prefs = data.preferences
    val preferredLang = remember(prefs.tutorLanguageCode) {
        IndianLanguagesCatalog.findByCode(prefs.tutorLanguageCode).let {
            if (it.code == "auto") IndianLanguagesCatalog.ENGLISH else it
        }
    }

    DisposableEffect(speechController) {
        onDispose {
            speechController.shutdown()
            onClearCorrection()
        }
    }

    LaunchedEffect(preferredLang, prefs.tutorVoiceGender, prefs.tutorVoiceStyle, prefs.tutorSpeechRate, speechState.isTtsInitialized) {
        speechController.configureTtsVoice(
            language = preferredLang,
            gender = prefs.tutorVoiceGender,
            style = prefs.tutorVoiceStyle,
            rate = prefs.tutorSpeechRate
        )
    }

    val progress = data.labProgressMap[lab.id]
    val isCompleted = progress?.completed == true
    val isBookmarked = data.bookmarks.any { it.itemId == lab.id }
    var showHints by remember(lab.id) { mutableStateOf(false) }
    var showAiChecker by remember(lab.id) { mutableStateOf(false) }
    var labAttemptInput by remember(lab.id) { mutableStateOf("") }
    var justSavedScore by remember(lab.id) { mutableStateOf<Int?>(null) }

    fun evaluateLabAttempt() {
        val attempt = labAttemptInput.trim()
        if (attempt.isEmpty()) return
        val req = AnswerEvaluationRequest(
            sourceType = "LAB",
            topicTitle = lab.title,
            questionPrompt = "${lab.learningObjective}\nSteps: ${lab.instructions.joinToString("; ")}",
            studentAnswer = attempt,
            referenceAnswer = lab.hints.joinToString(" | "),
            curriculumExplanation = lab.instructions.joinToString(" "),
            studentLevel = prefs.selectedLevel,
            preferredLanguageCode = prefs.tutorLanguageCode,
            scriptVariant = prefs.tutorScriptVariant
        )
        onEvaluateAnswer(req) { eval ->
            if (prefs.aiAutoSpeak) {
                speechController.speak(
                    text = eval.toSpokenSummary(),
                    language = preferredLang,
                    gender = prefs.tutorVoiceGender,
                    style = prefs.tutorVoiceStyle,
                    rate = prefs.tutorSpeechRate
                )
            }
        }
    }

    val nextLab = PracticalLabsCurriculum.labs.firstOrNull { it.orderNumber == lab.orderNumber + 1 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lab ${lab.orderNumber}: ${lab.title}", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleBookmark(lab) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Toggle bookmark",
                            tint = if (isBookmarked) visuals.amberAccent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DifficultyBadge(lab.difficulty)
                    if (isCompleted || justSavedScore != null) {
                        val scoreShown = justSavedScore ?: progress?.bestScore ?: 100
                        StatusPill(
                            text = "Cleared • $scoreShown%",
                            accentColor = visuals.emeraldAccent,
                            icon = Icons.Filled.CheckCircle
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                SilverCard {
                    Text("Objective", style = MaterialTheme.typography.titleSmall, color = visuals.emeraldAccent)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(lab.learningObjective, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Instructions", style = MaterialTheme.typography.titleSmall)
                    lab.instructions.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Hints toggle, AI Command/Code Checker & Ask Your Tutor
            item {
                SilverOutlinedButton(
                    text = "Ask Your Tutor (Voice / 22 Languages)",
                    icon = Icons.Filled.RecordVoiceOver,
                    onClick = { onAskTutor(lab) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lab_ask_tutor_button")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SilverOutlinedButton(
                        text = if (showHints) "Hide Hints" else "Hints (${lab.hints.size})",
                        icon = Icons.Filled.Lightbulb,
                        onClick = { showHints = !showHints },
                        modifier = Modifier.weight(1f)
                    )
                    SilverOutlinedButton(
                        text = if (showAiChecker) "Hide AI Check" else "AI Check Answer",
                        icon = Icons.Filled.AutoAwesome,
                        onClick = { showAiChecker = !showAiChecker },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (showHints) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SilverCard {
                        lab.hints.forEach { hint ->
                            Text("• $hint", style = MaterialTheme.typography.bodySmall, color = visuals.amberAccent)
                        }
                    }
                }
                if (showAiChecker) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SilverCard {
                        Text("Check Your Command, Rule or Answer", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Stuck or got an error? Enter what you tried — CYBER GUARD AI checks valid alternatives without harsh grading.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = labAttemptInput,
                            onValueChange = { labAttemptInput = it },
                            label = { Text("Paste command, code snippet, or reasoning...") },
                            singleLine = false,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SilverPrimaryButton(
                            text = "Analyze with CYBER GUARD AI",
                            enabled = labAttemptInput.isNotBlank(),
                            onClick = ::evaluateLabAttempt,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (correctionState !is CorrectionUiState.Idle) {
                item {
                    MistakeCorrectionPanel(
                        correctionState = correctionState,
                        preferences = prefs,
                        speechController = speechController,
                        speechState = speechState,
                        onRetryEvaluation = ::evaluateLabAttempt,
                        onAskFollowUp = { _ -> onAskTutor(lab) },
                        onDismiss = onClearCorrection
                    )
                }
            }

            // Interactive Simulator Area
            item {
                val handleComplete: (Int, Int, Int) -> Unit = { score, solved, total ->
                    justSavedScore = score
                    onLabCompleted(lab, score, solved, total)
                }

                when (lab.engineType) {
                    LabEngineType.LINUX_TERMINAL -> LinuxTerminalLabView(handleComplete)
                    LabEngineType.NETWORK_SCANNER -> NetworkScannerLabView(handleComplete)
                    LabEngineType.IP_DNS_SIMULATOR -> IpDnsSimulatorLabView(handleComplete)
                    LabEngineType.PASSWORD_ANALYZER -> PasswordAnalyzerLabView(handleComplete)
                    LabEngineType.CRYPTO_PLAYGROUND -> CryptoPlaygroundLabView(handleComplete)
                    LabEngineType.SQL_INJECTION_DEFENSE -> SqlInjectionLabView(handleComplete)
                    LabEngineType.XSS_DEFENSE -> XssDefenseLabView(handleComplete)
                    LabEngineType.SECURE_CODING_LAB -> SecureCodingLabView(handleComplete)
                    LabEngineType.LOG_ANALYSIS_LAB -> LogAnalysisLabView(handleComplete)
                    LabEngineType.FIREWALL_CONFIG -> FirewallConfigLabView(handleComplete)
                    LabEngineType.DIGITAL_FORENSICS -> DigitalForensicsLabView(handleComplete)
                    LabEngineType.INCIDENT_RESPONSE -> IncidentResponseLabView(handleComplete)
                    LabEngineType.API_SECURITY -> ApiSecurityLabView(handleComplete)
                    LabEngineType.WEB_HEADERS_AUDIT -> WebHeadersAuditLabView(handleComplete)
                    LabEngineType.CTF_PUZZLES -> CtfPuzzlesLabView(handleComplete)
                }
            }

            if ((isCompleted || justSavedScore != null) && nextLab != null) {
                item {
                    SilverPrimaryButton(
                        text = "Next Lab: ${nextLab.title}",
                        onClick = { onOpenNextLab(nextLab.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
