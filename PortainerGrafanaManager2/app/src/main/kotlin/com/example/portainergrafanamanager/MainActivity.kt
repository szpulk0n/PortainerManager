package com.example.portainergrafanamanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.portainergrafanamanager.data.repository.SettingsRepository
import com.example.portainergrafanamanager.ui.containers.ContainersScreen
import com.example.portainergrafanamanager.ui.containers.ContainersViewModel
import com.example.portainergrafanamanager.ui.logs.LogsScreen
import com.example.portainergrafanamanager.ui.logs.LogsViewModel
import com.example.portainergrafanamanager.ui.settings.SettingsScreen
import com.example.portainergrafanamanager.ui.settings.SettingsViewModel
import com.example.portainergrafanamanager.ui.theme.PortainerManagerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PortainerManagerTheme {
                MainScreen(settingsRepository)
            }
        }
    }
}

@Composable
fun MainScreen(settingsRepository: SettingsRepository) {
    val navController = rememberNavController()
    val portainerUrl by settingsRepository.portainerUrl.collectAsState(initial = "")

    val items = listOf(
        Screen.Containers,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (portainerUrl.isBlank()) Screen.Settings.route else Screen.Containers.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Containers.route) {
                val viewModel: ContainersViewModel = hiltViewModel()
                ContainersScreen(
                    viewModel = viewModel,
                    onShowLogs = { containerId ->
                        navController.navigate("logs/$containerId")
                    }
                )
            }
            composable("logs/{containerId}") { backStackEntry ->
                val containerId = backStackEntry.arguments?.getString("containerId") ?: ""
                val viewModel: LogsViewModel = hiltViewModel()
                LogsScreen(
                    containerId = containerId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                val viewModel: SettingsViewModel = hiltViewModel()
                SettingsScreen(viewModel, onSaved = {
                    navController.navigate(Screen.Containers.route) {
                        popUpTo(Screen.Settings.route) { inclusive = true }
                    }
                })
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Containers : Screen("containers", "Kontenery", Icons.AutoMirrored.Filled.List)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}