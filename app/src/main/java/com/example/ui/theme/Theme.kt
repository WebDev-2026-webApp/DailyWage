package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SheetPalette(
    val headerBg: Color,
    val headerText: Color,
    val stripeAlt: Color,
    val totalBg: Color,
    val gridBorder: Color,
    val rateTwoBg: Color,
    val rateTwoFg: Color,
    val rateTwoBorder: Color,
    val rateOneBg: Color,
    val rateOneFg: Color,
    val rateOneBorder: Color,
    val dangerBg: Color,
    val dangerFg: Color,
    val previewBg: Color,
    val previewAccent: Color,
)

private val LightSheetPalette = SheetPalette(
    headerBg = SheetHeaderBg,
    headerText = SheetHeaderText,
    stripeAlt = SheetStripeAlt,
    totalBg = SheetTotalBg,
    gridBorder = SheetGridBorder,
    rateTwoBg = RateTwoBg,
    rateTwoFg = RateTwoFg,
    rateTwoBorder = RateTwoBorder,
    rateOneBg = RateOneBg,
    rateOneFg = RateOneFg,
    rateOneBorder = RateOneBorder,
    dangerBg = DangerBg,
    dangerFg = DangerRed,
    previewBg = GoldContainer,
    previewAccent = OnGoldContainer,
)

private val DarkSheetPalette = SheetPalette(
    headerBg = DarkHeaderBg,
    headerText = Color.White,
    stripeAlt = DarkStripeAlt,
    totalBg = DarkTotalBg,
    gridBorder = DarkGridBorder,
    rateTwoBg = DarkRateTwoBg,
    rateTwoFg = DarkRateTwoFg,
    rateTwoBorder = GoldAccent,
    rateOneBg = DarkRateOneBg,
    rateOneFg = DarkRateOneFg,
    rateOneBorder = Color(0xFF60A5FA),
    dangerBg = DarkDangerBg,
    dangerFg = DarkDangerRed,
    previewBg = Color(0xFF2D230B),
    previewAccent = Color(0xFFFDE68A),
)

val LocalSheetPalette = staticCompositionLocalOf { LightSheetPalette }

private val LightColors = lightColorScheme(
    primary = LedgerGreen,
    onPrimary = Color.White,
    primaryContainer = LedgerMintContainer,
    onPrimaryContainer = OnLedgerMint,
    secondary = RateTwoFg,
    onSecondary = Color.White,
    secondaryContainer = RateTwoBg,
    onSecondaryContainer = RateTwoFg,
    tertiary = RateOneFg,
    onTertiary = Color.White,
    tertiaryContainer = RateOneBg,
    onTertiaryContainer = RateOneFg,
    background = PaperBackground,
    onBackground = SheetInkPrimary,
    surface = PureSheetSurface,
    onSurface = SheetInkPrimary,
    surfaceVariant = SheetStripeAlt,
    onSurfaceVariant = SheetInkSecondary,
    outline = SheetGridBorder,
    outlineVariant = Color(0xFFD5E0D9),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerBg,
    onErrorContainer = DangerRed,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = GoldAccent,
    onSecondary = Color(0xFF2A1800),
    secondaryContainer = DarkRateTwoBg,
    onSecondaryContainer = DarkRateTwoFg,
    tertiary = Color(0xFF93C5FD),
    onTertiary = Color(0xFF0A1D42),
    tertiaryContainer = DarkRateOneBg,
    onTertiaryContainer = DarkRateOneFg,
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkGridBorder,
    outlineVariant = Color(0xFF26382D),
    error = DarkDangerRed,
    onError = Color(0xFF3E0A0A),
    errorContainer = DarkDangerBg,
    onErrorContainer = DarkDangerRed,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

@Composable
fun LoadWageTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val sheetPalette = if (darkTheme) DarkSheetPalette else LightSheetPalette

    CompositionLocalProvider(LocalSheetPalette provides sheetPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
