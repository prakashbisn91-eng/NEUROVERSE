package com.neuroverse.app.ui.english

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.english.EnglishCourseData
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.EnglishMasteryProgress
import com.neuroverse.app.models.MistakeRecord
import com.neuroverse.app.ui.components.EnglishTopicThumbnail
import com.neuroverse.app.ui.theme.EnglishAccent
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SoundFxHelper
import com.neuroverse.app.utils.SpeechHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

private enum class UltimateEnglishTool(val title: String, val subtitle: String, val topicKey: String, val badge: String) {
    SRS_VOCAB("SRS Smart Vocab (Anki)", "Again / Good / Easy spaced repetition so you never forget", "vocab", "SRS"),
    MISTAKE_NOTEBOOK("My Weak Spots & Revision", "Auto-saved mistakes + 1-tap smart revision test", "mistakes", "SMART"),
    SPEAKING_SCORER("AI Pronunciation Scorer", "Word-by-word green/red mic matching + Fluency Score", "speaking", "MIC AI"),
    SHADOWING("Shadowing Mode (Podcast)", "Listen → 3-second rhythm pause → repeat naturally", "listening", "RHYTHM"),
    EXAM_STUDIO("Interview & Exam AI Examiner", "Timed Interview, IELTS Essay & Email + AI Band Score", "writing", "EXAMINER"),
    WORD_VAULT("Word Vault & Root-Word Tree", "Bookmarked words + learn 10 words from 1 root word", "grammar", "ROOTS")
}

private data class RootFamily(val root: String, val meaning: String, val words: List<Pair<String, String>>)

private val rootWordFamilies = listOf(
    RootFamily("CRED", "Believe / Trust (विश्वास)", listOf(
        "Credible" to "विश्वसनीय (believable)",
        "Credit" to "श्रेय / साख",
        "Incredible" to "अविश्वसनीय (unbelievable)",
        "Credentials" to "योग्यता प्रमाण-पत्र",
        "Credulous" to "जल्दी विश्वास करने वाला"
    )),
    RootFamily("SPECT", "Look / See (देखना)", listOf(
        "Inspect" to "निरीक्षण करना (look closely)",
        "Respect" to "सम्मान करना (look up to)",
        "Spectator" to "दर्शक (one who watches)",
        "Perspective" to "दृष्टिकोण (point of view)",
        "Introspect" to "आत्म-निरीक्षण करना"
    )),
    RootFamily("DICT", "Speak / Say (बोलना)", listOf(
        "Predict" to "भविष्यवाणी करना (say before)",
        "Contradict" to "खंडन करना (speak against)",
        "Dictate" to "बोलकर लिखवाना",
        "Verdict" to "अंतिम निर्णय (truth spoken)",
        "Dictionary" to "शब्दकोश"
    )),
    RootFamily("PORT", "Carry (ले जाना)", listOf(
        "Portable" to "आसानी से ले जाने योग्य",
        "Export" to "निर्यात करना (carry out)",
        "Import" to "आयात करना (carry in)",
        "Support" to "सहारा देना",
        "Transport" to "परिवहन (carry across)"
    )),
    RootFamily("GRAPH", "Write / Draw (लिखना)", listOf(
        "Autograph" to "हस्ताक्षर (self-written)",
        "Biography" to "जीवनी (life story)",
        "Paragraph" to "अनुच्छेद",
        "Calligraphy" to "सुंदर लेखन कला",
        "Graphic" to "स्पष्ट / चित्रात्मक"
    ))
)

