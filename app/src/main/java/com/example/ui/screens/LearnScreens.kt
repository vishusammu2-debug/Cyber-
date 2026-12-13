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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.domain.TheoryCurriculum
import com.example.domain.TheoryLesson
import com.example.domain.VideoCurriculumCatalog
import com.example.domain.VideoLesson
import com.example.ui.CorrectionUiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.MistakeCorrectionPanel
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCybernexVisuals

private enum class LearnSectionTab {
    THEORY_MODULES,
    VIDEO_THEORY
}

@Composable
fun LearnScreen(
    data: CybernexDashboardData,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (TheoryLesson) -> Unit,
    onOpenVideo: (String) -> Unit = {},
    onToggleVideoBookmark: (VideoLesson) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableStateOf(LearnSectionTab.THEORY_MODULES) }
    var selectedFilter by remember { mutableStateOf<DifficultyLevel?>(null) }
    val lessons = remember(selectedFilter) {
        if (selectedFilter == null) TheoryCurriculum.lessons
        else TheoryCurriculum.lessons.filter { it.difficulty == selectedFilter }
    }
    val videos = remember(selectedFilter) {
        if (selectedFilter == null) VideoCurriculumCatalog.videos
        else VideoCurriculumCatalog.videos.filter { it.difficulty == selectedFilter }
    }
    val visuals = LocalCybernexVisuals.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Theory Foundations (20%)", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Structured theory modules, video lessons with AI explanation, and smart quizzes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = activeSection == LearnSectionTab.THEORY_MODULES,
                    onClick = { activeSection = LearnSectionTab.THEORY_MODULES },
                    label = { Text("Modules (${TheoryCurriculum.lessons.size})") },
                    modifier = Modifier.testTag("learn_tab_modules")
                )
                FilterChip(
                    selected = activeSection == LearnSectionTab.VIDEO_THEORY,
                    onClick = { activeSection = LearnSectionTab.VIDEO_THEORY },
                    leadingIcon = { Icon(Icons.Filled.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Video Theory (${VideoCurriculumCatalog.videos.size})") },
                    modifier = Modifier.testTag("learn_tab_videos")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = {
                        val count = if (activeSection == LearnSectionTab.THEORY_MODULES) {
                            TheoryCurriculum.lessons.size
                        } else {
                            VideoCurriculumCatalog.videos.size
                        }
                        Text("All ($count)")
                    }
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

        if (activeSection == LearnSectionTab.THEORY_MODULES) {
            items(lessons, key = { it.id }) { lesson ->
                val progress = data.lessonProgressMap[lesson.id]
                val isBookmarked = data.bookmarks.any { it.itemId == lesson.id }

                SilverCard(
                    onClick = { onOpenLesson(lesson.id) },
                    modifier = Modifier.testTag("lesson_card_${lesson.orderNumber}")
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
                            Text(
                                text = "MODULE ${lesson.orderNumber.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            DifficultyBadge(lesson.difficulty)
                        }
                        IconButton(onClick = { onToggleBookmark(lesson) }) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark lesson",
                                tint = if (isBookmarked) visuals.amberAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = lesson.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${lesson.estimatedMinutes} min • ${lesson.quiz.size} quiz questions",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (progress != null && progress.completed) {
                            StatusPill(
                                text = "Done ${progress.quizScore}/${progress.totalQuestions}",
                                accentColor = visuals.emeraldAccent,
                                icon = Icons.Filled.CheckCircle
                            )
                        }
                    }
                }
            }
        } else {
            items(videos, key = { it.id }) { video ->
                val progress = data.videoProgressMap[video.id]
                val isBookmarked = data.bookmarks.any { it.itemId == video.id }
                val watchFraction = if (progress != null && progress.durationMs > 0L) {
                    (progress.lastPositionMs.toFloat() / progress.durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f

                SilverCard(
                    onClick = { onOpenVideo(video.id) },
                    modifier = Modifier.testTag("video_card_${video.orderNumber}")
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
                            Icon(Icons.Filled.PlayCircleOutline, contentDescription = null, tint = visuals.emeraldAccent)
                            Text(
                                text = "VIDEO ${video.orderNumber.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            DifficultyBadge(video.difficulty)
                        }
                        IconButton(onClick = { onToggleVideoBookmark(video) }) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove video bookmark" else "Bookmark video",
                                tint = if (isBookmarked) visuals.amberAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(video.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = video.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (watchFraction > 0.02f) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { watchFraction },
                            color = visuals.emeraldAccent,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${video.estimatedMinutes} min • ${video.chapters.size} chapters • AI Teacher",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (progress?.completed == true) {
                            StatusPill(
                                text = "Completed",
                                accentColor = visuals.emeraldAccent,
                                icon = Icons.Filled.CheckCircle
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lessonId: String,
    data: CybernexDashboardData,
    correctionState: CorrectionUiState = CorrectionUiState.Idle,
    onEvaluateAnswer: (AnswerEvaluationRequest, ((MistakeEvaluation) -> Unit)?) -> Unit = { _, _ -> },
    onClearCorrection: () -> Unit = {},
    onBack: () -> Unit,
    onToggleBookmark: (TheoryLesson) -> Unit,
    onAskTutor: (TheoryLesson) -> Unit,
    onCompleteLesson: (TheoryLesson, Int, Int) -> Unit,
    onOpenNextLesson: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val lesson = TheoryCurriculum.getLessonById(lessonId)
    if (lesson == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lesson Not Found") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { pad ->
            Column(modifier = Modifier.padding(pad).padding(16.dp)) {
                Text("Could not find requested lesson.")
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

    val isBookmarked = data.bookmarks.any { it.itemId == lesson.id }
    val isCompleted = data.lessonProgressMap[lesson.id]?.completed == true

    var kcSelection by remember(lesson.id) { mutableIntStateOf(-1) }
    var kcSubmitted by remember(lesson.id) { mutableStateOf(false) }

    val quizSelections = remember(lesson.id) { mutableStateMapOf<Int, Int>() }
    var quizSubmitted by remember(lesson.id) { mutableStateOf(false) }
    var quizScore by remember(lesson.id) { mutableIntStateOf(0) }
    var lastEvaluationReq by remember(lesson.id) { mutableStateOf<AnswerEvaluationRequest?>(null) }

    fun triggerMistakeAnalysis(req: AnswerEvaluationRequest) {
        lastEvaluationReq = req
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

    val nextLesson = TheoryCurriculum.lessons.firstOrNull { it.orderNumber == lesson.orderNumber + 1 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Module ${lesson.orderNumber}", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleBookmark(lesson) }) {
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
                    DifficultyBadge(lesson.difficulty)
                    if (isCompleted) {
                        StatusPill("Completed", visuals.emeraldAccent, icon = Icons.Filled.CheckCircle)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(lesson.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lesson.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                SilverOutlinedButton(
                    text = "Ask Your Tutor About This Lesson",
                    icon = Icons.Filled.RecordVoiceOver,
                    onClick = { onAskTutor(lesson) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson_ask_tutor_button")
                )
            }

            items(lesson.sections) { sec ->
                SilverCard {
                    Text(sec.heading, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(sec.body, style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                SilverCard {
                    Text("Practical Examples", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    lesson.examples.forEach { ex ->
                        Text("• $ex", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            item {
                SilverCard {
                    Text("Key Terminology", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    lesson.terminology.forEach { term ->
                        Text(
                            text = "${term.term}: ${term.definition}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }

            // Inline Knowledge Check with Smart Student Correction
            item {
                SilverCard {
                    Text("Quick Knowledge Check", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(lesson.knowledgeCheck.prompt, style = MaterialTheme.typography.bodyMedium)
                    lesson.knowledgeCheck.options.forEachIndexed { idx, opt ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = kcSelection == idx,
                                onClick = {
                                    kcSelection = idx
                                    kcSubmitted = false
                                }
                            )
                            Text(opt, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (kcSubmitted) {
                        val ok = kcSelection == lesson.knowledgeCheck.correctIndex
                        Text(
                            text = if (ok) "Correct! ${lesson.knowledgeCheck.explanation}" else "Needs Correction: ${lesson.knowledgeCheck.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (ok) visuals.emeraldAccent else visuals.crimsonAccent
                        )
                        if (!ok && kcSelection >= 0) {
                            TextButton(
                                onClick = {
                                    triggerMistakeAnalysis(
                                        AnswerEvaluationRequest(
                                            sourceType = "KNOWLEDGE_CHECK",
                                            topicTitle = lesson.title,
                                            questionPrompt = lesson.knowledgeCheck.prompt,
                                            studentAnswer = lesson.knowledgeCheck.options[kcSelection],
                                            referenceAnswer = lesson.knowledgeCheck.options[lesson.knowledgeCheck.correctIndex],
                                            curriculumExplanation = lesson.knowledgeCheck.explanation,
                                            studentLevel = prefs.selectedLevel,
                                            preferredLanguageCode = prefs.tutorLanguageCode,
                                            scriptVariant = prefs.tutorScriptVariant
                                        )
                                    )
                                }
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Explain My Mistake with AI Brain")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    SilverOutlinedButton(
                        text = "Check Answer",
                        enabled = kcSelection >= 0,
                        onClick = {
                            kcSubmitted = true
                            if (kcSelection >= 0 && kcSelection != lesson.knowledgeCheck.correctIndex) {
                                triggerMistakeAnalysis(
                                    AnswerEvaluationRequest(
                                        sourceType = "KNOWLEDGE_CHECK",
                                        topicTitle = lesson.title,
                                        questionPrompt = lesson.knowledgeCheck.prompt,
                                        studentAnswer = lesson.knowledgeCheck.options[kcSelection],
                                        referenceAnswer = lesson.knowledgeCheck.options[lesson.knowledgeCheck.correctIndex],
                                        curriculumExplanation = lesson.knowledgeCheck.explanation,
                                        studentLevel = prefs.selectedLevel,
                                        preferredLanguageCode = prefs.tutorLanguageCode,
                                        scriptVariant = prefs.tutorScriptVariant
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Module Quiz with Smart Student Correction
            item {
                SilverCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = visuals.emeraldAccent)
                        Text("Module Quiz (${lesson.quiz.size} Questions)", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    lesson.quiz.forEachIndexed { qIdx, q ->
                        Text("${qIdx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleSmall)
                        q.options.forEachIndexed { optIdx, opt ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = quizSelections[qIdx] == optIdx,
                                    onClick = {
                                        if (!quizSubmitted) {
                                            quizSelections[qIdx] = optIdx
                                        }
                                    }
                                )
                                Text(opt, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (quizSubmitted) {
                            val chosen = quizSelections[qIdx] ?: -1
                            val correct = chosen == q.correctIndex
                            Text(
                                text = if (correct) "✓ Correct: ${q.explanation}" else "✗ ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (correct) visuals.emeraldAccent else visuals.crimsonAccent,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            if (!correct && chosen >= 0) {
                                TextButton(
                                    onClick = {
                                        triggerMistakeAnalysis(
                                            AnswerEvaluationRequest(
                                                sourceType = "QUIZ",
                                                topicTitle = lesson.title,
                                                questionPrompt = q.prompt,
                                                studentAnswer = q.options.getOrElse(chosen) { "Option $chosen" },
                                                referenceAnswer = q.options[q.correctIndex],
                                                curriculumExplanation = q.explanation,
                                                studentLevel = prefs.selectedLevel,
                                                preferredLanguageCode = prefs.tutorLanguageCode,
                                                scriptVariant = prefs.tutorScriptVariant
                                            )
                                        )
                                    }
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Explain Mistake #${qIdx + 1}")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (quizSubmitted) {
                        Text(
                            text = "Quiz Score: $quizScore / ${lesson.quiz.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = visuals.emeraldAccent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SilverOutlinedButton(
                                text = "Retry Quiz",
                                onClick = {
                                    quizSelections.clear()
                                    quizSubmitted = false
                                    onClearCorrection()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (nextLesson != null) {
                                SilverPrimaryButton(
                                    text = "Next Module",
                                    onClick = { onOpenNextLesson(nextLesson.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        SilverPrimaryButton(
                            text = "Submit Quiz & Complete Lesson",
                            enabled = quizSelections.size == lesson.quiz.size,
                            onClick = {
                                val score = lesson.quiz.indices.count { i ->
                                    quizSelections[i] == lesson.quiz[i].correctIndex
                                }
                                quizScore = score
                                quizSubmitted = true
                                onCompleteLesson(lesson, score, lesson.quiz.size)

                                val firstMissedIdx = lesson.quiz.indices.firstOrNull { i ->
                                    quizSelections[i] != lesson.quiz[i].correctIndex
                                }
                                if (firstMissedIdx != null) {
                                    val missedQ = lesson.quiz[firstMissedIdx]
                                    val chosenIdx = quizSelections[firstMissedIdx] ?: 0
                                    triggerMistakeAnalysis(
                                        AnswerEvaluationRequest(
                                            sourceType = "QUIZ",
                                            topicTitle = lesson.title,
                                            questionPrompt = missedQ.prompt,
                                            studentAnswer = missedQ.options.getOrElse(chosenIdx) { "" },
                                            referenceAnswer = missedQ.options[missedQ.correctIndex],
                                            curriculumExplanation = missedQ.explanation,
                                            studentLevel = prefs.selectedLevel,
                                            preferredLanguageCode = prefs.tutorLanguageCode,
                                            scriptVariant = prefs.tutorScriptVariant
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_lesson_quiz")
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
                        onRetryEvaluation = { lastEvaluationReq?.let { triggerMistakeAnalysis(it) } },
                        onAskFollowUp = { _ -> onAskTutor(lesson) },
                        onDismiss = onClearCorrection
                    )
                }
            }
        }
    }
}
