/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide design system for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eido.select.R

private val LocalDarkPalette = staticCompositionLocalOf { true }

/**
 * Shared dimensions, typography-related limits and semantic presentation constants.
 */
object EidoTokens {
    const val UserMessageWidth = 0.9f
    const val ImportPreviewContacts = 50
    const val PhoneInputCharacters = 100

    val Obsidian: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF0B0D10) else Color(0xFFF3F5F6)
    val Carbon: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF121519) else Color(0xFFFFFFFF)
    val Graphite: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF191D23) else Color(0xFFE9EEF0)
    val Titanium: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF949FA6) else Color(0xFF58676D)
    val Silver: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFFA0A8B3) else Color(0xFF536168)
    val Platinum: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFFF4F6F8) else Color(0xFF17252A)

    // Emerald accent complements the approved EIDO application logo.
    val EidoAccent: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF69D8B1) else Color(0xFF176B51)
    val Positive: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF83B59A) else Color(0xFF286D47)
    val AccentSurface: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF15382E) else Color(0xFFDCEFE5)
    val Border: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF252B33) else Color(0xFFD7DFE2)
    val Warning: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFFC4A46C) else Color(0xFF785719)
    val Error: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFFD88E8E) else Color(0xFFA52C35)
    val CategoryBlue: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF8CBEF0) else Color(0xFF225D90)
    val CategoryViolet: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFFC1A7EE) else Color(0xFF70439D)
    const val CategoryTint = .12f
    val CardPresetWidth = 184.dp
    val ScannerScrim = Color(0x88000000)
    val ScannerFrame = Color(0xFF69D8B1)
    val ScannerOutline = Color(0xFF0B0D10)
    val ScannerPreviewMinimum = 120.dp
    const val ScannerPreviewFraction = 0.3f
    val ScannerInset = 28.dp
    val ScannerStroke = 3.dp
    val CategoryIconFrame = 36.dp
    val AvatarLarge = 64.dp
    val ComparisonColumn = 216.dp
    val AvatarCompact = 36.dp
    val LogoHeight = 24.dp
    val BrandFrame = 36.dp
    val Icon = 24.dp
    val FlatElevation = 0.dp
    val DialogElevation = 6.dp
    val RadiusSmall = 8.dp
    val RadiusMedium = 12.dp
    val RadiusLarge = 16.dp
    val ErrorSurface: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF422627) else Color(0xFFFBE6E8)
    val SurfaceBright: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF35383A) else Color(0xFFFFFFFF)
    val SurfaceHighest: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF2B2E30) else Color(0xFFE0E7EA)
    val InverseAccent: Color
        @Composable get() = if (LocalDarkPalette.current) Color(0xFF176B51) else Color(0xFF69D8B1)
    val LogoWidth = LogoHeight * (284f / 358f)
    const val PreviewSkills = 2
    val Hairline = 1.dp
    val HeaderHeight = 56.dp
    val NavigationHeight = 72.dp
    val NavigationIndicatorWidth = 56.dp
    val NavigationIndicatorHeight = 32.dp
    val BrandTracking = 2.sp
    const val ComposerMaxLines = 4
    val Space = 16.dp
    val Page = 20.dp
    val Tiny = 4.dp
    val Small = 12.dp
    val Large = 24.dp
    val Section = 32.dp
    val Compact = 8.dp
    val TouchTarget = 48.dp
    const val MotionMillis = 180
    const val CompactNavigationFontScale = 1.3f
    const val FactTableStackedFontScale = 1.3f
    const val FactTableLabelWeight = .42f
    val Radius = RadiusMedium
}

/**
 * Applies the app's coordinated color and typography scheme to child content.
 */
