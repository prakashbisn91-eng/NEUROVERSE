package com.neuroverse.app.ui.brainarena

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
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

    var session by remember(gameId, level, playMode) {
        mutableStateOf(BrainGameSessionManager.startSession(game, level, playMode, randomizedPractice))
    }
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
        if (isMemorizingPhase && !effectivelyPaused) {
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
            val answered = (session.currentRound + if (session.hasSubmittedCurrentRound) 1 else 0).coerceAtLeast(1)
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
            // Top HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Round ${session.currentRound + 1}/${session.totalRounds}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Score: ${session.score}",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrainPrimary,
                    fontWeight = FontWeight.Bold
                )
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
                            secondsRemaining = scaledParams.roundTimeSeconds
                            hasRecordedResult = false
                        },
                        modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart game")
                    }
                }
            }

            LinearProgressIndicator(
                progress = { ((session.currentRound + if (session.hasSubmittedCurrentRound) 1 else 0).toFloat() / session.totalRounds.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = BrainPrimary
            )

            if (session.isCompleted) {
                // End-of-Session Summary Card
                val accuracy = if (session.totalRounds > 0) (session.correctCount * 100) / session.totalRounds else 0
                val passed = session.correctCount >= 3 && !(playMode == GamePlayMode.ACCURACY && session.correctCount < session.totalRounds)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (passed) "Level ${session.level} Cleared!" else "Session Complete",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (passed) SuccessGreen else BrainPrimary
                        )
                        Text(
                            text = "Score: ${session.score} • Accuracy: $accuracy% (${session.correctCount}/${session.totalRounds})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (passed) "Your progress and XP have been saved automatically." else "Review the tutorial tips and try again to unlock the next level.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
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
            } else {
                // Active Puzzle Area
                val puzzle = session.currentPuzzle

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (puzzle.subPrompt.isNotBlank()) {
                            Text(
                                text = puzzle.subPrompt,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrainPrimary
                            )
                        }

                        if (isMemorizingPhase && puzzle.memorySequence.isNotEmpty()) {
                            Text("MEMORIZE THIS SEQUENCE", style = MaterialTheme.typography.labelLarge, color = BrainPrimary)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrainPrimary.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = puzzle.memorySequence.joinToString("  •  "),
                                    style = MaterialTheme.typography.headlineSmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 22.dp, horizontal = 12.dp),
                                    color = BrainPrimary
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
                                "RED" -> Color(0xFFDC2626)
                                "BLUE" -> Color(0xFF2563EB)
                                "GREEN" -> Color(0xFF16A34A)
                                "ORANGE" -> Color(0xFFEA580C)
                                else -> BrainPrimary
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = puzzle.stroopWord,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = inkColor
                                )
                            }
                        }

                        // Visual Grid Memory Interactive N×N Grid
                        if (puzzle.mechanic == BrainGameMechanic.VISUAL_GRID_MEMORY && puzzle.gridSize > 0) {
                            val size = puzzle.gridSize
                            Text(
                                text = if (isMemorizingPhase) "Memorize the glowing tiles..." else "Selected: ${selectedGridCells.size}/${puzzle.gridHighlightedCells.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrainPrimary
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
                                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isLit) BrainPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(1.dp, BrainPrimary.copy(alpha = 0.25f))
                                            ) {}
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
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (session.hasSubmittedCurrentRound && isTarget) {
                                                    SuccessGreen.copy(alpha = 0.25f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant
                                                }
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
                                            .defaultMinSize(minHeight = 52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = bg,
                                        border = BorderStroke(
                                            1.dp,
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
