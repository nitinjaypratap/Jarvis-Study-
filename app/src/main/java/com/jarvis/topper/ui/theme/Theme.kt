package com.jarvis.topper.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val JarvisDarkColorScheme = darkColorScheme(
    primary = JarvisCyan,
    onPrimary = JarvisDarkBg,
    primaryContainer = JarvisGlowCyan,
    onPrimaryContainer = JarvisCyan,
    secondary = JarvisPurple,
    onSecondary = JarvisDarkBg,
    secondaryContainer = JarvisGlowPurple,
    onSecondaryContainer = JarvisPurple,
    tertiary = JarvisGreen,
    onTertiary = JarvisDarkBg,
    background = JarvisDarkBg,
    onBackground = JarvisTextPrimary,
    surface = JarvisCardBg,
    onSurface = JarvisTextPrimary,
    surfaceVariant = JarvisSurfaceLight,
    onSurfaceVariant = JarvisTextSecondary,
    surfaceContainerLowest = JarvisDarkBg,
    surfaceContainerLow = JarvisCardBg,
    surfaceContainer = JarvisCardBg,
    surfaceContainerHigh = JarvisSurfaceLight,
    surfaceContainerHighest = JarvisSurfaceLight,
    error = JarvisRed,
    onError = JarvisTextPrimary,
    outline = JarvisGlowCyan,
    outlineVariant = JarvisGlowPurple
)

/**
 * JARVIS dark-only Material 3 theme for Phase 1.
 * Light mode is intentionally excluded.
 */
@Composable
fun JarvisTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = JarvisDarkColorScheme,
        typography = JarvisTypography,
        content = content
    )
}
