package com.neuroverse.app.ui.home

import com.neuroverse.app.utils.SpeechHelper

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
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.NeuroverseState
import com.neuroverse.app.navigation.NavRoutes
import com.neuroverse.app.ui.components.BrainGameThumbnail
import com.neuroverse.app.ui.components.EnglishTopicThumbnail
import com.neuroverse.app.ui.components.MetricPill
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.components.SectionHeaderRow
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.NeuroIndigo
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
    onNavigate: (String) -> Unit,
    onBossCompleted: () -> Unit = {},
    speechHelper: SpeechHelper? = null
) {
    val dailyPlan = AdaptiveEngine.buildDailyPlan(state)
    val totalXp = state.brainProgress.brainXp + state.englishProgress.englishXp
    val currentRankLevel = (totalXp / 250) + 1
    val rankProgress = ((totalXp % 250) / 250f).coerceIn(0.06f, 1f)
    val allMissions = listOf(
        "Play 1 Brain Arena session",
        "Complete an English Mastery section"
    )
    val missionFraction = (state.dailyMissionsCompleted.size.toFloat() / allMissions.size).coerceIn(0f, 1f)

    val featuredArcadeGames = listOf(
        FeaturedArcadeGame("arcade_train_switch", "Train Switch Express", "60FPS TRACKS", "Flip railway switches to route colored trains", Icons.Default.Train, listOf(Color(0xFF1E3A8A), Color(0xFF4F46E5), Color(0xFF06B6D4))),
        FeaturedArcadeGame("arcade_speed_cards", "Speed Card Match", "3D CARD FLIP", "Match rapid 3D cards & build fire combos", Icons.Default.Style, listOf(Color(0xFF6D28D9), Color(0xFFDB2777), Color(0xFFF97316))),
        FeaturedArcadeGame("arcade_bubble_math", "Bubble Math Rush", "NEON ORBS", "Pop falling math orbs before they splash", Icons.Default.BubbleChart, listOf(Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF10B981))),
        FeaturedArcadeGame("arcade_card_pairs", "Flip Pair Memory", "3D CARD PAIRS", "Flip cosmic 3D cards & match every pair", Icons.Default.Style, listOf(Color(0xFF312E81), Color(0xFF7C3AED), Color(0xFFEC4899))),
        FeaturedArcadeGame("arcade_lost_migration", "Sky Flock Focus", "FLYING BIRDS", "Track only the golden center bird's direction", Icons.Default.Bolt, listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF38BDF8))),
        FeaturedArcadeGame("arcade_simon_pulse", "Simon Neon Pulse", "NEW v4.0", "Watch glowing neon pads & repeat the sequence", Icons.Default.Bolt, listOf(Color(0xFF7C3AED), Color(0xFFEC4899))),
        FeaturedArcadeGame("arcade_equation_blitz", "Equation Blitz", "NEW v4.0", "Rapid mental math with 2x/3x streak multipliers", Icons.Default.Bolt, listOf(Color(0xFFEA580C), Color(0xFFF59E0B))),
        FeaturedArcadeGame("arcade_nback_pro", "Dual N-Back Pro", "IQ TRAINER", "Scientific 3x3 spatial + letter working memory", Icons.Default.Bolt, listOf(Color(0xFF0F766E), Color(0xFF06B6D4))),
        FeaturedArcadeGame("arcade_color_match", "Color Surge Reflex", "DUAL STROOP", "Match left word meaning with right ink color", Icons.Default.Psychology, listOf(Color(0xFF991B1B), Color(0xFFEA580C), Color(0xFFEAB308))),
        FeaturedArcadeGame("arcade_number_orbit", "Orbit Number Tap", "FLOATING ORBS", "Pop floating numbered orbs in order 1 → 12", Icons.Default.BubbleChart, listOf(Color(0xFF065F46), Color(0xFF0891B2), Color(0xFF4F46E5))),
        FeaturedArcadeGame("wm_visual_grid", "Memory Matrix", "3D TILE GRID", "Recall glowing neon tiles as they flip", Icons.Default.GridView, listOf(Color(0xFF0F766E), Color(0xFF4338CA), Color(0xFF7C3AED)))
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

    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = "NEUROVERSE",
            subtitle = "Brain Arena • English Mastery • Cloud AI"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cosmic Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF4F46E5), Color(0xFF0891B2))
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
                                    text = "✦ NEUROVERSE 2030 EDITION v6.5",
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
                            text = "35 Brain Games • 26 English Games & Pro Lab • Live AI",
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

            // NEW v6.5: Strategic Thinking Command Center (4 Visual + 4 Mind Tactical Games)
            item {
                Card(
                    onClick = { onNavigate(NavRoutes.STRATEGY_HUB) },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.5.dp, Color(0xFF38BDF8).copy(alpha = 0.55f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1E1B4B), Color(0xFF4338CA), Color(0xFF0E7490))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFF38BDF8).copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "NEW v6.5 • STRATEGIC THINKING",
                                        color = Color(0xFF7DD3FC),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "8 GAMES →",
                                    color = Color(0xFFFBBF24),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = "Strategic Thinking Lab",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "4 Visual Board Games (Knight Chess, Territory AI, Laser Optics, Supply Network) + 4 Tactical Mind Games (2nd-Order, Game Theory/Nash, OODA Triage, Inversion) + 8 Frameworks.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0F2FE),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Featured Animated Brain Arcade Carousel
                        // 1B. DAILY BRAIN + ENGLISH BOSS CHALLENGE (2X XP + MASTER BADGE)
            item {
                val todayEpoch = java.time.LocalDate.now().toEpochDay()
                val aiLive = state.preferences.backendEndpointUrl.isNotBlank()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (aiLive) SuccessGreen.copy(alpha = 0.16f) else XpAmber.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = if (aiLive) "● Cloud Gemini AI Live" else "● Offline Smart Engine Active",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (aiLive) SuccessGreen else Color(0xFFB45309)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = NeuroIndigo.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (state.preferences.isEmailLoggedIn) "✓ Gmail • ❄ ${state.streakFreezesAvailable}" else "Guest • ❄ ${state.streakFreezesAvailable}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NeuroIndigo
                            )
                        }
                    }
                    DailyBossChallengeCard(
                        completedToday = state.lastBossChallengeEpochDay == todayEpoch,
                        onBossCompleted = onBossCompleted
                    )
                }
            }

            // 1C. FUTURE LAB 2030 (VOICE CALL, DEBATE ARENA, CAMERA LENS, 40Hz BRAIN WAVES, NEURO-TWIN)
            item {
                FuturisticLabHubCard(
                    state = state,
                    speechHelper = speechHelper
                )
            }

            // 2. DAILY QUESTS & STREAK TRACKER
