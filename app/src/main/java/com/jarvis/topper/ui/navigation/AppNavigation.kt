package com.jarvis.topper.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jarvis.topper.ui.screens.boot.BootScreen
import com.jarvis.topper.ui.screens.privacy.PrivacyScreen
import com.jarvis.topper.ui.screens.registration.RegistrationScreen
import com.jarvis.topper.ui.screens.settings.SettingsScreen
import com.jarvis.topper.ui.screens.welcome.WelcomeScreen
import com.jarvis.topper.ui.theme.JarvisDarkBg

/**
 * Root navigation graph starting at [Screen.Boot].
 * Hosts onboarding routes, the tabbed [MainScreen], and full-screen utility destinations.
 */
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Boot.route,
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDarkBg)
    ) {
        composable(Screen.Boot.route) {
            BootScreen(navController = navController)
        }

        composable(Screen.Welcome.route) {
            WelcomeScreen(navController = navController)
        }

        composable(Screen.Registration.route) {
            RegistrationScreen(navController = navController)
        }

        // Main shell containing the 5-tab bottom navigation bar and nested NavHost
        composable(Screen.Home.route) {
            MainScreen(rootNavController = navController)
        }

        composable(Screen.Missions.route) {
            MainScreen(
                rootNavController = navController,
                initialTabRoute = Screen.Missions.route
            )
        }

        composable(Screen.Universe.route) {
            MainScreen(
                rootNavController = navController,
                initialTabRoute = Screen.Universe.route
            )
        }

        composable(Screen.JarvisChat.route) {
            MainScreen(
                rootNavController = navController,
                initialTabRoute = Screen.JarvisChat.route
            )
        }

        composable(Screen.HeroProfile.route) {
            MainScreen(
                rootNavController = navController,
                initialTabRoute = Screen.HeroProfile.route
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }

        composable(Screen.Privacy.route) {
            PrivacyScreen(navController = navController)
        }
    }
}
