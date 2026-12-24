package com.jarvis.topper.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.topper.data.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject

enum class DayActivityStatus {
    COMPLETED,
    TODAY,
    PENDING
}

data class WeekDayProgress(
    val shortLabel: String,
    val status: DayActivityStatus
)

data class TodayMissionUi(
    val title: String,
    val subject: String,
    val difficultyLabel: String,
    val durationLabel: String,
    val xpReward: Int
)

data class UpcomingExamUi(
    val title: String,
    val daysRemainingText: String,
    val syllabusPercent: Int
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val greeting: String = "Good Morning",
    val displayName: String = "Commander",
    val currentRank: String = "Recruit",
    val currentLevel: Int = 1,
    val avatarColorHex: String = "#00E5FF",
    val xpIntoLevel: Int = 0,
    val xpForNextLevel: Int = 100,
    val xpProgress: Float = 0f,
    val totalXp: Int = 0,
    val todayMission: TodayMissionUi? = TodayMissionUi(
        title = "Algebra Basics — Linear Equations",
        subject = "Maths",
        difficultyLabel = "⭐⭐ Easy",
        durationLabel = "25 minutes",
        xpReward = 50
    ),
    val weekDays: List<WeekDayProgress> = defaultWeeklyProgress(),
    val activeDaysCount: Int = 3,
    val upcomingExam: UpcomingExamUi? = null
)

private fun defaultWeeklyProgress(): List<WeekDayProgress> = listOf(
    WeekDayProgress("Mon", DayActivityStatus.COMPLETED),
    WeekDayProgress("Tue", DayActivityStatus.COMPLETED),
    WeekDayProgress("Wed", DayActivityStatus.COMPLETED),
    WeekDayProgress("Thu", DayActivityStatus.TODAY),
    WeekDayProgress("Fri", DayActivityStatus.PENDING),
    WeekDayProgress("Sat", DayActivityStatus.PENDING),
    WeekDayProgress("Sun", DayActivityStatus.PENDING)
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DashboardUiState(greeting = computeGreeting())
    )
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, greeting = computeGreeting()) }

            val student = studentRepository.getActiveStudent()
            if (student == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        greeting = computeGreeting()
                    )
                }
                return@launch
            }

            val xpPerLevel = 100
            val xpIntoLevel = student.totalXp % xpPerLevel
            val xpProgress = (xpIntoLevel.toFloat() / xpPerLevel.toFloat()).coerceIn(0f, 1f)
            val displayName = student.heroName.ifBlank { student.name }.ifBlank { "Commander" }

            val examAlert = if (student.examDate.isNotBlank()) {
                val daysText = computeDaysRemainingLabel(student.examDate)
                UpcomingExamUi(
                    title = "Maths Final",
                    daysRemainingText = daysText,
                    syllabusPercent = 60
                )
            } else {
                null
            }

            val week = defaultWeeklyProgress()
            val activeCount = week.count { it.status == DayActivityStatus.COMPLETED }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    greeting = computeGreeting(),
                    displayName = displayName,
                    currentRank = student.currentRank.ifBlank { "Recruit" },
                    currentLevel = student.currentLevel.coerceAtLeast(1),
                    avatarColorHex = student.avatarColor.ifBlank { "#00E5FF" },
                    xpIntoLevel = xpIntoLevel,
                    xpForNextLevel = xpPerLevel,
                    xpProgress = xpProgress,
                    totalXp = student.totalXp,
                    weekDays = week,
                    activeDaysCount = activeCount,
                    upcomingExam = examAlert
                )
            }
        }
    }

    private fun computeGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    private fun computeDaysRemainingLabel(examDateStr: String): String {
        return try {
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val examDate = formatter.parse(examDateStr.trim()) ?: return examDateStr
            val diffMillis = examDate.time - System.currentTimeMillis()
            val days = TimeUnit.MILLISECONDS.toDays(diffMillis).coerceAtLeast(0L)
            if (days == 1L) "1 day remaining" else "$days days remaining"
        } catch (_: Exception) {
            examDateStr
        }
    }
}
