package com.neuroverse.app.database

import android.content.Context
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.CategoryMetrics
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.MistakeRecord
import com.neuroverse.app.models.NeuroverseState
import com.neuroverse.app.models.SrsCardState
import com.neuroverse.app.models.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

class ProgressRepository(context: Context) {

    private val storageFile = File(context.filesDir, "neuroverse_state_v1.json")
    private val tempFile = File(context.filesDir, "neuroverse_state_v1.tmp")
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
        encodeDefaults = true
    }

    private val lock = Any()
    private val _state = MutableStateFlow(loadFromDisk())
    val state: StateFlow<NeuroverseState> = _state.asStateFlow()

    private fun loadFromDisk(): NeuroverseState {
        return try {
            if (!storageFile.exists()) {
                NeuroverseState(lastActiveEpochDay = currentEpochDay())
            } else {
                val raw = storageFile.readText(Charsets.UTF_8)
                val loaded = json.decodeFromString<NeuroverseState>(raw)
                updateStreakIfNeeded(loaded)
            }
        } catch (_: Exception) {
            NeuroverseState(lastActiveEpochDay = currentEpochDay())
        }
    }

    fun currentEpochDay(): Long = LocalDate.now().toEpochDay()

    private fun currentTimeSlot(): String {
        val hr = java.time.LocalTime.now().hour
        return when (hr) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..21 -> "Evening"
            else -> "Night"
        }
    }

    private fun updateStreakIfNeeded(current: NeuroverseState): NeuroverseState {
        val today = currentEpochDay()
        if (current.lastActiveEpochDay == 0L) {
            return current.copy(lastActiveEpochDay = today, currentStreakDays = 1)
        }
        val diff = today - current.lastActiveEpochDay
        return when {
            diff == 0L -> current
            diff == 1L -> {
                val nextStreak = current.currentStreakDays + 1
                // Refill 1 Streak Freeze every 7-day milestone (max 2)
                val bonusFreeze = if (nextStreak % 7 == 0) (current.streakFreezesAvailable + 1).coerceAtMost(2) else current.streakFreezesAvailable
                current.copy(
                    lastActiveEpochDay = today,
                    currentStreakDays = nextStreak,
                    streakFreezesAvailable = bonusFreeze
                )
            }
            diff == 2L && current.streakFreezesAvailable > 0 -> {
                // Auto-use 1 Streak Freeze to protect the streak!
                current.copy(
                    lastActiveEpochDay = today,
                    streakFreezesAvailable = current.streakFreezesAvailable - 1
                )
            }
            diff > 1L -> current.copy(lastActiveEpochDay = today, currentStreakDays = 1)
            else -> current
        }
    }

    private fun persistAtomically(newState: NeuroverseState) {
        synchronized(lock) {
            val withStreak = updateStreakIfNeeded(newState)
            val withBadges = evaluateBadges(withStreak)
            _state.value = withBadges
            try {
                val encoded = json.encodeToString(withBadges)
                tempFile.writeText(encoded, Charsets.UTF_8)
                if (!tempFile.renameTo(storageFile)) {
                    storageFile.writeText(encoded, Charsets.UTF_8)
                }
            } catch (_: Exception) {
                // Keep in-memory state consistent even if disk write fails transiently
            }
        }
    }

    private fun evaluateBadges(state: NeuroverseState): NeuroverseState {
        val badges = state.unlockedBadges.toMutableSet()
        if (state.brainProgress.totalGamesPlayed >= 1) badges.add("First Brain Spark")
        if (state.brainProgress.totalLevelsCompleted >= 10) badges.add("Neural Climber")
        if (state.brainProgress.overallAccuracyPercent >= 85 && state.brainProgress.totalQuestionsAnswered >= 15) {
            badges.add("Precision Thinker")
        }
        if (state.englishProgress.completedDays.isNotEmpty()) badges.add("English Pioneer")
        if (state.englishProgress.englishGamesPlayed >= 5) badges.add("Word Warrior")
        if (state.englishProgress.srsCards.size >= 5) badges.add("SRS Memory Master")
        if (state.englishProgress.bookmarkedWords.size >= 3) badges.add("Vocab Collector")
        if (state.lastBossChallengeEpochDay > 0L) badges.add("Daily Boss Slayer")
        if (state.currentStreakDays >= 7) badges.add("7-Day Consistency")
        if (state.brainProgress.brainXp + state.englishProgress.englishXp >= 1000) {
            badges.add("Grandmaster Learner")
        }
        return state.copy(unlockedBadges = badges)
    }

    /**
     * Records a completed Brain Arena session with duplicate-session ID protection.
     */
    fun recordBrainGameSession(
        sessionId: String,
        gameId: String,
        category: CognitiveCategory,
        levelPlayed: Int,
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        totalResponseTimeMs: Long,
        passedLevel: Boolean,
        minutesSpent: Int = 2
    ) {
        val cur = _state.value
        val bp = cur.brainProgress
        if (sessionId in bp.recentSessionIds) return

        val catKey = category.name
        val prevCat = bp.categoryMetrics[catKey] ?: CategoryMetrics()
        val updatedCat = prevCat.copy(
            gamesPlayed = prevCat.gamesPlayed + 1,
            totalCorrect = prevCat.totalCorrect + correctCount,
            totalQuestions = prevCat.totalQuestions + totalQuestions,
            totalResponseTimeMs = prevCat.totalResponseTimeMs + totalResponseTimeMs,
            bestScore = maxOf(prevCat.bestScore, score)
        )

        val currentUnlocked = bp.unlockedLevelByGame[gameId] ?: 1
        val nextUnlocked = if (passedLevel && levelPlayed >= currentUnlocked) {
            (levelPlayed + 1).coerceAtMost(1000)
        } else {
            currentUnlocked
        }

        val updatedDaily = bp.dailyPracticeMinutes.toMutableList()
        if (updatedDaily.size == 7) {
            updatedDaily[6] = updatedDaily[6] + minutesSpent.coerceAtLeast(1)
        }

        val missions = cur.dailyMissionsCompleted.toMutableSet()
        missions.add("Play 1 Brain Arena session")

        val updatedBp = bp.copy(
            totalGamesPlayed = bp.totalGamesPlayed + 1,
            totalLevelsCompleted = bp.totalLevelsCompleted + if (passedLevel) 1 else 0,
            totalCorrectAnswers = bp.totalCorrectAnswers + correctCount,
            totalQuestionsAnswered = bp.totalQuestionsAnswered + totalQuestions,
            totalResponseTimeMs = bp.totalResponseTimeMs + totalResponseTimeMs,
            bestSingleScore = maxOf(bp.bestSingleScore, score),
            brainXp = bp.brainXp + (score / 10).coerceAtLeast(15),
            unlockedLevelByGame = bp.unlockedLevelByGame + (gameId to nextUnlocked),
            bestScoreByGame = bp.bestScoreByGame + (gameId to maxOf(bp.bestScoreByGame[gameId] ?: 0, score)),
            categoryMetrics = bp.categoryMetrics + (catKey to updatedCat),
            dailyPracticeMinutes = updatedDaily,
            recentSessionIds = (bp.recentSessionIds + sessionId).takeLast(50)
        )

        val slot = currentTimeSlot()
        val accPct = if (totalQuestions > 0) (correctCount * 100) / totalQuestions else 70
        val newSlotScores = cur.timeSlotScores + (slot to ((cur.timeSlotScores[slot] ?: 0) + accPct))
        val newSlotGames = cur.timeSlotGames + (slot to ((cur.timeSlotGames[slot] ?: 0) + 1))
        persistAtomically(cur.copy(brainProgress = updatedBp, dailyMissionsCompleted = missions, timeSlotScores = newSlotScores, timeSlotGames = newSlotGames))
    }

    fun markEnglishSectionCompleted(dayNumber: Int, sectionCode: String, vocabCountAdded: Int = 0) {
        val cur = _state.value
        val ep = cur.englishProgress
        val existingSections = ep.completedSectionsByDay[dayNumber] ?: emptySet()
        val updatedSections = existingSections + sectionCode
        val allSectionsDone = updatedSections.containsAll(setOf("A", "B", "C", "D", "E", "F"))

        val updatedCompletedDays = if (allSectionsDone) ep.completedDays + dayNumber else ep.completedDays
        val nextDay = if (allSectionsDone && dayNumber >= ep.currentDay) {
            (dayNumber + 1).coerceAtMost(180)
        } else {
            ep.currentDay
        }

        val updatedDaily = ep.dailyPracticeMinutes.toMutableList()
        if (updatedDaily.size == 7) {
            updatedDaily[6] = updatedDaily[6] + 2
        }

        val missions = cur.dailyMissionsCompleted.toMutableSet()
        missions.add("Complete an English Mastery section")

        val updatedEp = ep.copy(
            currentDay = nextDay,
            completedDays = updatedCompletedDays,
            completedSectionsByDay = ep.completedSectionsByDay + (dayNumber to updatedSections),
            vocabularyMasteredCount = ep.vocabularyMasteredCount + if (sectionCode !in existingSections) vocabCountAdded else 0,
            englishXp = ep.englishXp + if (sectionCode !in existingSections) 25 else 5,
            dailyPracticeMinutes = updatedDaily
        )
        persistAtomically(cur.copy(englishProgress = updatedEp, dailyMissionsCompleted = missions))
    }

    fun recordEnglishGameResult(
        gameId: String,
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        missedTopic: String? = null
    ) {
        val cur = _state.value
        val ep = cur.englishProgress
        val updatedMistakes = ep.grammarMistakeTopics.toMutableMap()
        if (!missedTopic.isNullOrBlank()) {
            updatedMistakes[missedTopic] = (updatedMistakes[missedTopic] ?: 0) + 1
        }
        val updatedEp = ep.copy(
            englishGamesPlayed = ep.englishGamesPlayed + 1,
            englishGamesCorrect = ep.englishGamesCorrect + correctCount,
            englishGamesTotal = ep.englishGamesTotal + totalQuestions,
            bestScoreByEnglishGame = ep.bestScoreByEnglishGame + (gameId to maxOf(ep.bestScoreByEnglishGame[gameId] ?: 0, score)),
            grammarMistakeTopics = updatedMistakes,
            englishXp = ep.englishXp + (score / 10).coerceAtLeast(15)
        )
        persistAtomically(cur.copy(englishProgress = updatedEp))
    }

    /**
     * Anki-style Spaced Repetition update: quality 0 = Again (1d), 1 = Good (3d/7d), 2 = Easy (7d/21d)
     */
    fun recordSrsReview(word: String, quality: Int) {
        val cur = _state.value
        val ep = cur.englishProgress
        val today = currentEpochDay()
        val prev = ep.srsCards[word] ?: SrsCardState(word = word)
        val (newInterval, newReps, newEase) = when (quality) {
            0 -> Triple(1, 0, (prev.easeFactor - 0.2f).coerceAtLeast(1.3f))
            1 -> {
                val nextInt = when (prev.repetitions) {
                    0 -> 3
                    1 -> 7
                    else -> (prev.intervalDays * prev.easeFactor).toInt().coerceAtMost(30)
                }
                Triple(nextInt, prev.repetitions + 1, prev.easeFactor)
            }
            else -> {
                val nextInt = when (prev.repetitions) {
                    0 -> 7
                    1 -> 14
                    else -> (prev.intervalDays * (prev.easeFactor + 0.3f)).toInt().coerceAtMost(60)
                }
                Triple(nextInt, prev.repetitions + 1, (prev.easeFactor + 0.15f).coerceAtMost(3.0f))
            }
        }
        val updated = SrsCardState(
            word = word,
            intervalDays = newInterval,
            nextReviewEpochDay = today + newInterval,
            easeFactor = newEase,
            repetitions = newReps
        )
        val updatedEp = ep.copy(
            srsCards = ep.srsCards + (word to updated),
            vocabularyMasteredCount = ep.vocabularyMasteredCount + if (quality >= 1 && prev.repetitions == 0) 1 else 0,
            englishXp = ep.englishXp + if (quality >= 1) 10 else 3
        )
        persistAtomically(cur.copy(englishProgress = updatedEp))
    }

    fun saveMistake(record: MistakeRecord) {
        val cur = _state.value
        val ep = cur.englishProgress
        if (ep.mistakeNotebook.any { it.prompt == record.prompt }) return
        val updatedList = (listOf(record) + ep.mistakeNotebook).take(40)
        persistAtomically(cur.copy(englishProgress = ep.copy(mistakeNotebook = updatedList)))
    }

    fun removeMistake(id: String) {
        val cur = _state.value
        val ep = cur.englishProgress
        val updatedList = ep.mistakeNotebook.filterNot { it.id == id }
        val badges = cur.unlockedBadges + "Mistake Crusher"
        persistAtomically(
            cur.copy(
                englishProgress = ep.copy(mistakeNotebook = updatedList, englishXp = ep.englishXp + 15),
                unlockedBadges = badges
            )
        )
    }

    fun toggleBookmarkWord(word: String) {
        val cur = _state.value
        val ep = cur.englishProgress
        val updated = if (word in ep.bookmarkedWords) ep.bookmarkedWords - word else ep.bookmarkedWords + word
        persistAtomically(cur.copy(englishProgress = ep.copy(bookmarkedWords = updated)))
    }

    fun recordBossChallengeCompleted(bonusXp: Int = 150) {
        val cur = _state.value
        val today = currentEpochDay()
        val missions = cur.dailyMissionsCompleted + "Complete Daily Boss Challenge"
        persistAtomically(
            cur.copy(
                lastBossChallengeEpochDay = today,
                brainProgress = cur.brainProgress.copy(brainXp = cur.brainProgress.brainXp + bonusXp / 2),
                englishProgress = cur.englishProgress.copy(englishXp = cur.englishProgress.englishXp + bonusXp / 2),
                dailyMissionsCompleted = missions
            )
        )
    }

    fun recordWritingScore(score: Int) {
        val cur = _state.value
        val ep = cur.englishProgress
        val count = ep.writingSubmissions + 1
        val newAvg = ((ep.writingAverageScore * ep.writingSubmissions) + score) / count
        persistAtomically(
            cur.copy(
                englishProgress = ep.copy(
                    writingSubmissions = count,
                    writingAverageScore = newAvg,
                    englishXp = ep.englishXp + 20
                )
            )
        )
    }

    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        val cur = _state.value
        persistAtomically(cur.copy(preferences = transform(cur.preferences)))
    }

    fun setAiMode(mode: AiAssistanceMode) {
        updatePreferences { it.copy(aiAssistanceMode = mode) }
    }

    fun resetAllProgress() {
        val prefs = _state.value.preferences
        persistAtomically(NeuroverseState(preferences = prefs, lastActiveEpochDay = currentEpochDay()))
    }

    fun exportProgressJson(): String {
        return try {
            json.encodeToString(_state.value)
        } catch (_: Exception) {
            ""
        }
    }

    fun importProgressJson(rawJson: String): Boolean {
        val trimmed = rawJson.trim()
        if (trimmed.isBlank()) return false
        return try {
            val decoded = json.decodeFromString<NeuroverseState>(trimmed)
            persistAtomically(decoded)
            true
        } catch (_: Exception) {
            false
        }
    }
}
