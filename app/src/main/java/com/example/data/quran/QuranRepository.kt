package com.example.data.quran

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CachedAyah(
    val numberInSurah: Int,
    val arabicText: String,
    val translationText: String,
    val pashtoText: String = "",
    val urduText: String = "",
    val transliterationText: String = ""
)

@JsonClass(generateAdapter = true)
data class CachedSurah(
    val surahNumber: Int,
    val ayahs: List<CachedAyah>
)

@JsonClass(generateAdapter = true)
data class CachedSurahMeta(
    val number: Int,
    val arabicName: String,
    val transliteration: String,
    val englishTitle: String,
    val ayahCount: Int,
    val revelationType: String
)

@JsonClass(generateAdapter = true)
data class CachedSurahDirectory(
    val version: Int = 1,
    val surahs: List<CachedSurahMeta>
)

class QuranRepository internal constructor(
    private val cacheDir: File,
    private val isOnlineProvider: () -> Boolean,
    apiOverride: AlQuranApi?
) {

    constructor(
        context: Context,
        isOnlineProvider: () -> Boolean = { true }
    ) : this(
        cacheDir = File(context.filesDir, "surah_cache").apply { mkdirs() },
        isOnlineProvider = isOnlineProvider,
        apiOverride = null
    )

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val cachedSurahAdapter = moshi.adapter(CachedSurah::class.java)
    private val cachedDirectoryAdapter = moshi.adapter(CachedSurahDirectory::class.java)
    private val preCacheMutex = Mutex()

    private val api: AlQuranApi = apiOverride ?: Retrofit.Builder()
        .baseUrl("https://api.alquran.cloud/")
        .client(
            OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .build()
        )
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(AlQuranApi::class.java)

    private val _surahDirectory = MutableStateFlow<List<SurahMeta>>(SurahCatalog.allSurahs)
    val surahDirectory: StateFlow<List<SurahMeta>> = _surahDirectory.asStateFlow()

    private val _cachedSurahNumbers = MutableStateFlow<Set<Int>>(emptySet())
    val cachedSurahNumbers: StateFlow<Set<Int>> = _cachedSurahNumbers.asStateFlow()

    init {
        cacheDir.mkdirs()
        seedLocalStorageDefaults()
    }

    fun getSurahMeta(surahNumber: Int): SurahMeta {
        val current = _surahDirectory.value
        return current.firstOrNull { it.number == surahNumber }
            ?: SurahCatalog.getByNumber(surahNumber)
    }

    suspend fun loadSurah(surahNumber: Int): Result<SurahContent> = withContext(Dispatchers.IO) {
        val validNumber = surahNumber.coerceIn(1, 114)
        val meta = getSurahMeta(validNumber)
        val cacheFile = surahCacheFile(validNumber)
        val isOnline = isOnlineProvider()

        // 1. Read any existing cached Surah from disk first so we never discard local data.
        val existingCached = readCachedSurah(cacheFile)
        val bundled = BundledSurahs.getCompleteBundled(validNumber)

        if (existingCached != null && existingCached.ayahs.isNotEmpty()) {
            val hasBothTranslations =
                existingCached.ayahs.any { it.pashtoText.isNotBlank() } &&
                    existingCached.ayahs.any { it.urduText.isNotBlank() }
            if (!isOnline || hasBothTranslations) {
                return@withContext Result.success(
                    toSurahContent(meta, existingCached, bundled)
                )
            }
        }

        // 2. If complete bundled Surah already includes offline Pashto and Urdu, ensure cached & return.
        if (bundled != null &&
            bundled.any { it.pashtoText.isNotBlank() } &&
            bundled.any { it.urduText.isNotBlank() }
        ) {
            if (!cacheFile.exists()) {
                saveToCache(cacheFile, validNumber, bundled)
            }
            return@withContext Result.success(
                SurahContent(meta = meta, ayahs = bundled, isPartialOfflinePreview = false)
            )
        }

        // 3. Offline path: serve local cache, bundled Surah, or built-in offline highlights immediately.
        if (!isOnline) {
            if (existingCached != null && existingCached.ayahs.isNotEmpty()) {
                return@withContext Result.success(
                    toSurahContent(meta, existingCached, bundled)
                )
            }
            if (bundled != null) {
                saveToCache(cacheFile, validNumber, bundled)
                return@withContext Result.success(
                    SurahContent(meta = meta, ayahs = bundled, isPartialOfflinePreview = false)
                )
            }
            return@withContext Result.success(BundledSurahs.getOfflineFallback(validNumber))
        }

        // 4. Online path for bundled Surahs missing Pashto/Urdu (e.g. 93, 94, 97, 109, 110).
        if (bundled != null) {
            val pashtoAyahs = if (bundled.any { it.pashtoText.isNotBlank() }) {
                null
            } else {
                runCatching { api.getSurahPashtoOnly(validNumber).data.ayahs }.getOrNull()
            }
            val urduAyahs = if (bundled.any { it.urduText.isNotBlank() }) {
                null
            } else {
                fetchUrduWithFallback(validNumber)
            }
            val merged = bundled.mapIndexed { idx, ayah ->
                ayah.copy(
                    pashtoText = ayah.pashtoText.ifBlank { pashtoAyahs?.getOrNull(idx)?.text.orEmpty().trim() },
                    urduText = ayah.urduText.ifBlank { urduAyahs?.getOrNull(idx)?.text.orEmpty().trim() }
                )
            }
            if (merged.isNotEmpty()) {
                saveToCache(cacheFile, validNumber, merged)
            }
            return@withContext Result.success(
                SurahContent(meta = meta, ayahs = merged, isPartialOfflinePreview = false)
            )
        }

        // 5. Online path: fetch Arabic + English + Pashto + Urdu and cache atomically on disk.
        val fullNetworkResult = runCatching {
            val response = api.getSurahWithTranslations(validNumber)
            val arabicEdition = response.data.getOrNull(0)?.ayahs.orEmpty()
            val englishEdition = response.data.getOrNull(1)?.ayahs.orEmpty()
            val pashtoEdition = response.data.getOrNull(2)?.ayahs.orEmpty()
            val urduEdition = response.data.getOrNull(3)?.ayahs.orEmpty()
                .ifEmpty { fetchUrduWithFallback(validNumber).orEmpty() }

            val ayahs = arabicEdition.mapIndexed { index, arabicAyah ->
                val cleanedArabic = stripLeadingBismillahIfNeeded(
                    surahNumber = validNumber,
                    ayahNumber = arabicAyah.numberInSurah,
                    rawText = arabicAyah.text
                )
                AyahItem(
                    numberInSurah = arabicAyah.numberInSurah,
                    arabicText = cleanedArabic,
                    translationText = englishEdition.getOrNull(index)?.text.orEmpty(),
                    pashtoText = pashtoEdition.getOrNull(index)?.text.orEmpty().trim(),
                    urduText = urduEdition.getOrNull(index)?.text.orEmpty().trim()
                )
            }
            require(ayahs.isNotEmpty()) { "Empty Surah response" }
            saveToCache(cacheFile, validNumber, ayahs)
            SurahContent(meta = meta, ayahs = ayahs, isPartialOfflinePreview = false)
        }

        if (fullNetworkResult.isSuccess) {
            return@withContext fullNetworkResult
        }

        // 6. Fallback: Arabic + English, then enrich Pashto & Urdu separately.
        val fallbackResult = runCatching {
            val response = api.getSurahWithEnglishFallback(validNumber)
            val arabicEdition = response.data.getOrNull(0)?.ayahs.orEmpty()
            val englishEdition = response.data.getOrNull(1)?.ayahs.orEmpty()
            val pashtoEdition = runCatching { api.getSurahPashtoOnly(validNumber).data.ayahs }.getOrNull().orEmpty()
            val urduEdition = fetchUrduWithFallback(validNumber).orEmpty()

            val ayahs = arabicEdition.mapIndexed { index, arabicAyah ->
                AyahItem(
                    numberInSurah = arabicAyah.numberInSurah,
                    arabicText = stripLeadingBismillahIfNeeded(
                        surahNumber = validNumber,
                        ayahNumber = arabicAyah.numberInSurah,
                        rawText = arabicAyah.text
                    ),
                    translationText = englishEdition.getOrNull(index)?.text.orEmpty(),
                    pashtoText = pashtoEdition.getOrNull(index)?.text.orEmpty().trim(),
                    urduText = urduEdition.getOrNull(index)?.text.orEmpty().trim()
                )
            }
            require(ayahs.isNotEmpty()) { "Empty Surah fallback response" }
            saveToCache(cacheFile, validNumber, ayahs)
            SurahContent(meta = meta, ayahs = ayahs, isPartialOfflinePreview = false)
        }

        fallbackResult.fold(
            onSuccess = { Result.success(it) },
            onFailure = { error ->
                // Always prefer any existing cached Surah over empty fallback.
                if (existingCached != null && existingCached.ayahs.isNotEmpty()) {
                    Result.success(toSurahContent(meta, existingCached, bundled))
                } else {
                    val offlineFallback = BundledSurahs.getOfflineFallback(validNumber)
                    if (offlineFallback.ayahs.isNotEmpty()) {
                        Result.success(offlineFallback)
                    } else {
                        Result.failure(error)
                    }
                }
            }
        )
    }

    /**
     * Downloads and persists the Quran Surah texts and directory locally when online so the
     * entire Quran view works offline. Does NOT cache online audio streams.
     */
    suspend fun preCacheQuranTextsOffline() = withContext(Dispatchers.IO) {
        if (!isOnlineProvider()) return@withContext
        if (!preCacheMutex.tryLock()) return@withContext
        try {
            seedLocalStorageDefaults()
            if (isAllSurahsCachedCompletely()) return@withContext

            // Fast path: 4 parallel full-Quran edition calls cache all 114 Surahs in one pass.
            val bulkSuccess = runCatching { cacheAllSurahsViaBulkEndpoints() }.getOrDefault(false)
            if (bulkSuccess && isAllSurahsCachedCompletely()) {
                return@withContext
            }

            // Incremental fallback for any remaining uncached Surahs.
            val prioritySurahs = listOf(1, 18, 36, 55, 56, 67, 78, 87, 93, 94, 97) +
                (98..114).toList() +
                (2..114).filter { it !in setOf(1, 18, 36, 55, 56, 67, 78, 87, 93, 94, 97) && it !in 98..114 }

            for (surahNumber in prioritySurahs) {
                if (!isOnlineProvider()) break
                val existing = readCachedSurah(surahCacheFile(surahNumber))
                val alreadyComplete = existing != null &&
                    existing.ayahs.isNotEmpty() &&
                    existing.ayahs.any { it.pashtoText.isNotBlank() } &&
                    existing.ayahs.any { it.urduText.isNotBlank() }
                if (alreadyComplete) continue

                runCatching { loadSurah(surahNumber) }
                delay(120L)
            }
        } finally {
            preCacheMutex.unlock()
        }
    }

    private suspend fun cacheAllSurahsViaBulkEndpoints(): Boolean = coroutineScope {
        if (!isOnlineProvider()) return@coroutineScope false

        val arabicDeferred = async { runCatching { api.getFullQuranEdition("quran-uthmani").data.surahs }.getOrNull() }
        val englishDeferred = async { runCatching { api.getFullQuranEdition("en.sahih").data.surahs }.getOrNull() }
        val pashtoDeferred = async { runCatching { api.getFullQuranEdition("ps.abdulwali").data.surahs }.getOrNull() }
        val urduDeferred = async {
            runCatching { api.getFullQuranEdition("ur.jalandhry").data.surahs }.getOrNull()
                ?.takeIf { it.isNotEmpty() }
                ?: runCatching { api.getFullQuranEdition("ur.ahmedali").data.surahs }.getOrNull()
        }

        val arabicSurahs = arabicDeferred.await() ?: return@coroutineScope false
        if (arabicSurahs.size < 114) return@coroutineScope false

        val englishByNumber = englishDeferred.await().orEmpty().associateBy { it.number }
        val pashtoByNumber = pashtoDeferred.await().orEmpty().associateBy { it.number }
        val urduByNumber = urduDeferred.await().orEmpty().associateBy { it.number }

        val newlyCachedNumbers = mutableSetOf<Int>()
        arabicSurahs.forEach { arabicSurah ->
            val surahNumber = arabicSurah.number
            if (surahNumber !in 1..114 || arabicSurah.ayahs.isEmpty()) return@forEach

            val englishAyahs = englishByNumber[surahNumber]?.ayahs.orEmpty()
            val pashtoAyahs = pashtoByNumber[surahNumber]?.ayahs.orEmpty()
            val urduAyahs = urduByNumber[surahNumber]?.ayahs.orEmpty()
            val bundled = BundledSurahs.getCompleteBundled(surahNumber)

            val merged = arabicSurah.ayahs.mapIndexed { idx, arabicAyah ->
                val bundledAyah = bundled?.getOrNull(idx)
                AyahItem(
                    numberInSurah = arabicAyah.numberInSurah,
                    arabicText = stripLeadingBismillahIfNeeded(
                        surahNumber = surahNumber,
                        ayahNumber = arabicAyah.numberInSurah,
                        rawText = arabicAyah.text
                    ),
                    translationText = englishAyahs.getOrNull(idx)?.text.orEmpty()
                        .ifBlank { bundledAyah?.translationText.orEmpty() },
                    transliterationText = bundledAyah?.transliterationText.orEmpty(),
                    pashtoText = pashtoAyahs.getOrNull(idx)?.text.orEmpty().trim()
                        .ifBlank { bundledAyah?.pashtoText.orEmpty() },
                    urduText = urduAyahs.getOrNull(idx)?.text.orEmpty().trim()
                        .ifBlank { bundledAyah?.urduText.orEmpty() }
                )
            }

            if (merged.isNotEmpty()) {
                writeSurahCacheFileOnly(surahCacheFile(surahNumber), surahNumber, merged)
                newlyCachedNumbers.add(surahNumber)
            }
        }

        if (newlyCachedNumbers.isNotEmpty()) {
            refreshCachedSurahNumbers()
        }
        newlyCachedNumbers.size == 114
    }

    private fun seedLocalStorageDefaults() {
        val dirFile = File(cacheDir, DIRECTORY_CACHE_FILE)
        val persistedDirectory = readCachedDirectory(dirFile)
        if (persistedDirectory != null && persistedDirectory.size == 114) {
            _surahDirectory.value = persistedDirectory
        } else {
            val catalog = SurahCatalog.allSurahs
            _surahDirectory.value = catalog
            writeDirectoryCacheFile(dirFile, catalog)
        }

        // Seed built-in complete Surahs immediately to local storage so disk cache is ready offline.
        for (surahNumber in 1..114) {
            val bundled = BundledSurahs.getCompleteBundled(surahNumber) ?: continue
            val file = surahCacheFile(surahNumber)
            if (!file.exists()) {
                writeSurahCacheFileOnly(file, surahNumber, bundled)
            }
        }
        refreshCachedSurahNumbers()
    }

    private fun isAllSurahsCachedCompletely(): Boolean {
        if (_cachedSurahNumbers.value.size < 114) return false
        for (surahNumber in 1..114) {
            val cached = readCachedSurah(surahCacheFile(surahNumber)) ?: return false
            if (cached.ayahs.isEmpty() ||
                cached.ayahs.none { it.pashtoText.isNotBlank() } ||
                cached.ayahs.none { it.urduText.isNotBlank() }
            ) {
                return false
            }
        }
        return true
    }

    private fun refreshCachedSurahNumbers() {
        val cached = (1..114).filter { surahNumber ->
            val file = surahCacheFile(surahNumber)
            file.exists() && file.length() > 16L
        }.toSet()
        _cachedSurahNumbers.value = cached
    }

    private fun surahCacheFile(surahNumber: Int): File =
        File(cacheDir, "surah_v3_$surahNumber.json")

    private fun readCachedDirectory(file: File): List<SurahMeta>? {
        if (!file.exists()) return null
        return runCatching {
            val dto = cachedDirectoryAdapter.fromJson(file.readText()) ?: return@runCatching null
            if (dto.surahs.size != 114) return@runCatching null
            dto.surahs.map {
                SurahMeta(
                    number = it.number,
                    arabicName = it.arabicName,
                    transliteration = it.transliteration,
                    englishTitle = it.englishTitle,
                    ayahCount = it.ayahCount,
                    revelationType = if (it.revelationType == RevelationType.MEDINAN.name) {
                        RevelationType.MEDINAN
                    } else {
                        RevelationType.MECCAN
                    }
                )
            }.sortedBy { it.number }
        }.getOrNull()
    }

    private fun writeDirectoryCacheFile(file: File, surahs: List<SurahMeta>) {
        runCatching {
            val payload = CachedSurahDirectory(
                version = 1,
                surahs = surahs.map {
                    CachedSurahMeta(
                        number = it.number,
                        arabicName = it.arabicName,
                        transliteration = it.transliteration,
                        englishTitle = it.englishTitle,
                        ayahCount = it.ayahCount,
                        revelationType = it.revelationType.name
                    )
                }
            )
            writeAtomically(file, cachedDirectoryAdapter.toJson(payload))
        }
    }

    private fun readCachedSurah(file: File): CachedSurah? {
        if (!file.exists()) return null
        return runCatching { cachedSurahAdapter.fromJson(file.readText()) }.getOrNull()
    }

    private fun toSurahContent(
        meta: SurahMeta,
        cached: CachedSurah,
        bundled: List<AyahItem>?
    ): SurahContent {
        return SurahContent(
            meta = meta,
            ayahs = cached.ayahs.mapIndexed { idx, it ->
                AyahItem(
                    numberInSurah = it.numberInSurah,
                    arabicText = it.arabicText,
                    translationText = it.translationText,
                    transliterationText = it.transliterationText
                        .ifBlank { bundled?.getOrNull(idx)?.transliterationText.orEmpty() },
                    pashtoText = it.pashtoText,
                    urduText = it.urduText
                )
            },
            isPartialOfflinePreview = false
        )
    }

    private suspend fun fetchUrduWithFallback(surahNumber: Int): List<AlQuranAyahDto>? {
        val primary = runCatching { api.getSurahUrduPrimary(surahNumber).data.ayahs }.getOrNull()
        if (!primary.isNullOrEmpty()) return primary
        return runCatching { api.getSurahUrduFallback(surahNumber).data.ayahs }.getOrNull()
    }

    private fun saveToCache(cacheFile: File, surahNumber: Int, ayahs: List<AyahItem>) {
        writeSurahCacheFileOnly(cacheFile, surahNumber, ayahs)
        refreshCachedSurahNumbers()
    }

    private fun writeSurahCacheFileOnly(cacheFile: File, surahNumber: Int, ayahs: List<AyahItem>) {
        runCatching {
            val toCache = CachedSurah(
                surahNumber = surahNumber,
                ayahs = ayahs.map {
                    CachedAyah(
                        numberInSurah = it.numberInSurah,
                        arabicText = it.arabicText,
                        translationText = it.translationText,
                        pashtoText = it.pashtoText,
                        urduText = it.urduText,
                        transliterationText = it.transliterationText
                    )
                }
            )
            writeAtomically(cacheFile, cachedSurahAdapter.toJson(toCache))
        }
    }

    private fun writeAtomically(target: File, content: String) {
        val tmpFile = File(target.parentFile, "${target.name}.tmp")
        tmpFile.writeText(content)
        if (!tmpFile.renameTo(target)) {
            target.writeText(content)
            tmpFile.delete()
        }
    }

    private fun stripLeadingBismillahIfNeeded(
        surahNumber: Int,
        ayahNumber: Int,
        rawText: String
    ): String {
        if (surahNumber == 1 || surahNumber == 9 || ayahNumber != 1) return rawText
        val bismillahPrefix = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ "
        val bismillahAlt = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ "
        return rawText
            .removePrefix(bismillahPrefix)
            .removePrefix(bismillahAlt)
            .trim()
    }

    companion object {
        const val DIRECTORY_CACHE_FILE = "surah_directory_v1.json"
    }
}
