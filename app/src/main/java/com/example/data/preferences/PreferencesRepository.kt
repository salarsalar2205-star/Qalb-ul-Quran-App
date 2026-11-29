package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.prayer.AsrMethod
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.CityCatalog
import com.example.data.prayer.PrayerName
import com.example.ui.theme.AccentStyle
import com.example.ui.theme.ThemeMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DailyDhikrDaySummary(
    val dateKey: String,
    val displayLabel: String,
    val count: Int,
    val goal: Int,
    val isToday: Boolean
) {
    val goalReached: Boolean get() = count >= goal.coerceAtLeast(1)
    val progress: Float get() = (count.coerceAtLeast(0).toFloat() / goal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "qalb_ul_quran_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val FIQH_SCHOOL = stringPreferencesKey("fiqh_school")
        val DAILY_DHIKR_GOAL = intPreferencesKey("daily_dhikr_goal")
        val DAILY_DHIKR_COUNT = intPreferencesKey("daily_dhikr_count")
        val DAILY_DHIKR_DATE = stringPreferencesKey("daily_dhikr_date")
        val DAILY_DHIKR_HISTORY = stringSetPreferencesKey("daily_dhikr_history")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_STYLE = stringPreferencesKey("accent_style")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_PASHTO_TRANSLATION = booleanPreferencesKey("show_pashto_translation")
        val SHOW_URDU_TRANSLATION = booleanPreferencesKey("show_urdu_translation")
        val SHOW_TRANSLITERATION = booleanPreferencesKey("show_transliteration")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val TASBEEH_SOUND_ENABLED = booleanPreferencesKey("tasbeeh_sound_enabled")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_TARGET = intPreferencesKey("tasbeeh_target")
        val TASBEEH_LIFETIME = longPreferencesKey("tasbeeh_lifetime")
        val SELECTED_DHIKR = stringPreferencesKey("selected_dhikr")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val CUSTOM_TIMEZONE = stringPreferencesKey("custom_timezone")
        val USE_CUSTOM_LOCATION = booleanPreferencesKey("use_custom_location")
        val LOCATION_SOURCE = stringPreferencesKey("location_source")
        val CUSTOM_LOCATION_NAME = stringPreferencesKey("custom_location_name")
        val CUSTOM_LOCATION_COUNTRY = stringPreferencesKey("custom_location_country")
        val CUSTOM_LATITUDE = doublePreferencesKey("custom_latitude")
        val CUSTOM_LONGITUDE = doublePreferencesKey("custom_longitude")
        val AUTO_LOCATION_ATTEMPTED = booleanPreferencesKey("auto_location_attempted")
        val PREFERRED_QARI = stringPreferencesKey("preferred_qari")
        val WORLD_CLOCK_CITIES = stringPreferencesKey("world_clock_cities")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val PRAYER_NOTIFICATIONS_ENABLED = booleanPreferencesKey("prayer_notifications_enabled")
        val ENABLED_PRAYER_NOTIFICATIONS = stringSetPreferencesKey("enabled_prayer_notifications")
        val PRAYER_REMINDER_OFFSET_MINUTES = intPreferencesKey("prayer_reminder_offset_minutes")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val BOOKMARKED_SURAHS = stringSetPreferencesKey("bookmarked_surahs")
        val BOOKMARKED_AYAHS_JSON = stringPreferencesKey("bookmarked_ayahs_json")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val cityId = prefs[Keys.SELECTED_CITY] ?: "makkah"
        val city = CityCatalog.findById(cityId)
        val rawWorldCities = prefs[Keys.WORLD_CLOCK_CITIES]
        val worldCities = rawWorldCities
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf("makkah", "istanbul", "london", "newyork", "karachi", "kualalumpur")

        val todayKey = currentDayKey()
        val storedDailyDate = prefs[Keys.DAILY_DHIKR_DATE] ?: ""
        val storedDailyCount = prefs[Keys.DAILY_DHIKR_COUNT] ?: 0
        val effectiveDailyCount = resolveDailyCount(storedDailyCount, storedDailyDate, todayKey)
        val recentKeys = recentSevenDayKeys().toSet()
        val parsedHistory = parseHistorySet(prefs[Keys.DAILY_DHIKR_HISTORY])
            .filterKeys { it in recentKeys }
            .toMutableMap()
        if (effectiveDailyCount > 0 || todayKey in parsedHistory) {
            parsedHistory[todayKey] = effectiveDailyCount
        }

        AppPreferences(
            userName = prefs[Keys.USER_NAME]?.trim()?.ifEmpty { "Guest" } ?: "Guest",
            fiqhSchool = prefs[Keys.FIQH_SCHOOL]?.let { name ->
                FiqhSchool.entries.find { it.name == name }
            } ?: FiqhSchool.GENERAL,
            dailyDhikrGoal = prefs[Keys.DAILY_DHIKR_GOAL] ?: 100,
            dailyDhikrCount = effectiveDailyCount,
            dailyDhikrDateKey = if (storedDailyDate == todayKey) storedDailyDate else todayKey,
            dailyDhikrHistory = parsedHistory,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                ThemeMode.entries.find { it.name == name }
            } ?: ThemeMode.CREAM_GOLD,
            accentStyle = prefs[Keys.ACCENT_STYLE]?.let { name ->
                AccentStyle.entries.find { it.name == name }
            } ?: AccentStyle.WARM_GOLD,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            showPashtoTranslation = prefs[Keys.SHOW_PASHTO_TRANSLATION] ?: true,
            showUrduTranslation = prefs[Keys.SHOW_URDU_TRANSLATION] ?: true,
            showTransliteration = prefs[Keys.SHOW_TRANSLITERATION] ?: false,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            tasbeehSoundEnabled = prefs[Keys.TASBEEH_SOUND_ENABLED] ?: false,
            tasbeehCount = prefs[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehTarget = prefs[Keys.TASBEEH_TARGET] ?: 33,
            tasbeehLifetimeCount = prefs[Keys.TASBEEH_LIFETIME] ?: 0L,
            selectedDhikrId = prefs[Keys.SELECTED_DHIKR] ?: "subhanallah",
            selectedCityId = cityId,
            customTimezoneId = prefs[Keys.CUSTOM_TIMEZONE] ?: city.timeZoneId,
            useCustomLocation = prefs[Keys.USE_CUSTOM_LOCATION] ?: false,
            locationSource = prefs[Keys.LOCATION_SOURCE]?.let { name ->
                LocationSource.entries.find { it.name == name }
            } ?: LocationSource.CATALOG_CITY,
            customLocationName = prefs[Keys.CUSTOM_LOCATION_NAME] ?: "",
            customLocationCountry = prefs[Keys.CUSTOM_LOCATION_COUNTRY] ?: "",
            customLatitude = prefs[Keys.CUSTOM_LATITUDE],
            customLongitude = prefs[Keys.CUSTOM_LONGITUDE],
            hasAutoLocationAttempted = prefs[Keys.AUTO_LOCATION_ATTEMPTED] ?: false,
            preferredQariId = prefs[Keys.PREFERRED_QARI] ?: "alafasy",
            worldClockCityIds = worldCities,
            calculationMethod = prefs[Keys.CALCULATION_METHOD]?.let { name ->
                CalculationMethod.entries.find { it.name == name }
            } ?: CalculationMethod.UMM_AL_QURA,
            asrMethod = prefs[Keys.ASR_METHOD]?.let { name ->
                AsrMethod.entries.find { it.name == name }
            } ?: AsrMethod.STANDARD,
            use24HourFormat = prefs[Keys.USE_24_HOUR] ?: false,
            prayerNotificationsEnabled = prefs[Keys.PRAYER_NOTIFICATIONS_ENABLED] ?: true,
            enabledPrayerNotifications = prefs[Keys.ENABLED_PRAYER_NOTIFICATIONS]
                ?.mapNotNull { name -> PrayerName.entries.find { it.name == name && it.isFard } }
                ?.toSet()
                ?: DEFAULT_FARD_PRAYERS,
            prayerReminderOffsetMinutes = prefs[Keys.PRAYER_REMINDER_OFFSET_MINUTES] ?: 0,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            bookmarkedSurahs = prefs[Keys.BOOKMARKED_SURAHS]?.mapNotNull { it.toIntOrNull() }?.toSet()
                ?: setOf(1, 36, 67, 112),
            bookmarkedAyahs = parseAyahBookmarksJson(prefs[Keys.BOOKMARKED_AYAHS_JSON])
        )
    }

    suspend fun updateUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifEmpty { "Guest" } }
    }

    suspend fun updateFiqhSchool(school: FiqhSchool) {
        context.dataStore.edit { it[Keys.FIQH_SCHOOL] = school.name }
    }

    suspend fun updateDailyDhikrGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_DHIKR_GOAL] = goal.coerceIn(1, 99999) }
    }

    suspend fun resetDailyDhikrCount() {
        val todayKey = currentDayKey()
        val allowedKeys = recentSevenDayKeys().toSet()
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_DHIKR_COUNT] = 0
            prefs[Keys.DAILY_DHIKR_DATE] = todayKey
            val updatedHistory = parseHistorySet(prefs[Keys.DAILY_DHIKR_HISTORY]).toMutableMap()
            updatedHistory[todayKey] = 0
            prefs[Keys.DAILY_DHIKR_HISTORY] = serializeHistoryMap(updatedHistory, allowedKeys)
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateAccentStyle(style: AccentStyle) {
        context.dataStore.edit { it[Keys.ACCENT_STYLE] = style.name }
    }

    suspend fun updateArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 38f) }
    }

    suspend fun updateShowTranslation(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun updateShowPashtoTranslation(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_PASHTO_TRANSLATION] = show }
    }

    suspend fun updateShowUrduTranslation(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_URDU_TRANSLATION] = show }
    }

    suspend fun updateTranslationLanguages(showUrdu: Boolean, showPashto: Boolean) {
        context.dataStore.edit {
            it[Keys.SHOW_URDU_TRANSLATION] = showUrdu
            it[Keys.SHOW_PASHTO_TRANSLATION] = showPashto
        }
    }

    suspend fun updateShowTransliteration(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLITERATION] = show }
    }

    suspend fun updateHapticEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun updateTasbeehSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TASBEEH_SOUND_ENABLED] = enabled }
    }

    suspend fun updateTasbeehState(count: Int, lifetime: Long, incrementDailyBy: Int = 0) {
        val todayKey = currentDayKey()
        val allowedKeys = recentSevenDayKeys().toSet()
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_COUNT] = count
            prefs[Keys.TASBEEH_LIFETIME] = lifetime
            if (incrementDailyBy > 0) {
                val existingDate = prefs[Keys.DAILY_DHIKR_DATE] ?: ""
                val existingCount = prefs[Keys.DAILY_DHIKR_COUNT] ?: 0
                val baseDaily = resolveDailyCount(existingCount, existingDate, todayKey)
                val nextDaily = baseDaily + incrementDailyBy
                prefs[Keys.DAILY_DHIKR_COUNT] = nextDaily
                prefs[Keys.DAILY_DHIKR_DATE] = todayKey

                val updatedHistory = parseHistorySet(prefs[Keys.DAILY_DHIKR_HISTORY]).toMutableMap()
                updatedHistory[todayKey] = nextDaily
                prefs[Keys.DAILY_DHIKR_HISTORY] = serializeHistoryMap(updatedHistory, allowedKeys)
            }
        }
    }

    suspend fun updateTasbeehTarget(target: Int) {
        context.dataStore.edit { it[Keys.TASBEEH_TARGET] = target.coerceIn(1, 99999) }
    }

    suspend fun updateSelectedDhikr(dhikrId: String) {
        context.dataStore.edit {
            it[Keys.SELECTED_DHIKR] = dhikrId
            it[Keys.TASBEEH_COUNT] = 0
        }
    }

    suspend fun updateSelectedCity(cityId: String) {
        val city = CityCatalog.findById(cityId)
        context.dataStore.edit {
            it[Keys.SELECTED_CITY] = city.id
            it[Keys.CUSTOM_TIMEZONE] = city.timeZoneId
            it[Keys.USE_CUSTOM_LOCATION] = false
            it[Keys.LOCATION_SOURCE] = LocationSource.CATALOG_CITY.name
            it[Keys.AUTO_LOCATION_ATTEMPTED] = true
        }
    }

    suspend fun updateCustomLocation(
        name: String,
        country: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        source: LocationSource
    ) {
        context.dataStore.edit {
            it[Keys.USE_CUSTOM_LOCATION] = true
            it[Keys.LOCATION_SOURCE] = source.name
            it[Keys.CUSTOM_LOCATION_NAME] = name.trim().ifBlank { "Custom Location" }
            it[Keys.CUSTOM_LOCATION_COUNTRY] = country.trim().ifBlank { "Custom Coordinates" }
            it[Keys.CUSTOM_LATITUDE] = latitude.coerceIn(-90.0, 90.0)
            it[Keys.CUSTOM_LONGITUDE] = longitude.coerceIn(-180.0, 180.0)
            it[Keys.CUSTOM_TIMEZONE] = timeZoneId.ifBlank { java.util.TimeZone.getDefault().id }
            it[Keys.AUTO_LOCATION_ATTEMPTED] = true
        }
    }

    suspend fun markAutoLocationAttempted() {
        context.dataStore.edit {
            it[Keys.AUTO_LOCATION_ATTEMPTED] = true
        }
    }

    suspend fun updateCustomTimezone(timeZoneId: String) {
        context.dataStore.edit { it[Keys.CUSTOM_TIMEZONE] = timeZoneId }
    }

    suspend fun updatePreferredQari(qariId: String) {
        context.dataStore.edit { it[Keys.PREFERRED_QARI] = qariId }
    }

    suspend fun toggleWorldClockCity(cityId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WORLD_CLOCK_CITIES]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toMutableList()
                ?: mutableListOf("makkah", "istanbul", "london", "newyork", "karachi", "kualalumpur")
            if (current.contains(cityId)) {
                if (current.size > 1) current.remove(cityId)
            } else {
                current.add(cityId)
            }
            prefs[Keys.WORLD_CLOCK_CITIES] = current.joinToString(",")
        }
    }

    suspend fun updateCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALCULATION_METHOD] = method.name }
    }

    suspend fun updateAsrMethod(method: AsrMethod) {
        context.dataStore.edit { it[Keys.ASR_METHOD] = method.name }
    }

    suspend fun updateUse24HourFormat(use24Hour: Boolean) {
        context.dataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun updatePrayerNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRAYER_NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun togglePrayerNotification(prayer: PrayerName) {
        if (!prayer.isFard) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_PRAYER_NOTIFICATIONS]
                ?.mapNotNull { name -> PrayerName.entries.find { it.name == name && it.isFard } }
                ?.toMutableSet()
                ?: DEFAULT_FARD_PRAYERS.toMutableSet()
            if (current.contains(prayer)) {
                current.remove(prayer)
            } else {
                current.add(prayer)
            }
            prefs[Keys.ENABLED_PRAYER_NOTIFICATIONS] = current.map { it.name }.toSet()
        }
    }

    suspend fun updatePrayerReminderOffsetMinutes(offsetMinutes: Int) {
        context.dataStore.edit { it[Keys.PRAYER_REMINDER_OFFSET_MINUTES] = offsetMinutes.coerceIn(0, 30) }
    }

    suspend fun updateLastRead(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = surahNumber
            it[Keys.LAST_READ_AYAH] = ayahNumber
        }
    }

    suspend fun toggleBookmark(surahNumber: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_SURAHS]?.toMutableSet()
                ?: mutableSetOf("1", "36", "67", "112")
            val key = surahNumber.toString()
            if (current.contains(key)) current.remove(key) else current.add(key)
            prefs[Keys.BOOKMARKED_SURAHS] = current
        }
    }

    suspend fun toggleAyahBookmark(bookmark: AyahBookmark) {
        context.dataStore.edit { prefs ->
            val current = parseAyahBookmarksJson(prefs[Keys.BOOKMARKED_AYAHS_JSON])
            val updated = toggleAyahBookmarkInList(current, bookmark)
            prefs[Keys.BOOKMARKED_AYAHS_JSON] = serializeAyahBookmarksJson(updated)
        }
    }

    suspend fun removeAyahBookmark(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit { prefs ->
            val current = parseAyahBookmarksJson(prefs[Keys.BOOKMARKED_AYAHS_JSON])
            val updated = current.filterNot {
                it.surahNumber == surahNumber && it.ayahNumber == ayahNumber
            }
            prefs[Keys.BOOKMARKED_AYAHS_JSON] = serializeAyahBookmarksJson(updated)
        }
    }

    companion object {
        private val moshi: Moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        private val bookmarkListType = Types.newParameterizedType(
            List::class.java,
            AyahBookmark::class.java
        )
        private val bookmarkListAdapter = moshi.adapter<List<AyahBookmark>>(bookmarkListType)

        fun parseAyahBookmarksJson(raw: String?): List<AyahBookmark> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                bookmarkListAdapter.fromJson(raw).orEmpty()
            }.getOrDefault(emptyList())
        }

        fun serializeAyahBookmarksJson(bookmarks: List<AyahBookmark>): String {
            return runCatching {
                bookmarkListAdapter.toJson(bookmarks)
            }.getOrDefault("[]")
        }

        fun toggleAyahBookmarkInList(
            current: List<AyahBookmark>,
            target: AyahBookmark
        ): List<AyahBookmark> {
            val exists = current.any {
                it.surahNumber == target.surahNumber && it.ayahNumber == target.ayahNumber
            }
            return if (exists) {
                current.filterNot {
                    it.surahNumber == target.surahNumber && it.ayahNumber == target.ayahNumber
                }
            } else {
                listOf(target) + current
            }
        }
        val DEFAULT_FARD_PRAYERS: Set<PrayerName> = setOf(
            PrayerName.FAJR,
            PrayerName.DHUHR,
            PrayerName.ASR,
            PrayerName.MAGHRIB,
            PrayerName.ISHA
        )

        fun currentDayKey(nowMillis: Long = System.currentTimeMillis()): String {
            val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            val day = cal.get(Calendar.DAY_OF_MONTH)
            return "%04d-%02d-%02d".format(Locale.US, year, month, day)
        }

        fun resolveDailyCount(storedCount: Int, storedDateKey: String, todayKey: String): Int {
            return if (storedDateKey == todayKey) storedCount.coerceAtLeast(0) else 0
        }

        fun recentSevenDayKeys(nowMillis: Long = System.currentTimeMillis()): List<String> {
            val baseCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
            return (0 until 7).map { offset ->
                val dayCal = (baseCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -offset)
                }
                currentDayKey(dayCal.timeInMillis)
            }
        }

        fun parseHistorySet(raw: Set<String>?): Map<String, Int> {
            if (raw.isNullOrEmpty()) return emptyMap()
            return raw.mapNotNull { entry ->
                val idx = entry.indexOf('|')
                if (idx <= 0) return@mapNotNull null
                val dateKey = entry.substring(0, idx).trim()
                val count = entry.substring(idx + 1).trim().toIntOrNull() ?: return@mapNotNull null
                if (dateKey.isEmpty()) null else dateKey to count.coerceAtLeast(0)
            }.toMap()
        }

        fun serializeHistoryMap(history: Map<String, Int>, allowedKeys: Set<String>): Set<String> {
            return history
                .filterKeys { it in allowedKeys }
                .map { (dateKey, count) -> "$dateKey|${count.coerceAtLeast(0)}" }
                .toSet()
        }

        fun buildSevenDayHistory(
            history: Map<String, Int>,
            todayCount: Int,
            dailyGoal: Int,
            nowMillis: Long = System.currentTimeMillis()
        ): List<DailyDhikrDaySummary> {
            val baseCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val dateFormatter = SimpleDateFormat("EEE, MMM d", Locale.US)
            val safeGoal = dailyGoal.coerceAtLeast(1)

            return (0 until 7).map { offset ->
                val dayCal = (baseCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -offset)
                }
                val dateKey = currentDayKey(dayCal.timeInMillis)
                val label = when (offset) {
                    0 -> "Today"
                    1 -> "Yesterday"
                    else -> dateFormatter.format(dayCal.time)
                }
                val count = if (offset == 0) {
                    todayCount.coerceAtLeast(0)
                } else {
                    (history[dateKey] ?: 0).coerceAtLeast(0)
                }
                DailyDhikrDaySummary(
                    dateKey = dateKey,
                    displayLabel = label,
                    count = count,
                    goal = safeGoal,
                    isToday = offset == 0
                )
            }
        }
    }
}
