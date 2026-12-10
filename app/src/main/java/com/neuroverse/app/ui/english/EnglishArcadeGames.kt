package com.neuroverse.app.ui.english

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

enum class EnglishArcadeMode(val title: String, val subtitle: String, val topicKey: String, val badge: String) {
    WORD_QUEST("Word Quest (5-Letter Wordle)", "Guess the hidden 5-letter English word with Hindi meaning", "wordle", "WORDLE"),
    SENTENCE_BUILDER("Sentence Scramble Builder", "Tap word tiles in order to build fluent English sentences", "scramble", "DUOLINGO"),
    MATCH_MADNESS("Vocab Match Madness", "Fast 2-column English ↔ Hindi pair matching with combo streak", "match_madness", "SPEED")
}

private data class WordleEntry(val word: String, val hindi: String, val hint: String, val example: String)
private data class ScrambleItem(val hindiPrompt: String, val correctSentence: String, val tip: String)
private data class MatchPair(val english: String, val hindi: String)

private val wordleBank = listOf(
    WordleEntry("BRAVE", "बहादुर / साहसी", "Showing courage in a tough moment", "She was brave enough to speak on stage."),
    WordleEntry("SMART", "होशियार / चतुर", "Quick to understand and learn", "That was a smart way to solve the puzzle."),
    WordleEntry("FOCUS", "ध्यान केंद्रित करना", "Paying full attention to one goal", "Stay calm and keep your focus on the task."),
    WordleEntry("DREAM", "सपना / लक्ष्य", "A strong ambition you work toward", "Never stop chasing your biggest dream."),
    WordleEntry("SMILE", "मुस्कुराना", "A warm happy expression on your face", "A genuine smile breaks the ice instantly."),
    WordleEntry("LEARN", "सीखना", "Gain new knowledge or a skill", "We learn faster when we practice every day."),
    WordleEntry("VOICE", "आवाज़ / स्वर", "Sound produced when speaking clearly", "Speak in a clear and confident voice."),
    WordleEntry("TRUST", "भरोसा / विश्वास", "Firm belief in someone's honesty", "Good communication builds strong trust."),
    WordleEntry("LIGHT", "रोशनी / हल्का", "Opposite of heavy or dark", "Morning light filled the quiet study room."),
    WordleEntry("SPEAK", "बोलना", "Say words aloud to communicate", "Practice speaking English for ten minutes daily."),
    WordleEntry("SKILL", "कौशल / हुनर", "Ability developed through practice", "Fluency is a skill anyone can build."),
    WordleEntry("CLEAR", "स्पष्ट / साफ़", "Easy to hear, read, or understand", "Keep your sentences short and clear.")
)

private val scrambleBank = listOf(
    ScrambleItem("मैं रोज़ सुबह अंग्रेज़ी बोलने की प्रैक्टिस करता हूँ।", "I practice speaking English every morning", "Subject + Verb + Gerund + Time"),
    ScrambleItem("क्या आप कृपया इसे दोबारा समझा सकते हैं?", "Could you please explain this again", "Polite request: Could you please + V1"),
    ScrambleItem("वह पिछले दो साल से जयपुर में रह रही है।", "She has been living in Jaipur for two years", "Present Perfect Continuous + for duration"),
    ScrambleItem("हमें समय का सम्मान करना चाहिए।", "We should respect our time every day", "Modal 'should' + base verb"),
    ScrambleItem("अगर तुम मेहनत करोगे तो ज़रूर सफल होगे।", "If you work hard you will definitely succeed", "First conditional: If + Present, will + V1"),
    ScrambleItem("मुझे नई चीज़ें सीखना बहुत पसंद है।", "I really enjoy learning new things", "Enjoy + verb-ing (gerund)"),
    ScrambleItem("क्या आपने आज का न्यूज़पेपर पढ़ा?", "Did you read the newspaper today", "Past simple question: Did + subject + V1"),
    ScrambleItem("मैं इस प्रोजेक्ट को कल तक पूरा कर लूँगा।", "I will finish this project by tomorrow", "Future simple + deadline 'by tomorrow'")
)

