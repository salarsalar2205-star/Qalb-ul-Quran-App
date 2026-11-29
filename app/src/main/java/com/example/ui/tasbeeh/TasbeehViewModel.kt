package com.example.ui.tasbeeh

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DhikrPreset(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val recommendedTarget: Int
)

object DhikrCatalog {
    val presets: List<DhikrPreset> = listOf(
        DhikrPreset("subhanallah", "سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah", 33),
        DhikrPreset("alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is due to Allah", 33),
        DhikrPreset("allahuakbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", 34),
        DhikrPreset("astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah", 100),
        DhikrPreset("tahlil", "لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illAllah", "There is no deity except Allah", 100),
        DhikrPreset("salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Allahumma salli 'ala Muhammad", "O Allah, send peace upon Muhammad", 100)
    )

    fun findById(id: String): DhikrPreset = presets.find { it.id == id } ?: presets.first()
}

class TasbeehViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    fun incrementCount(onResult: (isMilestone: Boolean) -> Unit) {
        val current = preferences.value
        val nextCount = current.tasbeehCount + 1
        val nextLifetime = current.tasbeehLifetimeCount + 1L
        val target = current.tasbeehTarget.coerceAtLeast(1)

        val todayKey = PreferencesRepository.currentDayKey()
        val currentDaily = PreferencesRepository.resolveDailyCount(
            storedCount = current.dailyDhikrCount,
            storedDateKey = current.dailyDhikrDateKey,
            todayKey = todayKey
        )
        val nextDaily = currentDaily + 1
        val dailyGoal = current.dailyDhikrGoal.coerceAtLeast(1)
        val reachedDailyGoal = currentDaily < dailyGoal && nextDaily >= dailyGoal

        val isMilestone = isMilestoneCount(nextCount, target) || reachedDailyGoal
        onResult(isMilestone)

        viewModelScope.launch {
            preferencesRepository.updateTasbeehState(
                count = nextCount,
                lifetime = nextLifetime,
                incrementDailyBy = 1
            )
        }
    }

    companion object {
        fun isMilestoneCount(count: Int, target: Int): Boolean {
            if (count <= 0) return false
            val safeTarget = target.coerceAtLeast(1)
            return count == 33 || count == 66 || count == 100 || count % safeTarget == 0
        }

        fun computeDailyGoalProgress(dailyCount: Int, dailyGoal: Int): Float {
            val safeCount = dailyCount.coerceAtLeast(0).toFloat()
            val safeGoal = dailyGoal.coerceAtLeast(1).toFloat()
            return (safeCount / safeGoal).coerceIn(0f, 1f)
        }
    }

    fun resetCurrentCount() {
        val current = preferences.value
        viewModelScope.launch {
            preferencesRepository.updateTasbeehState(
                count = 0,
                lifetime = current.tasbeehLifetimeCount,
                incrementDailyBy = 0
            )
        }
    }

    fun setTarget(target: Int) {
        viewModelScope.launch {
            preferencesRepository.updateTasbeehTarget(target)
        }
    }

    fun setDailyDhikrGoal(goal: Int) {
        viewModelScope.launch {
            preferencesRepository.updateDailyDhikrGoal(goal)
        }
    }

    fun resetDailyCount() {
        viewModelScope.launch {
            preferencesRepository.resetDailyDhikrCount()
        }
    }

    fun selectPreset(preset: DhikrPreset) {
        viewModelScope.launch {
            preferencesRepository.updateSelectedDhikr(preset.id)
            preferencesRepository.updateTasbeehTarget(preset.recommendedTarget)
        }
    }

    fun toggleHaptic() {
        val current = preferences.value.hapticEnabled
        viewModelScope.launch {
            preferencesRepository.updateHapticEnabled(!current)
        }
    }

    fun toggleSoundFeedback() {
        val current = preferences.value.tasbeehSoundEnabled
        viewModelScope.launch {
            preferencesRepository.updateTasbeehSoundEnabled(!current)
        }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TasbeehViewModel(preferencesRepository) as T
        }
    }
}
