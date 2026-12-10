package com.neuroverse.app.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.database.AdaptiveEngine
import com.neuroverse.app.english.EnglishCourseData
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.NeuroverseState
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.MetricPill
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.EnglishAccent
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import java.util.Locale

@Composable
fun ProgressDashboardScreen(state: NeuroverseState) {
    val bp = state.brainProgress
    val ep = state.englishProgress
    val insights = AdaptiveEngine.analyzeProfile(state)
    val avgRespFormatted = String.format(Locale.US, "%.1fs", bp.averageResponseSeconds)
    val totalXp = bp.brainXp + ep.englishXp
    val rankTitle = when {
        totalXp >= 3000 -> "Grandmaster"
        totalXp >= 1500 -> "Master Thinker"
        totalXp >= 600 -> "Rising Scholar"
        totalXp >= 150 -> "Active Learner"
        else -> "Cosmic Explorer"
    }
    val currentCefr = EnglishCourseData.levelForDay(ep.currentDay)
    val coursePercent = ((ep.completedDays.size / 180f) * 100f).toInt()
    val weeklyTotalMinutes = List(7) { i ->
        bp.dailyPracticeMinutes.getOrElse(i) { 0 } + ep.dailyPracticeMinutes.getOrElse(i) { 0 }
    }.sum()

    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = "Stats & Analytics",
            subtitle = "Detailed Brain Arena & English Mastery Insights"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. COSMIC OVERALL HERO CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1E1B4B), NeuroIndigo, Color(0xFF0E7490))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = state.preferences.displayName.ifBlank { "Learner" },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Rank: $rankTitle • CEFR ${currentCefr.cefrReference}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = XpAmber.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.65f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = Color(0xFFFDE047),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${state.currentStreakDays}d Streak",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HeroAnalyticsTile("Total XP", "$totalXp", Modifier.weight(1f))
                                HeroAnalyticsTile("Weekly Time", "${weeklyTotalMinutes}m", Modifier.weight(1f))
                                HeroAnalyticsTile("Badges", "${state.unlockedBadges.size}", Modifier.weight(1f))
                            }

                            // Brain vs English XP Split Bar
                            val brainShare = if (totalXp > 0) (bp.brainXp.toFloat() / totalXp).coerceIn(0.05f, 0.95f) else 0.5f
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Brain: ${bp.brainXp} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFC7D2FE),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "English: ${ep.englishXp} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA7F3D0),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(brainShare)
                                            .fillMaxSize()
                                            .background(Color(0xFF818CF8))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f - brainShare)
                                            .fillMaxSize()
                                            .background(Color(0xFF34D399))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. STACKED 7-DAY PRACTICE BAR CHART (Brain + English)
            item {
                val brainDaily = List(7) { i -> bp.dailyPracticeMinutes.getOrElse(i) { 0 } }
                val engDaily = List(7) { i -> ep.dailyPracticeMinutes.getOrElse(i) { 0 } }
                val combined = List(7) { i -> brainDaily[i] + engDaily[i] }
                val maxMin = (combined.maxOrNull() ?: 15).coerceAtLeast(15)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = NeuroIndigo)
                                Text(
                                    text = "7-Day Study Activity",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "${weeklyTotalMinutes}m total",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeuroIndigo,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Legend
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            LegendDot(color = BrainPrimary, label = "Brain Arena")
                            LegendDot(color = EnglishPrimary, label = "English Mastery")
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val barCount = 7
                            val slotWidth = size.width / barCount
                            val barWidth = slotWidth * 0.48f
                            for (idx in 0 until barCount) {
                                val totalH = ((combined[idx].toFloat() / maxMin).coerceIn(0.05f, 1f)) * size.height
                                val engH = if (combined[idx] > 0) totalH * (engDaily[idx].toFloat() / combined[idx]) else 0f
                                val brainH = (totalH - engH).coerceAtLeast(0f)
                                val left = idx * slotWidth + (slotWidth - barWidth) / 2f

                                // Background track
                                drawRoundRect(
                                    color = Color(0xFFE2E8F0).copy(alpha = 0.35f),
                                    topLeft = Offset(left, 0f),
                                    size = Size(barWidth, size.height),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                // Brain bottom segment
                                if (brainH > 0f) {
                                    drawRoundRect(
                                        color = BrainPrimary,
                                        topLeft = Offset(left, size.height - brainH),
                                        size = Size(barWidth, brainH),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                                // English top segment
                                if (engH > 0f) {
                                    drawRoundRect(
                                        color = EnglishPrimary,
                                        topLeft = Offset(left, size.height - totalH),
                                        size = Size(barWidth, engH),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            val labels = listOf("D-6", "D-5", "D-4", "D-3", "D-2", "Yest", "Today")
                            labels.forEachIndexed { i, lbl ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${combined[i]}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (i == 6) NeuroIndigo else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = lbl,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. DETAILED ENGLISH MASTERY ANALYTICS CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.30f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icon(Icons.Rounded.School, contentDescription = null, tint = EnglishPrimary)
                                Text(
                                    text = "English Mastery Analytics",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EnglishPrimary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${ep.englishXp} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EnglishPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // 180-Day Course Completion Progress Bar
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "180-Day Course (${currentCefr.title} • ${currentCefr.cefrReference})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${ep.completedDays.size}/180 ($coursePercent%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EnglishPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (ep.completedDays.size / 180f).coerceIn(0.02f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = EnglishPrimary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricPill("Current Day", "Day ${ep.currentDay}", EnglishPrimary, Modifier.weight(1f))
                            MetricPill("Vocab Words", "${ep.vocabularyMasteredCount}", EnglishPrimary, Modifier.weight(1f))
                            MetricPill("Writing Avg", if (ep.writingSubmissions == 0) "—" else "${ep.writingAverageScore}%", EnglishAccent, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricPill("English Games", "${ep.englishGamesPlayed}", EnglishPrimary, Modifier.weight(1f))
                            MetricPill("Game Accuracy", "${ep.englishAccuracyPercent}%", SuccessGreen, Modifier.weight(1f))
                            MetricPill("Essays Graded", "${ep.writingSubmissions}", NeuroIndigo, Modifier.weight(1f))
                        }
                    }
                }
            }

            // 4. DETAILED BRAIN ARENA & COGNITIVE BREAKDOWN
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, BrainPrimary.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icon(Icons.Rounded.Psychology, contentDescription = null, tint = BrainPrimary)
                                Text(
                                    text = "Brain Arena Analytics",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = BrainPrimary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${bp.brainXp} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrainPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricPill("Games Played", "${bp.totalGamesPlayed}", BrainPrimary, Modifier.weight(1f))
                            MetricPill("Levels Cleared", "${bp.totalLevelsCompleted}", BrainPrimary, Modifier.weight(1f))
                            MetricPill("Accuracy", "${bp.overallAccuracyPercent}%", SuccessGreen, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricPill("Avg Speed", avgRespFormatted, NeuroCyan, Modifier.weight(1f))
                            MetricPill("Best Score", "${bp.bestSingleScore}", XpAmber, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "10 Cognitive Skill Bars",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )

                        CognitiveCategory.entries.forEach { cat ->
                            val m = bp.categoryMetrics[cat.name]
                            val pct = m?.accuracyPercent ?: 0
                            val played = m?.gamesPlayed ?: 0
                            val barColor = when {
                                played == 0 -> MaterialTheme.colorScheme.outlineVariant
                                pct >= 80 -> SuccessGreen
                                pct >= 55 -> BrainPrimary
                                else -> XpAmber
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cat.displayName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (played > 0) "$pct% • $played runs" else "Not played yet",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (played > 0) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (pct / 100f).coerceIn(0.03f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = barColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 5. ADAPTIVE AI STRENGTHS & FOCUS AREAS
            item {
                InfoBannerCard(
                    title = "Strengths & Smart Focus Recommendation",
                    body = buildString {
                        append("Strengths:\n• ${insights.strengths.joinToString("\n• ")}\n\n")
                        append("Focus Next:\n• ${insights.areasToImprove.joinToString("\n• ")}\n\n")
                        append("Coach Tip: ${insights.adaptiveRecommendation}")
                    },
                    accentColor = SuccessGreen
                )
            }

            // 6. TROPHY & BADGE SHOWCASE
            item {
                val upcomingMilestones = listOf(
                    "7-Day Consistency Streak",
                    "100 Vocabulary Words Mastered",
                    "10 Brain Arena Games Completed",
                    "85%+ Writing Studio Score"
                ).filter { it !in state.unlockedBadges }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = XpAmber)
                            Text(
                                text = "Achievements (${state.unlockedBadges.size} Unlocked)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        state.unlockedBadges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = XpAmber.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = EnglishAccent, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (upcomingMilestones.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Next Milestones to Unlock",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            upcomingMilestones.forEach { goal ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = goal,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. SCIENTIFIC INTEGRITY NOTICE
            item {
                InfoBannerCard(
                    title = "Performance Metric Notice",
                    body = "Scores reflect training progress inside NEUROVERSE and are designed for daily skill building—not a clinical IQ or medical test.",
                    accentColor = BrainPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HeroAnalyticsTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
    }
}
