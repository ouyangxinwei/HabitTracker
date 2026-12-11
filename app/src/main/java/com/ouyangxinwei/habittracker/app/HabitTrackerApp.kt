package com.ouyangxinwei.habittracker.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.navigate
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ouyangxinwei.habittracker.HabitTrackerApplication
import com.ouyangxinwei.habittracker.feature.settings.SettingsScreen
import com.ouyangxinwei.habittracker.feature.today.CalendarScreen
import com.ouyangxinwei.habittracker.feature.today.HabitListScreen
import com.ouyangxinwei.habittracker.feature.today.HabitListViewModel
import com.ouyangxinwei.habittracker.feature.today.HistoryScreen
import com.ouyangxinwei.habittracker.feature.today.StatisticsScreen

private data class Destination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val destinations = listOf(
    Destination("today", "今日", Icons.Default.Home),
    Destination("habits", "习惯", Icons.Default.CheckCircle),
    Destination("calendar", "日历", Icons.Default.CalendarMonth),
    Destination("statistics", "统计", Icons.Default.Insights),
    Destination("settings", "设置", Icons.Default.Settings)
)

@Composable
fun HabitTrackerApp() {
    val navController = rememberNavController()
    val currentEntry = navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry.value?.destination?.route
    val application = LocalContext.current.applicationContext as HabitTrackerApplication
    val viewModel: HabitListViewModel = viewModel(
        factory = HabitListViewModel.factory(
            application.container.habitRepository,
            application.container.dateProvider,
            application.container.reminderScheduler
        )
    )
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshDateState()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        viewModel.refreshDateState()
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        bottomBar = {
            if (currentRoute != "history") {
                NavigationBar {
                    destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "today",
            modifier = Modifier.padding(padding)
        ) {
            composable("today") { HabitListScreen(viewModel, "今日") }
            composable("habits") { HabitListScreen(viewModel, "习惯") }
            composable("calendar") { CalendarScreen(viewModel) { navController.navigate("history") } }
            composable("history") { HistoryScreen(viewModel, onBack = { navController.popBackStack() }) }
            composable("statistics") { StatisticsScreen(viewModel) }
            composable("settings") { SettingsScreen() }
        }
    }
}