item {
                SectionHeaderRow(title = "Animated Brain Arcade", badgeText = "✨ 8 Animated Games")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(item.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }

                                    Column {
                                        Text(item.title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                        Text(item.subtitle, color = Color.White.copy(alpha = 0.88f), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFFFEF08A), modifier = Modifier.size(16.dp))
                                        Text("Play Level $unlocked", color = Color(0xFFFEF08A), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Core Platforms with Visual Artwork Badges
            item {
                SectionHeaderRow(title = "Core Platforms", badgeText = "2 Flagship Modes")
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
                            .defaultMinSize(minHeight = 156.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BrainPrimary.copy(alpha = 0.09f)),
                        border = BorderStroke(1.dp, BrainPrimary.copy(alpha = 0.24f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BrainGameThumbnail(gameId = "arcade_train_switch", category = CognitiveCategory.LOGICAL_THINKING, size = 44.dp)
                            Text("Brain Arena", style = MaterialTheme.typography.titleMedium, color = BrainPrimary, fontWeight = FontWeight.ExtraBold)
                            Text("35 games • 10 skills", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${state.brainProgress.totalLevelsCompleted} levels cleared", style = MaterialTheme.typography.labelSmall, color = BrainPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    val openEnglish = rememberDebouncedClick { onNavigate(NavRoutes.ENGLISH_MASTERY) }
                    Card(
                        onClick = openEnglish,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 156.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = EnglishPrimary.copy(alpha = 0.09f)),
                        border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.24f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EnglishTopicThumbnail(topicKey = "vocab", size = 44.dp)
                            Text("English Mastery", style = MaterialTheme.typography.titleMedium, color = EnglishPrimary, fontWeight = FontWeight.ExtraBold)
                            Text("180-day • Fluency Lab", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Day ${state.englishProgress.currentDay} of 180", style = MaterialTheme.typography.labelSmall, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Personalized Adaptive Daily Plan with Visual Thumbnails
            item {
                SectionHeaderRow(
                    title = "Today's Adaptive Plan",
                    badgeText = "${state.preferences.dailyStudyDurationMinutes} min target"
                )
            }

            items(dailyPlan) { planItem ->
                val isEnglishPlan = planItem.section.contains("English", ignoreCase = true)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isEnglishPlan) {
                            EnglishTopicThumbnail(topicKey = "grammar", size = 48.dp)
                        } else {
                            BrainGameThumbnail(gameId = "wm_visual_grid", category = CognitiveCategory.WORKING_MEMORY, size = 48.dp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${planItem.section} • ${planItem.estimatedMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isEnglishPlan) EnglishPrimary else BrainPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = planItem.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = planItem.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        SafeActionButton(
                            text = "Start",
                            onClick = { onNavigate(planItem.targetRoute) },
                            containerColor = if (isEnglishPlan) EnglishPrimary else BrainPrimary
                        )
                    }
                }
            }

            // Daily Quests Card (Duolingo-style Quest Progress)
            item {
                SectionHeaderRow(
                    title = "Daily Quests",
                    badgeText = "${state.dailyMissionsCompleted.size}/${allMissions.size} done"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { missionFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = SuccessGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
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
                                Text(text = mission, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            // Quick Snapshot
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricPill("Brain Accuracy", "${state.brainProgress.overallAccuracyPercent}%", BrainPrimary, Modifier.weight(1f))
                    MetricPill("Vocab Learned", "${state.englishProgress.vocabularyMasteredCount}", EnglishPrimary, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}
