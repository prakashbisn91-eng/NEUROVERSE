package com.neuroverse.app.ui.english

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neuroverse.app.english.EnglishCourseData
import com.neuroverse.app.english.EnglishGameEngine
import com.neuroverse.app.english.WritingEvaluator
import com.neuroverse.app.models.VocabWord
import com.neuroverse.app.models.WritingEvaluationResult
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.EnglishAccent
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.utils.SoundFxHelper
import com.neuroverse.app.utils.SpeechHelper
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import java.util.Locale

private data class LessonTabMeta(
    val code: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyLessonScreen(
    dayNumber: Int,
    completedSections: Set<String>,
    speechHelper: SpeechHelper,
    onMarkSectionComplete: (day: Int, sectionCode: String, vocabCount: Int) -> Unit,
    onRecordWritingScore: (Int) -> Unit,
    onBack: () -> Unit,
    backendUrl: String = "",
    authToken: String = ""
) {
    val scope = rememberCoroutineScope()
    var aiRewriteText by remember(dayNumber) { mutableStateOf("") }
    var isRewriting by remember(dayNumber) { mutableStateOf(false) }
    val lesson = remember(dayNumber) { EnglishCourseData.getLessonForDay(dayNumber) }
    var activeSection by rememberSaveable(dayNumber) { mutableStateOf("A") }

    // Vocabulary flashcard state (keyed on dayNumber to prevent state leaks across days)
    var vocabIndex by rememberSaveable(dayNumber) { mutableIntStateOf(0) }
    var isCardFlipped by rememberSaveable(dayNumber) { mutableStateOf(false) }
    var showFullVocabList by rememberSaveable(dayNumber) { mutableStateOf(false) }

    // Grammar & Reading state (keyed on dayNumber)
    var grammarPicked by rememberSaveable(dayNumber) { mutableIntStateOf(-1) }
    var readingPicked by rememberSaveable(dayNumber) { mutableIntStateOf(-1) }

    // Writing studio state (keyed on dayNumber)
    var writingDraft by rememberSaveable(dayNumber) { mutableStateOf("") }
    var writingResult by remember(dayNumber) { mutableStateOf<WritingEvaluationResult?>(null) }

    // Listening & Dictation state (keyed on dayNumber)
    var listeningPicked by rememberSaveable(dayNumber) { mutableIntStateOf(-1) }
    var dictationInput by rememberSaveable(dayNumber) { mutableStateOf("") }
    var dictationChecked by rememberSaveable(dayNumber) { mutableStateOf(false) }
    var useWordBankMode by rememberSaveable(dayNumber) { mutableStateOf(true) }
    var selectedSpeed by rememberSaveable(dayNumber) { mutableStateOf(1.0f) }
    var useUkAccent by rememberSaveable(dayNumber) { mutableStateOf(false) }

    val dictationWords = remember(dayNumber, lesson.listening.dictationSentence) {
        lesson.listening.dictationSentence
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .shuffled(kotlin.random.Random(dayNumber * 31L))
    }
    val chosenWordIndices = remember(dayNumber) { mutableStateListOf<Int>() }

    // Speaking state (keyed on dayNumber)
    var spokenTranscript by rememberSaveable(dayNumber) { mutableStateOf("") }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val heard = matches?.firstOrNull().orEmpty()
            if (heard.isNotBlank()) {
                spokenTranscript = heard
            }
        }
    }

    val sections = remember {
        listOf(
            LessonTabMeta("A", "Vocab", Icons.Filled.Style),
            LessonTabMeta("B", "Grammar", Icons.Filled.School),
            LessonTabMeta("C", "Reading", Icons.Filled.MenuBook),
            LessonTabMeta("D", "Writing", Icons.Filled.Create),
            LessonTabMeta("E", "Listening", Icons.Filled.Headphones),
            LessonTabMeta("F", "Speaking", Icons.Filled.RecordVoiceOver)
        )
    }

    val progressFraction by animateFloatAsState(
        targetValue = (completedSections.size / 6f).coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "lessonProgress"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = "Day $dayNumber • ${lesson.level.title}",
            subtitle = "${lesson.level.cefrReference} • ${lesson.theme}",
            onBack = onBack
        )

        // Duolingo-style Top Progress Bar + Section Tabs
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = SuccessGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (completedSections.size == 6) SuccessGreen else EnglishPrimary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${completedSections.size}/6",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (completedSections.size == 6) Color.White else EnglishPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sections) { tab ->
                        val isDone = tab.code in completedSections
                        val isSelected = activeSection == tab.code
                        FilterChip(
                            selected = isSelected,
                            onClick = { activeSection = tab.code },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isDone) Icons.Filled.CheckCircle else tab.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = when {
                                        isSelected -> Color.White
                                        isDone -> SuccessGreen
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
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
            }
        }

        // Main Section Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeSection) {
                // =========================================================
                // SECTION A: 3D FLIP FLASHCARDS + FULL VOCABULARY
                // =========================================================
                "A" -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Vocabulary Flashcards",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Card ${vocabIndex + 1} of ${lesson.vocabulary.size} • Tap card to flip",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { showFullVocabList = !showFullVocabList }) {
                                Icon(
                                    imageVector = if (showFullVocabList) Icons.Filled.Style else Icons.Filled.FormatListBulleted,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = EnglishPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (showFullVocabList) "Cards" else "All 15",
                                    color = EnglishPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (!showFullVocabList && lesson.vocabulary.isNotEmpty()) {
                        val safeIdx = vocabIndex.coerceIn(0, lesson.vocabulary.lastIndex)
                        val currentWord = lesson.vocabulary[safeIdx]

                        item {
                            FlipVocabFlashcard(
                                vocab = currentWord,
                                isFlipped = isCardFlipped,
                                onToggleFlip = { isCardFlipped = !isCardFlipped },
                                onSpeakWord = { speechHelper.speak(currentWord.word, 0.92f) },
                                onSpeakSentence = { speechHelper.speak(currentWord.exampleSentence, 0.95f) }
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (vocabIndex > 0) {
                                            vocabIndex--
                                            isCardFlipped = false
                                        }
                                    },
                                    enabled = vocabIndex > 0,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Previous", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        if (vocabIndex < lesson.vocabulary.lastIndex) {
                                            vocabIndex++
                                            isCardFlipped = false
                                        } else {
                                            onMarkSectionComplete(dayNumber, "A", lesson.vocabulary.size)
                                            activeSection = "B"
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                                ) {
                                    Text(
                                        text = if (vocabIndex < lesson.vocabulary.lastIndex) "Next Word" else "Finish & Go Grammar",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        items(lesson.vocabulary) { vocab ->
                            CompactVocabRowCard(
                                vocab = vocab,
                                onSpeak = { speechHelper.speak("${vocab.word}. ${vocab.exampleSentence}", 0.92f) }
                            )
                        }
                    }

                    if (lesson.revisionWords.isNotEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = XpAmber.copy(alpha = 0.12f)),
                                border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Quick Revision Words",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EnglishAccent
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        lesson.revisionWords.forEach { rev ->
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, EnglishAccent.copy(alpha = 0.35f)),
                                                modifier = Modifier.clickable { speechHelper.speak(rev.word, 0.9f) }
                                            ) {
                                                Text(
                                                    text = "${rev.word} (${rev.hindiMeaning})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SafeActionButton(
                            text = if ("A" in completedSections) "Vocabulary Completed ✓ (Next: Grammar)" else "Complete Vocabulary (+15 Words)",
                            onClick = {
                                onMarkSectionComplete(dayNumber, "A", lesson.vocabulary.size)
                                activeSection = "B"
                            },
                            containerColor = EnglishPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // =========================================================
                // SECTION B: DUOLINGO-STYLE BILINGUAL GRAMMAR + QUIZ
                // =========================================================
                "B" -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EnglishPrimary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "GRAMMAR RULE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EnglishPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = lesson.grammar.topic,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = XpAmber.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.28f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "हिन्दी में समझें (Hindi Guide)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EnglishAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = lesson.grammar.hindiExplanation,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = NeuroIndigo.copy(alpha = 0.08f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "English Formula",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeuroIndigo,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = lesson.grammar.englishRule,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Text(
                                    text = "Examples (Tap to Listen)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                lesson.grammar.examples.forEach { (eng, hin) ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { speechHelper.speak(eng, 0.92f) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.VolumeUp,
                                                contentDescription = "Listen",
                                                tint = EnglishPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = eng,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = hin,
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

                    item {
                        DuolingoQuizCard(
                            badge = "GRAMMAR CHECK",
                            question = lesson.grammar.practiceQuestion,
                            options = lesson.grammar.practiceOptions,
                            selectedIndex = grammarPicked,
                            correctIndex = lesson.grammar.correctIndex,
                            explanation = lesson.grammar.practiceExplanation,
                            onSelect = { idx ->
                                grammarPicked = idx
                                if (idx == lesson.grammar.correctIndex) {
                                    SoundFxHelper.playCorrect()
                                    onMarkSectionComplete(dayNumber, "B", 0)
                                }
                            }
                        )
                    }

                    if (grammarPicked != -1) {
                        item {
                            SafeActionButton(
                                text = "Continue to Reading",
                                onClick = {
                                    onMarkSectionComplete(dayNumber, "B", 0)
                                    activeSection = "C"
                                },
                                containerColor = EnglishPrimary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // =========================================================
                // SECTION C: EDITORIAL READING + AUDIO + COMPREHENSION
                // =========================================================
                "C" -> {
                    item {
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
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = EnglishPrimary.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = lesson.reading.genre.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EnglishPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { speechHelper.speak(lesson.reading.text, 0.92f) },
                                        shape = RoundedCornerShape(999.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = EnglishPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Listen", color = EnglishPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text(
                                    text = lesson.reading.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Text(
                                    text = lesson.reading.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.15f
                                )

                                if (lesson.reading.keyVocabulary.isNotEmpty()) {
                                    Text(
                                        text = "Key Words (Tap to hear)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        lesson.reading.keyVocabulary.forEach { kw ->
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = EnglishPrimary.copy(alpha = 0.10f),
                                                modifier = Modifier.clickable { speechHelper.speak(kw, 0.9f) }
                                            ) {
                                                Text(
                                                    text = kw,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = EnglishPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        DuolingoQuizCard(
                            badge = "READING COMPREHENSION",
                            question = lesson.reading.question,
                            options = lesson.reading.options,
                            selectedIndex = readingPicked,
                            correctIndex = lesson.reading.correctIndex,
                            explanation = lesson.reading.explanation,
                            onSelect = { idx ->
                                readingPicked = idx
                                if (idx == lesson.reading.correctIndex) {
                                    SoundFxHelper.playCorrect()
                                    onMarkSectionComplete(dayNumber, "C", 0)
                                }
                            }
                        )
                    }

                    if (readingPicked != -1) {
                        item {
                            SafeActionButton(
                                text = "Continue to Writing Studio",
                                onClick = {
                                    onMarkSectionComplete(dayNumber, "C", 0)
                                    activeSection = "D"
                                },
                                containerColor = EnglishPrimary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // =========================================================
                // SECTION D: PRO WRITING PRACTICE STUDIO (MAJOR UPGRADE)
                // =========================================================
                "D" -> {
                    val liveWordCount = writingDraft
                        .trim()
                        .split(Regex("\\s+"))
                        .count { it.isNotBlank() }
                    val wordGoalFraction = (liveWordCount.toFloat() / lesson.writing.minWords.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val metWordGoal = liveWordCount >= lesson.writing.minWords

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.25f))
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
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = EnglishPrimary.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = lesson.writing.category.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EnglishPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "Goal: ${lesson.writing.minWords}+ words",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (metWordGoal) SuccessGreen else EnglishAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = lesson.writing.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = lesson.writing.instructions,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Live Target Keyword Checklist Chips (turn green automatically as typed!)
                                if (lesson.writing.targetKeywords.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Target Words (Use them in your writing!)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            lesson.writing.targetKeywords.forEach { keyword ->
                                                val used = writingDraft.contains(keyword, ignoreCase = true)
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = if (used) SuccessGreen else MaterialTheme.colorScheme.surfaceVariant,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (used) SuccessGreen else MaterialTheme.colorScheme.outlineVariant
                                                    ),
                                                    modifier = Modifier.clickable {
                                                        if (!used) {
                                                            writingDraft = if (writingDraft.isBlank()) {
                                                                "$keyword "
                                                            } else {
                                                                "${writingDraft.trimEnd()} $keyword "
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        if (used) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Check,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = keyword,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = if (used) Color.White else MaterialTheme.colorScheme.onSurface,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 1-tap starter helper row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            if (writingDraft.isBlank()) {
                                                writingDraft = "${lesson.writing.sampleStarter} "
                                            } else if (!writingDraft.contains(lesson.writing.sampleStarter, ignoreCase = true)) {
                                                writingDraft = "${lesson.writing.sampleStarter} $writingDraft"
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = EnglishAccent
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Insert Starter", fontWeight = FontWeight.Bold)
                                    }
                                    if (writingDraft.isNotBlank()) {
                                        TextButton(onClick = {
                                            writingDraft = ""
                                            writingResult = null
                                        }) {
                                            Text("Clear", color = ErrorRed)
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = writingDraft,
                                    onValueChange = { writingDraft = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(175.dp),
                                    label = { Text("Write your English response here") },
                                    placeholder = { Text(lesson.writing.sampleStarter) },
                                    shape = RoundedCornerShape(16.dp)
                                )

                                // Live Word Count Bar
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "$liveWordCount / ${lesson.writing.minWords} words",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (metWordGoal) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (metWordGoal) "Length goal reached ✓" else "${(lesson.writing.minWords - liveWordCount).coerceAtLeast(0)} more words needed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (metWordGoal) SuccessGreen else EnglishAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { wordGoalFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = if (metWordGoal) SuccessGreen else XpAmber,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }

                                SafeActionButton(
                                    text = "Evaluate My Writing",
                                    onClick = {
                                        val eval = WritingEvaluator.evaluate(writingDraft, lesson.writing)
                                        writingResult = eval
                                        if (eval.wordCount >= 8) {
                                            onRecordWritingScore(eval.overallScore)
                                            onMarkSectionComplete(dayNumber, "D", 0)
                                        }
                                    },
                                    containerColor = EnglishPrimary,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedButton(
                                    onClick = {
                                        val draft = writingDraft.trim()
                                        if (draft.isBlank() || isRewriting) return@OutlinedButton
                                        isRewriting = true
                                        SoundFxHelper.playClick()
                                        scope.launch {
                                            val resp = NeuroAiService.ask(
                                                userPrompt = "Rewrite this English learner's paragraph into clean, natural, professional English and list 2 quick tips in simple Hindi:\n$draft",
                                                mode = AiAssistanceMode.LEARNING,
                                                screenContext = ActiveScreenContext(screenName = "English Writing Studio"),
                                                backendUrl = backendUrl,
                                                authToken = authToken
                                            )
                                            aiRewriteText = if (!resp.isDemoMode && resp.text.isNotBlank()) {
                                                resp.text.trim()
                                            } else {
                                                val fixed = draft
                                                    .replace(Regex("\\bi\\b"), "I")
                                                    .replace(Regex("\\bi am agree\\b", RegexOption.IGNORE_CASE), "I agree")
                                                    .replace(Regex("\\breturn back\\b", RegexOption.IGNORE_CASE), "return")
                                                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                                                    .let { if (it.endsWith(".") || it.endsWith("!") || it.endsWith("?")) it else "$it." }
                                                "Polished Version:\n$fixed\n\nTip: Connect Cloud Gemini in Settings for full native-level AI rewrites!"
                                            }
                                            isRewriting = false
                                        }
                                    },
                                    enabled = writingDraft.isNotBlank() && !isRewriting,
                                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp), tint = NeuroIndigo)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isRewriting) "Polishing with AI..." else "AI Pro Rewrite (Before → After)", color = NeuroIndigo, fontWeight = FontWeight.Bold)
                                }

                                if (aiRewriteText.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = NeuroIndigo.copy(alpha = 0.08f),
                                        border = BorderStroke(1.dp, NeuroIndigo.copy(alpha = 0.30f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("AI Pro Rewrite", style = MaterialTheme.typography.labelLarge, color = NeuroIndigo, fontWeight = FontWeight.ExtraBold)
                                            Text(aiRewriteText, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    writingResult?.let { eval ->
                        item {
                            WritingEvaluationReportCard(
                                eval = eval,
                                onNextSection = { activeSection = "E" }
                            )
                        }
                    }
                }

                // =========================================================
                // SECTION E: LISTENING + TAP-THE-WORD-BANK DICTATION
                // =========================================================
                "E" -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = lesson.listening.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                // Accent & Speed Selector
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(0.75f to "Slow", 1.0f to "Natural", 1.15f to "Fast").forEach { (rate, label) ->
                                        FilterChip(
                                            selected = selectedSpeed == rate,
                                            onClick = { selectedSpeed = rate },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EnglishPrimary,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    FilterChip(
                                        selected = useUkAccent,
                                        onClick = { useUkAccent = !useUkAccent },
                                        label = { Text(if (useUkAccent) "UK" else "US") }
                                    )
                                }

                                Button(
                                    onClick = {
                                        speechHelper.speak(
                                            lesson.listening.spokenScript,
                                            selectedSpeed,
                                            if (useUkAccent) Locale.UK else Locale.US
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                                ) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Play Listening Audio", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    item {
                        DuolingoQuizCard(
                            badge = "LISTENING CHECK",
                            question = lesson.listening.promptQuestion,
                            options = lesson.listening.options,
                            selectedIndex = listeningPicked,
                            correctIndex = lesson.listening.correctIndex,
                            explanation = "Audio script: \"${lesson.listening.spokenScript}\"",
                            onSelect = { idx ->
                                listeningPicked = idx
                                if (idx == lesson.listening.correctIndex) {
                                    SoundFxHelper.playCorrect()
                                    onMarkSectionComplete(dayNumber, "E", 0)
                                }
                            }
                        )
                    }

                    // Duolingo-style Tap-the-Word-Bank Dictation Builder + Keyboard toggle
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, NeuroIndigo.copy(alpha = 0.22f))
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
                                    Text(
                                        text = "Dictation Builder",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    TextButton(onClick = {
                                        useWordBankMode = !useWordBankMode
                                        dictationChecked = false
                                    }) {
                                        Text(
                                            text = if (useWordBankMode) "Use Keyboard" else "Use Word Bank",
                                            color = NeuroIndigo,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        speechHelper.speak(
                                            lesson.listening.dictationSentence,
                                            0.82f,
                                            if (useUkAccent) Locale.UK else Locale.US
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.Headphones, contentDescription = null, tint = NeuroIndigo)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Play Dictation Sentence (Slow)", color = NeuroIndigo, fontWeight = FontWeight.Bold)
                                }

                                if (useWordBankMode) {
                                    // Answer Tray
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 68.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = BorderStroke(1.2.dp, NeuroIndigo.copy(alpha = 0.28f))
                                    ) {
                                        if (chosenWordIndices.isEmpty()) {
                                            Box(
                                                modifier = Modifier.padding(14.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Text(
                                                    text = "Tap words below in the order you hear them...",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        } else {
                                            FlowRow(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                chosenWordIndices.forEachIndexed { pos, wordIdx ->
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = NeuroIndigo,
                                                        modifier = Modifier.clickable {
                                                            chosenWordIndices.removeAt(pos)
                                                            dictationChecked = false
                                                        }
                                                    ) {
                                                        Text(
                                                            text = dictationWords[wordIdx],
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Word Bank Chips
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        dictationWords.forEachIndexed { index, word ->
                                            val used = index in chosenWordIndices
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(
                                                    1.2.dp,
                                                    if (used) MaterialTheme.colorScheme.outlineVariant else NeuroIndigo.copy(alpha = 0.45f)
                                                ),
                                                modifier = Modifier.clickable(enabled = !used) {
                                                    chosenWordIndices.add(index)
                                                    dictationChecked = false
                                                }
                                            ) {
                                                Text(
                                                    text = word,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (used) Color.Transparent else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = dictationInput,
                                        onValueChange = {
                                            dictationInput = it
                                            dictationChecked = false
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Type the sentence you heard") },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }

                                val currentDictationAnswer = if (useWordBankMode) {
                                    chosenWordIndices.joinToString(" ") { dictationWords[it] }
                                } else {
                                    dictationInput
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            chosenWordIndices.clear()
                                            dictationInput = ""
                                            dictationChecked = false
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                    SafeActionButton(
                                        text = "Check Dictation",
                                        onClick = {
                                            dictationChecked = true
                                            if (EnglishGameEngine.isEquivalentAnswer(currentDictationAnswer, lesson.listening.dictationSentence)) {
                                                onMarkSectionComplete(dayNumber, "E", 0)
                                            }
                                        },
                                        enabled = currentDictationAnswer.isNotBlank(),
                                        containerColor = EnglishPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                AnimatedVisibility(visible = dictationChecked) {
                                    val isMatch = EnglishGameEngine.isEquivalentAnswer(
                                        currentDictationAnswer,
                                        lesson.listening.dictationSentence
                                    )
                                    FeedbackBanner(
                                        isCorrect = isMatch,
                                        title = if (isMatch) "Spot on! Accurate listening!" else "Almost! Compare carefully:",
                                        body = "Target: \"${lesson.listening.dictationSentence}\""
                                    )
                                }

                                if (listeningPicked != -1 || dictationChecked) {
                                    Button(
                                        onClick = {
                                            onMarkSectionComplete(dayNumber, "E", 0)
                                            activeSection = "F"
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                                    ) {
                                        Text("Continue to Speaking", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // =========================================================
                // SECTION F: SPEAKING PRACTICE + LIVE KEY-PHRASE TRACKER
                // =========================================================
                "F" -> {
                    val spokenWordCount = spokenTranscript
                        .trim()
                        .split(Regex("\\s+"))
                        .count { it.isNotBlank() }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EnglishPrimary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = lesson.speaking.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EnglishPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = lesson.speaking.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = lesson.speaking.prompt,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                // Model Sentence Box with Slow & Natural Audio
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = EnglishPrimary.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.22f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Model Response",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EnglishPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "\"${lesson.speaking.modelSentence}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { speechHelper.speak(lesson.speaking.modelSentence, 0.75f) },
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Slow")
                                            }
                                            Button(
                                                onClick = { speechHelper.speak(lesson.speaking.modelSentence, 0.96f) },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                                            ) {
                                                Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Natural")
                                            }
                                        }
                                    }
                                }

                                // Live Key-Phrase Hit Tracker
                                if (lesson.speaking.keyPhrases.isNotEmpty()) {
                                    Text(
                                        text = "Key Phrases to Speak",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        lesson.speaking.keyPhrases.forEach { phrase ->
                                            val hit = spokenTranscript.contains(phrase, ignoreCase = true)
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (hit) SuccessGreen else MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    if (hit) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = phrase,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (hit) Color.White else MaterialTheme.colorScheme.onSurface,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Big Mic Button
                                Button(
                                    onClick = {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your English response clearly")
                                        }
                                        runCatching { speechLauncher.launch(intent) }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 56.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeuroIndigo)
                                ) {
                                    Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tap to Speak (Microphone)", fontWeight = FontWeight.ExtraBold)
                                }

                                OutlinedTextField(
                                    value = spokenTranscript,
                                    onValueChange = { spokenTranscript = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Captured speech (or type to practice)") },
                                    shape = RoundedCornerShape(14.dp)
                                )

                                if (spokenWordCount > 0) {
                                    FeedbackBanner(
                                        isCorrect = true,
                                        title = "Awesome effort! ($spokenWordCount words spoken)",
                                        body = lesson.speaking.encouragementTip
                                    )
                                }

                                SafeActionButton(
                                    text = "Complete Speaking & Finish Day $dayNumber",
                                    onClick = { onMarkSectionComplete(dayNumber, "F", 0) },
                                    containerColor = SuccessGreen,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun FlipVocabFlashcard(
    vocab: VocabWord,
    isFlipped: Boolean,
    onToggleFlip: () -> Unit,
    onSpeakWord: () -> Unit,
    onSpeakSentence: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "flashcardFlip"
    )
    val density = LocalDensity.current.density

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 250.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clickable(onClick = onToggleFlip),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        if (rotation <= 90f) {
            // FRONT FACE: English Word + Pronunciation + Audio
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 250.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF047857), EnglishPrimary, Color(0xFF0D9488))
                        )
                    )
                    .padding(22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.20f)
                        ) {
                            Text(
                                text = "ENGLISH WORD",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(
                            onClick = onSpeakWord,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "Speak word",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = vocab.word,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = vocab.pronunciation,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Tap card to reveal Hindi meaning & example",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        } else {
            // BACK FACE: Hindi Meaning + Definition + Example + Synonym/Antonym
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 250.dp)
                    .graphicsLayer { rotationY = 180f }
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = vocab.hindiMeaning,
                                style = MaterialTheme.typography.headlineSmall,
                                color = EnglishPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = vocab.word,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onSpeakSentence) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "Listen example",
                                tint = EnglishPrimary
                            )
                        }
                    }

                    Text(
                        text = vocab.englishDefinition,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EnglishPrimary.copy(alpha = 0.08f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Example",
                                style = MaterialTheme.typography.labelSmall,
                                color = EnglishPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "\"${vocab.exampleSentence}\"",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessGreen.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = "Syn: ${vocab.synonym}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = ErrorRed.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = "Ant: ${vocab.antonym}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorRed,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactVocabRowCard(
    vocab: VocabWord,
    onSpeak: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${vocab.word}  •  ${vocab.hindiMeaning}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = EnglishPrimary
                    )
                    Text(
                        text = vocab.pronunciation,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onSpeak) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = "Listen", tint = EnglishPrimary)
                }
            }
            Text(text = vocab.englishDefinition, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "\"${vocab.exampleSentence}\"",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DuolingoQuizCard(
    badge: String,
    question: String,
    options: List<String>,
    selectedIndex: Int,
    correctIndex: Int,
    explanation: String,
    onSelect: (Int) -> Unit
) {
    val letters = listOf("A", "B", "C", "D")
    val answered = selectedIndex != -1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NeuroIndigo.copy(alpha = 0.12f)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeuroIndigo,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            options.forEachIndexed { idx, opt ->
                val isSelected = selectedIndex == idx
                val isCorrect = idx == correctIndex
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 0.98f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f),
                    label = "quizOptScale"
                )

                val borderColor = when {
                    answered && isCorrect -> SuccessGreen
                    answered && isSelected && !isCorrect -> ErrorRed
                    isSelected -> EnglishPrimary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val bgColor = when {
                    answered && isCorrect -> SuccessGreen.copy(alpha = 0.12f)
                    answered && isSelected && !isCorrect -> ErrorRed.copy(alpha = 0.12f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(idx) },
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(if (answered && (isCorrect || isSelected)) 2.dp else 1.2.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        answered && isCorrect -> SuccessGreen
                                        answered && isSelected && !isCorrect -> ErrorRed
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letters.getOrElse(idx) { "${idx + 1}" },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (answered && (isCorrect || isSelected)) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        if (answered && isCorrect) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                        } else if (answered && isSelected && !isCorrect) {
                            Icon(Icons.Filled.Cancel, contentDescription = null, tint = ErrorRed)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = answered) {
                val gotItRight = selectedIndex == correctIndex
                FeedbackBanner(
                    isCorrect = gotItRight,
                    title = if (gotItRight) "Brilliant! Correct answer!" else "Good try! Here's why:",
                    body = explanation
                )
            }
        }
    }
}

@Composable
private fun WritingEvaluationReportCard(
    eval: WritingEvaluationResult,
    onNextSection: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.5.dp, EnglishPrimary.copy(alpha = 0.35f))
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
                Column {
                    Text(
                        text = "Writing Score Report",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${eval.wordCount} words • ${eval.sentenceCount} sentences",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (eval.overallScore >= 75) SuccessGreen else XpAmber,
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${eval.overallScore}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            ScoreMetricBar(label = "Grammar", score = eval.grammarScore, color = EnglishPrimary)
            ScoreMetricBar(label = "Clarity & Flow", score = eval.clarityScore, color = NeuroIndigo)
            ScoreMetricBar(label = "Vocabulary", score = eval.vocabularyScore, color = EnglishAccent)

            if (eval.strengths.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SuccessGreen.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Strengths", style = MaterialTheme.typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.ExtraBold)
                        eval.strengths.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }

            if (eval.grammarIssues.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorRed.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Grammar Fixes", style = MaterialTheme.typography.labelLarge, color = ErrorRed, fontWeight = FontWeight.ExtraBold)
                        eval.grammarIssues.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }

            if (eval.styleSuggestions.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = XpAmber.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Style Tips", style = MaterialTheme.typography.labelLarge, color = EnglishAccent, fontWeight = FontWeight.ExtraBold)
                        eval.styleSuggestions.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }

            Button(
                onClick = onNextSection,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
            ) {
                Text("Continue to Listening", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ScoreMetricBar(label: String, score: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Text(text = "$score/100", style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun FeedbackBanner(
    isCorrect: Boolean,
    title: String,
    body: String
) {
    val accent = if (isCorrect) SuccessGreen else ErrorRed
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.40f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
