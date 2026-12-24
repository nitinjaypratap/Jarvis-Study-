package com.jarvis.topper.ui.screens.registration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.jarvis.topper.ui.components.GradientButton
import com.jarvis.topper.ui.navigation.Screen
import com.jarvis.topper.ui.theme.JarvisCardBg
import com.jarvis.topper.ui.theme.JarvisCyan
import com.jarvis.topper.ui.theme.JarvisDarkBg
import com.jarvis.topper.ui.theme.JarvisPurple
import com.jarvis.topper.ui.theme.JarvisRed
import com.jarvis.topper.ui.theme.JarvisTextSecondary
import kotlinx.coroutines.launch

private val CLASS_OPTIONS = listOf("6", "7", "8", "9", "10", "11", "12")
private val BOARD_OPTIONS = listOf(
    "CBSE",
    "ICSE",
    "UP Board",
    "MP Board",
    "Bihar Board",
    "Maharashtra Board",
    "Other"
)
private val SUBJECT_OPTIONS = listOf(
    "Maths",
    "Science",
    "English",
    "Hindi",
    "Social Science",
    "Sanskrit",
    "Computer"
)
private val LANGUAGE_OPTIONS = listOf("Hindi", "English")

/**
 * Local Student Registration screen backed by Room DB via [RegistrationViewModel].
 * Includes Guest Mode bypass with no forced account creation.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegistrationScreen(
    navController: NavController,
    viewModel: RegistrationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = JarvisCardBg,
        unfocusedContainerColor = JarvisCardBg,
        errorContainerColor = JarvisCardBg,
        focusedBorderColor = JarvisCyan,
        unfocusedBorderColor = JarvisTextSecondary,
        errorBorderColor = JarvisRed,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        errorTextColor = Color.White,
        focusedLabelColor = JarvisCyan,
        unfocusedLabelColor = JarvisTextSecondary,
        errorLabelColor = JarvisRed,
        cursorColor = JarvisCyan,
        focusedPlaceholderColor = JarvisTextSecondary.copy(alpha = 0.65f),
        unfocusedPlaceholderColor = JarvisTextSecondary.copy(alpha = 0.65f)
    )

    val fieldShape = RoundedCornerShape(12.dp)

    val navigateToHome: () -> Unit = {
        navController.navigate(Screen.Home.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDarkBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Header
        Text(
            text = "COMMANDER REGISTRATION",
            style = MaterialTheme.typography.headlineLarge,
            color = JarvisCyan
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Tell JARVIS about yourself",
            style = MaterialTheme.typography.bodyMedium,
            color = JarvisTextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 1. Your Name (required, max 30 chars)
        OutlinedTextField(
            value = uiState.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Your Name") },
            placeholder = { Text("Enter your name") },
            singleLine = true,
            isError = uiState.nameError != null,
            shape = fieldShape,
            colors = fieldColors,
            supportingText = {
                if (uiState.nameError != null) {
                    Text(
                        text = uiState.nameError!!,
                        color = JarvisRed,
                        fontSize = 12.sp
                    )
                } else {
                    Text(
                        text = "${uiState.name.length}/30",
                        color = JarvisTextSecondary,
                        fontSize = 11.sp
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Hero Name (optional)
        OutlinedTextField(
            value = uiState.heroName,
            onValueChange = viewModel::onHeroNameChange,
            label = { Text("Hero Name (optional)") },
            placeholder = { Text("e.g., Phoenix") },
            singleLine = true,
            shape = fieldShape,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Class Dropdown
        JarvisDropdownField(
            label = "Class",
            selectedValue = uiState.selectedClass,
            placeholder = "Select your class",
            options = CLASS_OPTIONS,
            optionFormatter = { "Class $it" },
            errorMessage = uiState.classError,
            onOptionSelected = viewModel::onClassSelected,
            fieldColors = fieldColors,
            fieldShape = fieldShape
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Board Dropdown
        JarvisDropdownField(
            label = "Board",
            selectedValue = uiState.selectedBoard,
            placeholder = "Select your board",
            options = BOARD_OPTIONS,
            optionFormatter = { it },
            errorMessage = uiState.boardError,
            onOptionSelected = viewModel::onBoardSelected,
            fieldColors = fieldColors,
            fieldShape = fieldShape
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 5. Subjects Multi-Select FlowRow
        Text(
            text = "Subjects",
            style = MaterialTheme.typography.titleLarge,
            fontSize = 15.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SUBJECT_OPTIONS.forEach { subject ->
                val isSelected = subject in uiState.selectedSubjects
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.onSubjectToggled(subject) },
                    label = {
                        Text(
                            text = subject,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = JarvisCardBg,
                        labelColor = JarvisTextSecondary,
                        selectedContainerColor = JarvisPurple.copy(alpha = 0.22f),
                        selectedLabelColor = JarvisCyan
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = JarvisTextSecondary.copy(alpha = 0.45f),
                        selectedBorderColor = JarvisCyan
                    )
                )
            }
        }

        if (uiState.subjectsError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.subjectsError!!,
                color = JarvisRed,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 6. Preferred Language Dropdown
        JarvisDropdownField(
            label = "Preferred Language",
            selectedValue = uiState.preferredLanguage,
            placeholder = "Select language",
            options = LANGUAGE_OPTIONS,
            optionFormatter = { it },
            errorMessage = null,
            onOptionSelected = viewModel::onLanguageSelected,
            fieldColors = fieldColors,
            fieldShape = fieldShape
        )

        if (uiState.submitError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = uiState.submitError!!,
                color = JarvisRed,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Primary CTA: Create Profile
        GradientButton(
            text = if (uiState.isSubmitting) "SAVING PROFILE..." else "CREATE PROFILE",
            enabled = uiState.isValid && !uiState.isSubmitting,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                scope.launch {
                    val saved = viewModel.createProfile()
                    if (saved) navigateToHome()
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Secondary action: Skip — Guest Mode
        TextButton(
            enabled = !uiState.isSubmitting,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                scope.launch {
                    val saved = viewModel.createGuestProfile()
                    if (saved) navigateToHome()
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "SKIP — GUEST MODE",
                color = JarvisTextSecondary,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JarvisDropdownField(
    label: String,
    selectedValue: String,
    placeholder: String,
    options: List<String>,
    optionFormatter: (String) -> String,
    errorMessage: String?,
    onOptionSelected: (String) -> Unit,
    fieldColors: androidx.compose.material3.TextFieldColors,
    fieldShape: RoundedCornerShape
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = if (selectedValue.isEmpty()) "" else optionFormatter(selectedValue),
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                placeholder = { Text(placeholder) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                isError = errorMessage != null,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(JarvisCardBg)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = optionFormatter(option),
                                color = if (option == selectedValue) JarvisCyan else Color.White
                            )
                        },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorMessage,
                color = JarvisRed,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}
