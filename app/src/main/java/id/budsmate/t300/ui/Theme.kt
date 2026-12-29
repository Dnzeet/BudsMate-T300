package id.budsmate.t300.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import id.budsmate.t300.data.AppThemeMode

@Immutable
data class BudsPalette(
    val isDark: Boolean,
    val background: Color,
    val card: Color,
    val cardSubtle: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val statusConnected: Color,
    val statusDanger: Color,
    val track: Color
)

private val DarkPalette = BudsPalette(
    isDark = true,
    background = Color(0xFF0E1014),
    card = Color(0xFF171A20),
    cardSubtle = Color(0xFF1F242C),
    border = Color(0xFF282E38),
    textPrimary = Color(0xFFF2F4F7),
    textSecondary = Color(0xFF8F98A6),
    accent = Color(0xFFE8ECF2),
    onAccent = Color(0xFF111318),
    accentContainer = Color(0xFF272D38),
    statusConnected = Color(0xFF22C55E),
    statusDanger = Color(0xFFEF4444),
    track = Color(0xFF2E3542)
)

private val LightPalette = BudsPalette(
    isDark = false,
    background = Color(0xFFF4F5F7),
    card = Color(0xFFFFFFFF),
    cardSubtle = Color(0xFFF0F2F5),
    border = Color(0xFFE2E6EC),
    textPrimary = Color(0xFF111827),
    textSecondary = Color(0xFF6B7280),
    accent = Color(0xFF111827),
    onAccent = Color(0xFFFFFFFF),
    accentContainer = Color(0xFFE9ECF1),
    statusConnected = Color(0xFF16A34A),
    statusDanger = Color(0xFFDC2626),
    track = Color(0xFFDDE2EA)
)

val LocalBudsPalette = staticCompositionLocalOf { DarkPalette }

@Composable
fun BudsMateTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val palette = if (isDark) DarkPalette else LightPalette
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.card,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardSubtle,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.card,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardSubtle,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    }

    CompositionLocalProvider(LocalBudsPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