@Composable
fun EnglishUltimateLab(
    progress: EnglishMasteryProgress,
    speechHelper: SpeechHelper?,
    backendUrl: String,
    authToken: String,
    onRateSrs: (word: String, quality: Int) -> Unit,
    onClearMistake: (id: String) -> Unit,
    onToggleBookmark: (word: String) -> Unit
) {
    var activeTool by remember { mutableStateOf<UltimateEnglishTool?>(null) }
    val isLiveCloud = backendUrl.isNotBlank()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Live / Offline AI Status Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF0D9488))))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ultimate English Pro Lab (v5.0)", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                        Text("SRS Memory • Mic Scorer • Shadowing • AI Examiner • Root Tree", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isLiveCloud) SuccessGreen.copy(alpha = 0.25f) else XpAmber.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = if (isLiveCloud) "● LIVE AI" else "● OFFLINE",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (activeTool == null) {
            UltimateEnglishTool.entries.forEach { tool ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            SoundFxHelper.playClick()
                            activeTool = tool
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.24f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EnglishTopicThumbnail(topicKey = tool.topicKey, size = 54.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EnglishPrimary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = tool.badge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EnglishPrimary
                                )
                            }
                            Text(tool.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, EnglishPrimary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            EnglishTopicThumbnail(topicKey = activeTool!!.topicKey, size = 40.dp)
                            Text(activeTool!!.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        }
                        IconButton(onClick = { activeTool = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close")
                        }
                    }

                    when (activeTool!!) {
                        UltimateEnglishTool.SRS_VOCAB -> SrsVocabPanel(progress, speechHelper, onRateSrs, onToggleBookmark)
                        UltimateEnglishTool.MISTAKE_NOTEBOOK -> MistakeNotebookPanel(progress.mistakeNotebook, onClearMistake)
                        UltimateEnglishTool.SPEAKING_SCORER -> SpeakingScorerPanel(speechHelper)
                        UltimateEnglishTool.SHADOWING -> ShadowingModePanel(speechHelper)
                        UltimateEnglishTool.EXAM_STUDIO -> ExamWritingStudioPanel(backendUrl, authToken)
                        UltimateEnglishTool.WORD_VAULT -> WordVaultAndRootsPanel(progress.bookmarkedWords, speechHelper, onToggleBookmark)
                    }
                }
            }
        }
    }
}

