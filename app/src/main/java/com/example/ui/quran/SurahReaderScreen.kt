package com.example.ui.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.quran.AyahItem
import com.example.data.quran.QariCatalog
import com.example.data.quran.QariReciter
import com.example.data.quran.SurahMeta
import com.example.ui.components.BismillahOrnament
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.OctagramNumberBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.UrduNastaliqFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    viewModel: QuranViewModel,
    onBack: () -> Unit,
    onNavigateToSurah: (Int) -> Unit,
    initialAyahNumber: Int = 0
) {
    LaunchedEffect(surahNumber) {
        viewModel.loadSurah(surahNumber)
    }

    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    var showReaderSettings by remember { mutableStateOf(false) }
    var showQariSheet by remember { mutableStateOf(false) }

    val isBookmarked = prefs.bookmarkedSurahs.contains(surahNumber)
    val bookmarkedAyahKeys = remember(prefs.bookmarkedAyahs) {
        prefs.bookmarkedAyahs.map { it.key }.toSet()
    }
    val preferredQari = remember(prefs.preferredQariId) {
        QariCatalog.findById(prefs.preferredQariId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val meta = (readerState as? SurahReaderUiState.Success)?.content?.meta
                    Column {
                        Text(
                            text = meta?.transliteration ?: "Surah $surahNumber",
                            fontFamily = PlayfairFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (meta != null) {
                            Text(
                                text = "${meta.englishTitle} • ${meta.ayahCount} Ayahs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Surah directory"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleBookmark(surahNumber) },
                        modifier = Modifier.testTag("reader_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark Surah",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { showReaderSettings = true },
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Reading display settings",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            QariAudioPlayerBar(
                surahNumber = surahNumber,
                preferredQari = preferredQari,
                audioState = audioState,
                isOnline = isOnline,
                onTogglePlayPause = { viewModel.toggleSurahPlayback(surahNumber) },
                onStop = viewModel::stopAudio,
                onSeekTo = viewModel::seekAudioTo,
                onOpenQariSelector = { showQariSheet = true }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val state = readerState) {
                is SurahReaderUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Preparing Surah text…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is SurahReaderUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 500.dp)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Offline Surah Unavailable",
                            fontFamily = PlayfairFontFamily,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { viewModel.loadSurah(state.surahNumber) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Retry Download")
                        }
                    }
                }

                is SurahReaderUiState.Success -> {
                    val content = state.content
                    LaunchedEffect(content.meta.number, initialAyahNumber) {
                        if (initialAyahNumber > 0) {
                            val ayahIdx = content.ayahs.indexOfFirst { it.numberInSurah == initialAyahNumber }
                            if (ayahIdx >= 0) {
                                val headerItems = 1 +
                                    (if (content.meta.number != 1 && content.meta.number != 9) 1 else 0) +
                                    (if (content.isPartialOfflinePreview) 1 else 0)
                                listState.animateScrollToItem(headerItems + ayahIdx)
                            }
                        }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SurahHeaderBanner(
                                meta = content.meta,
                                qariName = preferredQari.name,
                                showUrduTranslation = prefs.showUrduTranslation,
                                showPashtoTranslation = prefs.showPashtoTranslation,
                                onSelectTranslationLanguages = { showUrdu, showPashto ->
                                    viewModel.setTranslationLanguages(
                                        showUrdu = showUrdu,
                                        showPashto = showPashto
                                    )
                                },
                                onPlayFullSurah = { viewModel.playSurahAudio(content.meta.number) }
                            )
                        }

                        if (content.meta.number != 1 && content.meta.number != 9) {
                            item {
                                BismillahOrnament(showTranslation = prefs.showTranslation)
                            }
                        }

                        if (content.isPartialOfflinePreview) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (content.ayahs.isEmpty()) {
                                                "Offline mode: ${content.meta.transliteration} (${content.meta.ayahCount} Ayahs) hasn't been cached locally yet."
                                            } else {
                                                "Offline mode: showing built-in verses for this Surah. Connect once online to cache all ${content.meta.ayahCount} Ayahs locally."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        IconButton(onClick = { viewModel.loadSurah(content.meta.number) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "Download full Surah",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (content.ayahs.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("offline_uncached_surah_card"),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Available Offline Surahs Ready Now",
                                            fontFamily = PlayfairFontFamily,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Connect briefly to Wi-Fi or mobile data to automatically download & cache all 114 Surahs locally. Meanwhile, you can read your cached & built-in Surahs offline:",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        @OptIn(ExperimentalLayoutApi::class)
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(
                                                1 to "1. Al-Fatihah",
                                                93 to "93. Ad-Duhaa",
                                                94 to "94. Ash-Sharh",
                                                97 to "97. Al-Qadr",
                                                103 to "103. Al-Asr",
                                                108 to "108. Al-Kawthar",
                                                112 to "112. Al-Ikhlas",
                                                113 to "113. Al-Falaq",
                                                114 to "114. An-Nas"
                                            ).forEach { (num, title) ->
                                                FilterChip(
                                                    selected = false,
                                                    onClick = { onNavigateToSurah(num) },
                                                    label = {
                                                        Text(
                                                            text = title,
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                                        labelColor = MaterialTheme.colorScheme.primary
                                                    )
                                                )
                                            }
                                        }
                                        Button(
                                            onClick = { viewModel.loadSurah(content.meta.number) },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retry When Connected")
                                        }
                                    }
                                }
                            }
                        }

                        items(
                            items = content.ayahs,
                            key = { it.numberInSurah }
                        ) { ayah ->
                            val isLastRead = prefs.lastReadSurah == content.meta.number &&
                                prefs.lastReadAyah == ayah.numberInSurah
                            val isAyahBookmarked = bookmarkedAyahKeys.contains("${content.meta.number}:${ayah.numberInSurah}")
                            val isAyahPlaying = audioState.surahNumber == content.meta.number &&
                                audioState.ayahNumber == ayah.numberInSurah &&
                                (audioState.status == PlaybackStatus.PLAYING || audioState.status == PlaybackStatus.BUFFERING)

                            AyahReadingCard(
                                surahNumber = content.meta.number,
                                ayah = ayah,
                                arabicFontSizeSp = prefs.arabicFontSizeSp,
                                showUrduTranslation = prefs.showUrduTranslation,
                                showPashtoTranslation = prefs.showPashtoTranslation,
                                showTranslation = prefs.showTranslation,
                                showTransliteration = prefs.showTransliteration,
                                isLastRead = isLastRead,
                                isBookmarked = isAyahBookmarked,
                                isAudioActive = isAyahPlaying,
                                onPlayAyah = {
                                    viewModel.playAyahAudio(content.meta.number, ayah.numberInSurah)
                                },
                                onToggleBookmark = {
                                    viewModel.toggleAyahBookmark(content.meta, ayah)
                                },
                                onMarkLastRead = {
                                    viewModel.markAyahAsLastRead(content.meta.number, ayah.numberInSurah)
                                }
                            )
                        }

                        item {
                            SurahFooterNavigation(
                                currentSurah = content.meta.number,
                                onNavigateToSurah = onNavigateToSurah
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }

    if (showQariSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQariSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Select Qari Reciter",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Synced globally with your Profile preferences",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                QariCatalog.reciters.forEach { qari ->
                    val selected = qari.id == preferredQari.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                viewModel.selectPreferredQari(qari.id)
                                showQariSheet = false
                            }
                            .testTag("qari_option_${qari.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        border = BorderStroke(
                            if (selected) 1.25.dp else 0.75.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = qari.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = qari.style,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = qari.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (selected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected Qari",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showReaderSettings) {
        ModalBottomSheet(
            onDismissRequest = { showReaderSettings = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Reading Typography",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Arabic Script Size",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${prefs.arabicFontSizeSp.roundToInt()} sp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = prefs.arabicFontSizeSp,
                    onValueChange = viewModel::updateArabicFontSize,
                    valueRange = 20f..38f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
                GoldHairlineDivider(alpha = 0.2f)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Urdu Translation (اردو)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Al-Quran Cloud (ur.jalandhry) RTL beneath each Ayah",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.showUrduTranslation,
                        onCheckedChange = viewModel::updateShowUrduTranslation,
                        modifier = Modifier.testTag("sheet_toggle_urdu")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pashto Translation (پښتو)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Al-Quran Cloud (ps.abdulwali) RTL beneath each Ayah",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.showPashtoTranslation,
                        onCheckedChange = viewModel::updateShowPashtoTranslation,
                        modifier = Modifier.testTag("sheet_toggle_pashto")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "English Translation",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sahih International rendering beneath each Ayah",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.showTranslation,
                        onCheckedChange = viewModel::updateShowTranslation
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Phonetic Transliteration",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Shown when available on bundled Surahs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.showTransliteration,
                        onCheckedChange = viewModel::updateShowTransliteration
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun QariAudioPlayerBar(
    surahNumber: Int,
    preferredQari: QariReciter,
    audioState: AudioPlaybackUiState,
    isOnline: Boolean,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenQariSelector: () -> Unit
) {
    val isActiveForSurah = audioState.surahNumber == surahNumber &&
        audioState.status != PlaybackStatus.IDLE

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qari_audio_bar"),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onOpenQariSelector,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .minimumInteractiveComponentSize()
                        .testTag("qari_selector_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = "Select Qari",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = preferredQari.name,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isActiveForSurah) {
                        IconButton(
                            onClick = onStop,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("audio_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Stop recitation",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = onTogglePlayPause,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("audio_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                isActiveForSurah && audioState.status == PlaybackStatus.BUFFERING -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                isActiveForSurah && audioState.status == PlaybackStatus.PLAYING -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Pause,
                                        contentDescription = "Pause recitation",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Play recitation",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isActiveForSurah || !isOnline) {
                Spacer(modifier = Modifier.height(6.dp))
                val duration = audioState.durationMs.coerceAtLeast(1L)
                val progress = (audioState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

                if (isActiveForSurah && audioState.durationMs > 0L) {
                    Slider(
                        value = progress,
                        onValueChange = { frac -> onSeekTo((frac * duration).toLong()) },
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val displayMessage = when {
                        !isOnline && audioState.status != PlaybackStatus.ERROR ->
                            "Offline • Audio recitation is online-only (Quran text works offline)"
                        else -> audioState.statusMessage
                    }
                    Text(
                        text = displayMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (!isOnline || audioState.status == PlaybackStatus.ERROR) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("audio_status_message")
                    )
                    if (isActiveForSurah && audioState.durationMs > 0L) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${formatMillis(audioState.positionMs)} / ${formatMillis(audioState.durationMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahHeaderBanner(
    meta: SurahMeta,
    qariName: String,
    showUrduTranslation: Boolean,
    showPashtoTranslation: Boolean,
    onSelectTranslationLanguages: (showUrdu: Boolean, showPashto: Boolean) -> Unit,
    onPlayFullSurah: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SURAH ${meta.number}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = meta.arabicName,
                fontFamily = AmiriFontFamily,
                fontSize = 34.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = meta.transliteration,
                fontFamily = PlayfairFontFamily,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${meta.englishTitle}  •  ${meta.revelationType.label}  •  ${meta.ayahCount} Ayahs",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onPlayFullSurah,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                modifier = Modifier.testTag("play_full_surah_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Recite Full Surah • $qariName",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TranslationFilterChip(
                    label = "Both (اردو + پښتو)",
                    selected = showUrduTranslation && showPashtoTranslation,
                    onClick = { onSelectTranslationLanguages(true, true) },
                    testTag = "filter_translation_both"
                )
                TranslationFilterChip(
                    label = "Urdu (اردو)",
                    selected = showUrduTranslation && !showPashtoTranslation,
                    onClick = { onSelectTranslationLanguages(true, false) },
                    testTag = "filter_translation_urdu"
                )
                TranslationFilterChip(
                    label = "Pashto (پښتو)",
                    selected = !showUrduTranslation && showPashtoTranslation,
                    onClick = { onSelectTranslationLanguages(false, true) },
                    testTag = "filter_translation_pashto"
                )
                TranslationFilterChip(
                    label = "Off",
                    selected = !showUrduTranslation && !showPashtoTranslation,
                    onClick = { onSelectTranslationLanguages(false, false) },
                    testTag = "filter_translation_off"
                )
            }
        }
    }
}

@Composable
private fun TranslationFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
            }
        } else null,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.primary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.testTag(testTag)
    )
}

@Composable
private fun AyahReadingCard(
    surahNumber: Int,
    ayah: AyahItem,
    arabicFontSizeSp: Float,
    showUrduTranslation: Boolean,
    showPashtoTranslation: Boolean,
    showTranslation: Boolean,
    showTransliteration: Boolean,
    isLastRead: Boolean,
    isBookmarked: Boolean,
    isAudioActive: Boolean,
    onPlayAyah: () -> Unit,
    onToggleBookmark: () -> Unit,
    onMarkLastRead: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${surahNumber}_${ayah.numberInSurah}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isLastRead || isAudioActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (isLastRead || isAudioActive) 1.25.dp else 0.75.dp,
            color = if (isLastRead || isAudioActive) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OctagramNumberBadge(
                        number = ayah.numberInSurah,
                        size = 34.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "$surahNumber:${ayah.numberInSurah}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bookmark_ayah_${surahNumber}_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) {
                                "Remove bookmark for Ayah ${ayah.numberInSurah}"
                            } else {
                                "Bookmark Ayah ${ayah.numberInSurah}"
                            },
                            tint = if (isBookmarked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    IconButton(
                        onClick = onPlayAyah,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("play_ayah_${surahNumber}_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = if (isAudioActive) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                            contentDescription = "Play Ayah ${ayah.numberInSurah}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        onClick = onMarkLastRead,
                        shape = RoundedCornerShape(50),
                        color = if (isLastRead) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            0.75.dp,
                            if (isLastRead) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isLastRead) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Marked as last read",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = if (isLastRead) "Last Read" else "Mark Read",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLastRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = ayah.arabicText,
                fontFamily = AmiriFontFamily,
                fontSize = arabicFontSizeSp.sp,
                lineHeight = (arabicFontSizeSp * 1.8f).sp,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = TextDirection.Rtl
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            if (showTransliteration && ayah.transliterationText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.transliterationText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontStyle = FontStyle.Italic
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (showUrduTranslation && ayah.urduText.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                GoldHairlineDivider(alpha = 0.22f)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "اردو ترجمہ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = ayah.urduText,
                    fontFamily = UrduNastaliqFontFamily,
                    fontSize = 17.sp,
                    lineHeight = 34.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDirection = TextDirection.Rtl
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ayah_urdu_${surahNumber}_${ayah.numberInSurah}")
                )
            }

            if (showPashtoTranslation && ayah.pashtoText.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                GoldHairlineDivider(alpha = 0.22f)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "پښتو ژباړه",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = ayah.pashtoText,
                    fontFamily = FontFamily.Default,
                    fontSize = 17.sp,
                    lineHeight = 29.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDirection = TextDirection.Rtl
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ayah_pashto_${surahNumber}_${ayah.numberInSurah}")
                )
            }

            if (showTranslation && ayah.translationText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                GoldHairlineDivider(alpha = 0.2f)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.translationText,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SurahFooterNavigation(
    currentSurah: Int,
    onNavigateToSurah: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (currentSurah > 1) {
            OutlinedButton(
                onClick = { onNavigateToSurah(currentSurah - 1) },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Previous Surah",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (currentSurah < 114) {
            Button(
                onClick = { onNavigateToSurah(currentSurah + 1) },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Next Surah",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSec / 60L
    val seconds = totalSec % 60L
    return String.format(Locale.ENGLISH, "%02d:%02d", minutes, seconds)
}
