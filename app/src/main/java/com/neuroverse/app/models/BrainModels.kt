package com.neuroverse.app.models

import kotlinx.serialization.Serializable

@Serializable
enum class CognitiveCategory(
    val displayName: String,
    val shortName: String,
    val description: String
) {
    WORKING_MEMORY(
        displayName = "Working Memory",
        shortName = "Memory",
        description = "Hold, reverse, and manipulate sequences, grids, and patterns in active memory."
    ),
    LOGICAL_THINKING(
        displayName = "Logical Thinking",
        shortName = "Logic",
        description = "Discover hidden rules, complete patterns, and solve deductive puzzles."
    ),
    CRITICAL_THINKING(
        displayName = "Critical Thinking",
        shortName = "Critical",
        description = "Identify assumptions, spot logical fallacies, and separate facts from opinions."
    ),
    ATTENTION_CONCENTRATION(
        displayName = "Attention & Concentration",
        shortName = "Attention",
        description = "Filter distractors, detect targets rapidly, and switch focus cleanly."
    ),
    PROCESSING_SPEED(
        displayName = "Processing Speed",
        shortName = "Speed",
        description = "Match symbols, compare quantities, and classify visuals with speed and precision."
    ),
    MATHEMATICAL_REASONING(
        displayName = "Mathematical Reasoning",
        shortName = "Math",
        description = "Build mental arithmetic fluency, estimation accuracy, and quantitative insight."
    ),
    VISUAL_SPATIAL(
        displayName = "Visual-Spatial Intelligence",
        shortName = "Spatial",
        description = "Rotate shapes mentally, track mirror reflections, and solve spatial grids."
    ),
    VERBAL_INTELLIGENCE(
        displayName = "Verbal Intelligence",
        shortName = "Verbal",
        description = "Master analogies, word classifications, and sentence-level logical relationships."
    ),
    CREATIVITY(
        displayName = "Creativity",
        shortName = "Creativity",
        description = "Connect remote concepts, discover unusual uses, and innovate fresh patterns."
    ),
    PLANNING_EXECUTIVE(
        displayName = "Planning & Executive Functions",
        shortName = "Executive",
        description = "Prioritize tasks, resist impulse traps, and plan multi-step strategies under constraints."
    )
}

@Serializable
enum class DifficultyStage(
    val label: String,
    val minLevel: Int,
    val maxLevel: Int
) {
    BEGINNER("Beginner", 1, 100),
    BASIC("Basic", 101, 250),
    INTERMEDIATE("Intermediate", 251, 400),
    ADVANCED("Advanced", 401, 550),
    EXPERT("Expert", 551, 700),
    MASTER("Master", 701, 850),
    GRANDMASTER("Grandmaster", 851, 1000)
}

@Serializable
enum class PracticeDifficulty(val label: String, val mappedLevel: Int) {
    EASY("Easy", 35),
    MODERATE("Moderate", 220),
    HARD("Hard", 480),
    EXPERT("Expert", 740),
    GOD_MODE("God Mode", 980)
}

@Serializable
enum class GamePlayMode(val label: String, val description: String) {
    CAMPAIGN("1,000-Level Campaign", "Progressive mastery from Level 1 to Level 1,000"),
    TIMED("Time Challenge", "Beat the countdown with high accuracy"),
    ACCURACY("Accuracy Mode", "No mistakes allowed — focus on precision"),
    RELAXED("Relaxed Practice", "No timer pressure — learn at your own pace")
}

@Serializable
enum class BrainGameMechanic {
    MEMORY_SEQUENCE,
    REVERSE_MEMORY_SEQUENCE,
    VISUAL_GRID_MEMORY,
    NUMBER_PATTERN,
    LOGICAL_DEDUCTION,
    FACT_VS_OPINION,
    FALLACY_DETECTOR,
    VISUAL_SEARCH_GRID,
    ATTENTION_SWITCH,
    RAPID_SYMBOL_MATCH,
    QUICK_COMPARISON,
    MENTAL_ARITHMETIC,
    QUANTITATIVE_ESTIMATION,
    MENTAL_ROTATION,
    MIRROR_TRANSFORMATION,
    VERBAL_ANALOGY,
    VERBAL_CLASSIFICATION,
    REMOTE_ASSOCIATION,
    CONSTRAINT_PLANNING,
    STROOP_IMPULSE_CONTROL
}

data class GameTutorial(
    val introduction: String,
    val objective: String,
    val rules: List<String>,
    val howToPlay: List<String>,
    val controls: String,
    val demonstrationPrompt: String,
    val demonstrationAnswer: String,
    val demonstrationExplanation: String,
    val guidedPracticePrompt: String,
    val guidedPracticeOptions: List<String>,
    val guidedPracticeCorrectIndex: Int,
    val mistakeExplanation: String,
    val tipsAndStrategies: List<String>
)

data class BrainGameDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: CognitiveCategory,
    val mechanic: BrainGameMechanic,
    val maxLevels: Int = 1000,
    val tutorial: GameTutorial
)

data class BrainPuzzle(
    val id: String,
    val gameId: String,
    val level: Int,
    val stage: DifficultyStage,
    val mechanic: BrainGameMechanic,
    val prompt: String,
    val subPrompt: String = "",
    val memorySequence: List<String> = emptyList(),
    val memoryDisplayMillis: Long = 0L,
    val gridSize: Int = 0,
    val gridHighlightedCells: Set<Int> = emptySet(),
    val gridSymbols: List<String> = emptyList(),
    val gridTargetSymbol: String = "",
    val stroopWord: String = "",
    val stroopInkColorName: String = "",
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = -1,
    val correctAnswerText: String = "",
    val hintText: String,
    val explanation: String,
    val basePoints: Int = 100
) {
    fun isValid(): Boolean {
        return when (mechanic) {
            BrainGameMechanic.VISUAL_GRID_MEMORY -> {
                gridSize >= 2 &&
                    gridHighlightedCells.isNotEmpty() &&
                    gridHighlightedCells.all { it in 0 until (gridSize * gridSize) }
            }
            BrainGameMechanic.VISUAL_SEARCH_GRID -> {
                gridSize >= 2 &&
                    gridSymbols.size == gridSize * gridSize &&
                    gridTargetSymbol.isNotBlank() &&
                    gridSymbols.contains(gridTargetSymbol)
            }
            else -> {
                options.size >= 2 && correctOptionIndex in options.indices && prompt.isNotBlank()
            }
        }
    }
}
