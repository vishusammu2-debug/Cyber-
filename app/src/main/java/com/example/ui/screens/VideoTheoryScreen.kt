package com.example.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionDisabled
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import com.example.ai.AnswerEvaluationRequest
import com.example.ai.CyberGuardAiBrain
import com.example.ai.IndianLanguagesCatalog
import com.example.ai.MistakeEvaluation
import com.example.ai.TutorSpeechController
import com.example.data.CybernexDashboardData
import com.example.domain.AdminVideoMetadata
import com.example.domain.VideoChapter
import com.example.domain.VideoCurriculumCatalog
import com.example.domain.VideoLesson
import com.example.ui.CorrectionUiState
import com.example.ui.VideoStudyPackUiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.MistakeCorrectionPanel
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.copyPlainText
import com.example.ui.theme.LocalCybernexVisuals
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class VideoQualityPreset(val label: String, val maxWidth: Int?, val maxHeight: Int?) {
    AUTO("Auto", null, null),
    HD_720("720p", 1280, 720),
    SD_480("480p", 854, 480),
    SAVER_360("360p", 640, 360)
}

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoTheoryScreen(
    videoId: String,
    data: CybernexDashboardData,
    isOnline: Boolean,
    videoMetadata: AdminVideoMetadata?,
    studyPackState: VideoStudyPackUiState,
    correctionState: CorrectionUiState,
    onBack: () -> Unit,
    onToggleBookmark: (VideoLesson) -> Unit,
    onSaveWatchProgress: (String, Long, Long) -> Unit,
    onSetCustomStreamUrl: (String, String, String?) -> String?,
    onGenerateStudyPack: (VideoLesson, Boolean) -> Unit,
    onEvaluateAnswer: (AnswerEvaluationRequest, ((MistakeEvaluation) -> Unit)?) -> Unit,
    onClearCorrection: () -> Unit,
    onCompleteVideoQuiz: (VideoLesson, Int, Int) -> Unit,
    onAskFullTutor: (VideoLesson) -> Unit,
    onOpenNextVideo: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val video = VideoCurriculumCatalog.getVideoById(videoId)
    if (video == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Video Not Found") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { pad ->
            Column(modifier = Modifier.padding(pad).padding(16.dp)) {
                Text("Could not find requested video lesson.")
            }
        }
        return
    }

    val context = LocalContext.current
    val visuals = LocalCybernexVisuals.current
    val scope = rememberCoroutineScope()
    val config = LocalConfiguration.current
    val speechController = remember(context) { TutorSpeechController(context) }
    val speechState by speechController.state.collectAsStateWithLifecycle()

    DisposableEffect(speechController) {
        onDispose { speechController.shutdown() }
    }

    val prefs = data.preferences
    val preferredLang = remember(prefs.tutorLanguageCode) {
        IndianLanguagesCatalog.findByCode(prefs.tutorLanguageCode).let {
            if (it.code == "auto") IndianLanguagesCatalog.ENGLISH else it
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

    val savedProgress = data.videoProgressMap[video.id]
    val isBookmarked = data.bookmarks.any { it.itemId == video.id }
    val streamUrl = videoMetadata?.streamUrl ?: video.defaultStreamUrl
    val captionsUrl = videoMetadata?.captionsUrl ?: video.defaultCaptionsUrl
    val nextVideo = VideoCurriculumCatalog.videos.firstOrNull { it.orderNumber == video.orderNumber + 1 }

    // Media3 ExoPlayer Setup (only loads real stream when published)
    val trackSelector = remember(context) { DefaultTrackSelector(context) }
    val exoPlayer = remember(context, video.id) {
        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .build()
    }

    var isPlaying by remember(video.id) { mutableStateOf(false) }
    var playerError by remember(video.id) { mutableStateOf<String?>(null) }
    var currentPositionMs by remember(video.id) { mutableLongStateOf(savedProgress?.lastPositionMs ?: 0L) }
    var totalDurationMs by remember(video.id) { mutableLongStateOf(savedProgress?.durationMs ?: 0L) }
    var playbackSpeed by remember(video.id) { mutableFloatStateOf(1.0f) }
    var captionsEnabled by remember(video.id) { mutableStateOf(true) }
    var selectedQuality by remember(video.id) { mutableStateOf(VideoQualityPreset.AUTO) }
    var showQualityMenu by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(false) }
    var showStreamConfigDialog by remember { mutableStateOf(false) }

    // Pause-and-Ask AI Explanation State
    var videoQuestionInput by remember(video.id) { mutableStateOf("") }
    var aiAnswerStream by remember(video.id) { mutableStateOf<String?>(null) }
    var aiAnswerError by remember(video.id) { mutableStateOf<String?>(null) }
    var isAskingAi by remember(video.id) { mutableStateOf(false) }
    var showRevisionMode by remember(video.id) { mutableStateOf(false) }

    // Post-Video Practice Quiz State
    val quizSelections = remember(video.id) { mutableStateMapOf<Int, Int>() }
    var quizSubmitted by remember(video.id) { mutableStateOf(false) }
    var quizScore by remember(video.id) { mutableIntStateOf(0) }
    var lastEvaluationRequest by remember(video.id) { mutableStateOf<AnswerEvaluationRequest?>(null) }

    val activeChapter: VideoChapter = remember(currentPositionMs, video.chapters) {
        video.chapters.lastOrNull { currentPositionMs >= it.startMs } ?: video.chapters.first()
    }

    LaunchedEffect(streamUrl, captionsUrl, isOnline) {
        playerError = null
        if (!streamUrl.isNullOrBlank() && isOnline) {
            val builder = MediaItem.Builder().setUri(streamUrl)
            if (!captionsUrl.isNullOrBlank()) {
                val subtitleConfig = MediaItem.SubtitleConfiguration.Builder(android.net.Uri.parse(captionsUrl))
                    .setMimeType(MimeTypes.TEXT_VTT)
                    .setLanguage("en")
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build()
                builder.setSubtitleConfigurations(listOf(subtitleConfig))
            }
            exoPlayer.setMediaItem(builder.build())
            exoPlayer.prepare()
            val resumeMs = savedProgress?.lastPositionMs ?: 0L
            if (resumeMs > 1_000L) {
                exoPlayer.seekTo(resumeMs)
            }
        } else {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }
    }

    LaunchedEffect(captionsEnabled, selectedQuality) {
        val paramsBuilder = trackSelector.parameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !captionsEnabled)
        if (selectedQuality.maxWidth != null && selectedQuality.maxHeight != null) {
            paramsBuilder.setMaxVideoSize(selectedQuality.maxWidth!!, selectedQuality.maxHeight!!)
        } else {
            paramsBuilder.clearVideoSizeConstraints()
        }
        trackSelector.parameters = paramsBuilder.build()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!playing && exoPlayer.duration > 0L) {
                    onSaveWatchProgress(video.id, exoPlayer.currentPosition, exoPlayer.duration)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isPlaying = false
                playerError = "Stream playback error (${error.errorCodeName}). Chapters, AI Video Teacher & Quiz remain available below."
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            if (exoPlayer.duration > 0L) {
                onSaveWatchProgress(video.id, exoPlayer.currentPosition, exoPlayer.duration)
            }
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            onClearCorrection()
        }
    }

    LaunchedEffect(isPlaying, streamUrl) {
        while (isPlaying) {
            currentPositionMs = exoPlayer.currentPosition
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            if (dur > 0L) {
                totalDurationMs = dur
                onSaveWatchProgress(video.id, currentPositionMs, dur)
            }
            delay(1_000L)
        }
    }

    fun askAiAboutVideo(question: String) {
        if (question.isBlank() || isAskingAi) return
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        }
        isAskingAi = true
        aiAnswerError = null
        aiAnswerStream = ""
        val tsLabel = formatMediaTimestamp(currentPositionMs.takeIf { it > 0L } ?: activeChapter.startMs)
        scope.launch {
            val result = CyberGuardAiBrain.askAboutVideoChapter(
                video = video,
                chapter = activeChapter,
                pausedTimestampLabel = tsLabel,
                rawQuestion = question,
                preferredLanguageCode = prefs.tutorLanguageCode,
                scriptVariant = prefs.tutorScriptVariant,
                studentLevel = prefs.selectedLevel,
                isOnline = isOnline,
                onStreamingChunk = { chunk -> aiAnswerStream = chunk }
            )
            isAskingAi = false
            result.fold(
                onSuccess = { fullReply ->
                    aiAnswerStream = fullReply
                    if (prefs.aiAutoSpeak) {
                        speechController.speak(
                            text = fullReply,
                            language = preferredLang,
                            gender = prefs.tutorVoiceGender,
                            style = prefs.tutorVoiceStyle,
                            rate = prefs.tutorSpeechRate
                        )
                    }
                },
                onFailure = { err ->
                    aiAnswerError = err.message ?: "AI Video Teacher could not respond."
                }
            )
        }
        videoQuestionInput = ""
    }

    if (showStreamConfigDialog) {
        var urlInput by remember { mutableStateOf(streamUrl.orEmpty()) }
        var captionInput by remember { mutableStateOf(captionsUrl.orEmpty()) }
        var urlError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showStreamConfigDialog = false },
            title = { Text("Authorized Educational Stream URL") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter a verified HTTPS .mp4 or .m3u8 lesson stream URL (or leave blank to revert to curriculum mode). Admins can also publish streams via /video_library/${video.id}.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = {
                            urlInput = it
                            urlError = null
                        },
                        label = { Text("HTTPS Video URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = captionInput,
                        onValueChange = { captionInput = it },
                        label = { Text("Optional WebVTT Captions URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (urlError != null) {
                        Text(urlError!!, style = MaterialTheme.typography.labelSmall, color = visuals.crimsonAccent)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val err = onSetCustomStreamUrl(video.id, urlInput, captionInput)
                    if (err == null) {
                        showStreamConfigDialog = false
                    } else {
                        urlError = err
                    }
                }) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStreamConfigDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (isFullScreen && !streamUrl.isNullOrBlank()) {
        Dialog(
            onDismissRequest = { isFullScreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = true
                            player = exoPlayer
                        }
                    },
                    update = { pv -> pv.player = exoPlayer },
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { isFullScreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FullscreenExit,
                        contentDescription = "Exit full screen",
                        tint = Color.White
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Video ${video.orderNumber}: ${video.title}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showStreamConfigDialog = true }) {
                        Icon(Icons.Filled.Link, contentDescription = "Configure stream URL")
                    }
                    IconButton(onClick = { onToggleBookmark(video) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark video lesson",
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
                .padding(innerPadding)
                .testTag("video_theory_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header badges & attribution
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DifficultyBadge(video.difficulty)
                    StatusPill("${video.estimatedMinutes} min", MaterialTheme.colorScheme.primary)
                    if (savedProgress?.completed == true) {
                        StatusPill(
                            text = "Completed",
                            accentColor = visuals.emeraldAccent,
                            icon = Icons.Filled.CheckCircle
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(video.title, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "${video.subtitle} • ${videoMetadata?.licenseLabel ?: video.licenseLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Video Player Card (Real Media3 ExoPlayer when stream published; honest unavailable card otherwise)
            item {
                SilverCard(contentPadding = PaddingValues(12.dp)) {
                    if (!streamUrl.isNullOrBlank() && isOnline) {
                        val playerAspect = if (config.orientation == Configuration.ORIENTATION_LANDSCAPE) 16f / 9f else 16f / 9f
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(playerAspect)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black)
                        ) {
                            if (!isFullScreen) {
                                AndroidView(
                                    factory = { ctx ->
                                        PlayerView(ctx).apply {
                                            useController = false
                                            player = exoPlayer
                                        }
                                    },
                                    update = { pv -> pv.player = if (isFullScreen) null else exoPlayer },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (captionsEnabled) {
                                Text(
                                    text = "[${activeChapter.timestampLabel}] ${activeChapter.title}: ${activeChapter.scriptSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.65f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (playerError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(playerError!!, style = MaterialTheme.typography.bodySmall, color = visuals.amberAccent)
                        }

                        // Seek slider + timestamps
                        val sliderMax = totalDurationMs.coerceAtLeast(1L).toFloat()
                        Slider(
                            value = currentPositionMs.coerceIn(0L, sliderMax.toLong()).toFloat(),
                            onValueChange = { pos ->
                                currentPositionMs = pos.toLong()
                                exoPlayer.seekTo(currentPositionMs)
                            },
                            valueRange = 0f..sliderMax
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatMediaTimestamp(currentPositionMs), style = MaterialTheme.typography.labelSmall)
                            Text(formatMediaTimestamp(totalDurationMs), style = MaterialTheme.typography.labelSmall)
                        }

                        // Media3 Playback, Speed, Captions, Quality & Fullscreen Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(target)
                                    currentPositionMs = target
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.FastRewind, contentDescription = "Rewind 10 seconds")
                            }
                            IconButton(
                                onClick = {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                },
                                modifier = Modifier.size(48.dp).testTag("video_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause video" else "Play video",
                                    tint = visuals.emeraldAccent
                                )
                            }
                            IconButton(
                                onClick = {
                                    exoPlayer.seekTo(0L)
                                    exoPlayer.play()
                                    currentPositionMs = 0L
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Replay, contentDescription = "Replay from start")
                            }
                            IconButton(
                                onClick = {
                                    val dur = totalDurationMs.takeIf { it > 0L } ?: Long.MAX_VALUE
                                    val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(dur)
                                    exoPlayer.seekTo(target)
                                    currentPositionMs = target
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.FastForward, contentDescription = "Forward 10 seconds")
                            }
                            IconButton(
                                onClick = { captionsEnabled = !captionsEnabled },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (captionsEnabled) Icons.Filled.ClosedCaption else Icons.Filled.ClosedCaptionDisabled,
                                    contentDescription = "Toggle captions",
                                    tint = if (captionsEnabled) visuals.emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { showQualityMenu = true },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.HighQuality, contentDescription = "Video quality: ${selectedQuality.label}")
                                }
                                DropdownMenu(
                                    expanded = showQualityMenu,
                                    onDismissRequest = { showQualityMenu = false }
                                ) {
                                    VideoQualityPreset.entries.forEach { preset ->
                                        DropdownMenuItem(
                                            text = { Text("${preset.label}${if (preset == selectedQuality) " ✓" else ""}") },
                                            onClick = {
                                                selectedQuality = preset
                                                showQualityMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { isFullScreen = true },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Fullscreen, contentDescription = "Full-screen mode")
                            }
                        }

                        // Speed Presets
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                                FilterChip(
                                    selected = playbackSpeed == spd,
                                    onClick = {
                                        playbackSpeed = spd
                                        exoPlayer.setPlaybackSpeed(spd)
                                    },
                                    label = { Text("${spd}x", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    } else {
                        // Honest unavailability state — zero fake streams or fake playback animations
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (!isOnline) Icons.Filled.CloudOff else Icons.Filled.VideoLibrary,
                                contentDescription = null,
                                tint = visuals.amberAccent,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (!isOnline) "Offline — Video Stream Paused" else "Video Stream Pending Admin Publication",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (!isOnline) {
                                        "Reconnect to stream video. Structured chapters, synchronized transcript, and quiz work offline."
                                    } else {
                                        "No remote stream URL is published in /video_library/${video.id} yet. Select any chapter below to study the grounded script, ask the AI Video Teacher, or attach an HTTPS educator stream URL."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        SilverOutlinedButton(
                            text = "Attach HTTPS Educator Stream URL",
                            icon = Icons.Filled.Link,
                            onClick = { showStreamConfigDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Chapter Navigation & Synchronized Transcript
            item {
                SilverCard {
                    Text("Lesson Chapters (${video.chapters.size})", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    video.chapters.forEach { ch ->
                        val isCurrent = ch.id == activeChapter.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isCurrent) visuals.emeraldAccent.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.surfaceContainerLowest
                                )
                                .border(
                                    1.dp,
                                    if (isCurrent) visuals.emeraldAccent else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    currentPositionMs = ch.startMs
                                    if (!streamUrl.isNullOrBlank() && isOnline) {
                                        exoPlayer.seekTo(ch.startMs)
                                    }
                                    if (savedProgress == null && totalDurationMs == 0L) {
                                        onSaveWatchProgress(video.id, ch.startMs, video.estimatedMinutes * 60_000L)
                                    }
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatusPill(
                                text = ch.timestampLabel,
                                accentColor = if (isCurrent) visuals.emeraldAccent else MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ch.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = ch.scriptSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Pause-and-Ask Shared AI Video Explanation
            item {
                SilverCard(modifier = Modifier.testTag("video_pause_ask_card")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = visuals.emeraldAccent)
                            Text("Pause & Ask AI Teacher", style = MaterialTheme.typography.titleMedium)
                        }
                        StatusPill(activeChapter.timestampLabel, visuals.emeraldAccent)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Grounded in Chapter \"${activeChapter.title}\" • Answers in ${preferredLang.name}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Explain this chapter simpler",
                            "Give a real-world example",
                            "Explain with a diagram",
                            "Repeat key points step-by-step"
                        ).forEach { chipPrompt ->
                            AssistChip(
                                onClick = { askAiAboutVideo(chipPrompt) },
                                enabled = !isAskingAi,
                                label = { Text(chipPrompt, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = videoQuestionInput,
                            onValueChange = { videoQuestionInput = it },
                            label = { Text("Pause & ask about ${activeChapter.title}...") },
                            singleLine = false,
                            maxLines = 2,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("video_ai_question_input")
                        )
                        IconButton(
                            onClick = { askAiAboutVideo(videoQuestionInput) },
                            enabled = videoQuestionInput.isNotBlank() && !isAskingAi,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Ask AI about video")
                        }
                    }

                    if (isAskingAi) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("AI Teacher reviewing chapter notes...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (aiAnswerError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(aiAnswerError!!, style = MaterialTheme.typography.bodySmall, color = visuals.amberAccent)
                    }
                    if (!aiAnswerStream.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .border(1.dp, visuals.emeraldAccent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(aiAnswerStream!!, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        if (speechState.isSpeaking) speechController.stop()
                                        else speechController.speak(
                                            text = aiAnswerStream!!,
                                            language = preferredLang,
                                            gender = prefs.tutorVoiceGender,
                                            style = prefs.tutorVoiceStyle,
                                            rate = prefs.tutorSpeechRate
                                        )
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (speechState.isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Read video answer aloud"
                                    )
                                }
                                TextButton(onClick = { copyPlainText(context, "AI Video Answer", aiAnswerStream!!) }) {
                                    Text("Copy")
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SilverOutlinedButton(
                        text = "Open Full 4D Classroom For Follow-Up",
                        icon = Icons.Filled.RecordVoiceOver,
                        onClick = { onAskFullTutor(video) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Post-Video AI Theory Teacher + Grounded Notes & Revision Mode
            item {
                SilverCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AI Theory Teacher & Notes", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { showRevisionMode = !showRevisionMode }) {
                            Text(if (showRevisionMode) "Standard Notes" else "Quick Revision")
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    if (showRevisionMode) {
                        Text("Quick Revision Highlights:", style = MaterialTheme.typography.labelSmall, color = visuals.emeraldAccent)
                        video.chapters.forEach { ch ->
                            ch.keyPoints.forEach { kp ->
                                Text("• [${ch.timestampLabel}] $kp", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    } else {
                        Text("Key Definitions:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        video.definitions.forEach { def ->
                            Text("• ${def.term}: ${def.definition}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Real-World Examples:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        video.examples.forEach { ex ->
                            Text("• $ex", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    when (studyPackState) {
                        VideoStudyPackUiState.Idle -> {
                            SilverOutlinedButton(
                                text = "Generate AI Study Pack (${preferredLang.name})",
                                icon = Icons.Filled.AutoAwesome,
                                onClick = { onGenerateStudyPack(video, false) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        VideoStudyPackUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Preparing ${preferredLang.name} study pack & revision guide...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is VideoStudyPackUiState.Error -> {
                            Text(studyPackState.message, style = MaterialTheme.typography.bodySmall, color = visuals.amberAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            SilverOutlinedButton(
                                text = "Retry AI Study Pack",
                                onClick = { onGenerateStudyPack(video, true) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        is VideoStudyPackUiState.Ready -> {
                            val pack = studyPackState.pack
                            Text("AI Study Pack (${pack.languageName}):", style = MaterialTheme.typography.titleSmall, color = visuals.emeraldAccent)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(pack.topicSummary, style = MaterialTheme.typography.bodySmall)
                            if (pack.keyPoints.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Key Takeaways:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                pack.keyPoints.forEach { pt ->
                                    Text("• $pt", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (pack.practiceQuestion.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("AI Practice Check: ${pack.practiceQuestion}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                if (pack.practiceHint.isNotBlank()) {
                                    Text("Hint: ${pack.practiceHint}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SilverOutlinedButton(
                                    text = if (speechState.isSpeaking) "Stop Voice" else "Read Notes Aloud",
                                    icon = if (speechState.isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    onClick = {
                                        if (speechState.isSpeaking) {
                                            speechController.stop()
                                        } else {
                                            val spoken = buildString {
                                                append(pack.topicSummary).append(". ")
                                                pack.keyPoints.forEach { append(it).append(". ") }
                                            }
                                            speechController.speak(
                                                text = spoken,
                                                language = preferredLang,
                                                gender = prefs.tutorVoiceGender,
                                                style = prefs.tutorVoiceStyle,
                                                rate = prefs.tutorSpeechRate
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                SilverOutlinedButton(
                                    text = "Regenerate",
                                    onClick = { onGenerateStudyPack(video, true) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Post-Video Practice Quiz + Smart Mistake Correction
            item {
                SilverCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = visuals.emeraldAccent)
                        Text("Video Practice Quiz (${video.quiz.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    video.quiz.forEachIndexed { qIdx, q ->
                        Text("${qIdx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleSmall)
                        q.options.forEachIndexed { optIdx, opt ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = quizSelections[qIdx] == optIdx,
                                    onClick = { if (!quizSubmitted) quizSelections[qIdx] = optIdx }
                                )
                                Text(opt, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (quizSubmitted) {
                            val chosen = quizSelections[qIdx] ?: -1
                            val isCorrect = chosen == q.correctIndex
                            Text(
                                text = if (isCorrect) "✓ Correct: ${q.explanation}" else "✗ Needs review: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCorrect) visuals.emeraldAccent else visuals.crimsonAccent
                            )
                            if (!isCorrect && chosen >= 0) {
                                TextButton(
                                    onClick = {
                                        val req = AnswerEvaluationRequest(
                                            sourceType = "VIDEO_QUIZ",
                                            topicTitle = video.title,
                                            questionPrompt = q.prompt,
                                            studentAnswer = q.options.getOrElse(chosen) { "Option $chosen" },
                                            referenceAnswer = q.options[q.correctIndex],
                                            curriculumExplanation = q.explanation,
                                            studentLevel = prefs.selectedLevel,
                                            preferredLanguageCode = prefs.tutorLanguageCode,
                                            scriptVariant = prefs.tutorScriptVariant
                                        )
                                        lastEvaluationRequest = req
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
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Explain My Mistake with AI Teacher")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (quizSubmitted) {
                        Text(
                            text = "Quiz Score: $quizScore / ${video.quiz.size}",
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
                            if (nextVideo != null) {
                                SilverPrimaryButton(
                                    text = "Next Video",
                                    onClick = { onOpenNextVideo(nextVideo.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        SilverPrimaryButton(
                            text = "Submit Video Quiz",
                            enabled = quizSelections.size == video.quiz.size,
                            onClick = {
                                val score = video.quiz.indices.count { i ->
                                    quizSelections[i] == video.quiz[i].correctIndex
                                }
                                quizScore = score
                                quizSubmitted = true
                                onCompleteVideoQuiz(video, score, video.quiz.size)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_video_quiz")
                        )
                    }
                }
            }

            // Shared Smart Mistake Correction Panel (if invoked)
            if (correctionState !is CorrectionUiState.Idle) {
                item {
                    MistakeCorrectionPanel(
                        correctionState = correctionState,
                        preferences = prefs,
                        speechController = speechController,
                        speechState = speechState,
                        onRetryEvaluation = {
                            lastEvaluationRequest?.let { req ->
                                onEvaluateAnswer(req, null)
                            }
                        },
                        onAskFollowUp = { _ -> onAskFullTutor(video) },
                        onDismiss = onClearCorrection
                    )
                }
            }
        }
    }
}

private fun formatMediaTimestamp(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val mins = totalSec / 60
    val secs = totalSec % 60
    return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
}
