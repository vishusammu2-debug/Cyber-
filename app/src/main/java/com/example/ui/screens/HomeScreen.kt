package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.AccountCircle
import com.example.auth.AuthUserSummary
import com.example.auth.SyncStatus
import com.example.data.CybernexDashboardData
import com.example.domain.CyberChallenge
import com.example.domain.PracticalLab
import com.example.domain.TheoryLesson
import com.example.ui.components.CybernexLogoBadge
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.ProgressRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.SilverCard
import com.example.ui.components.SilverOutlinedButton
import com.example.ui.components.SilverPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCybernexVisuals

@Composable
fun HomeScreen(
    data: CybernexDashboardData,
    isOnline: Boolean,
    currentUser: AuthUserSummary?,
    syncStatus: SyncStatus,
    dailyChallenge: CyberChallenge,
    nextLab: PracticalLab?,
    nextLesson: TheoryLesson?,
    onContinueLearning: () -> Unit,
    onOpenLabs: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenDailyChallenge: (String) -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenCertificates: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalCybernexVisuals.current
    val stats = data.stats

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CybernexLogoBadge(modifier = Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onOpenAccount,
                        modifier = Modifier.testTag("home_account_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Account & Cloud Sync",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onOpenAiTutor,
                        modifier = Modifier.testTag("home_ai_tutor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SmartToy,
                            contentDescription = "Open 4D AI Tutors",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Welcome + Sync & Learning Level
        item {
            val syncLabel = when {
                !isOnline -> "Offline"
                syncStatus is SyncStatus.Synced -> "Synced"
                currentUser != null -> "Cloud"
                else -> "Local"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome back, ${data.preferences.learnerName}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "80% Practical Labs • 20% Theory • 22 Indian Languages",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(
                        text = syncLabel,
                        accentColor = if (isOnline) visuals.emeraldAccent else visuals.amberAccent,
                        modifier = Modifier
                            .clickable(onClick = onOpenAccount)
                            .testTag("home_sync_pill")
                    )
                    StatusPill(
                        text = data.preferences.selectedLevel,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Overall Progress Card
        item {
            SilverCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ProgressRing(
                        progress = stats.overallProgressPercent / 100f,
                        percentageText = "${stats.overallProgressPercent}%",
                        size = 86.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Your Progress", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Practical (80%): ${stats.completedLabsCount}/${stats.totalLabsCount} labs • ${stats.practicalProgressPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = visuals.emeraldAccent
                        )
                        Text(
                            text = "Theory (20%): ${stats.completedLessonsCount}/${stats.totalLessonsCount} lessons • ${stats.theoryProgressPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                val continueLabel = when {
                    nextLab != null -> "Continue: ${nextLab.title}"
                    nextLesson != null -> "Continue: ${nextLesson.title}"
                    else -> "Review Practical Labs"
                }
                SilverPrimaryButton(
                    text = continueLabel,
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = onContinueLearning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("continue_learning_button")
                )
            }
        }

        // Daily Challenge Card
        item {
            val isDailyDone = data.challengeProgressMap[dailyChallenge.id]?.completed == true
            SilverCard(onClick = { onOpenDailyChallenge(dailyChallenge.id) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = visuals.amberAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text("Daily Challenge", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = dailyChallenge.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    DifficultyBadge(dailyChallenge.difficulty)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isDailyDone) "Completed (+${dailyChallenge.points} XP)" else "+${dailyChallenge.points} XP • ${dailyChallenge.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDailyDone) visuals.emeraldAccent else visuals.amberAccent
                    )
                    Text(
                        text = if (isDailyDone) "Review >" else "Solve Now >",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Quick Stats Grid
        item {
            SectionHeader(title = "Quick Statistics", actionLabel = "Details", onActionClick = onOpenProgress)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    label = "Labs",
                    value = "${stats.completedLabsCount}/${stats.totalLabsCount}",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Challenges",
                    value = "${stats.completedChallengesCount}/${stats.totalChallengesCount}",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Badges",
                    value = "${stats.unlockedBadgesCount}/6",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Total XP",
                    value = "${stats.totalXp}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Core Paths: Practical Labs (80%) & Theory Lessons (20%) & AI Tutor & Certificates
        item {
            SectionHeader(title = "Training Tracks")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SilverCard(
                    onClick = onOpenLabs,
                    modifier = Modifier.weight(1f).testTag("home_labs_card")
                ) {
                    Icon(Icons.Filled.Science, contentDescription = null, tint = visuals.emeraldAccent)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Practical Labs", style = MaterialTheme.typography.titleSmall)
                    Text("80% Hands-On (15)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SilverCard(
                    onClick = onOpenLearn,
                    modifier = Modifier.weight(1f).testTag("home_learn_card")
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Theory Lessons", style = MaterialTheme.typography.titleSmall)
                    Text("20% Core (10)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SilverOutlinedButton(
                    text = "4D AI Tutors",
                    icon = Icons.Filled.SmartToy,
                    onClick = onOpenAiTutor,
                    modifier = Modifier.weight(1f)
                )
                SilverOutlinedButton(
                    text = "Certificates",
                    icon = Icons.Filled.WorkspacePremium,
                    onClick = onOpenCertificates,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Achievements Preview
        item {
            SectionHeader(
                title = "Achievements",
                subtitle = "${stats.unlockedBadgesCount} of ${data.achievements.size} unlocked",
                actionLabel = "View All",
                onActionClick = onOpenProgress
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                data.achievements.take(3).forEach { ach ->
                    SilverCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(10.dp)
                    ) {
                        Text(
                            text = if (ach.isUnlocked) "★ #${ach.badgeCode}" else "○ #${ach.badgeCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ach.isUnlocked) visuals.emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ach.title,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Recent Activity
        item {
            SectionHeader(
                title = "Recent Activity",
                actionLabel = "Analytics",
                onActionClick = onOpenProgress
            )
        }

        if (data.recentActivity.isEmpty()) {
            item {
                SilverCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "No activity logged yet. Complete a practical lab or theory lesson to record real progress.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(data.recentActivity.take(5), key = { it.id }) { log ->
                SilverCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.title, style = MaterialTheme.typography.bodyMedium)
                            Text(log.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "+${log.xpEarned} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = visuals.emeraldAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    SilverCard(
        modifier = modifier,
        contentPadding = PaddingValues(10.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
