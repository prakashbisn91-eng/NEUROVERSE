package com.neuroverse.app.models

import kotlinx.serialization.Serializable

@Serializable
data class CategoryMetrics(
    val gamesPlayed: Int = 0,
    val totalCorrect: Int = 0,
    val totalQuestions: Int = 0,
    val totalResponseTimeMs: Long = 0L,
    val bestScore: Int = 0
) {
    val accuracyPercent: Int
        get() = if (totalQuestions <= 0) 0 else ((totalCorrect * 100.0) / totalQuestions).toInt()

    val averageResponseSeconds: Double
        get() = if (totalQuestions <= 0) 0.0 else (totalResponseTimeMs / totalQuestions.toDouble()) / 1000.0
}

@Serializable
data class SrsCardState(
    val word: String,
    val intervalDays: Int = 1,
    val nextReviewEpochDay: Long = 0L,
    val easeFactor: Float = 2.5f,
    val repetitions: Int = 0
)

@Serializable
data class MistakeRecord(
    val id: String,
    val prompt: String,
    val correctAnswer: String,
    val explanation: String,
    val topic: String = "English"
)

@Serializable
data class BrainArenaProgress(
    val totalGamesPlayed: Int = 0,
    val totalLevelsCompleted: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val totalQuestionsAnswered: Int = 0,
    val totalResponseTimeMs: Long = 0L,
    val bestSingleScore: Int = 0,
    val brainXp: Int = 0,
    val unlockedLevelByGame: Map<String, Int> = emptyMap(),
    val bestScoreByGame: Map<String, Int> = emptyMap(),
    val categoryMetrics: Map<String, CategoryMetrics> = emptyMap(),
    val dailyPracticeMinutes: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0),
    val recentSessionIds: List<String> = emptyList()
) {
    val overallAccuracyPercent: Int
        get() = if (totalQuestionsAnswered <= 0) 0 else ((totalCorrectAnswers * 100.0) / totalQuestionsAnswered).toInt()

    val averageResponseSeconds: Double
        get() = if (totalQuestionsAnswered <= 0) 0.0 else (totalResponseTimeMs / totalQuestionsAnswered.toDouble()) / 1000.0
}

@Serializable
data class EnglishMasteryProgress(
    val currentDay: Int = 1,
    val completedDays: Set<Int> = emptySet(),
    val completedSectionsByDay: Map<Int, Set<String>> = emptyMap(),
    val vocabularyMasteredCount: Int = 0,
    val grammarMistakeTopics: Map<String, Int> = emptyMap(),
    val englishGamesPlayed: Int = 0,
    val englishGamesCorrect: Int = 0,
    val englishGamesTotal: Int = 0,
    val bestScoreByEnglishGame: Map<String, Int> = emptyMap(),
    val writingAverageScore: Int = 0,
    val writingSubmissions: Int = 0,
    val englishXp: Int = 0,
    val dailyPracticeMinutes: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0),
    val srsCards: Map<String, SrsCardState> = emptyMap(),
    val mistakeNotebook: List<MistakeRecord> = emptyList(),
    val bookmarkedWords: Set<String> = emptySet()
) {
    val englishAccuracyPercent: Int
        get() = if (englishGamesTotal <= 0) 0 else ((englishGamesCorrect * 100.0) / englishGamesTotal).toInt()
}

@Serializable
data class UserPreferences(
    val displayName: String = "Learner",
    val userEmail: String = "",
    val isEmailLoggedIn: Boolean = false,
    val isGuestMode: Boolean = true,
    val darkThemeEnabled: Boolean = false,
    val accentThemeStyle: String = "COSMIC",
    val dailyStudyDurationMinutes: Int = 20,
    val aiAssistanceMode: AiAssistanceMode = AiAssistanceMode.LEARNING,
    val pauseTimerOnAiOpen: Boolean = true,
    val backendEndpointUrl: String = "",
    val backendAuthToken: String = "",
    val soundAndTtsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoPlayAudio: Boolean = true,
    val speechSpeedRate: Float = 0.92f,
    val showHindiSupport: Boolean = true,
    val compactCardsEnabled: Boolean = false,
    val dailyReminderEnabled: Boolean = true,
    val dailyReminderHour: Int = 20
)

@Serializable
data class NeuroverseState(
    val brainProgress: BrainArenaProgress = BrainArenaProgress(),
    val englishProgress: EnglishMasteryProgress = EnglishMasteryProgress(),
    val preferences: UserPreferences = UserPreferences(),
    val currentStreakDays: Int = 1,
    val streakFreezesAvailable: Int = 1,
    val lastActiveEpochDay: Long = 0L,
    val lastBossChallengeEpochDay: Long = 0L,
    val unlockedBadges: Set<String> = setOf("Welcome Explorer"),
    val dailyMissionsCompleted: Set<String> = emptySet(),
    val timeSlotScores: Map<String, Int> = emptyMap(),
    val timeSlotGames: Map<String, Int> = emptyMap()
)

data class PersonalizedPlanItem(
    val section: String,
    val title: String,
    val reason: String,
    val estimatedMinutes: Int,
    val targetRoute: String
)
