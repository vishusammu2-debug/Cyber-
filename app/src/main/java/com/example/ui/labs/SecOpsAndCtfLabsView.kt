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
import androidx.compose.material3.FilterChip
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
fun LogAnalysisLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    val logs = remember {
        listOf(
            "INFO" to "09:00:04 nginx: 200 GET /index.html src=10.0.2.15",
            "INFO" to "09:01:12 sshd: Accepted key for ops src=10.0.2.8",
            "WARN" to "09:02:30 nginx: 404 GET /wp-admin.php src=203.0.113.88",
            "ALERT" to "09:03:01 sshd: Failed password for admin src=198.51.100.77",
            "ALERT" to "09:03:03 sshd: Failed password for admin src=198.51.100.77",
            "ALERT" to "09:03:05 sshd: Failed password for root src=198.51.100.77",
            "ALERT" to "09:03:09 sshd: Accepted password for deploy src=198.51.100.77",
            "WARN" to "09:04:10 sudo: deploy ran /usr/bin/cat /etc/shadow src=198.51.100.77"
        )
    }
    var severityFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var ipAnswer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    val filtered = remember(severityFilter, searchQuery) {
        logs.filter { (sev, msg) ->
            (severityFilter == "ALL" || sev == severityFilter) &&
                (searchQuery.isBlank() || msg.contains(searchQuery, ignoreCase = true))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text("SIEM Log Explorer", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "WARN", "ALERT").forEach { sev ->
                    FilterChip(
                        selected = severityFilter == sev,
                        onClick = { severityFilter = sev },
                        label = { Text(sev) }
                    )
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search logs (e.g., sshd, Accepted, 198)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF070A0E))
                    .padding(10.dp)
            ) {
                filtered.forEach { (sev, line) ->
                    Text(
                        text = "[$sev] $line",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = when (sev) {
                            "ALERT" -> visuals.crimsonAccent
                            "WARN" -> visuals.amberAccent
                            else -> Color(0xFFD5DDE8)
                        },
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        SilverCard {
            Text("Forensic Finding", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Enter the external attacker IP that brute-forced SSH and gained access as 'deploy':",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = ipAnswer,
                onValueChange = { ipAnswer = it },
                label = { Text("Attacker IP address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (feedback != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (feedback!!.startsWith("Confirmed")) visuals.emeraldAccent else visuals.crimsonAccent
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            SilverPrimaryButton(
                text = "Submit IOC Finding",
                enabled = ipAnswer.isNotBlank(),
                onClick = {
                    if (ipAnswer.trim() == "198.51.100.77") {
                        feedback = "Confirmed! 198.51.100.77 triggered 3 failed attempts then logged into 'deploy' and escalated."
                        onLabCompleted(100, 1, 1)
                    } else {
                        feedback = "Filter by ALERT above and inspect the SSH brute-force source IP."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun FirewallConfigLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    var allowHttpsAny by remember { mutableStateOf(false) }
    var allowSshVpnOnly by remember { mutableStateOf(false) }
    var denySmbAny by remember { mutableStateOf(false) }
    var testRan by remember { mutableStateOf(false) }
    val visuals = LocalCybernexVisuals.current

    val packetResults = listOf(
        "HTTPS 443 from 203.0.113.5 (Customer)" to allowHttpsAny,
        "SSH 22 from 10.8.0.14 (Admin VPN)" to allowSshVpnOnly,
        "SSH 22 from 198.51.100.99 (Public Internet)" to allowSshVpnOnly, // allowed only from VPN => blocked from public
        "SMB 445 from 198.51.100.99 (Ransomware probe)" to denySmbAny
    )
    val passedCount = packetResults.count { it.second }

    SilverCard {
        Text("Edge Firewall Policy Table", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        RuleSwitchRow("ALLOW TCP 443 (HTTPS) from 0.0.0.0/0", allowHttpsAny) { allowHttpsAny = it }
        RuleSwitchRow("ALLOW TCP 22 (SSH) ONLY from 10.8.0.0/24 (VPN), DENY Any", allowSshVpnOnly) { allowSshVpnOnly = it }
        RuleSwitchRow("DENY TCP 445 (SMB) from 0.0.0.0/0", denySmbAny) { denySmbAny = it }

        Spacer(modifier = Modifier.height(10.dp))
        SilverPrimaryButton(
            text = "Run Simulated Packet Test",
            onClick = {
                testRan = true
                if (passedCount == 4) {
                    onLabCompleted(100, 4, 4)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (testRan) {
            Spacer(modifier = Modifier.height(10.dp))
            packetResults.forEach { (packet, ok) ->
                Text(
                    text = "${if (ok) "[PASS]" else "[FAIL]"} $packet",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ok) visuals.emeraldAccent else visuals.crimsonAccent,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun RuleSwitchRow(label: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Switch(checked = checked, onCheckedChange = onChanged)
    }
}

@Composable
fun DigitalForensicsLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    var selectedOpt by remember { mutableIntStateOf(-1) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text("Seized Evidence Artifacts", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            ArtifactBox(
                name = "Artifact A: invoice_2026.pdf",
                magic = "Hex: 25 50 44 46 (%PDF)",
                hashes = "Acquired: e3b0c4...91a | Current: e3b0c4...91a (MATCH)"
            )
            Spacer(modifier = Modifier.height(8.dp))
            ArtifactBox(
                name = "Artifact B: quarter_report.pdf",
                magic = "Hex: 7F 45 4C 46 (.ELF Linux Executable!)",
                hashes = "Acquired: 8f14e4...20b | Current: 8f14e4...20b (MATCH)"
            )
            Spacer(modifier = Modifier.height(8.dp))
            ArtifactBox(
                name = "Artifact C: syslog_export.txt",
                magic = "Hex: 32 30 32 36 (ASCII Text)",
                hashes = "Acquired: 99a1bc...77d | Current: 1122ff...00e (MISMATCH!)"
            )
        }

        SilverCard {
            Text("Forensic Conclusion", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Which finding accurately describes Artifacts B and C?",
                style = MaterialTheme.typography.bodySmall
            )
            val options = listOf(
                "Artifact B is an executable disguised as a PDF, and Artifact C failed chain-of-custody hash verification",
                "All three artifacts are genuine unmodified PDFs",
                "Artifact A was tampered with after acquisition"
            )
            options.forEachIndexed { idx, opt ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedOpt == idx, onClick = { selectedOpt = idx })
                    Text(opt, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (feedback != null) {
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedOpt == 0) visuals.emeraldAccent else visuals.crimsonAccent
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            SilverPrimaryButton(
                text = "Submit Forensic Report",
                enabled = selectedOpt >= 0,
                onClick = {
                    if (selectedOpt == 0) {
                        feedback = "Verified! Magic bytes reveal disguised ELF binaries, and SHA-256 mismatch proves Artifact C changed."
                        onLabCompleted(100, 1, 1)
                    } else {
                        feedback = "Re-check the hex headers and SHA-256 match status for B and C."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ArtifactBox(name: String, magic: String, hashes: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF070A0E))
            .padding(10.dp)
    ) {
        Text(name, style = MaterialTheme.typography.labelLarge, color = Color.White)
        Text(magic, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5DDE8))
        Text(hashes, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = Color(0xFFAAB6C8))
    }
}

@Composable
fun IncidentResponseLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    val stages = remember {
        listOf(
            Triple(
                "Stage 1 — Identification",
                "EDR alerts that host FIN-PC04 downloaded a suspicious macro attachment and spawned PowerShell.",
                listOf("Verify alert telemetry and check scope of affected hosts", "Immediately delete all company email accounts") to 0
            ),
            Triple(
                "Stage 2 — Containment",
                "Confirmed malicious script attempting lateral SMB scans across the finance VLAN.",
                listOf("Network-isolate FIN-PC04 via EDR while preserving memory/disk evidence", "Unplug the corporate internet router for everyone") to 0
            ),
            Triple(
                "Stage 3 — Eradication & Recovery",
                "Root cause identified as phished credentials plus a scheduled persistence task.",
                listOf("Revoke credentials/tokens, remove persistence, restore from clean verified backup", "Leave the old password active and hope it stops") to 0
            )
        )
    }

    var stageIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableIntStateOf(-1) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current
    val current = stages[stageIdx]

    SilverCard {
        Text(current.first, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Text(current.second, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        current.third.first.forEachIndexed { idx, opt ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selectedOpt == idx, onClick = { selectedOpt = idx })
                Text(opt, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (feedback != null) {
            Text(
                text = feedback!!,
                style = MaterialTheme.typography.bodySmall,
                color = if (feedback!!.startsWith("Optimal")) visuals.emeraldAccent else visuals.crimsonAccent
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
        SilverPrimaryButton(
            text = if (stageIdx < stages.lastIndex) "Execute IR Step" else "Complete IR Drill",
            enabled = selectedOpt >= 0,
            onClick = {
                if (selectedOpt == current.third.second) {
                    if (stageIdx < stages.lastIndex) {
                        stageIdx++
                        selectedOpt = -1
                        feedback = "Optimal tactical choice! Advancing to next PICERL phase."
                    } else {
                        feedback = "Optimal response! Incident contained, eradicated, and recovered cleanly."
                        onLabCompleted(100, stages.size, stages.size)
                    }
                } else {
                    feedback = "That step risks losing evidence or causing unnecessary outage. Re-evaluate."
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ApiSecurityLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    var selectedOpt by remember { mutableIntStateOf(-1) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text("Mock API Trace & JWT Payload", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF070A0E))
                    .padding(12.dp)
            ) {
                Text(
                    text = """
                        GET /api/v1/invoices/9002 HTTP/1.1
                        Authorization: Bearer <JWT>
                        
                        Decoded JWT Payload:
                        { "sub": "user_101", "role": "customer" }
                        
                        HTTP 200 OK:
                        { "invoiceId": 9002, "ownerId": "user_558", "total": "\$4,200" }
                    """.trimIndent(),
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = visuals.amberAccent
                )
            }
        }

        SilverCard {
            Text("Identify Flaw & Fix", style = MaterialTheme.typography.titleMedium)
            val options = listOf(
                "BOLA/IDOR: Enforce server-side check invoice.ownerId == jwt.sub before returning data",
                "Missing CSS styling on the JSON response",
                "Switch GET to HTTP instead of HTTPS"
            )
            options.forEachIndexed { idx, opt ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedOpt == idx, onClick = { selectedOpt = idx })
                    Text(opt, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (feedback != null) {
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedOpt == 0) visuals.emeraldAccent else visuals.crimsonAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            SilverPrimaryButton(
                text = "Submit API Audit",
                enabled = selectedOpt >= 0,
                onClick = {
                    if (selectedOpt == 0) {
                        feedback = "Spot on! Authentication proves who you are; object-level authorization proves what you may access."
                        onLabCompleted(100, 1, 1)
                    } else {
                        feedback = "Notice user_101 received user_558's invoice!"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun CtfPuzzlesLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    val stages = remember {
        listOf(
            Triple("Stage 1 (Beginner) — Encoded Token", "Artifact: Q05Ye0JBU0U2NF9ERUNPREV9 (Base64)", "CNX{BASE64_DECODE}"),
            Triple("Stage 2 (Intermediate) — Caesar Shift +3", "Artifact: FQA{FDHVDU_VKLIW} (Shift letters back by 3)", "CNX{CAESAR_SHIFT}"),
            Triple("Stage 3 (Advanced) — Hex Telemetry", "Artifact: 434e587b4845585f464f52454e534943537d (ASCII Hex)", "CNX{HEX_FORENSICS}")
        )
    }
    var stageIdx by remember { mutableIntStateOf(0) }
    var flagInput by remember { mutableStateOf("") }
    var solvedSet by remember { mutableStateOf(emptySet<Int>()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current
    val current = stages[stageIdx]

    SilverCard {
        Text("CTF Arena (${solvedSet.size}/${stages.size} Flags)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stages.forEachIndexed { idx, _ ->
                FilterChip(
                    selected = stageIdx == idx,
                    onClick = {
                        stageIdx = idx
                        flagInput = ""
                        feedback = null
                    },
                    label = {
                        Text(if (idx in solvedSet) "Stage ${idx + 1} ✓" else "Stage ${idx + 1}")
                    }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(current.first, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(6.dp))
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
                color = visuals.emeraldAccent
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = flagInput,
            onValueChange = { flagInput = it },
            label = { Text("Enter flag CNX{...}") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (feedback != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = feedback!!,
                style = MaterialTheme.typography.bodySmall,
                color = if (feedback!!.startsWith("Flag captured")) visuals.emeraldAccent else visuals.crimsonAccent
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        SilverPrimaryButton(
            text = "Submit Flag",
            enabled = flagInput.isNotBlank(),
            onClick = {
                if (flagInput.trim().equals(current.third, ignoreCase = true)) {
                    val updated = solvedSet + stageIdx
                    solvedSet = updated
                    feedback = "Flag captured! (${updated.size}/${stages.size})"
                    val score = ((updated.size.toFloat() / stages.size) * 100).toInt()
                    onLabCompleted(score, updated.size, stages.size)
                } else {
                    feedback = "Incorrect flag. Ensure exact CNX{...} formatting."
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
