package com.neuroverse.app.ui.brainarena

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

// ============================================================================
// 4. FLIP PAIR MEMORY (Lumosity "Memory Match" 3D Card-Pair Flip Grid)
// ============================================================================

private data class PairCardItem(
    val uid: Int,
    val symbol: String,
    val color: Color,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
fun CardPairFlipAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, completed: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correctCount: Int, totalPairs: Int, elapsedMs: Long) -> Unit
) {
    val pairCount = remember(level) { if (level >= 120) 8 else 6 }
    val cols = 4
    val rows = remember(pairCount) { (pairCount * 2) / cols }

    val symbolPalette = remember {
        listOf(
            "★" to Color(0xFF4F46E5),
            "◆" to Color(0xFF0284C7),
            "▲" to Color(0xFF059669),
            "●" to Color(0xFFDC2626),
            "⬢" to Color(0xFFD97706),
            "✦" to Color(0xFFDB2777),
            "⚡" to Color(0xFF7C3AED),
            "☾" to Color(0xFF0891B2)
        )
    }

    val cards = remember(level) {
        val chosen = symbolPalette.take(pairCount)
        val raw = (chosen + chosen).shuffled().mapIndexed { idx, (sym, col) ->
            PairCardItem(uid = idx, symbol = sym, color = col)
        }
        mutableStateListOf<PairCardItem>().apply { addAll(raw) }
    }

    var firstIdx by remember { mutableIntStateOf(-1) }
    var secondIdx by remember { mutableIntStateOf(-1) }
    var isChecking by remember { mutableStateOf(false) }
    var matchedPairs by remember { mutableIntStateOf(0) }
    var moves by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Tap two cosmic cards to flip and find matching pairs!") }
    val startMs = remember { System.currentTimeMillis() }

    LaunchedEffect(isChecking) {
        if (isChecking && firstIdx >= 0 && secondIdx >= 0) {
            val c1 = cards[firstIdx]
            val c2 = cards[secondIdx]
            if (c1.symbol == c2.symbol) {
                delay(240L)
                cards[firstIdx] = c1.copy(isMatched = true, isFaceUp = true)
                cards[secondIdx] = c2.copy(isMatched = true, isFaceUp = true)
                matchedPairs += 1
                streak += 1
                val pts = 120 + (streak * 25)
                score += pts
                statusText = "MATCH! +$pts pts (Streak x$streak)"
                onLiveScoreChanged(score, matchedPairs, pairCount)
                firstIdx = -1
                secondIdx = -1
                isChecking = false
                if (matchedPairs >= pairCount) {
                    delay(420L)
                    onGameComplete(score, pairCount, pairCount, System.currentTimeMillis() - startMs)
                }
            } else {
                delay(650L)
                cards[firstIdx] = c1.copy(isFaceUp = false)
                cards[secondIdx] = c2.copy(isFaceUp = false)
                streak = 0
                statusText = "Not a match — remember their spots!"
                firstIdx = -1
                secondIdx = -1
                isChecking = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusText,
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                if (streak >= 2) {
                    Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFF59E0B).copy(alpha = 0.22f)) {
                        Text(
                            text = "🔥 x$streak",
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        LinearProgressIndicator(
            progress = { (matchedPairs.toFloat() / pairCount.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = Color(0xFF10B981)
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        val card = cards[idx]
                        val flipped = card.isFaceUp || card.isMatched
                        val rotY by animateFloatAsState(
                            targetValue = if (flipped) 180f else 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "pair_rot_$idx"
                        )
                        val tileScale by animateFloatAsState(
                            targetValue = if (card.isMatched) 0.96f else 1f,
                            animationSpec = tween(180),
                            label = "pair_scale_$idx"
                        )
                        Surface(
                            onClick = {
                                if (!isPaused && !isChecking && !card.isFaceUp && !card.isMatched) {
                                    cards[idx] = card.copy(isFaceUp = true)
                                    if (firstIdx < 0) {
                                        firstIdx = idx
                                    } else {
                                        secondIdx = idx
                                        moves += 1
                                        isChecking = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.82f)
                                .scale(tileScale)
                                .graphicsLayer {
                                    rotationY = rotY
                                    cameraDistance = 12f * density
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (rotY > 90f) card.color else Color(0xFF1E1B4B),
                            border = BorderStroke(
                                width = if (card.isMatched) 2.5.dp else 1.5.dp,
                                color = if (card.isMatched) Color(0xFF34D399) else Color(0xFF6366F1)
                            ),
                            shadowElevation = 4.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (rotY > 90f) {
                                    Text(
                                        text = card.symbol,
                                        fontSize = 32.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.graphicsLayer { rotationY = 180f }
                                    )
                                } else {
                                    Text(
                                        text = "✦",
                                        fontSize = 22.sp,
                                        color = Color(0xFF38BDF8).copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Pairs Found: $matchedPairs / $pairCount  •  Moves: $moves",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ============================================================================
// 5. SKY FLOCK FOCUS (Lumosity "Lost in Migration" Animated Flying Birds)
// ============================================================================

private enum class FlockDir { UP, DOWN, LEFT, RIGHT }

private data class FlockRound(
    val centerDir: FlockDir,
    val outerDir: FlockDir,
    val centerXNorm: Float,
    val centerYNorm: Float
)

private fun nextFlockRound(): FlockRound {
    val all = FlockDir.entries
    val center = all[Random.nextInt(all.size)]
    val outer = if (Random.nextFloat() < 0.72f) {
        all.filter { it != center }.random()
    } else {
        center
    }
    return FlockRound(
        centerDir = center,
        outerDir = outer,
        centerXNorm = 0.34f + Random.nextFloat() * 0.32f,
        centerYNorm = 0.34f + Random.nextFloat() * 0.32f
    )
}

@Composable
fun SkyFlockAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, completed: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correctCount: Int, totalRounds: Int, elapsedMs: Long) -> Unit
) {
    val totalRounds = remember(level) { (10 + (level / 80)).coerceIn(10, 16) }
    var roundIdx by remember { mutableIntStateOf(0) }
    var currentFlock by remember { mutableStateOf(nextFlockRound()) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var wingPhase by remember { mutableFloatStateOf(0f) }
    var feedback by remember { mutableStateOf("Tap the direction the GOLDEN center bird is facing!") }
    var feedbackColor by remember { mutableStateOf(Color(0xFF38BDF8)) }
    var finished by remember { mutableStateOf(false) }
    val startMs = remember { System.currentTimeMillis() }

    LaunchedEffect(isPaused, finished) {
        while (!finished) {
            delay(16L)
            if (!isPaused) {
                wingPhase = (wingPhase + 0.14f) % 6.28318f
            }
        }
    }

    fun answerDir(chosen: FlockDir) {
        if (finished || isPaused) return
        val hit = chosen == currentFlock.centerDir
        roundIdx += 1
        if (hit) {
            correctCount += 1
            streak += 1
            val pts = 95 + (streak * 15)
            score += pts
            feedback = "SHARP FOCUS! +$pts pts (Streak x$streak)"
            feedbackColor = Color(0xFF10B981)
        } else {
            streak = 0
            feedback = "Watch the GOLDEN center bird only!"
            feedbackColor = Color(0xFFEF4444)
        }
        onLiveScoreChanged(score, roundIdx, totalRounds)
        if (roundIdx >= totalRounds) {
            finished = true
            onGameComplete(score, correctCount, totalRounds, System.currentTimeMillis() - startMs)
        } else {
            currentFlock = nextFlockRound()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.dp, feedbackColor.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(feedback, color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                if (streak >= 2) {
                    Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFF59E0B).copy(alpha = 0.22f)) {
                        Text(
                            text = "🔥 x$streak",
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, Color(0xFF334155))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0284C7))
                    )
                )

                val cx = w * currentFlock.centerXNorm
                val cy = h * currentFlock.centerYNorm + sin(wingPhase) * 6f
                val spread = minOf(w, h) * 0.22f
                val flap = sin(wingPhase * 1.6f) * 5f

                fun drawBird(pos: Offset, dir: FlockDir, color: Color, isCenter: Boolean) {
                    val s = if (isCenter) 24f else 19f
                    if (isCenter) {
                        drawCircle(color = color.copy(alpha = 0.25f), radius = 34f, center = pos)
                    }
                    val path = Path().apply {
                        when (dir) {
                            FlockDir.RIGHT -> {
                                moveTo(pos.x + s, pos.y)
                                lineTo(pos.x - s * 0.8f, pos.y - s * 0.75f + flap)
                                lineTo(pos.x - s * 0.35f, pos.y)
                                lineTo(pos.x - s * 0.8f, pos.y + s * 0.75f - flap)
                                close()
                            }
                            FlockDir.LEFT -> {
                                moveTo(pos.x - s, pos.y)
                                lineTo(pos.x + s * 0.8f, pos.y - s * 0.75f + flap)
                                lineTo(pos.x + s * 0.35f, pos.y)
                                lineTo(pos.x + s * 0.8f, pos.y + s * 0.75f - flap)
                                close()
                            }
                            FlockDir.UP -> {
                                moveTo(pos.x, pos.y - s)
                                lineTo(pos.x - s * 0.75f + flap, pos.y + s * 0.8f)
                                lineTo(pos.x, pos.y + s * 0.35f)
                                lineTo(pos.x + s * 0.75f - flap, pos.y + s * 0.8f)
                                close()
                            }
                            FlockDir.DOWN -> {
                                moveTo(pos.x, pos.y + s)
                                lineTo(pos.x - s * 0.75f + flap, pos.y - s * 0.8f)
                                lineTo(pos.x, pos.y - s * 0.35f)
                                lineTo(pos.x + s * 0.75f - flap, pos.y - s * 0.8f)
                                close()
                            }
                        }
                    }
                    drawPath(path = path, color = color)
                }

                val outerOffsets = listOf(
                    Offset(cx - spread, cy),
                    Offset(cx + spread, cy),
                    Offset(cx, cy - spread),
                    Offset(cx, cy + spread)
                )
                outerOffsets.forEach { pt ->
                    drawBird(pt, currentFlock.outerDir, Color(0xFF93C5FD), isCenter = false)
                }
                drawBird(Offset(cx, cy), currentFlock.centerDir, Color(0xFFFBBF24), isCenter = true)
            }
        }

        // Crisp 4-Way Arcade Direction Pad
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DirectionPadButton(Icons.Default.ArrowUpward, "UP", onClick = { answerDir(FlockDir.UP) })
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DirectionPadButton(Icons.AutoMirrored.Filled.ArrowBack, "LEFT", onClick = { answerDir(FlockDir.LEFT) })
                DirectionPadButton(Icons.Default.ArrowDownward, "DOWN", onClick = { answerDir(FlockDir.DOWN) })
                DirectionPadButton(Icons.AutoMirrored.Filled.ArrowForward, "RIGHT", onClick = { answerDir(FlockDir.RIGHT) })
            }
        }

        Text(
            text = "Flock $roundIdx / $totalRounds  •  Score: $score",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DirectionPadButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(width = 86.dp, height = 56.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF4338CA).copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, Color(0xFF4338CA))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
        }
    }
}

// ============================================================================
// 6. COLOR SURGE REFLEX (Lumosity "Color Match" Dual-Card Stroop Arcade)
// ============================================================================

private data class ColorPairSpec(
    val meaningWord: String,
    val inkWord: String,
    val inkColorName: String,
    val inkColor: Color
)

private fun nextColorSurge(): ColorPairSpec {
    val palette = listOf(
        "RED" to Color(0xFFEF4444),
        "BLUE" to Color(0xFF3B82F6),
        "GREEN" to Color(0xFF10B981),
        "GOLD" to Color(0xFFF59E0B)
    )
    val left = palette.random()
    val shouldMatch = Random.nextBoolean()
    val rightInk = if (shouldMatch) left else palette.filter { it.first != left.first }.random()
    val rightWord = palette.random().first
    return ColorPairSpec(left.first, rightWord, rightInk.first, rightInk.second)
}

@Composable
fun ColorSurgeAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, completed: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correctCount: Int, totalRounds: Int, elapsedMs: Long) -> Unit
) {
    val totalRounds = remember(level) { (10 + (level / 80)).coerceIn(10, 16) }
    var idx by remember { mutableIntStateOf(0) }
    var spec by remember { mutableStateOf(nextColorSurge()) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var lastHit by remember { mutableStateOf<Boolean?>(null) }
    var locked by remember { mutableStateOf(false) }
    val startMs = remember { System.currentTimeMillis() }

    val borderCol by animateColorAsState(
        targetValue = when (lastHit) {
            true -> Color(0xFF10B981)
            false -> Color(0xFFEF4444)
            null -> Color(0xFF334155)
        },
        animationSpec = tween(160),
        label = "surge_border"
    )

    LaunchedEffect(locked) {
        if (locked) {
            delay(220L)
            lastHit = null
            if (idx >= totalRounds) {
                onGameComplete(score, correctCount, totalRounds, System.currentTimeMillis() - startMs)
            } else {
                spec = nextColorSurge()
                locked = false
            }
        }
    }

    fun submit(userSaysMatch: Boolean) {
        if (locked || isPaused) return
        locked = true
        val actual = spec.meaningWord == spec.inkColorName
        val hit = userSaysMatch == actual
        idx += 1
        lastHit = hit
        if (hit) {
            correctCount += 1
            streak += 1
            score += 95 + (streak * 15)
        } else {
            streak = 0
        }
        onLiveScoreChanged(score, idx, totalRounds)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Does LEFT word meaning match RIGHT ink color?",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        LinearProgressIndicator(
            progress = { (idx.toFloat() / totalRounds.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = Color(0xFF6366F1)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Card: Meaning
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(175.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(2.5.dp, borderCol)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("MEANING", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(spec.meaningWord, fontSize = 30.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
            // Right Card: Ink Color
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(175.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(2.5.dp, borderCol)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("INK COLOR", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(spec.inkWord, fontSize = 30.sp, color = spec.inkColor, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { submit(false) },
                enabled = !locked,
                modifier = Modifier.weight(1f).height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
            ) {
                Icon(Icons.Default.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("NO MATCH", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
            Button(
                onClick = { submit(true) },
                enabled = !locked,
                modifier = Modifier.weight(1f).height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("MATCH", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }

        Text(
            text = "Card $idx / $totalRounds  •  Streak: x$streak",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ============================================================================
// 7. ORBIT NUMBER TAP (Animated Floating Ascending Number Orbs)
// ============================================================================

private data class FloatingOrb(
    val number: Int,
    val xNorm: Float,
    val yNorm: Float,
    val phaseOffset: Float,
    val color: Color,
    val popped: Boolean = false
)

@Composable
fun OrbitNumberTapAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, completed: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correctCount: Int, totalOrbs: Int, elapsedMs: Long) -> Unit
) {
    val totalOrbs = remember(level) { (8 + (level / 90)).coerceIn(8, 12) }
    val orbColors = remember {
        listOf(Color(0xFF4F46E5), Color(0xFF0284C7), Color(0xFF10B981), Color(0xFFDB2777), Color(0xFFF59E0B), Color(0xFF7C3AED))
    }

    val orbs = remember(level) {
        val list = mutableStateListOf<FloatingOrb>()
        val cols = 4
        val rows = (totalOrbs + cols - 1) / cols
        val positions = mutableListOf<Pair<Float, Float>>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val x = (0.16f + c * 0.225f + (Random.nextFloat() - 0.5f) * 0.05f).coerceIn(0.12f, 0.88f)
                val y = (0.18f + r * (0.64f / rows.coerceAtLeast(1)) + (Random.nextFloat() - 0.5f) * 0.04f).coerceIn(0.15f, 0.85f)
                positions.add(x to y)
            }
        }
        positions.shuffle()
        for (n in 1..totalOrbs) {
            val (px, py) = positions[n - 1]
            list.add(
                FloatingOrb(
                    number = n,
                    xNorm = px,
                    yNorm = py,
                    phaseOffset = Random.nextFloat() * 6.28f,
                    color = orbColors[(n - 1) % orbColors.size]
                )
            )
        }
        list
    }

    var nextExpected by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(false) }
    val startMs = remember { System.currentTimeMillis() }

    LaunchedEffect(isPaused, finished) {
        while (!finished) {
            delay(16L)
            if (!isPaused) {
                animTime = (animTime + 0.05f) % 628f
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TAP ORBS IN ORDER: 1 → $totalOrbs", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFF38BDF8).copy(alpha = 0.22f)) {
                    Text(
                        text = "NEXT: $nextExpected",
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF090D16)),
            border = BorderStroke(1.5.dp, Color(0xFF334155))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(nextExpected, finished, isPaused) {
                            detectTapGestures { tap ->
                                if (finished || isPaused) return@detectTapGestures
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                val hitIdx = orbs.indexOfFirst { orb ->
                                    if (orb.popped) return@indexOfFirst false
                                    val ox = orb.xNorm * w + cos(animTime + orb.phaseOffset) * 8f
                                    val oy = orb.yNorm * h + sin(animTime + orb.phaseOffset) * 10f
                                    hypot(tap.x - ox, tap.y - oy) <= 56f
                                }
                                if (hitIdx >= 0) {
                                    val tapped = orbs[hitIdx]
                                    if (tapped.number == nextExpected) {
                                        orbs[hitIdx] = tapped.copy(popped = true)
                                        score += 110
                                        val done = nextExpected
                                        nextExpected += 1
                                        onLiveScoreChanged(score, done, totalOrbs)
                                        if (done >= totalOrbs) {
                                            finished = true
                                            val effectiveCorrect = (totalOrbs - mistakes).coerceAtLeast(1)
                                            onGameComplete(score, effectiveCorrect, totalOrbs, System.currentTimeMillis() - startMs)
                                        }
                                    } else {
                                        mistakes += 1
                                        score = (score - 20).coerceAtLeast(0)
                                    }
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF090D16))
                        )
                    )
                    orbs.forEach { orb ->
                        if (!orb.popped) {
                            val ox = orb.xNorm * w + cos(animTime + orb.phaseOffset) * 8f
                            val oy = orb.yNorm * h + sin(animTime + orb.phaseOffset) * 10f
                            val isNext = orb.number == nextExpected
                            drawCircle(
                                color = orb.color.copy(alpha = if (isNext) 0.42f else 0.22f),
                                radius = if (isNext) 46f else 38f,
                                center = Offset(ox, oy)
                            )
                            drawCircle(color = orb.color, radius = 32f, center = Offset(ox, oy))
                            drawCircle(
                                color = Color.White.copy(alpha = 0.65f),
                                radius = 32f,
                                center = Offset(ox, oy),
                                style = Stroke(width = 2.5f)
                            )
                        }
                    }
                }

                // Crisp Number Labels positioned identically over each floating orb
                androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val maxW = maxWidth
                    val maxH = maxHeight
                    orbs.forEach { orb ->
                        if (!orb.popped) {
                            val xDp = maxW * orb.xNorm
                            val yDp = maxH * orb.yNorm
                            Box(
                                modifier = Modifier
                                    .padding(
                                        start = (xDp - 18.dp).coerceAtLeast(0.dp),
                                        top = (yDp - 14.dp).coerceAtLeast(0.dp)
                                    )
                                    .size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = orb.number.toString(),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Popped: ${nextExpected - 1} / $totalOrbs  •  Score: $score",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
