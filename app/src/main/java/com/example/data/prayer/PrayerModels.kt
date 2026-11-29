package com.example.data.prayer

enum class CalculationMethod(
    val displayName: String,
    val shortName: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    UMM_AL_QURA("Umm al-Qura University, Makkah", "Umm al-Qura", 18.5, null, 90),
    MWL("Muslim World League", "MWL", 18.0, 17.0),
    ISNA("Islamic Society of North America", "ISNA", 15.0, 15.0),
    EGYPTIAN("Egyptian General Authority", "Egyptian", 19.5, 17.5),
    KARACHI("University of Islamic Sciences, Karachi", "Karachi", 18.0, 18.0)
}

enum class AsrMethod(val displayName: String, val shadowFactor: Int) {
    STANDARD("Standard (Shafi, Maliki, Hanbali)", 1),
    HANAFI("Hanafi", 2)
}

enum class PrayerName(val displayName: String, val arabicName: String, val isFard: Boolean = true) {
    FAJR("Fajr", "الفجر", true),
    SUNRISE("Sunrise", "الشروق", false),
    DHUHR("Dhuhr", "الظهر", true),
    ASR("Asr", "العصر", true),
    MAGHRIB("Maghrib", "المغرب", true),
    ISHA("Isha", "العشاء", true)
}

data class CityLocation(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class PrayerTimeEntry(
    val prayer: PrayerName,
    val hour: Int,
    val minute: Int,
    val epochMillis: Long,
    val formattedTime: String,
    val isNext: Boolean = false
)

data class DailyPrayerSchedule(
    val city: CityLocation,
    val gregorianDateText: String,
    val hijriDateText: String,
    val entries: List<PrayerTimeEntry>,
    val nextPrayer: PrayerTimeEntry?,
    val countdownText: String
)
