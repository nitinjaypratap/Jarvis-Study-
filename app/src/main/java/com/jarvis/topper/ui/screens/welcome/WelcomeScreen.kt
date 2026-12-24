package com.jarvis.topper.ui.screens.welcome

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.jarvis.topper.ui.components.GlowCard
import com.jarvis.topper.ui.components.GradientButton
import com.jarvis.topper.ui.components.JarvisOrb
import com.jarvis.topper.ui.navigation.Screen
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisDarkBg
import com.jarvis.topper.ui.theme.JarvisPurple
import com.jarvis.topper.ui.theme.JarvisTextPrimary
import com.jarvis.topper.ui.theme.JarvisTextSecondary
import kotlinx.coroutines.delay

private data class WelcomeFeature(
    val icon: String,
    val title: String,
    val subtitle: String
)

private val welcomeFeatures = listOf(
    WelcomeFeature(icon = "🧠", title = "AI Teacher", subtitle = "Learn anything"),
    WelcomeFeature(icon = "⚔️", title = "Battle Mode", subtitle = "Test your skills"),
    WelcomeFeature(icon = "🏆", title = "Hero Journey", subtitle = "Level up daily")
)

private const val STAGGER_STEP_MS = 300L

/**
 * Welcome to Phoenix Academy onboarding screen with staggered fade-in animations.
 */
@Composable
fun WelcomeScreen(
    navController: NavController
) {
    val haptic = LocalHapticFeedback.current
    var visibleStage by remember { mutableIntStateOf(0) }

    // Staggered fade-in sequence: 300ms per stage
    LaunchedEffect(Unit) {
        for (stage in 1..4) {
            delay(STAGGER_STEP_MS)
            visibleStage = stage
        }
    }

    val topAlpha by animateFloatAsState(
        targetValue = if (visibleStage >= 1) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "welcome_top_alpha"
    )
    val messageAlpha by animateFloatAsState(
        targetValue = if (visibleStage >= 2) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "welcome_message_alpha"
    )
    val featuresAlpha by animateFloatAsState(
        targetValue = if (visibleStage >= 3) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "welcome_features_alpha"
    )
    val buttonAlpha by animateFloatAsState(
        targetValue = if (visibleStage >= 4) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "welcome_button_alpha"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        JarvisPurple.copy(alpha = 0.16f),
                        Color(0xFF131126),
                        JarvisDarkBg
                    ),
                    center = Offset(x = 540f, y = 420f),
                    radius = 900f
                )
            )
    ) {
        val topSectionHeight = (maxHeight * 0.4f).coerceAtLeast(220.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top section (40% of screen): JarvisOrb + Title
            Column(
                modifier = Modifier
                    .height(topSectionHeight)
                    .fillMaxWidth()
                    .alpha(topAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                JarvisOrb(
                    size = 120.dp,
                    isActive = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Welcome to",
                    color = JarvisTextSecondary,
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "PHOENIX ACADEMY",
                    color = JarvisCyan,
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Middle section: Commander welcome GlowCard
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(messageAlpha),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Every legend begins somewhere, Commander.\n" +
                            "Your journey to academic mastery starts today.\n" +
                            "JARVIS will be your mentor, your strategist,\n" +
                            "and your companion.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = JarvisTextPrimary,
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Bottom section: 3 feature preview GlowCards (100dp width each)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(featuresAlpha),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top
            ) {
                welcomeFeatures.forEach { feature ->
                    GlowCard(
                        modifier = Modifier.width(100.dp),
                        showGlow = false
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = feature.icon,
                                fontSize = 22.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = feature.title,
                                color = JarvisTextPrimary,
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = feature.subtitle,
                                color = JarvisTextSecondary,
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Primary CTA at bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(buttonAlpha)
                    .padding(bottom = 12.dp)
            ) {
                GradientButton(
                    text = "BEGIN YOUR JOURNEY",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.Registration.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
