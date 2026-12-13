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
fun NetworkScannerLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    val hosts = remember {
        listOf(
            "10.0.1.1 (Edge Gateway)" to "22/tcp OPEN OpenSSH 9.6\n443/tcp OPEN TLSv1.3 Gateway\nLatency: 1.2ms (Healthy)",
            "10.0.1.10 (Web Portal)" to "80/tcp OPEN Redirect -> 443\n443/tcp OPEN nginx 1.26 HTTPS\nLatency: 2.4ms (Hardened)",
            "10.0.1.25 (Legacy Switch)" to "21/tcp OPEN vsftpd (Cleartext FTP)\n23/tcp OPEN telnetd (Cleartext Telnet!)\nLatency: 3.8ms (ALERT: Insecure ports)"
        )
    }
    var selectedHostIdx by remember { mutableIntStateOf(0) }
    var scannedHosts by remember { mutableStateOf(setOf(0)) }
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text("Simulated Subnet: 10.0.1.0/24", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                hosts.forEachIndexed { idx, (label, _) ->
                    FilterChip(
                        selected = selectedHostIdx == idx,
                        onClick = {
                            selectedHostIdx = idx
                            scannedHosts = scannedHosts + idx
                        },
                        label = { Text(label.substringBefore(" ")) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF070A0E))
                    .padding(12.dp)
            ) {
                Text(
                    text = "TARGET: ${hosts[selectedHostIdx].first}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = visuals.emeraldAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = hosts[selectedHostIdx].second,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD5DDE8)
                )
            }
        }

        SilverCard {
            Text("Audit Question", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "After inspecting all 3 simulated hosts, which host exposes unencrypted cleartext management ports?",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            val options = listOf(
                "10.0.1.1 (Edge Gateway)",
                "10.0.1.10 (Web Portal)",
                "10.0.1.25 (Legacy Switch - Ports 21 & 23)"
            )
            options.forEachIndexed { idx, opt ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(selected = selectedAnswer == idx, onClick = { selectedAnswer = idx })
                    Text(opt, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (feedback != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedAnswer == 2) visuals.emeraldAccent else visuals.crimsonAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            SilverPrimaryButton(
                text = "Submit Network Audit",
                enabled = selectedAnswer >= 0,
                onClick = {
                    if (selectedAnswer == 2) {
                        feedback = "Correct! Telnet (23) and FTP (21) expose credentials in plaintext and should be replaced with SSH/SFTP."
                        onLabCompleted(if (scannedHosts.size == 3) 100 else 85, 1, 1)
                    } else {
                        feedback = "Not quite — inspect host 10.0.1.25 in the scanner above."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun IpDnsSimulatorLabView(
    onLabCompleted: (score: Int, solved: Int, total: Int) -> Unit
) {
    val dnsTable = remember {
        mapOf(
            "nexus-bank.internal" to mapOf(
                "A" to "10.24.8.15 (TTL 300s) — Private RFC 1918",
                "MX" to "10 mail.nexus-bank.internal",
                "TXT" to "\"v=spf1 ip4:198.51.100.10 -all\" (Strict SPF anti-spoofing)"
            ),
            "academy.cybernex.local" to mapOf(
                "A" to "192.168.50.20 (TTL 600s) — Private Lab Host",
                "MX" to "10 smtp.academy.cybernex.local",
                "TXT" to "\"v=spf1 ~all\" (SoftFail — weaker spoofing policy)"
            )
        )
    }
    var selectedDomain by remember { mutableStateOf("nexus-bank.internal") }
    var selectedType by remember { mutableStateOf("TXT") }
    var ipInput by remember { mutableStateOf("172.20.4.18") }
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val visuals = LocalCybernexVisuals.current

    val ipClassification = remember(ipInput) {
        classifyIpv4(ipInput.trim())
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SilverCard {
            Text("Simulated DNS Resolver", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                dnsTable.keys.forEach { domain ->
                    FilterChip(
                        selected = selectedDomain == domain,
                        onClick = { selectedDomain = domain },
                        label = { Text(domain.substringBefore(".")) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A", "MX", "TXT").forEach { rType ->
                    FilterChip(
                        selected = selectedType == rType,
                        onClick = { selectedType = rType },
                        label = { Text(rType) }
                    )
                }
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
                    text = "; dig $selectedDomain $selectedType",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = visuals.emeraldAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dnsTable[selectedDomain]?.get(selectedType) ?: "No record",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD5DDE8)
                )
            }
        }

        SilverCard {
            Text("IPv4 Scope Classifier", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = ipInput,
                onValueChange = { ipInput = it },
                label = { Text("Enter any IPv4 address (e.g., 10.0.0.5 or 8.8.8.8)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Result: $ipClassification",
                style = MaterialTheme.typography.bodySmall,
                color = visuals.emeraldAccent
            )
        }

        SilverCard {
            Text("DNS Security Verification", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Which TXT policy provides stricter anti-spoofing protection for unauthorized mail senders?",
                style = MaterialTheme.typography.bodyMedium
            )
            val options = listOf(
                "v=spf1 ip4:198.51.100.10 -all (Hard Fail)",
                "v=spf1 ~all (Soft Fail)",
                "Removing all TXT records"
            )
            options.forEachIndexed { idx, opt ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedAnswer == idx, onClick = { selectedAnswer = idx })
                    Text(opt, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (feedback != null) {
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedAnswer == 0) visuals.emeraldAccent else visuals.crimsonAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            SilverPrimaryButton(
                text = "Submit DNS Lab",
                enabled = selectedAnswer >= 0,
                onClick = {
                    if (selectedAnswer == 0) {
                        feedback = "Verified! '-all' instructs receiving mail servers to reject unauthorized senders."
                        onLabCompleted(100, 1, 1)
                    } else {
                        feedback = "Check the TXT record for nexus-bank.internal above: '-all' is strict rejection."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

fun classifyIpv4(ip: String): String {
    val parts = ip.split(".")
    if (parts.size != 4) return "Invalid IPv4 format (expected A.B.C.D)"
    val nums = parts.map { it.toIntOrNull() ?: return "Invalid IPv4 octet" }
    if (nums.any { it !in 0..255 }) return "Octets must be between 0 and 255"
    val (a, b, _, _) = nums
    return when {
        a == 10 -> "Private (RFC 1918 — 10.0.0.0/8)"
        a == 172 && b in 16..31 -> "Private (RFC 1918 — 172.16.0.0/12)"
        a == 192 && b == 168 -> "Private (RFC 1918 — 192.168.0.0/16)"
        a == 127 -> "Loopback (127.0.0.0/8 — Localhost)"
        else -> "Public / Routable IPv4 Address"
    }
}
