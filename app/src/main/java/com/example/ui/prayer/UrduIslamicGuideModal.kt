package com.example.ui.prayer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WaterDrop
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prayer.IslamicGuideCatalog
import com.example.data.prayer.PrayerRakaaOverview
import com.example.data.prayer.SalahStep
import com.example.data.prayer.WuzuStep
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

@Composable
fun UrduIslamicGuideButton(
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
            .testTag("open_urdu_guide_button")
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
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = "Offline Urdu Wuzu and Salah Guide",
                            tint = LuminousGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Wuzu & Salah Guide",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DarkEmeraldInk
                    )
                    Text(
                        text = "Offline Urdu step-by-step instructions",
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
                    text = "وضو و نماز",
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
fun UrduIslamicGuideModal(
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
                    .testTag("urdu_islamic_guide_modal")
            ) {
                // Header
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
                                text = "آف لائن اسلامی رہنمائی",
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
                            text = "وضو اور نماز کا مکمل طریقہ",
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
                            .testTag("urdu_guide_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Urdu guide",
                            tint = LuminousGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Two RTL Tabs: وضو کا طریقہ | نماز کا طریقہ
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UrduGuideTabChip(
                        label = "وضو کا طریقہ",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("urdu_guide_tab_wuzu")
                    )
                    UrduGuideTabChip(
                        label = "نماز کا طریقہ",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("urdu_guide_tab_salah")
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
                            WuzuNiyyahBannerCard()
                        }
                        items(
                            items = IslamicGuideCatalog.wuzuSteps,
                            key = { "wuzu_${it.stepNumber}" }
                        ) { step ->
                            WuzuStepCard(step = step)
                        }
                    } else {
                        item {
                            FivePrayersOverviewCard(
                                prayers = IslamicGuideCatalog.fivePrayersOverview
                            )
                        }
                        item {
                            Text(
                                text = "نماز ادا کرنے کا مرحلہ وار طریقہ",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    lineHeight = 32.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = LuminousGold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(
                            items = IslamicGuideCatalog.salahSteps,
                            key = { "salah_${it.stepNumber}" }
                        ) { step ->
                            SalahStepCard(step = step)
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
private fun UrduGuideTabChip(
    label: String,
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = UrduNastaliqFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 17.sp,
                    lineHeight = 28.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = if (selected) DarkEmeraldInk else WarmCreamMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WuzuNiyyahBannerCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wuzu_niyyah_card"),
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
                    text = IslamicGuideCatalog.wuzuNiyyahTitleUrdu,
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
                text = IslamicGuideCatalog.wuzuNiyyahNoteUrdu,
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

@Composable
private fun WuzuStepCard(step: WuzuStep) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wuzu_step_${step.stepNumber}"),
        shape = RoundedCornerShape(18.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            StepNumberGoldBadge(number = step.stepNumber)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = step.titleUrdu,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrduNastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            lineHeight = 30.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = DarkEmeraldInk,
                        modifier = Modifier.weight(1f)
                    )
                    if (step.badgeUrdu.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = RichGold.copy(alpha = 0.14f),
                            border = BorderStroke(0.75.dp, RichGold)
                        ) {
                            Text(
                                text = step.badgeUrdu,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 20.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = RichGold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = step.detailUrdu,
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
}

@Composable
private fun FivePrayersOverviewCard(
    prayers: List<PrayerRakaaOverview>
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("salah_rakaat_overview_card"),
        shape = RoundedCornerShape(18.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.25.dp, RichGold)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = RichGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "پانچوں نمازوں کی رکعات",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrduNastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        lineHeight = 30.sp,
                        textDirection = TextDirection.Rtl
                    ),
                    color = DarkEmeraldInk
                )
            }

            prayers.forEachIndexed { index, prayer ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RichGold.copy(alpha = 0.08f),
                    border = BorderStroke(0.75.dp, RichGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${prayer.prayerUrdu} (${prayer.prayerEnglish})",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    lineHeight = 26.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = DarkEmeraldInk
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = DeepEmeraldBg,
                                border = BorderStroke(0.75.dp, RichGold)
                            ) {
                                Text(
                                    text = "${prayer.farzCount} فرض",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = UrduNastaliqFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        lineHeight = 20.sp,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = LuminousGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = prayer.sunnahSummaryUrdu,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = UrduNastaliqFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                textDirection = TextDirection.Rtl
                            ),
                            color = RichGold
                        )
                        Text(
                            text = prayer.breakdownUrdu,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = UrduNastaliqFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 23.sp,
                                textDirection = TextDirection.Rtl
                            ),
                            color = DarkEmeraldInkSecondary
                        )
                    }
                }
                if (index == prayers.lastIndex) {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun SalahStepCard(step: SalahStep) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("salah_step_${step.stepNumber}"),
        shape = RoundedCornerShape(18.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            StepNumberGoldBadge(number = step.stepNumber)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.titleUrdu,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrduNastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 30.sp,
                        textDirection = TextDirection.Rtl
                    ),
                    color = DarkEmeraldInk
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = step.detailUrdu,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = UrduNastaliqFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 28.sp,
                        textDirection = TextDirection.Rtl
                    ),
                    color = DarkEmeraldInkSecondary
                )
                if (step.arabicRecitation.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = DeepEmeraldBg,
                        border = BorderStroke(0.9.dp, RichGold)
                    ) {
                        Text(
                            text = step.arabicRecitation,
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 32.sp,
                            color = WarmCreamCard,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                textDirection = TextDirection.Rtl
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepNumberGoldBadge(number: Int) {
    Surface(
        shape = CircleShape,
        color = DeepEmeraldBg,
        border = BorderStroke(1.25.dp, RichGold),
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = LuminousGold
            )
        }
    }
}
