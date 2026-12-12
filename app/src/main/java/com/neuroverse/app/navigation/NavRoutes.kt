package com.neuroverse.app.navigation

object NavRoutes {
    // 6 Primary Bottom Navigation Tabs
    const val HOME = "home"
    const val BRAIN_ARENA = "brain_arena"
    const val ENGLISH_MASTERY = "english_mastery"
    const val PROGRESS = "progress"
    const val NEURO_AI = "neuro_ai"
    const val SETTINGS = "settings"

    // Brain Arena Sub-routes
    const val BRAIN_DETAIL = "brain_detail/{gameId}"
    const val BRAIN_PLAY = "brain_play/{gameId}/{level}/{mode}/{randomized}"

    // Strategic Thinking Sub-routes
    const val STRATEGY_HUB = "strategy_hub"
    const val STRATEGY_PLAY = "strategy_play/{gameId}"

    // English Mastery Sub-routes
    const val ENGLISH_DAY = "english_day/{dayNumber}"
    const val ENGLISH_GAME = "english_game/{gameId}"
    const val ENGLISH_CONVERSATION = "english_conversation"

    fun brainDetail(gameId: String) = "brain_detail/$gameId"
    fun brainPlay(gameId: String, level: Int, mode: String, randomized: Boolean) =
        "brain_play/$gameId/$level/$mode/$randomized"

    fun englishDay(dayNumber: Int) = "english_day/$dayNumber"
    fun englishGame(gameId: String) = "english_game/$gameId"
    fun strategyPlay(gameId: String) = "strategy_play/$gameId"

    val primaryTabs = setOf(HOME, BRAIN_ARENA, ENGLISH_MASTERY, PROGRESS, NEURO_AI, SETTINGS)
}
