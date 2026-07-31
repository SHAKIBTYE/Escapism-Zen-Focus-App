package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object AddTask : Screen("add_task")
    object AddTaskForDate : Screen("add_task/{date}") {
        fun createRoute(date: String) = "add_task/$date"
    }
    object Alarm : Screen("alarm/{taskId}") {
        fun createRoute(taskId: String) = "alarm/$taskId"
    }
    object Focus : Screen("focus/{taskId}") {
        fun createRoute(taskId: String) = "focus/$taskId"
    }
    object Complete : Screen("complete/{taskId}") {
        fun createRoute(taskId: String) = "complete/$taskId"
    }
    object Calendar : Screen("calendar")
    object Settings : Screen("settings")
    object Stats : Screen("stats")
}
