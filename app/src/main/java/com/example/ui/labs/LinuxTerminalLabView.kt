package com.example.ui.labs

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCybernexVisuals

@Composable
fun LinuxTerminalLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    val engine = remember { LinuxTerminalEngine() }
    var terminalState by remember { mutableStateOf(LinuxTerminalState()) }
    var commandInput by remember { mutableStateOf("") }
    val visuals = LocalCybernexVisuals.current

    fun runCommand(cmd: String) {
        if (cmd.isBlank()) return
        terminalState = engine.execute(terminalState, cmd)
        commandInput = ""
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Terminal Window
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF070A0E))
                .padding(14.dp)
        ) {
            Text(
                text = "SANDBOX SHELL • ${terminalState.currentDir}",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = visuals.emeraldAccent
            )
            Spacer(modifier = Modifier.height(8.dp))
            terminalState.lines.takeLast(14).forEach { line ->
                Text(
                    text = line.text,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        line.isError -> visuals.crimsonAccent
                        line.isCommand -> visuals.emeraldAccent
                        else -> Color(0xFFD5DDE8)
                    },
                    modifier = Modifier.padding(vertical = 1.dp)
                )
            }
        }

        // Quick command chips
        Text(
            text = "Quick Commands:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("help", "ls -la", "cd Logs", "grep FAILED auth.log", "ls -l Labs", "pwd", "whoami", "clear").forEach { quick ->
                AssistChip(
                    onClick = { runCommand(quick) },
                    label = {
                        Text(
                            text = quick,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = commandInput,
                onValueChange = { commandInput = it },
                label = { Text("Enter safe Linux command") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { runCommand(commandInput) }),
                modifier = Modifier
                    .weight(1f)
                    .testTag("linux_command_input")
            )
            IconButton(
                onClick = { runCommand(commandInput) },
                modifier = Modifier.testTag("linux_run_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Run command",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }

        SilverCard {
            Text(
                text = "Guided Tasks (${terminalState.solvedCount}/3)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            TaskRow("1. Reveal hidden files in home using 'ls -la'", terminalState.task1FoundHiddenEnv)
            TaskRow("2. Inspect 'auth.log' with 'cat' or 'grep FAILED'", terminalState.task2InspectedAuthLog)
            TaskRow("3. Audit file permissions in 'Labs' using 'ls -l Labs'", terminalState.task3CheckedPermissions)

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SilverOutlinedButton(
                    text = "Reset",
                    onClick = { terminalState = LinuxTerminalState() },
                    modifier = Modifier.weight(1f)
                )
                SilverPrimaryButton(
                    text = if (terminalState.solvedCount == 3) "Submit Lab (100 pts)" else "Complete Tasks (${terminalState.solvedCount}/3)",
                    enabled = terminalState.solvedCount > 0,
                    onClick = {
                        val score = ((terminalState.solvedCount / 3f) * 100).toInt().coerceAtLeast(35)
                        onLabCompleted(score, terminalState.solvedCount, 3)
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("submit_linux_lab")
                )
            }
        }
    }
}

@Composable
private fun TaskRow(label: String, done: Boolean) {
    val visuals = LocalCybernexVisuals.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) visuals.emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
