package com.neuroverse.app.ui.brainarena

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neuroverse.app.games.BrainGameSessionManager
import com.neuroverse.app.games.DifficultyScaler
import com.neuroverse.app.games.GameCatalog
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.BrainGameMechanic
import com.neuroverse.app.models.GamePlayMode
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.utils.rememberDebouncedClick
import kotlinx.coroutines.delay

@Composable
fun GamePlayScreen(
    gameId: String,
    level: Int,
    modeName: String,
    randomizedPractice: Boolean,
    isAiOverlayOpen: Boolean,
    pauseTimerOnAiOpen: Boolean,
    onUpdateAiContext: (ActiveScreenContext) -> Unit,
    onSessionFinished: (
        sessionId: String,
        gameId: String,
        category: com.neuroverse.app.models.CognitiveCategory,
        levelPlayed: Int,
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        totalResponseTimeMs: Long,
        passedLevel: Boolean
    ) -> Unit,
    onBack: () -> Unit,
    onLaunchNextLevel: (nextLevel: Int) -> Unit
) {
    val game = remember(gameId) { GameCatalog.getById(gameId) }
    val playMode = remember(modeName) {
        GamePlayMode.entries.firstOrNull { it.name == modeName } ?: GamePlayMode.CAMPAIGN
    }

    if (game == null) {
        Scaffold(topBar = { NeuroTopBar("Game Unavailable", onBack = onBack) }) { pad ->
            Column(modifier = Modifier.padding(pad).padding(16.dp)) {
                Text("Could not load this game.")
                Spacer(modifier = Modifier.height(12.dp))
                SafeActionButton("Return", onClick = onBack)
            }
        }
        return
    }

    val isTrainArcade = game.mechanic == BrainGameMechanic.ATTENTION_SWITCH ||
        game.mechanic == BrainGameMechanic.CONSTRAINT_PLANNING
    val isSpeedCardArcade = game.mechanic == BrainGameMechanic.RAPID_SYMBOL_MATCH
    val isDedicatedArcade = isTrainArcade || isSpeedCardArcade

    var session by remember(gameId, level, playMode) {
        mutableStateOf(BrainGameSessionManager.startSession(game, level, playMode, randomizedPractice))
    }
    var arcadeRunKey by remember(gameId, level, playMode) { mutableIntStateOf(0) }
    var liveArcadeScore by remember(session.sessionId) { mutableIntStateOf(0) }
    var liveArcadeDone by remember(session.sessionId) { mutableIntStateOf(0) }
    var liveArcadeTotal by remember(session.sessionId) { mutableIntStateOf(if (isTrainArcade) 6 else 10) }

    var showPauseDialog by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var hasRecordedResult by remember(session.sessionId) { mutableStateOf(false) }

    // Memorize phase state (for Sequence & Grid Memory games)
    var isMemorizingPhase by remember(session.currentPuzzle.id) {
        mutableStateOf(
            session.currentPuzzle.mechanic == BrainGameMechanic.MEMORY_SEQUENCE ||
                session.currentPuzzle.mechanic == BrainGameMechanic.REVERSE_MEMORY_SEQUENCE ||
                session.currentPuzzle.mechanic == BrainGameMechanic.VISUAL_GRID_MEMORY
        )
    }
    var selectedGridCells by remember(session.currentPuzzle.id) { mutableStateOf(setOf<Int>()) }
    var roundStartMillis by remember(session.currentPuzzle.id) { mutableLongStateOf(System.currentTimeMillis()) }

    val scaledParams = remember(level) { DifficultyScaler.paramsForLevel(level) }
    var secondsRemaining by remember(session.sessionId) {
        mutableIntStateOf(scaledParams.roundTimeSeconds)
    }

    val effectivelyPaused = session.isPaused || showPauseDialog || showExitConfirm ||
        (isAiOverlayOpen && pauseTimerOnAiOpen)

    val displayedScore by animateIntAsState(
        targetValue = if (isDedicatedArcade && !session.isCompleted) liveArcadeScore else session.score,
        animationSpec = tween(250),
        label = "hud_score"
    )

    // Keep Neuro AI aware of the active game puzzle (respecting Hint/Challenge modes)
    LaunchedEffect(session.currentPuzzle.id, session.isCompleted) {
        onUpdateAiContext(
            ActiveScreenContext(
                screenName = "Brain Arena: ${game.title}",
                activeGameTitle = game.title,
                activePuzzleHint = session.currentPuzzle.hintText,
                activePuzzleExplanation = session.currentPuzzle.explanation,
                activePuzzleRuleSummary = game.tutorial.rules.joinToString(" "),
                isChallengeRunning = !session.isCompleted
            )
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            onUpdateAiContext(ActiveScreenContext(screenName = "Brain Arena", isChallengeRunning = false))
        }
    }

    // Memorize phase countdown — pauses safely when dialog or Neuro AI opens
    LaunchedEffect(session.currentPuzzle.id, isMemorizingPhase, effectivelyPaused) {
        if (!isDedicatedArcade && isMemorizingPhase && !effectivelyPaused) {
            delay(session.currentPuzzle.memoryDisplayMillis.coerceAtLeast(1800L))
            isMemorizingPhase = false
            roundStartMillis = System.currentTimeMillis()
        }
    }

    // Timed mode countdown — automatically stops when paused, completed, or leaving screen
    LaunchedEffect(session.sessionId, playMode, effectivelyPaused, session.isCompleted) {
        if (playMode == GamePlayMode.TIMED && !effectivelyPaused && !session.isCompleted) {
            while (secondsRemaining > 0 && !effectivelyPaused && !session.isCompleted) {
                delay(1000L)
                secondsRemaining -= 1
            }
            if (secondsRemaining <= 0 && !session.isCompleted) {
                session = session.copy(isCompleted = true)
            }
        }
    }

    // Record progress exactly once when completed
    LaunchedEffect(session.isCompleted) {
        if (session.isCompleted && !hasRecordedResult) {
            hasRecordedResult = true
            val answered = if (isDedicatedArcade) {
                session.totalRounds.coerceAtLeast(1)
            } else {
                (session.currentRound + if (session.hasSubmittedCurrentRound) 1 else 0).coerceAtLeast(1)
            }
            val passed = session.correctCount >= (session.totalRounds * 0.6).toInt().coerceAtLeast(3) &&
                !(playMode == GamePlayMode.ACCURACY && session.correctCount < session.totalRounds)
            onSessionFinished(
                session.sessionId,
                game.id,
                game.category,
                session.level,
                session.score,
                session.correctCount,
                answered,
                session.totalResponseTimeMs,
                passed
            )
        }
    }

    BackHandler(enabled = !session.isCompleted) {
        showExitConfirm = true
    }

    Scaffold(
        topBar = {
            NeuroTopBar(
                title = when {
                    isTrainArcade -> "Train Switch • ${game.title}"
                    isSpeedCardArcade -> "Speed Card Match"
                    else -> game.title
                },
                subtitle = "Lv ${session.level} (${session.currentPuzzle.stage.label}) • ${playMode.label}",
                onBack = {
                    if (session.isCompleted) onBack() else showExitConfirm = true
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isDedicatedArcade && !session.isCompleted) {
                        "Progress $liveArcadeDone/$liveArcadeTotal"
                    } else {
                        "Round ${session.currentRound + 1}/${session.totalRounds}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrainPrimary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "⚡ $displayedScore",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrainPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                if (playMode == GamePlayMode.TIMED) {
                    Text(
                        text = "${secondsRemaining}s",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (secondsRemaining <= 10) ErrorRed else MaterialTheme.colorScheme.onSurface
                    )
                }
                Row {
                    IconButton(
                        onClick = { showPauseDialog = true },
                        modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = "Pause game")
                    }
                    IconButton(
                        onClick = {
                            session = BrainGameSessionManager.startSession(game, level, playMode, randomizedPractice)
                            arcadeRunKey += 1
                            liveArcadeScore = 0
                            liveArcadeDone = 0
                            secondsRemaining = scaledParams.roundTimeSeconds
                            hasRecordedResult = false
                        },
                        modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart game")
                    }
                }
            }

            if (!isDedicatedArcade) {
                LinearProgressIndicator(
                    progress = { ((session.currentRound + if (session.hasSubmittedCurrentRound) 1 else 0).toFloat() / session.totalRounds.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = BrainPrimary
                )
            }

            if (session.isCompleted) {
                // End-of-Session Summary Card
                val accuracy = if (session.totalRounds > 0) (session.correctCount * 100) / session.totalRounds else 0
                val passed = session.correctCount >= (session.totalRounds * 0.6).toInt().coerceAtLeast(3) &&
                    !(playMode == GamePlayMode.ACCURACY && session.correctCount < session.totalRounds)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, if (passed) SuccessGreen.copy(alpha = 0.5f) else BrainPrimary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (passed) "🏆 Level ${session.level} Cleared!" else "⚡ Session Complete",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (passed) SuccessGreen else BrainPrimary
                        )
                        Text(
                            text = "Score: ${session.score} • Accuracy: $accuracy% (${session.correctCount}/${session.totalRounds})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (passed) "Awesome run! Your progress and XP have been saved automatically." else "Nice try! Play again to master this level and unlock the next one.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (passed && playMode == GamePlayMode.CAMPAIGN && session.level < 1000) {
                            SafeActionButton(
                                text = "Continue to Level ${session.level + 1}",
                                onClick = { onLaunchNextLevel(session.level + 1) },
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = SuccessGreen
                            )
                        }
                        SafeActionButton(
                            text = "Play Again",
                            onClick = {
                                session = BrainGameSessionManager.startSession(game, level, playMode, randomizedPractice)
                                arcadeRunKey += 1
                                liveArcadeScore = 0
                                liveArcadeDone = 0
                                secondsRemaining = scaledParams.roundTimeSeconds
                                hasRecordedResult = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = BrainPrimary
                        )
                        OutlinedButton(
                            onClick = rememberDebouncedClick(onClick = onBack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Back to Game Hub")
                        }
                    }
                }
            } else if (isTrainArcade) {
                // Lumosity-Style 60FPS Animated Train Switch Engine
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    TrainSwitchAnimatedGame(
                        level = session.level,
                        isPaused = effectivelyPaused,
                        onLiveScoreChanged = { sc, done, tot ->
                            liveArcadeScore = sc
                            liveArcadeDone = done
                            liveArcadeTotal = tot
                        },
                        onGameComplete = { sc, corr, tot, elapsed ->
                            session = session.copy(
                                score = sc,
                                correctCount = corr,
                                totalRounds = tot,
                                currentRound = tot,
                                totalResponseTimeMs = elapsed,
                                isCompleted = true
                            )
                        }
                    )
                }
            } else if (isSpeedCardArcade) {
                // Lumosity-Style 3D Card-Flip Speed Match Engine
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    SpeedCardMatchAnimatedGame(
                        level = session.level,
                        isPaused = effectivelyPaused,
                        onLiveScoreChanged = { sc, done, tot ->
                            liveArcadeScore = sc
                            liveArcadeDone = done
                            liveArcadeTotal = tot
                        },
                        onGameComplete = { sc, corr, tot, elapsed ->
                            session = session.copy(
                                score = sc,
                                correctCount = corr,
                                totalRounds = tot,
                                currentRound = tot,
                                totalResponseTimeMs = elapsed,
                                isCompleted = true
                            )
                        }
                    )
                }
            } else {
                // Animated Active Puzzle Area (with 3D Memory Matrix & Smooth Round Transitions)
                AnimatedContent(
                    targetState = session.currentPuzzle,
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = tween(260)) { it / 3 } + fadeIn(tween(260))) togetherWith
                            (slideOutHorizontally(animationSpec = tween(220)) { -it / 3 } + fadeOut(tween(220)))
                    },
                    label = "puzzle_transition"
                ) { puzzle ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (puzzle.subPrompt.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BrainPrimary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = puzzle.subPrompt,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrainPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (isMemorizingPhase && puzzle.memorySequence.isNotEmpty()) {
                                Text("MEMORIZE THIS SEQUENCE", style = MaterialTheme.typography.labelLarge, color = BrainPrimary, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                                            )
                                        )
                                        .padding(vertical = 24.dp, horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = puzzle.memorySequence.joinToString("  •  "),
                                        style = MaterialTheme.typography.headlineSmall,
                                        textAlign = TextAlign.Center,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "Hold it in memory — options appear automatically...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = puzzle.prompt,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Stroop colored word display
                            if (puzzle.mechanic == BrainGameMechanic.STROOP_IMPULSE_CONTROL && puzzle.stroopWord.isNotBlank()) {
                                val inkColor = when (puzzle.stroopInkColorName) {
                                    "RED" -> Color(0xFFEF4444)
                                    "BLUE" -> Color(0xFF3B82F6)
                                    "GREEN" -> Color(0xFF10B981)
                                    "ORANGE" -> Color(0xFFF97316)
                                    else -> BrainPrimary
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(0xFF0F172A))
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = puzzle.stroopWord,
                                        fontSize = 40.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = inkColor,
                                        letterSpacing = 3.sp
                                    )
                                }
                            }

                            // Lumosity-Style 3D Flipping Memory Matrix Grid
                            if (puzzle.mechanic == BrainGameMechanic.VISUAL_GRID_MEMORY && puzzle.gridSize > 0) {
                                val size = puzzle.gridSize
                                Text(
                                    text = if (isMemorizingPhase) "✨ Memorize the glowing tiles..." else "Tap remembered tiles: ${selectedGridCells.size}/${puzzle.gridHighlightedCells.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrainPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (r in 0 until size) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            for (c in 0 until size) {
                                                val idx = r * size + c
                                                val isLit = if (isMemorizingPhase || session.hasSubmittedCurrentRound) {
                                                    idx in puzzle.gridHighlightedCells
                                                } else {
                                                    idx in selectedGridCells
                                                }
                                                val tileRotation by animateFloatAsState(
                                                    targetValue = if (isLit) 180f else 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMediumLow
                                                    ),
                                                    label = "tile_rot_$idx"
                                                )
                                                val tileScale by animateFloatAsState(
                                                    targetValue = if (isLit) 1.03f else 0.97f,
                                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                                    label = "tile_scale_$idx"
                                                )
                                                Surface(
                                                    onClick = {
                                                        if (!isMemorizingPhase && !session.hasSubmittedCurrentRound) {
                                                            selectedGridCells = if (idx in selectedGridCells) {
                                                                selectedGridCells - idx
                                                            } else {
                                                                selectedGridCells + idx
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .scale(tileScale)
                                                        .graphicsLayer {
                                                            rotationY = tileRotation
                                                            cameraDistance = 10f * density
                                                        }
                                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (isLit) Color(0xFF4F46E5) else MaterialTheme.colorScheme.surfaceVariant,
                                                    border = BorderStroke(
                                                        width = if (isLit) 2.dp else 1.dp,
                                                        color = if (isLit) Color(0xFF38BDF8) else BrainPrimary.copy(alpha = 0.25f)
                                                    )
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        if (isLit) {
                                                            Text(
                                                                text = "✦",
                                                                color = Color.White,
                                                                fontSize = 22.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (!isMemorizingPhase && !session.hasSubmittedCurrentRound) {
                                    SafeActionButton(
                                        text = "Submit Pattern",
                                        onClick = {
                                            val elapsed = System.currentTimeMillis() - roundStartMillis
                                            val correct = selectedGridCells == puzzle.gridHighlightedCells
                                            session = BrainGameSessionManager.submitAnswer(session, correct, elapsed)
                                        },
                                        enabled = selectedGridCells.isNotEmpty(),
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = BrainPrimary
                                    )
                                }
                            }

                            // Visual Search Target Interactive N×N Symbol Grid
                            if (puzzle.mechanic == BrainGameMechanic.VISUAL_SEARCH_GRID && puzzle.gridSize > 0) {
                                val size = puzzle.gridSize
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (r in 0 until size) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            for (c in 0 until size) {
                                                val idx = r * size + c
                                                val symbol = puzzle.gridSymbols.getOrElse(idx) { "" }
                                                val isTarget = idx == puzzle.correctOptionIndex
                                                Surface(
                                                    onClick = {
                                                        if (!session.hasSubmittedCurrentRound) {
                                                            val elapsed = System.currentTimeMillis() - roundStartMillis
                                                            session = BrainGameSessionManager.submitAnswer(session, isTarget, elapsed)
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (session.hasSubmittedCurrentRound && isTarget) {
                                                        SuccessGreen.copy(alpha = 0.25f)
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceVariant
                                                    },
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (session.hasSubmittedCurrentRound && isTarget) SuccessGreen else BrainPrimary.copy(alpha = 0.18f)
                                                    )
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(text = symbol, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Standard Multiple-Choice Options (after memorize phase completes)
                            if (!isMemorizingPhase && puzzle.options.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    puzzle.options.forEachIndexed { idx, opt ->
                                        val isCorrectOpt = idx == puzzle.correctOptionIndex
                                        val bg = when {
                                            !session.hasSubmittedCurrentRound -> MaterialTheme.colorScheme.surfaceVariant
                                            isCorrectOpt -> SuccessGreen.copy(alpha = 0.20f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                        }
                                        Surface(
                                            onClick = rememberDebouncedClick {
                                                if (!session.hasSubmittedCurrentRound) {
                                                    val elapsed = System.currentTimeMillis() - roundStartMillis
                                                    session = BrainGameSessionManager.submitAnswer(session, isCorrectOpt, elapsed)
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 54.dp),
                                            shape = RoundedCornerShape(16.dp),
                                            color = bg,
                                            border = BorderStroke(
                                                if (session.hasSubmittedCurrentRound && isCorrectOpt) 2.dp else 1.dp,
                                                if (session.hasSubmittedCurrentRound && isCorrectOpt) SuccessGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                            )
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Text(text = opt, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Instant Explanation & Next Round Button
                if (session.hasSubmittedCurrentRound && !session.isCompleted) {
                    val wasCorrect = session.lastAnswerCorrect == true
                    InfoBannerCard(
                        title = if (wasCorrect) "Correct Answer!" else "Learn from This Round",
                        body = session.lastFeedbackMessage,
                        accentColor = if (wasCorrect) SuccessGreen else ErrorRed
                    )
                    SafeActionButton(
                        text = if (session.currentRound + 1 >= session.totalRounds) "Finish Session" else "Next Round",
                        onClick = {
                            session = BrainGameSessionManager.advanceRound(session, randomizedPractice)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = BrainPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }

    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = { showPauseDialog = false },
            title = { Text("Game Paused") },
            text = { Text("Your timer is paused safely. Resume whenever you're ready.") },
            confirmButton = {
                TextButton(onClick = { showPauseDialog = false }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text("Resume")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPauseDialog = false
                    onBack()
                }) {
                    Text("Exit Game")
                }
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Leave Active Game?") },
            text = { Text("Your current round has not finished yet. Leaving now will cancel this session's timer cleanly.") },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    onBack()
                }) { Text("Leave") }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Stay") }
            }
        )
    }
}
