package app.hafiz.quran.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Typography
import app.hafiz.quran.R
import app.hafiz.quran.domain.ThemeId

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

val AmiriQuran = FontFamily(Font(R.font.amiri_quran_regular))

private fun Typography.withFont(family: FontFamily): Typography = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

data class Palette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val accent: Color,
)

object Palettes {
    private val green = Palette(
        primary = Color(0xFF58A700), onPrimary = Color.White,
        primaryContainer = Color(0xFFD7F5C4), onPrimaryContainer = Color(0xFF1F3D00),
        background = Color(0xFFF7FBF2), onBackground = Color(0xFF1B1B1B),
        surface = Color.White, onSurface = Color(0xFF1B1B1B),
        surfaceVariant = Color(0xFFE7E7E7), onSurfaceVariant = Color(0xFF484848),
        accent = Color(0xFFFFC107),
    )
    private val dark = green.copy(
        primary = Color(0xFF89E219), onPrimary = Color(0xFF0B2500),
        primaryContainer = Color(0xFF3D6B00), onPrimaryContainer = Color(0xFFD7F5C4),
        background = Color(0xFF121212), onBackground = Color(0xFFE6E6E6),
        surface = Color(0xFF1E1E1E), onSurface = Color(0xFFE6E6E6),
        surfaceVariant = Color(0xFF333333), onSurfaceVariant = Color(0xFFC7C7C7),
    )

    fun forTheme(id: ThemeId, darkMode: Boolean): Palette = when (id) {
        ThemeId.SYSTEM, ThemeId.LIGHT -> if (darkMode) dark else green
        ThemeId.DARK -> dark
        ThemeId.PINK -> if (darkMode) dark else green.copy(
            primary = Color(0xFFE91E63), primaryContainer = Color(0xFFFDE1EC),
            onPrimaryContainer = Color(0xFF5C0029), background = Color(0xFFFFF5F9),
            accent = Color(0xFFFF80AB),
        )
        ThemeId.PURPLE -> if (darkMode) dark else green.copy(
            primary = Color(0xFF7C4DFF), primaryContainer = Color(0xFFEDE7FD),
            onPrimaryContainer = Color(0xFF25005A), background = Color(0xFFF8F5FF),
            accent = Color(0xFFB39DDB),
        )
        ThemeId.SKY -> if (darkMode) dark else green.copy(
            primary = Color(0xFF0288D1), primaryContainer = Color(0xFFDDF1FC),
            onPrimaryContainer = Color(0xFF00384D), background = Color(0xFFF2FAFE),
            accent = Color(0xFF4FC3F7),
        )
        ThemeId.BEIGE -> if (darkMode) dark else green.copy(
            primary = Color(0xFF8D6E63), primaryContainer = Color(0xFFF1E7DF),
            onPrimaryContainer = Color(0xFF3E2723), background = Color(0xFFFBF7F2),
            accent = Color(0xFFD7CCC8),
        )
        ThemeId.WHITE -> if (darkMode) dark else green.copy(background = Color.White, surface = Color.White)
        ThemeId.BLACK -> dark.copy(background = Color.Black, surface = Color(0xFF0A0A0A))
        ThemeId.NIGHT -> dark.copy(
            background = Color(0xFF0B1026), surface = Color(0xFF131A36),
            surfaceVariant = Color(0xFF23305C), primary = Color(0xFF8FA8FF),
            onPrimary = Color(0xFF06122E), primaryContainer = Color(0xFF2A3A73),
            onPrimaryContainer = Color(0xFFDCE4FF), accent = Color(0xFFFFD166),
        )
    }
}

@Composable
fun HafizTheme(theme: ThemeId, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val darkMode = when (theme) {
        ThemeId.SYSTEM -> systemDark
        ThemeId.DARK, ThemeId.BLACK, ThemeId.NIGHT -> true
        else -> false
    }
    val p = Palettes.forTheme(theme, darkMode)
    val colorScheme = if (darkMode) {
        darkColorScheme(
            primary = p.primary,
            onPrimary = p.onPrimary,
            primaryContainer = p.primaryContainer,
            onPrimaryContainer = p.onPrimaryContainer,
            background = p.background,
            onBackground = p.onBackground,
            surface = p.surface,
            onSurface = p.onSurface,
            surfaceVariant = p.surfaceVariant,
            onSurfaceVariant = p.onSurfaceVariant,
        )
    } else {
        lightColorScheme(
            primary = p.primary,
            onPrimary = p.onPrimary,
            primaryContainer = p.primaryContainer,
            onPrimaryContainer = p.onPrimaryContainer,
            background = p.background,
            onBackground = p.onBackground,
            surface = p.surface,
            onSurface = p.onSurface,
            surfaceVariant = p.surfaceVariant,
            onSurfaceVariant = p.onSurfaceVariant,
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography.withFont(Poppins),
        content = content,
    )
}
