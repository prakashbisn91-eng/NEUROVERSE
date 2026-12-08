package com.neuroverse.app.ui.progress

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.database.AdaptiveEngine
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.NeuroverseState
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.MetricPill
import com.neuroverse.app.ui.components.SectionHeaderRow
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import java.util.Locale

@Composable
fun ProgressDashboardScreen(state: NeuroverseState) {
    val bp = state.brainProgress
    val ep = state.englishProgress
    val insights = AdaptiveEngine.analyzeProfile(state)
    val avgRespFormatted = String.format(Locale.US, "%.1fs", bp.averageResponseSeconds)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Progress & Cognitive Profile", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Separate analytics for Brain Arena and English Mastery",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Mandatory Scientific Integrity Notice
        item {
            InfoBannerCard(
                title = "Cognitive Performance Profile Notice",
                body = "Scores and accuracy metrics reflect game-specific training performance inside NEUROVERSE. They are NOT a clinical IQ test or medical intelligence measurement.",
                accentColor = BrainPrimary
            )
        }

        // Brain Arena Metrics
        item {
            SectionHeaderRow(title = "Brain Arena Performance", badgeText = "${bp.brainXp} XP")
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Games Played", "${bp.totalGamesPlayed}", BrainPrimary, Modifier.weight(1f))
                MetricPill("Levels Cleared", "${bp.totalLevelsCompleted}", BrainPrimary, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Accuracy", "${bp.overallAccuracyPercent}%", SuccessGreen, Modifier.weight(1f))
                MetricPill("Avg Response", avgRespFormatted, BrainPrimary, Modifier.weight(1f))
                MetricPill("Best Score", "${bp.bestSingleScore}", XpAmber, Modifier.weight(1f))
            }
        }

        // Weekly Practice Chart (Compose Canvas)
        item {
            val combinedWeekly = List(7) { i ->
                bp.dailyPracticeMinutes.getOrElse(i) { 0 } + ep.dailyPracticeMinutes.getOrElse(i) { 0 }
            }
            val maxMin = (combinedWeekly.maxOrNull() ?: 10).coerceAtLeast(10)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Weekly Practice Activity (Minutes)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        val barCount = combinedWeekly.size
                        val slotWidth = size.width / barCount
                        val barWidth = slotWidth * 0.55f
                        combinedWeekly.forEachIndexed { idx, mins ->
                            val frac = (mins.toFloat() / maxMin.toFloat()).coerceIn(0.06f, 1f)
                            val barH = size.height * frac
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            drawRoundRect(
                                color = if (idx == 6) BrainPrimary else BrainPrimary.copy(alpha = 0.45f),
                                topLeft = Offset(left, size.height - barH),
                                size = Size(barWidth, barH),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        listOf("D-6", "D-5", "D-4", "D-3", "D-2", "Yest", "Today").forEach { lbl ->
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Category-wise Performance across all 10 categories
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Category-Wise Cognitive Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    CognitiveCategory.entries.forEach { cat ->
                        val m = bp.categoryMetrics[cat.name]
                        val pct = m?.accuracyPercent ?: 0
                        val played = m?.gamesPlayed ?: 0
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    text = if (played > 0) "$pct% ($played runs)" else "Not tried yet",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (pct / 100f).coerceIn(0.02f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = if (played > 0) BrainPrimary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Strengths & Adaptive Focus
        item {
            InfoBannerCard(
                title = "Strengths & Areas Needing Improvement",
                body = buildString {
                    append("Strengths:\n• ${insights.strengths.joinToString("\n• ")}\n\n")
                    append("Focus Areas:\n• ${insights.areasToImprove.joinToString("\n• ")}\n\n")
                    append("Adaptive Tip: ${insights.adaptiveRecommendation}")
                },
                accentColor = SuccessGreen
            )
        }

        // English Mastery Independent Progress
        item {
            SectionHeaderRow(title = "English Mastery Progress", badgeText = "${ep.englishXp} XP")
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Course Day", "${ep.currentDay}/180", EnglishPrimary, Modifier.weight(1f))
                MetricPill("Vocab Words", "${ep.vocabularyMasteredCount}", EnglishPrimary, Modifier.weight(1f))
                MetricPill("Writing Avg", "${ep.writingAverageScore}%", EnglishPrimary, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("English Games", "${ep.englishGamesPlayed}", EnglishPrimary, Modifier.weight(1f))
                MetricPill("Game Accuracy", "${ep.englishAccuracyPercent}%", SuccessGreen, Modifier.weight(1f))
            }
        }

        // Achievements & Badges
        item {
            SectionHeaderRow(title = "Unlocked Achievements", badgeText = "${state.unlockedBadges.size} earned")
            Spacer(modifier = Modifier.height(6.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.unlockedBadges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = XpAmber.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "★  $badge",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}
