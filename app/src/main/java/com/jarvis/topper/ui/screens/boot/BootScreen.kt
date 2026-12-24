package com.jarvis.topper.ui.screens.boot

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.jarvis.topper.ui.components.GradientButton
import com.jarvis.topper.ui.navigation.Screen
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisDarkBg
import com.jarvis.topper.ui.theme.JarvisPurple
import com.jarvis.topper.ui.theme.JarvisTextSecondary
import kotlinx.coroutines.delay

private const val BOOT_TITLE = "J.A.R.V.I.S"
private const val TYPEWRITER_DELAY_MS = 200L
private const val ACTIONS_REVEAL_DELAY_MS = 3500L

/**
 * Cinematic Boot Sequence screen for JARVIS: Project Topper 2.0.
 * Built strictly with pure Jetpack Compose Canvas & animation APIs.
 */
@Composable
fun BootScreen(
    navController: NavController
) {
    val haptic = LocalHapticFeedback.current

    var visibleCharCount by remember { mutableIntStateOf(0) }
    var showSubtitle by remember { mutableStateOf(false) }
    var showActions by remember { mutableStateOf(false) }

    // Typewriter sequence (200ms per letter), followed by subtitle fade-in
    LaunchedEffect(Unit) {
        for (i in 1..BOOT_TITLE.length) {
            delay(TYPEWRITER_DELAY_MS)
            visibleCharCount = i
        }
        showSubtitle = true
    }

    // Reveal primary action and skip button after 3.5 seconds total
    LaunchedEffect(Unit) {
        delay(ACTIONS_REVEAL_DELAY_MS)
        showActions = true
    }

    val subtitleAlpha by animateFloatAsState(
        targetValue = if (showSubtitle) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "boot_subtitle_alpha"
    )

    val navigateToWelcome: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        navController.navigate(Screen.Welcome.route) {
            popUpTo(Screen.Boot.route) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDarkBg)
            .padding(horizontal = 24.dp, vertical = 48.dp)
    ) {
        // Center reactor orb & typewriter title
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            JarvisReactorOrb(
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = BOOT_TITLE.take(visibleCharCount),
                color = JarvisCyan,
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                letterSpacing = 4.sp,
                modifier = Modifier.height(44.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "PROJECT TOPPER 2.0",
                color = JarvisPurple,
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                letterSpacing = 3.sp,
                modifier = Modifier.alpha(subtitleAlpha)
            )
        }

        // Bottom CTA & Skip buttons fading in after 3.5s
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .height(112.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedVisibility(
                visible = showActions,
                enter = fadeIn(animationSpec = tween(durationMillis = 500))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GradientButton(
                        text = "ENTER ACADEMY",
                        onClick = navigateToWelcome
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = navigateToWelcome) {
                        Text(
                            text = "Skip",
                            color = JarvisTextSecondary,
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JarvisReactorOrb(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "jarvis_reactor_transition")

    // Outer Cyan ring: infinite clockwise rotation (4s)
    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_ring_rotation"
    )

    // Middle Purple ring: infinite counter-clockwise rotation (3s)
    val middleRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "middle_ring_rotation"
    )

    // Inner Cyan core: pulsing scale 0.8f to 1.2f (2s)
    val coreScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "inner_core_scale"
    )

    Canvas(
        modifier = modifier.semantics {
            contentDescription = "JARVIS reactor orb animation"
        }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2f

        // Ambient radial backdrop glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    JarvisCyan.copy(alpha = 0.24f),
                    JarvisPurple.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = center,
                radius = maxRadius
            ),
            radius = maxRadius,
            center = center
        )

        // Outer Cyan rotating ring (4s)
        val outerRadius = maxRadius * 0.9f
        val outerStroke = 3.dp.toPx()
        val outerTopLeft = Offset(center.x - outerRadius, center.y - outerRadius)
        val outerSize = Size(outerRadius * 2f, outerRadius * 2f)
        rotate(degrees = outerRotation, pivot = center) {
            drawCircle(
                color = JarvisCyan.copy(alpha = 0.18f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawArc(
                color = JarvisCyan,
                startAngle = 0f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = outerTopLeft,
                size = outerSize,
                style = Stroke(width = outerStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = JarvisCyan,
                startAngle = 128f,
                sweepAngle = 68f,
                useCenter = false,
                topLeft = outerTopLeft,
                size = outerSize,
                style = Stroke(width = outerStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = JarvisCyan,
                startAngle = 240f,
                sweepAngle = 92f,
                useCenter = false,
                topLeft = outerTopLeft,
                size = outerSize,
                style = Stroke(width = outerStroke, cap = StrokeCap.Round)
            )
        }

        // Middle Purple counter-rotating ring (3s)
        val middleRadius = maxRadius * 0.66f
        val middleStroke = 2.5.dp.toPx()
        val middleTopLeft = Offset(center.x - middleRadius, center.y - middleRadius)
        val middleSize = Size(middleRadius * 2f, middleRadius * 2f)
        rotate(degrees = middleRotation, pivot = center) {
            drawCircle(
                color = JarvisPurple.copy(alpha = 0.18f),
                radius = middleRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawArc(
                color = JarvisPurple,
                startAngle = 18f,
                sweepAngle = 96f,
                useCenter = false,
                topLeft = middleTopLeft,
                size = middleSize,
                style = Stroke(width = middleStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = JarvisPurple,
                startAngle = 198f,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = middleTopLeft,
                size = middleSize,
                style = Stroke(width = middleStroke, cap = StrokeCap.Round)
            )
        }

        // Inner Cyan filled pulsing core (0.8x to 1.2x over 2s)
        val baseCoreRadius = maxRadius * 0.28f
        drawCircle(
            color = JarvisCyan.copy(alpha = 0.28f),
            radius = baseCoreRadius * coreScale * 1.35f,
            center = center
        )
        drawCircle(
            color = JarvisCyan,
            radius = baseCoreRadius * coreScale,
            center = center
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.78f),
            radius = baseCoreRadius * coreScale * 0.42f,
            center = center
        )
    }
}