private val matchMadnessPool = listOf(
    MatchPair("Confident", "आत्मविश्वासी"),
    MatchPair("Achieve", "हासिल करना"),
    MatchPair("Curious", "जिज्ञासु"),
    MatchPair("Improve", "सुधार करना"),
    MatchPair("Honest", "ईमानदार"),
    MatchPair("Patient", "धैर्यवान"),
    MatchPair("Effort", "प्रयास"),
    MatchPair("Habit", "आदत"),
    MatchPair("Fluent", "धाराप्रवाह"),
    MatchPair("Grateful", "आभारी"),
    MatchPair("Solution", "समाधान"),
    MatchPair("Decision", "निर्णय"),
    MatchPair("Opportunity", "अवसर"),
    MatchPair("Consistent", "निरंतर"),
    MatchPair("Clarify", "स्पष्ट करना")
)

@Composable
fun EnglishArcadeSection(
    speechHelper: SpeechHelper?,
    onEarnXp: (Int) -> Unit = {}
) {
    var activeMode by remember { mutableStateOf<EnglishArcadeMode?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (activeMode == null) {
            Text(
                text = "Interactive English Arcade (Play Now)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            EnglishArcadeMode.entries.forEach { mode ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            SoundFxHelper.playClick()
                            activeMode = mode
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, EnglishPrimary.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EnglishTopicThumbnail(topicKey = mode.topicKey, size = 56.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EnglishPrimary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = mode.badge,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EnglishPrimary
                                    )
                                }
                                Text(
                                    text = "NEW v4.0",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EnglishAccent
                                )
                            }
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            // Active Mini-Game Container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, EnglishPrimary.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EnglishTopicThumbnail(topicKey = activeMode!!.topicKey, size = 40.dp)
                            Column {
                                Text(
                                    text = activeMode!!.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Interactive Mini-Game",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EnglishPrimary
                                )
                            }
                        }
                        IconButton(onClick = { activeMode = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close")
                        }
                    }

                    when (activeMode!!) {
                        EnglishArcadeMode.WORD_QUEST -> WordQuestMiniGame(speechHelper, onEarnXp)
                        EnglishArcadeMode.SENTENCE_BUILDER -> SentenceScrambleMiniGame(speechHelper, onEarnXp)
                        EnglishArcadeMode.MATCH_MADNESS -> MatchMadnessMiniGame(speechHelper, onEarnXp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WordQuestMiniGame(
    speechHelper: SpeechHelper?,
    onEarnXp: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var wordIndex by remember { mutableIntStateOf(0) }
    val target = wordleBank[wordIndex % wordleBank.size]
    val guesses = remember(wordIndex) { mutableStateListOf<String>() }
    var currentInput by remember(wordIndex) { mutableStateOf("") }
    var won by remember(wordIndex) { mutableStateOf(false) }
    var lost by remember(wordIndex) { mutableStateOf(false) }
    var showHint by remember(wordIndex) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Guess the 5-letter English word (6 tries)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { showHint = true },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Hint", style = MaterialTheme.typography.labelSmall)
            }
        }

        if (showHint) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = XpAmber.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "Hint: ${target.hint} (${target.hindi})",
                    modifier = Modifier.padding(10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 6x5 Wordle Grid
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in 0 until 6) {
                val wordForRow = when {
                    row < guesses.size -> guesses[row]
                    row == guesses.size -> currentInput
                    else -> ""
                }
                val isSubmitted = row < guesses.size
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (col in 0 until 5) {
                        val ch = wordForRow.getOrNull(col)?.toString() ?: ""
                        val bg = when {
                            !isSubmitted -> if (ch.isNotEmpty()) EnglishPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            target.word[col].toString() == ch -> SuccessGreen
                            target.word.contains(ch) -> XpAmber
                            else -> Color(0xFF64748B)
                        }
                        val fg = if (isSubmitted) Color.White else MaterialTheme.colorScheme.onSurface
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.15f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = fg
                            )
                        }
                    }
                }
            }
        }

        if (won || lost) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (won) SuccessGreen.copy(alpha = 0.14f) else ErrorRed.copy(alpha = 0.12f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (won) "Awesome! Word: ${target.word} (+25 XP)" else "Word was: ${target.word}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (won) SuccessGreen else ErrorRed
                        )
                        IconButton(onClick = { speechHelper?.speak("${target.word}. ${target.example}", 0.9f) }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "Speak", tint = EnglishPrimary)
                        }
                    }
                    Text("Hindi: ${target.hindi}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Example: ${target.example}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { wordIndex++ },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Next Word", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Compact QWERTY Keyboard
            val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                rows.forEachIndexed { rIdx, keys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (rIdx == 2) {
                            Surface(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(40.dp)
                                    .clickable {
                                        if (currentInput.length == 5) {
                                            guesses.add(currentInput)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (currentInput == target.word) {
                                                won = true
                                                SoundFxHelper.playVictory()
                                                onEarnXp(25)
                                            } else if (guesses.size >= 6) {
                                                lost = true
                                                SoundFxHelper.playWrong()
                                            } else {
                                                SoundFxHelper.playClick()
                                            }
                                            currentInput = ""
                                        }
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = if (currentInput.length == 5) EnglishPrimary else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "GO",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (currentInput.length == 5) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        keys.forEach { keyChar ->
                            val letter = keyChar.toString()
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clickable {
                                        if (currentInput.length < 5) {
                                            currentInput += letter
                                            SoundFxHelper.playClick()
                                        }
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = letter, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (rIdx == 2) {
                            Surface(
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(40.dp)
                                    .clickable {
                                        if (currentInput.isNotEmpty()) {
                                            currentInput = currentInput.dropLast(1)
                                        }
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = ErrorRed.copy(alpha = 0.16f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Delete",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceScrambleMiniGame(
    speechHelper: SpeechHelper?,
    onEarnXp: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var qIndex by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    val item = scrambleBank[qIndex % scrambleBank.size]
    val shuffledWords = remember(qIndex) { item.correctSentence.split(" ").shuffled() }
    val chosenIndices = remember(qIndex) { mutableStateListOf<Int>() }
    var checked by remember(qIndex) { mutableStateOf(false) }
    var isCorrect by remember(qIndex) { mutableStateOf(false) }

    val builtSentence = chosenIndices.joinToString(" ") { shuffledWords[it] }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Challenge ${(qIndex % scrambleBank.size) + 1}/${scrambleBank.size}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = EnglishPrimary
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = XpAmber.copy(alpha = 0.20f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = EnglishAccent, modifier = Modifier.size(15.dp))
                    Text("Streak: $streak", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NeuroIndigo.copy(alpha = 0.08f)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Hindi Prompt:", style = MaterialTheme.typography.labelSmall, color = NeuroIndigo, fontWeight = FontWeight.Bold)
                Text(item.hindiPrompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        // Answer drop zone
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(
                1.5.dp,
                when {
                    !checked -> EnglishPrimary.copy(alpha = 0.3f)
                    isCorrect -> SuccessGreen
                    else -> ErrorRed
                }
            )
        ) {
            Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.CenterStart) {
                if (chosenIndices.isEmpty()) {
                    Text(
                        text = "Tap the English word tiles below in exact order...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chosenIndices.forEachIndexed { pos, wordIdx ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EnglishPrimary,
                                modifier = Modifier.clickable(enabled = !checked) {
                                    chosenIndices.removeAt(pos)
                                    SoundFxHelper.playClick()
                                }
                            ) {
                                Text(
                                    text = shuffledWords[wordIdx],
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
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
            shuffledWords.forEachIndexed { idx, word ->
                val isUsed = idx in chosenIndices
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isUsed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isUsed) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.clickable(enabled = !isUsed && !checked) {
                        chosenIndices.add(idx)
                        SoundFxHelper.playClick()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                ) {
                    Text(
                        text = word,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = if (isUsed) Color.Transparent else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (!checked) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { chosenIndices.clear() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Clear")
                }
                Button(
                    onClick = {
                        checked = true
                        isCorrect = builtSentence.equals(item.correctSentence, ignoreCase = true)
                        if (isCorrect) {
                            streak++
                            SoundFxHelper.playCorrect()
                            onEarnXp(15)
                            speechHelper?.speak(item.correctSentence, 0.92f)
                        } else {
                            streak = 0
                            SoundFxHelper.playWrong()
                        }
                    },
                    enabled = chosenIndices.size == shuffledWords.size,
                    modifier = Modifier.weight(2f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                ) {
                    Text("Check Sentence", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isCorrect) SuccessGreen.copy(alpha = 0.14f) else ErrorRed.copy(alpha = 0.12f)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isCorrect) "Perfect! (+15 XP)" else "Correct: ${item.correctSentence}",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isCorrect) SuccessGreen else ErrorRed
                    )
                    Text("Rule: ${item.tip}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { qIndex++ },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                    ) {
                        Text("Next Sentence", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchMadnessMiniGame(
    speechHelper: SpeechHelper?,
    onEarnXp: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var round by remember { mutableIntStateOf(0) }
    val activePairs = remember(round) { matchMadnessPool.shuffled().take(5) }
    val leftWords = remember(round) { activePairs.map { it.english }.shuffled() }
    val rightMeanings = remember(round) { activePairs.map { it.hindi }.shuffled() }

    var selectedLeft by remember(round) { mutableStateOf<String?>(null) }
    var matchedEnglish by remember(round) { mutableStateOf(setOf<String>()) }
    var wrongFlash by remember(round) { mutableStateOf<String?>(null) }
    var combo by remember(round) { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    LaunchedEffect(wrongFlash) {
        if (wrongFlash != null) {
            delay(450)
            wrongFlash = null
        }
    }

    val allMatched = matchedEnglish.size == activePairs.size

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tap English + matching Hindi", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = EnglishPrimary.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "Score: $score • ${combo}x",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = EnglishPrimary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                leftWords.forEach { eng ->
                    val isDone = eng in matchedEnglish
                    val isSel = selectedLeft == eng
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isDone) {
                                selectedLeft = eng
                                SoundFxHelper.playClick()
                                speechHelper?.speak(eng, 0.95f)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isDone -> SuccessGreen.copy(alpha = 0.15f)
                            isSel -> EnglishPrimary
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        },
                        border = BorderStroke(1.2.dp, if (isSel) EnglishPrimary else Color.Transparent)
                    ) {
                        Text(
                            text = eng,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isDone -> SuccessGreen
                                isSel -> Color.White
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rightMeanings.forEach { hin ->
                    val ownerEng = activePairs.first { it.hindi == hin }.english
                    val isDone = ownerEng in matchedEnglish
                    val isWrong = wrongFlash == hin
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isDone && selectedLeft != null) {
                                val left = selectedLeft ?: return@clickable
                                if (ownerEng == left) {
                                    matchedEnglish = matchedEnglish + left
                                    selectedLeft = null
                                    combo++
                                    score += 10 * combo.coerceAtMost(3)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (matchedEnglish.size == activePairs.size) {
                                        SoundFxHelper.playVictory()
                                        onEarnXp(20)
                                    } else {
                                        SoundFxHelper.playCorrect()
                                    }
                                } else {
                                    wrongFlash = hin
                                    combo = 0
                                    SoundFxHelper.playWrong()
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isDone -> SuccessGreen.copy(alpha = 0.15f)
                            isWrong -> ErrorRed.copy(alpha = 0.20f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        }
                    ) {
                        Text(
                            text = hin,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isDone -> SuccessGreen
                                isWrong -> ErrorRed
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }

        if (allMatched) {
            Button(
                onClick = { round++ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Round Cleared! Play Next Board (+20 XP)", fontWeight = FontWeight.Bold)
            }
        }
    }
}
