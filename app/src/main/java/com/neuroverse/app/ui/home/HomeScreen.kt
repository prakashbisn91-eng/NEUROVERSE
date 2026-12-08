package com.neuroverse.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.database.AdaptiveEngine
import com.neuroverse.app.models.NeuroverseState
import com.neuroverse.app.navigation.NavRoutes
import com.neuroverse.app.ui.components.MetricPill
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.components.SectionHeaderRow
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.rememberDebouncedClick

@Composable
fun HomeScreen(
    state: NeuroverseState,
    onNavigate: (String) -> Unit
) {
    val dailyPlan = AdaptiveEngine.buildDailyPlan(state)
    val totalXp = state.brainProgress.brainXp + state.englishProgress.englishXp
    val allMissions = listOf(
        "Play 1 Brain Arena session",
        "Complete an English Mastery section"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "NEUROVERSE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Welcome back, ${state.preferences.displayName}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Train Your Brain. Master Your English.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = XpAmber)
                                Column {
                                    Text("${state.currentStreakDays}d", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Streak", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = XpAmber)
                                Column {
                                    Text("$totalXp XP", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Total XP", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Two Independent Flagship Sections
        item {
            SectionHeaderRow(title = "Core Platforms", badgeText = "2 Independent Systems")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val openBrain = rememberDebouncedClick { onNavigate(NavRoutes.BRAIN_ARENA) }
                Card(
                    onClick = openBrain,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 148.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrainPrimary.copy(alpha = 0.10f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = BrainPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Brain Arena", style = MaterialTheme.typography.titleMedium, color = BrainPrimary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "20 games • 10 skills • 1,000 levels each",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "${state.brainProgress.totalLevelsCompleted} levels cleared",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrainPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                val openEnglish = rememberDebouncedClick { onNavigate(NavRoutes.ENGLISH_MASTERY) }
                Card(
                    onClick = openEnglish,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 148.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = EnglishPrimary.copy(alpha = 0.10f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.Translate, contentDescription = null, tint = EnglishPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("English Mastery", style = MaterialTheme.typography.titleMedium, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "180-day course • 17 games • AI Partner",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Day ${state.englishProgress.currentDay} of 180",
                            style = MaterialTheme.typography.labelSmall,
                            color = EnglishPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Personalized Adaptive Daily Plan
        item {
            SectionHeaderRow(
                title = "Today's Adaptive Plan",
                badgeText = "${state.preferences.dailyStudyDurationMinutes} min target"
            )
        }

        items(dailyPlan) { planItem ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${planItem.section} • ${planItem.estimatedMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = planItem.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = planItem.reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SafeActionButton(
                        text = "Start",
                        onClick = { onNavigate(planItem.targetRoute) },
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
            }
        }

        // Daily Missions
        item {
            SectionHeaderRow(
                title = "Daily Missions",
                badgeText = "${state.dailyMissionsCompleted.size}/${allMissions.size} done"
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    allMissions.forEach { mission ->
                        val done = mission in state.dailyMissionsCompleted
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(text = mission, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        // Quick Snapshot
        item {
            SectionHeaderRow(title = "Performance Snapshot", badgeText = "${state.unlockedBadges.size} badges")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "Brain Accuracy",
                    value = "${state.brainProgress.overallAccuracyPercent}%",
                    accentColor = BrainPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Vocab Learned",
                    value = "${state.englishProgress.vocabularyMasteredCount}",
                    accentColor = EnglishPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}
