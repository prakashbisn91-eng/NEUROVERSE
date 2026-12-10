package com.neuroverse.app

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.neuroverse.app.database.ProgressRepository
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiChatMessage
import com.neuroverse.app.navigation.NavRoutes
import com.neuroverse.app.ui.ai.NeuroAiOverlay
import com.neuroverse.app.ui.ai.NeuroAiScreen
import com.neuroverse.app.ui.brainarena.BrainArenaScreen
import com.neuroverse.app.ui.brainarena.GameDetailScreen
import com.neuroverse.app.ui.brainarena.GamePlayScreen
import com.neuroverse.app.ui.english.ConversationAiScreen
import com.neuroverse.app.ui.english.DailyLessonScreen
import com.neuroverse.app.ui.english.EnglishGamePlayScreen
import com.neuroverse.app.ui.english.EnglishMasteryScreen
import com.neuroverse.app.ui.home.HomeScreen
import com.neuroverse.app.ui.progress.ProgressDashboardScreen
import com.neuroverse.app.ui.settings.SettingsScreen
import com.neuroverse.app.ui.theme.NeuroverseTheme
import com.neuroverse.app.utils.SpeechHelper
import com.neuroverse.app.utils.rememberDebouncedClick

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun NeuroverseApp() {
    val context = LocalContext.current
    val repository = remember { ProgressRepository(context) }
    val speechHelper = remember { SpeechHelper(context) }
    val state by repository.state.collectAsState()

    DisposableEffect(Unit) {
        onDispose { speechHelper.shutdown() }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavRoutes.HOME

    var isAiOverlayOpen by remember { mutableStateOf(false) }
    var activeScreenContext by remember { mutableStateOf(ActiveScreenContext(screenName = "Home")) }
    var aiMessages by remember {
        mutableStateOf(
            listOf(
                AiChatMessage(
                    id = "welcome_ai",
                    isUser = false,
                    text = "Hi! I'm NEURO AI. Ask for game hints, rules, English grammar in Hindi, vocabulary explanations, or a study plan anytime.",
                    isDemoFallback = state.preferences.backendEndpointUrl.isBlank()
                )
            )
        )
    }

    val bottomTabs = remember {
        listOf(
            BottomNavTab(NavRoutes.HOME, "Home", Icons.Default.Home),
            BottomNavTab(NavRoutes.BRAIN_ARENA, "Brain", Icons.Default.Psychology),
            BottomNavTab(NavRoutes.ENGLISH_MASTERY, "English", Icons.Default.Translate),
            BottomNavTab(NavRoutes.PROGRESS, "Stats", Icons.Default.BarChart),
            BottomNavTab(NavRoutes.NEURO_AI, "AI", Icons.Default.AutoAwesome),
            BottomNavTab(NavRoutes.SETTINGS, "Settings", Icons.Default.Settings)
        )
    }

    val showBottomBar = currentRoute in NavRoutes.primaryTabs
    val showFloatingAiButton = currentRoute != NavRoutes.NEURO_AI

    fun navigateToPrimaryTab(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NeuroverseTheme(darkTheme = state.preferences.darkThemeEnabled) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        tonalElevation = 6.dp,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val safeNav = rememberDebouncedClick { navigateToPrimaryTab(tab.route) }
                            NavigationBarItem(
                                selected = selected,
                                onClick = safeNav,
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showFloatingAiButton) {
                    val safeOpenAi = rememberDebouncedClick { isAiOverlayOpen = true }
                    FloatingActionButton(
                        onClick = safeOpenAi,
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Open NEURO AI Assistant")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.HOME,
                    enterTransition = { fadeIn(animationSpec = tween(220)) + slideInHorizontally(tween(220)) { it / 12 } },
                    exitTransition = { fadeOut(animationSpec = tween(160)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(200)) },
                    popExitTransition = { fadeOut(animationSpec = tween(160)) + slideOutHorizontally(tween(160)) { it / 12 } }
                ) {
                    composable(NavRoutes.HOME) {
                        HomeScreen(
                            state = state,
                            onNavigate = { target ->
                                if (target in NavRoutes.primaryTabs) {
                                    navigateToPrimaryTab(target)
                                } else {
                                    navController.navigate(target) { launchSingleTop = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.BRAIN_ARENA) {
                        BrainArenaScreen(
                            progress = state.brainProgress,
                            onOpenGame = { gameId ->
                                navController.navigate(NavRoutes.brainDetail(gameId)) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(
                        route = NavRoutes.BRAIN_DETAIL,
                        arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                    ) { entry ->
                        val gameId = entry.arguments?.getString("gameId").orEmpty()
                        GameDetailScreen(
                            gameId = gameId,
                            progress = state.brainProgress,
                            onBack = { navController.popBackStack() },
                            onLaunchGame = { id, lvl, mode, rand ->
                                navController.navigate(NavRoutes.brainPlay(id, lvl, mode.name, rand)) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(
                        route = NavRoutes.BRAIN_PLAY,
                        arguments = listOf(
                            navArgument("gameId") { type = NavType.StringType },
                            navArgument("level") { type = NavType.IntType },
                            navArgument("mode") { type = NavType.StringType },
                            navArgument("randomized") { type = NavType.BoolType }
                        )
                    ) { entry ->
                        val gameId = entry.arguments?.getString("gameId").orEmpty()
                        val level = entry.arguments?.getInt("level") ?: 1
                        val mode = entry.arguments?.getString("mode") ?: "CAMPAIGN"
                        val randomized = entry.arguments?.getBoolean("randomized") ?: false

                        GamePlayScreen(
                            gameId = gameId,
                            level = level,
                            modeName = mode,
                            randomizedPractice = randomized,
                            isAiOverlayOpen = isAiOverlayOpen,
                            pauseTimerOnAiOpen = state.preferences.pauseTimerOnAiOpen,
                            onUpdateAiContext = { ctx -> activeScreenContext = ctx },
                            onSessionFinished = { sId, gId, cat, lvl, score, correct, total, respMs, passed ->
                                repository.recordBrainGameSession(
                                    sessionId = sId,
                                    gameId = gId,
                                    category = cat,
                                    levelPlayed = lvl,
                                    score = score,
                                    correctCount = correct,
                                    totalQuestions = total,
                                    totalResponseTimeMs = respMs,
                                    passedLevel = passed
                                )
                            },
                            onBack = { navController.popBackStack() },
                            onLaunchNextLevel = { nextLvl ->
                                navController.navigate(NavRoutes.brainPlay(gameId, nextLvl, mode, false)) {
                                    popUpTo(NavRoutes.BRAIN_DETAIL) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(NavRoutes.ENGLISH_MASTERY) {
                        EnglishMasteryScreen(
                            progress = state.englishProgress,
                            onOpenDay = { day ->
                                navController.navigate(NavRoutes.englishDay(day)) { launchSingleTop = true }
                            },
                            onOpenEnglishGame = { gameId ->
                                navController.navigate(NavRoutes.englishGame(gameId)) { launchSingleTop = true }
                            },
                            onOpenConversationAi = {
                                navController.navigate(NavRoutes.ENGLISH_CONVERSATION) { launchSingleTop = true }
                            }
                        )
                    }

                    composable(
                        route = NavRoutes.ENGLISH_DAY,
                        arguments = listOf(navArgument("dayNumber") { type = NavType.IntType })
                    ) { entry ->
                        val day = entry.arguments?.getInt("dayNumber") ?: 1
                        DailyLessonScreen(
                            dayNumber = day,
                            completedSections = state.englishProgress.completedSectionsByDay[day] ?: emptySet(),
                            speechHelper = speechHelper,
                            onMarkSectionComplete = { d, sec, vocabCount ->
                                repository.markEnglishSectionCompleted(d, sec, vocabCount)
                            },
                            onRecordWritingScore = { score -> repository.recordWritingScore(score) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = NavRoutes.ENGLISH_GAME,
                        arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                    ) { entry ->
                        val gameId = entry.arguments?.getString("gameId").orEmpty()
                        EnglishGamePlayScreen(
                            gameId = gameId,
                            speechHelper = speechHelper,
                            onGameCompleted = { id, score, correct, total ->
                                repository.recordEnglishGameResult(id, score, correct, total)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.ENGLISH_CONVERSATION) {
                        ConversationAiScreen(
                            speechHelper = speechHelper,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.PROGRESS) {
                        ProgressDashboardScreen(state = state)
                    }

                    composable(NavRoutes.NEURO_AI) {
                        NeuroAiScreen(
                            assistanceMode = state.preferences.aiAssistanceMode,
                            screenContext = activeScreenContext,
                            backendUrl = state.preferences.backendEndpointUrl,
                            authToken = state.preferences.backendAuthToken,
                            messages = aiMessages,
                            onAppendMessages = { added -> aiMessages = aiMessages + added },
                            onChangeMode = { mode -> repository.setAiMode(mode) }
                        )
                    }

                    composable(NavRoutes.SETTINGS) {
                        SettingsScreen(
                            preferences = state.preferences,
                            onUpdatePreferences = { transform -> repository.updatePreferences(transform) },
                            onResetProgress = { repository.resetAllProgress() }
                        )
                    }
                }
            }
        }

        if (isAiOverlayOpen) {
            NeuroAiOverlay(
                assistanceMode = state.preferences.aiAssistanceMode,
                screenContext = activeScreenContext,
                backendUrl = state.preferences.backendEndpointUrl,
                authToken = state.preferences.backendAuthToken,
                messages = aiMessages,
                onAppendMessages = { added -> aiMessages = aiMessages + added },
                onChangeMode = { mode -> repository.setAiMode(mode) },
                onDismiss = { isAiOverlayOpen = false }
            )
        }
    }
}
