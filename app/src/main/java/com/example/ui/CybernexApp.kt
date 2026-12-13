package com.example.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.TutorCategory
import com.example.auth.attemptAutoSignIn
import com.example.domain.PracticalLabsCurriculum
import com.example.domain.TheoryCurriculum
import com.example.domain.VideoCurriculumCatalog
import com.example.ui.screens.AccountAuthScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.ChallengePlayScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LabWorkspaceScreen
import com.example.ui.screens.LabsScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoTheoryScreen
import com.example.ui.theme.CybernexTheme
import com.example.ui.theme.LocalCybernexVisuals

object Routes {
    const val HOME = "home"
    const val LEARN = "learn"
    const val LABS = "labs"
    const val CHALLENGES = "challenges"
    const val PROFILE = "profile"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val CERTIFICATES = "certificates"
    const val ACCOUNT = "account"
    const val AI_TUTOR = "ai_tutor?topic={topic}&summary={summary}&category={category}"
    const val LESSON_DETAIL = "lesson/{lessonId}"
    const val VIDEO_DETAIL = "video/{videoId}"
    const val LAB_WORKSPACE = "lab/{labId}"
    const val CHALLENGE_PLAY = "challenge/{challengeId}/{isDaily}"

    fun lessonDetail(id: String) = "lesson/$id"
    fun videoDetail(id: String) = "video/$id"
    fun labWorkspace(id: String) = "lab/$id"
    fun challengePlay(id: String, isDaily: Boolean) = "challenge/$id/$isDaily"

    fun aiTutor(
        topic: String? = null,
        summary: String? = null,
        category: TutorCategory? = null
    ): String {
        val t = Uri.encode(topic.orEmpty())
        val s = Uri.encode(summary.orEmpty())
        val c = Uri.encode(category?.name.orEmpty())
        return "ai_tutor?topic=$t&summary=$s&category=$c"
    }
}

