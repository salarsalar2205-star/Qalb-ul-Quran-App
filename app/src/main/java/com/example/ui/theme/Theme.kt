package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    CREAM_GOLD("Emerald & Gold"),
    DARK_OBSIDIAN("Obsidian Dark"),
    SYSTEM("System")
}

enum class AccentStyle(val label: String) {
    WARM_GOLD("Rich Gold"),
    ROYAL_GOLD("Luminous Gold"),
    EMERALD_GOLD("Emerald & Gold")
}

private fun buildEmeraldCreamGoldScheme(accent: AccentStyle): ColorScheme {
    val primary = when (accent) {
        AccentStyle.WARM_GOLD -> RichGold
        AccentStyle.ROYAL_GOLD -> LuminousGold
        AccentStyle.EMERALD_GOLD -> RichGold
    }
    val secondary = when (accent) {
        AccentStyle.ROYAL_GOLD -> RichGold
        else -> LuminousGold
    }
    val tertiary = when (accent) {
        AccentStyle.EMERALD_GOLD -> LuminousGold
        else -> MosqueEmeraldDark
    }

    return darkColorScheme(
        primary = primary,
        onPrimary = WarmCreamCard,
        primaryContainer = GoldEmeraldContainer,
        onPrimaryContainer = GoldEmeraldOnContainer,
        secondary = secondary,
        onSecondary = DarkEmeraldInk,
        secondaryContainer = EmeraldCardHigh,
        onSecondaryContainer = WarmCreamCard,
        tertiary = tertiary,
        onTertiary = DarkEmeraldInk,
        tertiaryContainer = OliveEmeraldContainer,
        onTertiaryContainer = OliveEmeraldOnContainer,
        background = DeepEmeraldBg,
        onBackground = WarmCreamCard,
        surface = DeepEmeraldSurface,
        onSurface = WarmCreamCard,
        surfaceVariant = EmeraldCard,
        onSurfaceVariant = WarmCreamMuted,
        surfaceContainerLowest = EmeraldCardLowest,
        surfaceContainerLow = EmeraldCardLow,
        surfaceContainer = EmeraldCard,
        surfaceContainerHigh = EmeraldCardHigh,
        surfaceContainerHighest = EmeraldOutline,
        outline = EmeraldOutline,
        outlineVariant = EmeraldOutlineSubtle,
        error = SoftCrimson,
        onError = DarkEmeraldInk
    )
}

private fun buildObsidianDarkScheme(accent: AccentStyle): ColorScheme {
    val primary = when (accent) {
        AccentStyle.WARM_GOLD -> AntiqueGoldDark
        AccentStyle.ROYAL_GOLD -> LuminousGold
        AccentStyle.EMERALD_GOLD -> MosqueEmeraldDark
    }
    val primaryContainer = when (accent) {
        AccentStyle.EMERALD_GOLD -> MosqueEmeraldContainerDark
        else -> AntiqueGoldContainerDark
    }
    val onPrimaryContainer = when (accent) {
        AccentStyle.EMERALD_GOLD -> MosqueEmeraldOnContainerDark
        else -> AntiqueGoldOnContainerDark
    }

    return darkColorScheme(
        primary = primary,
        onPrimary = ObsidianBlack,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = LuminousGold,
        onSecondary = ObsidianBlack,
        secondaryContainer = CharcoalSurfaceHigh,
        onSecondaryContainer = WarmAlabaster,
        tertiary = MosqueEmeraldDark,
        onTertiary = ObsidianBlack,
        tertiaryContainer = MosqueEmeraldContainerDark,
        onTertiaryContainer = MosqueEmeraldOnContainerDark,
        background = ObsidianBlack,
        onBackground = WarmAlabaster,
        surface = DeepCharcoal,
        onSurface = WarmAlabaster,
        surfaceVariant = CharcoalSurface,
        onSurfaceVariant = MutedStone,
        surfaceContainerLowest = ObsidianBlack,
        surfaceContainerLow = CharcoalSurfaceLow,
        surfaceContainer = CharcoalSurface,
        surfaceContainerHigh = CharcoalSurfaceHigh,
        surfaceContainerHighest = CharcoalOutline,
        outline = CharcoalOutline,
        outlineVariant = CharcoalOutlineSubtle,
        error = Color(0xFFCF6679),
        onError = ObsidianBlack
    )
}

val QalbShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun QalbUlQuranTheme(
    themeMode: ThemeMode = ThemeMode.CREAM_GOLD,
    accentStyle: AccentStyle = AccentStyle.WARM_GOLD,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        ThemeMode.CREAM_GOLD -> buildEmeraldCreamGoldScheme(accentStyle)
        ThemeMode.DARK_OBSIDIAN -> buildObsidianDarkScheme(accentStyle)
        ThemeMode.SYSTEM -> if (isSystemInDarkTheme()) {
            buildObsidianDarkScheme(accentStyle)
        } else {
            buildEmeraldCreamGoldScheme(accentStyle)
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QalbTypography,
        shapes = QalbShapes,
        content = content
    )
}
