package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ArefRuqaaFontFamily
import com.example.ui.theme.DarkEmeraldInk
import com.example.ui.theme.RichGold
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.ui.theme.WarmCreamCard
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Static calligraphy branding header displaying "قلب القرآن" and "Admin • سالار احمد" underneath.
 */
@Composable
fun UrduBrandHeader(
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start,
    titleColor: Color = MaterialTheme.colorScheme.primary,
    adminLabelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    adminNameColor: Color = MaterialTheme.colorScheme.secondary
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = "قلب القرآن",
            style = TextStyle(
                fontFamily = ArefRuqaaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 44.sp,
                textDirection = TextDirection.Rtl
            ),
            color = titleColor
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Admin •",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp
                ),
                color = adminLabelColor
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "سالار احمد",
                style = TextStyle(
                    fontFamily = UrduNastaliqFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    lineHeight = 28.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = adminNameColor
            )
        }
    }
}

/**
 * Warm cream circular badge with rich gold border for numbered Surahs (01, 02, 03...).
 */
@Composable
fun CreamCircularNumberBadge(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val label = rememberZeroPaddedNumber(number)
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = WarmCreamCard,
        border = BorderStroke(1.25.dp, RichGold)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (number >= 100) 12.sp else 13.sp
                ),
                color = DarkEmeraldInk
            )
        }
    }
}

@Composable
private fun rememberZeroPaddedNumber(number: Int): String =
    String.format(Locale.ENGLISH, "%02d", number)

/**
 * Eight-pointed Islamic star / rub-el-hizb badge used to display Surah or Ayah numbers.
 */
@Composable
fun OctagramNumberBadge(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    strokeColor: Color = MaterialTheme.colorScheme.primary,
    fillColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
    textColor: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val radius = this.size.minDimension / 2f - 2.dp.toPx()
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            fun rotatedSquarePath(rotationDeg: Float): Path {
                val path = Path()
                for (i in 0 until 4) {
                    val angleRad = (rotationDeg + i * 90f) * PI.toFloat() / 180f
                    val x = center.x + radius * cos(angleRad)
                    val y = center.y + radius * sin(angleRad)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                return path
            }

            val squareA = rotatedSquarePath(0f)
            val squareB = rotatedSquarePath(45f)

            drawPath(path = squareA, color = fillColor)
            drawPath(path = squareB, color = fillColor)
            drawPath(path = squareA, color = strokeColor.copy(alpha = 0.8f), style = Stroke(width = 1.25.dp.toPx()))
            drawPath(path = squareB, color = strokeColor.copy(alpha = 0.8f), style = Stroke(width = 1.25.dp.toPx()))
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (number >= 100) 10.sp else 12.sp
            ),
            color = textColor
        )
    }
}

@Composable
fun GoldHairlineDivider(
    modifier: Modifier = Modifier,
    alpha: Float = 0.35f
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = alpha)
    )
}

@Composable
fun BismillahOrnament(
    modifier: Modifier = Modifier,
    showTranslation: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GoldHairlineDivider(modifier = Modifier.weight(1f), alpha = 0.4f)
            Text(
                text = "  ۞  ",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )
            GoldHairlineDivider(modifier = Modifier.weight(1f), alpha = 0.4f)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            fontFamily = AmiriFontFamily,
            fontSize = 26.sp,
            lineHeight = 42.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        if (showTranslation) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        GoldHairlineDivider(modifier = Modifier.fillMaxWidth(0.55f), alpha = 0.25f)
    }
}
