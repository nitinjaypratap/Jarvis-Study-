package com.jarvis.topper.ui.screens.dashboard

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jarvis.topper.ui.components.GlowCard
import com.jarvis.topper.ui.components.GradientButton
import com.jarvis.topper.ui.navigation.Screen
import com.jarvis.topper.ui.theme.JarvisCardBg
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisDarkBg
import com.jarvis.topper.ui.theme.JarvisGreen
import com.jarvis.topper.ui.theme.JarvisOrange
import com.jarvis.topper.ui.theme.JarvisPurple
import com.jarvis.topper.ui.theme.JarvisSurfaceLight
import com.jarvis.topper.ui.theme.JarvisTextPrimary
import com.jarvis.topper.ui.theme.JarvisTextSecondary

private data class QuickActionItem(
    val icon: String,
    val title: String,
    val subtitle: String,
    val destinationRoute: String
)

private val quickActions = listOf(
    QuickActionItem("🤖", "Ask JARVIS", "Got a doubt?", Screen.JarvisChat.route),
    QuickActionItem("🧠", "Memory Lab", "Revise now", Screen.Universe.route),
    QuickActionItem("⚔️", "Battle Arena", "Test yourself", Screen.Missions.route),
    QuickActionItem("🎯", "Focus Mode", "Deep study", Screen.Missions.route)
)

/**
 * Main Dashboard (Command Center) — Home tab of the 5-tab bottom navigation bar.
 */
@Composable
fun DashboardScreen(
    onNavigateToRoute: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val haptic = LocalHapticFeedback.current

    // Refresh profile whenever returning to Command Center
    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    val avatarColor = remember(uiState.avatarColorHex) {
        parseHexColorSafely(uiState.avatarColorHex, JarvisCyan)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDarkBg)
    ) {
        // STICKY TOP HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(JarvisDarkBg.copy(alpha = 0.96f))
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Hero avatar circle (40dp)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(avatarColor.copy(alpha = 0.22f))
                        .border(width = 1.5.dp, color = avatarColor, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "C",
                        color = avatarColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${uiState.greeting}, ${uiState.displayName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = JarvisTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Rank: ${uiState.currentRank} | Level ${uiState.currentLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = JarvisTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // XP Progress label + gradient bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "XP Progress",
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisTextSecondary
                )
                Text(
                    text = "${uiState.xpIntoLevel}/${uiState.xpForNextLevel} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisCyan
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Custom gradient LinearProgressIndicator matching Brush Cyan -> Purple
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(JarvisSurfaceLight)
            ) {
                if (uiState.xpProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(uiState.xpProgress)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(JarvisCyan, JarvisPurple)
                                )
                            )
                    )
                }
            }
        }

        // Subtle divider separating sticky header from scrollable body
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(JarvisSurfaceLight.copy(alpha = 0.7f))
        )

        // SCROLLABLE CONTENT
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // TODAY'S MAIN MISSION CARD
            GlowCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "🎯 TODAY'S MAIN MISSION",
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                val mission = uiState.todayMission
                if (mission == null) {
                    Text(
                        text = "No missions today. Create one!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = JarvisTextSecondary
                    )
                } else {
                    Text(
                        text = mission.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = JarvisTextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Subject chip + difficulty + metadata row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(JarvisCyan.copy(alpha = 0.16f))
                                .border(
                                    width = 1.dp,
                                    color = JarvisCyan.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = mission.subject,
                                style = MaterialTheme.typography.labelSmall,
                                color = JarvisCyan
                            )
                        }

                        Text(
                            text = mission.difficultyLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = JarvisOrange
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = mission.durationLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = JarvisTextSecondary
                        )
                        Text(
                            text = "+${mission.xpReward} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = JarvisGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    GradientButton(
                        text = "START MISSION",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNavigateToRoute(Screen.Missions.route)
                        }
                    )
                }
            }

            // QUICK ACTIONS (2x2 Grid)
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                color = JarvisTextPrimary
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        item = quickActions[0],
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNavigateToRoute(quickActions[0].destinationRoute)
                        }
                    )
                    QuickActionCard(
                        item = quickActions[1],
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNavigateToRoute(quickActions[1].destinationRoute)
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        item = quickActions[2],
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNavigateToRoute(quickActions[2].destinationRoute)
                        }
                    )
                    QuickActionCard(
                        item = quickActions[3],
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNavigateToRoute(quickActions[3].destinationRoute)
                        }
                    )
                }
            }

            // WEEKLY PROGRESS CARD
            GlowCard(
                modifier = Modifier.fillMaxWidth(),
                showGlow = false
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📊 THIS WEEK",
                        style = MaterialTheme.typography.labelSmall,
                        color = JarvisCyan,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${uiState.activeDaysCount}/7 days active",
                        style = MaterialTheme.typography.labelSmall,
                        color = JarvisTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    uiState.weekDays.forEach { day ->
                        val circleColor = when (day.status) {
                            DayActivityStatus.COMPLETED -> JarvisGreen
                            DayActivityStatus.TODAY -> JarvisCyan
                            DayActivityStatus.PENDING -> JarvisSurfaceLight
                        }
                        val labelColor = when (day.status) {
                            DayActivityStatus.TODAY -> JarvisCyan
                            DayActivityStatus.COMPLETED -> JarvisTextPrimary
                            DayActivityStatus.PENDING -> JarvisTextSecondary
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(circleColor)
                                    .then(
                                        if (day.status == DayActivityStatus.TODAY) {
                                            Modifier.border(
                                                width = 2.dp,
                                                color = Color.White.copy(alpha = 0.85f),
                                                shape = CircleShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = day.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = labelColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // UPCOMING EXAM CARD (only shown when student has an exam date set)
            uiState.upcomingExam?.let { exam ->
                val alertShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = alertShape,
                            clip = false,
                            ambientColor = JarvisOrange.copy(alpha = 0.35f),
                            spotColor = JarvisOrange.copy(alpha = 0.35f)
                        )
                        .clip(alertShape)
                        .background(color = JarvisCardBg, shape = alertShape)
                        .border(
                            width = 1.dp,
                            color = JarvisOrange.copy(alpha = 0.7f),
                            shape = alertShape
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = "⚠️ EXAM ALERT",
                        style = MaterialTheme.typography.labelSmall,
                        color = JarvisOrange,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${exam.title} — ${exam.daysRemainingText}",
                        style = MaterialTheme.typography.titleLarge,
                        color = JarvisTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Syllabus: ${exam.syllabusPercent}% complete",
                        style = MaterialTheme.typography.bodyMedium,
                        color = JarvisTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun QuickActionCard(
    item: QuickActionItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlowCard(
        modifier = modifier,
        showGlow = false,
        onClick = onClick
    ) {
        Text(
            text = item.icon,
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleLarge,
            fontSize = 15.sp,
            color = JarvisTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = JarvisTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun parseHexColorSafely(hex: String, fallback: Color): Color {
    return try {
        Color(AndroidColor.parseColor(hex))
    } catch (_: IllegalArgumentException) {
        fallback
    }
}
