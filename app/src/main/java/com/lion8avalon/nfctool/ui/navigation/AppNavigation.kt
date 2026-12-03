package com.lion8avalon.nfctool.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lion8avalon.nfctool.MainViewModel
import com.lion8avalon.nfctool.ui.components.NfcStatusBanner
import com.lion8avalon.nfctool.ui.screens.DatabaseScreen
import com.lion8avalon.nfctool.ui.screens.HomeScreen
import com.lion8avalon.nfctool.ui.screens.LogScreen
import com.lion8avalon.nfctool.ui.screens.ToolsScreen

sealed class Destination(val route: String, val label: String, val icon: ImageVector) {
    object Home : Destination("home", "Головна", Icons.Filled.Home)
    object Tools : Destination("tools", "Інструменти", Icons.Filled.Build)
    object Database : Destination("database", "База", Icons.Filled.Storage)
    object Log : Destination("log", "Лог", Icons.Filled.History)
}

private val tabs = listOf(Destination.Home, Destination.Tools, Destination.Database, Destination.Log)

@Composable
fun AppNavigation(
    viewModel: MainViewModel,
    onRead: () -> Unit,
    onWrite: () -> Unit,
    onCancel: () -> Unit
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val scans by viewModel.scans.collectAsState(initial = emptyList())
    val log by viewModel.log.collectAsState(initial = emptyList())
    val nfcStatus by viewModel.nfcStatus.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                tabs.forEach { destination ->
                    NavigationBarItem(
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            NfcStatusBanner(status = nfcStatus)
            NavHost(
                navController = navController,
                startDestination = Destination.Home.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(Destination.Home.route) {
                    HomeScreen(
                        state = uiState.copy(totalInDb = scans.size),
                        onRead = onRead,
                        onWrite = onWrite,
                        onCancel = onCancel,
                        onToggleRepeat = { viewModel.toggleRepeat(it) }
                    )
                }
                composable(Destination.Tools.route) { ToolsScreen(viewModel = viewModel) }
                composable(Destination.Database.route) { DatabaseScreen(records = scans) }
                composable(Destination.Log.route) { LogScreen(entries = log) }
            }
        }
    }
}
