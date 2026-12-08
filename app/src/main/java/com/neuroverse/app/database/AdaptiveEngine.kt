package com.neuroverse.app.database

import com.neuroverse.app.games.GameCatalog
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.NeuroverseState
import com.neuroverse.app.models.PersonalizedPlanItem

data class CognitiveProfileInsights(
    val strengths: List<String>,
    val areasToImprove: List<String>,
    val adaptiveRecommendation: String
)

object AdaptiveEngine {

    fun analyzeProfile(state: NeuroverseState): CognitiveProfileInsights {
        val metrics = state.brainProgress.categoryMetrics
        if (metrics.isEmpty()) {
            return CognitiveProfileInsights(
                strengths = listOf("Ready to benchmark — complete your first 2 Brain Arena games to unlock insights."),
                areasToImprove = listOf("Working Memory & Logical Thinking are great starter categories."),
                adaptiveRecommendation = "Begin with Level 1 in Number Sequence Memory and Day 1 of English Mastery."
            )
        }

        val ranked = metrics.entries
            .mapNotNull { (key, m) ->
                val cat = CognitiveCategory.entries.firstOrNull { it.name == key } ?: return@mapNotNull null
                cat to m
            }
            .sortedByDescending { it.second.accuracyPercent }

        val strengths = ranked.filter { it.second.accuracyPercent >= 75 }
            .take(3)
            .map { "${it.first.displayName} (${it.second.accuracyPercent}% accuracy)" }
            .ifEmpty { listOf("Building baseline across ${ranked.size} cognitive categories.") }

        val weak = ranked.filter { it.second.accuracyPercent < 75 }
            .sortedBy { it.second.accuracyPercent }
            .take(3)
            .map { "${it.first.displayName} (${it.second.accuracyPercent}% accuracy — try Relaxed practice + Tutorial tips)" }
            .ifEmpty {
                val untried = CognitiveCategory.entries.filter { it.name !in metrics.keys }.take(2)
                if (untried.isNotEmpty()) {
                    untried.map { "Explore ${it.displayName} to broaden your cognitive profile." }
                } else {
                    listOf("Strong balance! Challenge yourself with higher campaign levels or Expert Practice.")
                }
            }

        val lowestCat = ranked.lastOrNull()
        val rec = if (lowestCat != null && lowestCat.second.accuracyPercent < 70) {
            "Adaptive Focus: Your accuracy in ${lowestCat.first.displayName} is ${lowestCat.second.accuracyPercent}%. Practice an easier level in Relaxed Mode and review its Tutorial strategy before advancing."
        } else {
            "Steady momentum! Keep balancing Brain Arena progression with daily English Mastery speaking and vocabulary."
        }

        return CognitiveProfileInsights(
            strengths = strengths,
            areasToImprove = weak,
            adaptiveRecommendation = rec
        )
    }

    /**
     * Generates a personalized daily study plan sized to the user's selected daily duration.
     */
    fun buildDailyPlan(state: NeuroverseState): List<PersonalizedPlanItem> {
        val budget = state.preferences.dailyStudyDurationMinutes.coerceIn(10, 90)
        val brainMinutes = (budget * 0.45).toInt().coerceAtLeast(5)
        val englishMinutes = (budget - brainMinutes).coerceAtLeast(5)

        val metrics = state.brainProgress.categoryMetrics
        val targetCategory = metrics.entries
            .minByOrNull { it.value.accuracyPercent }
            ?.let { e -> CognitiveCategory.entries.firstOrNull { it.name == e.key } }
            ?: CognitiveCategory.WORKING_MEMORY

        val recommendedGame = GameCatalog.getByCategory(targetCategory).firstOrNull()
            ?: GameCatalog.allGames.first()

        val currentDay = state.englishProgress.currentDay.coerceIn(1, 180)
        val topWeakGrammar = state.englishProgress.grammarMistakeTopics.maxByOrNull { it.value }?.key

        val plan = mutableListOf(
            PersonalizedPlanItem(
                section = "Brain Arena",
                title = recommendedGame.title,
                reason = "Targeted ${targetCategory.shortName} boost based on your performance profile",
                estimatedMinutes = brainMinutes,
                targetRoute = "brain_detail/${recommendedGame.id}"
            ),
            PersonalizedPlanItem(
                section = "English Course",
                title = "Day $currentDay Daily Lesson",
                reason = "15 vocabulary words, Hindi-English grammar, listening, and speaking",
                estimatedMinutes = (englishMinutes * 0.65).toInt().coerceAtLeast(4),
                targetRoute = "english_day/$currentDay"
            )
        )

        val remaining = englishMinutes - (englishMinutes * 0.65).toInt().coerceAtLeast(4)
        if (remaining >= 3) {
            plan.add(
                PersonalizedPlanItem(
                    section = "English Practice",
                    title = if (topWeakGrammar != null) "Grammar Battle ($topWeakGrammar)" else "Conversation AI Practice",
                    reason = if (topWeakGrammar != null) "Reinforce recent grammar mistakes" else "Build practical speaking fluency",
                    estimatedMinutes = remaining,
                    targetRoute = if (topWeakGrammar != null) "english_game/eng_grammar" else "english_conversation"
                )
            )
        }

        return plan
    }
}
