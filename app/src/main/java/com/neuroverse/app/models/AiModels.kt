package com.neuroverse.app.models

import kotlinx.serialization.Serializable

@Serializable
enum class AiAssistanceMode(val label: String, val description: String) {
    LEARNING("Learning Mode", "Full explanations, examples, and step-by-step teaching"),
    HINT("Hint Mode", "Strategic hints only — never reveals the direct answer automatically"),
    CHALLENGE("Challenge Mode", "Assistance locked during active challenges for pure skill testing")
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isDemoFallback: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class ActiveScreenContext(
    val screenName: String = "Home",
    val activeGameTitle: String? = null,
    val activePuzzleHint: String? = null,
    val activePuzzleExplanation: String? = null,
    val activePuzzleRuleSummary: String? = null,
    val isChallengeRunning: Boolean = false
)
