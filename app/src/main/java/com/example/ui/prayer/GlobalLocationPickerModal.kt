package com.example.ui.prayer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prayer.CityCatalog
import com.example.data.prayer.CityLocation
import com.example.data.preferences.LocationSource
import com.example.ui.theme.DarkEmeraldInk
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.EmeraldCardLow
import com.example.ui.theme.EmeraldCardLowest
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.RichGold
import com.example.ui.theme.WarmCreamCard
import com.example.ui.theme.WarmCreamMuted
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalLocationPickerModal(
    activeLocation: CityLocation,
    locationSource: LocationSource,
    isDetectingGps: Boolean,
    gpsStatusMessage: String?,
    onDetectGpsClick: () -> Unit,
    onSelectCity: (String) -> Unit,
    onSaveCustomLocation: (
        name: String,
        country: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedModeTab by remember {
        mutableIntStateOf(if (locationSource == LocationSource.MANUAL_CUSTOM) 1 else 0)
    }
    var searchQuery by remember { mutableStateOf("") }

    // Manual fields prefilled with current location
    var manualName by remember(activeLocation.name) {
        mutableStateOf(
            if (locationSource == LocationSource.MANUAL_CUSTOM) activeLocation.name else ""
        )
    }
    var manualCountry by remember(activeLocation.country) {
        mutableStateOf(
            if (locationSource == LocationSource.MANUAL_CUSTOM) activeLocation.country else ""
        )
    }
    var manualLat by remember(activeLocation.latitude) {
        val safeLat = activeLocation.latitude.takeIf { it.isFinite() } ?: 21.4225
        mutableStateOf(String.format(Locale.ENGLISH, "%.4f", safeLat))
    }
    var manualLon by remember(activeLocation.longitude) {
        val safeLon = activeLocation.longitude.takeIf { it.isFinite() } ?: 39.8262
        mutableStateOf(String.format(Locale.ENGLISH, "%.4f", safeLon))
    }
    var manualTz by remember(activeLocation.timeZoneId) {
        mutableStateOf(activeLocation.timeZoneId.ifBlank { TimeZone.getDefault().id })
    }
    var manualError by remember { mutableStateOf<String?>(null) }

    val availableTimezones = remember {
        val defaultTz = TimeZone.getDefault().id
        if (CityCatalog.commonTimezones.contains(defaultTz)) {
            CityCatalog.commonTimezones
        } else {
            listOf(defaultTz) + CityCatalog.commonTimezones
        }
    }

    val filteredCities = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            CityCatalog.cities
        } else {
            CityCatalog.cities.filter { city ->
                city.name.contains(q, ignoreCase = true) ||
                    city.country.contains(q, ignoreCase = true) ||
                    city.timeZoneId.contains(q, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepEmeraldBg,
        contentColor = WarmCreamCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .testTag("global_location_picker_modal"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GLOBAL LOCATION & PRAYER SYNC",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LuminousGold,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Select Location",
                        fontFamily = PlayfairFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmCreamCard
                    )
                    Text(
                        text = "Active: ${activeLocation.name}, ${activeLocation.country} • ${activeLocation.timeZoneId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmCreamMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close location selector",
                        tint = WarmCreamCard
                    )
                }
            }

            // Device GPS Auto-Detect Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !isDetectingGps, onClick = onDetectGpsClick)
                    .minimumInteractiveComponentSize()
                    .testTag("detect_gps_location_button"),
                shape = RoundedCornerShape(16.dp),
                color = WarmCreamCard,
                border = BorderStroke(1.25.dp, RichGold)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isDetectingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = RichGold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "Use device GPS location",
                                tint = RichGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isDetectingGps) "Detecting GPS Location…" else "Use Current Device Location",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DarkEmeraldInk
                            )
                            Text(
                                text = "Sync Prayer Times & countdown to your current coordinates",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkEmeraldInk.copy(alpha = 0.78f)
                            )
                        }
                    }
                    if (locationSource == LocationSource.DEVICE_GPS && !isDetectingGps) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Using GPS",
                            tint = RichGold
                        )
                    }
                }
            }

            // Fallback / Status Message when permission denied or GPS unavailable
            if (!gpsStatusMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("location_gps_status_banner"),
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldCardLow,
                    border = BorderStroke(0.75.dp, LuminousGold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = LuminousGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = gpsStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmCreamCard
                        )
                    }
                }
            }

            // Mode Tabs: Cities & Search | Manual / Coordinates
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldCardLowest,
                border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModePillTab(
                        label = "Popular & Search",
                        selected = selectedModeTab == 0,
                        onClick = { selectedModeTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("location_mode_cities")
                    )
                    ModePillTab(
                        label = "Manual / Coords",
                        selected = selectedModeTab == 1,
                        onClick = { selectedModeTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("location_mode_manual")
                    )
                }
            }

            if (selectedModeTab == 0) {
                // Popular Global Cities quick chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "POPULAR CITIES",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LuminousGold,
                        letterSpacing = 1.2.sp
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(CityCatalog.popularQuickCities, key = { "pop_${it.id}" }) { city ->
                            val isSelected = locationSource == LocationSource.CATALOG_CITY &&
                                activeLocation.id == city.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    onSelectCity(city.id)
                                    onDismiss()
                                },
                                label = {
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WarmCreamCard,
                                    selectedLabelColor = DarkEmeraldInk,
                                    containerColor = EmeraldCardLowest,
                                    labelColor = WarmCreamCard
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = RichGold.copy(alpha = 0.5f),
                                    selectedBorderColor = RichGold
                                ),
                                modifier = Modifier.testTag("popular_city_chip_${city.id}")
                            )
                        }
                    }
                }

                // Search input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_city_search_input"),
                    placeholder = {
                        Text(
                            text = "Search city, country, or timezone…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmCreamMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search global cities",
                            tint = RichGold
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear city search",
                                    tint = WarmCreamMuted
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = EmeraldCardLowest,
                        unfocusedContainerColor = EmeraldCardLowest,
                        focusedTextColor = WarmCreamCard,
                        unfocusedTextColor = WarmCreamCard,
                        focusedBorderColor = RichGold,
                        unfocusedBorderColor = RichGold.copy(alpha = 0.45f)
                    )
                )

                // Filtered Cities List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp, max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    if (filteredCities.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = EmeraldCardLowest,
                                border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No matching city found",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = WarmCreamCard
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Switch to 'Manual / Coords' above to enter any city, latitude/longitude, and timezone.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmCreamMuted
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredCities, key = { it.id }) { city ->
                            val isSelected = locationSource == LocationSource.CATALOG_CITY &&
                                activeLocation.id == city.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectCity(city.id)
                                        onDismiss()
                                    }
                                    .testTag("global_city_item_${city.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) WarmCreamCard else EmeraldCardLowest,
                                border = BorderStroke(
                                    if (isSelected) 1.25.dp else 0.75.dp,
                                    if (isSelected) RichGold else RichGold.copy(alpha = 0.4f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = if (isSelected) RichGold else LuminousGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "${city.name}, ${city.country}",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = if (isSelected) DarkEmeraldInk else WarmCreamCard
                                            )
                                            Text(
                                                text = city.timeZoneId,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isSelected) DarkEmeraldInk.copy(alpha = 0.75f) else WarmCreamMuted
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected city",
                                            tint = RichGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Manual City + Coordinates + Timezone Entry
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = EmeraldCardLowest,
                        unfocusedContainerColor = EmeraldCardLowest,
                        focusedTextColor = WarmCreamCard,
                        unfocusedTextColor = WarmCreamCard,
                        focusedLabelColor = LuminousGold,
                        unfocusedLabelColor = WarmCreamMuted,
                        focusedBorderColor = RichGold,
                        unfocusedBorderColor = RichGold.copy(alpha = 0.45f)
                    )

                    OutlinedTextField(
                        value = manualName,
                        onValueChange = {
                            if (it.length <= 40) manualName = it
                            manualError = null
                        },
                        label = { Text("City / Location Name") },
                        placeholder = { Text("e.g. Mardan, Abbottabad, Austin") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_city_name_input")
                    )

                    OutlinedTextField(
                        value = manualCountry,
                        onValueChange = { if (it.length <= 40) manualCountry = it },
                        label = { Text("Country / Region (Optional)") },
                        placeholder = { Text("e.g. Pakistan, USA") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = manualLat,
                            onValueChange = {
                                manualLat = it
                                manualError = null
                            },
                            label = { Text("Latitude") },
                            placeholder = { Text("-90 to 90") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manual_latitude_input")
                        )
                        OutlinedTextField(
                            value = manualLon,
                            onValueChange = {
                                manualLon = it
                                manualError = null
                            },
                            label = { Text("Longitude") },
                            placeholder = { Text("-180 to 180") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manual_longitude_input")
                        )
                    }

                    OutlinedTextField(
                        value = manualTz,
                        onValueChange = {
                            manualTz = it
                            manualError = null
                        },
                        label = { Text("Timezone ID") },
                        placeholder = { Text("e.g. Asia/Karachi") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = RichGold
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_timezone_input")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(availableTimezones, key = { it }) { tzId ->
                            val selected = manualTz.trim() == tzId
                            FilterChip(
                                selected = selected,
                                onClick = { manualTz = tzId },
                                label = {
                                    Text(
                                        text = tzId,
                                        style = MaterialTheme.typography.labelSmall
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
                                    borderColor = RichGold.copy(alpha = 0.45f),
                                    selectedBorderColor = RichGold
                                )
                            )
                        }
                    }

                    if (manualError != null) {
                        Text(
                            text = manualError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = LuminousGold
                        )
                    }

                    Button(
                        onClick = {
                            val parsedLat = manualLat.trim().toDoubleOrNull()
                            val parsedLon = manualLon.trim().toDoubleOrNull()
                            val cleanName = manualName.trim()
                            val cleanTz = manualTz.trim().ifBlank { TimeZone.getDefault().id }
                            val isValidTz = TimeZone.getAvailableIDs().contains(cleanTz)
                            when {
                                cleanName.isEmpty() -> {
                                    manualError = "Please enter a city or place name."
                                }
                                parsedLat == null || !parsedLat.isFinite() || parsedLat !in -90.0..90.0 -> {
                                    manualError = "Latitude must be a valid number between -90 and 90."
                                }
                                parsedLon == null || !parsedLon.isFinite() || parsedLon !in -180.0..180.0 -> {
                                    manualError = "Longitude must be a valid number between -180 and 180."
                                }
                                !isValidTz -> {
                                    manualError = "Please enter a valid IANA Timezone ID (e.g., Asia/Karachi) or tap a chip above."
                                }
                                else -> {
                                    onSaveCustomLocation(
                                        cleanName,
                                        manualCountry.trim().ifBlank { "Custom Location" },
                                        parsedLat,
                                        parsedLon,
                                        cleanTz
                                    )
                                    onDismiss()
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RichGold,
                            contentColor = WarmCreamCard
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("save_custom_location_button")
                    ) {
                        Text(
                            text = "Save & Sync Prayer Times",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) WarmCreamCard else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, RichGold) else null
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) DarkEmeraldInk else WarmCreamMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
