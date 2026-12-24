package com.jarvis.topper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.jarvis.topper.ui.theme.JarvisCardBg
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisPurple

/**
 * Reusable dark cyberpunk card with a subtle Cyan-to-Purple gradient border
 * and optional cyan-tinted holographic glow shadow.
 */
@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    showGlow: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            JarvisCyan.copy(alpha = 0.5f),
            JarvisPurple.copy(alpha = 0.5f)
        )
    )

    val glowModifier = if (showGlow) {
        Modifier.shadow(
            elevation = 8.dp,
            shape = shape,
            clip = false,
            ambientColor = JarvisCyan.copy(alpha = 0.35f),
            spotColor = JarvisCyan.copy(alpha = 0.35f)
        )
    } else {
        Modifier
    }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            role = Role.Button,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .then(glowModifier)
            .clip(shape)
            .background(color = JarvisCardBg, shape = shape)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickModifier)
            .padding(16.dp),
        content = content
    )
}
