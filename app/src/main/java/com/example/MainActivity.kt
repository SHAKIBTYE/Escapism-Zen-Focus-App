package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.service.FocusService
import com.example.ui.navigation.Screen
import com.example.ui.screens.AddTaskScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.AlarmScreen
import com.example.ui.screens.CompleteScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.EscapismTheme
import com.example.util.TimeUtil
import com.example.viewmodel.EscapismViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: EscapismViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val navController = rememberNavController()
            EscapismTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkZenBg
                ) {
                    EscapismAppNavHost(
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }

            LaunchedEffect(intent) {
                handleNavigationIntent(intent, navController)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkPermissions()
    }

    private fun handleNavigationIntent(intent: Intent?, navController: NavHostController) {
        val navTarget = intent?.getStringExtra("navigate") ?: return
        val taskId = intent.getStringExtra("taskId") ?: ""
        when (navTarget) {
            "alarm" -> {
                navController.navigate(Screen.Alarm.createRoute(taskId)) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                }
            }
            "focus" -> {
                navController.navigate(Screen.Focus.createRoute(taskId)) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                }
            }
            "complete" -> {
                navController.navigate(Screen.Complete.createRoute(taskId)) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                }
            }
        }
    }
}

@Composable
fun EscapismAppNavHost(
    navController: NavHostController,
    viewModel: EscapismViewModel
) {
    val settings by viewModel.settings.collectAsState()
    val todayTasks by viewModel.todayTasks.collectAsState()
    val tomorrowTasks by viewModel.tomorrowTasks.collectAsState()
    val recentSessions by viewModel.recentSessions.collectAsState()
    val allSessions by viewModel.allSessions.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()
    val todayJournal by viewModel.todayJournal.collectAsState()
    val activeSession by viewModel.activeFocusSession.collectAsState()
    val deviceAdminGranted by viewModel.deviceAdminGranted.collectAsState()
    val accessibilityGranted by viewModel.accessibilityGranted.collectAsState()
    val dndGranted by viewModel.dndGranted.collectAsState()

    val streak = TimeUtil.calculateStreak(allSessions)
    val totalFocusMin = allSessions.sumOf { it.actualMin }
    val timeSavedMin = TimeUtil.calculateTimeSavedMinutes(totalFocusMin)
    val tasksDoneCount = todayTasks.count { it.completed } + tomorrowTasks.count { it.completed }

    val showPermWarning = settings.onboardingComplete && (!deviceAdminGranted || !accessibilityGranted)

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // 1. SPLASH SCREEN
        composable(Screen.Splash.route) {
            SplashScreen(
                onboardingComplete = settings.onboardingComplete,
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 2. ONBOARDING SCREEN
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                deviceAdminGranted = deviceAdminGranted,
                accessibilityGranted = accessibilityGranted,
                dndGranted = dndGranted,
                onRefreshPermissions = { viewModel.checkPermissions() },
                onCompleteOnboarding = { username, pin, hint, emergencyPkgs, blockedPkgs ->
                    viewModel.setUsername(username)
                    viewModel.setPin(pin, hint)
                    viewModel.setEmergencyPackages(emergencyPkgs)
                    viewModel.setBlockedPackages(blockedPkgs)
                    viewModel.setOnboardingComplete(true)

                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // 3. HOME DASHBOARD SCREEN
        composable(Screen.Home.route) {
            HomeScreen(
                username = settings.username,
                streak = streak,
                timeSavedMin = timeSavedMin,
                tasksDoneCount = tasksDoneCount,
                todayTasks = todayTasks,
                tomorrowTasks = tomorrowTasks,
                allTasks = allTasks,
                onAddTaskClick = { navController.navigate(Screen.AddTask.route) },
                onStatsClick = { navController.navigate(Screen.Stats.route) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onStartNowClick = { task ->
                    viewModel.startFocusSession(task.id, task.title, task.durationMin)
                    navController.navigate(Screen.Focus.createRoute(task.id))
                },
                onCompleteEarlyClick = { task ->
                    viewModel.completeTaskEarly(task)
                },
                onSkipTaskClick = { task, reason ->
                    viewModel.skipTask(task, reason)
                },
                onBannerPermissionClick = { navController.navigate(Screen.Settings.route) },
                showPermissionWarning = showPermWarning,
                recentSessions = recentSessions,
                onCalendarClick = { navController.navigate(Screen.Calendar.route) }
            )
        }

        // 4. ADD TASK SCREEN (with reading goals & offline activities)
        composable(Screen.AddTask.route) {
            val installedApps = remember { viewModel.getInstalledLaunchableApps() }
            AddTaskScreen(
                onBack = { navController.popBackStack() },
                installedApps = installedApps,
                initialDate = null,
                onSaveTask = { title, time, durationMin, priority, date, isOnline, onlineAllowedApps ->
                    viewModel.addTask(title, time, durationMin, priority, date, isOnline, onlineAllowedApps)
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AddTaskForDate.route) { backStackEntry ->
            val dateParam = backStackEntry.arguments?.getString("date")
            val installedApps = remember { viewModel.getInstalledLaunchableApps() }
            AddTaskScreen(
                onBack = { navController.popBackStack() },
                installedApps = installedApps,
                initialDate = dateParam,
                onSaveTask = { title, time, durationMin, priority, date, isOnline, onlineAllowedApps ->
                    viewModel.addTask(title, time, durationMin, priority, date, isOnline, onlineAllowedApps)
                    navController.popBackStack()
                }
            )
        }

        // 4b. CALENDAR SCREEN
        composable(Screen.Calendar.route) {
            CalendarScreen(
                onBack = { navController.popBackStack() },
                viewModel = viewModel,
                onStartNowClick = { task ->
                    viewModel.startFocusSession(task.id, task.title, task.durationMin)
                    navController.navigate(Screen.Focus.createRoute(task.id))
                },
                onCompleteEarlyClick = { task ->
                    viewModel.completeTaskEarly(task)
                },
                onSkipTaskClick = { task, reason ->
                    viewModel.skipTask(task, reason)
                },
                onAddTaskForDate = { dateStr ->
                    navController.navigate(Screen.AddTaskForDate.createRoute(dateStr))
                }
            )
        }

        // 5. ALARM SCREEN
        composable(Screen.Alarm.route) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            val task = (todayTasks + tomorrowTasks).find { it.id == taskId }
            val title = task?.title ?: "Scheduled Focus Task"
            val dur = task?.durationMin ?: 30

            AlarmScreen(
                taskTitle = title,
                durationMin = dur,
                onStartFocus = {
                    viewModel.startFocusSession(taskId, title, dur)
                    navController.navigate(Screen.Focus.createRoute(taskId)) {
                        popUpTo(Screen.Alarm.createRoute(taskId)) { inclusive = true }
                    }
                },
                onSkipTask = { reason ->
                    if (task != null) {
                        viewModel.skipTask(task, reason)
                    }
                    FocusService.stopFocus(navController.context)
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Alarm.createRoute(taskId)) { inclusive = true }
                    }
                }
            )
        }

        // 6. FOCUS SCREEN
        composable(Screen.Focus.route) {
            FocusScreen(
                session = activeSession,
                customQuotes = settings.customQuotes,
                onPauseEmergencyApp = { pkg ->
                    viewModel.pauseEmergencyApp(pkg)
                },
                onEmergencyUnlock = { pin, reason ->
                    viewModel.endFocusWithPin(reason)
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Focus.route) { inclusive = true }
                    }
                },
                verifyPin = { pin -> viewModel.verifyPin(pin) },
                pinHint = settings.pinHint
            )
        }

        // 7. COMPLETE SCREEN
        composable(Screen.Complete.route) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            val task = (todayTasks + tomorrowTasks).find { it.id == taskId }
            val title = task?.title ?: "Focus Task"
            val dur = task?.durationMin ?: 30

            CompleteScreen(
                taskTitle = title,
                durationMin = dur,
                totalFocusMin = totalFocusMin,
                streak = streak,
                onBackToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Complete.route) { inclusive = true }
                    }
                },
                onAddExtraTime = { extraMins ->
                    if (task != null) {
                        viewModel.addExtraTimeAndRestart(task, extraMins)
                    } else {
                        viewModel.startFocusSession(taskId, title, extraMins)
                    }
                    navController.navigate(Screen.Focus.route) {
                        popUpTo(Screen.Complete.route) { inclusive = true }
                    }
                }
            )
        }

        // 8. SETTINGS SCREEN
        composable(Screen.Settings.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            SettingsScreen(
                settings = settings,
                deviceAdminGranted = deviceAdminGranted,
                accessibilityGranted = accessibilityGranted,
                dndGranted = dndGranted,
                onBack = { navController.popBackStack() },
                onChangePin = { pin, hint -> viewModel.setPin(pin, hint) },
                onChangeSoundType = { sound -> viewModel.setSoundType(sound) },
                onToggleVibration = { enabled -> viewModel.setVibrationEnabled(enabled) },
                onToggleEmergencyApp = { pkg ->
                    val curEmergency = settings.emergencyAppPackages
                    val curBlocked = settings.blockedAppPackages
                    if (curEmergency.contains(pkg)) {
                        viewModel.setEmergencyPackages(curEmergency - pkg)
                        viewModel.setBlockedPackages(curBlocked + pkg)
                    } else {
                        viewModel.setBlockedPackages(curBlocked - pkg)
                        viewModel.setEmergencyPackages(curEmergency + pkg)
                    }
                },
                onAddQuote = { quote -> viewModel.addCustomQuote(quote) },
                onDeleteQuote = { quote -> viewModel.deleteCustomQuote(quote) },
                onRefreshPermissions = { viewModel.checkPermissions() },
                onExportData = { uri -> 
                    viewModel.exportData(context, uri, onSuccess = {}, onError = {})
                }
            )
        }

        // 9. STATS SCREEN (with Nightly Reflection Journal)
        composable(Screen.Stats.route) {
            StatsScreen(
                streak = streak,
                totalFocusMin = totalFocusMin,
                tasksDoneCount = tasksDoneCount,
                timeSavedMin = timeSavedMin,
                recentSessions = recentSessions,
                allTasks = allTasks,
                todayJournal = todayJournal,
                onBack = { navController.popBackStack() },
                onSaveJournal = { text, rating -> viewModel.saveJournal(text, rating) }
            )
        }
    }
}