private data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topTabs = listOf(
    TopTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopTab(Routes.LEARN, "Learn", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    TopTab(Routes.LABS, "Labs", Icons.Filled.Science, Icons.Outlined.Science),
    TopTab(Routes.CHALLENGES, "Challenges", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    TopTab(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun CybernexApp(viewModel: MainViewModel) {
    val dashboardData by viewModel.dashboardState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val correctionState by viewModel.correctionState.collectAsStateWithLifecycle()
    val videoMetadataMap by viewModel.videoMetadataMap.collectAsStateWithLifecycle()
    val videoStudyPackMap by viewModel.videoStudyPackMap.collectAsStateWithLifecycle()
    val reduceMotion = dashboardData.preferences.reduceMotion || viewModel.isPowerSaveEnabled

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Silent auto sign-in check on startup (never blocks offline local learning)
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { viewModel.refreshAuthUserSummary() },
            onUnauthenticated = {},
            scope = scope
        )
    }

    CybernexTheme(
        themeMode = dashboardData.preferences.themeMode,
        reduceMotion = reduceMotion
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val isTopTab = topTabs.any { it.route == currentRoute }
        val dailyChallenge = viewModel.dailyChallenge()
        val visuals = LocalCybernexVisuals.current

        fun navigateTopTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(visuals.subtleBackgroundBrush)
        ) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (isTopTab && !useRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopTab && useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        key(currentUser?.uid ?: "local_guest") {
                            NavHost(
                                navController = navController,
                                startDestination = Routes.HOME
                            ) {
                                composable(Routes.HOME) {
                                    val nextLab = viewModel.nextRecommendedLab(dashboardData)
                                    val nextLesson = viewModel.nextRecommendedLesson(dashboardData)
                                    HomeScreen(
                                        data = dashboardData,
                                        isOnline = isOnline,
                                        currentUser = currentUser,
                                        syncStatus = syncStatus,
                                        dailyChallenge = dailyChallenge,
                                        nextLab = nextLab,
                                        nextLesson = nextLesson,
                                        onContinueLearning = {
                                            when {
                                                nextLab != null -> navController.navigate(Routes.labWorkspace(nextLab.id))
                                                nextLesson != null -> navController.navigate(Routes.lessonDetail(nextLesson.id))
                                                else -> navigateTopTab(Routes.LABS)
                                            }
                                        },
                                        onOpenLabs = { navigateTopTab(Routes.LABS) },
                                        onOpenLearn = { navigateTopTab(Routes.LEARN) },
                                        onOpenDailyChallenge = { id ->
                                            navController.navigate(Routes.challengePlay(id, true))
                                        },
                                        onOpenAiTutor = { navController.navigate(Routes.aiTutor()) },
                                        onOpenProgress = { navController.navigate(Routes.PROGRESS) },
                                        onOpenCertificates = { navController.navigate(Routes.CERTIFICATES) },
                                        onOpenAccount = { navController.navigate(Routes.ACCOUNT) }
                                    )
                                }

                                composable(Routes.LEARN) {
                                    LearnScreen(
                                        data = dashboardData,
                                        onOpenLesson = { id -> navController.navigate(Routes.lessonDetail(id)) },
                                        onToggleBookmark = { lesson ->
                                            viewModel.toggleBookmark(lesson.id, "LESSON", lesson.title, lesson.subtitle)
                                        },
                                        onOpenVideo = { id -> navController.navigate(Routes.videoDetail(id)) },
                                        onToggleVideoBookmark = { video ->
                                            viewModel.toggleBookmark(video.id, "VIDEO", video.title, video.subtitle)
                                        }
                                    )
                                }

                                composable(Routes.LABS) {
                                    LabsScreen(
                                        data = dashboardData,
                                        onOpenLab = { id -> navController.navigate(Routes.labWorkspace(id)) },
                                        onToggleBookmark = { lab ->
                                            viewModel.toggleBookmark(lab.id, "LAB", lab.title, lab.subtitle)
                                        }
                                    )
                                }

                                composable(Routes.CHALLENGES) {
                                    ChallengesScreen(
                                        data = dashboardData,
                                        dailyChallenge = dailyChallenge,
                                        onOpenChallenge = { id, isDaily ->
                                            navController.navigate(Routes.challengePlay(id, isDaily))
                                        }
                                    )
                                }

                                composable(Routes.PROFILE) {
                                    ProfileScreen(
                                        data = dashboardData,
                                        currentUser = currentUser,
                                        syncStatus = syncStatus,
                                        onOpenAccount = { navController.navigate(Routes.ACCOUNT) },
                                        onOpenProgress = { navController.navigate(Routes.PROGRESS) },
                                        onOpenCertificates = { navController.navigate(Routes.CERTIFICATES) },
                                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                        onOpenAiTutor = { navController.navigate(Routes.aiTutor()) }
                                    )
                                }

                                composable(Routes.ACCOUNT) {
                                    AccountAuthScreen(
                                        currentUser = currentUser,
                                        dashboardData = dashboardData,
                                        isOnline = isOnline,
                                        syncStatus = syncStatus,
                                        onBack = { navController.popBackStack() },
                                        onAuthCompleted = { viewModel.refreshAuthUserSummary() },
                                        onTriggerSync = { viewModel.triggerCloudSync() },
                                        onPrepareSignOut = { viewModel.prepareForSignOut() }
                                    )
                                }

                                composable(Routes.PROGRESS) {
                                    ProgressScreen(
                                        data = dashboardData,
                                        currentUser = currentUser,
                                        syncStatus = syncStatus,
                                        onBack = { navController.popBackStack() },
                                        onOpenLesson = { id -> navController.navigate(Routes.lessonDetail(id)) },
                                        onOpenLab = { id -> navController.navigate(Routes.labWorkspace(id)) },
                                        onOpenVideo = { id -> navController.navigate(Routes.videoDetail(id)) },
                                        onOpenCertificates = { navController.navigate(Routes.CERTIFICATES) },
                                        onOpenAccount = { navController.navigate(Routes.ACCOUNT) }
                                    )
                                }

                                composable(Routes.CERTIFICATES) {
                                    CertificatesScreen(
                                        data = dashboardData,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(Routes.SETTINGS) {
                                    SettingsScreen(
                                        data = dashboardData,
                                        isPowerSaveActive = viewModel.isPowerSaveEnabled,
                                        onBack = { navController.popBackStack() },
                                        onSaveName = { viewModel.updateLearnerName(it) },
                                        onSelectLevel = { viewModel.updateSelectedLevel(it) },
                                        onSelectTheme = { viewModel.updateThemeMode(it) },
                                        onToggleReduceMotion = { viewModel.updateReduceMotion(it) },
                                        onSelectTutorLanguage = { viewModel.updateTutorLanguage(it) },
                                        onSelectTutorGender = { viewModel.updateTutorVoiceGender(it) },
                                        onSelectTutorStyle = { viewModel.updateTutorVoiceStyle(it) },
                                        onChangeTutorRate = { viewModel.updateTutorSpeechRate(it) },
                                        onToggleLowEndClassroom = { viewModel.updateLowEndClassroomMode(it) },
                                        onToggleAiAutoSpeak = { viewModel.updateAiAutoSpeak(it) },
                                        onClearLearningMemory = { viewModel.clearLearningMemory() },
                                        onResetProgress = { viewModel.resetAllProgress() }
                                    )
                                }

                                composable(
                                    route = Routes.AI_TUTOR,
                                    arguments = listOf(
                                        navArgument("topic") {
                                            type = NavType.StringType
                                            defaultValue = ""
                                        },
                                        navArgument("summary") {
                                            type = NavType.StringType
                                            defaultValue = ""
                                        },
                                        navArgument("category") {
                                            type = NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { entry ->
                                    val topicArg = entry.arguments?.getString("topic")?.takeIf { it.isNotBlank() }
                                    val summaryArg = entry.arguments?.getString("summary")?.takeIf { it.isNotBlank() }
                                    val catArg = entry.arguments?.getString("category")?.takeIf { it.isNotBlank() }
                                    AiTutorScreen(
                                        isOnline = isOnline,
                                        preferences = dashboardData.preferences,
                                        isPowerSaveActive = viewModel.isPowerSaveEnabled,
                                        contextTopic = topicArg,
                                        contextSummary = summaryArg,
                                        contextCategoryName = catArg,
                                        onUpdateLanguage = { viewModel.updateTutorLanguage(it) },
                                        onUpdateScriptVariant = { viewModel.updateTutorScriptVariant(it) },
                                        onUpdateVoiceGender = { viewModel.updateTutorVoiceGender(it) },
                                        onUpdateSpeechRate = { viewModel.updateTutorSpeechRate(it) },
                                        onToggleAiAutoSpeak = { viewModel.updateAiAutoSpeak(it) },
                                        onUpdateActiveSessionId = { viewModel.updateActiveAiSessionId(it) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(
                                    route = Routes.LESSON_DETAIL,
                                    arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                                ) { entry ->
                                    val lessonId = entry.arguments?.getString("lessonId")
                                        ?: TheoryCurriculum.lessons.first().id
                                    LessonDetailScreen(
                                        lessonId = lessonId,
                                        data = dashboardData,
                                        correctionState = correctionState,
                                        onEvaluateAnswer = { req, cb -> viewModel.evaluateStudentAnswer(req, cb) },
                                        onClearCorrection = { viewModel.clearCorrectionState() },
                                        onBack = { navController.popBackStack() },
                                        onToggleBookmark = { lesson ->
                                            viewModel.toggleBookmark(lesson.id, "LESSON", lesson.title, lesson.subtitle)
                                        },
                                        onAskTutor = { lesson ->
                                            navController.navigate(
                                                Routes.aiTutor(
                                                    topic = lesson.title,
                                                    summary = lesson.summary,
                                                    category = TutorCategory.ETHICAL_CYBERSECURITY
                                                )
                                            )
                                        },
                                        onCompleteLesson = { lesson, score, total ->
                                            viewModel.completeLesson(lesson, score, total)
                                        },
                                        onOpenNextLesson = { nextId ->
                                            navController.popBackStack()
                                            navController.navigate(Routes.lessonDetail(nextId))
                                        }
                                    )
                                }

                                composable(
                                    route = Routes.VIDEO_DETAIL,
                                    arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                                ) { entry ->
                                    val videoId = entry.arguments?.getString("videoId")
                                        ?: VideoCurriculumCatalog.videos.first().id
                                    VideoTheoryScreen(
                                        videoId = videoId,
                                        data = dashboardData,
                                        isOnline = isOnline,
                                        videoMetadata = videoMetadataMap[videoId],
                                        studyPackState = videoStudyPackMap[videoId] ?: VideoStudyPackUiState.Idle,
                                        correctionState = correctionState,
                                        onBack = { navController.popBackStack() },
                                        onToggleBookmark = { video ->
                                            viewModel.toggleBookmark(video.id, "VIDEO", video.title, video.subtitle)
                                        },
                                        onSaveWatchProgress = { id, pos, dur ->
                                            viewModel.saveVideoWatchProgress(id, pos, dur)
                                        },
                                        onSetCustomStreamUrl = { id, url, cap ->
                                            viewModel.setCustomVideoStream(id, url, cap)
                                        },
                                        onGenerateStudyPack = { video, force ->
                                            viewModel.generateVideoStudyPack(video, force)
                                        },
                                        onEvaluateAnswer = { req, cb ->
                                            viewModel.evaluateStudentAnswer(req, cb)
                                        },
                                        onClearCorrection = { viewModel.clearCorrectionState() },
                                        onCompleteVideoQuiz = { video, score, total ->
                                            viewModel.completeVideoQuiz(video, score, total)
                                        },
                                        onAskFullTutor = { video ->
                                            navController.navigate(
                                                Routes.aiTutor(
                                                    topic = video.title,
                                                    summary = video.subtitle,
                                                    category = video.tutorCategory
                                                )
                                            )
                                        },
                                        onOpenNextVideo = { nextId ->
                                            navController.popBackStack()
                                            navController.navigate(Routes.videoDetail(nextId))
                                        }
                                    )
                                }

                                composable(
                                    route = Routes.LAB_WORKSPACE,
                                    arguments = listOf(navArgument("labId") { type = NavType.StringType })
                                ) { entry ->
                                    val labId = entry.arguments?.getString("labId")
                                        ?: PracticalLabsCurriculum.labs.first().id
                                    LabWorkspaceScreen(
                                        labId = labId,
                                        data = dashboardData,
                                        correctionState = correctionState,
                                        onEvaluateAnswer = { req, cb -> viewModel.evaluateStudentAnswer(req, cb) },
                                        onClearCorrection = { viewModel.clearCorrectionState() },
                                        onBack = { navController.popBackStack() },
                                        onToggleBookmark = { lab ->
                                            viewModel.toggleBookmark(lab.id, "LAB", lab.title, lab.subtitle)
                                        },
                                        onAskTutor = { lab ->
                                            navController.navigate(
                                                Routes.aiTutor(
                                                    topic = lab.title,
                                                    summary = lab.learningObjective,
                                                    category = mapLabCategory(lab.engineType)
                                                )
                                            )
                                        },
                                        onLabCompleted = { lab, score, solved, total ->
                                            viewModel.completeLab(lab, score, solved, total)
                                        },
                                        onOpenNextLab = { nextId ->
                                            navController.popBackStack()
                                            navController.navigate(Routes.labWorkspace(nextId))
                                        }
                                    )
                                }

                                composable(
                                    route = Routes.CHALLENGE_PLAY,
                                    arguments = listOf(
                                        navArgument("challengeId") { type = NavType.StringType },
                                        navArgument("isDaily") { type = NavType.BoolType }
                                    )
                                ) { entry ->
                                    val challengeId = entry.arguments?.getString("challengeId") ?: "ch_01"
                                    val isDaily = entry.arguments?.getBoolean("isDaily") ?: false
                                    ChallengePlayScreen(
                                        challengeId = challengeId,
                                        isDaily = isDaily,
                                        data = dashboardData,
                                        correctionState = correctionState,
                                        onEvaluateAnswer = { req, cb -> viewModel.evaluateStudentAnswer(req, cb) },
                                        onClearCorrection = { viewModel.clearCorrectionState() },
                                        onAskTutor = { ch ->
                                            navController.navigate(
                                                Routes.aiTutor(
                                                    topic = ch.title,
                                                    summary = ch.scenarioContext,
                                                    category = TutorCategory.ETHICAL_CYBERSECURITY
                                                )
                                            )
                                        },
                                        onBack = { navController.popBackStack() },
                                        onSolved = { ch, daily -> viewModel.completeChallenge(ch, daily) },
                                        onOpenNextChallenge = { nextId ->
                                            navController.popBackStack()
                                            navController.navigate(Routes.challengePlay(nextId, false))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun mapLabCategory(engineType: com.example.domain.LabEngineType): TutorCategory = when (engineType) {
    com.example.domain.LabEngineType.LINUX_TERMINAL -> TutorCategory.LINUX
    com.example.domain.LabEngineType.NETWORK_SCANNER,
    com.example.domain.LabEngineType.IP_DNS_SIMULATOR,
    com.example.domain.LabEngineType.FIREWALL_CONFIG -> TutorCategory.NETWORKING
    com.example.domain.LabEngineType.CRYPTO_PLAYGROUND,
    com.example.domain.LabEngineType.PASSWORD_ANALYZER -> TutorCategory.CRYPTOGRAPHY
    com.example.domain.LabEngineType.SQL_INJECTION_DEFENSE,
    com.example.domain.LabEngineType.XSS_DEFENSE,
    com.example.domain.LabEngineType.API_SECURITY,
    com.example.domain.LabEngineType.WEB_HEADERS_AUDIT -> TutorCategory.WEB_SECURITY
    com.example.domain.LabEngineType.SECURE_CODING_LAB -> TutorCategory.SECURE_CODING
    com.example.domain.LabEngineType.DIGITAL_FORENSICS,
    com.example.domain.LabEngineType.LOG_ANALYSIS_LAB -> TutorCategory.DIGITAL_FORENSICS
    com.example.domain.LabEngineType.INCIDENT_RESPONSE -> TutorCategory.INCIDENT_RESPONSE
    com.example.domain.LabEngineType.CTF_PUZZLES -> TutorCategory.ETHICAL_CYBERSECURITY
}
