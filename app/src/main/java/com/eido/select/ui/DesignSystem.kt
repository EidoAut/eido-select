package com.eido.select.ui

import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eido.select.R

object EidoTokens {
    val Obsidian = Color(0xFF0B0B0D)
    val Carbon = Color(0xFF141518)
    val Graphite = Color(0xFF1C1E22)
    val Titanium = Color(0xFF8C9198)
    val Silver = Color(0xFFB9BDC4)
    val Platinum = Color(0xFFE8E9ED)
    // Provisional green: public EIDO assets are blue. See BRAND_ASSETS.md.
    val EidoAccent = Color(0xFF83B59A)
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
    val Radius = 20.dp
}
@Composable fun EidoTheme(content: @Composable () -> Unit) {
    val base = Typography(); val font = FontFamily(Font(R.font.manrope_regular, FontWeight.Normal), Font(R.font.manrope_semibold, FontWeight.SemiBold))
    MaterialTheme(
        colorScheme = darkColorScheme(primary = EidoTokens.EidoAccent, onPrimary = EidoTokens.Obsidian, secondary = EidoTokens.EidoAccent, tertiary = EidoTokens.EidoAccent, primaryContainer = Color(0xFF203D30), onPrimaryContainer = EidoTokens.Platinum, secondaryContainer = Color(0xFF203D30), tertiaryContainer = Color(0xFF203D30), onTertiaryContainer = EidoTokens.Platinum, onSecondary = EidoTokens.Obsidian, onTertiary = EidoTokens.Obsidian, surfaceTint = EidoTokens.EidoAccent, onSecondaryContainer = EidoTokens.Platinum, background = EidoTokens.Obsidian, surface = EidoTokens.Carbon, surfaceVariant = EidoTokens.Graphite, onSurface = EidoTokens.Platinum, onBackground = EidoTokens.Platinum, onSurfaceVariant = EidoTokens.Silver, outline = EidoTokens.Titanium, outlineVariant = EidoTokens.Graphite,
            surfaceDim = EidoTokens.Obsidian, surfaceBright = Color(0xFF35383A), surfaceContainerLowest = EidoTokens.Obsidian,
            surfaceContainerLow = EidoTokens.Carbon, surfaceContainer = EidoTokens.Carbon, surfaceContainerHigh = EidoTokens.Graphite, surfaceContainerHighest = Color(0xFF2B2E30),
            inverseSurface = EidoTokens.Platinum, inverseOnSurface = EidoTokens.Obsidian, inversePrimary = Color(0xFF335F46)),
        typography = Typography(
            displayLarge = base.displayLarge.copy(fontFamily = font), displayMedium = base.displayMedium.copy(fontFamily = font), displaySmall = base.displaySmall.copy(fontFamily = font),
            headlineLarge = base.headlineLarge.copy(fontFamily = font), headlineMedium = base.headlineMedium.copy(fontFamily = font), headlineSmall = base.headlineSmall.copy(fontFamily = font),
            titleLarge = base.titleLarge.copy(fontFamily = font), titleMedium = base.titleMedium.copy(fontFamily = font), titleSmall = base.titleSmall.copy(fontFamily = font),
            bodyLarge = base.bodyLarge.copy(fontFamily = font), bodyMedium = base.bodyMedium.copy(fontFamily = font), bodySmall = base.bodySmall.copy(fontFamily = font),
            labelLarge = base.labelLarge.copy(fontFamily = font), labelMedium = base.labelMedium.copy(fontFamily = font), labelSmall = base.labelSmall.copy(fontFamily = font)),
        shapes = Shapes(extraSmall = RoundedCornerShape(EidoTokens.Compact), small = RoundedCornerShape(EidoTokens.Small), medium = RoundedCornerShape(EidoTokens.Space), large = RoundedCornerShape(EidoTokens.Radius), extraLarge = RoundedCornerShape(EidoTokens.Section)),
        content = content,
    )
}
