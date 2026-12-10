package com.neuroverse.app.games

import com.neuroverse.app.models.BrainGameDefinition
import com.neuroverse.app.models.BrainPuzzle
import com.neuroverse.app.models.GamePlayMode

data class BrainSessionState(
    val sessionId: String,
    val game: BrainGameDefinition,
    val level: Int,
    val playMode: GamePlayMode,
    val totalRounds: Int = 5,
    val currentRound: Int = 0,
    val currentPuzzle: BrainPuzzle,
    val score: Int = 0,
    val correctCount: Int = 0,
    val streak: Int = 0,
    val consecutiveMisses: Int = 0,
    val dynamicLevelOffset: Int = 0,
    val flowStateLabel: String = "Balanced Focus",
    val totalResponseTimeMs: Long = 0L,
    val isPaused: Boolean = false,
    val isCompleted: Boolean = false,
    val hasSubmittedCurrentRound: Boolean = false,
    val lastAnswerCorrect: Boolean? = null,
    val lastFeedbackMessage: String = ""
)

object BrainGameSessionManager {

    fun startSession(
        game: BrainGameDefinition,
        level: Int,
        playMode: GamePlayMode,
        randomizedPractice: Boolean = false
    ): BrainSessionState {
        val seed = if (randomizedPractice) System.nanoTime() else null
        val firstPuzzle = BrainPuzzleEngine.generatePuzzle(game, level, roundIndex = 0, seedOverride = seed)
        return BrainSessionState(
            sessionId = "${game.id}_${level}_${System.currentTimeMillis()}",
            game = game,
            level = level.coerceIn(1, 1000),
            playMode = playMode,
            totalRounds = 5,
            currentRound = 0,
            currentPuzzle = firstPuzzle
        )
    }

    /**
     * Evaluates an answer with built-in duplicate submission protection
     * and Dynamic Fatigue & Focus Radar (auto-adapting difficulty!).
     */
    fun submitAnswer(
        state: BrainSessionState,
        isCorrect: Boolean,
        responseTimeMs: Long
    ): BrainSessionState {
        if (state.isCompleted || state.hasSubmittedCurrentRound) return state

        val newStreak = if (isCorrect) state.streak + 1 else 0
        val newMisses = if (isCorrect) 0 else state.consecutiveMisses + 1

        // Dynamic Fatigue & Focus Radar: boost to Flow State on fast streaks, soften on fatigue
        val (newOffset, newFlowLabel) = when {
            newStreak >= 3 && responseTimeMs < 7500L -> (state.dynamicLevelOffset + 35).coerceAtMost(120) to "Flow State (+Harder)"
            newMisses >= 2 || responseTimeMs > 18000L -> (state.dynamicLevelOffset - 30).coerceAtLeast(-80) to "Recovery Mode (Easier)"
            else -> state.dynamicLevelOffset to "Balanced Focus"
        }

        val pointsEarned = DifficultyScaler.calculatePoints(
            basePoints = state.currentPuzzle.basePoints,
            isCorrect = isCorrect,
            responseTimeMs = responseTimeMs,
            streakCount = state.streak
        )

        val failedAccuracyMode = state.playMode == GamePlayMode.ACCURACY && !isCorrect
        val feedback = if (isCorrect) {
            "+$pointsEarned pts! ${state.currentPuzzle.explanation}"
        } else {
            "Not quite. ${state.currentPuzzle.explanation}"
        }

        return state.copy(
            score = state.score + pointsEarned,
            correctCount = state.correctCount + if (isCorrect) 1 else 0,
            streak = newStreak,
            consecutiveMisses = newMisses,
            dynamicLevelOffset = newOffset,
            flowStateLabel = newFlowLabel,
            totalResponseTimeMs = state.totalResponseTimeMs + responseTimeMs.coerceAtLeast(100L),
            hasSubmittedCurrentRound = true,
            lastAnswerCorrect = isCorrect,
            lastFeedbackMessage = feedback,
            isCompleted = failedAccuracyMode
        )
    }

    fun advanceRound(
        state: BrainSessionState,
        randomizedPractice: Boolean = false
    ): BrainSessionState {
        if (state.isCompleted) return state
        val nextRound = state.currentRound + 1
        if (nextRound >= state.totalRounds) {
            return state.copy(isCompleted = true)
        }
        val seed = if (randomizedPractice) System.nanoTime() + nextRound else null
        val adaptedLevel = (state.level + state.dynamicLevelOffset).coerceIn(1, 1000)
        val nextPuzzle = BrainPuzzleEngine.generatePuzzle(
            game = state.game,
            level = adaptedLevel,
            roundIndex = nextRound,
            seedOverride = seed
        )
        return state.copy(
            currentRound = nextRound,
            currentPuzzle = nextPuzzle,
            hasSubmittedCurrentRound = false,
            lastAnswerCorrect = null,
            lastFeedbackMessage = ""
        )
    }
}
