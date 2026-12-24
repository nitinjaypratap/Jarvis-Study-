package com.jarvis.topper.ui.screens.settings

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.jarvis.topper.ui.components.GlowCard
import com.jarvis.topper.ui.components.GradientButton
import com.jarvis.topper.ui.navigation.Screen
import com.jarvis.topper.ui.theme.JarvisCardBg
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisDarkBg
import com.jarvis.topper.ui.theme.JarvisGreen
import com.jarvis.topper.ui.theme.JarvisPurple
import com.jarvis.topper.ui.theme.JarvisRed
import com.jarvis.topper.ui.theme.JarvisSurfaceLight
import com.jarvis.topper.ui.theme.JarvisTextPrimary
import com.jarvis.topper.ui.theme.JarvisTextSecondary
import kotlinx.coroutines.launch
import java.util.Locale

private val CLASS_LIST = listOf("6", "7", "8", "9", "10", "11", "12")
private val BOARD_LIST = listOf(
    "CBSE",
    "ICSE",
    "UP Board",
    "MP Board",
    "Bihar Board",
    "Maharashtra Board",
    "Other"
)
private val FOCUS_DURATIONS = listOf(15, 25, 45, 60)

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadStudent()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = JarvisDarkBg,
        unfocusedContainerColor = JarvisDarkBg,
        focusedBorderColor = JarvisCyan,
        unfocusedBorderColor = JarvisTextSecondary.copy(alpha = 0.5f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = JarvisCyan,
        unfocusedLabelColor = JarvisTextSecondary,
        cursorColor = JarvisCyan
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDarkBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top back link
        TextButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text(text = "← Back", color = JarvisTextSecondary)
        }

        // Header
        Text(
            text = "⚙️ JARVIS SETTINGS",
            style = MaterialTheme.typography.headlineLarge,
            color = JarvisCyan
        )

        // GROUP 1: Profile
        GlowCard(modifier = Modifier.fillMaxWidth(), showGlow = false) {
            SectionTitle("Profile")
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Edit Name") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.heroName,
                onValueChange = viewModel::onHeroNameChange,
                label = { Text("Edit Hero Name") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            SettingDivider()

            SettingDropdownRow(
                icon = "🎓",
                label = "Change Class",
                selectedText = "Class ${uiState.selectedClass}",
                options = CLASS_LIST.map { "Class $it" to it },
                onSelect = viewModel::onClassSelected
            )

            SettingDivider()

            SettingDropdownRow(
                icon = "🏫",
                label = "Change Board",
                selectedText = uiState.selectedBoard,
                options = BOARD_LIST.map { it to it },
                onSelect = viewModel::onBoardSelected
            )

            Spacer(modifier = Modifier.height(14.dp))

            GradientButton(
                text = if (uiState.isSaving) "SAVING..." else "SAVE PROFILE",
                enabled = !uiState.isSaving && uiState.activeStudent != null,
                onClick = { viewModel.saveProfile() }
            )

            uiState.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (msg.contains("empty", ignoreCase = true)) JarvisRed else JarvisGreen
                )
            }
        }

        // GROUP 2: Study Preferences
        GlowCard(modifier = Modifier.fillMaxWidth(), showGlow = false) {
            SectionTitle("Study Preferences")
            Spacer(modifier = Modifier.height(12.dp))

            // Preferred Language toggle
            SettingRow(icon = "🌐", label = "Language") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Hindi", "English").forEach { lang ->
                        val selected = uiState.preferredLanguage == lang
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.onLanguageSelected(lang) },
                            label = { Text(lang, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = JarvisDarkBg,
                                labelColor = JarvisTextSecondary,
                                selectedContainerColor = JarvisCyan.copy(alpha = 0.2f),
                                selectedLabelColor = JarvisCyan
                            )
                        )
                    }
                }
            }

            SettingDivider()

            // Daily Study Goal slider (30 min to 4 hrs)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⏱️ Daily Study Goal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = JarvisTextPrimary
                    )
                    Text(
                        text = formatMinutesLabel(uiState.dailyStudyGoalMinutes),
                        style = MaterialTheme.typography.labelLarge,
                        color = JarvisCyan
                    )
                }
                Slider(
                    value = uiState.dailyStudyGoalMinutes.toFloat(),
                    onValueChange = { viewModel.onDailyGoalChanged(it.toInt()) },
                    valueRange = 30f..240f,
                    steps = 6,
                    colors = SliderDefaults.colors(
                        thumbColor = JarvisCyan,
                        activeTrackColor = JarvisCyan,
                        inactiveTrackColor = JarvisSurfaceLight
                    )
                )
            }

            SettingDivider()

            // Notification Time Picker
            SettingRow(icon = "🔔", label = "Notification Time") {
                OutlinedButton(
                    onClick = {
                        val parts = uiState.notificationTime.split(":")
                        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 18
                        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        TimePickerDialog(
                            context,
                            { _, selectedHour, selectedMinute ->
                                val formatted = String.format(
                                    Locale.US,
                                    "%02d:%02d",
                                    selectedHour,
                                    selectedMinute
                                )
                                viewModel.onNotificationTimeChanged(formatted)
                            },
                            hour,
                            minute,
                            true
                        ).show()
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = uiState.notificationTime,
                        color = JarvisCyan,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            SettingDivider()

            // Focus Mode Default Duration
            SettingDropdownRow(
                icon = "🎯",
                label = "Focus Duration",
                selectedText = "${uiState.focusDurationMinutes} min",
                options = FOCUS_DURATIONS.map { "$it min" to it.toString() },
                onSelect = { viewModel.onFocusDurationSelected(it.toInt()) }
            )
        }

        // GROUP 3: App
        GlowCard(modifier = Modifier.fillMaxWidth(), showGlow = false) {
            SectionTitle("App")
            Spacer(modifier = Modifier.height(12.dp))

            SettingRow(icon = "✨", label = "Animation Quality") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("High" to true, "Low" to false).forEach { (label, isHigh) ->
                        val selected = uiState.animationQualityHigh == isHigh
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.onAnimationQualityChanged(isHigh) },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = JarvisDarkBg,
                                labelColor = JarvisTextSecondary,
                                selectedContainerColor = JarvisPurple.copy(alpha = 0.22f),
                                selectedLabelColor = JarvisCyan
                            )
                        )
                    }
                }
            }

            SettingDivider()

            SettingRow(icon = "🔊", label = "Sound Effects") {
                Switch(
                    checked = uiState.soundEffectsEnabled,
                    onCheckedChange = viewModel::onSoundEffectsChanged,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = JarvisDarkBg,
                        checkedTrackColor = JarvisCyan,
                        uncheckedThumbColor = JarvisTextSecondary,
                        uncheckedTrackColor = JarvisSurfaceLight
                    )
                )
            }

            SettingDivider()

            SettingRow(icon = "🎙️", label = "JARVIS Voice (Phase 2)") {
                Switch(
                    checked = uiState.jarvisVoiceEnabled,
                    onCheckedChange = {},
                    enabled = false,
                    colors = SwitchDefaults.colors(
                        disabledUncheckedThumbColor = JarvisTextSecondary.copy(alpha = 0.4f),
                        disabledUncheckedTrackColor = JarvisSurfaceLight.copy(alpha = 0.5f)
                    )
                )
            }
        }

        // GROUP 4: Data
        GlowCard(modifier = Modifier.fillMaxWidth(), showGlow = false) {
            SectionTitle("Data")
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {},
                enabled = false,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Export Study Data (Phase 2)",
                    color = JarvisTextSecondary.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { showClearDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = JarvisRed.copy(alpha = 0.18f),
                    contentColor = JarvisRed
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Clear All Data",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = JarvisCardBg,
            title = {
                Text(text = "Clear All Data?", color = JarvisTextPrimary)
            },
            text = {
                Text(
                    text = "This permanently deletes your local student profile from Room DB. This cannot be undone.",
                    color = JarvisTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        scope.launch {
                            viewModel.clearAllData()
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }
                ) {
                    Text(text = "Delete", color = JarvisRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = "Cancel", color = JarvisCyan)
                }
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = JarvisCyan
    )
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 10.dp),
        color = JarvisSurfaceLight
    )
}

@Composable
private fun SettingRow(
    icon: String,
    label: String,
    control: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = icon, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisTextPrimary
            )
        }
        control()
    }
}

@Composable
private fun SettingDropdownRow(
    icon: String,
    label: String,
    selectedText: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    SettingRow(icon = icon, label = label) {
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = selectedText, color = JarvisCyan, fontSize = 12.sp)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(JarvisCardBg)
            ) {
                options.forEach { (display, value) ->
                    DropdownMenuItem(
                        text = { Text(display, color = JarvisTextPrimary) },
                        onClick = {
                            onSelect(value)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

private fun formatMinutesLabel(minutes: Int): String {
    val hours = minutes / 60
    val remainder = minutes % 60
    return when {
        hours == 0 -> "${minutes}m"
        remainder == 0 -> "${hours}h"
        else -> "${hours}h ${remainder}m"
    }
}
