package com.jarvis.topper.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.topper.data.local.entity.StudentEntity
import com.jarvis.topper.data.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val activeStudent: StudentEntity? = null,
    val name: String = "",
    val heroName: String = "",
    val selectedClass: String = "10",
    val selectedBoard: String = "CBSE",
    val preferredLanguage: String = "Hindi",
    val dailyStudyGoalMinutes: Int = 60,
    val notificationTime: String = "18:00",
    val focusDurationMinutes: Int = 25,
    val animationQualityHigh: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val jarvisVoiceEnabled: Boolean = false,
    val statusMessage: String? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadStudent()
    }

    fun loadStudent() {
        viewModelScope.launch {
            val student = studentRepository.getActiveStudent() ?: return@launch
            _uiState.update {
                it.copy(
                    activeStudent = student,
                    name = student.name,
                    heroName = student.heroName,
                    selectedClass = student.classLevel.ifBlank { "10" },
                    selectedBoard = student.board.ifBlank { "CBSE" },
                    preferredLanguage = student.preferredLanguage.ifBlank { "Hindi" }
                )
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value.take(30), statusMessage = null) }
    }

    fun onHeroNameChange(value: String) {
        _uiState.update { it.copy(heroName = value.take(30), statusMessage = null) }
    }

    fun onClassSelected(classLevel: String) {
        _uiState.update { it.copy(selectedClass = classLevel, statusMessage = null) }
    }

    fun onBoardSelected(board: String) {
        _uiState.update { it.copy(selectedBoard = board, statusMessage = null) }
    }

    fun onLanguageSelected(language: String) {
        _uiState.update { it.copy(preferredLanguage = language, statusMessage = null) }
        saveProfileSilently()
    }

    fun onDailyGoalChanged(minutes: Int) {
        _uiState.update { it.copy(dailyStudyGoalMinutes = minutes.coerceIn(30, 240)) }
    }

    fun onNotificationTimeChanged(time: String) {
        _uiState.update { it.copy(notificationTime = time) }
    }

    fun onFocusDurationSelected(minutes: Int) {
        _uiState.update { it.copy(focusDurationMinutes = minutes) }
    }

    fun onAnimationQualityChanged(isHigh: Boolean) {
        _uiState.update { it.copy(animationQualityHigh = isHigh) }
    }

    fun onSoundEffectsChanged(enabled: Boolean) {
        _uiState.update { it.copy(soundEffectsEnabled = enabled) }
    }

    fun saveProfile() {
        val current = _uiState.value
        val student = current.activeStudent ?: return
        val trimmedName = current.name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "Name cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, statusMessage = null) }
            val updated = student.copy(
                name = trimmedName,
                heroName = current.heroName.trim(),
                classLevel = current.selectedClass,
                board = current.selectedBoard,
                preferredLanguage = current.preferredLanguage,
                lastActiveAt = System.currentTimeMillis()
            )
            studentRepository.updateStudent(updated)
            _uiState.update {
                it.copy(
                    activeStudent = updated,
                    isSaving = false,
                    statusMessage = "Profile saved locally"
                )
            }
        }
    }

    private fun saveProfileSilently() {
        val current = _uiState.value
        val student = current.activeStudent ?: return
        viewModelScope.launch {
            val updated = student.copy(
                preferredLanguage = current.preferredLanguage,
                lastActiveAt = System.currentTimeMillis()
            )
            studentRepository.updateStudent(updated)
            _uiState.update { it.copy(activeStudent = updated) }
        }
    }

    suspend fun clearAllData() {
        studentRepository.deleteAllStudents()
        _uiState.value = SettingsUiState()
    }
}
