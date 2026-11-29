package com.example.ui.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.AyahBookmark
import com.example.data.preferences.LocationSource
import com.example.data.preferences.PreferencesRepository
import com.example.data.quran.AyahItem
import com.example.data.quran.QariCatalog
import com.example.data.quran.QuranRepository
import com.example.data.quran.RevelationType
import com.example.data.quran.SurahCatalog
import com.example.data.quran.SurahContent
import com.example.data.quran.SurahMeta
import com.example.util.NetworkConnectivityMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class SurahFilter(val label: String) {
    ALL("All"),
    MECCAN("Meccan"),
    MEDINAN("Medinan"),
    BOOKMARKED("Bookmarked")
}

sealed interface SurahReaderUiState {
    data object Loading : SurahReaderUiState
    data class Success(val content: SurahContent) : SurahReaderUiState
    data class Error(val message: String, val surahNumber: Int) : SurahReaderUiState
}

data class QuranDirectoryUiState(
    val searchQuery: String = "",
    val selectedFilter: SurahFilter = SurahFilter.ALL,
    val surahs: List<SurahMeta> = SurahCatalog.allSurahs,
    val lastReadSurah: SurahMeta = SurahCatalog.getByNumber(1),
    val lastReadAyah: Int = 1,
    val bookmarkedSurahs: Set<Int> = emptySet(),
    val cachedSurahNumbers: Set<Int> = emptySet(),
    val isOnline: Boolean = true,
    val userName: String = "Guest"
)

