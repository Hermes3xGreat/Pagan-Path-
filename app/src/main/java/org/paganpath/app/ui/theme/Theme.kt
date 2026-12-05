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
    // Valknut blue.
    "norse" to TraditionPalette(Color(0xFF0C0F14), Color(0xFF151B24), Color(0xFF1F2834), Color(0xFF6FAEF0), Color(0xFFE8C66A), Color(0xFFB7C4D2), Color(0xFF465568), "ᛟ"),
    // Triskele violet.
    "celtic" to TraditionPalette(Color(0xFF0F0C14), Color(0xFF1A1522), Color(0xFF251E31), Color(0xFFB080F0), Color(0xFFE8C66A), Color(0xFFCBC0DA), Color(0xFF54466A), "☘"),
    // Tetractys gold.
    "hellenic" to TraditionPalette(Color(0xFF0E0D10), Color(0xFF19171C), Color(0xFF242129), Color(0xFFF3C54A), Color(0xFF86AEE6), Color(0xFFCFC6B6), Color(0xFF5E5646), "Ω"),
    // Kolovrat red.
    "slavic" to TraditionPalette(Color(0xFF110C0B), Color(0xFF1D1513), Color(0xFF2A1E1B), Color(0xFFEE6046), Color(0xFFE8C66A), Color(0xFFD6C2B8), Color(0xFF684840), "✶"),
    // Laurel green.
    "roman" to TraditionPalette(Color(0xFF0C100C), Color(0xFF151C16), Color(0xFF1F2920), Color(0xFF74C77C), Color(0xFFE8C66A), Color(0xFFC2CFBF), Color(0xFF4A604B), "SPQR"),
    // Ankh turquoise, the colour of Egyptian faience.
    "egyptian" to TraditionPalette(Color(0xFF0A1012), Color(0xFF131C1F), Color(0xFF1C292D), Color(0xFF3CCFE0), Color(0xFFE8C66A), Color(0xFFB8CDD1), Color(0xFF41606A), "☥"),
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
