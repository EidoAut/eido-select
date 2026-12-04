package com.eido.select.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eido.select.R

object EidoTokens {
    val Obsidian = Color(0xFF0B0D10)
    val Carbon = Color(0xFF121519)
    val Graphite = Color(0xFF191D23)
    val Titanium = Color(0xFF829AB1)
    val Silver = Color(0xFFA0A8B3)
    val Platinum = Color(0xFFF4F6F8)

    // Verified against the corporate website's --accent token on 2026-12-03.
    val EidoAccent = Color(0xFF60C0E0)
    val Positive = Color(0xFF83B59A)
    val AccentSurface = Color(0xFF142A35)
    val Border = Color(0xFF252B33)
    val Warning = Color(0xFFC4A46C)
    val Error = Color(0xFFC87575)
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
    val ErrorSurface = Color(0xFF422627)
    val SurfaceBright = Color(0xFF35383A)
    val SurfaceHighest = Color(0xFF2B2E30)
    val InverseAccent = Color(0xFF17617A)
    val LogoWidth = LogoHeight * (284f / 358f)
    const val PreviewSkills = 2
    val Hairline = 1.dp
    val HeaderHeight = 56.dp
    val NavigationHeight = 64.dp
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

@Composable fun EidoTheme(content: @Composable () -> Unit) {
    val base = Typography()
    val font =
        FontFamily(Font(R.font.manrope_regular, FontWeight.Normal), Font(R.font.manrope_semibold, FontWeight.SemiBold))
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EidoTokens.EidoAccent, onPrimary = EidoTokens.Obsidian, secondary = EidoTokens.EidoAccent, tertiary = EidoTokens.EidoAccent, primaryContainer = EidoTokens.AccentSurface, onPrimaryContainer = EidoTokens.Platinum, secondaryContainer = EidoTokens.AccentSurface, tertiaryContainer = EidoTokens.AccentSurface, onTertiaryContainer = EidoTokens.Platinum, onSecondary = EidoTokens.Obsidian, onTertiary = EidoTokens.Obsidian, surfaceTint = EidoTokens.EidoAccent, onSecondaryContainer = EidoTokens.Platinum, background = EidoTokens.Obsidian, surface = EidoTokens.Carbon, surfaceVariant = EidoTokens.Graphite, onSurface = EidoTokens.Platinum, onBackground = EidoTokens.Platinum, onSurfaceVariant = EidoTokens.Silver, outline = EidoTokens.Titanium, outlineVariant = EidoTokens.Border, error = EidoTokens.Error, onError = EidoTokens.Obsidian,
            errorContainer = Color(
                0xFF422627
            ),
            onErrorContainer = EidoTokens.Platinum,
            surfaceDim = EidoTokens.Obsidian,
            surfaceBright = Color(
                0xFF35383A
            ),
            surfaceContainerLowest = EidoTokens.Obsidian,
            surfaceContainerLow = EidoTokens.Carbon, surfaceContainer = EidoTokens.Carbon, surfaceContainerHigh = EidoTokens.Graphite,
            surfaceContainerHighest = Color(
                0xFF2B2E30
            ),
            inverseSurface = EidoTokens.Platinum, inverseOnSurface = EidoTokens.Obsidian,
            inversePrimary = Color(
                0xFF17617A
            )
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
                fontFamily = font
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
            labelSmall = base.labelSmall.copy(fontFamily = font, fontSize = 10.sp, lineHeight = 14.sp)
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(EidoTokens.Compact),
            small = RoundedCornerShape(EidoTokens.Small),
            medium = RoundedCornerShape(EidoTokens.Space),
            large = RoundedCornerShape(EidoTokens.Radius),
            extraLarge = RoundedCornerShape(EidoTokens.Section)
        ),
        content = content
    )
}
