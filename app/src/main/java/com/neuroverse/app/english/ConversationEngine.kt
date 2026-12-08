package com.neuroverse.app.english

import com.neuroverse.app.models.ConversationMode
import com.neuroverse.app.models.ConversationScenario
import com.neuroverse.app.models.ConversationTurn

data class ConversationFeedbackReport(
    val turnsCompleted: Int,
    val totalWordsSpoken: Int,
    val encouragement: String,
    val gentleCorrections: List<String>,
    val nextTip: String
)

object ConversationEngine {

    fun generatePartnerReply(
        scenario: ConversationScenario,
        mode: ConversationMode,
        userMessage: String,
        turnIndex: Int
    ): ConversationTurn {
        val clean = userMessage.trim()
        val replyText = when (scenario) {
            ConversationScenario.FRIEND -> when (turnIndex % 3) {
                0 -> "That sounds really interesting! What did you enjoy most about it?"
                1 -> "I'm glad you shared that. Do you have any plans for the weekend?"
                else -> "Awesome! Talking with you always gives me fresh ideas. What else is new?"
            }
            ConversationScenario.JOB_INTERVIEW -> when (turnIndex % 3) {
                0 -> "Thank you for that clear introduction. Could you share one strength you bring to a team?"
                1 -> "That's a strong example. How do you handle tight deadlines or tough challenges?"
                else -> "Great answer! Do you have any questions for us about the role?"
            }
            ConversationScenario.SHOPPING -> when (turnIndex % 3) {
                0 -> "We have several great options right here. What size or budget range do you prefer?"
                1 -> "Certainly! Would you like to compare two models before deciding?"
                else -> "That's a popular choice. Would you like me to pack it for you?"
            }
            ConversationScenario.TRAVELLING -> when (turnIndex % 3) {
                0 -> "Wonderful destination! Are you travelling solo or with family?"
                1 -> "Your boarding gate is just ahead on the left. Do you need help with luggage?"
                else -> "Have a safe and comfortable journey! Anything else I can assist you with?"
            }
            ConversationScenario.DIRECTIONS -> when (turnIndex % 3) {
                0 -> "Go straight for two blocks, then turn right at the traffic light. Would you like me to repeat that?"
                1 -> "You'll see a large park on your left—your destination is directly opposite it."
                else -> "You're very welcome! It's about a five-minute walk from here."
            }
            else -> when (turnIndex % 3) {
                0 -> "I appreciate your point${if (clean.length > 20) "—you explained that clearly" else ""}. Could you give a quick example?"
                1 -> "That makes a lot of sense. How would you summarize your main takeaway?"
                else -> "Well said! You're communicating smoothly. What would you like to add next?"
            }
        }

        val hindiHint = if (mode.bilingual) {
            "हिन्दी सहायता: उत्तर देने के लिए छोटे और स्पष्ट वाक्य बोलें (जैसे: 'I think that...', 'I would like to...')."
        } else {
            ""
        }

        return ConversationTurn(
            id = "ai_${System.currentTimeMillis()}_$turnIndex",
            isUser = false,
            text = replyText,
            hindiSupport = hindiHint
        )
    }

    /**
     * Generates constructive, non-interrupting feedback AFTER a conversation ends.
     * Never shames the learner.
     */
    fun buildPostConversationFeedback(turns: List<ConversationTurn>): ConversationFeedbackReport {
        val userTurns = turns.filter { it.isUser }
        val allUserText = userTurns.joinToString(" ") { it.text }
        val totalWords = allUserText.split(Regex("\\s+")).count { it.isNotBlank() }

        val corrections = mutableListOf<String>()
        if (Regex("\\bi\\b").containsMatchIn(allUserText)) {
            corrections.add("Remember to capitalize 'I' when writing messages.")
        }
        if (Regex("\\bi am agree\\b", RegexOption.IGNORE_CASE).containsMatchIn(allUserText)) {
            corrections.add("Say 'I agree' instead of 'I am agree'.")
        }
        if (Regex("\\bhe don't\\b|\\bshe don't\\b", RegexOption.IGNORE_CASE).containsMatchIn(allUserText)) {
            corrections.add("Use 'doesn't' with he/she (e.g., 'She doesn't know').")
        }
        if (corrections.isEmpty()) {
            corrections.add("Clean expression! No major grammar slips spotted in your responses.")
        }

        val encouragement = when {
            userTurns.size >= 4 -> "Fantastic conversation stamina! You kept the dialogue flowing naturally across ${userTurns.size} turns."
            userTurns.size >= 2 -> "Great job participating actively! Every turn builds real speaking confidence."
            else -> "Good start! Try exchanging 3–4 turns next time to build deeper conversational flow."
        }

        val nextTip = if (totalWords < 20) {
            "Next time, try adding one extra detail with 'because' or 'for example' in each reply."
        } else {
            "Try switching to Natural Speed or English-Only mode on your next session to stretch your fluency."
        }

        return ConversationFeedbackReport(
            turnsCompleted = userTurns.size,
            totalWordsSpoken = totalWords,
            encouragement = encouragement,
            gentleCorrections = corrections,
            nextTip = nextTip
        )
    }
}
