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
import com.example.ui.onboarding.InitialSetupScreen
import com.example.ui.onboarding.PermissionGuideScreen
import com.example.ui.onboarding.SplashScreen
import com.example.ui.onboarding.WelcomeScreen
import com.example.ui.search.SearchScreen
import com.example.ui.settings.SettingsDetailScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.studios.AmbientDisplayScreen
import com.example.ui.studios.ChargingExperienceScreen
import com.example.ui.studios.ChargingStudioScreen
import com.example.ui.studios.ClockStudioScreen
import com.example.ui.studios.ColorLabScreen
import com.example.ui.studios.ControlCenterEditorScreen
import com.example.ui.studios.DepthEffectEditorScreen
import com.example.ui.studios.DynamicIslandEditorScreen
import com.example.ui.studios.FocusSpaceScreen
import com.example.ui.studios.GestureSettingsScreen
import com.example.ui.studios.HomeEditorScreen
import com.example.ui.studios.IconStudioScreen
import com.example.ui.studios.LiquidDockEditorScreen
import com.example.ui.studios.LockScreenStudioScreen
import com.example.ui.studios.MotionStudioScreen
import com.example.ui.studios.MusicIslandEditorScreen
import com.example.ui.studios.NotificationSettingsScreen
import com.example.ui.studios.SmartHubScreen
import com.example.ui.studios.StandbyExperienceScreen
import com.example.ui.studios.StandbyStudioScreen
import com.example.ui.studios.StatusBarEditorScreen
import com.example.ui.studios.SuperIslandEditorScreen
import com.example.ui.studios.ThemeGalleryScreen
import com.example.ui.studios.TypographyStudioScreen
import com.example.ui.studios.WallpaperStudioScreen
import com.example.ui.studios.WidgetStudioScreen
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

        val launchedAsHome = intent?.hasCategory(Intent.CATEGORY_HOME) == true

        setContent {
            val settings by launcherViewModel.settings.collectAsStateWithLifecycle()
            val studioConfig by launcherViewModel.studioConfig.collectAsStateWithLifecycle()
            val adaptiveConfig by launcherViewModel.adaptiveConfig.collectAsStateWithLifecycle()
            val isOnline by launcherViewModel.isOnline.collectAsStateWithLifecycle()
            val isStudioLoaded by launcherViewModel.isStudioLoaded.collectAsStateWithLifecycle()

            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, settings.language) {
                ApiCompat.createLocalizedContext(baseContext, settings.language)
            }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                NoirXTheme(
                    settings = settings,
                    studioConfig = studioConfig,
                    adaptiveConfig = adaptiveConfig
                ) {
                    val navController = rememberNavController()
                    var drawerOpen by remember { mutableStateOf(false) }
                    var pendingAssistantPrompt by remember { mutableStateOf<String?>(null) }

                    val homeSignal = homeIntentSignal.value
                    androidx.compose.runtime.LaunchedEffect(homeSignal) {
                        if (homeSignal > 0) {
                            drawerOpen = false
                            val popped = navController.popBackStack(ScreenRoute.Home.route, inclusive = false)
                            if (!popped) {
                                navController.navigate(ScreenRoute.Home.route) {
                                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = if (launchedAsHome) ScreenRoute.Home.route else ScreenRoute.Splash.route
                    ) {
                        // Screens 1–4: Onboarding Flow
                        composable(ScreenRoute.Splash.route) {
                            SplashScreen(
                                isStudioLoaded = isStudioLoaded,
                                onboardingCompleted = studioConfig.onboardingCompleted,
                                onContinueToWelcome = {
                                    navController.navigate(ScreenRoute.Welcome.route) {
                                        popUpTo(ScreenRoute.Splash.route) { inclusive = true }
                                    }
                                },
                                onContinueToHome = {
                                    navController.navigate(ScreenRoute.Home.route) {
                                        popUpTo(ScreenRoute.Splash.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(ScreenRoute.Welcome.route) {
                            WelcomeScreen(
                                onStartSetup = { navController.navigate(ScreenRoute.InitialSetup.route) },
                                onSkipToHome = {
                                    launcherViewModel.completeOnboarding()
                                    navController.navigate(ScreenRoute.Home.route) {
                                        popUpTo(ScreenRoute.Welcome.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(ScreenRoute.InitialSetup.route) {
                            InitialSetupScreen(
                                viewModel = launcherViewModel,
                                onNextPermissions = { navController.navigate(ScreenRoute.PermissionGuide.route) },
                                onFinishHome = {
                                    navController.navigate(ScreenRoute.Home.route) {
                                        popUpTo(ScreenRoute.Welcome.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.PermissionGuide.route) {
                            PermissionGuideScreen(
                                viewModel = launcherViewModel,
                                onDone = {
                                    navController.navigate(ScreenRoute.Home.route) {
                                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Screens 5, 7, 8+: Home, Drawer, Smart Search, Assistant, Circle to Search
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
                                onOpenSettings = { navController.navigate(ScreenRoute.Settings.route) },
                                onOpenSmartHub = { navController.navigate(ScreenRoute.SmartHub.route) },
                                onOpenHomeEditor = { navController.navigate(ScreenRoute.HomeEditor.route) },
                                onOpenMusicEditor = { navController.navigate(ScreenRoute.MusicIslandEditor.route) },
                                onOpenStatusBarEditor = { navController.navigate(ScreenRoute.StatusBarEditor.route) },
                                onOpenChargingSpace = { navController.navigate(ScreenRoute.ChargingExperience.route) },
                                onOpenStandby = { navController.navigate(ScreenRoute.StandbyExperience.route) },
                                onOpenAmbient = { navController.navigate(ScreenRoute.AmbientDisplay.route) },
                                onOpenFocusSpace = { navController.navigate(ScreenRoute.FocusSpace.route) },
                                onOpenWidgetStudio = { navController.navigate(ScreenRoute.WidgetStudio.route) }
                            )
                        }

                        composable(ScreenRoute.HomeEditor.route) {
                            HomeEditorScreen(
                                viewModel = launcherViewModel,
                                onOpenClockStudio = { navController.navigate(ScreenRoute.ClockStudio.route) },
                                onOpenWallpaperStudio = { navController.navigate(ScreenRoute.WallpaperStudio.route) },
                                onOpenWidgetStudio = { navController.navigate(ScreenRoute.WidgetStudio.route) },
                                onOpenLiquidDockEditor = { navController.navigate(ScreenRoute.LiquidDockEditor.route) },
                                onBack = { navController.popBackStack() }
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
                                onOpenControlEditor = { navController.navigate(ScreenRoute.ControlCenterEditor.route) },
                                onOpenStandby = { navController.navigate(ScreenRoute.StandbyExperience.route) },
                                onOpenCharging = { navController.navigate(ScreenRoute.ChargingExperience.route) },
                                onOpenFocus = { navController.navigate(ScreenRoute.FocusSpace.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.SmartHub.route) {
                            SmartHubScreen(
                                viewModel = launcherViewModel,
                                onOpenControlCenter = { navController.navigate(ScreenRoute.ControlCenter.route) },
                                onOpenStandby = { navController.navigate(ScreenRoute.StandbyExperience.route) },
                                onOpenCharging = { navController.navigate(ScreenRoute.ChargingExperience.route) },
                                onOpenAmbient = { navController.navigate(ScreenRoute.AmbientDisplay.route) },
                                onOpenFocusSpace = { navController.navigate(ScreenRoute.FocusSpace.route) },
                                onOpenNotifications = { navController.navigate(ScreenRoute.Notifications.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Screens 9–12: Priority Islands & Status Bar Editors
                        composable(ScreenRoute.DynamicIslandEditor.route) {
                            DynamicIslandEditorScreen(
                                viewModel = launcherViewModel,
                                onOpenNotifications = { navController.navigate(ScreenRoute.Notifications.route) },
                                onOpenChargingSpace = { navController.navigate(ScreenRoute.ChargingExperience.route) },
                                onOpenMusicEditor = { navController.navigate(ScreenRoute.MusicIslandEditor.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.MusicIslandEditor.route) {
                            MusicIslandEditorScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.SuperIslandEditor.route) {
                            SuperIslandEditorScreen(
                                viewModel = launcherViewModel,
                                onOpenMusicEditor = { navController.navigate(ScreenRoute.MusicIslandEditor.route) },
                                onOpenChargingSpace = { navController.navigate(ScreenRoute.ChargingExperience.route) },
                                onOpenNotifications = { navController.navigate(ScreenRoute.Notifications.route) },
                                onOpenSmartHub = { navController.navigate(ScreenRoute.SmartHub.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.StatusBarEditor.route) {
                            StatusBarEditorScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Screens 13–18: Visual Personalization Studios
                        composable(ScreenRoute.IconStudio.route) {
                            IconStudioScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.LockScreenStudio.route) {
                            LockScreenStudioScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.ClockStudio.route) {
                            ClockStudioScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.WallpaperStudio.route) {
                            WallpaperStudioScreen(
                                viewModel = launcherViewModel,
                                onOpenDepthEditor = { navController.navigate(ScreenRoute.DepthEffectEditor.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.DepthEffectEditor.route) {
                            DepthEffectEditorScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.LiquidDockEditor.route) {
                            LiquidDockEditorScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Screens 19, 25 + Ambient & Focus Experiences
                        composable(ScreenRoute.StandbyStudio.route) {
                            StandbyStudioScreen(
                                viewModel = launcherViewModel,
                                onLaunchStandby = { navController.navigate(ScreenRoute.StandbyExperience.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.StandbyExperience.route) {
                            StandbyExperienceScreen(
                                viewModel = launcherViewModel,
                                onExit = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.ChargingStudio.route) {
                            ChargingStudioScreen(
                                viewModel = launcherViewModel,
                                onLaunchChargingExperience = { navController.navigate(ScreenRoute.ChargingExperience.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.ChargingExperience.route) {
                            ChargingExperienceScreen(
                                viewModel = launcherViewModel,
                                onExit = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.AmbientDisplay.route) {
                            AmbientDisplayScreen(
                                viewModel = launcherViewModel,
                                onExit = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.FocusSpace.route) {
                            FocusSpaceScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Screens 20, 22, 23, 24: Editors & Gestures
                        composable(ScreenRoute.ControlCenterEditor.route) {
                            ControlCenterEditorScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.WidgetStudio.route) {
                            WidgetStudioScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.GestureSettings.route) {
                            GestureSettingsScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.NotificationSettings.route) {
                            NotificationSettingsScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Screens 26–29: Theme Engine, Color Lab, Typography & Motion Studios
                        composable(ScreenRoute.ThemeGallery.route) {
                            ThemeGalleryScreen(
                                viewModel = launcherViewModel,
                                onOpenColorLab = { navController.navigate(ScreenRoute.ColorLab.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.ColorLab.route) {
                            ColorLabScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.TypographyStudio.route) {
                            TypographyStudioScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoute.MotionStudio.route) {
                            MotionStudioScreen(
                                viewModel = launcherViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Screens 30–33+: Personalization Studio Hub & System Settings
                        composable(ScreenRoute.Settings.route) {
                            SettingsScreen(
                                onOpenSection = { section ->
                                    navController.navigate(ScreenRoute.SettingsDetail.create(section.id))
                                },
                                onOpenRoute = { route ->
                                    navController.navigate(route)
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
