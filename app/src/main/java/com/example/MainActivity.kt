package com.example

import android.content.Intent
import android.os.Bundle
import android.view.Choreographer
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.assistant.AssistantViewModel
import com.example.assistant.configureAppCheck
import com.example.core.compat.ApiCompat
import com.example.core.model.ScreenRoute
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.assistant.NoirAssistantScreen
import com.example.ui.controlcenter.ControlCenterScreen
import com.example.ui.home.HomeScreen
import com.example.ui.notifications.NotificationCenterScreen
import com.example.ui.search.SearchScreen
import com.example.ui.settings.SettingsDetailScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.NoirXTheme
import com.example.ui.visualsearch.CircleToSearchScreen
import com.example.visualsearch.CircleSearchViewModel

class MainActivity : ComponentActivity() {

    private val launcherViewModel: NoirLauncherViewModel by viewModels()
    private val assistantViewModel: AssistantViewModel by viewModels()
    private val circleSearchViewModel: CircleSearchViewModel by viewModels()

    private var lastFrameNs = 0L
    private var frameSampleCounter = 0
    private var frameCallback: Choreographer.FrameCallback? = null
    private var homeIntentSignal = mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val settings by launcherViewModel.settings.collectAsStateWithLifecycle()
            val adaptiveConfig by launcherViewModel.adaptiveConfig.collectAsStateWithLifecycle()
            val isOnline by launcherViewModel.isOnline.collectAsStateWithLifecycle()

            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, settings.language) {
                ApiCompat.createLocalizedContext(baseContext, settings.language)
            }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                NoirXTheme(
                    settings = settings,
                    adaptiveConfig = adaptiveConfig
                ) {
                    val navController = rememberNavController()
                    var drawerOpen by remember { mutableStateOf(false) }
                    var pendingAssistantPrompt by remember { mutableStateOf<String?>(null) }

                    val homeSignal = homeIntentSignal.value
                    androidx.compose.runtime.LaunchedEffect(homeSignal) {
                        if (homeSignal > 0) {
                            drawerOpen = false
                            navController.popBackStack(ScreenRoute.Home.route, inclusive = false)
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ScreenRoute.Home.route
                    ) {
                        composable(ScreenRoute.Home.route) {
                            HomeScreen(
                                viewModel = launcherViewModel,
                                drawerOpen = drawerOpen,
                                onSetDrawerOpen = { drawerOpen = it },
                                onOpenSearch = { navController.navigate(ScreenRoute.Search.route) },
                                onOpenAssistant = {
                                    pendingAssistantPrompt = null
                                    navController.navigate(ScreenRoute.Assistant.route)
                                },
                                onOpenCircleSearch = { navController.navigate(ScreenRoute.CircleToSearch.route) },
                                onOpenNotifications = { navController.navigate(ScreenRoute.Notifications.route) },
                                onOpenControlCenter = { navController.navigate(ScreenRoute.ControlCenter.route) },
                                onOpenSettings = { navController.navigate(ScreenRoute.Settings.route) }
                            )
                        }

                        composable(ScreenRoute.Search.route) {
                            SearchScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() },
                                onOpenAssistant = { prompt ->
                                    pendingAssistantPrompt = prompt
                                    navController.navigate(ScreenRoute.Assistant.route)
                                },
                                onOpenCircleSearch = {
                                    navController.navigate(ScreenRoute.CircleToSearch.route)
                                }
                            )
                        }

                        composable(ScreenRoute.Assistant.route) {
                            NoirAssistantScreen(
                                assistantViewModel = assistantViewModel,
                                initialPrompt = pendingAssistantPrompt,
                                isOnline = isOnline,
                                onBack = {
                                    pendingAssistantPrompt = null
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(ScreenRoute.CircleToSearch.route) {
                            CircleToSearchScreen(
                                viewModel = circleSearchViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.Notifications.route) {
                            NotificationCenterScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.ControlCenter.route) {
                            ControlCenterScreen(
                                viewModel = launcherViewModel,
                                onOpenSettings = { navController.navigate(ScreenRoute.Settings.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.Settings.route) {
                            SettingsScreen(
                                onOpenSection = { section ->
                                    navController.navigate(ScreenRoute.SettingsDetail.create(section.id))
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ScreenRoute.SettingsDetail.route,
                            arguments = listOf(navArgument("section") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val section = backStackEntry.arguments?.getString("section").orEmpty()
                            SettingsDetailScreen(
                                sectionId = section,
                                viewModel = launcherViewModel,
                                assistantViewModel = assistantViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        launcherViewModel.widgetHostManager.startListening()
        startLightweightFrameMonitor()
    }

    override fun onResume() {
        super.onResume()
        launcherViewModel.refreshSystemStates()
    }

    override fun onStop() {
        stopLightweightFrameMonitor()
        launcherViewModel.widgetHostManager.stopListening()
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeIntentSignal.value += 1
        }
    }

    private fun startLightweightFrameMonitor() {
        if (frameCallback != null) return
        val cb = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (lastFrameNs != 0L) {
                    frameSampleCounter++
                    // Sample every 30th frame to keep overhead near zero
                    if (frameSampleCounter >= 30) {
                        frameSampleCounter = 0
                        val deltaMs = (frameTimeNanos - lastFrameNs) / 1_000_000f
                        launcherViewModel.adaptiveEngine.reportFrameDurationMs(deltaMs)
                    }
                }
                lastFrameNs = frameTimeNanos
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
        frameCallback = cb
        Choreographer.getInstance().postFrameCallback(cb)
    }

    private fun stopLightweightFrameMonitor() {
        frameCallback?.let { Choreographer.getInstance().removeFrameCallback(it) }
        frameCallback = null
        lastFrameNs = 0L
    }
}
