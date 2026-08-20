package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Home : Screen("home")
    object Camera : Screen("camera")
    object Tools : Screen("tools")
    object Projects : Screen("projects")
    object ProjectDetail : Screen("project_detail/{projectId}") {
        fun createRoute(projectId: Long): String = "project_detail/$projectId"
    }
    object Settings : Screen("settings")
}
