package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.CloudDone
import com.example.auth.AuthUserSummary
import com.example.auth.SyncStatus
import com.example.data.CybernexDashboardData
import com.example.data.local.CertificateEntity
import com.example.ui.components.CybernexLogoBadge
import com.example.ui.components.ProgressRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.theme.LocalCybernexVisuals
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    data: CybernexDashboardData,
    currentUser: AuthUserSummary?,
    syncStatus: SyncStatus,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (String) -> Unit,
    onOpenVideo: (String) -> Unit = {},
    onOpenCertificates: () -> Unit,
    onOpenAccount: () -> Unit
) {
    BackHandler(onBack = onBack)
    val visuals = LocalCybernexVisuals.current
    val stats = data.stats

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Progress & Analytics", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                SilverCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ProgressRing(
                            progress = stats.overallProgressPercent / 100f,
                            percentageText = "${stats.overallProgressPercent}%"
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Overall Mastery", style = MaterialTheme.typography.titleMedium)
                            Text("Total XP: ${stats.totalXp}", style = MaterialTheme.typography.bodySmall, color = visuals.emeraldAccent)
                            Text("Avg Theory Quiz: ${stats.averageQuizScorePercent}%", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Practical Labs (80% Weight): ${stats.completedLabsCount}/${stats.totalLabsCount}", style = MaterialTheme.typography.labelSmall)
                    LinearProgressIndicator(
                        progress = { stats.practicalProgressPercent / 100f },
                        color = visuals.emeraldAccent,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    Text("Theory Lessons (20% Weight): ${stats.completedLessonsCount}/${stats.totalLessonsCount}", style = MaterialTheme.typography.labelSmall)
                    LinearProgressIndicator(
                        progress = { stats.theoryProgressPercent / 100f },
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
            }

            item {
                SilverCard(onClick = onOpenAccount) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.CloudDone, contentDescription = null, tint = visuals.emeraldAccent)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (currentUser != null) "Cloud Sync Active" else "Local Device Storage",
                                style = MaterialTheme.typography.titleSmall
                            )
                            val desc = when {
                                currentUser == null -> "Progress saved locally. Tap to sign in with Google or OTP for cloud backup."
                                syncStatus is SyncStatus.Synced -> "Synced across devices (${syncStatus.syncedItemsCount} merged records)."
                                syncStatus is SyncStatus.OfflineQueued -> "Saved offline; queued to sync automatically when online."
                                else -> "Tap to inspect account & sync status."
                            }
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                SilverOutlinedButton(
                    text = "View Earned Certificates (${data.certificates.size})",
                    icon = Icons.Filled.WorkspacePremium,
                    onClick = onOpenCertificates,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                SectionHeader(title = "Achievements (${stats.unlockedBadgesCount}/${data.achievements.size})")
            }

            items(data.achievements, key = { it.id }) { ach ->
                SilverCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ach.title, style = MaterialTheme.typography.titleSmall)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = if (ach.isUnlocked) "UNLOCKED" else "LOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ach.isUnlocked) visuals.emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SectionHeader(title = "Bookmarks (${data.bookmarks.size})")
            }

            if (data.bookmarks.isEmpty()) {
                item {
                    SilverCard {
                        Text(
                            text = "No bookmarks yet. Tap the bookmark icon on any Theory Lesson, Video Theory lesson, or Practical Lab to save it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(data.bookmarks, key = { it.itemId }) { bm ->
                    SilverCard(
                        onClick = {
                            when (bm.itemType) {
                                "LESSON" -> onOpenLesson(bm.itemId)
                                "LAB" -> onOpenLab(bm.itemId)
                                "VIDEO" -> onOpenVideo(bm.itemId)
                            }
                        },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = visuals.amberAccent)
                            Column {
                                Text(bm.title, style = MaterialTheme.typography.titleSmall)
                                Text("${bm.itemType} • ${bm.subtitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificatesScreen(
    data: CybernexDashboardData,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val visuals = LocalCybernexVisuals.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Certificates", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SilverCard(contentPadding = PaddingValues(12.dp)) {
                    Text(
                        text = "Notice: CYBER GUARD certificates are educational completion certificates issued upon finishing learning paths, not accredited professional certifications.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (data.certificates.isEmpty()) {
                item {
                    SilverCard {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = visuals.amberAccent)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("No Certificates Earned Yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Complete all 10 Theory Lessons (20% Track) or all 15 Practical Labs (80% Track) to unlock your CYBER GUARD Educational Completion Certificate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Theory: ${data.stats.completedLessonsCount}/${data.stats.totalLessonsCount} • Labs: ${data.stats.completedLabsCount}/${data.stats.totalLabsCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = visuals.emeraldAccent
                        )
                    }
                }
            } else {
                items(data.certificates, key = { it.certRef }) { cert ->
                    CertificateCard(
                        cert = cert,
                        onShare = {
                            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(cert.issuedAt))
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "CYBER GUARD Educational Certificate of Completion\nLearner: ${cert.learnerName}\nPath: ${cert.learningPath}\nIssued: $dateStr\nReference: ${cert.certRef}\n(Educational completion record issued by CYBER GUARD)"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Certificate Summary"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CertificateCard(
    cert: CertificateEntity,
    onShare: () -> Unit
) {
    val visuals = LocalCybernexVisuals.current
    val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(cert.issuedAt))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            )
            .border(1.5.dp, visuals.silverGradient, RoundedCornerShape(18.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CybernexLogoBadge(compact = true)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "CERTIFICATE OF COMPLETION",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "EDUCATIONAL COMPLETION RECORD",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Awarded to", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = cert.learnerName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "For successfully completing ${cert.learningPath}",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Issued: $dateStr", style = MaterialTheme.typography.labelSmall)
            Text("Ref: ${cert.certRef}", style = MaterialTheme.typography.labelSmall, color = visuals.emeraldAccent)
        }
        Spacer(modifier = Modifier.height(14.dp))
        SilverOutlinedButton(
            text = "Share Certificate Summary",
            icon = Icons.Filled.Share,
            onClick = onShare,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
