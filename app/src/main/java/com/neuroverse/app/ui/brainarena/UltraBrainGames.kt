package com.neuroverse.app.ui.brainarena

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SoundFxHelper
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

/**
 * 1. CHESS KNIGHT PATH — Spatial Planning & Foresight (5x5 Interactive Board)
 */
@Composable
fun ChessKnightPathAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, done: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correct: Int, total: Int, elapsedMs: Long) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val totalRounds = 4
    val startTime = remember { System.currentTimeMillis() }

    data class KnightBoard(val start: Pair<Int, Int>, val target: Pair<Int, Int>, val parMoves: Int)
    val boards = remember(level) {
        listOf(
            KnightBoard(0 to 0, 2 to 1, 1),
            KnightBoard(0 to 0, 3 to 3, 2),
            KnightBoard(4 to 0, 1 to 4, 3),
            KnightBoard(0 to 4, 4 to 1, 3)
        )
    }

    var round by remember { mutableIntStateOf(0) }
    var knightPos by remember(round) { mutableStateOf(boards[round].start) }
    var moves by remember(round) { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val target = boards[round].target
    val par = boards[round].parMoves

    fun isLegalKnightMove(from: Pair<Int, Int>, to: Pair<Int, Int>): Boolean {
        val dr = abs(from.first - to.first)
        val dc = abs(from.second - to.second)
        return (dr == 2 && dc == 1) || (dr == 1 && dc == 2)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Chess Knight Path • Board ${round + 1}/$totalRounds", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                    Text("Move ♞ in L-shapes to capture ♛ (Par: $par moves)", color = Color(0xFFCBD5E1), style = MaterialTheme.typography.labelSmall)
                }
                Text("Moves: $moves", color = XpAmber, fontWeight = FontWeight.ExtraBold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (r in 0 until 5) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until 5) {
                        val pos = r to c
                        val isKnight = pos == knightPos
                        val isTarget = pos == target
                        val isLegal = isLegalKnightMove(knightPos, pos)
                        val isDark = (r + c) % 2 == 1
                        val bg = when {
                            isKnight -> NeuroIndigo
                            isTarget -> XpAmber
                            isLegal -> SuccessGreen.copy(alpha = 0.28f)
                            isDark -> Color(0xFF334155)
                            else -> Color(0xFFE2E8F0)
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !finished && !isPaused && isLegal) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    knightPos = pos
                                    moves++
                                    if (pos == target) {
                                        val bonus = if (moves <= par) 120 else 75
                                        score += bonus
                                        correct++
                                        SoundFxHelper.playCorrect()
                                        onLiveScoreChanged(score, round + 1, totalRounds)
                                        if (round + 1 >= totalRounds) {
                                            finished = true
                                            SoundFxHelper.playVictory()
                                            onGameComplete(score, correct, totalRounds, System.currentTimeMillis() - startTime)
                                        } else {
                                            round++
                                        }
                                    } else {
                                        SoundFxHelper.playClick()
                                    }
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = BorderStroke(if (isLegal) 2.dp else 0.dp, if (isLegal) SuccessGreen else Color.Transparent)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = when {
                                        isKnight -> "♞"
                                        isTarget -> "♛"
                                        isLegal -> "•"
                                        else -> ""
                                    },
                                    fontSize = 24.sp,
                                    color = if (isKnight || isTarget) Color.White else SuccessGreen,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2. MEMORY PALACE: FACE-NAME RECALL — Real-Life Associative Memory Trainer
 */
@Composable
fun MemoryPalaceFaceNameAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, done: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correct: Int, total: Int, elapsedMs: Long) -> Unit
) {
    data class Persona(val name: String, val job: String, val city: String, val color: Color)
    val pool = remember {
        listOf(
            Persona("Aarav", "Architect", "Jaipur", Color(0xFF4F46E5)),
            Persona("Meera", "Surgeon", "Pune", Color(0xFF059669)),
            Persona("Kabir", "Pilot", "Kochi", Color(0xFFD97706)),
            Persona("Ananya", "Scientist", "Bengaluru", Color(0xFFDB2777)),
            Persona("Rohan", "Musician", "Shimla", Color(0xFF0284C7)),
            Persona("Diya", "Chef", "Udaipur", Color(0xFF7C3AED))
        ).shuffled().take(4)
    }

    val startTime = remember { System.currentTimeMillis() }
    var isMemorizing by remember { mutableStateOf(true) }
    var secondsLeft by remember { mutableIntStateOf(8) }
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(isMemorizing, isPaused) {
        if (isMemorizing && !isPaused) {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
            isMemorizing = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isMemorizing) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NeuroIndigo)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Memory Palace • Memorize Personas (${secondsLeft}s)", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text("Link each person's Name, Profession, and City visually!", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                }
            }
            pool.forEach { p ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, p.color.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(p.color),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
                        }
                        Column {
                            Text(p.name, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                            Text("${p.job} • from ${p.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Button(
                onClick = { isMemorizing = false },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("I'm Ready! Start Recall", fontWeight = FontWeight.Bold)
            }
        } else {
            val target = pool[qIndex]
            val askCity = qIndex % 2 == 1
            val prompt = if (askCity) "Which city is ${target.name} (${target.job}) from?" else "What is ${target.name}'s profession?"
            val options = remember(qIndex) {
                pool.map { if (askCity) it.city else it.job }.shuffled()
            }
            val rightAns = if (askCity) target.city else target.job

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = target.color.copy(alpha = 0.14f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Recall ${qIndex + 1} / ${pool.size}", style = MaterialTheme.typography.labelMedium, color = target.color, fontWeight = FontWeight.Bold)
                    Text(prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                }
            }

            options.forEach { opt ->
                Button(
                    onClick = {
                        if (finished) return@Button
                        if (opt == rightAns) {
                            score += 90
                            correct++
                            SoundFxHelper.playCorrect()
                        } else {
                            SoundFxHelper.playWrong()
                        }
                        val next = qIndex + 1
                        onLiveScoreChanged(score, next, pool.size)
                        if (next >= pool.size) {
                            finished = true
                            SoundFxHelper.playVictory()
                            onGameComplete(score, correct, pool.size, System.currentTimeMillis() - startTime)
                        } else {
                            qIndex = next
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(opt, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * 3. RAVEN IQ PATTERN MATRIX — Pure Fluid Intelligence 3x3 Visual Progression
 */
@Composable
fun RavenIqMatrixAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, done: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correct: Int, total: Int, elapsedMs: Long) -> Unit
) {
    data class MatrixPuzzle(val grid: List<String>, val answer: String, val options: List<String>, val rule: String)
    val puzzles = remember {
        listOf(
            MatrixPuzzle(listOf("●", "●●", "●●●", "▲", "▲▲", "▲▲▲", "■", "■■", "?"), "■■■", listOf("■", "■■", "■■■", "●●●"), "Each row increases count: 1 → 2 → 3"),
            MatrixPuzzle(listOf("▲", "■", "●", "■", "●", "▲", "●", "▲", "?"), "■", listOf("▲", "■", "●", "◆"), "Latin Square: every row & column has ▲, ■, ● once"),
            MatrixPuzzle(listOf("2", "4", "6", "3", "6", "9", "5", "10", "?"), "15", listOf("12", "15", "20", "25"), "Col 1 + Col 2 = Col 3"),
            MatrixPuzzle(listOf("↑", "→", "↓", "→", "↓", "←", "↓", "←", "?"), "↑", listOf("↑", "→", "↓", "←"), "Each step rotates 90° clockwise"),
            MatrixPuzzle(listOf("★", "★★", "★★★", "★☆", "★★☆", "★★★☆", "★☆☆", "★★☆☆", "?"), "★★★☆☆", listOf("★★☆☆", "★★★☆☆", "★★★☆", "★☆☆☆"), "Stars increase across; hollow stars increase down")
        )
    }

    val startTime = remember { System.currentTimeMillis() }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val p = puzzles[idx]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Raven IQ Matrix • Puzzle ${idx + 1}/${puzzles.size}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0..2) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0..2) {
                        val cell = p.grid[r * 3 + c]
                        val isMissing = cell == "?"
                        Surface(
                            modifier = Modifier.weight(1f).aspectRatio(1.3f),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isMissing) XpAmber.copy(alpha = 0.22f) else Color(0xFF0F172A),
                            border = BorderStroke(1.5.dp, if (isMissing) XpAmber else NeuroCyan.copy(alpha = 0.4f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = cell,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMissing) XpAmber else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            p.options.forEach { opt ->
                Button(
                    onClick = {
                        if (finished) return@Button
                        if (opt == p.answer) {
                            score += 100
                            correct++
                            SoundFxHelper.playCorrect()
                        } else {
                            SoundFxHelper.playWrong()
                        }
                        val next = idx + 1
                        onLiveScoreChanged(score, next, puzzles.size)
                        if (next >= puzzles.size) {
                            finished = true
                            SoundFxHelper.playVictory()
                            onGameComplete(score, correct, puzzles.size, System.currentTimeMillis() - startTime)
                        } else {
                            idx = next
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrainPrimary)
                ) {
                    Text(opt, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }
    }
}

/**
 * 4. SPLIT-SCREEN MULTITASK DASH — Executive Control Dual-Rule Switcher
 */
@Composable
fun SplitScreenMultitaskAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, done: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correct: Int, total: Int, elapsedMs: Long) -> Unit
) {
    val totalRounds = 10
    val startTime = remember { System.currentTimeMillis() }

    data class DualCard(val topActive: Boolean, val number: Int, val vowelLetter: Char)
    fun nextCard(): DualCard {
        val letters = listOf('A', 'E', 'I', 'O', 'U', 'B', 'K', 'M', 'R', 'T')
        return DualCard(Random.nextBoolean(), Random.nextInt(10, 99), letters.random())
    }

    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var card by remember { mutableStateOf(nextCard()) }
    var finished by remember { mutableStateOf(false) }

    val isYes = if (card.topActive) (card.number % 2 == 0) else (card.vowelLetter in setOf('A', 'E', 'I', 'O', 'U'))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Split-Screen Multitask • Round ${round + 1}/$totalRounds", fontWeight = FontWeight.ExtraBold)

        // TOP PANEL: NUMBER RULE
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = if (card.topActive) Color(0xFF1E3A8A) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            border = BorderStroke(if (card.topActive) 2.5.dp else 1.dp, if (card.topActive) NeuroCyan else Color.Transparent)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TOP RULE: Is the Number EVEN?", color = if (card.topActive) Color(0xFFBAE6FD) else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                Text(
                    text = if (card.topActive) card.number.toString() else "—",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (card.topActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // BOTTOM PANEL: LETTER RULE
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = if (!card.topActive) Color(0xFF065F46) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            border = BorderStroke(if (!card.topActive) 2.5.dp else 1.dp, if (!card.topActive) SuccessGreen else Color.Transparent)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("BOTTOM RULE: Is the Letter a VOWEL?", color = if (!card.topActive) Color(0xFFA7F3D0) else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                Text(
                    text = if (!card.topActive) card.vowelLetter.toString() else "—",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (!card.topActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    if (finished) return@Button
                    if (isYes) { score += 55; correct++; SoundFxHelper.playCorrect() } else SoundFxHelper.playWrong()
                    val next = round + 1
                    onLiveScoreChanged(score, next, totalRounds)
                    if (next >= totalRounds) {
                        finished = true; SoundFxHelper.playVictory()
                        onGameComplete(score, correct, totalRounds, System.currentTimeMillis() - startTime)
                    } else { round = next; card = nextCard() }
                },
                modifier = Modifier.weight(1f).height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) { Text("YES", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) }

            Button(
                onClick = {
                    if (finished) return@Button
                    if (!isYes) { score += 55; correct++; SoundFxHelper.playCorrect() } else SoundFxHelper.playWrong()
                    val next = round + 1
                    onLiveScoreChanged(score, next, totalRounds)
                    if (next >= totalRounds) {
                        finished = true; SoundFxHelper.playVictory()
                        onGameComplete(score, correct, totalRounds, System.currentTimeMillis() - startTime)
                    } else { round = next; card = nextCard() }
                },
                modifier = Modifier.weight(1f).height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
            ) { Text("NO", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) }
        }
    }
}

/**
 * 5. MENTAL SPEED READING PACER (RSVP 200 → 500 WPM)
 */
@Composable
fun SpeedReadingPacerAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, done: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correct: Int, total: Int, elapsedMs: Long) -> Unit
) {
    val passage = "Neuroplasticity is the brain's remarkable ability to reorganize itself by forming fresh neural connections throughout life. Practicing focused speed reading for just five minutes daily trains your eyes to stop subvocalizing and process whole ideas twice as fast."
    val words = remember { passage.split(" ") }
    val startTime = remember { System.currentTimeMillis() }

    var wpm by remember { mutableIntStateOf(260) }
    var isRunning by remember { mutableStateOf(false) }
    var wordIdx by remember { mutableIntStateOf(0) }
    var showQuiz by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, wordIdx, wpm, isPaused) {
        if (isRunning && !isPaused && !showQuiz) {
            val msPerWord = (60_000L / wpm.coerceAtLeast(150))
            delay(msPerWord)
            if (wordIdx + 1 < words.size) {
                wordIdx++
            } else {
                isRunning = false
                showQuiz = true
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (!showQuiz) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("RSVP Speed Pacer", fontWeight = FontWeight.ExtraBold)
                Text("$wpm WPM", color = BrainPrimary, fontWeight = FontWeight.ExtraBold)
            }
            Slider(
                value = wpm.toFloat(),
                onValueChange = { wpm = it.toInt() },
                valueRange = 200f..500f,
                enabled = !isRunning
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isRunning) words[wordIdx] else "Tap Start to Read at $wpm WPM",
                        fontSize = if (isRunning) 32.sp else 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isRunning) Color.White else NeuroCyan,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (wordIdx.toFloat() / words.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
            )
            Button(
                onClick = {
                    wordIdx = 0
                    isRunning = true
                },
                enabled = !isRunning,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Start Speed Reading Sprint", fontWeight = FontWeight.ExtraBold)
            }
        } else {
            val qOpts = listOf(
                "Sleeping 12 hours a day",
                "Forming fresh neural connections throughout life",
                "Reading only backwards",
                "Memorizing phone numbers"
            )
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Comprehension Check ($wpm WPM)", color = BrainPrimary, fontWeight = FontWeight.Bold)
                    Text("According to the passage, what is neuroplasticity?", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                }
            }
            qOpts.forEachIndexed { idx, opt ->
                Button(
                    onClick = {
                        if (finished) return@Button
                        finished = true
                        val ok = idx == 1
                        val sc = if (ok) wpm else 60
                        if (ok) SoundFxHelper.playVictory() else SoundFxHelper.playWrong()
                        onLiveScoreChanged(sc, 1, 1)
                        onGameComplete(sc, if (ok) 1 else 0, 1, System.currentTimeMillis() - startTime)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(opt, modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}
