package com.example.ui.labs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCybernexVisuals
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64
import kotlin.math.log2
import kotlin.math.roundToInt

data class PasswordAnalysisResult(
    val entropyBits: Double,
    val rating: String,
    val estimatedCrackTime: String,
    val warnings: List<String>
)

fun analyzeSamplePassword(password: String): PasswordAnalysisResult {
    if (password.isEmpty()) {
        return PasswordAnalysisResult(0.0, "Empty", "Instant", listOf("Enter a fictional sample password to analyze."))
    }
    var pool = 0
    if (password.any { it.isLowerCase() }) pool += 26
    if (password.any { it.isUpperCase() }) pool += 26
    if (password.any { it.isDigit() }) pool += 10
    if (password.any { !it.isLetterOrDigit() }) pool += 32
    if (pool == 0) pool = 1

    val rawEntropy = password.length * log2(pool.toDouble())
    val warnings = mutableListOf<String>()
    val lower = password.lowercase()
    if (password.length < 12) warnings.add("Length under 12 characters is vulnerable to brute-force.")
    if (listOf("password", "admin", "qwerty", "123456", "letmein", "cybernex").any { it in lower }) {
        warnings.add("Contains a predictable dictionary or keyboard pattern.")
    }
    if (Regex("(.)\\1{2,}").containsMatchIn(password)) {
        warnings.add("Contains repeated characters (e.g., 'aaa' or '111').")
    }

    val adjustedEntropy = (rawEntropy - warnings.size * 14.0).coerceAtLeast(0.0)
    val (rating, crackTime) = when {
        adjustedEntropy < 35 -> "Weak" to "Seconds to minutes"
        adjustedEntropy < 55 -> "Moderate" to "Days to months"
        adjustedEntropy < 75 -> "Strong" to "Decades+"
        else -> "Very Strong" to "Centuries+ (offline resistant)"
    }
    return PasswordAnalysisResult(adjustedEntropy, rating, crackTime, warnings)
}

@Composable
fun PasswordAnalyzerLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    var sampleInput by remember { mutableStateOf("P@ssw0rd123") }
    val analysis = remember(sampleInput) { analyzeSamplePassword(sampleInput) }
    val visuals = LocalCybernexVisuals.current
    var feedback by remember { mutableStateOf<String?>(null) }

    val progress = (analysis.entropyBits / 90.0).toFloat().coerceIn(0f, 1f)
    val barColor = when {
        analysis.entropyBits < 40 -> visuals.crimsonAccent
        analysis.entropyBits < 70 -> visuals.amberAccent
        else -> visuals.emeraldAccent
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text(
                text = "Local Sandbox Only — Never enter real personal passwords.",
                style = MaterialTheme.typography.labelSmall,
                color = visuals.amberAccent
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("qwerty123", "Tr0ub4dor&3", "cedar-orbit-quartz-94").forEach { preset ->
                    AssistChip(
                        onClick = { sampleInput = preset },
                        label = { Text(preset.take(12)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = sampleInput,
                onValueChange = { sampleInput = it },
                label = { Text("Sample Test Passphrase") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_sample_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = barColor,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Rating: ${analysis.rating} (${analysis.entropyBits.roundToInt()} bits)",
                style = MaterialTheme.typography.titleSmall,
                color = barColor
            )
            Text(
                text = "Estimated offline crack resistance: ${analysis.estimatedCrackTime}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (analysis.warnings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                analysis.warnings.forEach { warn ->
                    Text(
                        text = "• $warn",
                        style = MaterialTheme.typography.bodySmall,
                        color = visuals.crimsonAccent
                    )
                }
            }
        }

        SilverCard {
            Text("Objective: Craft >= 70 bits with 0 warnings", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            if (feedback != null) {
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (analysis.entropyBits >= 70 && analysis.warnings.isEmpty()) visuals.emeraldAccent else visuals.crimsonAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            SilverPrimaryButton(
                text = "Verify Passphrase Strength",
                onClick = {
                    if (analysis.entropyBits >= 70 && analysis.warnings.isEmpty()) {
                        feedback = "Excellent! High-entropy passphrases dramatically slow offline hashing attacks."
                        onLabCompleted(100, 1, 1)
                    } else {
                        feedback = "Try a longer 16+ char multi-word passphrase with mixed symbols/numbers and no common words."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verify_password_lab")
            )
        }
    }
}

fun sha256Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
        .digest(input.toByteArray(StandardCharsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}

fun caesarTransform(input: String, shift: Int): String {
    val normalizedShift = ((shift % 26) + 26) % 26
    return input.map { ch ->
        when (ch) {
            in 'a'..'z' -> ('a' + (ch - 'a' + normalizedShift) % 26)
            in 'A'..'Z' -> ('A' + (ch - 'A' + normalizedShift) % 26)
            else -> ch
        }
    }.joinToString("")
}

@Composable
fun CryptoPlaygroundLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0=SHA256, 1=Base64, 2=Caesar
    var textInput by remember { mutableStateOf("CYBERNEX") }
    var shift by remember { mutableFloatStateOf(3f) }
    var challengeInput by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    val outputText = remember(mode, textInput, shift) {
        when (mode) {
            0 -> sha256Hex(textInput)
            1 -> Base64.getEncoder().encodeToString(textInput.toByteArray(StandardCharsets.UTF_8))
            else -> caesarTransform(textInput, shift.roundToInt())
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text("Interactive Crypto Workbench", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("SHA-256", "Base64", "Caesar").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = mode == idx,
                        onClick = { mode = idx },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text("Input Plaintext") },
                modifier = Modifier.fillMaxWidth()
            )
            if (mode == 2) {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Caesar Shift: +${shift.roundToInt()}", style = MaterialTheme.typography.labelSmall)
                Slider(value = shift, onValueChange = { shift = it }, valueRange = 1f..25f)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF070A0E))
                    .padding(12.dp)
            ) {
                Text(
                    text = outputText,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = visuals.emeraldAccent
                )
            }
        }

        SilverCard {
            Text("Crypto Challenge", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Decode this Base64 token: U0hBMjU2X0lTX09ORV9XQVk= (tip: Base64 is encoding, not encryption!)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = challengeInput,
                onValueChange = { challengeInput = it },
                label = { Text("Decoded string") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (feedback != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (feedback!!.startsWith("Correct")) visuals.emeraldAccent else visuals.crimsonAccent
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            SilverPrimaryButton(
                text = "Verify Decoded Output",
                enabled = challengeInput.isNotBlank(),
                onClick = {
                    if (challengeInput.trim().equals("SHA256_IS_ONE_WAY", ignoreCase = true)) {
                        feedback = "Correct! Base64 is trivially reversible without any key; SHA-256 is one-way."
                        onLabCompleted(100, 1, 1)
                    } else {
                        feedback = "Not quite — verify exact uppercase wording (hint: SHA256_IS_...)."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
