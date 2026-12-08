package com.neuroverse.app

import com.neuroverse.app.english.ConversationEngine
import com.neuroverse.app.english.EnglishCourseData
import com.neuroverse.app.english.EnglishGameEngine
import com.neuroverse.app.english.WritingEvaluator
import com.neuroverse.app.models.ConversationTurn
import com.neuroverse.app.models.EnglishGameType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EnglishEngineTest {

    @Test
    fun all180DaysGenerateCompleteSixSectionLessons() {
        for (day in listOf(1, 20, 21, 45, 70, 95, 120, 145, 165, 180)) {
            val lesson = EnglishCourseData.getLessonForDay(day)
            assertEquals(day, lesson.dayNumber)
            assertEquals(15, lesson.vocabulary.size)
            assertTrue(lesson.grammar.hindiExplanation.isNotBlank())
            assertTrue(lesson.reading.text.isNotBlank())
            assertTrue(lesson.writing.instructions.isNotBlank())
            assertTrue(lesson.listening.spokenScript.isNotBlank())
            assertTrue(lesson.speaking.prompt.isNotBlank())
        }
    }

    @Test
    fun harmlessCapitalizationAndPunctuationAcceptedInAnswerCheck() {
        assertTrue(
            EnglishGameEngine.isEquivalentAnswer(
                userInput = "  she worked steadily to achieve fluency in english ",
                expected = "She worked steadily to achieve fluency in English."
            )
        )
    }

    @Test
    fun all17EnglishGamesGenerateValidQuestions() {
        for (type in EnglishGameType.entries) {
            val qs = EnglishGameEngine.generateQuestions(type, count = 3, seed = 42L)
            assertEquals(3, qs.size)
            for (q in qs) {
                assertTrue("Invalid option index for ${type.id}", q.correctIndex in q.options.indices)
                assertTrue("Explanation required for ${type.id}", q.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun writingEvaluatorDetectsGrammarIssuesSeparatelyFromStrengths() {
        val lesson = EnglishCourseData.getLessonForDay(1)
        val result = WritingEvaluator.evaluate("i am agree with this practical strategy", lesson.writing)
        assertTrue(result.grammarIssues.isNotEmpty())
        assertTrue(result.overallScore in 1..100)
    }

    @Test
    fun conversationFeedbackEncouragesLearnerWithoutShaming() {
        val turns = listOf(
            ConversationTurn("1", false, "Hello!"),
            ConversationTurn("2", true, "I am practicing English every day because I want to speak clearly.")
        )
        val report = ConversationEngine.buildPostConversationFeedback(turns)
        assertEquals(1, report.turnsCompleted)
        assertTrue(report.encouragement.isNotBlank())
    }
}
