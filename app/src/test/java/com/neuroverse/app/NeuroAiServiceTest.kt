package com.neuroverse.app

import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NeuroAiServiceTest {

    @Test
    fun challengeModeBlocksAssistanceDuringLiveChallenge() = runTest {
        val ctx = ActiveScreenContext(
            screenName = "Brain Arena",
            activeGameTitle = "Number Pattern Puzzles",
            activePuzzleHint = "Check differences",
            activePuzzleExplanation = "Answer is 26",
            isChallengeRunning = true
        )
        val res = NeuroAiService.ask(
            userPrompt = "Give me a hint",
            mode = AiAssistanceMode.CHALLENGE,
            screenContext = ctx,
            backendUrl = ""
        )
        assertTrue(res.text.contains("Challenge Mode", ignoreCase = true))
        assertFalse(res.text.contains("26"))
    }

    @Test
    fun hintModeGivesStrategicHintWithoutRevealingDirectAnswer() = runTest {
        val ctx = ActiveScreenContext(
            screenName = "Brain Arena",
            activeGameTitle = "Number Pattern Puzzles",
            activePuzzleHint = "Check the gap between consecutive numbers.",
            activePuzzleExplanation = "Answer is 26.",
            isChallengeRunning = true
        )
        val res = NeuroAiService.ask(
            userPrompt = "I am stuck, give me a hint",
            mode = AiAssistanceMode.HINT,
            screenContext = ctx,
            backendUrl = ""
        )
        assertTrue(res.text.contains("Check the gap"))
        assertFalse(res.text.contains("26"))
        assertTrue(res.isDemoMode)
    }
}
