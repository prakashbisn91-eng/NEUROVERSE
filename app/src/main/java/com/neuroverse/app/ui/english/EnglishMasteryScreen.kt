package com.neuroverse.app.ui.english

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.english.EnglishCourseData
import com.neuroverse.app.models.EnglishGameType
import com.neuroverse.app.models.EnglishLevel
import com.neuroverse.app.models.EnglishMasteryProgress
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.MetricPill
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.EnglishAccent
import com.neuroverse.app.ui.theme.EnglishPrimary

@Composable
fun EnglishMasteryScreen(
    progress: EnglishMasteryProgress,
    onOpenDay: (Int) -> Unit,
    onOpenEnglishGame: (String) -> Unit,
    onOpenConversationAi: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var dayPickerValue by rememberSaveable { mutableIntStateOf(progress.currentDay.coerceIn(1, 180)) }
    val currentLevel = EnglishCourseData.levelForDay(progress.currentDay)

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
            Text(
                text = "English Mastery",
                style = MaterialTheme.typography.headlineLarge,
                color = EnglishPrimary
            )
            Text(
                text = "180-Day Practical Course • CEFR A1–C2 Path • 17 Games • AI Partner",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "Current Day",
                    value = "Day ${progress.currentDay}/180",
                    accentColor = EnglishPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "CEFR Stage",
                    value = currentLevel.cefrReference,
                    accentColor = EnglishAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "English XP",
                    value = "${progress.englishXp}",
                    accentColor = EnglishPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            listOf("180-Day Course", "17 Games", "AI Partner").forEachIndexed { idx, label ->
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Day ${progress.currentDay}: ${currentLevel.title} (${currentLevel.cefrReference})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EnglishPrimary
                                )
                                Text(currentLevel.summary, style = MaterialTheme.typography.bodyMedium)
                                LinearProgressIndicator(
                                    progress = { (progress.completedDays.size.toFloat() / 180f).coerceIn(0.01f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp),
                                    color = EnglishPrimary
                                )
                                Text(
                                    text = "${progress.completedDays.size} of 180 days completed • Steady daily practice builds real fluency.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SafeActionButton(
                                    text = "Continue Day ${progress.currentDay} Lesson",
                                    onClick = { onOpenDay(progress.currentDay) },
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = EnglishPrimary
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
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val pickedLevel = EnglishCourseData.levelForDay(dayPickerValue)
                                Text("Jump to Any Day (1–180)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Day $dayPickerValue • Level ${pickedLevel.levelNumber}: ${pickedLevel.title} (${pickedLevel.cefrReference})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EnglishPrimary
                                )
                                Slider(
                                    value = dayPickerValue.toFloat(),
                                    onValueChange = { dayPickerValue = it.toInt().coerceIn(1, 180) },
                                    valueRange = 1f..180f
                                )
                                SafeActionButton(
                                    text = "Open Day $dayPickerValue",
                                    onClick = { onOpenDay(dayPickerValue) },
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = EnglishAccent
                                )
                            }
                        }
                    }

                    item {
                        Text("8-Level CEFR Learning Path", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    items(EnglishLevel.entries) { lvl ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Level ${lvl.levelNumber}: ${lvl.title} (${lvl.cefrReference})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Days ${lvl.dayRange.first}–${lvl.dayRange.last} • ${lvl.summary}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                SafeActionButton(
                                    text = "Day ${lvl.dayRange.first}",
                                    onClick = { onOpenDay(lvl.dayRange.first) },
                                    containerColor = EnglishPrimary,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }

                1 -> {
                    items(EnglishGameType.entries, key = { it.id }) { game ->
                        val best = progress.bestScoreByEnglishGame[game.id] ?: 0
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(game.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(game.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (best > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = EnglishPrimary.copy(alpha = 0.12f),
                                            modifier = Modifier.padding(top = 6.dp)
                                        ) {
                                            Text(
                                                text = "Best: $best pts",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EnglishPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                SafeActionButton(
                                    text = "Play",
                                    onClick = { onOpenEnglishGame(game.id) },
                                    containerColor = EnglishPrimary,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }

                else -> {
                    item {
                        InfoBannerCard(
                            title = "Interactive English Conversation Partner",
                            body = "Practice 10 real-life scenarios (Job Interviews, Travel, Shopping, Friend, Public Speaking, and more) in English-Only, Hindi+English, Slow English, Natural Speed, or Beginner-Friendly modes — with gentle post-conversation feedback.",
                            accentColor = EnglishPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SafeActionButton(
                            text = "Launch Conversation Partner",
                            onClick = onOpenConversationAi,
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = EnglishPrimary
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
