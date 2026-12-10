package com.neuroverse.app.ui.brainarena

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import kotlin.random.Random

/**
 * 1. SIMON NEON PULSE — Working Memory Arcade
 * Watch the glowing 4-pad neon sequence, then repeat it cleanly!
 */
@Composable
fun SimonNeonPulseAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, done: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correct: Int, total: Int, elapsedMs: Long) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val totalRounds = 5
    val baseSeqLen = (3 + (level / 200)).coerceIn(3, 6)
    val startTime = remember { System.currentTimeMillis() }

    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correctRounds by remember { mutableIntStateOf(0) }
    var sequence by remember { mutableStateOf(List(baseSeqLen) { Random.nextInt(4) }) }
    var isShowingSequence by remember { mutableStateOf(true) }
    var litPad by remember { mutableIntStateOf(-1) }
    var inputIndex by remember { mutableIntStateOf(0) }
    var statusBanner by remember { mutableStateOf("Watch the neon pattern...") }
    var finished by remember { mutableStateOf(false) }

    val padColors = listOf(
        Color(0xFF4F46E5) to "NEON BLUE",
        Color(0xFF10B981) to "EMERALD",
        Color(0xFFF59E0B) to "AMBER",
        Color(0xFFEC4899) to "MAGENTA"
    )

    LaunchedEffect(round, isPaused, finished) {
        if (finished || isPaused) return@LaunchedEffect
        val len = (baseSeqLen + round).coerceAtMost(8)
        val seq = List(len) { Random.nextInt(4) }
        sequence = seq
        inputIndex = 0
        isShowingSequence = true
        statusBanner = "Round ${round + 1}/$totalRounds • Memorize ${seq.size} pulses..."
        onLiveScoreChanged(score, round, totalRounds)
        delay(550)
        for (pad in seq) {
            litPad = pad
            SoundFxHelper.playClick()
            delay(460)
            litPad = -1
            delay(210)
        }
        isShowingSequence = false
        statusBanner = "Your turn! Tap ${seq.size} pads in exact order"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.TouchApp, contentDescription = null, tint = Color(0xFF38BDF8))
                    Text(
                        text = statusBanner,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${inputIndex}/${sequence.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = XpAmber,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // 2x2 Neon Pads
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (r in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (c in 0..1) {
                        val padIdx = r * 2 + c
                        val (baseColor, label) = padColors[padIdx]
                        val isLit = litPad == padIdx
                        val scale by animateFloatAsState(
                            targetValue = if (isLit) 1.05f else 1f,
                            animationSpec = tween(140),
                            label = "padScale"
                        )
                        val padBg by animateColorAsState(
                            targetValue = if (isLit) baseColor else baseColor.copy(alpha = 0.28f),
                            animationSpec = tween(140),
                            label = "padColor"
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.25f)
                                .scale(scale)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(enabled = !isShowingSequence && !finished && !isPaused) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val expected = sequence.getOrNull(inputIndex)
                                    if (padIdx == expected) {
                                        SoundFxHelper.playCorrect()
                                        litPad = padIdx
                                        inputIndex++
                                        score += 25
                                        if (inputIndex >= sequence.size) {
                                            correctRounds++
                                            score += 80
                                            if (round + 1 >= totalRounds) {
                                                finished = true
                                                SoundFxHelper.playVictory()
                                                onLiveScoreChanged(score, totalRounds, totalRounds)
                                                onGameComplete(score, correctRounds, totalRounds, System.currentTimeMillis() - startTime)
                                            } else {
                                                round++
                                            }
                                        }
                                    } else {
                                        SoundFxHelper.playWrong()
                                        statusBanner = "Missed! Advancing to next pattern..."
                                        if (round + 1 >= totalRounds) {
                                            finished = true
                                            onLiveScoreChanged(score, totalRounds, totalRounds)
                                            onGameComplete(score, correctRounds, totalRounds, System.currentTimeMillis() - startTime)
                                        } else {
                                            round++
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(22.dp),
                            color = padBg,
                            border = BorderStroke(
                                width = if (isLit) 3.dp else 1.5.dp,
                                color = if (isLit) Color.White else baseColor.copy(alpha = 0.7f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    color = if (isLit) Color.White else baseColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleSmall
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
 * 2. EQUATION BLITZ — Mathematical Reasoning & Speed Arcade
 * 12 rapid mental math rounds with live combo flame multiplier!
 */
@Composable
fun EquationBlitzAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, done: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correct: Int, total: Int, elapsedMs: Long) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val totalRounds = 12
    val startTime = remember { System.currentTimeMillis() }

    data class MathQ(val expr: String, val answer: Int, val options: List<Int>)

    fun nextMathQ(lvl: Int): MathQ {
        val maxVal = (12 + (lvl / 15)).coerceAtMost(95)
        val op = Random.nextInt(3)
        val (expr, ans) = when (op) {
            0 -> {
                val a = Random.nextInt(4, maxVal)
                val b = Random.nextInt(3, maxVal)
                "$a + $b = ?" to (a + b)
            }
            1 -> {
                val a = Random.nextInt(12, maxVal + 15)
                val b = Random.nextInt(3, a)
                "$a − $b = ?" to (a - b)
            }
            else -> {
                val a = Random.nextInt(3, (9 + lvl / 120).coerceAtMost(16))
                val b = Random.nextInt(3, 12)
                "$a × $b = ?" to (a * b)
            }
        }
        val opts = mutableSetOf(ans)
        while (opts.size < 4) {
            val delta = listOf(-10, -5, -3, -2, -1, 1, 2, 3, 5, 10).random()
            val candidate = (ans + delta).coerceAtLeast(1)
            opts.add(candidate)
        }
        return MathQ(expr, ans, opts.shuffled())
    }

    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var currentQ by remember { mutableStateOf(nextMathQ(level)) }
    var flashColor by remember { mutableStateOf<Color?>(null) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(flashColor) {
        if (flashColor != null) {
            delay(220)
            flashColor = null
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Equation ${round + 1} / $totalRounds",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (streak >= 3) XpAmber.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (streak >= 3) Color(0xFFEA580C) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${streak}x Streak",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (round.toFloat() / totalRounds).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = BrainPrimary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            if (flashColor != null) listOf(flashColor!!, flashColor!!.copy(alpha = 0.8f))
                            else listOf(Color(0xFF1E3A8A), Color(0xFF4F46E5))
                        )
                    )
                    .padding(vertical = 32.dp, horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentQ.expr,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 2x2 Turbo Answer Pads
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0..1) {
                        val opt = currentQ.options[r * 2 + c]
                        Button(
                            onClick = {
                                if (finished || isPaused) return@Button
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (opt == currentQ.answer) {
                                    streak++
                                    correct++
                                    val mult = when {
                                        streak >= 6 -> 3
                                        streak >= 3 -> 2
                                        else -> 1
                                    }
                                    score += 40 * mult
                                    flashColor = SuccessGreen
                                    SoundFxHelper.playCorrect()
                                } else {
                                    streak = 0
                                    flashColor = ErrorRed
                                    SoundFxHelper.playWrong()
                                }
                                val nextR = round + 1
                                onLiveScoreChanged(score, nextR, totalRounds)
                                if (nextR >= totalRounds) {
                                    finished = true
                                    SoundFxHelper.playVictory()
                                    onGameComplete(score, correct, totalRounds, System.currentTimeMillis() - startTime)
                                } else {
                                    round = nextR
                                    currentQ = nextMathQ(level)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.5.dp, BrainPrimary.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = opt.toString(),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3. DUAL N-BACK PRO — Scientific Fluid Intelligence & Working Memory Trainer
 * Track both the glowing 3x3 position AND the displayed letter N steps back!
 */
@Composable
fun DualNBackProAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, done: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correct: Int, total: Int, elapsedMs: Long) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val nBack = if (level >= 400) 2 else 1
    val totalTrials = 12
    val letters = listOf("A", "K", "M", "R", "S", "T")
    val startTime = remember { System.currentTimeMillis() }

    data class NBackTrial(val cell: Int, val letter: String)

    val trials = remember(level) {
        val list = mutableListOf<NBackTrial>()
        for (i in 0 until totalTrials) {
            val matchPos = i >= nBack && Random.nextFloat() < 0.38f
            val matchLet = i >= nBack && Random.nextFloat() < 0.38f
            val cell = if (matchPos) list[i - nBack].cell else Random.nextInt(9)
            val letter = if (matchLet) list[i - nBack].letter else letters.random()
            list.add(NBackTrial(cell, letter))
        }
        list
    }

    var trialIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correctHits by remember { mutableIntStateOf(0) }
    var posTappedThisTrial by remember(trialIndex) { mutableStateOf(false) }
    var letTappedThisTrial by remember(trialIndex) { mutableStateOf(false) }
    var feedbackMsg by remember { mutableStateOf("Memorize first $nBack step(s)...") }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(trialIndex, isPaused, finished) {
        if (finished || isPaused) return@LaunchedEffect
        onLiveScoreChanged(score, trialIndex, totalTrials)
        delay(2300)
        // Evaluate missed matches at end of trial
        if (trialIndex >= nBack) {
            val cur = trials[trialIndex]
            val prev = trials[trialIndex - nBack]
            val posMatch = cur.cell == prev.cell
            val letMatch = cur.letter == prev.letter
            if (!posMatch && !posTappedThisTrial && !letMatch && !letTappedThisTrial) {
                correctHits++
                score += 20
            }
        }
        if (trialIndex + 1 >= totalTrials) {
            finished = true
            SoundFxHelper.playVictory()
            onLiveScoreChanged(score, totalTrials, totalTrials)
            onGameComplete(score, correctHits.coerceAtMost(totalTrials), totalTrials, System.currentTimeMillis() - startTime)
        } else {
            trialIndex++
            feedbackMsg = if (trialIndex >= nBack) "Match with $nBack step(s) ago?" else "Memorize..."
        }
    }

    val currentTrial = trials[trialIndex]

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Psychology, contentDescription = null, tint = NeuroCyan)
                    Column {
                        Text("Dual $nBack-Back IQ Trainer", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                        Text(feedbackMsg, color = Color(0xFFCBD5E1), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text(
                    text = "${trialIndex + 1}/$totalTrials",
                    color = XpAmber,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        // 3x3 Spatial Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val isActive = currentTrial.cell == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.25f),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isActive) NeuroIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.5.dp, if (isActive) NeuroCyan else Color.Transparent)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isActive) {
                                    Text(
                                        text = currentTrial.letter,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dual Action Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (trialIndex < nBack || posTappedThisTrial || finished) return@Button
                    posTappedThisTrial = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val isMatch = trials[trialIndex].cell == trials[trialIndex - nBack].cell
                    if (isMatch) {
                        score += 65
                        correctHits++
                        feedbackMsg = "Position Match! +65"
                        SoundFxHelper.playCorrect()
                    } else {
                        feedbackMsg = "No Position Match"
                        SoundFxHelper.playWrong()
                    }
                },
                enabled = trialIndex >= nBack && !posTappedThisTrial,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeuroIndigo)
            ) {
                Text("POSITION MATCH", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }

            Button(
                onClick = {
                    if (trialIndex < nBack || letTappedThisTrial || finished) return@Button
                    letTappedThisTrial = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val isMatch = trials[trialIndex].letter == trials[trialIndex - nBack].letter
                    if (isMatch) {
                        score += 65
                        correctHits++
                        feedbackMsg = "Letter Match! +65"
                        SoundFxHelper.playCorrect()
                    } else {
                        feedbackMsg = "No Letter Match"
                        SoundFxHelper.playWrong()
                    }
                },
                enabled = trialIndex >= nBack && !letTappedThisTrial,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488))
            ) {
                Text("LETTER MATCH", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
    }
}
