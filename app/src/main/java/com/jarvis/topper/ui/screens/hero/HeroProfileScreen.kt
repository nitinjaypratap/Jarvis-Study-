package com.jarvis.topper.ui.screens.hero

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jarvis.topper.ui.components.GlowCard
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisDarkBg
import com.jarvis.topper.ui.theme.JarvisGreen
import com.jarvis.topper.ui.theme.JarvisOrange
import com.jarvis.topper.ui.theme.JarvisPurple
import com.jarvis.topper.ui.theme.JarvisSurfaceLight
import com.jarvis.topper.ui.theme.JarvisTextPrimary
import com.jarvis.topper.ui.theme.JarvisTextSecondary

private val GoldBadgeColor = Color(0xFFFFD54F)

/**
 * Basic Hero Profile screen — HERO tab of the bottom navigation bar.
 */
@Composable
fun HeroProfileScreen(
    onOpenSettings: () -> Unit,
    onOpenPrivacy: () -> Unit,
    viewModel: HeroProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHeroProfile()
    }

    val avatarColor = remember(uiState.avatarColorHex) {
        parseHexColorSafely(uiState.avatarColorHex, JarvisCyan)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDarkBg)
    ) {
        val heroHeaderHeight = (maxHeight * 0.35f).coerceAtLeast(240.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // HERO DISPLAY (top 35%)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroHeaderHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .shadow(
                            elevation = 16.dp,
                            shape = CircleShape,
                            clip = false,
                            ambientColor = JarvisCyan.copy(alpha = 0.45f),
                            spotColor = JarvisCyan.copy(alpha = 0.45f)
                        )
                        .clip(CircleShape)
                        .background(avatarColor.copy(alpha = 0.24f))
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(JarvisCyan, JarvisCyan.copy(alpha = 0.45f), JarvisPurple)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.heroName.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                        color = JarvisTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = uiState.heroName,
                    style = MaterialTheme.typography.displayLarge,
                    color = JarvisCyan,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                GlowCard(
                    modifier = Modifier.wrapContentWidth(),
                    showGlow = false
                ) {
                    Text(
                        text = "🛡️ ${uiState.rankLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = JarvisTextPrimary,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Level ${uiState.level}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = JarvisTextPrimary
                )
            }

            // STATS GRID (2x3 Grid of GlowCards)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                uiState.stats.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { stat ->
                            HeroStatCard(
                                stat = stat,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // ACHIEVEMENTS SECTION
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🏆 ACHIEVEMENTS",
                    style = MaterialTheme.typography.titleLarge,
                    color = JarvisCyan,
                    letterSpacing = 0.8.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    uiState.achievements.forEach { badge ->
                        AchievementBadgeItem(badge = badge)
                    }
                }
            }

            // ACADEMIC DNA PREVIEW (GlowCard)
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                showGlow = false
            ) {
                Text(
                    text = "🧬 ACADEMIC DNA",
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.academicDna.forEach { bar ->
                        val barColor = toneToColor(bar.tone)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = bar.subject,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = JarvisTextPrimary
                                )
                                Text(
                                    text = "${bar.percent}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = barColor
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(JarvisSurfaceLight)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(bar.fraction.coerceIn(0f, 1f))
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(barColor)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Full analysis coming in Phase 3",
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisTextSecondary
                )
            }

            // SETTINGS & PRIVACY LINKS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(onClick = onOpenSettings) {
                    Text(
                        text = "⚙️ Settings",
                        color = JarvisTextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                TextButton(onClick = onOpenPrivacy) {
                    Text(
                        text = "🔒 Privacy",
                        color = JarvisTextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatCard(
    stat: HeroStatItem,
    modifier: Modifier = Modifier
) {
    val accent = toneToColor(stat.tone)
    GlowCard(
        modifier = modifier,
        showGlow = false
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stat.value,
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stat.label,
                style = MaterialTheme.typography.labelSmall,
                color = JarvisTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AchievementBadgeItem(badge: AchievementBadgeUi) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(82.dp)
    ) {
        val badgeModifier = if (badge.isUnlocked) {
            Modifier
                .size(64.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = GoldBadgeColor.copy(alpha = 0.55f),
                    spotColor = GoldBadgeColor.copy(alpha = 0.55f)
                )
                .clip(CircleShape)
                .background(GoldBadgeColor.copy(alpha = 0.2f))
                .border(width = 2.dp, color = GoldBadgeColor, shape = CircleShape)
        } else {
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(JarvisSurfaceLight.copy(alpha = 0.7f))
                .border(
                    width = 1.5.dp,
                    color = JarvisTextSecondary.copy(alpha = 0.4f),
                    shape = CircleShape
                )
        }

        Box(
            modifier = badgeModifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (badge.isUnlocked) badge.icon else "🔒",
                fontSize = 24.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = badge.title,
            style = MaterialTheme.typography.labelSmall,
            color = if (badge.isUnlocked) GoldBadgeColor else JarvisTextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 14.sp
        )
    }
}

private fun toneToColor(tone: HeroStatTone): Color {
    return when (tone) {
        HeroStatTone.CYAN -> JarvisCyan
        HeroStatTone.GREEN -> JarvisGreen
        HeroStatTone.PURPLE -> JarvisPurple
        HeroStatTone.ORANGE -> JarvisOrange
    }
}

private fun parseHexColorSafely(hex: String, fallback: Color): Color {
    return try {
        Color(AndroidColor.parseColor(hex))
    } catch (_: IllegalArgumentException) {
        fallback
    }
}
