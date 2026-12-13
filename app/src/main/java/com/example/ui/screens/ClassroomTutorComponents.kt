package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.SpeechUiState
import com.example.ai.TutorCategory
import com.example.ai.TutorLanguage
import com.example.ai.TutorMode
import com.example.ai.VoiceAvailability
import com.example.data.local.TutorVoiceGender
import com.example.ui.components.SilverCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCybernexVisuals
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun TutorAvatar4DCanvas(
    gender: TutorVoiceGender,
    isSpeaking: Boolean,
    isThinking: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    avatarSizeDp: Int = 74
) {
    val visuals = LocalCybernexVisuals.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = when {
        isSpeaking -> visuals.emeraldAccent
        isThinking -> visuals.amberAccent
        else -> MaterialTheme.colorScheme.secondary
    }

    val pulseProgress: Float = if (reduceMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "tutor_4d")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isSpeaking) 750 else 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "tutor_pulse"
        )
        anim
    }

    Box(
        modifier = modifier.size(avatarSizeDp.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(avatarSizeDp.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val headBob = if (reduceMotion) 0f else (pulseProgress - 0.5f) * (if (isSpeaking) 3.5f else 2.0f)

            // Outer volumetric 4D depth rings
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(accentColor.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.5f
                ),
                radius = w * 0.48f
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.45f),
                radius = w * (0.40f + if (isSpeaking && !reduceMotion) pulseProgress * 0.04f else 0f),
                style = Stroke(width = 2.2f)
            )

            // Teacher silhouette (head + shoulders in metallic silver)
            val headCenter = Offset(cx, cy * 0.80f + headBob)
            drawCircle(
                color = primaryColor,
                radius = w * 0.16f,
                center = headCenter
            )
            if (gender == TutorVoiceGender.FEMALE) {
                drawArc(
                    color = accentColor.copy(alpha = 0.85f),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(headCenter.x - w * 0.19f, headCenter.y - w * 0.19f),
                    size = Size(w * 0.38f, w * 0.38f),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            } else {
                drawLine(
                    color = accentColor.copy(alpha = 0.85f),
                    start = Offset(headCenter.x - w * 0.13f, headCenter.y - w * 0.15f),
                    end = Offset(headCenter.x + w * 0.13f, headCenter.y - w * 0.15f),
                    strokeWidth = 3.2f,
                    cap = StrokeCap.Round
                )
            }

            // Friendly eyes
            drawCircle(
                color = Color(0xFF0A0C10),
                radius = 2.2f,
                center = Offset(headCenter.x - w * 0.055f, headCenter.y - 1f)
            )
            drawCircle(
                color = Color(0xFF0A0C10),
                radius = 2.2f,
                center = Offset(headCenter.x + w * 0.055f, headCenter.y - 1f)
            )

            // Speaking mouth / smile
            val mouthHeight = if (isSpeaking && !reduceMotion) 3.5f + abs(sin(pulseProgress * 3.14f)) * 4f else 2.2f
            drawOval(
                color = Color(0xFF0A0C10),
                topLeft = Offset(headCenter.x - w * 0.05f, headCenter.y + w * 0.045f),
                size = Size(w * 0.10f, mouthHeight)
            )

            // Shoulders arc
            drawArc(
                color = primaryColor.copy(alpha = 0.9f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.25f, cy * 1.12f + headBob * 0.4f),
                size = Size(w * 0.50f, h * 0.44f)
            )
        }
    }
}

