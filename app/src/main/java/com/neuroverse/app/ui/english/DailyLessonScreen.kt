package com.neuroverse.app.ui.english

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.english.EnglishCourseData
import com.neuroverse.app.english.EnglishGameEngine
import com.neuroverse.app.english.WritingEvaluator
import com.neuroverse.app.models.WritingEvaluationResult
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.utils.SpeechHelper
import java.util.Locale

@Composable
fun DailyLessonScreen(
    dayNumber: Int,
    completedSections: Set<String>,
    speechHelper: SpeechHelper,
    onMarkSectionComplete: (day: Int, sectionCode: String, vocabCount: Int) -> Unit,
    onRecordWritingScore: (Int) -> Unit,
    onBack: () -> Unit
) {
    val lesson = remember(dayNumber) { EnglishCourseData.getLessonForDay(dayNumber) }
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    val sectionTabs = listOf("A: Vocab", "B: Grammar", "C: Reading", "D: Writing", "E: Listening", "F: Speaking")

    var grammarPicked by rememberSaveable { mutableIntStateOf(-1) }
    var readingPicked by rememberSaveable { mutableIntStateOf(-1) }
    var writingDraft by rememberSaveable { mutableStateOf("") }
    var writingResult by remember { mutableStateOf<WritingEvaluationResult?>(null) }
    var listeningSpeed by rememberSaveable { mutableFloatStateOf(1.0f) }
    var listeningPicked by rememberSaveable { mutableIntStateOf(-1) }
    var dictationInput by rememberSaveable { mutableStateOf("") }
    var dictationChecked by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var spokenTranscript by rememberSaveable { mutableStateOf("") }
    var speechError by rememberSaveable { mutableStateOf("") }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            spokenTranscript = matches?.firstOrNull().orEmpty()
            speechError = ""
        }
    }

    Scaffold(
        topBar = {
            NeuroTopBar(
                title = "Day ${lesson.dayNumber} • ${lesson.level.title}",
                subtitle = "${completedSections.size}/6 sections completed (${lesson.level.cefrReference})",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(selectedTabIndex = activeTab, edgePadding = 12.dp) {
                sectionTabs.forEachIndexed { idx, label ->
                    val code = label.substringBefore(":")
                    val doneMark = if (code in completedSections) " ✓" else ""
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        text = { Text("$label$doneMark") },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        // Section A: Vocabulary (15 words + revision)
                        item {
                            InfoBannerCard(
                                title = "Section A: Daily Vocabulary (${lesson.vocabulary.size} Words)",
                                body = "Tap the speaker icon on any card to hear pronunciation aloud. Review Hindi meanings, English definitions, and real usage.",
                                accentColor = EnglishPrimary
                            )
                        }
                        items(lesson.vocabulary) { w ->
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${w.word}  •  ${w.hindiMeaning}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = EnglishPrimary
                                        )
                                        IconButton(
                                            onClick = { speechHelper.speak("${w.word}. ${w.exampleSentence}", 0.92f) },
                                            modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                                        ) {
                                            Icon(Icons.Default.VolumeUp, contentDescription = "Pronounce ${w.word}")
                                        }
                                    }
                                    Text("Pronunciation: ${w.pronunciation}", style = MaterialTheme.typography.labelSmall)
                                    Text("Meaning: ${w.englishDefinition}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Example: ${w.exampleSentence}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text("Usage: ${w.commonUsage} | Syn: ${w.synonym} | Ant: ${w.antonym}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        if (lesson.revisionWords.isNotEmpty()) {
                            item {
                                InfoBannerCard(
                                    title = "Spaced Revision from Earlier Days",
                                    body = lesson.revisionWords.joinToString("\n") { "• ${it.word} (${it.hindiMeaning}): ${it.englishDefinition}" },
                                    accentColor = SuccessGreen
                                )
                            }
                        }
                        item {
                            SafeActionButton(
                                text = "Complete Section A (Vocabulary)",
                                onClick = {
                                    onMarkSectionComplete(lesson.dayNumber, "A", lesson.vocabulary.size)
                                    activeTab = 1
                                },
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = EnglishPrimary
                            )
                        }
                    }

                    1 -> {
                        // Section B: Grammar (Hindi + English)
                        val g = lesson.grammar
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Section B: ${g.topic}", style = MaterialTheme.typography.titleLarge, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                                    Text("सरल हिन्दी व्याख्या:", style = MaterialTheme.typography.labelLarge)
                                    Text(g.hindiExplanation, style = MaterialTheme.typography.bodyLarge)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Key English Rule:", style = MaterialTheme.typography.labelLarge)
                                    Text(g.englishRule, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Examples:", style = MaterialTheme.typography.labelLarge)
                                    g.examples.forEach { (en, hi) ->
                                        Text("• $en\n  ($hi)", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Quick Grammar Check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(g.practiceQuestion, style = MaterialTheme.typography.bodyLarge)
                                    g.practiceOptions.forEachIndexed { idx, opt ->
                                        OutlinedButton(
                                            onClick = { grammarPicked = idx },
                                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                                        ) { Text(opt) }
                                    }
                                    if (grammarPicked >= 0) {
                                        val ok = grammarPicked == g.correctIndex
                                        InfoBannerCard(
                                            title = if (ok) "Spot On!" else "Helpful Explanation",
                                            body = g.practiceExplanation,
                                            accentColor = if (ok) SuccessGreen else ErrorRed
                                        )
                                    }
                                    SafeActionButton(
                                        text = "Complete Section B (Grammar)",
                                        onClick = {
                                            onMarkSectionComplete(lesson.dayNumber, "B", 0)
                                            activeTab = 2
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = EnglishPrimary
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        // Section C: Reading
                        val r = lesson.reading
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Section C: ${r.title} (${r.genre})", style = MaterialTheme.typography.titleLarge, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                                    Text(r.text, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Extracted Vocabulary: ${r.keyVocabulary.joinToString(" • ")}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EnglishPrimary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(r.question, style = MaterialTheme.typography.titleMedium)
                                    r.options.forEachIndexed { idx, opt ->
                                        OutlinedButton(
                                            onClick = { readingPicked = idx },
                                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                                        ) { Text(opt) }
                                    }
                                    if (readingPicked >= 0) {
                                        val ok = readingPicked == r.correctIndex
                                        InfoBannerCard(
                                            title = if (ok) "Great Comprehension!" else "Review the Passage",
                                            body = r.explanation,
                                            accentColor = if (ok) SuccessGreen else ErrorRed
                                        )
                                    }
                                    SafeActionButton(
                                        text = "Complete Section C (Reading)",
                                        onClick = {
                                            onMarkSectionComplete(lesson.dayNumber, "C", 0)
                                            activeTab = 3
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = EnglishPrimary
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        // Section D: Writing + Real Evaluator
                        val w = lesson.writing
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Section D: ${w.title}", style = MaterialTheme.typography.titleLarge, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                                    Text(w.instructions, style = MaterialTheme.typography.bodyMedium)
                                    Text("Target words: ${w.targetKeywords.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = EnglishPrimary)
                                    OutlinedTextField(
                                        value = writingDraft,
                                        onValueChange = { writingDraft = it },
                                        label = { Text("Write your response here...") },
                                        placeholder = { Text(w.sampleStarter) },
                                        modifier = Modifier.fillMaxWidth().height(150.dp)
                                    )
                                    SafeActionButton(
                                        text = "Evaluate My Writing",
                                        onClick = {
                                            val eval = WritingEvaluator.evaluate(writingDraft, w)
                                            writingResult = eval
                                            if (eval.wordCount > 0) {
                                                onRecordWritingScore(eval.overallScore)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = EnglishPrimary
                                    )
                                    writingResult?.let { res ->
                                        InfoBannerCard(
                                            title = "Writing Score: ${res.overallScore}/100 (${res.wordCount} words)",
                                            body = buildString {
                                                append("Grammar: ${res.grammarScore} | Clarity: ${res.clarityScore} | Vocabulary: ${res.vocabularyScore}\n")
                                                if (res.strengths.isNotEmpty()) append("\nStrengths:\n• ${res.strengths.joinToString("\n• ")}")
                                                if (res.grammarIssues.isNotEmpty()) append("\n\nGrammar Fixes:\n• ${res.grammarIssues.joinToString("\n• ")}")
                                                if (res.styleSuggestions.isNotEmpty()) append("\n\nStyle Suggestions:\n• ${res.styleSuggestions.joinToString("\n• ")}")
                                            },
                                            accentColor = if (res.overallScore >= 70) SuccessGreen else EnglishPrimary
                                        )
                                    }
                                    SafeActionButton(
                                        text = "Complete Section D (Writing)",
                                        onClick = {
                                            onMarkSectionComplete(lesson.dayNumber, "D", 0)
                                            activeTab = 4
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = SuccessGreen
                                    )
                                }
                            }
                        }
                    }

                    4 -> {
                        // Section E: Listening (TTS + Accent/Speed + Dictation)
                        val l = lesson.listening
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Section E: ${l.title}", style = MaterialTheme.typography.titleLarge, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(0.75f to "Slow", 1.0f to "Natural", 1.2f to "Fast").forEach { (rate, lbl) ->
                                            FilterChip(
                                                selected = listeningSpeed == rate,
                                                onClick = { listeningSpeed = rate },
                                                label = { Text(lbl) },
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SafeActionButton(
                                            text = "Play US Accent",
                                            onClick = { speechHelper.speak(l.spokenScript, listeningSpeed, Locale.US) },
                                            modifier = Modifier.weight(1f),
                                            containerColor = EnglishPrimary
                                        )
                                        SafeActionButton(
                                            text = "Play UK Accent",
                                            onClick = { speechHelper.speak(l.spokenScript, listeningSpeed, Locale.UK) },
                                            modifier = Modifier.weight(1f),
                                            containerColor = EnglishPrimary
                                        )
                                    }
                                    Text(l.promptQuestion, style = MaterialTheme.typography.titleMedium)
                                    l.options.forEachIndexed { idx, opt ->
                                        OutlinedButton(
                                            onClick = { listeningPicked = idx },
                                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                                        ) { Text(opt) }
                                    }
                                    if (listeningPicked >= 0) {
                                        val ok = listeningPicked == l.correctIndex
                                        Text(
                                            text = if (ok) "Correct! Sharp listening." else "Listen again — focus on the first two sentences.",
                                            color = if (ok) SuccessGreen else ErrorRed,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Dictation Practice", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    OutlinedButton(
                                        onClick = { speechHelper.speak(l.dictationSentence, listeningSpeed, Locale.US) },
                                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                                    ) { Text("Hear Dictation Sentence") }
                                    OutlinedTextField(
                                        value = dictationInput,
                                        onValueChange = { dictationInput = it },
                                        label = { Text("Type what you heard") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    SafeActionButton(
                                        text = "Check Dictation",
                                        onClick = {
                                            dictationChecked = EnglishGameEngine.isEquivalentAnswer(dictationInput, l.dictationSentence)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = EnglishPrimary
                                    )
                                    dictationChecked?.let { ok ->
                                        InfoBannerCard(
                                            title = if (ok) "Accurate Dictation!" else "Compare with Target Sentence",
                                            body = "Target: \"${l.dictationSentence}\"\n(Harmless capitalization and punctuation differences are accepted.)",
                                            accentColor = if (ok) SuccessGreen else EnglishPrimary
                                        )
                                    }
                                    SafeActionButton(
                                        text = "Complete Section E (Listening)",
                                        onClick = {
                                            onMarkSectionComplete(lesson.dayNumber, "E", 0)
                                            activeTab = 5
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = SuccessGreen
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        // Section F: Speaking (Native SpeechRecognizer + Encouraging Feedback)
                        val s = lesson.speaking
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Section F: ${s.title}", style = MaterialTheme.typography.titleLarge, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                                    Text(s.prompt, style = MaterialTheme.typography.bodyLarge)
                                    InfoBannerCard(
                                        title = "Model Example (Tap below to hear)",
                                        body = s.modelSentence,
                                        accentColor = EnglishPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { speechHelper.speak(s.modelSentence, 0.9f, Locale.US) },
                                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                        ) { Text("Hear Model") }
                                        SafeActionButton(
                                            text = "Speak Now",
                                            onClick = {
                                                try {
                                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                                                        putExtra(RecognizerIntent.EXTRA_PROMPT, s.title)
                                                    }
                                                    speechLauncher.launch(intent)
                                                } catch (_: Exception) {
                                                    speechError = "Voice recognition is not available on this device. You can type your spoken practice below instead."
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            containerColor = EnglishPrimary
                                        )
                                    }
                                    if (speechError.isNotBlank()) {
                                        Text(speechError, style = MaterialTheme.typography.bodyMedium, color = ErrorRed)
                                    }
                                    OutlinedTextField(
                                        value = spokenTranscript,
                                        onValueChange = { spokenTranscript = it },
                                        label = { Text("Captured speech (or type your spoken response)") },
                                        leadingIcon = { Icon(Icons.Default.Mic, contentDescription = null) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (spokenTranscript.isNotBlank()) {
                                        val matched = s.keyPhrases.filter { spokenTranscript.contains(it, ignoreCase = true) }
                                        InfoBannerCard(
                                            title = "Encouraging Speaking Feedback",
                                            body = "Great effort! Words captured: ${spokenTranscript.split(Regex("\\s+")).size}. " +
                                                "Key phrases used: ${if (matched.isEmpty()) "Try adding '${s.keyPhrases.first()}' next time!" else matched.joinToString(", ")}.\n${s.encouragementTip}",
                                            accentColor = SuccessGreen
                                        )
                                    }
                                    SafeActionButton(
                                        text = "Complete Day ${lesson.dayNumber} (Section F)",
                                        onClick = {
                                            onMarkSectionComplete(lesson.dayNumber, "F", 0)
                                            onBack()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = SuccessGreen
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
