package com.neuroverse.app.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private data class FeaturedArcadeGame(
    val gameId: String,
    val title: String,
    val tag: String,
    val subtitle: String,
    val icon: ImageVector,
    val gradient: List<Color>
)

@Composable
fun HomeScreen(
    state: NeuroverseState,
    onNavigate: (String) -> Unit
) {
    val dailyPlan = AdaptiveEngine.buildDailyPlan(state)
    val totalXp = state.brainProgress.brainXp + state.englishProgress.englishXp
    val currentRankLevel = (totalXp / 250) + 1
    val rankProgress = ((totalXp % 250) / 250f).coerceIn(0.06f, 1f)
    val allMissions = listOf(
        "Play 1 Brain Arena session",
        "Complete an English Mastery section"
    )

    val featuredArcadeGames = listOf(
        FeaturedArcadeGame(
            gameId = "arcade_train_switch",
            title = "Train Switch Express",
            tag = "60FPS TRACKS",
            subtitle = "Flip railway switches to route colored trains",
            icon = Icons.Default.Train,
            gradient = listOf(Color(0xFF1E3A8A), Color(0xFF4F46E5), Color(0xFF06B6D4))
        ),
        FeaturedArcadeGame(
            gameId = "arcade_speed_cards",
            title = "Speed Card Match",
            tag = "3D CARD FLIP",
            subtitle = "Match rapid 3D cards & build fire combos",
            icon = Icons.Default.Style,
            gradient = listOf(Color(0xFF6D28D9), Color(0xFFDB2777), Color(0xFFF97316))
        ),
        FeaturedArcadeGame(
            gameId = "arcade_bubble_math",
            title = "Bubble Math Rush",
            tag = "NEON ORBS",
            subtitle = "Pop falling math orbs before they splash",
            icon = Icons.Default.BubbleChart,
            gradient = listOf(Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF10B981))
        ),
        FeaturedArcadeGame(
            gameId = "arcade_card_pairs",
            title = "Flip Pair Memory",
            tag = "3D CARD PAIRS",
            subtitle = "Flip cosmic 3D cards & match every pair",
            icon = Icons.Default.Style,
            gradient = listOf(Color(0xFF312E81), Color(0xFF7C3AED), Color(0xFFEC4899))
        ),
        FeaturedArcadeGame(
            gameId = "arcade_lost_migration",
            title = "Sky Flock Focus",
            tag = "FLYING BIRDS",
            subtitle = "Track only the golden center bird's direction",
            icon = Icons.Default.Bolt,
            gradient = listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF38BDF8))
        ),
        FeaturedArcadeGame(
            gameId = "arcade_color_match",
            title = "Color Surge Reflex",
            tag = "DUAL STROOP",
            subtitle = "Match left word meaning with right ink color",
            icon = Icons.Default.Psychology,
            gradient = listOf(Color(0xFF991B1B), Color(0xFFEA580C), Color(0xFFEAB308))
        ),
        FeaturedArcadeGame(
            gameId = "arcade_number_orbit",
            title = "Orbit Number Tap",
            tag = "FLOATING ORBS",
            subtitle = "Pop floating numbered orbs in order 1 → 12",
            icon = Icons.Default.BubbleChart,
            gradient = listOf(Color(0xFF065F46), Color(0xFF0891B2), Color(0xFF4F46E5))
        ),
        FeaturedArcadeGame(
            gameId = "wm_visual_grid",
            title = "Memory Matrix",
            tag = "3D TILE GRID",
            subtitle = "Recall glowing neon tiles as they flip",
            icon = Icons.Default.GridView,
            gradient = listOf(Color(0xFF0F766E), Color(0xFF4338CA), Color(0xFF7C3AED))
        )
    )

    val infiniteTransition = rememberInfiniteTransition(label = "hero_orbit")
    val orbitPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbit_pulse"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upgraded Cosmic Gradient Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0F172A),
                                Color(0xFF312E81),
                                Color(0xFF4F46E5),
                                Color(0xFF0891B2)
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = 0.16f),
                        radius = size.height * 0.65f * orbitPulse,
                        center = Offset(size.width * 0.92f, size.height * 0.12f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f),
                        radius = size.height * 0.82f,
                        center = Offset(size.width * 0.92f, size.height * 0.12f),
                        style = Stroke(width = 2f)
                    )
                    drawCircle(
                        color = Color(0xFFC084FC).copy(alpha = 0.14f),
                        radius = size.height * 0.42f,
                        center = Offset(size.width * 0.10f, size.height * 0.95f)
                    )
                }

                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "✦ NEUROVERSE ARCADE v2.2",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE0F2FE),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = XpAmber.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "RANK $currentRankLevel",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFEF3C7),
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Welcome back, ${state.preferences.displayName}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "27 Brain Games • 8 Animated Arcades • 180-Day English",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { rankProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = Color(0xFF38BDF8),
                        trackColor = Color.White.copy(alpha = 0.18f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = XpAmber)
                                Column {
                                    Text("${state.currentStreakDays}d", color = Color.White, fontWeight = FontWeight.ExtraBold)
                                    Text("Streak", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = XpAmber)
                                Column {
                                    Text("$totalXp XP", color = Color.White, fontWeight = FontWeight.ExtraBold)
                                    Text("Total XP", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Lumosity-Style Animated Games Carousel (1-Tap Launch!)
        item {
            SectionHeaderRow(title = "Animated Brain Arcade", badgeText = "✨ 8 Animated Games")
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredArcadeGames) { item ->
                    val unlocked = (state.brainProgress.unlockedLevelByGame[item.gameId] ?: 1).coerceIn(1, 1000)
                    val launchNow = rememberDebouncedClick {
                        onNavigate(NavRoutes.brainPlay(item.gameId, unlocked, "CAMPAIGN", false))
                    }
                    Card(
                        onClick = launchNow,
                        modifier = Modifier
                            .width(236.dp)
                            .height(162.dp),
                        shape = RoundedCornerShape(22.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(item.gradient))
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = item.tag,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = item.subtitle,
                                        color = Color.White.copy(alpha = 0.88f),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFFFEF08A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Play Level $unlocked",
                                        color = Color(0xFFFEF08A),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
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
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BrainPrimary.copy(alpha = 0.10f)),
                    border = BorderStroke(1.dp, BrainPrimary.copy(alpha = 0.22f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = BrainPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Brain Arena", style = MaterialTheme.typography.titleMedium, color = BrainPrimary, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "27 games • 10 skills • 1,000 levels each",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "${state.brainProgress.totalLevelsCompleted} levels cleared",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrainPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val openEnglish = rememberDebouncedClick { onNavigate(NavRoutes.ENGLISH_MASTERY) }
                Card(
                    onClick = openEnglish,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 148.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = EnglishPrimary.copy(alpha = 0.10f)),
                    border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.22f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.Translate, contentDescription = null, tint = EnglishPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("English Mastery", style = MaterialTheme.typography.titleMedium, color = EnglishPrimary, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "180-day course • 17 games • AI Partner",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Day ${state.englishProgress.currentDay} of 180",
                            style = MaterialTheme.typography.labelSmall,
                            color = EnglishPrimary,
                            fontWeight = FontWeight.Bold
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
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.10f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${planItem.section} • ${planItem.estimatedMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(text = planItem.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = planItem.reason,
                            style = MaterialTheme.typography.bodySmall,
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
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
