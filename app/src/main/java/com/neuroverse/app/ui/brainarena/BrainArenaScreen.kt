package com.neuroverse.app.ui.brainarena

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.games.DifficultyScaler
import com.neuroverse.app.games.GameCatalog
import com.neuroverse.app.models.BrainArenaProgress
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.ui.components.MetricPill
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.BrainAccent
import com.neuroverse.app.ui.theme.BrainPrimary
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Brain Arena",
                style = MaterialTheme.typography.headlineLarge,
                color = BrainPrimary
            )
            Text(
                text = "10 Cognitive Categories • 20 Playable Games • 1,000 Progressive Levels Each",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "Brain XP",
                    value = "${progress.brainXp}",
                    accentColor = BrainPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Levels Cleared",
                    value = "${progress.totalLevelsCompleted}",
                    accentColor = BrainAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Accuracy",
                    value = "${progress.overallAccuracyPercent}%",
                    accentColor = BrainPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Category Filter Row (all 10 categories)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryName == "ALL",
                        onClick = { selectedCategoryName = "ALL" },
                        label = { Text("All (20)") },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
                items(CognitiveCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategoryName == category.name,
                        onClick = { selectedCategoryName = category.name },
                        label = { Text(category.shortName) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }
            if (selectedCategory != null) {
                Text(
                    text = "${selectedCategory.displayName}: ${selectedCategory.description}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        items(displayedGames, key = { it.id }) { game ->
            val unlocked = (progress.unlockedLevelByGame[game.id] ?: 1).coerceIn(1, game.maxLevels)
            val best = progress.bestScoreByGame[game.id] ?: 0
            val stage = DifficultyScaler.stageForLevel(unlocked)
            val openDetail = rememberDebouncedClick { onOpenGame(game.id) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BrainPrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = game.category.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrainPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "${stage.label} • Lv $unlocked/${game.maxLevels}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = game.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = game.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (unlocked.toFloat() / game.maxLevels.toFloat()).coerceIn(0.01f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = BrainPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (best > 0) "Best Score: $best" else "Tutorial Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SafeActionButton(
                            text = "Open Game",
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
