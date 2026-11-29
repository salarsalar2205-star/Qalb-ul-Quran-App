package com.example.ui.prayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.prayer.CityCatalog
import com.example.data.prayer.CityLocation
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerName
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.LocationSource
import com.example.data.preferences.PreferencesRepository
import com.example.notifications.PrayerNotificationScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

data class WorldClockEntry(
    val city: CityLocation,
    val formattedTime: String,
    val formattedDate: String,
    val utcOffsetLabel: String,
    val relativeDeltaLabel: String,
    val nextPrayerLabel: String,
    val isHomeCity: Boolean
)

data class PrayerQiblaUiState(
    val schedule: DailyPrayerSchedule,
    val qiblaBearingDegrees: Float,
    val distanceToMakkahKm: Int,
    val selectedCity: CityLocation,
    val locationSource: LocationSource,
    val homeTimezoneId: String,
    val methodShortName: String,
    val asrMethodName: String,
    val hapticEnabled: Boolean,
    val worldClockEntries: List<WorldClockEntry>,
    val worldClockCityIds: List<String>,
    val prayerNotificationsEnabled: Boolean,
    val enabledPrayerNotifications: Set<PrayerName>,
    val prayerReminderOffsetMinutes: Int,
    val nextReminderLabel: String
)

class PrayerViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val notificationScheduler: PrayerNotificationScheduler? = null
) : ViewModel() {

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    private val _citySearchQuery = MutableStateFlow("")
    val citySearchQuery: StateFlow<String> = _citySearchQuery

    private var latestPrefs: AppPreferences = AppPreferences()

    val uiState: StateFlow<PrayerQiblaUiState> = combine(
        preferencesRepository.preferencesFlow,
        tickerFlow
    ) { prefs: AppPreferences, nowMillis: Long ->
        buildUiState(prefs, nowMillis)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = buildUiState(AppPreferences(), System.currentTimeMillis())
    )

    private fun buildUiState(prefs: AppPreferences, nowMillis: Long): PrayerQiblaUiState {
        latestPrefs = prefs
        val city = prefs.resolveActiveLocation()
        val schedule = PrayerTimesCalculator.calculateSchedule(
            city = city,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrMethod,
            use24HourFormat = prefs.use24HourFormat,
            nowMillis = nowMillis
        )

        val homeTz = TimeZone.getTimeZone(city.timeZoneId.ifBlank { prefs.customTimezoneId })
        val homeOffsetMs = homeTz.getOffset(nowMillis)

        val worldEntries = prefs.worldClockCityIds.map { id ->
            val worldCity = CityCatalog.findById(id)
            val tz = TimeZone.getTimeZone(worldCity.timeZoneId)
            val offsetMs = tz.getOffset(nowMillis)

            val timePattern = if (prefs.use24HourFormat) "HH:mm:ss" else "h:mm:ss a"
            val timeFmt = SimpleDateFormat(timePattern, Locale.ENGLISH).apply { timeZone = tz }
            val dateFmt = SimpleDateFormat("EEE, d MMM", Locale.ENGLISH).apply { timeZone = tz }

            val offsetHours = offsetMs / 3_600_000.0
            val utcSign = if (offsetHours >= 0) "+" else "-"
            val absHours = abs(offsetHours)
            val utcLabel = if (absHours % 1.0 == 0.0) {
                "UTC$utcSign${absHours.toInt()}"
            } else {
                String.format(Locale.ENGLISH, "UTC%s%.1f", utcSign, absHours)
            }

            val deltaHours = (offsetMs - homeOffsetMs) / 3_600_000.0
            val deltaLabel = when {
                abs(deltaHours) < 0.01 -> "Home timezone"
                deltaHours > 0 -> {
                    val formatted = if (deltaHours % 1.0 == 0.0) "${deltaHours.toInt()}" else String.format(Locale.ENGLISH, "%.1f", deltaHours)
                    "+${formatted}h ahead"
                }
                else -> {
                    val absDelta = abs(deltaHours)
                    val formatted = if (absDelta % 1.0 == 0.0) "${absDelta.toInt()}" else String.format(Locale.ENGLISH, "%.1f", absDelta)
                    "-${formatted}h behind"
                }
            }

            val citySchedule = PrayerTimesCalculator.calculateSchedule(
                city = worldCity,
                method = prefs.calculationMethod,
                asrMethod = prefs.asrMethod,
                use24HourFormat = prefs.use24HourFormat,
                nowMillis = nowMillis
            )
            val next = citySchedule.nextPrayer
            val nextLabel = if (next != null) {
                "${next.prayer.displayName} ${next.formattedTime}"
            } else {
                "—"
            }

            val dateObj = Date(nowMillis)
            WorldClockEntry(
                city = worldCity,
                formattedTime = timeFmt.format(dateObj),
                formattedDate = dateFmt.format(dateObj),
                utcOffsetLabel = utcLabel,
                relativeDeltaLabel = deltaLabel,
                nextPrayerLabel = nextLabel,
                isHomeCity = !prefs.useCustomLocation && worldCity.id == city.id
            )
        }

        val upcomingAlarms = PrayerNotificationScheduler.computeUpcomingAlarms(
            city = city,
            prefs = prefs,
            nowMillis = nowMillis
        )
        val nextReminderLabel = if (!prefs.prayerNotificationsEnabled) {
            "Reminders paused"
        } else {
            PrayerNotificationScheduler.formatNextReminderLabel(
                spec = upcomingAlarms.firstOrNull(),
                timeZoneId = city.timeZoneId,
                use24HourFormat = prefs.use24HourFormat
            )
        }

        return PrayerQiblaUiState(
            schedule = schedule,
            qiblaBearingDegrees = PrayerTimesCalculator.calculateQiblaBearingDegrees(
                city.latitude,
                city.longitude
            ),
            distanceToMakkahKm = PrayerTimesCalculator.calculateDistanceToMakkahKm(
                city.latitude,
                city.longitude
            ),
            selectedCity = city,
            locationSource = prefs.locationSource,
            homeTimezoneId = homeTz.id,
            methodShortName = prefs.calculationMethod.shortName,
            asrMethodName = prefs.asrMethod.displayName,
            hapticEnabled = prefs.hapticEnabled,
            worldClockEntries = worldEntries,
            worldClockCityIds = prefs.worldClockCityIds,
            prayerNotificationsEnabled = prefs.prayerNotificationsEnabled,
            enabledPrayerNotifications = prefs.enabledPrayerNotifications,
            prayerReminderOffsetMinutes = prefs.prayerReminderOffsetMinutes,
            nextReminderLabel = nextReminderLabel
        )
    }

    fun updateCitySearch(query: String) {
        _citySearchQuery.value = query
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch {
            preferencesRepository.updateSelectedCity(cityId)
        }
    }

    fun saveCustomLocation(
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

    fun markAutoLocationAttempted() {
        viewModelScope.launch {
            preferencesRepository.markAutoLocationAttempted()
        }
    }

    fun toggleWorldClockCity(cityId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleWorldClockCity(cityId)
        }
    }

    fun updatePrayerNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updatePrayerNotificationsEnabled(enabled)
        }
    }

    fun togglePrayerNotification(prayer: PrayerName) {
        viewModelScope.launch {
            preferencesRepository.togglePrayerNotification(prayer)
        }
    }

    fun updatePrayerReminderOffsetMinutes(offsetMinutes: Int) {
        viewModelScope.launch {
            preferencesRepository.updatePrayerReminderOffsetMinutes(offsetMinutes)
        }
    }

    fun rescheduleReminders() {
        notificationScheduler?.rescheduleFromPreferences(latestPrefs)
    }

    fun sendTestNotification(): Boolean {
        val scheduler = notificationScheduler ?: return false
        val currentState = uiState.value
        val nextFard = currentState.schedule.entries.firstOrNull { it.prayer.isFard && it.isNext }
            ?: currentState.schedule.entries.firstOrNull { it.prayer.isFard }
            ?: return false
        return scheduler.showPrayerNotification(
            prayer = nextFard.prayer,
            cityName = currentState.selectedCity.name,
            formattedPrayerTime = nextFard.formattedTime,
            offsetMinutes = currentState.prayerReminderOffsetMinutes,
            isTestNotification = true
        )
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val notificationScheduler: PrayerNotificationScheduler? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrayerViewModel(preferencesRepository, notificationScheduler) as T
        }
    }
}
