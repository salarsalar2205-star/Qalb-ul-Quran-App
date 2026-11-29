package com.example.ui.prayer

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.core.content.ContextCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.prayer.CityCatalog
import com.example.data.prayer.CityLocation
import com.example.data.prayer.PrayerName
import com.example.data.prayer.PrayerTimeEntry
import com.example.data.preferences.LocationSource
import com.example.notifications.PrayerNotificationScheduler
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.PlayfairFontFamily
import com.example.util.DeviceLocationResolver
import com.example.util.DeviceLocationResult
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerAndQiblaScreen(
    viewModel: PrayerViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCitySheet by remember { mutableStateOf(false) }
    var showWorldClockSheet by remember { mutableStateOf(false) }
    var showUrduGuideModal by remember { mutableStateOf(false) }
    var showUmrahHajjGuideModal by remember { mutableStateOf(false) }
    var showAhkamDuasModal by remember { mutableStateOf(false) }
    var isDetectingGps by remember { mutableStateOf(false) }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }

    val runGpsDetection: () -> Unit = {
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
                    gpsStatusMessage = "Location permission denied. Choose a city or enter coordinates below."
                }
                is DeviceLocationResult.Unavailable -> {
                    viewModel.markAutoLocationAttempted()
                    gpsStatusMessage = result.reason
                }
            }
            isDetectingGps = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            runGpsDetection()
        } else {
            viewModel.markAutoLocationAttempted()
            gpsStatusMessage = "Location permission denied. Choose any city or enter coordinates below."
        }
    }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    var testAlertSent by remember { mutableStateOf(false) }
    var pendingTestAlertAfterGrant by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            viewModel.rescheduleReminders()
            if (pendingTestAlertAfterGrant) {
                testAlertSent = viewModel.sendTestNotification()
            }
        }
        pendingTestAlertAfterGrant = false
    }

    val ensureNotificationPermissionOrRun: (runAfter: () -> Unit, isTest: Boolean) -> Unit =
        { runAfter, isTest ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                pendingTestAlertAfterGrant = isTest
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                runAfter()
            }
        }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Title + City Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SALAH, QIBLA & WORLD CLOCK",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.8.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Prayer & Time",
                        fontFamily = PlayfairFontFamily,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Surface(
                    onClick = { showCitySheet = true },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("select_city_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.locationSource == LocationSource.DEVICE_GPS) {
                                Icons.Rounded.MyLocation
                            } else {
                                Icons.Rounded.LocationOn
                            },
                            contentDescription = "Select city",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.selectedCity.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Hero Horizon Banner
            PrayerHeroCard(state = state, onCityClick = { showCitySheet = true })

            // Segmented Toggle: Prayer Times | Qibla | Global Time
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SegmentedTabButton(
                        title = "Prayers",
                        icon = Icons.Rounded.AccessTime,
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_prayer_times")
                    )
                    SegmentedTabButton(
                        title = "Qibla",
                        icon = Icons.Rounded.Explore,
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_qibla_compass")
                    )
                    SegmentedTabButton(
                        title = "Global Time",
                        icon = Icons.Rounded.Public,
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_global_time")
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        UrduIslamicGuideButton(
                            onClick = { showUrduGuideModal = true },
                            modifier = Modifier.testTag("prayer_screen_urdu_guide_button")
                        )

                        UmrahHajjGuideButton(
                            onClick = { showUmrahHajjGuideModal = true },
                            modifier = Modifier.testTag("prayer_screen_umrah_hajj_guide_button")
                        )

                        AhkamSalahDuasButton(
                            onClick = { showAhkamDuasModal = true },
                            modifier = Modifier.testTag("prayer_screen_ahkam_duas_guide_button")
                        )

                        PrayerRemindersCard(
                            state = state,
                            hasNotificationPermission = hasNotificationPermission,
                            testAlertSent = testAlertSent,
                            onMasterToggle = { enabled ->
                                if (enabled) {
                                    viewModel.updatePrayerNotificationsEnabled(true)
                                    ensureNotificationPermissionOrRun(
                                        { viewModel.rescheduleReminders() },
                                        false
                                    )
                                } else {
                                    viewModel.updatePrayerNotificationsEnabled(false)
                                }
                            },
                            onRequestPermission = {
                                ensureNotificationPermissionOrRun(
                                    { viewModel.rescheduleReminders() },
                                    false
                                )
                            },
                            onTogglePrayer = { prayer ->
                                viewModel.togglePrayerNotification(prayer)
                            },
                            onSelectOffset = viewModel::updatePrayerReminderOffsetMinutes,
                            onSendTestAlert = {
                                ensureNotificationPermissionOrRun(
                                    { testAlertSent = viewModel.sendTestNotification() },
                                    true
                                )
                            }
                        )

                        state.schedule.entries.forEach { entry ->
                            val isReminderEnabled = entry.prayer.isFard &&
                                state.prayerNotificationsEnabled &&
                                state.enabledPrayerNotifications.contains(entry.prayer)
                            PrayerTimelineRow(
                                entry = entry,
                                isReminderEnabled = isReminderEnabled,
                                onToggleReminder = if (entry.prayer.isFard) {
                                    {
                                        if (!state.prayerNotificationsEnabled) {
                                            viewModel.updatePrayerNotificationsEnabled(true)
                                        }
                                        viewModel.togglePrayerNotification(entry.prayer)
                                        ensureNotificationPermissionOrRun(
                                            { viewModel.rescheduleReminders() },
                                            false
                                        )
                                    }
                                } else null
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Method: ${state.methodShortName}  •  Asr: ${state.asrMethodName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                1 -> {
                    QiblaCompassSection(
                        city = state.selectedCity,
                        qiblaBearing = state.qiblaBearingDegrees,
                        distanceKm = state.distanceToMakkahKm
                    )
                }
                else -> {
                    GlobalTimeSection(
                        homeTimezoneId = state.homeTimezoneId,
                        entries = state.worldClockEntries,
                        onCustomizeCities = { showWorldClockSheet = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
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

    if (showCitySheet) {
        GlobalLocationPickerModal(
            activeLocation = state.selectedCity,
            locationSource = state.locationSource,
            isDetectingGps = isDetectingGps,
            gpsStatusMessage = gpsStatusMessage,
            onDetectGpsClick = {
                if (DeviceLocationResolver.hasLocationPermission(context)) {
                    runGpsDetection()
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
            onDismiss = { showCitySheet = false }
        )
    }

    if (showWorldClockSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWorldClockSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Global Time Cities",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose cities to display in your World Clock",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(CityCatalog.cities, key = { it.id }) { city ->
                        val isPinned = state.worldClockCityIds.contains(city.id)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.toggleWorldClockCity(city.id) }
                                .testTag("world_city_toggle_${city.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isPinned) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            border = BorderStroke(
                                0.75.dp,
                                if (isPinned) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${city.name}, ${city.country}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = city.timeZoneId,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Checkbox(
                                    checked = isPinned,
                                    onCheckedChange = { viewModel.toggleWorldClockCity(city.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerHeroCard(
    state: PrayerQiblaUiState,
    onCityClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCityClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_prayer_horizon),
                contentDescription = "Twilight mosque horizon",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.28f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.84f),
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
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
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = state.schedule.hijriDateText,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = state.schedule.gregorianDateText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${state.selectedCity.name}, ${state.selectedCity.country}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End
                    )
                }

                val next = state.schedule.nextPrayer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = if (next != null) "NEXT: ${next.prayer.displayName.uppercase()}" else "TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = state.schedule.countdownText,
                            fontFamily = PlayfairFontFamily,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (next != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = next.prayer.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = next.formattedTime,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = if (selected) BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)) else null
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GlobalTimeSection(
    homeTimezoneId: String,
    entries: List<WorldClockEntry>,
    onCustomizeCities: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "WORLD CLOCKS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.6.sp
                )
                Text(
                    text = "Relative to $homeTimezoneId",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = onCustomizeCities,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("customize_world_cities_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Cities",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        entries.forEach { entry ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("world_clock_row_${entry.city.id}"),
                shape = RoundedCornerShape(18.dp),
                color = if (entry.isHomeCity) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                },
                border = BorderStroke(
                    if (entry.isHomeCity) 1.25.dp else 0.75.dp,
                    if (entry.isHomeCity) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = entry.city.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Text(
                                    text = entry.utcOffsetLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${entry.city.country} • ${entry.relativeDeltaLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Next prayer: ${entry.nextPrayerLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = entry.formattedTime,
                            fontFamily = PlayfairFontFamily,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = entry.formattedDate,
                            style = MaterialTheme.typography.bodySmall,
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
private fun PrayerRemindersCard(
    state: PrayerQiblaUiState,
    hasNotificationPermission: Boolean,
    testAlertSent: Boolean,
    onMasterToggle: (Boolean) -> Unit,
    onRequestPermission: () -> Unit,
    onTogglePrayer: (PrayerName) -> Unit,
    onSelectOffset: (Int) -> Unit,
    onSendTestAlert: () -> Unit
) {
    val activeCount = state.enabledPrayerNotifications.count { it.isFard }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_reminders_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (state.prayerNotificationsEnabled) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Rounded.NotificationsOff
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Prayer Reminders • ${state.selectedCity.name}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.prayerNotificationsEnabled) {
                                "$activeCount/5 Fard prayers • ${state.nextReminderLabel}"
                            } else {
                                "Notifications paused — tap switch to enable"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = state.prayerNotificationsEnabled,
                    onCheckedChange = onMasterToggle,
                    modifier = Modifier.testTag("prayer_reminders_master_switch")
                )
            }

            if (state.prayerNotificationsEnabled && !hasNotificationPermission) {
                Button(
                    onClick = onRequestPermission,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("grant_notification_permission_button")
                ) {
                    Text(
                        text = "Allow Notification Permission",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (state.prayerNotificationsEnabled) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PrayerNotificationScheduler.FARD_PRAYERS.forEach { prayer ->
                        val selected = state.enabledPrayerNotifications.contains(prayer)
                        FilterChip(
                            selected = selected,
                            onClick = { onTogglePrayer(prayer) },
                            label = {
                                Text(
                                    text = prayer.displayName,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("prayer_notify_${prayer.name.lowercase()}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0 to "At time", 5 to "5m", 10 to "10m", 15 to "15m").forEach { (mins, label) ->
                            val selected = state.prayerReminderOffsetMinutes == mins
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectOffset(mins) },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("prayer_offset_$mins")
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onSendTestAlert,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("test_prayer_notification_button")
                    ) {
                        Text(
                            text = if (testAlertSent) "Sent ✓" else "Test Alert",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimelineRow(
    entry: PrayerTimeEntry,
    isReminderEnabled: Boolean = false,
    onToggleReminder: (() -> Unit)? = null
) {
    val icon = when (entry.prayer) {
        PrayerName.FAJR -> Icons.Rounded.WbTwilight
        PrayerName.SUNRISE -> Icons.Rounded.WbSunny
        PrayerName.DHUHR -> Icons.Rounded.WbSunny
        PrayerName.ASR -> Icons.Rounded.WbSunny
        PrayerName.MAGHRIB -> Icons.Rounded.WbTwilight
        PrayerName.ISHA -> Icons.Rounded.NightsStay
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_row_${entry.prayer.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = if (entry.isNext) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (entry.isNext) 1.25.dp else 0.75.dp,
            color = if (entry.isNext) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (entry.isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                            else MaterialTheme.colorScheme.surfaceContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (entry.isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.prayer.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (entry.isNext) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "NEXT",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = entry.prayer.arabicName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.formattedTime,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = if (entry.isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (onToggleReminder != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onToggleReminder,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("prayer_row_bell_${entry.prayer.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = if (isReminderEnabled) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Rounded.NotificationsOff
                            },
                            contentDescription = if (isReminderEnabled) {
                                "Disable ${entry.prayer.displayName} reminder"
                            } else {
                                "Enable ${entry.prayer.displayName} reminder"
                            },
                            tint = if (isReminderEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            },
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassSection(
    city: CityLocation,
    qiblaBearing: Float,
    distanceKm: Int
) {
    val context = LocalContext.current
    var azimuthDegrees by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasAccel = false
        var hasMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                sensorAvailable = true
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val rotationMatrix = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDegrees = smoothAngle(azimuthDegrees, deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasAccel = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (event.sensor.type != Sensor.TYPE_ROTATION_VECTOR && hasAccel && hasMag) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(r, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDegrees = smoothAngle(azimuthDegrees, deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val relativeQibla = ((qiblaBearing - azimuthDegrees + 360f) % 360f)
    val shortestDiff = abs(((relativeQibla + 180f) % 360f) - 180f)
    val isAligned = sensorAvailable && shortestDiff <= 4f

    val animatedCompassRotation by animateFloatAsState(
        targetValue = if (sensorAvailable) -azimuthDegrees else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "compass_dial"
    )

    val goldColor = MaterialTheme.colorScheme.primary
    val emeraldColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (isAligned) 1.5.dp else 0.75.dp,
            color = if (isAligned) emeraldColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isAligned) "FACING QIBLA" else "QIBLA DIRECTION",
                style = MaterialTheme.typography.labelSmall,
                color = if (isAligned) emeraldColor else goldColor,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${qiblaBearing.roundToInt()}° from True North",
                fontFamily = PlayfairFontFamily,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (distanceKm == 0) "Within Makkah al-Mukarramah"
                else "$distanceKm km to Holy Kaaba • ${city.name}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 10.dp.toPx()

                    drawCircle(
                        color = surfaceColor,
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        color = if (isAligned) emeraldColor else goldColor.copy(alpha = 0.65f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    rotate(degrees = animatedCompassRotation, pivot = center) {
                        for (deg in 0 until 360 step 15) {
                            val rad = (deg - 90f) * PI.toFloat() / 180f
                            val isCardinal = deg % 90 == 0
                            val tickInner = radius - (if (isCardinal) 16.dp.toPx() else 9.dp.toPx())
                            val tickOuter = radius - 3.dp.toPx()
                            drawLine(
                                color = if (deg == 0) goldColor else outlineColor,
                                start = Offset(
                                    center.x + tickInner * cos(rad),
                                    center.y + tickInner * sin(rad)
                                ),
                                end = Offset(
                                    center.x + tickOuter * cos(rad),
                                    center.y + tickOuter * sin(rad)
                                ),
                                strokeWidth = if (isCardinal) 2.5.dp.toPx() else 1.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        rotate(degrees = qiblaBearing, pivot = center) {
                            val needleColor = if (isAligned) emeraldColor else goldColor
                            val tip = Offset(center.x, center.y - radius + 16.dp.toPx())
                            val leftWing = Offset(center.x - 10.dp.toPx(), center.y)
                            val rightWing = Offset(center.x + 10.dp.toPx(), center.y)
                            val needlePath = Path().apply {
                                moveTo(tip.x, tip.y)
                                lineTo(rightWing.x, rightWing.y)
                                lineTo(center.x, center.y + 18.dp.toPx())
                                lineTo(leftWing.x, leftWing.y)
                                close()
                            }
                            drawPath(path = needlePath, color = needleColor)

                            drawCircle(
                                color = needleColor,
                                radius = 7.dp.toPx(),
                                center = tip
                            )
                        }
                    }

                    drawCircle(
                        color = onSurfaceColor,
                        radius = 5.dp.toPx(),
                        center = center
                    )
                }

                Text(
                    text = if (sensorAvailable) "Heading ${azimuthDegrees.roundToInt()}°" else "North = 0°",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 26.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (sensorAvailable) {
                    "Hold your device flat and rotate until the golden needle points straight ahead."
                } else {
                    "Magnetometer sensor unavailable on this device. Face ${qiblaBearing.roundToInt()}° clockwise from True North."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun smoothAngle(current: Float, target: Float): Float {
    val diff = ((target - current + 540f) % 360f) - 180f
    return (current + diff * 0.18f + 360f) % 360f
}
