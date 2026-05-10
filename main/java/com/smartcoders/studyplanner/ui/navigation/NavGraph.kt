package com.smartcoders.studyplanner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.smartcoders.studyplanner.data.repository.StudyRepository
import com.smartcoders.studyplanner.ui.screens.FocusScreen
import com.smartcoders.studyplanner.ui.screens.HomeScreen
import com.smartcoders.studyplanner.ui.screens.ProgressScreen
import com.smartcoders.studyplanner.ui.screens.ScheduleScreen
import com.smartcoders.studyplanner.ui.screens.TaskScreen
import com.smartcoders.studyplanner.ui.viewmodels.ProgressViewModel
import com.smartcoders.studyplanner.ui.viewmodels.ScheduleViewModel
import com.smartcoders.studyplanner.ui.viewmodels.TaskViewModel
import com.smartcoders.studyplanner.ui.viewmodels.TimerViewModel
import com.smartcoders.studyplanner.ui.viewmodels.ViewModelFactory

@Composable
fun NavGraph(
    navController: NavHostController,
    repository: StudyRepository,
    modifier: Modifier = Modifier
) {
    val factory = ViewModelFactory(repository)
    val taskViewModel: TaskViewModel = viewModel(factory = factory)
    val scheduleViewModel: ScheduleViewModel = viewModel(factory = factory)
    val progressViewModel: ProgressViewModel = viewModel(factory = factory)
    val timerViewModel: TimerViewModel = viewModel(factory = factory)

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                taskViewModel = taskViewModel,
                onNavigateToTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateToSchedule = { navController.navigate(Screen.Schedule.route) }
            )
        }
        composable(Screen.Tasks.route) {
            TaskScreen(taskViewModel = taskViewModel)
        }
        composable(Screen.Schedule.route) {
            ScheduleScreen(
                scheduleViewModel = scheduleViewModel,
                taskViewModel = taskViewModel
            )
        }
        composable(Screen.Progress.route) {
            ProgressScreen(progressViewModel = progressViewModel)
        }
        composable(Screen.Focus.route) {
            FocusScreen(
                timerViewModel = timerViewModel,
                taskViewModel = taskViewModel
            )
        }
    }
}
