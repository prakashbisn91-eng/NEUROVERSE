package com.neuroverse.app.ui.brainarena

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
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
import com.neuroverse.app.ui.components.MetricPill
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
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

    // 3 Dedicated Extra Lumosity-Style Arcade Games (all 20 original games remain 100% playable!)
    val isTrainArcade = game.id == "arcade_train_switch"
    val isSpeedCardArcade = game.id == "arcade_speed_cards"
    val isBubbleMathArcade = game.id == "arcade_bubble_math"
    val isCardPairsArcade = game.id == "arcade_card_pairs"
    val isSkyFlockArcade = game.id == "arcade_lost_migration"
    val isColorSurgeArcade = game.id == "arcade_color_match"
    val isOrbitTapArcade = game.id == "arcade_number_orbit"
    val isSimonPulseArcade = game.id == "arcade_simon_pulse"
    val isEquationBlitzArcade = game.id == "arcade_equation_blitz"
    val isDualNBackArcade = game.id == "arcade_nback_pro"
    val isKnightPathArcade = game.id == "arcade_knight_path"
    val isMemoryPalaceArcade = game.id == "arcade_memory_palace"
    val isRavenMatrixArcade = game.id == "arcade_raven_matrix"
    val isMultitaskDashArcade = game.id == "arcade_multitask_dash"
    val isSpeedReaderArcade = game.id == "arcade_speed_reader"
    val isDedicatedArcade = isTrainArcade || isSpeedCardArcade || isBubbleMathArcade ||
        isCardPairsArcade || isSkyFlockArcade || isColorSurgeArcade || isOrbitTapArcade ||
        isSimonPulseArcade || isEquationBlitzArcade || isDualNBackArcade ||
        isKnightPathArcade || isMemoryPalaceArcade || isRavenMatrixArcade ||
        isMultitaskDashArcade || isSpeedReaderArcade

    var session by remember(gameId, level, playMode) {
        mutableStateOf(BrainGameSessionManager.startSession(game, level, playMode, randomizedPractice))
    }
    var arcadeRunKey by remember(gameId, level, playMode) { mutableIntStateOf(0) }
    var liveArcadeScore by remember(session.sessionId) { mutableIntStateOf(0) }
    var liveArcadeDone by remember(session.sessionId) { mutableIntStateOf(0) }
    var liveArcadeTotal by remember(session.sessionId) { mutableIntStateOf(if (isTrainArcade) 6 else 10) }

    var selectedOptionIdx by remember(session.currentPuzzle.id) { mutableIntStateOf(-1) }
    var showPauseDialog by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var hasRecordedResult by remember(session.sessionId) { mutableStateOf(false) }

    // Memorize phase state (for Sequence & Grid Memory games)
    var isMemorizingPhase by remember(session.currentPuzzle.id) {
        mutableStateOf(
            !isDedicatedArcade && (
                session.currentPuzzle.mechanic == BrainGameMechanic.MEMORY_SEQUENCE ||
                    session.currentPuzzle.mechanic == BrainGameMechanic.REVERSE_MEMORY_SEQUENCE ||
                    session.currentPuzzle.mechanic == BrainGameMechanic.VISUAL_GRID_MEMORY
                )
        )
    }
    val memorizeProgress = remember(session.currentPuzzle.id) { Animatable(1f) }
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

    // Keep Neuro AI aware of the active game puzzle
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

    // Smooth draining memorize bar countdown
    LaunchedEffect(session.currentPuzzle.id, isMemorizingPhase, effectivelyPaused) {
        if (!isDedicatedArcade && isMemorizingPhase && !effectivelyPaused) {
            val durationMs = session.currentPuzzle.memoryDisplayMillis.coerceAtLeast(1800L).toInt()
            memorizeProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
            )
            isMemorizingPhase = false
            roundStartMillis = System.currentTimeMillis()
        }
    }

    // Timed mode countdown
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

    // Record progress once when completed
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
                title = game.title,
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
            // Pro Arcade HUD Bar
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isDedicatedArcade && !session.isCompleted) {
                                "$liveArcadeDone / $liveArcadeTotal"
                            } else {
                                "Round ${session.currentRound + 1}/${session.totalRounds}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (playMode == GamePlayMode.TIMED) {
                            Text(
                                text = "⏱ ${secondsRemaining}s left",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (secondsRemaining <= 10) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isDedicatedArcade && session.streak >= 2) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = XpAmber.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = XpAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "x${session.streak}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFB45309)
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrainPrimary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "⚡ $displayedScore",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrainPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { showPauseDialog = true },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = "Pause game")
                        }
                        IconButton(
                            onClick = {
                                session = BrainGameSessionManager.startSession(game, level, playMode, randomizedPractice)
                                arcadeRunKey += 1
                                liveArcadeScore = 0
                                liveArcadeDone = 0
                                selectedOptionIdx = -1
                                secondsRemaining = scaledParams.roundTimeSeconds
                                hasRecordedResult = false
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Restart game")
                        }
                    }
                }
            }

            if (!isDedicatedArcade) {
                LinearProgressIndicator(
                    progress = { ((session.currentRound + if (session.hasSubmittedCurrentRound) 1 else 0).toFloat() / session.totalRounds.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = BrainPrimary
                )
            }

            if (session.isCompleted) {
                // Pro End-of-Session Victory Card
                val accuracy = if (session.totalRounds > 0) (session.correctCount * 100) / session.totalRounds else 0
                val passed = session.correctCount >= (session.totalRounds * 0.6).toInt().coerceAtLeast(3) &&
                    !(playMode == GamePlayMode.ACCURACY && session.correctCount < session.totalRounds)
                val avgSec = if (session.totalRounds > 0) {
                    String.format("%.1fs", (session.totalResponseTimeMs / 1000.0) / session.totalRounds.coerceAtLeast(1))
                } else "0.0s"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    border = BorderStroke(1.5.dp, if (passed) SuccessGreen.copy(alpha = 0.55f) else BrainPrimary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        if (passed) listOf(Color(0xFF10B981), Color(0xFF06B6D4))
                                        else listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Text(
                            text = if (passed) "Level ${session.level} Cleared!" else "Session Complete",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (passed) SuccessGreen else BrainPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricPill("Score", "${session.score}", BrainPrimary, Modifier.weight(1f))
                            MetricPill("Accuracy", "$accuracy%", SuccessGreen, Modifier.weight(1f))
                            MetricPill("Avg Pace", avgSec, XpAmber, Modifier.weight(1f))
                        }
                        Text(
                            text = if (passed) "Awesome work! Your progress and XP have been saved automatically." else "Great practice! Play again to master this level and unlock the next one.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                                selectedOptionIdx = -1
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
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Back to Game Hub", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (isTrainArcade) {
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
            } else if (isBubbleMathArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    BubbleMathAnimatedGame(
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
            } else if (isCardPairsArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    CardPairFlipAnimatedGame(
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
            } else if (isSkyFlockArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    SkyFlockAnimatedGame(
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
            } else if (isColorSurgeArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    ColorSurgeAnimatedGame(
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
            } else if (isOrbitTapArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    OrbitNumberTapAnimatedGame(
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
            } else if (isSimonPulseArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    SimonNeonPulseAnimatedGame(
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
            } else if (isEquationBlitzArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    EquationBlitzAnimatedGame(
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
            } else if (isDualNBackArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    DualNBackProAnimatedGame(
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
            } else if (isKnightPathArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    ChessKnightPathAnimatedGame(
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
            } else if (isMemoryPalaceArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    MemoryPalaceFaceNameAnimatedGame(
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
            } else if (isRavenMatrixArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    RavenIqMatrixAnimatedGame(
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
            } else if (isMultitaskDashArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    SplitScreenMultitaskAnimatedGame(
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
            } else if (isSpeedReaderArcade) {
                androidx.compose.runtime.key(session.sessionId, arcadeRunKey) {
                    SpeedReadingPacerAnimatedGame(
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
                // ================================================================
                // UPGRADED PRO ANIMATED UI FOR ALL 20 EXISTING BRAIN ARENA GAMES
                // ================================================================
                AnimatedContent(
                    targetState = session.currentPuzzle,
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = tween(280)) { it / 3 } + fadeIn(tween(280)) + scaleIn(initialScale = 0.96f)) togetherWith
                            (slideOutHorizontally(animationSpec = tween(200)) { -it / 3 } + fadeOut(tween(200)))
                    },
                    label = "puzzle_transition"
                ) { puzzle ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = BorderStroke(1.dp, BrainPrimary.copy(alpha = 0.14f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Styled Category / Rule Pill
                            if (puzzle.subPrompt.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BrainPrimary.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, BrainPrimary.copy(alpha = 0.22f))
                                ) {
                                    Text(
                                        text = puzzle.subPrompt.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrainPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            // Sequence Memory Animated Glowing Tile Cards + Draining Bar
                            if (isMemorizingPhase && puzzle.memorySequence.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "✨ MEMORIZE THIS SEQUENCE",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrainPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    LinearProgressIndicator(
                                        progress = { memorizeProgress.value.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = Color(0xFF06B6D4)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(0xFF1E1B4B), Color(0xFF4338CA), Color(0xFF0891B2))
                                                )
                                            )
                                            .padding(vertical = 22.dp, horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            puzzle.memorySequence.forEach { token ->
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = Color.White.copy(alpha = 0.18f),
                                                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f))
                                                ) {
                                                    Text(
                                                        text = token,
                                                        fontSize = 24.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = "Hold the tiles in mind — answer options appear automatically...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                // Prompt Stage Box
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(BrainPrimary.copy(alpha = 0.06f))
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = puzzle.prompt,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Stroop Neon Dark Stage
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
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                                            )
                                        )
                                        .padding(vertical = 28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = puzzle.stroopWord,
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = inkColor,
                                        letterSpacing = 4.sp
                                    )
                                }
                            }

                            // Lumosity-Style 3D Flipping Memory Matrix Grid
                            if (puzzle.mechanic == BrainGameMechanic.VISUAL_GRID_MEMORY && puzzle.gridSize > 0) {
                                val size = puzzle.gridSize
                                if (isMemorizingPhase) {
                                    LinearProgressIndicator(
                                        progress = { memorizeProgress.value.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = Color(0xFF06B6D4)
                                    )
                                }
                                Text(
                                    text = if (isMemorizingPhase) "✨ Memorize the glowing tiles..." else "Tap remembered tiles: ${selectedGridCells.size}/${puzzle.gridHighlightedCells.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrainPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (r in 0 until size) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            for (c in 0 until size) {
                                                val idx = r * size + c
                                                val isTargetTile = idx in puzzle.gridHighlightedCells
                                                val isSelectedTile = idx in selectedGridCells
                                                val isLit = if (isMemorizingPhase || session.hasSubmittedCurrentRound) {
                                                    isTargetTile
                                                } else {
                                                    isSelectedTile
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
                                                    targetValue = if (isLit) 1.03f else 0.96f,
                                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                                    label = "tile_scale_$idx"
                                                )
                                                val tileColor = when {
                                                    session.hasSubmittedCurrentRound && isTargetTile -> SuccessGreen
                                                    session.hasSubmittedCurrentRound && isSelectedTile && !isTargetTile -> ErrorRed
                                                    isLit -> Color(0xFF4338CA)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                }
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
                                                    color = tileColor,
                                                    border = BorderStroke(
                                                        width = if (isLit) 2.dp else 1.dp,
                                                        color = if (isLit) Color(0xFF38BDF8) else BrainPrimary.copy(alpha = 0.22f)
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
                                if (puzzle.gridTargetSymbol.isNotBlank()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFF4338CA),
                                            shadowElevation = 4.dp
                                        ) {
                                            Text(
                                                text = "FIND TARGET:  ${puzzle.gridTargetSymbol}",
                                                color = Color.White,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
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
                                                        if (session.hasSubmittedCurrentRound && isTarget) 2.dp else 1.dp,
                                                        if (session.hasSubmittedCurrentRound && isTarget) SuccessGreen else BrainPrimary.copy(alpha = 0.2f)
                                                    )
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(text = symbol, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // PRO ANIMATED OPTION CARDS (A / B / C / D Badges, Spring Scale & Glow Reveal)
                            if (!isMemorizingPhase && puzzle.options.isNotEmpty()) {
                                val optionLabels = listOf("A", "B", "C", "D", "E", "F")
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    puzzle.options.forEachIndexed { idx, opt ->
                                        val isCorrectOpt = idx == puzzle.correctOptionIndex
                                        val isUserSelected = idx == selectedOptionIdx
                                        val submitted = session.hasSubmittedCurrentRound

                                        val optScale by animateFloatAsState(
                                            targetValue = when {
                                                submitted && isCorrectOpt -> 1.02f
                                                submitted && isUserSelected && !isCorrectOpt -> 0.97f
                                                else -> 1f
                                            },
                                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                            label = "opt_scale_$idx"
                                        )

                                        val bgColor by animateColorAsState(
                                            targetValue = when {
                                                !submitted -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                                                isCorrectOpt -> SuccessGreen.copy(alpha = 0.16f)
                                                isUserSelected && !isCorrectOpt -> ErrorRed.copy(alpha = 0.16f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                                            },
                                            animationSpec = tween(220),
                                            label = "opt_bg_$idx"
                                        )

                                        val borderColor by animateColorAsState(
                                            targetValue = when {
                                                !submitted -> BrainPrimary.copy(alpha = 0.18f)
                                                isCorrectOpt -> SuccessGreen
                                                isUserSelected && !isCorrectOpt -> ErrorRed
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                                            },
                                            animationSpec = tween(220),
                                            label = "opt_border_$idx"
                                        )

                                        val badgeBg = when {
                                            submitted && isCorrectOpt -> SuccessGreen
                                            submitted && isUserSelected && !isCorrectOpt -> ErrorRed
                                            else -> BrainPrimary.copy(alpha = 0.14f)
                                        }
                                        val badgeTextColor = if (submitted && (isCorrectOpt || isUserSelected)) {
                                            Color.White
                                        } else {
                                            BrainPrimary
                                        }

                                        val stroopDotColor = if (puzzle.mechanic == BrainGameMechanic.STROOP_IMPULSE_CONTROL) {
                                            when (opt.trim().uppercase()) {
                                                "RED" -> Color(0xFFEF4444)
                                                "BLUE" -> Color(0xFF3B82F6)
                                                "GREEN" -> Color(0xFF10B981)
                                                "ORANGE" -> Color(0xFFF97316)
                                                "YELLOW" -> Color(0xFFEAB308)
                                                else -> null
                                            }
                                        } else null

                                        Surface(
                                            onClick = rememberDebouncedClick {
                                                if (!session.hasSubmittedCurrentRound) {
                                                    selectedOptionIdx = idx
                                                    val elapsed = System.currentTimeMillis() - roundStartMillis
                                                    session = BrainGameSessionManager.submitAnswer(session, isCorrectOpt, elapsed)
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .scale(optScale)
                                                .defaultMinSize(minHeight = 58.dp),
                                            shape = RoundedCornerShape(18.dp),
                                            color = bgColor,
                                            border = BorderStroke(
                                                width = if (submitted && (isCorrectOpt || isUserSelected)) 2.dp else 1.2.dp,
                                                color = borderColor
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(stroopDotColor ?: badgeBg),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = optionLabels.getOrElse(idx) { "${idx + 1}" },
                                                        color = if (stroopDotColor != null) Color.White else badgeTextColor,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                                Text(
                                                    text = opt,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (submitted && isCorrectOpt) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = "Correct",
                                                        tint = SuccessGreen,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                } else if (submitted && isUserSelected && !isCorrectOpt) {
                                                    Icon(
                                                        imageVector = Icons.Default.Cancel,
                                                        contentDescription = "Incorrect",
                                                        tint = ErrorRed,
                                                        modifier = Modifier.size(24.dp)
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

                // Instant Explanation & Next Round Button
                if (session.hasSubmittedCurrentRound && !session.isCompleted) {
                    val wasCorrect = session.lastAnswerCorrect == true
                    InfoBannerCard(
                        title = if (wasCorrect) "✓ Spot On!" else "✗ Learn from This Round",
                        body = session.lastFeedbackMessage,
                        accentColor = if (wasCorrect) SuccessGreen else ErrorRed
                    )
                    SafeActionButton(
                        text = if (session.currentRound + 1 >= session.totalRounds) "Finish Session →" else "Next Round →",
                        onClick = {
                            selectedOptionIdx = -1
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
