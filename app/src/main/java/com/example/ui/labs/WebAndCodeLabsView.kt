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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCybernexVisuals

@Composable
fun SqlInjectionLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    var usernameInput by remember { mutableStateOf("admin' OR '1'='1") }
    var useParameterized by remember { mutableStateOf(false) }
    var testedUnsafe by remember { mutableStateOf(true) }
    var selectedFix by remember { mutableIntStateOf(-1) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    val isBypassed = !useParameterized && usernameInput.contains("' OR '1'='1", ignoreCase = true)

    val simulatedQuery = if (useParameterized) {
        "PreparedStatement: SELECT id, role FROM users WHERE username = ?\nBound param[1] = \"$usernameInput\" (Treated strictly as literal text)"
    } else {
        "Unsafe SQL: SELECT id, role FROM users WHERE username = '$usernameInput'"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text("SQL Query Defense Simulator", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { usernameInput = "cyberlearner" }, label = { Text("Normal User") })
                AssistChip(onClick = { usernameInput = "admin' OR '1'='1" }, label = { Text("Sample Injection") })
            }
            OutlinedTextField(
                value = usernameInput,
                onValueChange = { usernameInput = it },
                label = { Text("Simulated Login Username Field") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Use Parameterized PreparedStatement", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = useParameterized,
                    onCheckedChange = {
                        useParameterized = it
                        if (!it) testedUnsafe = true
                    }
                )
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
                    text = simulatedQuery,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isBypassed) visuals.crimsonAccent else visuals.emeraldAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when {
                        isBypassed -> "SIMULATION RESULT: Auth bypassed! Condition '1'='1' evaluated true."
                        useParameterized -> "SIMULATION RESULT: Safe! Query searches for literal username; injection neutralized."
                        else -> "SIMULATION RESULT: Normal lookup, but string concatenation remains vulnerable."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isBypassed) visuals.crimsonAccent else Color(0xFFD5DDE8)
                )
            }
        }

        SilverCard {
            Text("Patch Verification", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Which coding pattern eliminates SQL Injection at the database driver level?",
                style = MaterialTheme.typography.bodySmall
            )
            val options = listOf(
                "PreparedStatement with '?' bound parameters",
                "String concatenation after removing spaces",
                "Base64-encoding the SQL table name"
            )
            options.forEachIndexed { idx, opt ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedFix == idx, onClick = { selectedFix = idx })
                    Text(opt, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (feedback != null) {
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedFix == 0 && useParameterized) visuals.emeraldAccent else visuals.crimsonAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            SilverPrimaryButton(
                text = "Submit SQLi Lab",
                enabled = selectedFix >= 0,
                onClick = {
                    if (selectedFix == 0 && useParameterized) {
                        feedback = "Great job! Parameterized queries separate SQL logic from user input."
                        onLabCompleted(if (testedUnsafe) 100 else 90, 1, 1)
                    } else if (!useParameterized) {
                        feedback = "Enable the 'Use Parameterized PreparedStatement' toggle above to verify the safe mode."
                    } else {
                        feedback = "Review the safe SQL output above and select PreparedStatement."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun XssDefenseLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    var payload by remember { mutableStateOf("<script>alert('XSS')</script>") }
    var htmlEscapeEnabled by remember { mutableStateOf(false) }
    var cspEnabled by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    val escapedOutput = remember(payload, htmlEscapeEnabled) {
        if (htmlEscapeEnabled) {
            payload
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
        } else {
            payload
        }
    }

    val isVulnerable = !htmlEscapeEnabled && (payload.contains("<script", ignoreCase = true) || payload.contains("onerror", ignoreCase = true))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text("XSS Output Sanitization Sandbox", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { payload = "<script>alert('XSS')</script>" }, label = { Text("Script Tag") })
                AssistChip(onClick = { payload = "<img src=x onerror=steal()>" }, label = { Text("Event Handler") })
            }
            OutlinedTextField(
                value = payload,
                onValueChange = { payload = it },
                label = { Text("Simulated Comment Input") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("HTML Entity Encoding", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = htmlEscapeEnabled, onCheckedChange = { htmlEscapeEnabled = it })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("CSP: script-src 'self'", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = cspEnabled, onCheckedChange = { cspEnabled = it })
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
                    text = "Rendered HTML:\n$escapedOutput",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isVulnerable && !cspEnabled) visuals.crimsonAccent else visuals.emeraldAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when {
                        htmlEscapeEnabled && cspEnabled -> "DEFENSE-IN-DEPTH: Output escaped + inline scripts blocked by CSP."
                        htmlEscapeEnabled -> "SAFE: Tags escaped into literal text."
                        cspEnabled -> "PARTIAL: CSP blocked script execution, but raw HTML injection still exists."
                        else -> "VULNERABLE: Unescaped tag would execute script in browser!"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (htmlEscapeEnabled) visuals.emeraldAccent else visuals.amberAccent
                )
            }
            if (feedback != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(feedback!!, style = MaterialTheme.typography.bodySmall, color = visuals.emeraldAccent)
            }
            Spacer(modifier = Modifier.height(10.dp))
            SilverPrimaryButton(
                text = "Verify XSS Defense-in-Depth",
                onClick = {
                    if (htmlEscapeEnabled && cspEnabled) {
                        feedback = "Passed! Combining HTML encoding with CSP stops both markup injection and script execution."
                        onLabCompleted(100, 1, 1)
                    } else {
                        feedback = "Enable both HTML Entity Encoding and Content-Security-Policy above for full defense-in-depth."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SecureCodingLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    val snippets = remember {
        listOf(
            Triple(
                "1. Secret Management (Kotlin)",
                "const val API_TOKEN = \"sk_live_99812_secret\"",
                listOf(
                    "Load token securely from BuildConfig / server vault",
                    "Rename variable from API_TOKEN to KEY_X",
                    "Reverse the string characters in code"
                ) to 0
            ),
            Triple(
                "2. Session Token Generation",
                "val token = java.util.Random().nextInt(999999).toString()",
                listOf(
                    "Use System.currentTimeMillis()",
                    "Use java.security.SecureRandom with >= 128 bits",
                    "Use user's email length"
                ) to 1
            ),
            Triple(
                "3. File Upload Path Handling",
                "val out = File(\"/uploads/\" + userFilename)",
                listOf(
                    "Strip directory separators & validate canonical path stays inside base dir",
                    "Allow '../' if filename ends in .png",
                    "Save directly to root '/'"
                ) to 0
            )
        )
    }

    var currentIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableIntStateOf(-1) }
    var solvedCount by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    val current = snippets[currentIdx]

    SilverCard {
        Text("Snippet ${currentIdx + 1} of ${snippets.size}: ${current.first}", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF070A0E))
                .padding(12.dp)
        ) {
            Text(
                text = current.second,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = visuals.amberAccent
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        current.third.first.forEachIndexed { idx, opt ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selectedOpt == idx, onClick = { selectedOpt = idx })
                Text(opt, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (feedback != null) {
            Text(
                text = feedback!!,
                style = MaterialTheme.typography.bodySmall,
                color = if (feedback!!.startsWith("Fixed")) visuals.emeraldAccent else visuals.crimsonAccent
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
        SilverPrimaryButton(
            text = if (currentIdx < snippets.lastIndex) "Apply Patch & Next" else "Finish Code Review",
            enabled = selectedOpt >= 0,
            onClick = {
                if (selectedOpt == current.third.second) {
                    val newSolved = maxOf(solvedCount, currentIdx + 1)
                    solvedCount = newSolved
                    if (currentIdx < snippets.lastIndex) {
                        currentIdx++
                        selectedOpt = -1
                        feedback = "Fixed! Moving to next snippet."
                    } else {
                        feedback = "Fixed! All 3 secure coding vulnerabilities patched."
                        onLabCompleted(100, snippets.size, snippets.size)
                    }
                } else {
                    feedback = "That patch leaves the security flaw open. Choose the safest defensive pattern."
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun WebHeadersAuditLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    var hsts by remember { mutableStateOf(false) }
    var csp by remember { mutableStateOf(false) }
    var xFrame by remember { mutableStateOf(false) }
    var noSniff by remember { mutableStateOf(false) }
    var httpOnlyCookie by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    val enabledCount = listOf(hsts, csp, xFrame, noSniff, httpOnlyCookie).count { it }
    val grade = when (enabledCount) {
        5 -> "A+"
        4 -> "A"
        3 -> "B"
        2 -> "C"
        1 -> "D"
        else -> "F"
    }

    SilverCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("portal.cybernex.local Audit", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Grade: $grade",
                style = MaterialTheme.typography.headlineSmall,
                color = if (enabledCount == 5) visuals.emeraldAccent else visuals.amberAccent
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        HeaderCheck("Strict-Transport-Security: max-age=31536000", hsts) { hsts = it }
        HeaderCheck("Content-Security-Policy: default-src 'self'", csp) { csp = it }
        HeaderCheck("X-Frame-Options: DENY", xFrame) { xFrame = it }
        HeaderCheck("X-Content-Type-Options: nosniff", noSniff) { noSniff = it }
        HeaderCheck("Set-Cookie: session=...; HttpOnly; Secure; SameSite=Lax", httpOnlyCookie) { httpOnlyCookie = it }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(feedback!!, style = MaterialTheme.typography.bodySmall, color = visuals.emeraldAccent)
        }
        Spacer(modifier = Modifier.height(10.dp))
        SilverPrimaryButton(
            text = "Run Final Security Audit ($enabledCount/5)",
            onClick = {
                if (enabledCount == 5) {
                    feedback = "Grade A+ achieved! All critical browser defense headers and cookie flags are active."
                    onLabCompleted(100, 5, 5)
                } else {
                    feedback = "Enable all 5 security headers above to eliminate downgrade, framing, and cookie theft risks."
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HeaderCheck(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onToggle)
        Text(label, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
    }
}