@Composable
private fun SrsVocabPanel(
    progress: EnglishMasteryProgress,
    speechHelper: SpeechHelper?,
    onRateSrs: (String, Int) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val allVocab = remember { EnglishCourseData.getAllVocab() }
    val today = remember { LocalDate.now().toEpochDay() }
    val dueWords = remember(progress.srsCards) {
        allVocab.filter { w ->
            val card = progress.srsCards[w.word]
            card == null || card.nextReviewEpochDay <= today
        }.ifEmpty { allVocab }
    }
    var idx by remember { mutableIntStateOf(0) }
    var revealed by remember(idx) { mutableStateOf(false) }
    val current = dueWords[idx % dueWords.size]
    val srsState = progress.srsCards[current.word]
    val isBookmarked = current.word in progress.bookmarkedWords

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Due Today: ${dueWords.size} words • Mastered in SRS: ${progress.srsCards.size}",
            style = MaterialTheme.typography.labelMedium,
            color = EnglishPrimary,
            fontWeight = FontWeight.Bold
        )
        Card(
            modifier = Modifier.fillMaxWidth().clickable { revealed = !revealed },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NeuroIndigo.copy(alpha = 0.08f)),
            border = BorderStroke(1.2.dp, NeuroIndigo.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(current.word, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = NeuroIndigo)
                    Row {
                        IconButton(onClick = { speechHelper?.speak("${current.word}. ${current.exampleSentence}", 0.9f) }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "Speak", tint = EnglishPrimary)
                        }
                        IconButton(onClick = { onToggleBookmark(current.word) }) {
                            Icon(
                                if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = XpAmber
                            )
                        }
                    }
                }
                Text(current.pronunciation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (revealed) {
                    Text("Hindi: ${current.hindiMeaning}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EnglishPrimary)
                    Text(current.englishDefinition, style = MaterialTheme.typography.bodyMedium)
                    Text("Example: ${current.exampleSentence}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (srsState != null) {
                        Text("Last Interval: ${srsState.intervalDays}d • Reps: ${srsState.repetitions}", style = MaterialTheme.typography.labelSmall, color = NeuroIndigo)
                    }
                } else {
                    Text("Tap card to reveal Hindi meaning & example...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (revealed) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onRateSrs(current.word, 0); SoundFxHelper.playWrong(); idx++; revealed = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Again\n1d", textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                Button(
                    onClick = { onRateSrs(current.word, 1); SoundFxHelper.playCorrect(); idx++; revealed = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Good\n3d–7d", textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                Button(
                    onClick = { onRateSrs(current.word, 2); SoundFxHelper.playVictory(); idx++; revealed = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Easy\n7d–21d", textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun MistakeNotebookPanel(
    mistakes: List<MistakeRecord>,
    onClearMistake: (String) -> Unit
) {
    val activeList = mistakes.ifEmpty {
        listOf(
            MistakeRecord("starter_1", "Fix: 'I am agree with you.'", "I agree with you.", "'Agree' is a main verb—never add 'am' before it.", "Grammar"),
            MistakeRecord("starter_2", "Fix: 'He returned back home.'", "He returned home.", "'Returned' already means came back.", "Hinglish Trap"),
            MistakeRecord("starter_3", "Fill: 'She is good ___ English.'", "at", "Always say 'good at' a skill.", "Prepositions")
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (mistakes.isEmpty()) "Zero mistakes logged yet! Practice these 3 starter weak spots:" else "Your Auto-Saved Weak Spots (${mistakes.size}):",
            style = MaterialTheme.typography.labelMedium,
            color = EnglishPrimary,
            fontWeight = FontWeight.Bold
        )
        activeList.take(8).forEach { m ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.06f)),
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(m.topic, style = MaterialTheme.typography.labelSmall, color = ErrorRed, fontWeight = FontWeight.ExtraBold)
                    Text(m.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text("Correct: ${m.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    Text(m.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (mistakes.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onClearMistake(m.id); SoundFxHelper.playCorrect() },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = SuccessGreen)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Mastered (+15 XP)")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeakingScorerPanel(speechHelper: SpeechHelper?) {
    val sentences = remember {
        listOf(
            "I practice speaking clear English every single morning to build natural confidence.",
            "Could you please clarify the main priority for our team meeting today?",
            "Consistent daily effort always beats occasional bursts of motivation.",
            "Thank you for this opportunity—I am excited to contribute my skills."
        )
    }
    var idx by remember { mutableIntStateOf(0) }
    var spokenText by remember(idx) { mutableStateOf("") }
    val target = sentences[idx % sentences.size]

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val matches = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val best = matches?.firstOrNull().orEmpty()
            if (best.isNotBlank()) {
                spokenText = best
                SoundFxHelper.playCorrect()
            }
        }
    }

    val targetWords = remember(target) { target.replace(Regex("[^A-Za-z\\s']"), "").split(Regex("\\s+")).filter { it.isNotBlank() } }
    val spokenSet = remember(spokenText) {
        spokenText.lowercase().replace(Regex("[^a-z\\s']"), "").split(Regex("\\s+")).filter { it.isNotBlank() }.toSet()
    }
    val matchedCount = if (spokenText.isBlank()) 0 else targetWords.count { it.lowercase() in spokenSet }
    val fluencyScore = if (spokenText.isBlank()) 0 else ((matchedCount * 100) / targetWords.size.coerceAtLeast(1)).coerceIn(0, 100)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(16.dp), color = EnglishPrimary.copy(alpha = 0.1f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Read Aloud Clearly:", style = MaterialTheme.typography.labelSmall, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                Text(target, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { speechHelper?.speak(target, 0.9f) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Listen")
            }
            Button(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ENGLISH.toLanguageTag())
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak the English sentence clearly...")
                    }
                    try { micLauncher.launch(intent) } catch (_: Exception) {}
                },
                modifier = Modifier.weight(1.3f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBE185D))
            ) {
                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Speak & Score", fontWeight = FontWeight.Bold)
            }
        }

        if (spokenText.isNotBlank()) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Fluency & Clarity Score: $fluencyScore / 100",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (fluencyScore >= 75) SuccessGreen else XpAmber
                    )
                    Text("Word-by-Word Match (Green = Clear, Red = Missed):", style = MaterialTheme.typography.labelSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        targetWords.forEach { w ->
                            val ok = w.lowercase() in spokenSet
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (ok) SuccessGreen.copy(alpha = 0.2f) else ErrorRed.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = w,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = if (ok) SuccessGreen else ErrorRed,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(onClick = { idx++ }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text("Next Practice Sentence")
        }
    }
}

@Composable
private fun ShadowingModePanel(speechHelper: SpeechHelper?) {
    val lines = remember {
        listOf(
            "Hey, it's great to see you again! How's everything going?",
            "I've been focusing on improving my communication skills every day.",
            "Honestly, the best way to speak fluently is to shadow natural rhythm.",
            "Let's grab a quick coffee and discuss our plan for next week."
        )
    }
    var idx by remember { mutableIntStateOf(0) }
    var countdown by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf("Tap Start to Listen & Shadow") }

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown--
            if (countdown == 0) {
                phase = "Great! Tap Next Line or Replay"
                SoundFxHelper.playCorrect()
            }
        }
    }

    val line = lines[idx % lines.size]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Podcast Shadowing • Line ${(idx % lines.size) + 1}/${lines.size}", color = Color(0xFF38BDF8), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(line, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = if (countdown > 0) "REPEAT ALOUD NOW! (${countdown}s)" else phase,
                    color = if (countdown > 0) XpAmber else Color(0xFF94A3B8),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    phase = "Listening..."
                    speechHelper?.speak(line, 0.96f)
                    countdown = 4
                },
                modifier = Modifier.weight(1.4f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Play + 3s Shadow", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { idx++; countdown = 0; phase = "Ready for next line" },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Next Line") }
        }
    }
}

