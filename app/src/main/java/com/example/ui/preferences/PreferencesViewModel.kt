package com.example.ui.preferences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.prayer.AsrMethod
import com.example.data.prayer.CalculationMethod
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.FiqhSchool
import com.example.data.preferences.LocationSource
import com.example.data.preferences.PreferencesRepository
import com.example.ui.theme.AccentStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PreferencesViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    fun updateUserName(name: String) {
        viewModelScope.launch { preferencesRepository.updateUserName(name) }
    }

    fun updateFiqhSchool(school: FiqhSchool) {
        viewModelScope.launch { preferencesRepository.updateFiqhSchool(school) }
    }

    fun updateSelectedCity(cityId: String) {
        viewModelScope.launch { preferencesRepository.updateSelectedCity(cityId) }
    }

    fun updateCustomLocation(
        name: String,
        country: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        source: LocationSource
    ) {
        viewModelScope.launch {
            preferencesRepository.updateCustomLocation(
                name = name,
                country = country,
                latitude = latitude,
                longitude = longitude,
                timeZoneId = timeZoneId,
                source = source
            )
        }
    }

    fun updateCustomTimezone(timeZoneId: String) {
        viewModelScope.launch { preferencesRepository.updateCustomTimezone(timeZoneId) }
    }

    fun updatePreferredQari(qariId: String) {
        viewModelScope.launch { preferencesRepository.updatePreferredQari(qariId) }
    }

    fun updateDailyDhikrGoal(goal: Int) {
        viewModelScope.launch { preferencesRepository.updateDailyDhikrGoal(goal) }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.updateThemeMode(mode) }
    }

    fun updateAccentStyle(style: AccentStyle) {
        viewModelScope.launch { preferencesRepository.updateAccentStyle(style) }
    }

    fun updateArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { preferencesRepository.updateArabicFontSize(sizeSp) }
    }

    fun updateShowTranslation(show: Boolean) {
        viewModelScope.launch { preferencesRepository.updateShowTranslation(show) }
    }

    fun updateShowPashtoTranslation(show: Boolean) {
        viewModelScope.launch { preferencesRepository.updateShowPashtoTranslation(show) }
    }

    fun updateShowUrduTranslation(show: Boolean) {
        viewModelScope.launch { preferencesRepository.updateShowUrduTranslation(show) }
    }

    fun updateShowTransliteration(show: Boolean) {
        viewModelScope.launch { preferencesRepository.updateShowTransliteration(show) }
    }

    fun updateHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateHapticEnabled(enabled) }
    }

    fun updateTasbeehSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateTasbeehSoundEnabled(enabled) }
    }

    fun updateCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { preferencesRepository.updateCalculationMethod(method) }
    }

    fun updateAsrMethod(method: AsrMethod) {
        viewModelScope.launch { preferencesRepository.updateAsrMethod(method) }
    }

    fun updateUse24HourFormat(use24Hour: Boolean) {
        viewModelScope.launch { preferencesRepository.updateUse24HourFormat(use24Hour) }
    }

    fun updatePrayerNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updatePrayerNotificationsEnabled(enabled) }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PreferencesViewModel(preferencesRepository) as T
        }
    }
}
