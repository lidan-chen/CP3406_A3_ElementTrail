package com.example.elementtrail.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.elementtrail.data.Totals
import com.example.elementtrail.model.Mode

private enum class Page(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    PRACTICE("Practice", Icons.Default.PlayArrow),
    PROGRESS("Progress", Icons.Default.Star),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun TrailApp(model: TrailViewModel) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(primary = Color(0xFF8DD6B5), primaryContainer = Color(0xFF084C3E),
            onPrimaryContainer = Color(0xFFCCF8E0))
    } else {
        lightColorScheme(primary = Color(0xFF075947), onPrimary = Color.White,
            primaryContainer = Color(0xFFD0F5DD), onPrimaryContainer = Color(0xFF07372B),
            background = Color(0xFFF7F9F4), surface = Color(0xFFF7F9F4))
    }
    MaterialTheme(colorScheme = colors) {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val route = entry?.destination?.route ?: Page.HOME.name
        fun go(page: Page) {
            if (page.name == route) return
            nav.navigate(page.name) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
        Surface(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                val wide = maxWidth >= 700.dp
                Row(Modifier.fillMaxSize()) {
                    if (wide) {
                        NavigationRail {
                            Page.entries.forEach { page ->
                                NavigationRailItem(
                                    selected = page.name == route, onClick = { go(page) },
                                    icon = { Icon(page.icon, null) }, label = { Text(page.title) }
                                )
                            }
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        NavHost(nav, Page.HOME.name, Modifier.weight(1f).fillMaxWidth()) {
                            composable(Page.HOME.name) {
                                val count by model.deckSize.collectAsStateWithLifecycle(10)
                                val busy by model.isUpdating.collectAsStateWithLifecycle()
                                val message by model.message.collectAsStateWithLifecycle()
                                HomeScreen(count, busy, message, { go(Page.PRACTICE) }, model::refresh)
                            }
                            composable(Page.PRACTICE.name) {
                                val turn by model.turn.collectAsStateWithLifecycle(null)
                                LaunchedEffect(Unit) { model.openPractice() }
                                PracticeScreen(turn, model::answer, model::next)
                            }
                            composable(Page.PROGRESS.name) {
                                val totals by model.totals.collectAsStateWithLifecycle(Totals(0, 0))
                                val review by model.review.collectAsStateWithLifecycle(emptyList())
                                ProgressScreen(totals, review)
                            }
                            composable(Page.SETTINGS.name) {
                                val mode by model.mode.collectAsStateWithLifecycle(Mode.SYMBOL)
                                SettingsScreen(mode, model::setMode, model::clearHistory)
                            }
                        }
                        if (!wide) {
                            NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                                Page.entries.forEach { page ->
                                    NavigationBarItem(
                                        selected = page.name == route, onClick = { go(page) },
                                        icon = { Icon(page.icon, null) }, label = { Text(page.title) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
