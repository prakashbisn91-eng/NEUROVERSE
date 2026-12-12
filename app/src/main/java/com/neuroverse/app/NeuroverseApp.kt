package com.neuroverse.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.neuroverse.app.ui.strategy.StrategyHubScreen
import com.neuroverse.app.ui.strategy.StrategyPlayScreen
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.NeuroverseTheme
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SoundFxHelper
import com.neuroverse.app.utils.SpeechHelper
import com.neuroverse.app.utils.rememberDebouncedClick

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val activeColor: Color
)

@Composable
fun NeuroverseApp() {
    val context = LocalContext.current
    val repository = remember { ProgressRepository(context) }
    val speechHelper = remember { SpeechHelper(context) }
    val state by repository.state.collectAsState()

    LaunchedEffect(state.preferences.soundAndTtsEnabled) {
        speechHelper.enabled = state.preferences.soundAndTtsEnabled
        SoundFxHelper.enabled = state.preferences.soundAndTtsEnabled
    }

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
                    text = "Hi! I'm NEURO AI. Ask for game hints, rules, English grammar in Hindi, vocabulary explanations, or a personalized daily study plan anytime.",
                    isDemoFallback = state.preferences.backendEndpointUrl.isBlank()
                )
            )
        )
    }

    val bottomTabs = remember {
        listOf(
            BottomNavTab(NavRoutes.HOME, "Home", Icons.Rounded.Home, NeuroIndigo),
            BottomNavTab(NavRoutes.BRAIN_ARENA, "Brain", Icons.Rounded.Psychology, Color(0xFF7C3AED)),
            BottomNavTab(NavRoutes.ENGLISH_MASTERY, "English", Icons.Rounded.Translate, EnglishPrimary),
            BottomNavTab(NavRoutes.PROGRESS, "Stats", Icons.Rounded.BarChart, XpAmber),
            BottomNavTab(NavRoutes.NEURO_AI, "AI", Icons.Rounded.AutoAwesome, NeuroCyan),
            BottomNavTab(NavRoutes.SETTINGS, "Settings", Icons.Rounded.Settings, BrainPrimary)
        )
    }

    val density = LocalDensity.current
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0

    // Hide bottom bar when keyboard is open so AI/Settings/Chat input sits flush above keyboard with zero gap
    val showBottomBar = (currentRoute in NavRoutes.primaryTabs) && !isKeyboardOpen
    // Hide floating AI button on AI, Settings, and Conversation screens so it never covers controls
    val showFloatingAiButton = currentRoute !in setOf(
        NavRoutes.NEURO_AI,
        NavRoutes.SETTINGS,
        NavRoutes.ENGLISH_CONVERSATION
    ) && !isKeyboardOpen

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

    NeuroverseTheme(darkTheme = state.preferences.darkThemeEnabled, accentStyle = state.preferences.accentThemeStyle) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    ProBottomNavigationBar(
                        tabs = bottomTabs,
                        currentRoute = currentRoute,
                        onSelectTab = { route -> navigateToPrimaryTab(route) }
                    )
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
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "Open NEURO AI Assistant")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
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
                            },
                            onBossCompleted = { repository.recordBossChallengeCompleted(150) },
                            speechHelper = speechHelper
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
                            },
                            speechHelper = speechHelper,
                            backendUrl = state.preferences.backendEndpointUrl,
                            authToken = state.preferences.backendAuthToken,
                            onRateSrs = { w, q -> repository.recordSrsReview(w, q) },
                            onClearMistake = { id -> repository.removeMistake(id) },
                            onToggleBookmark = { w -> repository.toggleBookmarkWord(w) }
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
                            onBack = { navController.popBackStack() },
                            backendUrl = state.preferences.backendEndpointUrl,
                            authToken = state.preferences.backendAuthToken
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
                            onSaveMistake = { m -> repository.saveMistake(m) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.ENGLISH_CONVERSATION) {
                        ConversationAiScreen(
                            speechHelper = speechHelper,
                            onBack = { navController.popBackStack() },
                            backendUrl = state.preferences.backendEndpointUrl,
                            authToken = state.preferences.backendAuthToken
                        )
                    }


                    composable(NavRoutes.STRATEGY_HUB) {
                        StrategyHubScreen(
                            onBack = { navController.popBackStack() },
                            onOpenGame = { gameId ->
                                navController.navigate(NavRoutes.strategyPlay(gameId)) { launchSingleTop = true }
                            }
                        )
                    }

                    composable(
                        route = NavRoutes.STRATEGY_PLAY,
                        arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                    ) { entry ->
                        val gameId = entry.arguments?.getString("gameId").orEmpty()
                        StrategyPlayScreen(
                            gameId = gameId,
                            onBack = { navController.popBackStack() },
                            onAwardXp = { xp -> repository.recordBossChallengeCompleted(xp) }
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
                            onChangeMode = { mode -> repository.setAiMode(mode) },
                            onOpenSettings = { navigateToPrimaryTab(NavRoutes.SETTINGS) }
                        )
                    }

                    composable(NavRoutes.SETTINGS) {
                        SettingsScreen(
                            preferences = state.preferences,
                            onUpdatePreferences = { transform -> repository.updatePreferences(transform) },
                            onResetProgress = { repository.resetAllProgress() },
                            onExportBackup = { repository.exportProgressJson() },
                            onImportBackup = { raw -> repository.importProgressJson(raw) }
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

@Composable
private fun ProBottomNavigationBar(
    tabs: List<BottomNavTab>,
    currentRoute: String,
    onSelectTab: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        tonalElevation = 3.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val safeNav = rememberDebouncedClick { onSelectTab(tab.route) }
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.06f else 1.0f,
                        animationSpec = spring(dampingRatio = 0.6f),
                        label = "navScale"
                    )
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) tab.activeColor.copy(alpha = 0.16f) else Color.Transparent,
                        animationSpec = tween(220),
                        label = "navPill"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) tab.activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(220),
                        label = "navTint"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = safeNav
                            )
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .clip(RoundedCornerShape(14.dp))
                                .background(pillColor)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = iconTint,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
