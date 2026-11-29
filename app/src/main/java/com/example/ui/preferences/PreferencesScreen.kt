package com.example.ui.preferences

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.prayer.AsrMethod
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.CityCatalog
import com.example.data.preferences.FiqhSchool
import com.example.data.preferences.LocationSource
import com.example.data.quran.QariCatalog
import com.example.data.quran.SurahCatalog
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.UrduBrandHeader
import com.example.ui.prayer.GlobalLocationPickerModal
import com.example.ui.theme.AccentStyle
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.ThemeMode
import com.example.util.DeviceLocationResolver
import com.example.util.DeviceLocationResult
import kotlinx.coroutines.launch
import kotlin.math.roundToInt


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesScreen(
    viewModel: PreferencesViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* scheduling syncs reactively via DataStore & MainActivity */ }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showCalcMethodDialog by remember { mutableStateOf(false) }
    var showCityPickerSheet by remember { mutableStateOf(false) }
    var showTimezoneSheet by remember { mutableStateOf(false) }
    var showQariSheet by remember { mutableStateOf(false) }
    var showFiqhSheet by remember { mutableStateOf(false) }
    var isDetectingGps by remember { mutableStateOf(false) }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }

    val runGpsDetection: () -> Unit = {
        scope.launch {
            isDetectingGps = true
            gpsStatusMessage = null
            when (val result = DeviceLocationResolver.resolveCurrentLocation(context)) {
                is DeviceLocationResult.Success -> {
                    viewModel.updateCustomLocation(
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
                    gpsStatusMessage = "Location permission denied. Choose a city or enter coordinates below."
                }
                is DeviceLocationResult.Unavailable -> {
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
            gpsStatusMessage = "Location permission denied. Choose a city or enter coordinates below."
        }
    }

    val lastReadMeta = remember(prefs.lastReadSurah) {
        SurahCatalog.getByNumber(prefs.lastReadSurah)
    }
    val selectedCity = remember(prefs) {
        prefs.resolveActiveLocation()
    }
    val preferredQari = remember(prefs.preferredQariId) {
        QariCatalog.findById(prefs.preferredQariId)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "GLOBAL PROFILE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Profile & Settings",
                        fontFamily = PlayfairFontFamily,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                UrduBrandHeader(alignment = Alignment.End)
            }

            // Global Profile & Spiritual Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(54.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = "Profile avatar",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "As-salamu alaykum,",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = prefs.userName,
                                    fontFamily = PlayfairFontFamily,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile and goal",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    GoldHairlineDivider(alpha = 0.25f)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Global Identity Fields: Country/City, Timezone, Preferred Qari
                    ProfileFieldRow(
                        icon = Icons.Rounded.LocationOn,
                        label = "Country / City",
                        value = "${selectedCity.name}, ${selectedCity.country}",
                        onClick = { showCityPickerSheet = true },
                        testTag = "profile_city_row"
                    )
                    ProfileFieldRow(
                        icon = Icons.Rounded.Public,
                        label = "Timezone",
                        value = prefs.customTimezoneId.ifBlank { selectedCity.timeZoneId },
                        onClick = { showTimezoneSheet = true },
                        testTag = "profile_timezone_row"
                    )
                    ProfileFieldRow(
                        icon = Icons.Rounded.RecordVoiceOver,
                        label = "Preferred Qari",
                        value = preferredQari.name,
                        onClick = { showQariSheet = true },
                        testTag = "profile_qari_row"
                    )
                    ProfileFieldRow(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        label = "Fiqh / School of Thought (Optional)",
                        value = prefs.fiqhSchool.label,
                        onClick = { showFiqhSheet = true },
                        testTag = "profile_fiqh_row"
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    GoldHairlineDivider(alpha = 0.2f)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBlock(
                            label = "Last Read",
                            value = "${lastReadMeta.transliteration} :${prefs.lastReadAyah}"
                        )
                        StatBlock(
                            label = "Saved Surahs",
                            value = "${prefs.bookmarkedSurahs.size}"
                        )
                        StatBlock(
                            label = "Total Dhikr",
                            value = "${prefs.tasbeehLifetimeCount}"
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val goalProgress = (prefs.dailyDhikrCount.toFloat() / prefs.dailyDhikrGoal.coerceAtLeast(1).toFloat())
                        .coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Daily Dhikr Goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${prefs.dailyDhikrCount} / ${prefs.dailyDhikrGoal}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Section 1: Theme & Aesthetics
            PreferenceSectionCard(title = "APPEARANCE & ACCENTS") {
                Text(
                    text = "Surface Theme",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = prefs.themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.updateThemeMode(mode) },
                            label = {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Accent Palette",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccentStyle.entries.forEach { style ->
                        val selected = prefs.accentStyle == style
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.updateAccentStyle(style) },
                            label = {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("accent_style_${style.name.lowercase()}")
                        )
                    }
                }
            }

            // Section 2: Quran Typography & Reading
            PreferenceSectionCard(title = "QURAN READER") {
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
                    ),
                    modifier = Modifier.testTag("arabic_font_slider")
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        fontFamily = AmiriFontFamily,
                        fontSize = prefs.arabicFontSizeSp.sp,
                        lineHeight = (prefs.arabicFontSizeSp * 1.7f).sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                PreferenceToggleRow(
                    title = "Show Urdu Translation",
                    subtitle = "Display Urdu (ur.jalandhry) RTL beneath each Ayah",
                    checked = prefs.showUrduTranslation,
                    onCheckedChange = viewModel::updateShowUrduTranslation,
                    testTag = "pref_show_urdu"
                )
                GoldHairlineDivider(alpha = 0.14f)
                PreferenceToggleRow(
                    title = "Show Pashto Translation",
                    subtitle = "Display Pashto (ps.abdulwali) beneath each Ayah",
                    checked = prefs.showPashtoTranslation,
                    onCheckedChange = viewModel::updateShowPashtoTranslation,
                    testTag = "pref_show_pashto"
                )
                GoldHairlineDivider(alpha = 0.14f)
                PreferenceToggleRow(
                    title = "Show English Translation",
                    subtitle = "Display clear English translation under each Ayah",
                    checked = prefs.showTranslation,
                    onCheckedChange = viewModel::updateShowTranslation,
                    testTag = "pref_show_translation"
                )
                GoldHairlineDivider(alpha = 0.14f)
                PreferenceToggleRow(
                    title = "Show Transliteration",
                    subtitle = "Display phonetic Latin guide when bundled",
                    checked = prefs.showTransliteration,
                    onCheckedChange = viewModel::updateShowTransliteration,
                    testTag = "pref_show_transliteration"
                )
            }

            // Section 3: Prayer & Feedback
            PreferenceSectionCard(title = "PRAYER & FEEDBACK") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showCalcMethodDialog = true }
                        .minimumInteractiveComponentSize()
                        .padding(vertical = 8.dp)
                        .testTag("pref_calc_method"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Calculation Method",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = prefs.calculationMethod.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                GoldHairlineDivider(alpha = 0.14f)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Asr Juristic Method",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsrMethod.entries.forEach { method ->
                        val selected = prefs.asrMethod == method
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.updateAsrMethod(method) },
                            label = {
                                Text(
                                    text = if (method == AsrMethod.STANDARD) "Standard (1x)" else "Hanafi (2x)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                GoldHairlineDivider(alpha = 0.14f)

                PreferenceToggleRow(
                    title = "Prayer Time Notifications",
                    subtitle = "Reminders for Fajr, Dhuhr, Asr, Maghrib & Isha (${selectedCity.name})",
                    checked = prefs.prayerNotificationsEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.updatePrayerNotificationsEnabled(enabled)
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    testTag = "pref_prayer_notifications"
                )
                GoldHairlineDivider(alpha = 0.14f)
                PreferenceToggleRow(
                    title = "24-Hour Clock Format",
                    subtitle = "Use 24-hour times instead of AM/PM",
                    checked = prefs.use24HourFormat,
                    onCheckedChange = viewModel::updateUse24HourFormat,
                    testTag = "pref_24h_format"
                )
                GoldHairlineDivider(alpha = 0.14f)
                PreferenceToggleRow(
                    title = "Tasbeeh Vibration & Haptics",
                    subtitle = "Tactile feedback on counts and target milestones",
                    checked = prefs.hapticEnabled,
                    onCheckedChange = viewModel::updateHapticEnabled,
                    testTag = "pref_haptic_toggle"
                )
                GoldHairlineDivider(alpha = 0.14f)
                PreferenceToggleRow(
                    title = "Tasbeeh Auditory Feedback",
                    subtitle = "Soft click sound on taps and gentle chime at milestones",
                    checked = prefs.tasbeehSoundEnabled,
                    onCheckedChange = viewModel::updateTasbeehSoundEnabled,
                    testTag = "pref_tasbeeh_sound_toggle"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditProfileDialog) {
        var nameInput by remember {
            mutableStateOf(if (prefs.userName == "Guest") "" else prefs.userName)
        }
        var goalInput by remember { mutableStateOf(prefs.dailyDhikrGoal.toString()) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = {
                Text(
                    text = "Profile & Daily Goal",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 30) nameInput = it },
                        label = { Text("Display Name") },
                        placeholder = { Text("Guest (e.g., Ayesha, Fatima)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = { value ->
                            if (value.all { it.isDigit() } && value.length <= 5) {
                                goalInput = value
                            }
                        },
                        label = { Text("Daily Dhikr Goal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateUserName(nameInput)
                        goalInput.toIntOrNull()?.takeIf { it > 0 }?.let { viewModel.updateDailyDhikrGoal(it) }
                        showEditProfileDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCalcMethodDialog) {
        AlertDialog(
            onDismissRequest = { showCalcMethodDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = {
                Text(
                    text = "Prayer Calculation Method",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CalculationMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.updateCalculationMethod(method)
                                    showCalcMethodDialog = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.calculationMethod == method,
                                onClick = {
                                    viewModel.updateCalculationMethod(method)
                                    showCalcMethodDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = method.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCalcMethodDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showCityPickerSheet) {
        GlobalLocationPickerModal(
            activeLocation = selectedCity,
            locationSource = prefs.locationSource,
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
                viewModel.updateSelectedCity(cityId)
            },
            onSaveCustomLocation = { name, country, lat, lon, tzId ->
                gpsStatusMessage = null
                viewModel.updateCustomLocation(
                    name = name,
                    country = country,
                    latitude = lat,
                    longitude = lon,
                    timeZoneId = tzId,
                    source = LocationSource.MANUAL_CUSTOM
                )
            },
            onDismiss = { showCityPickerSheet = false }
        )
    }

    if (showTimezoneSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTimezoneSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Global Timezone",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(CityCatalog.commonTimezones) { tzId ->
                        val selected = tzId == prefs.customTimezoneId.ifBlank { selectedCity.timeZoneId }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.updateCustomTimezone(tzId)
                                    showTimezoneSheet = false
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(
                                0.75.dp,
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
                                Text(
                                    text = tzId,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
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
                    text = "Preferred Qari",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                QariCatalog.reciters.forEach { qari ->
                    val selected = qari.id == prefs.preferredQariId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel.updatePreferredQari(qari.id)
                                showQariSheet = false
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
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
                            Text(
                                text = qari.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showFiqhSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFiqhSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .testTag("fiqh_selector_sheet")
            ) {
                Text(
                    text = "Fiqh / School of Thought",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Optional • Stored strictly locally on your device",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                FiqhSchool.entries.forEach { school ->
                    val selected = school == prefs.fiqhSchool
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel.updateFiqhSchool(school)
                                showFiqhSheet = false
                            }
                            .minimumInteractiveComponentSize()
                            .testTag("fiqh_option_${school.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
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
                                    text = school.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = school.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected Fiqh",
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
}

@Composable
private fun ProfileFieldRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Text(
            text = "Edit",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PreferenceSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.8.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
