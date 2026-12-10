package com.neuroverse.app.ui.brainarena

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neuroverse.app.games.DifficultyScaler
import com.neuroverse.app.games.GameCatalog
import com.neuroverse.app.models.BrainArenaProgress
import com.neuroverse.app.models.BrainGameMechanic
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.ui.components.BrainGameThumbnail
import com.neuroverse.app.ui.components.MetricPill
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.BrainAccent
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.rememberDebouncedClick

@Composable
fun BrainArenaScreen(
    progress: BrainArenaProgress,
    onOpenGame: (String) -> Unit
) {
    var selectedCategoryName by rememberSaveable { mutableStateOf("ALL") }
    val selectedCategory = CognitiveCategory.entries.firstOrNull { it.name == selectedCategoryName }
    val displayedGames = if (selectedCategory == null) {
        GameCatalog.allGames
    } else {
        GameCatalog.getByCategory(selectedCategory)
    }

    // Lumosity-style NEURO Score (0–1000)
    val neuroScore = ((progress.overallAccuracyPercent * 6) + (progress.totalLevelsCompleted * 12) + (progress.brainXp / 5)).coerceIn(100, 1000)
    val dailyWorkoutGame = GameCatalog.allGames[(progress.totalGamesPlayed) % GameCatalog.allGames.size]

    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = "Brain Arena",
            subtitle = "${GameCatalog.allGames.size} Games • 10 Cognitive Skills • NEURO Score $neuroScore"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Lumosity-Style 5-Min Daily Brain Workout Hero Card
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
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(15.dp))
                                        Text(
                                            text = "5-MIN DAILY WORKOUT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = XpAmber.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        text = "NEURO $neuroScore",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BrainGameThumbnail(
                                    gameId = dailyWorkoutGame.id,
                                    category = dailyWorkoutGame.category,
                                    size = 54.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Recommended Next: ${dailyWorkoutGame.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${dailyWorkoutGame.category.displayName} • Sharpens focus & speed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.86f)
                                    )
                                }
                            }

                            Button(
                                onClick = { onOpenGame(dailyWorkoutGame.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = NeuroIndigo)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("START DAILY WORKOUT", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            // Quick Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricPill("Brain XP", "${progress.brainXp}", BrainPrimary, Modifier.weight(1f))
                    MetricPill("Levels", "${progress.totalLevelsCompleted}", BrainAccent, Modifier.weight(1f))
                    MetricPill("Accuracy", "${progress.overallAccuracyPercent}%", NeuroCyan, Modifier.weight(1f))
                }
            }

            // Category Filter Row
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryName == "ALL",
                            onClick = { selectedCategoryName = "ALL" },
                            label = { Text("All (${GameCatalog.allGames.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrainPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(CognitiveCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategoryName == category.name,
                            onClick = { selectedCategoryName = category.name },
                            label = { Text(category.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrainPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                if (selectedCategory != null) {
                    Text(
                        text = "${selectedCategory.displayName}: ${selectedCategory.description}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // All 27 Brain Arena Games with Custom Visual Thumbnail Artwork in Front!
            items(displayedGames, key = { it.id }) { game ->
                val unlocked = (progress.unlockedLevelByGame[game.id] ?: 1).coerceIn(1, game.maxLevels)
                val best = progress.bestScoreByGame[game.id] ?: 0
                val stage = DifficultyScaler.stageForLevel(unlocked)
                val openDetail = rememberDebouncedClick { onOpenGame(game.id) }

                val animatedTag = when {
                    game.id == "arcade_train_switch" -> "TRAIN ARCADE"
                    game.id == "arcade_speed_cards" -> "3D CARDS"
                    game.id == "arcade_bubble_math" -> "BUBBLE MATH"
                    game.id == "arcade_card_pairs" -> "FLIP PAIRS"
                    game.id == "arcade_lost_migration" -> "SKY FLOCK"
                    game.id == "arcade_color_match" -> "COLOR SURGE"
                    game.id == "arcade_number_orbit" -> "ORBIT TAP"
                    game.mechanic == BrainGameMechanic.VISUAL_GRID_MEMORY -> "3D MATRIX"
                    else -> null
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = if (animatedTag != null) {
                        BorderStroke(1.4.dp, Color(0xFF4F46E5).copy(alpha = 0.48f))
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Custom Visual Artwork Thumbnail showing game type!
                            BrainGameThumbnail(
                                gameId = game.id,
                                category = game.category,
                                size = 58.dp
                            )

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = BrainPrimary.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = game.category.shortName,
                                            fontSize = 10.sp,
                                            color = BrainPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (animatedTag != null) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF4338CA)
                                        ) {
                                            Text(
                                                text = animatedTag,
                                                fontSize = 9.sp,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = game.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = game.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (unlocked.toFloat() / game.maxLevels.toFloat()).coerceIn(0.02f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = BrainPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${stage.label} • Lv $unlocked" + if (best > 0) " • Best $best" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            SafeActionButton(
                                text = if (animatedTag != null) "Play Arcade" else "Play",
                                onClick = openDetail,
                                containerColor = BrainPrimary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