@Composable
fun ClassroomTeachingBoard(
    category: TutorCategory,
    mode: TutorMode,
    effectiveLanguage: TutorLanguage,
    highlights: List<String>,
    highlightedStepIndex: Int,
    onSelectStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val visuals = LocalCybernexVisuals.current
    val boardSurface = MaterialTheme.colorScheme.surfaceContainerLowest
    val activeHighlight = highlightedStepIndex.coerceIn(0, (highlights.size - 1).coerceAtLeast(0))

    SilverCard(
        modifier = modifier.testTag("tutor_classroom_board"),
        contentPadding = PaddingValues(if (compact) 8.dp else 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${category.displayName} • ${mode.displayName}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = effectiveLanguage.name,
                accentColor = visuals.emeraldAccent
            )
        }

        if (compact) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = highlights.getOrNull(activeHighlight) ?: category.diagramNodes.joinToString(" → "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Spacer(modifier = Modifier.height(8.dp))

            // Interactive Concept Diagram Flow Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(boardSurface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                category.diagramNodes.forEachIndexed { idx, node ->
                    val isNodeActive = (activeHighlight % category.diagramNodes.size) == idx
                    Surface(
                        color = if (isNodeActive) visuals.emeraldAccent.copy(alpha = 0.18f)
                        else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isNodeActive) visuals.emeraldAccent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.clickable {
                            if (idx < highlights.size) onSelectStep(idx)
                        }
                    ) {
                        Text(
                            text = node,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isNodeActive) visuals.emeraldAccent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            maxLines = 1
                        )
                    }
                    if (idx < category.diagramNodes.lastIndex) {
                        Text(
                            text = "→",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Key Lesson Takeaways on Board
            highlights.forEachIndexed { idx, point ->
                val selected = idx == activeHighlight
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) visuals.emeraldAccent.copy(alpha = 0.10f)
                            else Color.Transparent
                        )
                        .clickable { onSelectStep(idx) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${idx + 1}.",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) visuals.emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun TutorSpeechControlBar(
    speechState: SpeechUiState,
    hasTeacherMessage: Boolean,
    onSpeakLatest: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onRepeat: () -> Unit,
    onSlower: () -> Unit,
    onFaster: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalCybernexVisuals.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (speechState.isSpeaking) Icons.Filled.RecordVoiceOver else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = if (speechState.isSpeaking) visuals.emeraldAccent else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                val statusLabel = when (val avail = speechState.voiceAvailability) {
                    VoiceAvailability.Checking -> "Checking voice pack..."
                    is VoiceAvailability.Ready -> if (speechState.isSpeaking) "Speaking (${avail.voiceLabel})"
                    else if (speechState.isPaused) "Paused • ${avail.voiceLabel}"
                    else "Voice Ready: ${avail.voiceLabel}"
                    is VoiceAvailability.TextOnlyFallback -> avail.reason
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (speechState.voiceAvailability is VoiceAvailability.Ready) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        visuals.amberAccent
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${String.format("%.2f", speechState.currentRate)}x",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onSlower,
                modifier = Modifier.size(48.dp).testTag("tutor_voice_slower")
            ) {
                Icon(Icons.Filled.FastRewind, contentDescription = "Slow down voice")
            }

            if (speechState.isSpeaking) {
                IconButton(
                    onClick = onPause,
                    modifier = Modifier.size(48.dp).testTag("tutor_voice_pause")
                ) {
                    Icon(Icons.Filled.Pause, contentDescription = "Pause tutor voice", tint = visuals.amberAccent)
                }
            } else if (speechState.isPaused) {
                IconButton(
                    onClick = onResume,
                    modifier = Modifier.size(48.dp).testTag("tutor_voice_resume")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Resume tutor voice", tint = visuals.emeraldAccent)
                }
            } else {
                IconButton(
                    onClick = onSpeakLatest,
                    enabled = hasTeacherMessage,
                    modifier = Modifier.size(48.dp).testTag("tutor_voice_speak")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Speak explanation aloud", tint = visuals.emeraldAccent)
                }
            }

            IconButton(
                onClick = onStop,
                enabled = speechState.isSpeaking || speechState.isPaused,
                modifier = Modifier.size(48.dp).testTag("tutor_voice_stop")
            ) {
                Icon(Icons.Filled.Stop, contentDescription = "Stop tutor voice")
            }

            IconButton(
                onClick = onRepeat,
                enabled = hasTeacherMessage,
                modifier = Modifier.size(48.dp).testTag("tutor_voice_repeat")
            ) {
                Icon(Icons.Filled.Replay, contentDescription = "Replay explanation")
            }

            IconButton(
                onClick = onFaster,
                modifier = Modifier.size(48.dp).testTag("tutor_voice_faster")
            ) {
                Icon(Icons.Filled.FastForward, contentDescription = "Speed up voice")
            }
        }
    }
}
