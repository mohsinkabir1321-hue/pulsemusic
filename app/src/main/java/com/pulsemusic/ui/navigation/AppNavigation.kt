package com.pulsemusic.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pulsemusic.ui.components.MiniPlayer
import com.pulsemusic.ui.home.HomeScreen
import com.pulsemusic.ui.library.LibraryScreen
import com.pulsemusic.ui.player.NowPlayingScreen
import com.pulsemusic.ui.player.PlayerViewModel
import com.pulsemusic.ui.search.SearchScreen
import com.pulsemusic.ui.settings.SettingsScreen

sealed class Route(val route: String, val label: String = "", val icon: ImageVector? = null) {
    data object Home : Route("home", "Home", Icons.Rounded.Home)
    data object Search : Route("search", "Search", Icons.Rounded.Search)
    data object Library : Route("library", "Library", Icons.Rounded.LibraryMusic)
    data object NowPlaying : Route("now_playing")
    data object Settings : Route("settings")
}

private val bottomNavItems = listOf(Route.Home, Route.Search, Route.Library)

@Composable
fun PulseMusicAppRoot(playerViewModel: PlayerViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val playbackState by playerViewModel.playerController.uiState.collectAsStateWithLifecycle()

    val showChrome = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showChrome) {
                Column {
                    MiniPlayer(
                        state = playbackState,
                        onTogglePlayPause = { playerViewModel.playerController.togglePlayPause() },
                        onSkipNext = { playerViewModel.playerController.skipNext() },
                        onClick = { navController.navigate(Route.NowPlaying.route) }
                    )
                    NavigationBar {
                        bottomNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { item.icon?.let { Icon(it, contentDescription = item.label) } },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(navController = navController, startDestination = Route.Home.route) {
                composable(Route.Home.route) {
                    HomeScreen(onOpenSettings = { navController.navigate(Route.Settings.route) })
                }
                composable(Route.Search.route) {
                    SearchScreen()
                }
                composable(Route.Library.route) {
                    LibraryScreen()
                }
                composable(Route.NowPlaying.route) {
                    NowPlayingScreen(onBack = { navController.popBackStack() })
                }
                composable(Route.Settings.route) {
                    SettingsScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
