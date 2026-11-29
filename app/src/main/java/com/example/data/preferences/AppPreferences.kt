package com.example.data.preferences

import com.example.data.prayer.AsrMethod
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.CityCatalog
import com.example.data.prayer.CityLocation
import com.example.data.prayer.PrayerName
import com.example.ui.theme.AccentStyle
import com.example.ui.theme.ThemeMode
import java.util.TimeZone

enum class FiqhSchool(val label: String, val subtitle: String) {
    GENERAL("General / Not Specified", "Default • No specific school selected"),
    HANAFI("Hanafi", "Imam Abu Hanifa"),
    SHAFII("Shafi'i", "Imam Al-Shafi'i"),
    MALIKI("Maliki", "Imam Malik"),
    HANBALI("Hanbali", "Imam Ahmad ibn Hanbal"),
    SHIA_JAFARI("Shia (Jafari)", "Imam Ja'far al-Sadiq")
}

enum class LocationSource {
    CATALOG_CITY,
    DEVICE_GPS,
    MANUAL_CUSTOM
}

data class AppPreferences(
    val userName: String = "Guest",
    val fiqhSchool: FiqhSchool = FiqhSchool.GENERAL,
    val dailyDhikrGoal: Int = 100,
    val dailyDhikrCount: Int = 0,
    val dailyDhikrDateKey: String = "",
    val dailyDhikrHistory: Map<String, Int> = emptyMap(),
    val themeMode: ThemeMode = ThemeMode.CREAM_GOLD,
    val accentStyle: AccentStyle = AccentStyle.WARM_GOLD,
    val arabicFontSizeSp: Float = 28f,
    val showTranslation: Boolean = true,
    val showPashtoTranslation: Boolean = true,
    val showUrduTranslation: Boolean = true,
    val showTransliteration: Boolean = false,
    val hapticEnabled: Boolean = true,
    val tasbeehSoundEnabled: Boolean = false,
    val tasbeehCount: Int = 0,
    val tasbeehTarget: Int = 33,
    val tasbeehLifetimeCount: Long = 0L,
    val selectedDhikrId: String = "subhanallah",
    val selectedCityId: String = "makkah",
    val customTimezoneId: String = "Asia/Riyadh",
    val useCustomLocation: Boolean = false,
    val locationSource: LocationSource = LocationSource.CATALOG_CITY,
    val customLocationName: String = "",
    val customLocationCountry: String = "",
    val customLatitude: Double? = null,
    val customLongitude: Double? = null,
    val hasAutoLocationAttempted: Boolean = false,
    val preferredQariId: String = "alafasy",
    val worldClockCityIds: List<String> = listOf("makkah", "istanbul", "london", "newyork", "karachi", "kualalumpur"),
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMethod: AsrMethod = AsrMethod.STANDARD,
    val use24HourFormat: Boolean = false,
    val prayerNotificationsEnabled: Boolean = true,
    val enabledPrayerNotifications: Set<PrayerName> = setOf(
        PrayerName.FAJR,
        PrayerName.DHUHR,
        PrayerName.ASR,
        PrayerName.MAGHRIB,
        PrayerName.ISHA
    ),
    val prayerReminderOffsetMinutes: Int = 0,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val bookmarkedSurahs: Set<Int> = setOf(1, 36, 67, 112),
    val bookmarkedAyahs: List<AyahBookmark> = emptyList()
) {
    fun resolveActiveLocation(): CityLocation {
        if (useCustomLocation &&
            customLocationName.isNotBlank() &&
            customLatitude != null &&
            customLongitude != null
        ) {
            return CityLocation(
                id = if (locationSource == LocationSource.DEVICE_GPS) "device_gps" else "custom_location",
                name = customLocationName,
                country = customLocationCountry.ifBlank { "Custom Coordinates" },
                latitude = customLatitude,
                longitude = customLongitude,
                timeZoneId = customTimezoneId.ifBlank { TimeZone.getDefault().id }
            )
        }
        return CityCatalog.findById(selectedCityId)
    }
}

data class AyahBookmark(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahTransliteration: String,
    val surahArabicName: String,
    val arabicText: String,
    val englishText: String = "",
    val urduText: String = "",
    val pashtoText: String = "",
    val savedAtMillis: Long = 0L
) {
    val key: String get() = "$surahNumber:$ayahNumber"
}
