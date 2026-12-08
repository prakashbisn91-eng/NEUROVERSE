package com.neuroverse.app

import com.neuroverse.app.games.BrainGameSessionManager
import com.neuroverse.app.games.BrainPuzzleEngine
import com.neuroverse.app.games.GameCatalog
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.GamePlayMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrainPuzzleEngineTest {

    @Test
    fun allTenCognitiveCategoriesHavePlayableGames() {
        for (category in CognitiveCategory.entries) {
            val games = GameCatalog.getByCategory(category)
            assertTrue("Category ${category.displayName} must have at least 1 game", games.isNotEmpty())
        }
    }

    @Test
    fun everyGameGeneratesValidSolvablePuzzlesAcrossAllStages() {
        val sampleLevels = listOf(1, 50, 100, 101, 250, 251, 400, 401, 550, 551, 700, 701, 850, 851, 980, 1000)
        for (game in GameCatalog.allGames) {
            for (level in sampleLevels) {
                val puzzle = BrainPuzzleEngine.generatePuzzle(game, level, roundIndex = 0)
                assertTrue("Invalid puzzle for ${game.id} at level $level", puzzle.isValid())
                assertTrue("Hint must not be blank for ${game.id}", puzzle.hintText.isNotBlank())
                assertTrue("Explanation must not be blank for ${game.id}", puzzle.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun sessionManagerPreventsDuplicateSubmissionScoring() {
        val game = GameCatalog.allGames.first()
        val initial = BrainGameSessionManager.startSession(game, level = 1, playMode = GamePlayMode.CAMPAIGN)
        val afterFirst = BrainGameSessionManager.submitAnswer(initial, isCorrect = true, responseTimeMs = 2500L)
        val afterDuplicate = BrainGameSessionManager.submitAnswer(afterFirst, isCorrect = true, responseTimeMs = 2500L)

        assertEquals(afterFirst.score, afterDuplicate.score)
        assertEquals(1, afterDuplicate.correctCount)
    }
}
