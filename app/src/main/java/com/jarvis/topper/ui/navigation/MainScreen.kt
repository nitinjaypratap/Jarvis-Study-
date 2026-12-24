package com.jarvis.topper.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jarvis.topper.ui.components.GlowCard
import com.jarvis.topper.ui.components.JarvisOrb
import com.jarvis.topper.ui.screens.dashboard.DashboardScreen
import com.jarvis.topper.ui.screens.hero.HeroProfileScreen
import com.jarvis.topper.ui.theme.JarvisCardBg
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisDarkBg
import com.jarvis.topper.ui.theme.JarvisGlowCyan
import com.jarvis.topper.ui.theme.JarvisTextSecondary

private data class BottomNavTab(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavTabs = listOf(
    BottomNavTab(Screen.Home, "Home", Icons.Rounded.Home),
    // TrackChanges is the Material Icons rounded target/bullseye glyph
    BottomNavTab(Screen.Missions, "Missions", Icons.Rounded.TrackChanges),
    BottomNavTab(Screen.Universe, "Universe", Icons.Rounded.Explore),
    BottomNavTab(Screen.JarvisChat, "JARVIS", Icons.Rounded.SmartToy),
    BottomNavTab(Screen.HeroProfile, "Hero", Icons.Rounded.Person)
)

/**
 * Primary app scaffold with a 5-tab bottom navigation bar and nested NavHost.
 * Automatically hides the bottom bar on Boot, Welcome, Registration, Settings, and Privacy routes.
 */
@Composable
fun MainScreen(
    rootNavController: NavHostController,
    initialTabRoute: String = Screen.Home.route
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute == null || currentRoute !in Screen.routesWithoutBottomBar

    Scaffold(
        containerColor = JarvisDarkBg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = JarvisCardBg,
                    contentColor = JarvisCyan,
                    tonalElevation = 0.dp
                ) {
                    bottomNavTabs.forEach { tab ->
                        val isSelected = currentRoute == tab.screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (!isSelected) {
                                    tabNavController.navigate(tab.screen.route) {
                                        popUpTo(tabNavController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = if (isSelected) {
                                {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                null
                            },
                            alwaysShowLabel = false,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = JarvisCyan,
                                selectedTextColor = JarvisCyan,
                                unselectedIconColor = JarvisTextSecondary,
                                unselectedTextColor = Color.Transparent,
                                indicatorColor = JarvisGlowCyan
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = initialTabRoute,
            modifier = Modifier
                .fillMaxSize()
                .background(JarvisDarkBg)
                .padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                DashboardScreen(
                    onNavigateToRoute = { targetRoute ->
                        tabNavController.navigate(targetRoute) {
                            popUpTo(tabNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Missions.route) {
                TabPlaceholderCard(
                    title = "Mission Control",
                    subtitle = "Offline concept checks with honest feedback and recovery."
                )
            }

            composable(Screen.Universe.route) {
                TabPlaceholderCard(
                    title = "Knowledge Galaxy",
                    subtitle = "Explore subject orbits and verified mastery progress."
                )
            }

            composable(Screen.JarvisChat.route) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    JarvisOrb(size = 88.dp, isActive = true)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "JARVIS Companion",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Honest explanations — zero fake praise, zero shaming.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = JarvisTextSecondary
                    )
                }
            }

            composable(Screen.HeroProfile.route) {
                HeroProfileScreen(
                    onOpenSettings = { rootNavController.navigate(Screen.Settings.route) },
                    onOpenPrivacy = { rootNavController.navigate(Screen.Privacy.route) }
                )
            }
        }
    }
}

@Composable
private fun TabPlaceholderCard(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        GlowCard {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisTextSecondary
            )
        }
    }
}
