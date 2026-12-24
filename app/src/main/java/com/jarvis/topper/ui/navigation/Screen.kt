package com.jarvis.topper.ui.navigation

/**
 * Type-safe route definitions for JARVIS: Project Topper 2.0.
 */
sealed class Screen(val route: String) {
    // Onboarding & Startup
    data object Boot : Screen("boot")
    data object Welcome : Screen("welcome")
    data object Registration : Screen("registration")

    // Main 5-Tab Destinations
    data object Home : Screen("home")
    data object Missions : Screen("missions")
    data object Universe : Screen("universe")
    data object JarvisChat : Screen("jarvis_chat")
    data object HeroProfile : Screen("hero_profile")

    // Utility & Safety Destinations
    data object Settings : Screen("settings")
    data object Privacy : Screen("privacy")

    companion object {
        val routesWithoutBottomBar = setOf(
            Boot.route,
            Welcome.route,
            Registration.route,
            Settings.route,
            Privacy.route
        )
    }
}
