package com.jarvis.topper.ui.screens.privacy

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

data class PrivacyUiState(
    val activeStudent: StudentEntity? = null,
    val showStoredDataDialog: Boolean = false,
    val statusMessage: String? = null
)

@HiltViewModel
class PrivacyViewModel @Inject constructor(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrivacyUiState())
    val uiState: StateFlow<PrivacyUiState> = _uiState.asStateFlow()

    init {
        loadStoredSummary()
    }

    fun loadStoredSummary() {
        viewModelScope.launch {
            val student = studentRepository.getActiveStudent()
            _uiState.update { it.copy(activeStudent = student) }
        }
    }

    fun setStoredDataDialogVisible(visible: Boolean) {
        if (visible) loadStoredSummary()
        _uiState.update { it.copy(showStoredDataDialog = visible) }
    }

    suspend fun deleteProfile() {
        studentRepository.deleteAllStudents()
        _uiState.update {
            PrivacyUiState(statusMessage = "Profile deleted from device")
        }
    }

    fun deleteAllStudyHistory() {
        val student = _uiState.value.activeStudent ?: return
        viewModelScope.launch {
            val resetStudent = student.copy(
                totalXp = 0,
                currentLevel = 1,
                currentRank = "Recruit",
                lastActiveAt = System.currentTimeMillis()
            )
            studentRepository.updateStudent(resetStudent)
            _uiState.update {
                it.copy(
                    activeStudent = resetStudent,
                    statusMessage = "Study history reset locally"
                )
            }
        }
    }
}
