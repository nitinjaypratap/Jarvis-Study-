package com.jarvis.topper.ui.screens.hero

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.topper.data.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class HeroStatTone {
    CYAN,
    GREEN,
    PURPLE,
    ORANGE
}

data class HeroStatItem(
    val label: String,
    val value: String,
    val tone: HeroStatTone
)

data class AchievementBadgeUi(
    val title: String,
    val icon: String,
    val isUnlocked: Boolean
)

data class AcademicDnaBarUi(
    val subject: String,
    val percent: Int,
    val fraction: Float,
    val tone: HeroStatTone
)

data class HeroProfileUiState(
    val heroName: String = "Phoenix",
    val rankLabel: String = "RECRUIT",
    val level: Int = 3,
    val avatarColorHex: String = "#00E5FF",
    val stats: List<HeroStatItem> = placeholderStats(),
    val achievements: List<AchievementBadgeUi> = placeholderAchievements(),
    val academicDna: List<AcademicDnaBarUi> = placeholderAcademicDna()
)

private fun placeholderStats(): List<HeroStatItem> = listOf(
    HeroStatItem(label = "Total XP", value = "1,250", tone = HeroStatTone.CYAN),
    HeroStatItem(label = "Missions Done", value = "23", tone = HeroStatTone.GREEN),
    HeroStatItem(label = "Battle Wins", value = "8", tone = HeroStatTone.PURPLE),
    HeroStatItem(label = "Accuracy", value = "72%", tone = HeroStatTone.ORANGE),
    HeroStatItem(label = "Streak", value = "5 days", tone = HeroStatTone.CYAN),
    HeroStatItem(label = "Memory Score", value = "65%", tone = HeroStatTone.GREEN)
)

private fun placeholderAchievements(): List<AchievementBadgeUi> = listOf(
    AchievementBadgeUi(title = "First Mission", icon = "🚀", isUnlocked = true),
    AchievementBadgeUi(title = "Battle Ready", icon = "⚔️", isUnlocked = false),
    AchievementBadgeUi(title = "Memory Master", icon = "🧠", isUnlocked = false),
    AchievementBadgeUi(title = "Rank Climber", icon = "🏅", isUnlocked = false)
)

private fun placeholderAcademicDna(): List<AcademicDnaBarUi> = listOf(
    AcademicDnaBarUi(subject = "Maths", percent = 40, fraction = 0.40f, tone = HeroStatTone.ORANGE),
    AcademicDnaBarUi(subject = "Science", percent = 65, fraction = 0.65f, tone = HeroStatTone.GREEN),
    AcademicDnaBarUi(subject = "English", percent = 80, fraction = 0.80f, tone = HeroStatTone.CYAN)
)

@HiltViewModel
class HeroProfileViewModel @Inject constructor(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HeroProfileUiState())
    val uiState: StateFlow<HeroProfileUiState> = _uiState.asStateFlow()

    init {
        loadHeroProfile()
    }

    fun loadHeroProfile() {
        viewModelScope.launch {
            val student = studentRepository.getActiveStudent() ?: return@launch
            val displayName = student.heroName.ifBlank { student.name }.ifBlank { "Phoenix" }
            val rank = student.currentRank.ifBlank { "Recruit" }.uppercase()

            _uiState.update {
                it.copy(
                    heroName = displayName,
                    rankLabel = rank,
                    level = student.currentLevel.coerceAtLeast(1),
                    avatarColorHex = student.avatarColor.ifBlank { "#00E5FF" }
                )
            }
        }
    }
}
