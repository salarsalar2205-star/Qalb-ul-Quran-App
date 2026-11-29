package com.example.ui.prayer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prayer.AhkamCategory
import com.example.data.prayer.MasnoonDua
import com.example.data.prayer.SalahAhkamAndDuasCatalog
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DarkEmeraldInk
import com.example.ui.theme.DarkEmeraldInkSecondary
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.EmeraldCardLowest
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.RichGold
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.ui.theme.WarmCreamCard
import com.example.ui.theme.WarmCreamMuted
import kotlinx.coroutines.delay

@Composable
fun AhkamSalahDuasButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.25.dp, RichGold),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("open_ahkam_duas_guide_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = DeepEmeraldBg,
                    border = BorderStroke(1.dp, RichGold),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "Offline Salah Ahkam and Masnoon Duas",
                            tint = LuminousGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Salah Ahkam & Masnoon Duas",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DarkEmeraldInk
                    )
                    Text(
                        text = "Offline Farz, Sunnah, Mustahab, Makrooh & Duas",
                        style = MaterialTheme.typography.labelSmall,
                        color = DarkEmeraldInkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = RichGold.copy(alpha = 0.14f),
                border = BorderStroke(0.9.dp, RichGold)
            ) {
                Text(
                    text = "احکام و دعائیں",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = UrduNastaliqFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        textDirection = TextDirection.Rtl
                    ),
                    color = DarkEmeraldInk,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalahAhkamAndDuasModal(
    onDismiss: () -> Unit,
    initialTab: Int = 0
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepEmeraldBg,
        contentColor = WarmCreamCard,
        dragHandle = null
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .testTag("ahkam_duas_guide_modal")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldCardLowest,
                            border = BorderStroke(0.75.dp, RichGold)
                        ) {
                            Text(
                                text = "آف لائن فقہی احکام و دعائیں",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 20.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = LuminousGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "احکامِ نماز اور مسنون دعائیں",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = UrduNastaliqFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 23.sp,
                                lineHeight = 36.sp,
                                textDirection = TextDirection.Rtl
                            ),
                            color = WarmCreamCard
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ahkam_duas_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Salah Ahkam and Masnoon Duas",
                            tint = LuminousGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AhkamDuasTabChip(
                        title = "احکامِ نماز",
                        subtitle = "فرض، سنت، مستحب، مکروہات",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ahkam_duas_tab_ahkam")
                    )
                    AhkamDuasTabChip(
                        title = "مسنون دعائیں",
                        subtitle = "روزمرہ کی دعائیں",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ahkam_duas_tab_duas")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                GoldHairlineDivider(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    alpha = 0.35f
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedTab == 0) {
                        item {
                            GuideIntroBannerCard(
                                titleUrdu = SalahAhkamAndDuasCatalog.ahkamHeaderTitleUrdu,
                                bodyUrdu = SalahAhkamAndDuasCatalog.ahkamHeaderNoteUrdu,
                                tag = "ahkam_intro_card"
                            )
                        }
                        items(
                            items = SalahAhkamAndDuasCatalog.ahkamCategories,
                            key = { "ahkam_${it.id}" }
                        ) { category ->
                            AhkamCategoryCard(category = category)
                        }
                    } else {
                        item {
                            GuideIntroBannerCard(
                                titleUrdu = SalahAhkamAndDuasCatalog.duasHeaderTitleUrdu,
                                bodyUrdu = SalahAhkamAndDuasCatalog.duasHeaderNoteUrdu,
                                tag = "duas_intro_card"
                            )
                        }
                        items(
                            items = SalahAhkamAndDuasCatalog.masnoonDuas,
                            key = { "dua_${it.id}" }
                        ) { dua ->
                            MasnoonDuaCard(dua = dua)
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AhkamDuasTabChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) WarmCreamCard else EmeraldCardLowest,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.9.dp,
            color = if (selected) RichGold else RichGold.copy(alpha = 0.5f)
        ),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 17.sp,
                    lineHeight = 26.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = if (selected) DarkEmeraldInk else WarmCreamMuted,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 18.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = if (selected) RichGold else WarmCreamMuted.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun GuideIntroBannerCard(
    titleUrdu: String,
    bodyUrdu: String,
    tag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.25.dp, RichGold)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = RichGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = titleUrdu,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrduNastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 30.sp,
                        textDirection = TextDirection.Rtl
                    ),
                    color = DarkEmeraldInk
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = bodyUrdu,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 28.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = DarkEmeraldInkSecondary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AhkamCategoryCard(category: AhkamCategory) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ahkam_section_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepEmeraldBg,
                    border = BorderStroke(0.9.dp, RichGold)
                ) {
                    Text(
                        text = category.badgeUrdu,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrduNastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = LuminousGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = category.titleUrdu,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    lineHeight = 31.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = DarkEmeraldInk
            )

            Text(
                text = category.summaryUrdu,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 28.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = DarkEmeraldInkSecondary
            )

            if (category.id == "farz") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SalahAhkamAndDuasCatalog.fardFivePrayersSummary.forEach { (prayer, count) ->
                        RakaaSummaryPill(prayer = prayer, detail = count)
                    }
                }
            } else if (category.id == "sunnah") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SalahAhkamAndDuasCatalog.sunnahMuakkadahSummary.forEach { (prayer, detail) ->
                        RakaaSummaryPill(prayer = prayer, detail = detail)
                    }
                }
            }

            category.highlightsUrdu.forEach { point ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = RichGold
                    )
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = UrduNastaliqFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 28.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = DarkEmeraldInk,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (category.noteUrdu.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = RichGold.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = category.noteUrdu,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrduNastaliqFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 24.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = DarkEmeraldInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RakaaSummaryPill(
    prayer: String,
    detail: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = RichGold.copy(alpha = 0.12f),
        border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = prayer,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = DarkEmeraldInk
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 21.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = RichGold
            )
        }
    }
}

@Composable
private fun MasnoonDuaCard(dua: MasnoonDua) {
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var copied by remember(dua.id) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1600L)
            copied = false
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("masnoon_dua_card_${dua.id}"),
        shape = RoundedCornerShape(18.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dua.titleUrdu,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrduNastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            lineHeight = 30.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = DarkEmeraldInk
                    )
                    Text(
                        text = dua.occasionUrdu,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrduNastaliqFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 20.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = RichGold
                    )
                }

                IconButton(
                    onClick = {
                        clipboardManager.setText(
                            AnnotatedString("${dua.titleUrdu}\n${dua.arabicText}\n${dua.urduTranslation}")
                        )
                        copied = true
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("copy_dua_${dua.id}")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy Masnoon Dua",
                        tint = RichGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = DeepEmeraldBg,
                border = BorderStroke(0.9.dp, RichGold)
            ) {
                Text(
                    text = dua.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 34.sp,
                    color = WarmCreamCard,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDirection = TextDirection.Rtl
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Text(
                text = dua.urduTranslation,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 28.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = DarkEmeraldInkSecondary
            )
        }
    }
}
