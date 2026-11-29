package com.example.ui.quran

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.prayer.CityCatalog
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerName
import com.example.data.prayer.PrayerTimeEntry
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.preferences.LocationSource
import com.example.data.quran.DailyQuote
import com.example.data.quran.DailyQuotesCatalog
import com.example.data.quran.SurahMeta
import com.example.ui.components.CreamCircularNumberBadge
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.UrduBrandHeader
import com.example.ui.prayer.AhkamSalahDuasButton
import com.example.ui.prayer.GlobalLocationPickerModal
import com.example.ui.prayer.SalahAhkamAndDuasModal
import com.example.ui.prayer.UmrahHajjGuideButton
import com.example.ui.prayer.UmrahHajjGuideModal
import com.example.ui.prayer.UrduIslamicGuideButton
import com.example.ui.prayer.UrduIslamicGuideModal
import com.example.util.DeviceLocationResolver
import com.example.util.DeviceLocationResult
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DarkEmeraldInk
import com.example.ui.theme.DarkEmeraldInkSecondary
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.EmeraldCardLow
import com.example.ui.theme.EmeraldCardLowest
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.RichGold
import com.example.ui.theme.WarmCreamCard
import com.example.ui.theme.WarmCreamMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun QuranDirectoryScreen(
    viewModel: QuranViewModel,
    onOpenSurah: (Int) -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by viewModel.directoryState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    var showUrduGuideModal by remember { mutableStateOf(false) }
    var showUmrahHajjGuideModal by remember { mutableStateOf(false) }
    var showAhkamDuasModal by remember { mutableStateOf(false) }
    var showLocationPickerModal by remember { mutableStateOf(false) }
    var isDetectingGps by remember { mutableStateOf(false) }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val selectedCity = remember(prefs) { prefs.resolveActiveLocation() }

    val runGpsDetection: (Boolean) -> Unit = { showFallbackBanner ->
        scope.launch {
            isDetectingGps = true
            gpsStatusMessage = null
            when (val result = DeviceLocationResolver.resolveCurrentLocation(context)) {
                is DeviceLocationResult.Success -> {
                    viewModel.saveCustomLocation(
                        name = result.name,
                        country = result.country,
                        latitude = result.latitude,
                        longitude = result.longitude,
                        timeZoneId = result.timeZoneId,
                        source = LocationSource.DEVICE_GPS
                    )
                    gpsStatusMessage = null
                }
                is DeviceLocationResult.PermissionDenied -> {
                    viewModel.markAutoLocationAttempted()
                    if (showFallbackBanner) {
                        gpsStatusMessage = "Location permission denied. Showing ${selectedCity.name} — tap location to choose a city or enter coordinates."
                    }
                }
                is DeviceLocationResult.Unavailable -> {
                    viewModel.markAutoLocationAttempted()
                    if (showFallbackBanner) {
                        gpsStatusMessage = result.reason
                    }
                }
            }
            isDetectingGps = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        if (granted) {
            runGpsDetection(true)
        } else {
            viewModel.markAutoLocationAttempted()
            gpsStatusMessage = "Location permission denied. Using ${selectedCity.name} — tap location to select any global city or enter coordinates."
        }
    }

    LaunchedEffect(Unit) {
        delay(350L)
        val latest = viewModel.preferences.value
        if (!latest.hasAutoLocationAttempted) {
            if (DeviceLocationResolver.hasLocationPermission(context)) {
                runGpsDetection(false)
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            }
        } else if (latest.locationSource == LocationSource.DEVICE_GPS &&
            DeviceLocationResolver.hasLocationPermission(context)
        ) {
            runGpsDetection(false)
        }
    }

    val prayerSchedule = remember(
        selectedCity,
        prefs.calculationMethod,
        prefs.asrMethod,
        prefs.use24HourFormat,
        nowMillis
    ) {
        PrayerTimesCalculator.calculateSchedule(
            city = selectedCity,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrMethod,
            use24HourFormat = prefs.use24HourFormat,
            nowMillis = nowMillis
        )
    }

    val liveClockFormatter = remember(prefs.use24HourFormat, selectedCity.timeZoneId) {
        SimpleDateFormat(if (prefs.use24HourFormat) "HH:mm" else "h:mm a", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone(selectedCity.timeZoneId)
        }
    }
    val liveTimeText = remember(nowMillis, liveClockFormatter) {
        liveClockFormatter.format(Date(nowMillis))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepEmeraldBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Header: Left Qalb-ul-Quran + Welcome, [Name] | Right قلب القرآن + Admin • سالار احمد
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("top_brand_header_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = EmeraldCardLowest,
                    border = BorderStroke(1.dp, RichGold.copy(alpha = 0.65f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_kaaba_header_banner),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.Center,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            DeepEmeraldBg.copy(alpha = 0.86f),
                                            DeepEmeraldBg.copy(alpha = 0.54f),
                                            DeepEmeraldBg.copy(alpha = 0.86f)
                                        )
                                    )
                                )
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.36f),
                                            DeepEmeraldBg.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AL-QUR'AN AL-KARIM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuminousGold,
                                    letterSpacing = 2.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Qalb-ul-Quran",
                                    fontFamily = PlayfairFontFamily,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = WarmCreamCard
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val displayName = state.userName.trim().ifEmpty { "Guest" }
                                Text(
                                    text = "Welcome, $displayName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmCreamCard.copy(alpha = 0.88f),
                                    modifier = Modifier.testTag("welcome_greeting_text")
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            UrduBrandHeader(
                                alignment = Alignment.End,
                                titleColor = LuminousGold,
                                adminLabelColor = WarmCreamCard.copy(alpha = 0.86f),
                                adminNameColor = LuminousGold,
                                modifier = Modifier.testTag("urdu_brand_header")
                            )
                        }
                    }
                }
            }

            // 2. Hero Countdown Card (Warm Cream #FDF8EC + Rich Gold #B8860B border)
            item {
                HeroCountdownCard(
                    schedule = prayerSchedule,
                    liveTimeText = liveTimeText,
                    locationSource = prefs.locationSource,
                    fallbackNotice = gpsStatusMessage,
                    onChangeLocationClick = { showLocationPickerModal = true },
                    onDismissFallback = { gpsStatusMessage = null },
                    onOpenPrayerTimes = onOpenPrayerTimes
                )
            }

            // 3. 4-Column Prayer Times Row (Fajr, Dhuhr, Asr, Maghrib)
            item {
                FourColumnPrayerTimesRow(
                    schedule = prayerSchedule,
                    onOpenPrayerTimes = onOpenPrayerTimes
                )
            }

            // 3b. Offline Urdu Wuzu & Salah Guide Button in the Prayer Area
            item {
                UrduIslamicGuideButton(
                    onClick = { showUrduGuideModal = true }
                )
            }

            // 3c. Offline Urdu Umrah & Hajj Guide Button right below Wuzu & Salah Guide
            item {
                UmrahHajjGuideButton(
                    onClick = { showUmrahHajjGuideModal = true }
                )
            }

            // 3d. Offline Urdu Salah Ahkam & Masnoon Duas Button right below Umrah & Hajj Guide
            item {
                AhkamSalahDuasButton(
                    onClick = { showAhkamDuasModal = true }
                )
            }

            // 4. Daily Quote Card (Warm Cream #FDF8EC)
            item {
                val dailyQuote = remember { DailyQuotesCatalog.quoteForToday() }
                DailyQuoteCard(quote = dailyQuote)
            }

            // 5. Last Read Card (Subtle Golden Mosque Silhouette + Gold "Read ->" button)
            item {
                ContinueReadingHeroCard(
                    lastReadSurah = state.lastReadSurah,
                    lastReadAyah = state.lastReadAyah,
                    bookmarkCount = state.bookmarkedSurahs.size,
                    onResumeClick = { onOpenSurah(state.lastReadSurah.number) }
                )
            }

            // 6. Al Quran Section Header, Search & Filters
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Al Quran",
                        fontFamily = PlayfairFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmCreamCard
                    )
                    Text(
                        text = "114 Surahs",
                        style = MaterialTheme.typography.labelMedium,
                        color = LuminousGold
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("surah_search_input"),
                    placeholder = {
                        Text(
                            text = "Search 114 Surahs by name or number…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmCreamMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search Surahs",
                            tint = RichGold
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = WarmCreamMuted
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = EmeraldCardLowest,
                        unfocusedContainerColor = EmeraldCardLowest,
                        focusedTextColor = WarmCreamCard,
                        unfocusedTextColor = WarmCreamCard,
                        focusedBorderColor = RichGold,
                        unfocusedBorderColor = RichGold.copy(alpha = 0.45f)
                    )
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(SurahFilter.entries) { filter ->
                        val selected = state.selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectFilter(filter) },
                            label = {
                                Text(
                                    text = if (filter == SurahFilter.BOOKMARKED) {
                                        "${filter.label} (${state.bookmarkedSurahs.size})"
                                    } else {
                                        filter.label
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmCreamCard,
                                selectedLabelColor = DarkEmeraldInk,
                                containerColor = EmeraldCardLowest,
                                labelColor = WarmCreamMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = RichGold.copy(alpha = 0.4f),
                                selectedBorderColor = RichGold
                            ),
                            modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            if (!state.isOnline) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_offline_cache_status"),
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldCardLow,
                        border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = "Offline cache ready",
                                tint = LuminousGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Offline Mode • ${state.cachedSurahNumbers.size}/114 Surahs cached locally",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmCreamCard
                            )
                        }
                    }
                }
            }

            // 7. Surah List Items
            if (state.surahs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldCardLowest),
                        border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = RichGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No matching Surahs",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmCreamCard
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try clearing your search or switching the filter above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmCreamMuted
                            )
                        }
                    }
                }
            } else {
                items(
                    items = state.surahs,
                    key = { it.number }
                ) { surah ->
                    SurahDirectoryRow(
                        surah = surah,
                        isBookmarked = state.bookmarkedSurahs.contains(surah.number),
                        isOfflineReady = !state.isOnline && state.cachedSurahNumbers.contains(surah.number),
                        onClick = { onOpenSurah(surah.number) },
                        onToggleBookmark = { viewModel.toggleBookmark(surah.number) }
                    )
                }
            }

            // 8. Footer: Subtle Gold Privacy Policy Link
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GoldHairlineDivider(
                        modifier = Modifier.fillMaxWidth(0.5f),
                        alpha = 0.28f
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onOpenPrivacyPolicy,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("privacy_policy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PrivacyTip,
                            contentDescription = "Privacy Policy",
                            tint = LuminousGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Privacy Policy",
                            style = MaterialTheme.typography.labelLarge,
                            color = LuminousGold
                        )
                    }
                }
            }
        }
    }

    if (showUrduGuideModal) {
        UrduIslamicGuideModal(
            onDismiss = { showUrduGuideModal = false }
        )
    }

    if (showUmrahHajjGuideModal) {
        UmrahHajjGuideModal(
            onDismiss = { showUmrahHajjGuideModal = false }
        )
    }

    if (showAhkamDuasModal) {
        SalahAhkamAndDuasModal(
            onDismiss = { showAhkamDuasModal = false }
        )
    }

    if (showLocationPickerModal) {
        GlobalLocationPickerModal(
            activeLocation = selectedCity,
            locationSource = prefs.locationSource,
            isDetectingGps = isDetectingGps,
            gpsStatusMessage = gpsStatusMessage,
            onDetectGpsClick = {
                if (DeviceLocationResolver.hasLocationPermission(context)) {
                    runGpsDetection(true)
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    )
                }
            },
            onSelectCity = { cityId ->
                gpsStatusMessage = null
                viewModel.selectCity(cityId)
            },
            onSaveCustomLocation = { name, country, lat, lon, tzId ->
                gpsStatusMessage = null
                viewModel.saveCustomLocation(
                    name = name,
                    country = country,
                    latitude = lat,
                    longitude = lon,
                    timeZoneId = tzId,
                    source = LocationSource.MANUAL_CUSTOM
                )
            },
            onDismiss = { showLocationPickerModal = false }
        )
    }
}

