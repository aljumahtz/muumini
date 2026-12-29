package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = DeepIslamicGreen,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = DeepIslamicGreen,
    secondary = AntiqueGold,
    onSecondary = Color(0xFF231B00),
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = Color(0xFF423200),
    tertiary = MidnightBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD7E3F4),
    onTertiaryContainer = MidnightBlue,
    background = CreamBackground,
    onBackground = InkDark,
    surface = CreamSurface,
    onSurface = InkDark,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WarmBorderLight,
    outlineVariant = Color(0xFFEDE5D4),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColors = darkColorScheme(
    primary = LuminousGold,
    onPrimary = Color(0xFF241B00),
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = ChampagneGold,
    secondary = EmeraldSoft,
    onSecondary = Color(0xFF002116),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = ChampagneGold,
    tertiary = Color(0xFF8AB4F8),
    onTertiary = MidnightBlue,
    tertiaryContainer = Color(0xFF1A324D),
    onTertiaryContainer = Color(0xFFD5E4F7),
    background = MidnightSurface,
    onBackground = IvoryText,
    surface = MidnightCard,
    onSurface = IvoryText,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = IvoryMuted,
    outline = SubtleBorderDark,
    outlineVariant = Color(0xFF1A352C),
    error = ErrorDark,
    onError = Color(0xFF601410),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFF9DEDC)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IslamicWishesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
