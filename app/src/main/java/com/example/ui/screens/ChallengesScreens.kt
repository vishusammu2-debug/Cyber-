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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AnswerEvaluationRequest
import com.example.ai.IndianLanguagesCatalog
import com.example.ai.MistakeEvaluation
import com.example.ai.TutorSpeechController
import com.example.data.CybernexDashboardData
import com.example.domain.ChallengesCurriculum
import com.example.domain.CyberChallenge
import com.example.domain.DifficultyLevel
import com.example.ui.CorrectionUiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.MistakeCorrectionPanel
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCybernexVisuals

@Composable
fun ChallengesScreen(
    data: CybernexDashboardData,
    dailyChallenge: CyberChallenge,
    onOpenChallenge: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    val filtered = remember(selectedDifficulty) {
        if (selectedDifficulty == null) ChallengesCurriculum.challenges
        else ChallengesCurriculum.challenges.filter { it.difficulty == selectedDifficulty }
    }
    val visuals = LocalCybernexVisuals.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Cyber Challenges", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Offline multiple-choice, true/false, and real-world defensive scenarios.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Daily Highlight
            val isDailyDone = data.challengeProgressMap[dailyChallenge.id]?.completed == true
            SilverCard(onClick = { onOpenChallenge(dailyChallenge.id, true) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = visuals.amberAccent)
                        Text("Today's Daily Challenge", style = MaterialTheme.typography.titleMedium)
                    }
                    DifficultyBadge(dailyChallenge.difficulty)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(dailyChallenge.title, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = if (isDailyDone) "Completed (+${dailyChallenge.points} pts)" else "+${dailyChallenge.points} pts • Tap to solve",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDailyDone) visuals.emeraldAccent else visuals.amberAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedDifficulty == null,
                    onClick = { selectedDifficulty = null },
                    label = { Text("All (${ChallengesCurriculum.challenges.size})") }
                )
                DifficultyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = selectedDifficulty == level,
                        onClick = { selectedDifficulty = level },
                        label = { Text(level.displayName) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { challenge ->
            val done = data.challengeProgressMap[challenge.id]?.completed == true
            SilverCard(
                onClick = { onOpenChallenge(challenge.id, challenge.id == dailyChallenge.id) },
                modifier = Modifier.testTag("challenge_card_${challenge.id}")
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
                        DifficultyBadge(challenge.difficulty)
                        Text(
                            text = "${challenge.category} • ${challenge.format.name.replace('_', ' ')}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "+${challenge.points} pts",
                        style = MaterialTheme.typography.labelLarge,
                        color = visuals.amberAccent
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(challenge.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = challenge.scenarioContext,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                if (done) {
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusPill("Solved", visuals.emeraldAccent, icon = Icons.Filled.CheckCircle)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengePlayScreen(
    challengeId: String,
    isDaily: Boolean,
    data: CybernexDashboardData,
    correctionState: CorrectionUiState = CorrectionUiState.Idle,
    onEvaluateAnswer: (AnswerEvaluationRequest, ((MistakeEvaluation) -> Unit)?) -> Unit = { _, _ -> },
    onClearCorrection: () -> Unit = {},
    onAskTutor: (CyberChallenge) -> Unit = {},
    onBack: () -> Unit,
    onSolved: (CyberChallenge, Boolean) -> Unit,
    onOpenNextChallenge: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val challenge = ChallengesCurriculum.getChallengeById(challengeId)
    if (challenge == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Challenge Not Found") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { pad ->
            Column(modifier = Modifier.padding(pad).padding(16.dp)) {
                Text("Could not find requested challenge.")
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

    var selectedOpt by remember(challenge.id) { mutableIntStateOf(-1) }
    var submitted by remember(challenge.id) { mutableStateOf(false) }

    fun evaluateSelection() {
        if (selectedOpt < 0) return
        val req = AnswerEvaluationRequest(
            sourceType = "CHALLENGE",
            topicTitle = challenge.title,
            questionPrompt = "${challenge.scenarioContext}\n${challenge.question}",
            studentAnswer = challenge.options.getOrElse(selectedOpt) { "" },
            referenceAnswer = challenge.options[challenge.correctIndex],
            curriculumExplanation = challenge.explanation,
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

    val isAlreadyDone = data.challengeProgressMap[challenge.id]?.completed == true
    val currentIndex = ChallengesCurriculum.challenges.indexOfFirst { it.id == challenge.id }
    val nextChallenge = ChallengesCurriculum.challenges.getOrNull(currentIndex + 1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(challenge.title, style = MaterialTheme.typography.titleMedium) },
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
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DifficultyBadge(challenge.difficulty)
                    StatusPill("+${challenge.points} pts", visuals.amberAccent)
                    if (isAlreadyDone) {
                        StatusPill("Solved", visuals.emeraldAccent, icon = Icons.Filled.CheckCircle)
                    }
                }
            }

            item {
                SilverCard {
                    Text("Scenario", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(challenge.scenarioContext, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(challenge.question, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    challenge.options.forEachIndexed { idx, opt ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedOpt == idx,
                                onClick = {
                                    if (!submitted) selectedOpt = idx
                                }
                            )
                            Text(opt, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    if (submitted) {
                        val correct = selectedOpt == challenge.correctIndex
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (correct) "✓ Correct (+${challenge.points} XP)! ${challenge.explanation}" else "✗ Needs Correction. ${challenge.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (correct) visuals.emeraldAccent else visuals.crimsonAccent
                        )
                        if (!correct) {
                            TextButton(onClick = ::evaluateSelection) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Explain My Mistake with AI Brain")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SilverOutlinedButton(
                                text = "Retry",
                                onClick = {
                                    selectedOpt = -1
                                    submitted = false
                                    onClearCorrection()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (nextChallenge != null) {
                                SilverPrimaryButton(
                                    text = "Next Challenge",
                                    onClick = { onOpenNextChallenge(nextChallenge.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        SilverPrimaryButton(
                            text = "Submit Answer",
                            enabled = selectedOpt >= 0,
                            onClick = {
                                submitted = true
                                if (selectedOpt == challenge.correctIndex) {
                                    onSolved(challenge, isDaily)
                                } else {
                                    evaluateSelection()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_challenge_answer")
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
                        onRetryEvaluation = ::evaluateSelection,
                        onAskFollowUp = { _ -> onAskTutor(challenge) },
                        onDismiss = onClearCorrection
                    )
                }
            }
        }
    }
}