@Composable
private fun ExamWritingStudioPanel(backendUrl: String, authToken: String) {
    val modes = listOf(
        "Job Interview" to "Tell me about a challenge you overcame and what you learned.",
        "IELTS / Board Essay" to "Do smartphones improve student learning or distract from deep focus? Give your view in 50+ words.",
        "Formal Office Email" to "Write a polite email to your manager requesting 2 days of leave next week.",
        "Public Speaking" to "Write a powerful 1-minute opening speech on 'The Power of Daily Habits'."
    )
    var modeIdx by remember { mutableIntStateOf(0) }
    var draft by remember(modeIdx) { mutableStateOf("") }
    var feedback by remember(modeIdx) { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val (title, prompt) = modes[modeIdx]

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            modes.forEachIndexed { i, (label, _) ->
                Surface(
                    modifier = Modifier.weight(1f).clickable { modeIdx = i },
                    shape = RoundedCornerShape(10.dp),
                    color = if (modeIdx == i) EnglishPrimary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = label.split(" ").first(),
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (modeIdx == i) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Text("$title Prompt: $prompt", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            placeholder = { Text("Write your response here...") },
            shape = RoundedCornerShape(14.dp)
        )
        Button(
            onClick = {
                if (draft.trim().length < 15) return@Button
                loading = true
                scope.launch {
                    val wc = draft.trim().split(Regex("\\s+")).size
                    if (backendUrl.isNotBlank()) {
                        val res = NeuroAiService.ask(
                            userPrompt = "Act as an IELTS & Interview Examiner for '$title'. Grade this response with Band/Grade Score (out of 9 or A/B/C), Grammar, Vocabulary, Tone, and 1 improved version:\n\n$draft",
                            mode = AiAssistanceMode.LEARNING,
                            screenContext = ActiveScreenContext(screenName = "Exam Writing Studio"),
                            backendUrl = backendUrl,
                            authToken = authToken
                        )
                        feedback = res.text
                    } else {
                        val band = when {
                            wc >= 45 -> "Band 7.5 (Grade A)"
                            wc >= 25 -> "Band 6.5 (Grade B+)"
                            else -> "Band 5.5 (Grade B — write 40+ words for higher score)"
                        }
                        feedback = "Offline Examiner Report:\n• Estimated Score: $band\n• Word Count: $wc words\n• Tip: Use transition words like 'Furthermore', 'However', and 'In conclusion' to sound crisp and structured. Connect Cloud AI in Settings for full Gemini line-by-line grading!"
                    }
                    loading = false
                    SoundFxHelper.playVictory()
                }
            },
            enabled = !loading && draft.trim().length >= 15,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeuroIndigo)
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Grade with AI Examiner", fontWeight = FontWeight.Bold)
            }
        }
        if (feedback.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = SuccessGreen.copy(alpha = 0.12f)) {
                Text(feedback, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordVaultAndRootsPanel(
    bookmarks: Set<String>,
    speechHelper: SpeechHelper?,
    onToggleBookmark: (String) -> Unit
) {
    var selectedRootIdx by remember { mutableIntStateOf(0) }
    val activeRoot = rootWordFamilies[selectedRootIdx]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Your Bookmarked Word Vault (${bookmarks.size})", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
        if (bookmarks.isEmpty()) {
            Text("Bookmark words in SRS Smart Vocab to save them here!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                bookmarks.forEach { w ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = XpAmber.copy(alpha = 0.2f),
                        modifier = Modifier.clickable { speechHelper?.speak(w, 0.9f) }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(w, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            Icon(Icons.Filled.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp).clickable { onToggleBookmark(w) })
                        }
                    }
                }
            }
        }

        Text("Root-Word Tree (1 Root → 5+ Words)", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall, color = NeuroIndigo)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rootWordFamilies.forEachIndexed { i, fam ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedRootIdx == i) NeuroIndigo else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { selectedRootIdx = i; SoundFxHelper.playClick() }
                ) {
                    Text(
                        text = fam.root,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = if (selectedRootIdx == i) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = NeuroIndigo.copy(alpha = 0.08f))) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Root: ${activeRoot.root} = ${activeRoot.meaning}", fontWeight = FontWeight.ExtraBold, color = NeuroIndigo)
                activeRoot.words.forEach { (w, desc) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { speechHelper?.speak(w, 0.9f) }.padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("↳ $w — $desc", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.VolumeUp, contentDescription = "Speak", tint = EnglishPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
