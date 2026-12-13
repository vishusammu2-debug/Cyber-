package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.IndianLanguagesCatalog
import com.example.ai.MistakeEvaluation
import com.example.ai.MistakeVerdict
import com.example.ai.SpeechUiState
import com.example.ai.TutorSpeechController
import com.example.ai.VoiceAvailability
import com.example.data.local.UserPreferences
import com.example.ui.CorrectionUiState
import com.example.ui.theme.LocalCybernexVisuals

fun copyPlainText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}

@Composable
fun MistakeCorrectionPanel(
    correctionState: CorrectionUiState,
    preferences: UserPreferences,
    speechController: TutorSpeechController,
    speechState: SpeechUiState,
    onRetryEvaluation: () -> Unit,
    onAskFollowUp: ((MistakeEvaluation) -> Unit)? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (correctionState is CorrectionUiState.Idle) return

    val visuals = LocalCybernexVisuals.current
    val context = LocalContext.current
    val preferredLang = IndianLanguagesCatalog.findByCode(preferences.tutorLanguageCode).let {
        if (it.code == "auto") IndianLanguagesCatalog.ENGLISH else it
    }

    SilverCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mistake_correction_panel"),
        contentPadding = PaddingValues(14.dp)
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
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("CYBER GUARD Smart Correction", style = MaterialTheme.typography.titleSmall)
            }
            IconButton(
                onClick = {
                    speechController.stop()
                    onDismiss()
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close AI feedback")
            }
        }

        when (correctionState) {
            is CorrectionUiState.Evaluating -> {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(
                        text = "AI Brain is reviewing your answer & checking alternatives...",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            is CorrectionUiState.Error -> {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = correctionState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = visuals.amberAccent
                )
                if (!correctionState.fallbackApproach.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Reference Guidance:", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = correctionState.fallbackApproach,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                SilverOutlinedButton(
                    text = "Retry AI Feedback",
                    icon = Icons.Filled.Replay,
                    onClick = onRetryEvaluation,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            is CorrectionUiState.Result -> {
                val eval = correctionState.evaluation
                val (badgeText, accent, icon) = when (eval.verdict) {
                    MistakeVerdict.CORRECT -> Triple("Verified Correct", visuals.emeraldAccent, Icons.Filled.CheckCircle)
                    MistakeVerdict.PARTIALLY_CORRECT -> Triple("Partially Correct", visuals.amberAccent, Icons.Filled.Warning)
                    MistakeVerdict.NEEDS_CORRECTION -> Triple("Smart Mistake Breakdown", visuals.crimsonAccent, Icons.Filled.Warning)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = badgeText, accentColor = accent, icon = icon)
                    Text(
                        text = eval.languageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = eval.encouragement,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = visuals.emeraldAccent
                )

                if (eval.verdict != MistakeVerdict.CORRECT) {
                    if (eval.whatWentWrong.isNotBlank()) {
                        FeedbackSection("1. What Needs Correction", eval.whatWentWrong)
                    }
                    if (eval.whyIncorrect.isNotBlank()) {
                        FeedbackSection("2. Why It Matters", eval.whyIncorrect)
                    }
                }
                if (eval.correctApproach.isNotBlank()) {
                    FeedbackSection("3. Correct Defensive Approach", eval.correctApproach)
                }
                if (eval.howToAvoidNextTime.isNotBlank()) {
                    FeedbackSection("4. How to Avoid Next Time", eval.howToAvoidNextTime)
                }
                if (eval.correctedExample.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Corrected Example:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = eval.correctedExample,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                val voiceNote = when (val avail = speechState.voiceAvailability) {
                    is VoiceAvailability.TextOnlyFallback -> avail.reason
                    else -> null
                }
                if (voiceNote != null) {
                    Text(
                        text = voiceNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = visuals.amberAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (speechState.isSpeaking) {
                            IconButton(
                                onClick = { speechController.pause() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Pause, contentDescription = "Pause correction voice", tint = visuals.amberAccent)
                            }
                            IconButton(
                                onClick = { speechController.stop() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = "Stop correction voice")
                            }
                        } else if (speechState.isPaused) {
                            IconButton(
                                onClick = { speechController.resume() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Resume correction voice", tint = visuals.emeraldAccent)
                            }
                            IconButton(
                                onClick = { speechController.stop() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = "Stop correction voice")
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    speechController.speak(
                                        text = eval.toSpokenSummary(),
                                        language = preferredLang,
                                        gender = preferences.tutorVoiceGender,
                                        style = preferences.tutorVoiceStyle,
                                        rate = preferences.tutorSpeechRate
                                    )
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Read correction aloud", tint = visuals.emeraldAccent)
                            }
                        }

                        IconButton(
                            onClick = {
                                val fullCopy = buildString {
                                    appendLine(eval.encouragement)
                                    if (eval.whatWentWrong.isNotBlank()) appendLine("What went wrong: ${eval.whatWentWrong}")
                                    if (eval.whyIncorrect.isNotBlank()) appendLine("Why: ${eval.whyIncorrect}")
                                    if (eval.correctApproach.isNotBlank()) appendLine("Correct approach: ${eval.correctApproach}")
                                    if (eval.howToAvoidNextTime.isNotBlank()) appendLine("How to avoid: ${eval.howToAvoidNextTime}")
                                    if (eval.correctedExample.isNotBlank()) appendLine("Example: ${eval.correctedExample}")
                                }
                                copyPlainText(context, "CYBER GUARD Feedback", fullCopy)
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy correction feedback")
                        }
                    }

                    if (onAskFollowUp != null) {
                        TextButton(
                            onClick = { onAskFollowUp(eval) }
                        ) {
                            Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Ask 4D Tutor")
                        }
                    }
                }
            }

            CorrectionUiState.Idle -> Unit
        }
    }
}

@Composable
private fun FeedbackSection(title: String, body: String) {
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold
    )
    Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface
    )
}