class QuranViewModel(
    private val quranRepository: QuranRepository,
    private val preferencesRepository: PreferencesRepository,
    private val networkMonitor: NetworkConnectivityMonitor? = null,
    audioCacheDir: File? = null
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(SurahFilter.ALL)

    private val _readerState = MutableStateFlow<SurahReaderUiState>(SurahReaderUiState.Loading)
    val readerState: StateFlow<SurahReaderUiState> = _readerState

    val cachedSurahNumbers: StateFlow<Set<Int>> = quranRepository.cachedSurahNumbers

    val isOnline: StateFlow<Boolean> = (networkMonitor?.observeIsOnline()
        ?: kotlinx.coroutines.flow.flowOf(true))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = networkMonitor?.isOnline() ?: true
        )

    private val audioController = QuranAudioController(
        scope = viewModelScope,
        isOnlineProvider = { networkMonitor?.isOnline() ?: true },
        audioCacheDir = audioCacheDir
    )
    val audioState: StateFlow<AudioPlaybackUiState> = audioController.audioState

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                audioController.syncQari(QariCatalog.findById(prefs.preferredQariId))
            }
        }
        viewModelScope.launch {
            isOnline.collect { online ->
                if (online) {
                    quranRepository.preCacheQuranTextsOffline()
                }
            }
        }
    }

    val directoryState: StateFlow<QuranDirectoryUiState> = combine(
        combine(_searchQuery, _selectedFilter, preferencesRepository.preferencesFlow) { q, f, p ->
            Triple(q, f, p)
        },
        combine(quranRepository.surahDirectory, quranRepository.cachedSurahNumbers, isOnline) { dir, cached, online ->
            Triple(dir, cached, online)
        }
    ) { (query, filter, prefs), (directory, cachedNumbers, online) ->
        val trimmed = query.trim()
        val filtered = directory.filter { surah ->
            val matchesFilter = when (filter) {
                SurahFilter.ALL -> true
                SurahFilter.MECCAN -> surah.revelationType == RevelationType.MECCAN
                SurahFilter.MEDINAN -> surah.revelationType == RevelationType.MEDINAN
                SurahFilter.BOOKMARKED -> prefs.bookmarkedSurahs.contains(surah.number)
            }
            val matchesQuery = if (trimmed.isEmpty()) {
                true
            } else {
                surah.transliteration.contains(trimmed, ignoreCase = true) ||
                    surah.englishTitle.contains(trimmed, ignoreCase = true) ||
                    surah.arabicName.contains(trimmed) ||
                    surah.number.toString() == trimmed
            }
            matchesFilter && matchesQuery
        }

        QuranDirectoryUiState(
            searchQuery = query,
            selectedFilter = filter,
            surahs = filtered,
            lastReadSurah = directory.firstOrNull { it.number == prefs.lastReadSurah }
                ?: SurahCatalog.getByNumber(prefs.lastReadSurah),
            lastReadAyah = prefs.lastReadAyah,
            bookmarkedSurahs = prefs.bookmarkedSurahs,
            cachedSurahNumbers = cachedNumbers,
            isOnline = online,
            userName = prefs.userName
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuranDirectoryUiState(
            surahs = quranRepository.surahDirectory.value,
            cachedSurahNumbers = quranRepository.cachedSurahNumbers.value,
            isOnline = networkMonitor?.isOnline() ?: true
        )
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectFilter(filter: SurahFilter) {
        _selectedFilter.value = filter
    }

    fun loadSurah(surahNumber: Int) {
        val validNumber = surahNumber.coerceIn(1, 114)
        viewModelScope.launch {
            _readerState.value = SurahReaderUiState.Loading
            val result = quranRepository.loadSurah(validNumber)
            result.fold(
                onSuccess = { content ->
                    _readerState.value = SurahReaderUiState.Success(content)
                },
                onFailure = { err ->
                    _readerState.value = SurahReaderUiState.Error(
                        message = err.localizedMessage ?: "Unable to load Surah offline. Connect to download full text.",
                        surahNumber = validNumber
                    )
                }
            )
        }
    }

    fun toggleSurahPlayback(surahNumber: Int) {
        val qari = QariCatalog.findById(preferences.value.preferredQariId)
        audioController.togglePlayPause(surahNumber, qari)
    }

    fun playSurahAudio(surahNumber: Int) {
        val qari = QariCatalog.findById(preferences.value.preferredQariId)
        audioController.playSurah(surahNumber, qari)
    }

    fun playAyahAudio(surahNumber: Int, ayahNumber: Int) {
        val qari = QariCatalog.findById(preferences.value.preferredQariId)
        audioController.playAyah(surahNumber, ayahNumber, qari)
    }

    fun seekAudioTo(positionMs: Long) {
        audioController.seekTo(positionMs)
    }

    fun stopAudio() {
        audioController.stop()
    }

    fun selectPreferredQari(qariId: String) {
        viewModelScope.launch {
            preferencesRepository.updatePreferredQari(qariId)
        }
    }

    fun markAyahAsLastRead(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            preferencesRepository.updateLastRead(surahNumber, ayahNumber)
        }
    }

    fun toggleBookmark(surahNumber: Int) {
        viewModelScope.launch {
            preferencesRepository.toggleBookmark(surahNumber)
        }
    }

    fun toggleAyahBookmark(meta: SurahMeta, ayah: AyahItem) {
        val bookmark = AyahBookmark(
            surahNumber = meta.number,
            ayahNumber = ayah.numberInSurah,
            surahTransliteration = meta.transliteration,
            surahArabicName = meta.arabicName,
            arabicText = ayah.arabicText,
            englishText = ayah.translationText,
            urduText = ayah.urduText,
            pashtoText = ayah.pashtoText,
            savedAtMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            preferencesRepository.toggleAyahBookmark(bookmark)
        }
    }

    fun removeAyahBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            preferencesRepository.removeAyahBookmark(surahNumber, ayahNumber)
        }
    }

    fun updateArabicFontSize(sizeSp: Float) {
        viewModelScope.launch {
            preferencesRepository.updateArabicFontSize(sizeSp)
        }
    }

    fun updateShowTranslation(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateShowTranslation(show)
        }
    }

    fun updateShowPashtoTranslation(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateShowPashtoTranslation(show)
        }
    }

    fun updateShowUrduTranslation(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateShowUrduTranslation(show)
        }
    }

    fun setTranslationLanguages(showUrdu: Boolean, showPashto: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateTranslationLanguages(showUrdu = showUrdu, showPashto = showPashto)
        }
    }

    fun updateShowTransliteration(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateShowTransliteration(show)
        }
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

    override fun onCleared() {
        super.onCleared()
        audioController.release()
    }

    class Factory(
        private val quranRepository: QuranRepository,
        private val preferencesRepository: PreferencesRepository,
        private val networkMonitor: NetworkConnectivityMonitor? = null,
        private val audioCacheDir: File? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuranViewModel(
                quranRepository = quranRepository,
                preferencesRepository = preferencesRepository,
                networkMonitor = networkMonitor,
                audioCacheDir = audioCacheDir
            ) as T
        }
    }
}
