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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mosque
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
import com.example.data.prayer.HajjDayStep
import com.example.data.prayer.IslamicGuideCatalog
import com.example.data.prayer.UmrahStep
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
fun UmrahHajjGuideButton(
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
            .testTag("open_umrah_hajj_guide_button")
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
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = "Offline Urdu Umrah and Hajj Guide",
                            tint = LuminousGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Umrah & Hajj Guide",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DarkEmeraldInk
                    )
                    Text(
                        text = "Offline Urdu pilgrimage step-by-step guide",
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
                    text = "عمرہ و حج",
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
fun UmrahHajjGuideModal(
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
                    .testTag("umrah_hajj_guide_modal")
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
                                text = "آف لائن حج و عمرہ رہنمائی",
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
                            text = "عمرہ اور حج کا مکمل طریقہ",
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
                            .testTag("umrah_hajj_guide_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Umrah and Hajj guide",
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
                    PilgrimageTabChip(
                        label = "عمرہ کا طریقہ",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("umrah_hajj_tab_umrah")
                    )
                    PilgrimageTabChip(
                        label = "حج کا طریقہ",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("umrah_hajj_tab_hajj")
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
                            PilgrimageIntroBannerCard(
                                titleUrdu = IslamicGuideCatalog.umrahIntroTitleUrdu,
                                bodyUrdu = IslamicGuideCatalog.umrahIntroNoteUrdu,
                                tag = "umrah_intro_card"
                            )
                        }
                        items(
                            items = IslamicGuideCatalog.umrahSteps,
                            key = { "umrah_${it.stepNumber}" }
                        ) { step ->
                            UmrahStepCard(step = step)
                        }
                    } else {
                        item {
                            PilgrimageIntroBannerCard(
                                titleUrdu = IslamicGuideCatalog.hajjIntroTitleUrdu,
                                bodyUrdu = IslamicGuideCatalog.hajjIntroNoteUrdu,
                                tag = "hajj_intro_card"
                            )
                        }
                        items(
                            items = IslamicGuideCatalog.hajjSteps,
                            key = { "hajj_${it.stepNumber}" }
                        ) { step ->
                            HajjDayStepCard(step = step)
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
private fun PilgrimageTabChip(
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
private fun PilgrimageIntroBannerCard(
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

@Composable
private fun UmrahStepCard(step: UmrahStep) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("umrah_step_${step.stepNumber}"),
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
            PilgrimageStepBadge(number = step.stepNumber)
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
                            fontSize = 17.sp,
                            lineHeight = 31.sp,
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
private fun HajjDayStepCard(step: HajjDayStep) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hajj_step_${step.stepNumber}"),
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
            PilgrimageStepBadge(number = step.stepNumber)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepEmeraldBg,
                    border = BorderStroke(0.75.dp, RichGold)
                ) {
                    Text(
                        text = step.dayBadgeUrdu,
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
                Spacer(modifier = Modifier.height(6.dp))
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
                            fontSize = 17.sp,
                            lineHeight = 31.sp,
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
private fun PilgrimageStepBadge(number: Int) {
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
