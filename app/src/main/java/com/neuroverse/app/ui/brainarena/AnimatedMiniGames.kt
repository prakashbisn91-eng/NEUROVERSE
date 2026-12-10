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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Train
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
// 1. TRAIN SWITCH EXPRESS (Lumosity "Train of Thought" Style Animated Game)
// ============================================================================

private data class StationSpec(
    val id: Int,
    val name: String,
    val color: Color,
    val yNorm: Float
)

private data class ActiveTrain(
    val id: Int,
    val targetStationId: Int,
    val color: Color,
    val progress: Float,
    val lockedUpperAtJ0: Boolean? = null,
    val lockedUpperAtJ1: Boolean? = null
)

private data class SparkParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val life: Float
)

@Composable
fun TrainSwitchAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, completed: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correctCount: Int, totalTrains: Int, elapsedMs: Long) -> Unit
) {
    val stations = remember {
        listOf(
            StationSpec(0, "RED", Color(0xFFEF4444), 0.16f),
            StationSpec(1, "BLUE", Color(0xFF3B82F6), 0.39f),
            StationSpec(2, "GREEN", Color(0xFF10B981), 0.62f),
            StationSpec(3, "GOLD", Color(0xFFF59E0B), 0.85f)
        )
    }

    val totalTrains = remember(level) { (6 + (level / 60)).coerceIn(6, 12) }
    val trainSpeedPerSec = remember(level) { (0.24f + (level.coerceAtMost(300) * 0.00045f)).coerceIn(0.24f, 0.38f) }
    val spawnIntervalMs = remember(level) { (3000L - (level.coerceAtMost(300) * 3L)).coerceAtLeast(1900L) }

    var switchMainUp by remember { mutableStateOf(true) }
    var switchTopUp by remember { mutableStateOf(true) }
    var switchBottomUp by remember { mutableStateOf(true) }

    val activeTrains = remember { mutableStateListOf<ActiveTrain>() }
    val particles = remember { mutableStateListOf<SparkParticle>() }

    var spawnedCount by remember { mutableIntStateOf(0) }
    var resolvedCount by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var feedbackBanner by remember { mutableStateOf("Tap glowing switches or buttons below to route each colored train!") }
    var feedbackColor by remember { mutableStateOf(Color(0xFF38BDF8)) }
    var finished by remember { mutableStateOf(false) }

    val startTimeMs = remember { System.currentTimeMillis() }
    var lastSpawnMs by remember { mutableLongStateOf(0L) }
    var pulsePhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPaused, finished) {
        if (finished) return@LaunchedEffect
        var lastTickMs = System.currentTimeMillis()
        while (!finished) {
            delay(16L)
            val now = System.currentTimeMillis()
            val dt = ((now - lastTickMs).coerceIn(1L, 60L)) / 1000f
            lastTickMs = now

            if (isPaused) continue

            pulsePhase = (pulsePhase + dt * 3.5f) % 6.28318f

            if (spawnedCount < totalTrains && (lastSpawnMs == 0L || now - lastSpawnMs >= spawnIntervalMs)) {
                val target = stations[Random.nextInt(stations.size)]
                activeTrains.add(
                    ActiveTrain(
                        id = spawnedCount + 1,
                        targetStationId = target.id,
                        color = target.color,
                        progress = 0.02f
                    )
                )
                spawnedCount += 1
                lastSpawnMs = now
            }

            val toRemove = mutableListOf<ActiveTrain>()
            for (i in activeTrains.indices) {
                val t = activeTrains[i]
                val nextProgress = t.progress + trainSpeedPerSec * dt

                val lockedJ0 = t.lockedUpperAtJ0 ?: if (nextProgress >= 0.35f) switchMainUp else null
                val lockedJ1 = t.lockedUpperAtJ1 ?: if (nextProgress >= 0.68f) {
                    if (lockedJ0 == true) switchTopUp else switchBottomUp
                } else null

                if (nextProgress >= 0.98f) {
                    toRemove.add(t)
                    val arrivedStation = when {
                        lockedJ0 == true && lockedJ1 == true -> 0
                        lockedJ0 == true && lockedJ1 == false -> 1
                        lockedJ0 == false && lockedJ1 == true -> 2
                        else -> 3
                    }
                    val isHit = arrivedStation == t.targetStationId
                    resolvedCount += 1
                    if (isHit) {
                        correctCount += 1
                        streak += 1
                        val gained = 100 + (streak * 20)
                        score += gained
                        feedbackBanner = "PERFECT! +$gained pts (Streak x$streak)"
                        feedbackColor = Color(0xFF10B981)
                    } else {
                        streak = 0
                        val expectedName = stations[t.targetStationId].name
                        feedbackBanner = "Wrong track! That train needed $expectedName station."
                        feedbackColor = Color(0xFFEF4444)
                    }
                    onLiveScoreChanged(score, resolvedCount, totalTrains)

                    val sy = stations[arrivedStation].yNorm
                    val burstColor = if (isHit) Color(0xFF34D399) else Color(0xFFF87171)
                    repeat(14) { idx ->
                        val angle = (idx / 14f) * 6.28318f
                        val spd = 0.18f + Random.nextFloat() * 0.22f
                        particles.add(
                            SparkParticle(
                                x = 0.90f,
                                y = sy,
                                vx = cos(angle) * spd,
                                vy = sin(angle) * spd,
                                color = burstColor,
                                life = 1f
                            )
                        )
                    }
                } else {
                    activeTrains[i] = t.copy(
                        progress = nextProgress,
                        lockedUpperAtJ0 = lockedJ0,
                        lockedUpperAtJ1 = lockedJ1
                    )
                }
            }
            if (toRemove.isNotEmpty()) {
                activeTrains.removeAll(toRemove)
            }

            val deadParticles = mutableListOf<SparkParticle>()
            for (i in particles.indices) {
                val p = particles[i]
                val nextLife = p.life - dt * 1.9f
                if (nextLife <= 0f) {
                    deadParticles.add(p)
                } else {
                    particles[i] = p.copy(
                        x = p.x + p.vx * dt,
                        y = p.y + p.vy * dt,
                        life = nextLife
                    )
                }
            }
            if (deadParticles.isNotEmpty()) {
                particles.removeAll(deadParticles)
            }

            if (resolvedCount >= totalTrains && activeTrains.isEmpty() && !finished) {
                finished = true
                delay(450L)
                onGameComplete(score, correctCount, totalTrains, System.currentTimeMillis() - startTimeMs)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Train,
                        contentDescription = null,
                        tint = feedbackColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = feedbackBanner,
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (streak >= 2) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.22f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "x$streak",
                                color = Color(0xFFFDE68A),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1120)),
            border = BorderStroke(1.5.dp, Color(0xFF334155))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { tap ->
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val j0 = Offset(w * 0.35f, h * 0.50f)
                            val j1 = Offset(w * 0.68f, h * 0.275f)
                            val j2 = Offset(w * 0.68f, h * 0.735f)
                            val d0 = hypot(tap.x - j0.x, tap.y - j0.y)
                            val d1 = hypot(tap.x - j1.x, tap.y - j1.y)
                            val d2 = hypot(tap.x - j2.x, tap.y - j2.y)
                            val minDist = minOf(d0, d1, d2)
                            if (minDist < w * 0.22f) {
                                when (minDist) {
                                    d0 -> switchMainUp = !switchMainUp
                                    d1 -> switchTopUp = !switchTopUp
                                    else -> switchBottomUp = !switchBottomUp
                                }
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF0F172A), Color(0xFF090D16))
                    )
                )

                val pStart = Offset(w * 0.06f, h * 0.50f)
                val pJ0 = Offset(w * 0.35f, h * 0.50f)
                val pJ1 = Offset(w * 0.68f, h * 0.275f)
                val pJ2 = Offset(w * 0.68f, h * 0.735f)
                val pS0 = Offset(w * 0.90f, h * stations[0].yNorm)
                val pS1 = Offset(w * 0.90f, h * stations[1].yNorm)
                val pS2 = Offset(w * 0.90f, h * stations[2].yNorm)
                val pS3 = Offset(w * 0.90f, h * stations[3].yNorm)

                val inactiveTrack = Color(0xFF334155)
                val activeTrack = Color(0xFF38BDF8)

                fun drawRail(a: Offset, b: Offset, isActive: Boolean) {
                    drawLine(
                        color = if (isActive) activeTrack.copy(alpha = 0.28f) else Color.Transparent,
                        start = a,
                        end = b,
                        strokeWidth = 18f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = if (isActive) activeTrack else inactiveTrack,
                        start = a,
                        end = b,
                        strokeWidth = if (isActive) 8f else 6f,
                        cap = StrokeCap.Round
                    )
                }

                drawRail(pStart, pJ0, true)
                drawRail(pJ0, pJ1, switchMainUp)
                drawRail(pJ0, pJ2, !switchMainUp)
                drawRail(pJ1, pS0, switchMainUp && switchTopUp)
                drawRail(pJ1, pS1, switchMainUp && !switchTopUp)
                drawRail(pJ2, pS2, !switchMainUp && switchBottomUp)
                drawRail(pJ2, pS3, !switchMainUp && !switchBottomUp)

                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.01f, h * 0.41f),
                    size = Size(w * 0.08f, h * 0.18f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color(0xFF64748B),
                    topLeft = Offset(w * 0.01f, h * 0.41f),
                    size = Size(w * 0.08f, h * 0.18f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 3f)
                )

                stations.forEach { st ->
                    val center = Offset(w * 0.92f, h * st.yNorm)
                    drawCircle(color = st.color.copy(alpha = 0.24f), radius = 28f, center = center)
                    drawRoundRect(
                        color = st.color,
                        topLeft = Offset(center.x - 20f, center.y - 18f),
                        size = Size(40f, 36f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawCircle(color = Color.White, radius = 6f, center = center)
                }

                val pulseRadius = 22f + sin(pulsePhase) * 3.5f
                fun drawJunction(pos: Offset, isUp: Boolean, accent: Color) {
                    drawCircle(color = accent.copy(alpha = 0.22f), radius = pulseRadius, center = pos)
                    drawCircle(color = Color(0xFF1E293B), radius = 16f, center = pos)
                    drawCircle(color = accent, radius = 16f, center = pos, style = Stroke(width = 4f))
                    val tip = Offset(pos.x + 7f, pos.y + if (isUp) -6f else 6f)
                    drawLine(
                        color = Color.White,
                        start = Offset(pos.x - 6f, pos.y),
                        end = tip,
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }

                drawJunction(pJ0, switchMainUp, Color(0xFF38BDF8))
                drawJunction(pJ1, switchTopUp, Color(0xFFA855F7))
                drawJunction(pJ2, switchBottomUp, Color(0xFF14B8A6))

                activeTrains.forEach { tr ->
                    val pos = computeTrainOffset(
                        progress = tr.progress,
                        pStart = pStart,
                        pJ0 = pJ0,
                        pJ1 = pJ1,
                        pJ2 = pJ2,
                        pS0 = pS0,
                        pS1 = pS1,
                        pS2 = pS2,
                        pS3 = pS3,
                        j0Up = tr.lockedUpperAtJ0 ?: switchMainUp,
                        j1Up = tr.lockedUpperAtJ1 ?: if (tr.lockedUpperAtJ0 ?: switchMainUp) switchTopUp else switchBottomUp
                    )
                    drawCircle(color = tr.color.copy(alpha = 0.35f), radius = 22f, center = pos)
                    drawRoundRect(
                        color = tr.color,
                        topLeft = Offset(pos.x - 16f, pos.y - 11f),
                        size = Size(32f, 22f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.85f),
                        topLeft = Offset(pos.x - 9f, pos.y - 4f),
                        size = Size(14f, 8f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawCircle(color = Color(0xFFFEF08A), radius = 4f, center = Offset(pos.x + 13f, pos.y))
                }

                particles.forEach { pt ->
                    drawCircle(
                        color = pt.color.copy(alpha = pt.life.coerceIn(0f, 1f)),
                        radius = 5f * pt.life,
                        center = Offset(pt.x * w, pt.y * h)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SwitchControlButton(
                title = "MAIN",
                directionLabel = if (switchMainUp) "▲ TOP" else "▼ LOW",
                accent = Color(0xFF38BDF8),
                onClick = { switchMainUp = !switchMainUp },
                modifier = Modifier.weight(1f)
            )
            SwitchControlButton(
                title = "UPPER",
                directionLabel = if (switchTopUp) "▲ RED" else "▼ BLUE",
                accent = Color(0xFFA855F7),
                onClick = { switchTopUp = !switchTopUp },
                modifier = Modifier.weight(1f)
            )
            SwitchControlButton(
                title = "LOWER",
                directionLabel = if (switchBottomUp) "▲ GREEN" else "▼ GOLD",
                accent = Color(0xFF14B8A6),
                onClick = { switchBottomUp = !switchBottomUp },
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = "Trains routed: $resolvedCount / $totalTrains  •  Correct: $correctCount",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun computeTrainOffset(
    progress: Float,
    pStart: Offset,
    pJ0: Offset,
    pJ1: Offset,
    pJ2: Offset,
    pS0: Offset,
    pS1: Offset,
    pS2: Offset,
    pS3: Offset,
    j0Up: Boolean,
    j1Up: Boolean
): Offset {
    fun lerp(a: Offset, b: Offset, t: Float): Offset =
        Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

    return when {
        progress < 0.35f -> lerp(pStart, pJ0, (progress / 0.35f).coerceIn(0f, 1f))
        progress < 0.68f -> {
            val segT = ((progress - 0.35f) / 0.33f).coerceIn(0f, 1f)
            lerp(pJ0, if (j0Up) pJ1 else pJ2, segT)
        }
        else -> {
            val segT = ((progress - 0.68f) / 0.30f).coerceIn(0f, 1f)
            val from = if (j0Up) pJ1 else pJ2
            val dest = when {
                j0Up && j1Up -> pS0
                j0Up && !j1Up -> pS1
                !j0Up && j1Up -> pS2
                else -> pS3
            }
            lerp(from, dest, segT)
        }
    }
}

@Composable
private fun SwitchControlButton(
    title: String,
    directionLabel: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 60.dp),
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, accent)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = directionLabel, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

// ============================================================================
// 2. SPEED CARD MATCH (Lumosity "Speed Match" 3D Card-Flip Animated Game)
// ============================================================================

private data class CardSymbol(
    val glyph: String,
    val label: String,
    val bgTop: Color,
    val bgBottom: Color
)

@Composable
fun SpeedCardMatchAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, completed: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correctCount: Int, totalCards: Int, elapsedMs: Long) -> Unit
) {
    val deck = remember {
        listOf(
            CardSymbol("★", "STAR", Color(0xFF4F46E5), Color(0xFF7C3AED)),
            CardSymbol("◆", "DIAMOND", Color(0xFF0284C7), Color(0xFF06B6D4)),
            CardSymbol("▲", "PRISM", Color(0xFF059669), Color(0xFF10B981)),
            CardSymbol("●", "ORB", Color(0xFFDC2626), Color(0xFFF97316)),
            CardSymbol("⬢", "HEX", Color(0xFFD97706), Color(0xFFEAB308)),
            CardSymbol("✦", "NOVA", Color(0xFFBE185D), Color(0xFFEC4899))
        )
    }

    val totalCards = remember(level) { (10 + (level / 80)).coerceIn(10, 16) }

    var previousCard by remember { mutableStateOf(deck[Random.nextInt(deck.size)]) }
    var currentCard by remember { mutableStateOf(previousCard) }
    var isIntroCard by remember { mutableStateOf(true) }
    var cardIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var flipToggle by remember { mutableStateOf(false) }
    var lastHitState by remember { mutableStateOf<Boolean?>(null) }
    var isInputLocked by remember { mutableStateOf(false) }
    val startMs = remember { System.currentTimeMillis() }

    val cardRotationY by animateFloatAsState(
        targetValue = if (flipToggle) 360f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "card_flip_y"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (isInputLocked) 0.94f else 1f,
        animationSpec = tween(140),
        label = "card_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = when (lastHitState) {
            true -> Color(0xFF10B981)
            false -> Color(0xFFEF4444)
            null -> Color.White.copy(alpha = 0.25f)
        },
        animationSpec = tween(180),
        label = "card_border"
    )

    fun dealNextCard() {
        previousCard = currentCard
        val shouldMatch = Random.nextFloat() < 0.48f
        currentCard = if (shouldMatch) {
            previousCard
        } else {
            deck.filter { it.glyph != previousCard.glyph }.random()
        }
        flipToggle = !flipToggle
    }

    LaunchedEffect(isIntroCard, isPaused) {
        if (isIntroCard && !isPaused) {
            delay(1700L)
            dealNextCard()
            isIntroCard = false
        }
    }

    fun submitChoice(userSaysMatch: Boolean) {
        if (isIntroCard || isInputLocked || isPaused) return
        isInputLocked = true
        val actualMatch = currentCard.glyph == previousCard.glyph
        val isCorrect = userSaysMatch == actualMatch
        cardIndex += 1
        lastHitState = isCorrect

        if (isCorrect) {
            correctCount += 1
            streak += 1
            score += 90 + (streak * 15)
        } else {
            streak = 0
        }
        onLiveScoreChanged(score, cardIndex, totalCards)
    }

    LaunchedEffect(isInputLocked) {
        if (isInputLocked) {
            delay(260L)
            lastHitState = null
            if (cardIndex >= totalCards) {
                onGameComplete(score, correctCount, totalCards, System.currentTimeMillis() - startMs)
            } else {
                dealNextCard()
                isInputLocked = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isIntroCard) "MEMORIZE FIRST CARD" else "DOES THIS MATCH THE PREVIOUS CARD?",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            if (streak >= 2) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFF59E0B).copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "🔥 x$streak",
                        color = Color(0xFFD97706),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (cardIndex.toFloat() / totalCards.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = Color(0xFF6366F1)
        )

        Box(
            modifier = Modifier
                .size(width = 230.dp, height = 270.dp)
                .scale(cardScale)
                .graphicsLayer {
                    rotationY = cardRotationY
                    cameraDistance = 12f * density
                }
                .clip(RoundedCornerShape(28.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(currentCard.bgTop, currentCard.bgBottom)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(3.dp, borderColor)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentCard.glyph,
                            fontSize = 64.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = currentCard.label,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    if (isIntroCard) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Remember this card...",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { submitChoice(false) },
                enabled = !isIntroCard && !isInputLocked,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
            ) {
                Icon(Icons.Default.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("NO MATCH", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
            Button(
                onClick = { submitChoice(true) },
                enabled = !isIntroCard && !isInputLocked,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("MATCH", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }

        Text(
            text = "Card $cardIndex / $totalCards  •  Score: $score",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ============================================================================
// 3. BUBBLE MATH RUSH (Lumosity "Raindrops" Style Animated Equation Arcade)
// ============================================================================

private data class MathWave(
    val expression: String,
    val answer: Int,
    val choices: List<Int>
)

private fun generateMathWave(level: Int): MathWave {
    val maxVal = (12 + (level / 15)).coerceIn(12, 45)
    val a = Random.nextInt(3, maxVal)
    val b = Random.nextInt(2, (maxVal / 2).coerceAtLeast(6))
    val op = when {
        level < 40 -> Random.nextInt(2)
        else -> Random.nextInt(3)
    }
    val (expr, ans) = when (op) {
        0 -> "$a + $b" to (a + b)
        1 -> {
            val big = maxOf(a, b)
            val small = minOf(a, b)
            "$big − $small" to (big - small)
        }
        else -> {
            val m1 = Random.nextInt(2, 12)
            val m2 = Random.nextInt(2, 9)
            "$m1 × $m2" to (m1 * m2)
        }
    }
    val distractors = mutableSetOf<Int>()
    while (distractors.size < 3) {
        val delta = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5, 10).random()
        val cand = (ans + delta).coerceAtLeast(1)
        if (cand != ans) distractors.add(cand)
    }
    return MathWave(expr, ans, (distractors.toList() + ans).shuffled())
}

@Composable
fun BubbleMathAnimatedGame(
    level: Int,
    isPaused: Boolean,
    onLiveScoreChanged: (score: Int, completed: Int, total: Int) -> Unit,
    onGameComplete: (score: Int, correctCount: Int, totalWaves: Int, elapsedMs: Long) -> Unit
) {
    val totalWaves = remember(level) { (8 + (level / 80)).coerceIn(8, 12) }
    val fallSpeed = remember(level) { (0.14f + (level.coerceAtMost(300) * 0.0003f)).coerceIn(0.14f, 0.25f) }

    var waveIndex by remember { mutableIntStateOf(0) }
    var currentWave by remember { mutableStateOf(generateMathWave(level)) }
    var dropProgress by remember { mutableFloatStateOf(0.08f) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Pop the right answer before the neon orb hits the water!") }
    var feedbackColor by remember { mutableStateOf(Color(0xFF38BDF8)) }
    var finished by remember { mutableStateOf(false) }
    val startMs = remember { System.currentTimeMillis() }

    fun advanceWave(wasCorrect: Boolean, timedOut: Boolean = false) {
        if (finished) return
        waveIndex += 1
        if (wasCorrect) {
            correctCount += 1
            streak += 1
            val speedBonus = ((1f - dropProgress) * 60f).toInt().coerceAtLeast(10)
            val pts = 90 + speedBonus + (streak * 15)
            score += pts
            feedback = "POP! +$pts pts (Streak x$streak)"
            feedbackColor = Color(0xFF10B981)
        } else {
            streak = 0
            feedback = if (timedOut) "Splash! Answer was ${currentWave.answer}" else "Oops! Answer was ${currentWave.answer}"
            feedbackColor = Color(0xFFEF4444)
        }
        onLiveScoreChanged(score, waveIndex, totalWaves)

        if (waveIndex >= totalWaves) {
            finished = true
            onGameComplete(score, correctCount, totalWaves, System.currentTimeMillis() - startMs)
        } else {
            currentWave = generateMathWave(level)
            dropProgress = 0.08f
        }
    }

    LaunchedEffect(isPaused, finished, waveIndex) {
        if (finished) return@LaunchedEffect
        var lastTick = System.currentTimeMillis()
        while (!finished) {
            delay(16L)
            val now = System.currentTimeMillis()
            val dt = ((now - lastTick).coerceIn(1L, 60L)) / 1000f
            lastTick = now
            if (isPaused) continue

            dropProgress += fallSpeed * dt
            if (dropProgress >= 0.88f) {
                advanceWave(wasCorrect = false, timedOut = true)
                break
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = feedbackColor, modifier = Modifier.size(18.dp))
                    Text(feedback, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                }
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

        // Animated Falling Equation Orb Stage
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1120)),
            border = BorderStroke(1.5.dp, Color(0xFF334155))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF0C4A6E))
                        )
                    )
                    // Danger water zone at bottom
                    drawRect(
                        color = Color(0xFF06B6D4).copy(alpha = 0.26f),
                        topLeft = Offset(0f, h * 0.84f),
                        size = Size(w, h * 0.16f)
                    )
                    drawLine(
                        color = Color(0xFF38BDF8),
                        start = Offset(0f, h * 0.84f),
                        end = Offset(w, h * 0.84f),
                        strokeWidth = 3f
                    )
                    // Falling neon bubble glow
                    val orbY = h * dropProgress.coerceIn(0.12f, 0.82f)
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = 0.28f),
                        radius = 66f,
                        center = Offset(w * 0.5f, orbY)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF4F46E5), Color(0xFF0284C7)),
                            center = Offset(w * 0.5f, orbY),
                            radius = 52f
                        ),
                        radius = 52f,
                        center = Offset(w * 0.5f, orbY)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.5f),
                        radius = 52f,
                        center = Offset(w * 0.5f, orbY),
                        style = Stroke(width = 3f)
                    )
                }

                // Crisp Equation text overlaid cleanly at the falling orb height
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = (dropProgress.coerceIn(0.08f, 0.72f) * 205f).dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = currentWave.expression,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // 2x2 Neon Answer Bubble Buttons
        val choices = currentWave.choices
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                choices.take(2).forEach { choice ->
                    BubbleAnswerButton(
                        value = choice,
                        onClick = { advanceWave(choice == currentWave.answer) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                choices.drop(2).forEach { choice ->
                    BubbleAnswerButton(
                        value = choice,
                        onClick = { advanceWave(choice == currentWave.answer) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Text(
            text = "Wave ${waveIndex + 1} / $totalWaves  •  Score: $score",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BubbleAnswerButton(
    value: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF4F46E5).copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, Color(0xFF6366F1))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = value.toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
