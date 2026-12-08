package com.neuroverse.app

import com.neuroverse.app.games.DifficultyScaler
import com.neuroverse.app.models.DifficultyStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DifficultyScalerTest {

    @Test
    fun allSevenStageBoundariesMatchSpecification() {
        assertEquals(DifficultyStage.BEGINNER, DifficultyScaler.stageForLevel(1))
        assertEquals(DifficultyStage.BEGINNER, DifficultyScaler.stageForLevel(100))
        assertEquals(DifficultyStage.BASIC, DifficultyScaler.stageForLevel(101))
        assertEquals(DifficultyStage.BASIC, DifficultyScaler.stageForLevel(250))
        assertEquals(DifficultyStage.INTERMEDIATE, DifficultyScaler.stageForLevel(251))
        assertEquals(DifficultyStage.INTERMEDIATE, DifficultyScaler.stageForLevel(400))
        assertEquals(DifficultyStage.ADVANCED, DifficultyScaler.stageForLevel(401))
        assertEquals(DifficultyStage.ADVANCED, DifficultyScaler.stageForLevel(550))
        assertEquals(DifficultyStage.EXPERT, DifficultyScaler.stageForLevel(551))
        assertEquals(DifficultyStage.EXPERT, DifficultyScaler.stageForLevel(700))
        assertEquals(DifficultyStage.MASTER, DifficultyScaler.stageForLevel(701))
        assertEquals(DifficultyStage.MASTER, DifficultyScaler.stageForLevel(850))
        assertEquals(DifficultyStage.GRANDMASTER, DifficultyScaler.stageForLevel(851))
        assertEquals(DifficultyStage.GRANDMASTER, DifficultyScaler.stageForLevel(1000))
    }

    @Test
    fun complexityScalesUpIntelligentlyWithLevel() {
        val low = DifficultyScaler.paramsForLevel(1)
        val high = DifficultyScaler.paramsForLevel(950)
        assertTrue(high.sequenceLength > low.sequenceLength)
        assertTrue(high.gridSize > low.gridSize)
        assertTrue(high.maxNumber > low.maxNumber)
        assertTrue(high.basePoints > low.basePoints)
    }

    @Test
    fun scoringIsDeterministic() {
        val scoreA = DifficultyScaler.calculatePoints(basePoints = 120, isCorrect = true, responseTimeMs = 4500L, streakCount = 3)
        val scoreB = DifficultyScaler.calculatePoints(basePoints = 120, isCorrect = true, responseTimeMs = 4500L, streakCount = 3)
        assertEquals(scoreA, scoreB)
        assertEquals(0, DifficultyScaler.calculatePoints(basePoints = 120, isCorrect = false, responseTimeMs = 1000L, streakCount = 3))
    }
}