@Composable fun EidoTheme(content: @Composable () -> Unit) {
    val base = Typography()
    val font =
        FontFamily(Font(R.font.manrope_regular, FontWeight.Normal), Font(R.font.manrope_semibold, FontWeight.SemiBold))
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalDarkPalette provides dark) {
        val palette = if (dark) darkColorScheme() else lightColorScheme()
        MaterialTheme(
            colorScheme = palette.copy(
                primary = EidoTokens.EidoAccent,
                onPrimary = EidoTokens.Obsidian,
                secondary = EidoTokens.EidoAccent,
                tertiary = EidoTokens.EidoAccent,
                primaryContainer = EidoTokens.AccentSurface,
                onPrimaryContainer = EidoTokens.Platinum,
                secondaryContainer = EidoTokens.AccentSurface,
                tertiaryContainer = EidoTokens.AccentSurface,
                onTertiaryContainer = EidoTokens.Platinum,
                onSecondary = EidoTokens.Obsidian,
                onTertiary = EidoTokens.Obsidian,
                surfaceTint = EidoTokens.EidoAccent,
                onSecondaryContainer = EidoTokens.Platinum,
                background = EidoTokens.Obsidian,
                surface = EidoTokens.Carbon,
                surfaceVariant = EidoTokens.Graphite,
                onSurface = EidoTokens.Platinum,
                onBackground = EidoTokens.Platinum,
                onSurfaceVariant = EidoTokens.Silver,
                outline = EidoTokens.Titanium,
                outlineVariant = EidoTokens.Border,
                error = EidoTokens.Error,
                onError = EidoTokens.Obsidian,
                errorContainer = EidoTokens.ErrorSurface,
                onErrorContainer = EidoTokens.Platinum,
                surfaceDim = EidoTokens.Obsidian,
                surfaceBright = EidoTokens.SurfaceBright,
                surfaceContainerLowest = EidoTokens.Obsidian,
                surfaceContainerLow = EidoTokens.Carbon,
                surfaceContainer = EidoTokens.Carbon,
                surfaceContainerHigh = EidoTokens.Graphite,
                surfaceContainerHighest = EidoTokens.SurfaceHighest,
                inverseSurface = EidoTokens.Platinum, inverseOnSurface = EidoTokens.Obsidian,
                inversePrimary = EidoTokens.InverseAccent
            ),
            typography = Typography(
                displayLarge = base.displayLarge.copy(
                    fontFamily = font
                ),
                displayMedium = base.displayMedium.copy(
                    fontFamily = font
                ),
                displaySmall = base.displaySmall.copy(fontFamily = font),
                headlineLarge = base.headlineLarge.copy(
                    fontFamily = font,
                    fontSize = 28.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp
                ),
                headlineMedium = base.headlineMedium.copy(
                    fontFamily = font,
                    fontSize = 26.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                headlineSmall = base.headlineSmall.copy(
                    fontFamily = font,
                    fontSize = 26.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                titleLarge = base.titleLarge.copy(
                    fontFamily = font,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                titleMedium = base.titleMedium.copy(
                    fontFamily = font,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                titleSmall = base.titleSmall.copy(fontFamily = font),
                bodyLarge = base.bodyLarge.copy(
                    fontFamily = font,
                    fontSize = 15.sp,
                    lineHeight = 24.sp
                ),
                bodyMedium = base.bodyMedium.copy(
                    fontFamily = font,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                ),
                bodySmall = base.bodySmall.copy(fontFamily = font, fontSize = 12.sp, lineHeight = 18.sp),
                labelLarge = base.labelLarge.copy(
                    fontFamily = font
                ),
                labelMedium = base.labelMedium.copy(
                    fontFamily = font
                ),
                labelSmall = base.labelSmall.copy(fontFamily = font, fontSize = 11.sp, lineHeight = 16.sp)
            ),
            shapes = Shapes(
                extraSmall = RoundedCornerShape(EidoTokens.Compact),
                small = RoundedCornerShape(EidoTokens.RadiusSmall),
                medium = RoundedCornerShape(EidoTokens.RadiusMedium),
                large = RoundedCornerShape(EidoTokens.RadiusLarge),
                extraLarge = RoundedCornerShape(EidoTokens.Large)
            ),
            content = content
        )
    }
}
