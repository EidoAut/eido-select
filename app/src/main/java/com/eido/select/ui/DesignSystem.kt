package com.eido.select.ui

import androidx.compose.material3.*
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
    val MutedTitanium = Color(0xFF656A72)
    // Neutral provisional accent; replace only with verified EIDO brand guidance.
    val EidoAccent = Silver
    val Space = 16.dp
    val Radius = 20.dp
    const val MotionMillis = 180
}
@Composable fun EidoTheme(content: @Composable () -> Unit) {
    val base = Typography(); val font = FontFamily(Font(R.font.manrope_regular, FontWeight.Normal), Font(R.font.manrope_semibold, FontWeight.SemiBold))
    MaterialTheme(
        colorScheme = darkColorScheme(primary = EidoTokens.EidoAccent, onPrimary = EidoTokens.Obsidian, secondaryContainer = EidoTokens.Graphite, onSecondaryContainer = EidoTokens.Platinum, background = EidoTokens.Obsidian, surface = EidoTokens.Carbon, surfaceVariant = EidoTokens.Graphite, onSurface = EidoTokens.Platinum, onBackground = EidoTokens.Platinum, onSurfaceVariant = EidoTokens.Silver, outline = EidoTokens.Titanium),
        typography = Typography(bodyLarge = base.bodyLarge.copy(fontFamily = font), bodyMedium = base.bodyMedium.copy(fontFamily = font), titleLarge = base.titleLarge.copy(fontFamily = font), headlineLarge = base.headlineLarge.copy(fontFamily = font), titleMedium = base.titleMedium.copy(fontFamily = font), labelSmall = base.labelSmall.copy(fontFamily = font)), content = content,
    )
}
