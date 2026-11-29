package com.example

import com.example.data.prayer.AsrMethod
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.CityCatalog
import com.example.data.prayer.PrayerName
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.preferences.AppPreferences
import com.example.data.quran.BundledSurahs
import com.example.data.quran.DailyQuotesCatalog
import com.example.data.quran.QariCatalog
import com.example.data.quran.SurahCatalog
import com.example.notifications.PrayerNotificationScheduler
import com.example.ui.tasbeeh.TasbeehViewModel
import com.example.ui.theme.ThemeMode
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun surahCatalog_containsAll114SurahsInOrder() {
    assertEquals(114, SurahCatalog.allSurahs.size)
    assertEquals(1, SurahCatalog.allSurahs.first().number)
    assertEquals("Al-Fatihah", SurahCatalog.allSurahs.first().transliteration)
    assertEquals(114, SurahCatalog.allSurahs.last().number)
    assertEquals("An-Nas", SurahCatalog.allSurahs.last().transliteration)
  }

  @Test
  fun bundledSurahs_fatihaAndIkhlasHaveCompleteVerses() {
    val fatiha = BundledSurahs.getCompleteBundled(1)
    assertNotNull(fatiha)
    assertEquals(7, fatiha!!.size)

    val ikhlas = BundledSurahs.getCompleteBundled(112)
    assertNotNull(ikhlas)
    assertEquals(4, ikhlas!!.size)
  }

  @Test
  fun qariCatalog_computesGlobalAyahNumbersAndUrls() {
    assertEquals(1, QariCatalog.computeGlobalAyahNumber(1, 1))
    assertEquals(8, QariCatalog.computeGlobalAyahNumber(2, 1))
    assertEquals(6236, QariCatalog.computeGlobalAyahNumber(114, 6))

    val alafasy = QariCatalog.findById("alafasy")
    assertEquals(
      "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/1.mp3",
      QariCatalog.surahAudioUrl(alafasy, 1)
    )
    assertEquals(
      "https://cdn.islamic.network/quran/audio/128/ar.alafasy/8.mp3",
      QariCatalog.ayahAudioUrl(alafasy, 2, 1)
    )
  }

  @Test
  fun defaultPreferences_useCreamAndGoldTheme() {
    val defaults = AppPreferences()
    assertEquals(ThemeMode.CREAM_GOLD, defaults.themeMode)
    assertEquals("Guest", defaults.userName)
  }

  @Test
  fun prayerCalculator_producesOrderedPrayerScheduleAndValidQibla() {
    val london = CityCatalog.findById("london")
    val schedule = PrayerTimesCalculator.calculateSchedule(
      city = london,
      method = CalculationMethod.MWL,
      asrMethod = AsrMethod.STANDARD,
      use24HourFormat = true
    )
    assertEquals(6, schedule.entries.size)
    for (i in 0 until schedule.entries.size - 1) {
      assertTrue(schedule.entries[i].epochMillis < schedule.entries[i + 1].epochMillis)
    }
    val bearing = PrayerTimesCalculator.calculateQiblaBearingDegrees(london.latitude, london.longitude)
    assertTrue("London Qibla should be ~119 deg SE", bearing in 115f..125f)
  }

  @Test
  fun dailyQuotesCatalog_has30QuotesWithPashtoAndCyclesByDayOfYear() {
    assertEquals(30, DailyQuotesCatalog.quotes.size)
    DailyQuotesCatalog.quotes.forEach { quote ->
      assertTrue(quote.arabicText.isNotBlank())
      assertTrue(quote.pashtoTranslation.isNotBlank())
      assertTrue(quote.reference.isNotBlank())
    }
    val day1 = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 1, 12, 0, 0) }
    val day31 = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 31, 12, 0, 0) }
    assertEquals(DailyQuotesCatalog.quotes.first().id, DailyQuotesCatalog.quoteForToday(day1.timeInMillis).id)
    assertEquals(DailyQuotesCatalog.quotes.first().id, DailyQuotesCatalog.quoteForToday(day31.timeInMillis).id)
  }

  @Test
  fun pashtoAndUrduTranslations_areEnabledByDefaultAndIncludedInBundledSurahs() {
    val defaults = AppPreferences()
    assertTrue(defaults.showPashtoTranslation)
    assertTrue(defaults.showUrduTranslation)
    assertTrue(defaults.showTranslation)

    listOf(1, 103, 108, 112, 113, 114).forEach { surahNum ->
      val surah = BundledSurahs.getCompleteBundled(surahNum)
      assertNotNull(surah)
      assertTrue("Surah $surahNum should include Pashto text", surah!!.all { it.pashtoText.isNotBlank() })
      assertTrue("Surah $surahNum should include Urdu text", surah.all { it.urduText.isNotBlank() })
    }
  }

  @Test
  fun prayerNotificationScheduler_computesFutureAlarmsForAllFiveFardPrayers() {
    val city = CityCatalog.findById("karachi")
    val nowMillis = 1_764_100_000_000L // fixed deterministic timestamp
    val prefs = AppPreferences(
      selectedCityId = city.id,
      prayerNotificationsEnabled = true,
      prayerReminderOffsetMinutes = 10
    )

    val alarms = PrayerNotificationScheduler.computeUpcomingAlarms(
      city = city,
      prefs = prefs,
      nowMillis = nowMillis
    )

    assertEquals(5, alarms.size)
    assertEquals(
      setOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA),
      alarms.map { it.prayer }.toSet()
    )
    alarms.forEach { spec ->
      assertTrue("Trigger must be strictly in the future", spec.triggerAtMillis > nowMillis)
      assertEquals(city.name, spec.cityName)
      assertEquals(600_000L, spec.prayerTimeMillis - spec.triggerAtMillis)
    }

    val disabledAlarms = PrayerNotificationScheduler.computeUpcomingAlarms(
      city = city,
      prefs = prefs.copy(prayerNotificationsEnabled = false),
      nowMillis = nowMillis
    )
    assertTrue(disabledAlarms.isEmpty())
  }

  @Test
  fun tasbeehMilestones_triggerAt33_66_100_andCustomTargetCompletion() {
    assertTrue(AppPreferences().hapticEnabled)
    assertFalse(TasbeehViewModel.isMilestoneCount(0, 33))
    assertFalse(TasbeehViewModel.isMilestoneCount(1, 100))
    assertTrue(TasbeehViewModel.isMilestoneCount(33, 100))
    assertTrue(TasbeehViewModel.isMilestoneCount(66, 100))
    assertTrue(TasbeehViewModel.isMilestoneCount(100, 100))
    assertTrue(TasbeehViewModel.isMilestoneCount(50, 50))
    assertFalse(TasbeehViewModel.isMilestoneCount(49, 50))
  }

  @Test
  fun dailyDhikrGoal_resetsOnNewDayAndComputesBoundedProgress() {
    val nov25 = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 25, 20, 35, 0) }
    val nov26 = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 26, 0, 5, 0) }
    val key25 = com.example.data.preferences.PreferencesRepository.currentDayKey(nov25.timeInMillis)
    val key26 = com.example.data.preferences.PreferencesRepository.currentDayKey(nov26.timeInMillis)

    assertEquals("2026-11-25", key25)
    assertEquals("2026-11-26", key26)
    assertEquals(45, com.example.data.preferences.PreferencesRepository.resolveDailyCount(45, key25, key25))
    assertEquals(0, com.example.data.preferences.PreferencesRepository.resolveDailyCount(45, key25, key26))

    assertEquals(0f, TasbeehViewModel.computeDailyGoalProgress(0, 100), 0.001f)
    assertEquals(0.45f, TasbeehViewModel.computeDailyGoalProgress(45, 100), 0.001f)
    assertEquals(1f, TasbeehViewModel.computeDailyGoalProgress(150, 100), 0.001f)
  }

  @Test
  fun tasbeehSoundFeedback_defaultOffAndSynthesizesSubtleWaveforms() {
    assertFalse(AppPreferences().tasbeehSoundEnabled)
    val clickPcm = com.example.ui.tasbeeh.TasbeehSoundPlayer.generateSoftClickPcm()
    val milestonePcm = com.example.ui.tasbeeh.TasbeehSoundPlayer.generateMilestoneChimePcm()

    assertTrue(clickPcm.isNotEmpty())
    assertTrue(milestonePcm.size > clickPcm.size)
    // Verify subtle peak amplitude well below harsh clipping (< 30% of full scale)
    val clickPeak = clickPcm.maxOf { kotlin.math.abs(it.toInt()) }
    val milestonePeak = milestonePcm.maxOf { kotlin.math.abs(it.toInt()) }
    assertTrue(clickPeak in 1000..9000)
    assertTrue(milestonePeak in 1000..10000)
  }

  @Test
  fun dailyDhikrHistory_tracksLastSevenDaysPrunesOlderAndFormatsLabels() {
    val nov25 = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 25, 20, 45, 0) }
    val keys = com.example.data.preferences.PreferencesRepository.recentSevenDayKeys(nov25.timeInMillis)
    assertEquals(7, keys.size)
    assertEquals("2026-11-25", keys.first())
    assertEquals("2026-11-19", keys.last())

    val rawMap = mapOf(
      "2026-11-25" to 120,
      "2026-11-24" to 100,
      "2026-11-22" to 66,
      "2026-11-10" to 500 // older than 7 days -> should be pruned
    )
    val serialized = com.example.data.preferences.PreferencesRepository.serializeHistoryMap(rawMap, keys.toSet())
    val parsed = com.example.data.preferences.PreferencesRepository.parseHistorySet(serialized)
    assertFalse(parsed.containsKey("2026-11-10"))
    assertEquals(100, parsed["2026-11-24"])

    val summary = com.example.data.preferences.PreferencesRepository.buildSevenDayHistory(
      history = parsed,
      todayCount = 120,
      dailyGoal = 100,
      nowMillis = nov25.timeInMillis
    )
    assertEquals(7, summary.size)
    assertEquals("Today", summary[0].displayLabel)
    assertEquals(120, summary[0].count)
    assertTrue(summary[0].goalReached)
    assertEquals("Yesterday", summary[1].displayLabel)
    assertEquals(100, summary[1].count)
    assertTrue(summary[1].goalReached)
    assertEquals(66, summary[3].count)
    assertFalse(summary[3].goalReached)
    assertEquals(0, summary[6].count)
  }

  @Test
  fun ayahBookmarks_serializeParseAndTogglePersistently() {
    val ayah1 = com.example.data.preferences.AyahBookmark(
      surahNumber = 2,
      ayahNumber = 255,
      surahTransliteration = "Al-Baqarah",
      surahArabicName = "البقرة",
      arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
      englishText = "Allah - there is no deity except Him, the Ever-Living, the Sustainer.",
      urduText = "اللہ (وہ معبود برحق ہے کہ) اس کے سوا کوئی عبادت کے لائق نہیں",
      pashtoText = "الله هغه ذات دی چې له ده پرته بل د عبادت وړ نشته",
      savedAtMillis = 1764100000000L
    )
    val ayah2 = com.example.data.preferences.AyahBookmark(
      surahNumber = 1,
      ayahNumber = 1,
      surahTransliteration = "Al-Fatihah",
      surahArabicName = "الفاتحة",
      arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
      savedAtMillis = 1764100005000L
    )

    val addedFirst = com.example.data.preferences.PreferencesRepository.toggleAyahBookmarkInList(emptyList(), ayah1)
    val addedBoth = com.example.data.preferences.PreferencesRepository.toggleAyahBookmarkInList(addedFirst, ayah2)
    assertEquals(2, addedBoth.size)
    assertEquals("1:1", addedBoth.first().key)

    val json = com.example.data.preferences.PreferencesRepository.serializeAyahBookmarksJson(addedBoth)
    val restored = com.example.data.preferences.PreferencesRepository.parseAyahBookmarksJson(json)
    assertEquals(addedBoth, restored)

    val removedOne = com.example.data.preferences.PreferencesRepository.toggleAyahBookmarkInList(restored, ayah1)
    assertEquals(1, removedOne.size)
    assertEquals("1:1", removedOne.first().key)
  }

  @Test
  fun offlineMode_audioShowsFriendlyMessageAndQuranFallbackAvailable() {
    val controller = com.example.ui.quran.QuranAudioController(
      scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined),
      isOnlineProvider = { false }
    )
    controller.playSurah(1, QariCatalog.reciters.first())
    assertEquals(com.example.ui.quran.PlaybackStatus.ERROR, controller.audioState.value.status)
    assertEquals(
      com.example.ui.quran.QuranAudioController.OFFLINE_AUDIO_MESSAGE,
      controller.audioState.value.statusMessage
    )

    val fallback = BundledSurahs.getOfflineFallback(36)
    assertTrue("Yasin offline fallback should include verses", fallback.ayahs.isNotEmpty())
  }

  @Test
  fun quranRepository_persistsDirectorySeedsBundledAndCachesAll114Offline() = kotlinx.coroutines.runBlocking {
    val tempDir = java.nio.file.Files.createTempDirectory("quran_cache_test").toFile()
    try {
      var online = true
      var apiCallCount = 0
      val fakeApi = object : com.example.data.quran.AlQuranApi {
        override suspend fun getFullQuranEdition(edition: String): com.example.data.quran.AlQuranFullResponse {
          apiCallCount++
          val surahs = (1..114).map { num ->
            com.example.data.quran.AlQuranFullSurahDto(
              number = num,
              ayahs = listOf(
                com.example.data.quran.AlQuranAyahDto(
                  numberInSurah = 1,
                  text = "$edition-surah-$num-ayah-1"
                )
              )
            )
          }
          return com.example.data.quran.AlQuranFullResponse(
            code = 200,
            status = "OK",
            data = com.example.data.quran.AlQuranFullData(surahs = surahs)
          )
        }

        override suspend fun getSurahWithTranslations(surahNumber: Int) =
          throw java.io.IOException("Unexpected single surah fetch")

        override suspend fun getSurahWithEnglishFallback(surahNumber: Int) =
          throw java.io.IOException("Unexpected fallback fetch")

        override suspend fun getSurahPashtoOnly(surahNumber: Int) =
          throw java.io.IOException("Unexpected pashto fetch")

        override suspend fun getSurahUrduPrimary(surahNumber: Int) =
          throw java.io.IOException("Unexpected urdu fetch")

        override suspend fun getSurahUrduFallback(surahNumber: Int) =
          throw java.io.IOException("Unexpected urdu fallback fetch")
      }

      val repo = com.example.data.quran.QuranRepository(
        cacheDir = tempDir,
        isOnlineProvider = { online },
        apiOverride = fakeApi
      )

      // 1. Directory is persisted on disk immediately with all 114 Surahs
      assertTrue(java.io.File(tempDir, com.example.data.quran.QuranRepository.DIRECTORY_CACHE_FILE).exists())
      assertEquals(114, repo.surahDirectory.value.size)

      // 2. Bundled Surahs are already seeded offline on init
      assertTrue(repo.cachedSurahNumbers.value.contains(1))
      assertTrue(repo.cachedSurahNumbers.value.contains(112))

      // 3. Bulk pre-cache downloads all 114 Surahs in 4 parallel calls
      repo.preCacheQuranTextsOffline()
      assertEquals(4, apiCallCount)
      assertEquals(114, repo.cachedSurahNumbers.value.size)

      // 4. Go offline and reopen with a failing API -> every Surah loads from local storage
      online = false
      val offlineRepo = com.example.data.quran.QuranRepository(
        cacheDir = tempDir,
        isOnlineProvider = { false },
        apiOverride = fakeApi
      )
      assertEquals(114, offlineRepo.surahDirectory.value.size)
      assertEquals(114, offlineRepo.cachedSurahNumbers.value.size)

      val kahfOffline = offlineRepo.loadSurah(18).getOrThrow()
      assertEquals(18, kahfOffline.meta.number)
      assertFalse(kahfOffline.isPartialOfflinePreview)
      assertEquals("quran-uthmani-surah-18-ayah-1", kahfOffline.ayahs.first().arabicText)
      assertEquals("en.sahih-surah-18-ayah-1", kahfOffline.ayahs.first().translationText)
      assertEquals("ps.abdulwali-surah-18-ayah-1", kahfOffline.ayahs.first().pashtoText)
      assertEquals("ur.jalandhry-surah-18-ayah-1", kahfOffline.ayahs.first().urduText)
      assertEquals(4, apiCallCount)
    } finally {
      tempDir.deleteRecursively()
    }
  }

  @Test
  fun quranRepository_preservesExistingDiskCacheWhenOnlineEnrichmentFails() = kotlinx.coroutines.runBlocking {
    val tempDir = java.nio.file.Files.createTempDirectory("quran_preserve_test").toFile()
    try {
      // Seed a partial disk cache (missing Pashto/Urdu) for Surah 55
      java.io.File(tempDir, "surah_v3_55.json").writeText(
        """{"surahNumber":55,"ayahs":[{"numberInSurah":1,"arabicText":"الرَّحْمَٰنُ","translationText":"The Most Merciful","pashtoText":"","urduText":""}]}"""
      )
      val failingApi = object : com.example.data.quran.AlQuranApi {
        override suspend fun getFullQuranEdition(edition: String) = throw java.io.IOException("Offline")
        override suspend fun getSurahWithTranslations(surahNumber: Int) = throw java.io.IOException("Offline")
        override suspend fun getSurahWithEnglishFallback(surahNumber: Int) = throw java.io.IOException("Offline")
        override suspend fun getSurahPashtoOnly(surahNumber: Int) = throw java.io.IOException("Offline")
        override suspend fun getSurahUrduPrimary(surahNumber: Int) = throw java.io.IOException("Offline")
        override suspend fun getSurahUrduFallback(surahNumber: Int) = throw java.io.IOException("Offline")
      }

      val repo = com.example.data.quran.QuranRepository(
        cacheDir = tempDir,
        isOnlineProvider = { true },
        apiOverride = failingApi
      )

      val loaded = repo.loadSurah(55).getOrThrow()
      assertEquals(1, loaded.ayahs.size)
      assertEquals("الرَّحْمَٰنُ", loaded.ayahs.first().arabicText)
      assertEquals("The Most Merciful", loaded.ayahs.first().translationText)
    } finally {
      tempDir.deleteRecursively()
    }
  }

  @Test
  fun audioController_validatesMp3PayloadsAndCandidateUrls() {
    val alafasy = QariCatalog.findById("alafasy")
    val surahCandidates = QariCatalog.surahAudioCandidateUrls(alafasy, 1)
    assertTrue(surahCandidates.size >= 2)
    assertTrue(surahCandidates.any { it.contains("001.mp3") })

    val ayahCandidates = QariCatalog.ayahAudioCandidateUrls(alafasy, 2, 1)
    assertTrue(ayahCandidates.size >= 2)
    assertTrue(ayahCandidates.any { it.contains("002001.mp3") })

    assertEquals(
      1_234_567L,
      com.example.ui.quran.QuranAudioController.parseTotalSizeFromContentRange("bytes 0-65535/1234567")
    )
    assertEquals(
      -1L,
      com.example.ui.quran.QuranAudioController.parseTotalSizeFromContentRange("bytes 0-100/*")
    )

    val id3Bytes = byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 0x04, 0x00, 0x00)
    assertTrue(
      com.example.ui.quran.QuranAudioController.isLikelyValidMp3Payload(id3Bytes, id3Bytes.size, "audio/mpeg")
    )

    val mpegSyncBytes = byteArrayOf(0xFF.toByte(), 0xFB.toByte(), 0x90.toByte(), 0x00)
    assertTrue(
      com.example.ui.quran.QuranAudioController.isLikelyValidMp3Payload(mpegSyncBytes, mpegSyncBytes.size, "application/octet-stream")
    )

    val htmlErrorBytes = "<html><body>404 Not Found</body></html>".toByteArray()
    assertFalse(
      com.example.ui.quran.QuranAudioController.isLikelyValidMp3Payload(htmlErrorBytes, htmlErrorBytes.size, "text/html")
    )
    assertFalse(
      com.example.ui.quran.QuranAudioController.isLikelyValidMp3Payload(htmlErrorBytes, htmlErrorBytes.size, null)
    )
  }

  @Test
  fun islamicGuideCatalog_containsCompleteOfflineUrduWuzuAndSalahGuides() {
    assertTrue(com.example.data.prayer.IslamicGuideCatalog.wuzuNiyyahNoteUrdu.isNotBlank())
    assertEquals(8, com.example.data.prayer.IslamicGuideCatalog.wuzuSteps.size)
    assertEquals(5, com.example.data.prayer.IslamicGuideCatalog.fivePrayersOverview.size)
    assertEquals(11, com.example.data.prayer.IslamicGuideCatalog.salahSteps.size)
    assertTrue(com.example.data.prayer.IslamicGuideCatalog.umrahIntroNoteUrdu.isNotBlank())
    assertEquals(5, com.example.data.prayer.IslamicGuideCatalog.umrahSteps.size)
    assertTrue(com.example.data.prayer.IslamicGuideCatalog.hajjIntroNoteUrdu.isNotBlank())
    assertEquals(6, com.example.data.prayer.IslamicGuideCatalog.hajjSteps.size)
  }

  @Test
  fun fiqhSchool_defaultsToGeneralAndIncludesAllRequiredOptions() {
    val defaults = AppPreferences()
    assertEquals(com.example.data.preferences.FiqhSchool.GENERAL, defaults.fiqhSchool)
    assertEquals("General / Not Specified", defaults.fiqhSchool.label)

    val labels = com.example.data.preferences.FiqhSchool.entries.map { it.label }
    assertTrue(labels.contains("General / Not Specified"))
    assertTrue(labels.contains("Hanafi"))
    assertTrue(labels.contains("Shafi'i"))
    assertTrue(labels.contains("Maliki"))
    assertTrue(labels.contains("Hanbali"))
    assertTrue(labels.contains("Shia (Jafari)"))
  }

  @Test
  fun globalLocationSupport_popularCitiesNearestMatchAndCustomResolutionSyncPrayerTimes() {
    val popularIds = CityCatalog.popularQuickCities.map { it.id }
    assertEquals(
      listOf(
        "makkah", "madinah", "islamabad", "peshawar", "karachi",
        "lahore", "dubai", "riyadh", "london", "newyork"
      ),
      popularIds
    )

    val (nearestToPeshawar, peshawarDistKm) = CityCatalog.findNearestCity(34.015, 71.525)
    assertEquals("peshawar", nearestToPeshawar.id)
    assertTrue(peshawarDistKm < 5.0)

    val defaultPrefs = AppPreferences(selectedCityId = "islamabad")
    assertEquals("Islamabad", defaultPrefs.resolveActiveLocation().name)

    val customPrefs = defaultPrefs.copy(
      useCustomLocation = true,
      locationSource = com.example.data.preferences.LocationSource.MANUAL_CUSTOM,
      customLocationName = "Mardan",
      customLocationCountry = "Pakistan",
      customLatitude = 34.1986,
      customLongitude = 72.0404,
      customTimezoneId = "Asia/Karachi"
    )
    val resolved = customPrefs.resolveActiveLocation()
    assertEquals("Mardan", resolved.name)
    assertEquals("Asia/Karachi", resolved.timeZoneId)

    val makkahSchedule = PrayerTimesCalculator.calculateSchedule(
      city = CityCatalog.findById("makkah"),
      method = defaultPrefs.calculationMethod,
      asrMethod = defaultPrefs.asrMethod,
      use24HourFormat = true
    )
    val mardanSchedule = PrayerTimesCalculator.calculateSchedule(
      city = resolved,
      method = defaultPrefs.calculationMethod,
      asrMethod = defaultPrefs.asrMethod,
      use24HourFormat = true
    )
    assertEquals("Mardan", mardanSchedule.city.name)
    assertFalse(makkahSchedule.entries.first().formattedTime == mardanSchedule.entries.first().formattedTime)
  }

  @Test
  fun salahAhkamAndDuasCatalog_containsAllFourCategoriesAndMasnoonDuas() {
    val categories = com.example.data.prayer.SalahAhkamAndDuasCatalog.ahkamCategories
    assertEquals(listOf("farz", "sunnah", "mustahab", "makrooh"), categories.map { it.id })
    assertEquals(5, com.example.data.prayer.SalahAhkamAndDuasCatalog.fardFivePrayersSummary.size)
    assertEquals(4, com.example.data.prayer.SalahAhkamAndDuasCatalog.sunnahMuakkadahSummary.size)
    categories.forEach { cat ->
      assertTrue(cat.titleUrdu.isNotBlank())
      assertTrue(cat.summaryUrdu.isNotBlank())
      assertTrue(cat.highlightsUrdu.isNotEmpty())
    }

    val duas = com.example.data.prayer.SalahAhkamAndDuasCatalog.masnoonDuas
    assertEquals(12, duas.size)
    duas.forEach { dua ->
      assertTrue(dua.titleUrdu.isNotBlank())
      assertTrue(dua.arabicText.isNotBlank())
      assertTrue(dua.urduTranslation.isNotBlank())
    }
  }

  @Test
  fun prayerCalculator_handlesExtremeAndNonFiniteCoordinatesSafely() {
    val edgeLocations = listOf(
      com.example.data.prayer.CityLocation("north_pole", "North Pole", "Arctic", 90.0, 180.0, "UTC"),
      com.example.data.prayer.CityLocation("south_pole", "South Pole", "Antarctica", -90.0, -180.0, "UTC"),
      com.example.data.prayer.CityLocation("antipode", "Antipode", "Pacific", -21.422487, -140.173794, "Pacific/Tahiti"),
      com.example.data.prayer.CityLocation("kaaba", "Makkah", "Saudi Arabia", 21.422487, 39.826206, "Asia/Riyadh"),
      com.example.data.prayer.CityLocation("nan_loc", "Invalid", "Nowhere", Double.NaN, Double.POSITIVE_INFINITY, "")
    )

    edgeLocations.forEach { city ->
      val schedule = PrayerTimesCalculator.calculateSchedule(
        city = city,
        method = CalculationMethod.MWL,
        asrMethod = AsrMethod.STANDARD,
        use24HourFormat = false
      )
      assertEquals(6, schedule.entries.size)
      assertTrue(schedule.countdownText.isNotBlank())
      assertFalse(schedule.countdownText.contains("NaN"))
      assertTrue(schedule.gregorianDateText.isNotBlank())
      assertTrue(schedule.hijriDateText.isNotBlank())
      assertNotNull(schedule.nextPrayer)
      schedule.entries.forEach { entry ->
        assertTrue(entry.formattedTime.isNotBlank())
        assertFalse(entry.formattedTime.contains("NaN"))
      }

      val qibla = PrayerTimesCalculator.calculateQiblaBearingDegrees(city.latitude, city.longitude)
      assertTrue(qibla.isFinite())
      assertTrue(qibla in 0f..360f)

      val distance = PrayerTimesCalculator.calculateDistanceToMakkahKm(city.latitude, city.longitude)
      assertTrue(distance >= 0)

      val (nearestCity, nearestDist) = CityCatalog.findNearestCity(city.latitude, city.longitude)
      assertTrue(nearestCity.name.isNotBlank())
      assertTrue(nearestDist.isFinite() && nearestDist >= 0.0)
    }
  }
}
