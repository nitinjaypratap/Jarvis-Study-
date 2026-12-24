package com.jarvis.topper.ui.screens.registration

import androidx.lifecycle.ViewModel
import com.jarvis.topper.data.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class RegistrationUiState(
    val name: String = "",
    val heroName: String = "",
    val selectedClass: String = "",
    val selectedBoard: String = "",
    val selectedSubjects: Set<String> = emptySet(),
    val preferredLanguage: String = "Hindi",
    val nameError: String? = null,
    val classError: String? = null,
    val boardError: String? = null,
    val subjectsError: String? = null,
    val isSubmitting: Boolean = false,
    val submitError: String? = null
) {
    val isValid: Boolean
        get() = name.trim().isNotEmpty() &&
            selectedClass.isNotEmpty() &&
            selectedBoard.isNotEmpty() &&
            selectedSubjects.isNotEmpty()
}

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        val capped = value.take(30)
        _uiState.update {
            it.copy(
                name = capped,
                nameError = if (capped.trim().isEmpty()) "Name cannot be empty" else null,
                submitError = null
            )
        }
    }

    fun onHeroNameChange(value: String) {
        _uiState.update {
            it.copy(heroName = value.take(30), submitError = null)
        }
    }

    fun onClassSelected(classLevel: String) {
        _uiState.update {
            it.copy(
                selectedClass = classLevel,
                classError = if (classLevel.isEmpty()) "Please select your class" else null,
                submitError = null
            )
        }
    }

    fun onBoardSelected(board: String) {
        _uiState.update {
            it.copy(
                selectedBoard = board,
                boardError = if (board.isEmpty()) "Please select your board" else null,
                submitError = null
            )
        }
    }

    fun onSubjectToggled(subject: String) {
        _uiState.update { state ->
            val updated = if (subject in state.selectedSubjects) {
                state.selectedSubjects - subject
            } else {
                state.selectedSubjects + subject
            }
            state.copy(
                selectedSubjects = updated,
                subjectsError = if (updated.isEmpty()) "Select at least 1 subject" else null,
                submitError = null
            )
        }
    }

    fun onLanguageSelected(language: String) {
        _uiState.update {
            it.copy(preferredLanguage = language, submitError = null)
        }
    }

    private fun validateAll(): Boolean {
        val state = _uiState.value
        val nameErr = if (state.name.trim().isEmpty()) "Name cannot be empty" else null
        val classErr = if (state.selectedClass.isEmpty()) "Please select your class" else null
        val boardErr = if (state.selectedBoard.isEmpty()) "Please select your board" else null
        val subjectsErr = if (state.selectedSubjects.isEmpty()) "Select at least 1 subject" else null

        _uiState.update {
            it.copy(
                nameError = nameErr,
                classError = classErr,
                boardError = boardErr,
                subjectsError = subjectsErr
            )
        }

        return nameErr == null && classErr == null && boardErr == null && subjectsErr == null
    }

    suspend fun createProfile(): Boolean {
        if (!validateAll()) return false
        val state = _uiState.value
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }

        return try {
            studentRepository.createStudent(
                name = state.name.trim(),
                classLevel = state.selectedClass,
                board = state.selectedBoard,
                subjects = state.selectedSubjects.joinToString(","),
                isGuest = false,
                heroName = state.heroName.trim(),
                preferredLanguage = state.preferredLanguage
            )
            _uiState.update { it.copy(isSubmitting = false) }
            true
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    submitError = "Could not save profile locally. Please try again."
                )
            }
            false
        }
    }

    suspend fun createGuestProfile(): Boolean {
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }

        return try {
            studentRepository.createStudent(
                name = "Guest Commander",
                classLevel = "10",
                board = "CBSE",
                subjects = "Maths,Science,English",
                isGuest = true,
                heroName = "Cadet",
                preferredLanguage = "Hindi"
            )
            _uiState.update { it.copy(isSubmitting = false) }
            true
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    submitError = "Could not start guest mode. Please try again."
                )
            }
            false
        }
    }
}
