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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.games.DifficultyScaler
import com.neuroverse.app.games.GameCatalog
import com.neuroverse.app.models.BrainArenaProgress
import com.neuroverse.app.models.DifficultyStage
import com.neuroverse.app.models.GamePlayMode
import com.neuroverse.app.models.PracticeDifficulty
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.SuccessGreen

@Composable
fun GameDetailScreen(
    gameId: String,
    progress: BrainArenaProgress,
    onBack: () -> Unit,
    onLaunchGame: (gameId: String, level: Int, mode: GamePlayMode, randomized: Boolean) -> Unit
) {
    val game = GameCatalog.getById(gameId)
    if (game == null) {
        Scaffold(topBar = { NeuroTopBar(title = "Game Not Found", onBack = onBack) }) { pad ->
            Column(modifier = Modifier.padding(pad).padding(16.dp)) {
                Text("The selected game could not be found.")
                Spacer(modifier = Modifier.height(12.dp))
                SafeActionButton(text = "Back to Brain Arena", onClick = onBack)
            }
        }
        return
    }

    val unlockedLevel = (progress.unlockedLevelByGame[game.id] ?: 1).coerceIn(1, game.maxLevels)
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var chosenCampaignLevel by rememberSaveable { mutableIntStateOf(unlockedLevel) }
    var selectedPracticeDifficulty by rememberSaveable { mutableStateOf(PracticeDifficulty.EASY.name) }
    var selectedPracticeMode by rememberSaveable { mutableStateOf(GamePlayMode.RELAXED.name) }
    var guidedSelectedIndex by rememberSaveable { mutableIntStateOf(-1) }

    Scaffold(
        topBar = {
            NeuroTopBar(
                title = game.title,
                subtitle = game.category.displayName,
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                listOf("Campaign", "Practice", "Tutorial").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // Campaign Tab (1,000 Progressive Levels)
                        item {
                            val stage = DifficultyScaler.stageForLevel(chosenCampaignLevel)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "1,000-Level Campaign",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Unlocked up to Level $unlockedLevel • Stage: ${stage.label}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BrainPrimary
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Selected Level: $chosenCampaignLevel (${stage.label})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    if (unlockedLevel > 1) {
                                        Slider(
                                            value = chosenCampaignLevel.toFloat(),
                                            onValueChange = { chosenCampaignLevel = it.toInt().coerceIn(1, unlockedLevel) },
                                            valueRange = 1f..unlockedLevel.toFloat()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    SafeActionButton(
                                        text = "Play Campaign Level $chosenCampaignLevel",
                                        onClick = {
                                            onLaunchGame(game.id, chosenCampaignLevel, GamePlayMode.CAMPAIGN, false)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = BrainPrimary
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("7-Stage Difficulty Ladder", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    DifficultyStage.entries.forEach { st ->
                                        val reached = unlockedLevel >= st.minLevel
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${st.label} (Lv ${st.minLevel}–${st.maxLevel})",
                                                color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = if (reached) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                            Text(
                                                text = if (reached) "Unlocked" else "Locked",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (reached) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Independent Practice Mode (Easy -> God Mode)
                        item {
                            val diff = PracticeDifficulty.entries.first { it.name == selectedPracticeDifficulty }
                            val mode = GamePlayMode.entries.first { it.name == selectedPracticeMode }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Choose Practice Difficulty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    PracticeDifficulty.entries.chunked(3).forEach { rowItems ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            rowItems.forEach { d ->
                                                FilterChip(
                                                    selected = selectedPracticeDifficulty == d.name,
                                                    onClick = { selectedPracticeDifficulty = d.name },
                                                    label = { Text(d.label) },
                                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (diff == PracticeDifficulty.GOD_MODE) {
                                        InfoBannerCard(
                                            title = "God Mode Active",
                                            body = "Exceptionally challenging, multi-step solvable puzzles calibrated to Grandmaster Level ${diff.mappedLevel}.",
                                            accentColor = ErrorRed
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Choose Challenge Style", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    listOf(GamePlayMode.RELAXED, GamePlayMode.TIMED, GamePlayMode.ACCURACY).forEach { m ->
                                        FilterChip(
                                            selected = selectedPracticeMode == m.name,
                                            onClick = { selectedPracticeMode = m.name },
                                            label = { Text("${m.label} — ${m.description}") },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    SafeActionButton(
                                        text = "Start ${diff.label} (${mode.label})",
                                        onClick = { onLaunchGame(game.id, diff.mappedLevel, mode, true) },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = BrainPrimary
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        // Complete 10-Point Interactive Tutorial
                        val tut = game.tutorial
                        item {
                            InfoBannerCard(title = "1. Introduction & Objective", body = "${tut.introduction}\n\nObjective: ${tut.objective}", accentColor = BrainPrimary)
                        }
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("2. Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    tut.rules.forEachIndexed { i, r -> Text("${i + 1}. $r", style = MaterialTheme.typography.bodyMedium) }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("3. How to Play", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    tut.howToPlay.forEachIndexed { i, s -> Text("${i + 1}. $s", style = MaterialTheme.typography.bodyMedium) }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("4. Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(tut.controls, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        item {
                            InfoBannerCard(
                                title = "5. Worked Demonstration",
                                body = "Example: ${tut.demonstrationPrompt}\nAnswer: ${tut.demonstrationAnswer}\nWhy: ${tut.demonstrationExplanation}",
                                accentColor = SuccessGreen
                            )
                        }
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("6. Guided Practice Check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(tut.guidedPracticePrompt, style = MaterialTheme.typography.bodyLarge)
                                    tut.guidedPracticeOptions.forEachIndexed { idx, opt ->
                                        OutlinedButton(
                                            onClick = { guidedSelectedIndex = idx },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(opt)
                                        }
                                    }
                                    if (guidedSelectedIndex >= 0) {
                                        val correct = guidedSelectedIndex == tut.guidedPracticeCorrectIndex
                                        Text(
                                            text = if (correct) "Correct! You're ready for Level 1." else "Not quite — ${tut.mistakeExplanation}",
                                            color = if (correct) SuccessGreen else ErrorRed,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("7. Common Mistakes & Tips", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Watch out: ${tut.mistakeExplanation}", style = MaterialTheme.typography.bodyMedium)
                                    tut.tipsAndStrategies.forEach { tip -> Text("• $tip", style = MaterialTheme.typography.bodyMedium) }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    SafeActionButton(
                                        text = "Start First Easy Challenge (Level 1)",
                                        onClick = { onLaunchGame(game.id, 1, GamePlayMode.RELAXED, false) },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = BrainPrimary
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}