@Composable
private fun HeroCountdownCard(
    schedule: DailyPrayerSchedule,
    liveTimeText: String,
    locationSource: LocationSource,
    fallbackNotice: String?,
    onChangeLocationClick: () -> Unit,
    onDismissFallback: () -> Unit,
    onOpenPrayerTimes: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenPrayerTimes)
            .testTag("hero_countdown_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
        border = BorderStroke(1.25.dp, RichGold)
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
                Surface(
                    onClick = onChangeLocationClick,
                    shape = RoundedCornerShape(50),
                    color = RichGold.copy(alpha = 0.14f),
                    border = BorderStroke(0.9.dp, RichGold.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .testTag("hero_location_selector_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (locationSource == LocationSource.DEVICE_GPS) {
                                Icons.Rounded.MyLocation
                            } else {
                                Icons.Rounded.LocationOn
                            },
                            contentDescription = "Select location",
                            tint = RichGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = schedule.city.name,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkEmeraldInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change city or GPS location",
                            tint = RichGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepEmeraldBg,
                    border = BorderStroke(0.75.dp, RichGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = "Current time",
                            tint = LuminousGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = liveTimeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = WarmCreamCard
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${schedule.city.country} • ${schedule.hijriDateText}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = DarkEmeraldInkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!fallbackNotice.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    onClick = onChangeLocationClick,
                    shape = RoundedCornerShape(10.dp),
                    color = RichGold.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_location_fallback_notice")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = fallbackNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkEmeraldInk,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissFallback,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss notice",
                                tint = RichGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "REMAINING TIME",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        ),
                        color = RichGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = schedule.countdownText,
                        fontFamily = PlayfairFontFamily,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp
                        ),
                        color = DarkEmeraldInk
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                val nextPrayer = schedule.nextPrayer
                if (nextPrayer != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = RichGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "TO ${nextPrayer.prayer.displayName.uppercase(Locale.ENGLISH)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = RichGold
                            )
                            Text(
                                text = nextPrayer.formattedTime,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DarkEmeraldInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FourColumnPrayerTimesRow(
    schedule: DailyPrayerSchedule,
    onOpenPrayerTimes: () -> Unit
) {
    val fourPrayers = remember(schedule) {
        val wanted = listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB)
        wanted.mapNotNull { target -> schedule.entries.firstOrNull { it.prayer == target } }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_times_4col_row")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Prayer Times",
                fontFamily = PlayfairFontFamily,
                style = MaterialTheme.typography.titleLarge,
                color = WarmCreamCard
            )
            TextButton(
                onClick = onOpenPrayerTimes,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Full Schedule",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuminousGold
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open prayer schedule",
                    tint = LuminousGold,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            fourPrayers.forEach { entry ->
                PrayerMiniCard(
                    entry = entry,
                    icon = prayerIconFor(entry.prayer),
                    onClick = onOpenPrayerTimes,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PrayerMiniCard(
    entry: PrayerTimeEntry,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_prayer_card_${entry.prayer.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = if (entry.isNext) EmeraldCardLow else EmeraldCardLowest,
        border = BorderStroke(
            width = if (entry.isNext) 1.5.dp else 0.9.dp,
            color = if (entry.isNext) LuminousGold else RichGold.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = entry.prayer.displayName,
                tint = if (entry.isNext) LuminousGold else RichGold,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = entry.prayer.displayName,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = WarmCreamCard,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = entry.formattedTime,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = if (entry.isNext) LuminousGold else WarmCreamMuted,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun prayerIconFor(prayer: PrayerName): ImageVector {
    return when (prayer) {
        PrayerName.FAJR -> Icons.Rounded.WbTwilight
        PrayerName.DHUHR -> Icons.Rounded.WbSunny
        PrayerName.ASR -> Icons.Rounded.LightMode
        PrayerName.MAGHRIB -> Icons.Rounded.NightsStay
        else -> Icons.Rounded.AccessTime
    }
}

@Composable
private fun DailyQuoteCard(
    quote: DailyQuote
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var copied by remember(quote.id) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    val shareText = buildString {
        appendLine(quote.arabicText)
        appendLine()
        appendLine(quote.pashtoTranslation)
        append("— ${quote.reference} | Qalb-ul-Quran")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_quote_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
        border = BorderStroke(1.25.dp, RichGold)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RichGold.copy(alpha = 0.14f),
                    border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = if (quote.isHadith) "DAILY QUOTE  •  HADITH" else "DAILY QUOTE  •  AAJ KI AYAT",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = RichGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = quote.reference,
                    style = MaterialTheme.typography.labelSmall,
                    color = DarkEmeraldInkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = quote.arabicText,
                fontFamily = AmiriFontFamily,
                fontSize = 21.sp,
                lineHeight = 36.sp,
                color = DarkEmeraldInk,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = TextDirection.Rtl
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))
            GoldHairlineDivider(alpha = 0.25f)
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = quote.pashtoTranslation,
                fontFamily = FontFamily.Default,
                fontSize = 15.sp,
                lineHeight = 25.sp,
                color = DarkEmeraldInk.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDirection = TextDirection.Rtl
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(shareText))
                        copied = true
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, RichGold),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("daily_quote_copy_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy daily quote",
                        tint = RichGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copied) "Copied" else "Copy",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = RichGold
                    )
                }

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Daily Quote"))
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RichGold,
                        contentColor = WarmCreamCard
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("daily_quote_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share daily quote",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueReadingHeroCard(
    lastReadSurah: SurahMeta,
    lastReadAyah: Int,
    bookmarkCount: Int,
    onResumeClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onResumeClick)
            .testTag("continue_reading_card"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.25.dp, RichGold),
        colors = CardDefaults.cardColors(containerColor = EmeraldCardLowest)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mosque_gold_silhouette),
                contentDescription = "Golden mosque silhouette illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.55f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                DeepEmeraldBg.copy(alpha = 0.92f),
                                EmeraldCardLowest.copy(alpha = 0.72f),
                                DeepEmeraldBg.copy(alpha = 0.28f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = WarmCreamCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.75.dp, RichGold)
                    ) {
                        Text(
                            text = "LAST READ  •  AYAH $lastReadAyah",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DarkEmeraldInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = "$bookmarkCount saved",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmCreamCard
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${lastReadSurah.number}. ${lastReadSurah.transliteration}",
                            fontFamily = PlayfairFontFamily,
                            style = MaterialTheme.typography.headlineLarge,
                            color = WarmCreamCard,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${lastReadSurah.englishTitle} • ${lastReadSurah.ayahCount} Ayahs",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmCreamMuted
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = lastReadSurah.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            color = LuminousGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onResumeClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RichGold,
                                contentColor = WarmCreamCard
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("resume_reading_button")
                        ) {
                            Text(
                                text = "Read",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Resume reading",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahDirectoryRow(
    surah: SurahMeta,
    isBookmarked: Boolean,
    isOfflineReady: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("surah_row_${surah.number}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CreamCircularNumberBadge(number = surah.number)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = surah.transliteration,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = WarmCreamCard,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isOfflineReady) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = "Available offline",
                            tint = LuminousGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${surah.englishTitle} • ${surah.ayahCount} Verses • ${surah.revelationType.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmCreamMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = surah.arabicName,
                fontFamily = AmiriFontFamily,
                fontSize = 22.sp,
                color = LuminousGold
            )

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("bookmark_surah_${surah.number}")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark Surah",
                    tint = if (isBookmarked) RichGold else WarmCreamMuted
                )
            }
        }
        GoldHairlineDivider(alpha = 0.2f)
    }
}
