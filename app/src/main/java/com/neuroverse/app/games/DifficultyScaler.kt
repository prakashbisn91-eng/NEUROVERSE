package com.neuroverse.app.games

import com.neuroverse.app.models.DifficultyStage
import kotlin.math.roundToInt

data class ScaledDifficultyParams(
    val level: Int,
    val stage: DifficultyStage,
    val stageIndex: Int, // 0..6
    val sequenceLength: Int,
    val gridSize: Int,
    val gridTargets: Int,
    val maxNumber: Int,
    val stepDepth: Int,
    val displayTimeMs: Long,
    val roundTimeSeconds: Int,
    val basePoints: Int
)

object DifficultyScaler {

    fun stageForLevel(level: Int): DifficultyStage {
        val clamped = level.coerceIn(1, 1000)
        return when (clamped) {
            in 1..100 -> DifficultyStage.BEGINNER
            in 101..250 -> DifficultyStage.BASIC
            in 251..400 -> DifficultyStage.INTERMEDIATE
            in 401..550 -> DifficultyStage.ADVANCED
            in 551..700 -> DifficultyStage.EXPERT
            in 701..850 -> DifficultyStage.MASTER
            else -> DifficultyStage.GRANDMASTER
        }
    }

    fun paramsForLevel(level: Int): ScaledDifficultyParams {
        val clamped = level.coerceIn(1, 1000)
        val stage = stageForLevel(clamped)
        val stageIdx = stage.ordinal // 0..6
        val withinStageFraction = (clamped - stage.minLevel).toFloat() /
            (stage.maxLevel - stage.minLevel).coerceAtLeast(1).toFloat()

        val sequenceLength = (3 + stageIdx + if (withinStageFraction > 0.6f) 1 else 0).coerceIn(3, 10)
        val gridSize = when (stageIdx) {
            0, 1 -> 3
            2, 3 -> 4
            4, 5 -> 5
            else -> 6
        }
        val maxTargets = (gridSize * gridSize) / 2
        val gridTargets = (3 + stageIdx + if (withinStageFraction > 0.5f) 1 else 0).coerceIn(3, maxTargets.coerceAtLeast(3))

        val maxNumber = when (stageIdx) {
            0 -> 15 + (withinStageFraction * 15).roundToInt()
            1 -> 35 + (withinStageFraction * 35).roundToInt()
            2 -> 80 + (withinStageFraction * 70).roundToInt()
            3 -> 160 + (withinStageFraction * 140).roundToInt()
            4 -> 350 + (withinStageFraction * 250).roundToInt()
            5 -> 650 + (withinStageFraction * 350).roundToInt()
            else -> 1200 + (withinStageFraction * 800).roundToInt()
        }

        val stepDepth = (1 + stageIdx / 2).coerceIn(1, 4)

        // Display time scales with sequence length so harder levels stay fair and solvable
        val displayTimeMs = (1800L + sequenceLength * 550L - stageIdx * 120L).coerceAtLeast(2000L)

        // Generous time per puzzle in Timed mode; difficulty comes from complexity, not unfair clocks
        val roundTimeSeconds = (45 + stageIdx * 5).coerceIn(45, 75)

        val basePoints = 100 + stageIdx * 40 + (withinStageFraction * 25).roundToInt()

        return ScaledDifficultyParams(
            level = clamped,
            stage = stage,
            stageIndex = stageIdx,
            sequenceLength = sequenceLength,
            gridSize = gridSize,
            gridTargets = gridTargets,
            maxNumber = maxNumber,
            stepDepth = stepDepth,
            displayTimeMs = displayTimeMs,
            roundTimeSeconds = roundTimeSeconds,
            basePoints = basePoints
        )
    }

    /**
     * Deterministic scoring calculation: same inputs always produce identical score.
     */
    fun calculatePoints(
        basePoints: Int,
        isCorrect: Boolean,
        responseTimeMs: Long,
        streakCount: Int
    ): Int {
        if (!isCorrect) return 0
        val clampedTime = responseTimeMs.coerceIn(200L, 60_000L)
        val speedBonus = when {
            clampedTime <= 3_000L -> 40
            clampedTime <= 7_000L -> 25
            clampedTime <= 15_000L -> 10
            else -> 0
        }
        val streakBonus = (streakCount.coerceAtLeast(0).coerceAtMost(10)) * 10
        return basePoints + speedBonus + streakBonus
    }
}
