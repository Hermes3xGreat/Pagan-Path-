package org.paganpath.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Gold = Color(0xFFE8C66A)
val Parchment = Color(0xFFEDE4D3)
val Night = Color(0xFF1B1A17)
val Bark = Color(0xFF26241F)
val Moss = Color(0xFF33302A)

/** Colours for one tradition's look. */
data class TraditionPalette(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val secondary: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    /** A short symbol used as a decorative motif in headers. */
    val motif: String,
)

val Palettes: Map<String, TraditionPalette> = mapOf(
    // Frost, iron and slate: northern winter light.
    "norse" to TraditionPalette(Color(0xFF10151A), Color(0xFF19212A), Color(0xFF243039), Color(0xFFAFC8DC), Color(0xFFC9A86A), Color(0xFFB9C6CF), Color(0xFF55636E), "ᛟ"),
    // Moss, oak and bronze.
    "celtic" to TraditionPalette(Color(0xFF0F1712), Color(0xFF17231B), Color(0xFF223227), Color(0xFFA6CF8E), Color(0xFFD4B26A), Color(0xFFC0CDB8), Color(0xFF52664F), "☘"),
    // Aegean night, marble and gold.
    "hellenic" to TraditionPalette(Color(0xFF0E1320), Color(0xFF172033), Color(0xFF212D45), Color(0xFFE6CB7E), Color(0xFF86AEE6), Color(0xFFC3CCDD), Color(0xFF4F5E7C), "Ω"),
    // Hearth fire, wheat and red embroidery.
    "slavic" to TraditionPalette(Color(0xFF19130F), Color(0xFF241B14), Color(0xFF33271C), Color(0xFFE6B54E), Color(0xFFD0573E), Color(0xFFD6C6AE), Color(0xFF6E5A42), "✶"),
    // Imperial red, porphyry and gilt.
    "roman" to TraditionPalette(Color(0xFF191010), Color(0xFF261717), Color(0xFF362121), Color(0xFFDDAA46), Color(0xFFC75C42), Color(0xFFD7C3BA), Color(0xFF6E4E48), "SPQR"),
)

private fun schemeFor(p: TraditionPalette) = darkColorScheme(
    primary = p.primary,
    onPrimary = p.background,
    secondary = p.secondary,
    onSecondary = p.background,
    background = p.background,
    onBackground = Parchment,
    surface = p.surface,
    onSurface = Parchment,
    surfaceVariant = p.surfaceVariant,
    onSurfaceVariant = p.onSurfaceVariant,
    outline = p.outline,
    surfaceContainer = p.surface,
    secondaryContainer = p.surfaceVariant,
    onSecondaryContainer = Parchment,
)

/** The motif of the active tradition, or a sun for the neutral theme. */
val LocalMotif = staticCompositionLocalOf { "☉" }

private val Colors = darkColorScheme(
    primary = Gold,
    onPrimary = Night,
    secondary = Color(0xFF9DB89A),
    onSecondary = Night,
    background = Night,
    onBackground = Parchment,
    surface = Bark,
    onSurface = Parchment,
    surfaceVariant = Moss,
    onSurfaceVariant = Color(0xFFCFC5B2),
    outline = Color(0xFF6B6455),
)

private val Serif = FontFamily.Serif

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = Serif, fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp),
)

@Composable
fun PaganPathTheme(traditionId: String? = null, content: @Composable () -> Unit) {
    val palette = traditionId?.let { Palettes[it] }
    MaterialTheme(colorScheme = palette?.let { schemeFor(it) } ?: Colors, typography = AppTypography) {
        CompositionLocalProvider(LocalMotif provides (palette?.motif ?: "☉"), content = content)
    }
}

fun parseHex(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: IllegalArgumentException) {
    Gold
}
