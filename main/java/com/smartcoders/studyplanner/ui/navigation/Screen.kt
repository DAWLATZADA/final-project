package com.smartcoders.studyplanner.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Home : Screen("home", "Home", Icons.Filled.Home)
    data object Tasks : Screen("tasks", "Tasks", Icons.Filled.Task)
    data object Schedule : Screen("schedule", "Schedule", Icons.Filled.Schedule)
    data object Progress : Screen("progress", "Progress", Icons.Filled.Analytics)
    data object Focus : Screen("focus", "Focus", Icons.Filled.Timer)

    companion object {
        val bottomNavItems = listOf(Home, Tasks, Schedule, Progress, Focus)
    }
}
