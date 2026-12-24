package com.jarvis.topper.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisPurple

/**
 * Animated radial orb representing JARVIS AI.
 * Pulses continuously between 1.0x and 1.1x scale; accelerates when [isActive] is true.
 */
@Composable
fun JarvisOrb(
    size: Dp = 80.dp,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    val pulseDurationMs = if (isActive) 1000 else 2000
    val infiniteTransition = rememberInfiniteTransition(label = "jarvis_orb_transition")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = pulseDurationMs,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jarvis_orb_scale"
    )

    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = if (isActive) 0.65f else 0.35f,
        targetValue = if (isActive) 1.0f else 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = pulseDurationMs,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jarvis_orb_ring_alpha"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .scale(scale)
            .semantics {
                contentDescription = if (isActive) "JARVIS orb active" else "JARVIS orb idle"
            }
    ) {
        val canvasRadius = this.size.minDimension / 2f
        val centerOffset = Offset(x = this.size.width / 2f, y = this.size.height / 2f)

        // Radial glow from Cyan center fading to transparent edge
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    JarvisCyan.copy(alpha = if (isActive) 0.95f else 0.8f),
                    JarvisPurple.copy(alpha = 0.25f),
                    Color.Transparent
                ),
                center = centerOffset,
                radius = canvasRadius
            ),
            radius = canvasRadius,
            center = centerOffset
        )

        // Inner holographic glow ring
        val innerRingRadius = canvasRadius * 0.62f
        val ringStrokeWidth = (this.size.minDimension * 0.03f).coerceAtLeast(1.5.dp.toPx())
        drawCircle(
            color = JarvisCyan.copy(alpha = ringAlpha),
            radius = innerRingRadius,
            center = centerOffset,
            style = Stroke(width = ringStrokeWidth)
        )

        // Crisp core orb highlight
        drawCircle(
            color = Color.White.copy(alpha = if (isActive) 0.85f else 0.65f),
            radius = canvasRadius * 0.22f,
            center = centerOffset
        )
    }
}
