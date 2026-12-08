package com.neuroverse.app.english

import com.neuroverse.app.models.WritingEvaluationResult
import com.neuroverse.app.models.WritingPrompt

object WritingEvaluator {

    /**
     * Evaluates learner writing locally, cleanly distinguishing grammatical errors
     * from stylistic suggestions and positive strengths.
     */
    fun evaluate(text: String, prompt: WritingPrompt): WritingEvaluationResult {
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            return WritingEvaluationResult(
                wordCount = 0,
                sentenceCount = 0,
                overallScore = 0,
                grammarScore = 0,
                clarityScore = 0,
                vocabularyScore = 0,
                grammarIssues = listOf("Write at least a few complete sentences to receive evaluation."),
                styleSuggestions = listOf("Start with: \"${prompt.sampleStarter}\""),
                strengths = emptyList()
            )
        }

        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        val wordCount = words.size
        val sentences = trimmed.split(Regex("[.!?]+")).map { it.trim() }.filter { it.isNotBlank() }
        val sentenceCount = sentences.size.coerceAtLeast(1)

        val grammarIssues = mutableListOf<String>()
        val styleSuggestions = mutableListOf<String>()
        val strengths = mutableListOf<String>()

        // Grammar checks
        if (Regex("\\bi\\b").containsMatchIn(trimmed)) {
            grammarIssues.add("Capitalize the pronoun 'I' whenever it stands alone.")
        }
        if (Regex("\\b(he|she|it)\\s+don't\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
            grammarIssues.add("Use 'doesn't' instead of 'don't' with he/she/it.")
        }
        if (Regex("\\bdid\\s+\\w+\\s+(went|ate|wrote|saw)\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
            grammarIssues.add("After 'did', use the base verb form (e.g., 'did you go', not 'did you went').")
        }
        if (Regex("\\b(i|we|they)\\s+am\\s+agree\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
            grammarIssues.add("Write 'I agree' directly instead of 'I am agree'.")
        }
        if (!trimmed.last().let { it == '.' || it == '!' || it == '?' }) {
            grammarIssues.add("End your final sentence with clear punctuation (., !, or ?).")
        }
        if (trimmed.first().isLetter() && trimmed.first().isLowerCase()) {
            grammarIssues.add("Start the opening sentence with a capital letter.")
        }

        // Clarity & structure checks (stylistic suggestions, not grammar penalties)
        val avgWordsPerSentence = wordCount.toDouble() / sentenceCount.toDouble()
        if (wordCount < prompt.minWords) {
            styleSuggestions.add("Try expanding your response toward ${prompt.minWords} words (currently $wordCount words) for fuller expression.")
        } else {
            strengths.add("Great length! You met the target of ${prompt.minWords}+ words.")
        }

        if (avgWordsPerSentence > 26.0) {
            styleSuggestions.add("Some sentences are quite long (avg ${avgWordsPerSentence.toInt()} words). Splitting into shorter sentences improves clarity.")
        } else if (sentenceCount >= 2) {
            strengths.add("Balanced sentence length makes your writing easy to follow.")
        }

        val lowerWords = words.map { it.lowercase().replace(Regex("[^a-z]"), "") }.filter { it.isNotBlank() }
        val uniqueRatio = if (lowerWords.isEmpty()) 0.0 else lowerWords.toSet().size.toDouble() / lowerWords.size.toDouble()
        val matchedKeywords = prompt.targetKeywords.filter { kw ->
            trimmed.contains(kw, ignoreCase = true)
        }

        if (matchedKeywords.isNotEmpty()) {
            strengths.add("Nice vocabulary integration: you used ${matchedKeywords.joinToString(", ")}.")
        } else if (prompt.targetKeywords.isNotEmpty()) {
            styleSuggestions.add("Try weaving in one of today's words: ${prompt.targetKeywords.take(3).joinToString(", ")}.")
        }

        if (grammarIssues.isEmpty()) {
            strengths.add("No common grammar errors detected—clean sentence mechanics!")
        }

        val grammarScore = (100 - grammarIssues.size * 15).coerceIn(35, 100)
        val clarityScore = (65 + (if (wordCount >= prompt.minWords) 20 else (wordCount * 20 / prompt.minWords.coerceAtLeast(1))) +
            (if (avgWordsPerSentence in 6.0..24.0) 15 else 5)).coerceIn(30, 100)
        val vocabularyScore = (50 + (uniqueRatio * 35).toInt() + matchedKeywords.size * 8).coerceIn(35, 100)
        val overallScore = ((grammarScore * 0.4) + (clarityScore * 0.3) + (vocabularyScore * 0.3)).toInt().coerceIn(0, 100)

        return WritingEvaluationResult(
            wordCount = wordCount,
            sentenceCount = sentenceCount,
            overallScore = overallScore,
            grammarScore = grammarScore,
            clarityScore = clarityScore,
            vocabularyScore = vocabularyScore,
            grammarIssues = grammarIssues,
            styleSuggestions = styleSuggestions,
            strengths = strengths
        )
    }
}
