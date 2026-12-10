package com.neuroverse.app.ui.english

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neuroverse.app.english.EnglishCourseData
import com.neuroverse.app.models.ConversationScenario
import com.neuroverse.app.models.EnglishGameType
import com.neuroverse.app.models.EnglishLevel
import com.neuroverse.app.models.EnglishMasteryProgress
import com.neuroverse.app.ui.components.EnglishGameThumbnail
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.theme.EnglishAccent
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SpeechHelper
import kotlin.math.sin

private enum class EnglishHubTab(val label: String) {
    PATH("Path"),
    STORIES("Stories"),
    FLUENCY("Fluency"),
    GAMES("Games"),
    AI_CHAT("AI Chat")
}

private enum class EnglishGameFilter(val label: String) {
    ALL("All (23)"),
    PRO_REAL_LIFE("Pro & Real-Life"),
    GRAMMAR("Grammar"),
    VOCAB("Vocab & Idioms"),
    LISTEN_READ("Listen & Read")
}

@Composable
fun EnglishMasteryScreen(
    progress: EnglishMasteryProgress,
    onOpenDay: (Int) -> Unit,
    onOpenEnglishGame: (String) -> Unit,
    onOpenConversationAi: () -> Unit,
    speechHelper: SpeechHelper? = null,
    backendUrl: String = "",
    authToken: String = "",
    onRateSrs: (String, Int) -> Unit = { _, _ -> },
    onClearMistake: (String) -> Unit = {},
    onToggleBookmark: (String) -> Unit = {}
) {
    var activeTab by rememberSaveable { mutableStateOf(EnglishHubTab.PATH) }
    val currentLevel = remember(progress.currentDay) {
        EnglishCourseData.levelForDay(progress.currentDay)
    }
    var selectedUnitLevel by remember(progress.currentDay) {
        mutableStateOf(currentLevel)
    }
    var showDayJumper by rememberSaveable { mutableStateOf(false) }
    var selectedGameFilter by rememberSaveable { mutableStateOf(EnglishGameFilter.ALL) }
    var dayPickerValue by remember(progress.currentDay) {
        mutableIntStateOf(progress.currentDay.coerceIn(1, 180))
    }

    val currentDaySections = progress.completedSectionsByDay[progress.currentDay].orEmpty().size
    val overallPercent = ((progress.completedDays.size / 180f) * 100f).toInt()

    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = "English Mastery",
            subtitle = "Level ${currentLevel.levelNumber} • ${currentLevel.title} (${currentLevel.cefrReference})"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Pro Duolingo-style Hero Card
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
                                    colors = listOf(
                                        Color(0xFF047857),
                                        EnglishPrimary,
                                        Color(0xFF0D9488)
                                    )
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
                                    color = Color.White.copy(alpha = 0.20f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.School,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "CEFR ${currentLevel.cefrReference} • Day ${progress.currentDay}/180",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = XpAmber.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = Color(0xFFFDE68A),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "${progress.englishXp} XP",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Unit ${currentLevel.levelNumber}: ${currentLevel.title}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = currentLevel.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.90f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HeroStatChip(
                                    label = "Vocab",
                                    value = "${progress.vocabularyMasteredCount}",
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatChip(
                                    label = "Writing",
                                    value = if (progress.writingSubmissions == 0) "—" else "${progress.writingAverageScore}%",
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatChip(
                                    label = "Course",
                                    value = "$overallPercent%",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Today's Lesson Progress",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$currentDaySections / 6 sections",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (currentDaySections / 6f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = Color(0xFFFDE047),
                                    trackColor = Color.White.copy(alpha = 0.25f)
                                )
                            }

                            Button(
                                onClick = { onOpenDay(progress.currentDay) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF047857)
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (currentDaySections > 0) {
                                        "CONTINUE DAY ${progress.currentDay}"
                                    } else {
                                        "START DAY ${progress.currentDay} LESSON"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // 4-Tab Bar: Path | Fluency Lab | Games | AI Chat
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        EnglishHubTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val tabIcon = when (tab) {
                                EnglishHubTab.PATH -> Icons.Filled.School
                                EnglishHubTab.STORIES -> Icons.Filled.MenuBook
                                EnglishHubTab.FLUENCY -> Icons.Filled.AutoAwesome
                                EnglishHubTab.GAMES -> Icons.Filled.SportsEsports
                                EnglishHubTab.AI_CHAT -> Icons.Filled.RecordVoiceOver
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { activeTab = tab },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) EnglishPrimary else Color.Transparent,
                                shadowElevation = if (selected) 2.dp else 0.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = tabIcon,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: DUOLINGO-STYLE WINDING LEARNING PATH
            if (activeTab == EnglishHubTab.PATH) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Select Course Unit",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            TextButton(onClick = { showDayJumper = !showDayJumper }) {
                                Text(
                                    text = if (showDayJumper) "Hide Jumper" else "Jump to Day",
                                    color = EnglishPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(EnglishLevel.entries) { level ->
                                val isSelected = selectedUnitLevel == level
                                val completedInUnit = level.dayRange.count { it in progress.completedDays }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedUnitLevel = level },
                                    label = {
                                        Text(
                                            text = "L${level.levelNumber} ${level.title} ($completedInUnit/${level.dayRange.count()})",
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EnglishPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        AnimatedVisibility(visible = showDayJumper) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Quick Jump: Day $dayPickerValue",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = EnglishCourseData.levelForDay(dayPickerValue).cefrReference,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EnglishPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Slider(
                                        value = dayPickerValue.toFloat(),
                                        onValueChange = { dayPickerValue = it.toInt().coerceIn(1, 180) },
                                        valueRange = 1f..180f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = EnglishPrimary,
                                            activeTrackColor = EnglishPrimary
                                        )
                                    )
                                    Button(
                                        onClick = { onOpenDay(dayPickerValue) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                                    ) {
                                        Text("Open Day $dayPickerValue Lesson", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    val unitAccent = unitAccentColor(selectedUnitLevel.levelNumber)
                    val unitDone = selectedUnitLevel.dayRange.count { it in progress.completedDays }
                    val unitTotal = selectedUnitLevel.dayRange.count()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = unitAccent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "UNIT ${selectedUnitLevel.levelNumber} • ${selectedUnitLevel.cefrReference} • DAYS ${selectedUnitLevel.dayRange.first}–${selectedUnitLevel.dayRange.last}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = selectedUnitLevel.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = selectedUnitLevel.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$unitDone/$unitTotal",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Done",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }

                val unitDays = selectedUnitLevel.dayRange.toList()
                val unitColor = unitAccentColor(selectedUnitLevel.levelNumber)
                items(unitDays.size) { index ->
                    val day = unitDays[index]
                    val isDone = day in progress.completedDays
                    val isCurrent = day == progress.currentDay
                    val sectionsDone = progress.completedSectionsByDay[day].orEmpty().size
                    val curveOffsetDp = (sin(index * 0.95) * 62.0).toInt().dp

                    DuolingoPathNodeRow(
                        day = day,
                        isCompleted = isDone,
                        isCurrent = isCurrent,
                        sectionsDone = sectionsDone,
                        accentColor = unitColor,
                        horizontalOffset = curveOffsetDp,
                        onClick = { onOpenDay(day) }
                    )
                }
            }

            // TAB 2: FLUENCY LAB (ELSA Speak Coach + Babbel Phrasebook + 12 Tenses + Mistake Fixer)
            // TAB 2: INTERACTIVE GRADED STORIES (TAP-TO-TRANSLATE)
            if (activeTab == EnglishHubTab.STORIES) {
                item {
                    EnglishStoryStudio(speechHelper = speechHelper)
                }
            }

            if (activeTab == EnglishHubTab.FLUENCY) {
                item {
                    EnglishUltimateLab(
                        progress = progress,
                        speechHelper = speechHelper,
                        backendUrl = backendUrl,
                        authToken = authToken,
                        onRateSrs = onRateSrs,
                        onClearMistake = onClearMistake,
                        onToggleBookmark = onToggleBookmark
                    )
                }
                item {
                    EnglishFluencyLabSection(speechHelper = speechHelper)
                }
            }

            // TAB 3: 17 ENGLISH MASTERY GAMES
            if (activeTab == EnglishHubTab.GAMES) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = EnglishAccent.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, EnglishAccent.copy(alpha = 0.30f))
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
                                    text = "Practice Arcade • 23 Skill Games + 3 Mini-Games",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EnglishAccent
                                )
                                Text(
                                    text = "Games played: ${progress.englishGamesPlayed} • Accuracy: ${progress.englishAccuracyPercent}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = EnglishAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                item {
                    EnglishArcadeSection(speechHelper = speechHelper)
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "23 English Skill Games",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(EnglishGameFilter.entries) { filter ->
                                FilterChip(
                                    selected = selectedGameFilter == filter,
                                    onClick = { selectedGameFilter = filter },
                                    label = {
                                        Text(
                                            text = filter.label,
                                            fontWeight = if (selectedGameFilter == filter) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EnglishPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                val filteredEnglishGames = when (selectedGameFilter) {
                    EnglishGameFilter.ALL -> EnglishGameType.entries
                    EnglishGameFilter.PRO_REAL_LIFE -> listOf(
                        EnglishGameType.HINGLISH_TO_PRO_ENGLISH,
                        EnglishGameType.CONVERSATION_RESPONSE,
                        EnglishGameType.PHRASAL_VERB_PRO,
                        EnglishGameType.TRANSLATION_CHALLENGE,
                        EnglishGameType.ENGLISH_QUIZ_ARENA
                    )
                    EnglishGameFilter.GRAMMAR -> listOf(
                        EnglishGameType.PREPOSITION_SNIPER,
                        EnglishGameType.VOICE_TRANSFORMATION,
                        EnglishGameType.DIRECT_INDIRECT_SPEECH,
                        EnglishGameType.GRAMMAR_BATTLE,
                        EnglishGameType.SENTENCE_CORRECTION,
                        EnglishGameType.SENTENCE_FORMATION
                    )
                    EnglishGameFilter.VOCAB -> listOf(
                        EnglishGameType.VOCABULARY_CHALLENGE,
                        EnglishGameType.WORD_MATCHING,
                        EnglishGameType.MISSING_WORD,
                        EnglishGameType.SYNONYM_ANTONYM,
                        EnglishGameType.IDIOM_EXPLORER,
                        EnglishGameType.WORD_ASSOCIATION,
                        EnglishGameType.CONTEXT_VOCAB,
                        EnglishGameType.SPELL_MASTER
                    )
                    EnglishGameFilter.LISTEN_READ -> listOf(
                        EnglishGameType.LISTENING_CHALLENGE,
                        EnglishGameType.PRONUNCIATION_PRACTICE,
                        EnglishGameType.READING_SPEED,
                        EnglishGameType.STORY_COMPLETION
                    )
                }

                items(filteredEnglishGames) { game ->
                    val best = progress.bestScoreByEnglishGame[game.id] ?: 0
                    val cardAccent = gameAccentColor(game.ordinal)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenEnglishGame(game.id) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.22f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EnglishGameThumbnail(gameType = game, size = 54.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = game.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = game.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                                if (best > 0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Best Score: $best pts",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cardAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = cardAccent
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Play ${game.title}",
                                    tint = Color.White,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // TAB 4: AI CONVERSATION PARTNER STUDIO
            if (activeTab == EnglishHubTab.AI_CHAT) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(NeuroIndigo, Color(0xFF0E7490))
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFFFDE047)
                                    )
                                    Text(
                                        text = "AI Conversation Studio",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "Practice real-life English speaking & texting across 10 everyday roleplays with Voice Mic, Slow/Natural TTS, Hindi+English support, 1-tap quick replies, and post-chat feedback.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                                Button(
                                    onClick = onOpenConversationAi,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = NeuroIndigo
                                    )
                                ) {
                                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "OPEN CONVERSATION PARTNER",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "10 Included Roleplay Scenarios",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                items(ConversationScenario.entries) { scenario ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenConversationAi() },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EnglishPrimary.copy(alpha = 0.12f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Translate,
                                        contentDescription = null,
                                        tint = EnglishPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = scenario.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Role: ${scenario.roleLabel} • \"${scenario.openingLine}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HeroStatChip(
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
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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
private fun DuolingoPathNodeRow(
    day: Int,
    isCompleted: Boolean,
    isCurrent: Boolean,
    sectionsDone: Int,
    accentColor: Color,
    horizontalOffset: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nodePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isCurrent) 1.08f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val nodeFill = when {
        isCompleted -> SuccessGreen
        isCurrent -> accentColor
        sectionsDone > 0 -> accentColor.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val nodeContentColor = if (isCompleted || isCurrent || sectionsDone > 0) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.offset(x = horizontalOffset),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isCurrent) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = XpAmber,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = "CURRENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1E293B),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .scale(pulseScale)
                    .size(if (isCurrent) 78.dp else 68.dp)
                    .clip(CircleShape)
                    .background(nodeFill)
                    .border(
                        width = if (isCurrent) 4.dp else 2.5.dp,
                        color = if (isCurrent) XpAmber else nodeFill.copy(alpha = 0.45f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = when {
                            isCompleted -> Icons.Filled.Check
                            isCurrent -> Icons.Filled.Star
                            else -> Icons.Filled.PlayArrow
                        },
                        contentDescription = "Day $day",
                        tint = nodeContentColor,
                        modifier = Modifier.size(if (isCurrent) 28.dp else 22.dp)
                    )
                    Text(
                        text = "Day $day",
                        style = MaterialTheme.typography.labelSmall,
                        color = nodeContentColor,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(6) { pipIndex ->
                    val filled = isCompleted || pipIndex < sectionsDone
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (filled) SuccessGreen else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }
        }
    }
}

private fun unitAccentColor(levelNumber: Int): Color = when (levelNumber % 6) {
    0 -> EnglishPrimary
    1 -> Color(0xFF0284C7)
    2 -> Color(0xFF7C3AED)
    3 -> Color(0xFFD97706)
    4 -> Color(0xFFDB2777)
    else -> Color(0xFF0D9488)
}

private fun gameAccentColor(index: Int): Color = when (index % 5) {
    0 -> EnglishPrimary
    1 -> NeuroIndigo
    2 -> EnglishAccent
    3 -> NeuroCyan
    else -> Color(0xFF7C3AED)
}
