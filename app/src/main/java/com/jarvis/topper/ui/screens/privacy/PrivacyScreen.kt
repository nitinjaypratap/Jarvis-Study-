package com.jarvis.topper.ui.screens.privacy

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.jarvis.topper.ui.components.GlowCard
import com.jarvis.topper.ui.navigation.Screen
import com.jarvis.topper.ui.theme.JarvisCardBg
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisDarkBg
import com.jarvis.topper.ui.theme.JarvisGreen
import com.jarvis.topper.ui.theme.JarvisOrange
import com.jarvis.topper.ui.theme.JarvisRed
import com.jarvis.topper.ui.theme.JarvisSurfaceLight
import com.jarvis.topper.ui.theme.JarvisTextPrimary
import com.jarvis.topper.ui.theme.JarvisTextSecondary
import kotlinx.coroutines.launch

@Composable
fun PrivacyScreen(
    navController: NavController,
    viewModel: PrivacyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteProfileDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadStoredSummary()
    }

    val dialNumber: (String) -> Unit = { number ->
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDarkBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Back link
        TextButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text(text = "← Back", color = JarvisTextSecondary)
        }

        // Header
        Text(
            text = "🔒 PRIVACY & SAFETY",
            style = MaterialTheme.typography.headlineLarge,
            color = JarvisCyan
        )

        // INFO CARD (green border)
        BorderedAlertCard(
            borderColor = JarvisGreen,
            glowColor = JarvisGreen
        ) {
            Text(
                text = "Your data stays on your device. JARVIS does not send your personal information to any server in Phase 1. All study data is stored locally.",
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisTextPrimary,
                lineHeight = 22.sp
            )
        }

        // DATA PERMISSIONS SECTION
        GlowCard(modifier = Modifier.fillMaxWidth(), showGlow = false) {
            Text(
                text = "Data Permissions",
                style = MaterialTheme.typography.titleLarge,
                color = JarvisCyan
            )
            Spacer(modifier = Modifier.height(12.dp))

            PermissionRow("Camera", "Not used in Phase 1", JarvisTextSecondary)
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = JarvisSurfaceLight)
            PermissionRow("Microphone", "Not used in Phase 1", JarvisTextSecondary)
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = JarvisSurfaceLight)
            PermissionRow("Storage", "Local database only", JarvisGreen)
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = JarvisSurfaceLight)
            PermissionRow("Internet", "Not required for core features", JarvisGreen)
        }

        // ACTIONS SECTION
        GlowCard(modifier = Modifier.fillMaxWidth(), showGlow = false) {
            Text(
                text = "Data Controls",
                style = MaterialTheme.typography.titleLarge,
                color = JarvisCyan
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = { viewModel.setStoredDataDialogVisible(true) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "View Stored Data", color = JarvisCyan)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { viewModel.deleteAllStudyHistory() },
                enabled = uiState.activeStudent != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = JarvisOrange.copy(alpha = 0.2f),
                    contentColor = JarvisOrange
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Delete All Study History",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { showDeleteProfileDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = JarvisRed.copy(alpha = 0.2f),
                    contentColor = JarvisRed
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Delete My Profile",
                    fontWeight = FontWeight.Bold
                )
            }

            uiState.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisGreen
                )
            }
        }

        // EMERGENCY SECTION (real Indian helplines, red border)
        BorderedAlertCard(
            borderColor = JarvisRed,
            glowColor = JarvisRed
        ) {
            Text(
                text = "⚠️ If you are in danger or need help:\nChild Helpline: 1098\nEmergency: 112",
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisTextPrimary,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { dialNumber("1098") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Call 1098", color = JarvisRed, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { dialNumber("112") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Call 112", color = JarvisRed, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    // View Stored Data Dialog
    if (uiState.showStoredDataDialog) {
        val student = uiState.activeStudent
        AlertDialog(
            onDismissRequest = { viewModel.setStoredDataDialogVisible(false) },
            containerColor = JarvisCardBg,
            title = {
                Text(text = "Stored Local Data (Room DB)", color = JarvisCyan)
            },
            text = {
                if (student == null) {
                    Text(
                        text = "No student profile is currently stored on this device.",
                        color = JarvisTextSecondary
                    )
                } else {
                    Text(
                        text = buildString {
                            appendLine("Name: ${student.name}")
                            appendLine("Hero Name: ${student.heroName.ifBlank { "—" }}")
                            appendLine("Class: ${student.classLevel}")
                            appendLine("Board: ${student.board}")
                            appendLine("Subjects: ${student.subjects}")
                            appendLine("Language: ${student.preferredLanguage}")
                            appendLine("Total XP: ${student.totalXp}")
                            appendLine("Level: ${student.currentLevel}")
                            appendLine("Rank: ${student.currentRank}")
                            append("Guest Mode: ${if (student.isGuest) "Yes" else "No"}")
                        },
                        color = JarvisTextPrimary,
                        lineHeight = 20.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.setStoredDataDialogVisible(false) }) {
                    Text(text = "Close", color = JarvisCyan)
                }
            }
        )
    }

    // Delete My Profile Confirmation Dialog
    if (showDeleteProfileDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteProfileDialog = false },
            containerColor = JarvisCardBg,
            title = {
                Text(text = "Delete My Profile?", color = JarvisTextPrimary)
            },
            text = {
                Text(
                    text = "This will permanently delete all your data. This cannot be undone.",
                    color = JarvisTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteProfileDialog = false
                        scope.launch {
                            viewModel.deleteProfile()
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Delete Permanently",
                        color = JarvisRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteProfileDialog = false }) {
                    Text(text = "Cancel", color = JarvisCyan)
                }
            }
        )
    }
}

@Composable
private fun PermissionRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = JarvisTextPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = valueColor
        )
    }
}

@Composable
private fun BorderedAlertCard(
    borderColor: Color,
    glowColor: Color,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                clip = false,
                ambientColor = glowColor.copy(alpha = 0.3f),
                spotColor = glowColor.copy(alpha = 0.3f)
            )
            .clip(shape)
            .background(color = JarvisCardBg, shape = shape)
            .border(width = 1.dp, color = borderColor.copy(alpha = 0.75f), shape = shape)
            .padding(16.dp)
    ) {
        content()
    }
}
