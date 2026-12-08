package com.neuroverse.app

import com.neuroverse.app.database.AdaptiveEngine
import com.neuroverse.app.models.BrainArenaProgress
import com.neuroverse.app.models.CategoryMetrics
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.NeuroverseState
import com.neuroverse.app.models.UserPreferences
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveEngineTest {

    @Test
    fun adaptiveEngineTargetsLowestAccuracyCategory() {
        val state = NeuroverseState(
            brainProgress = BrainArenaProgress(
                categoryMetrics = mapOf(
                    CognitiveCategory.WORKING_MEMORY.name to CategoryMetrics(3, 4, 10, 20_000L, 200),
                    CognitiveCategory.LOGICAL_THINKING.name to CategoryMetrics(3, 9, 10, 15_000L, 450)
                )
            ),
            preferences = UserPreferences(dailyStudyDurationMinutes = 30)
        )
        val insights = AdaptiveEngine.analyzeProfile(state)
        assertTrue(insights.strengths.any { it.contains("Logical Thinking") })
        assertTrue(insights.areasToImprove.any { it.contains("Working Memory") })

        val plan = AdaptiveEngine.buildDailyPlan(state)
        assertTrue(plan.isNotEmpty())
        assertTrue(plan.first().section == "Brain Arena")
    }
}
