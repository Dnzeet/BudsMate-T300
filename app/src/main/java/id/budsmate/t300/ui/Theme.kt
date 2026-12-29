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
    val activeBlue: Color,
    val accent: Color,
    val onAccent: Color,
    val statusConnected: Color,
    val statusDanger: Color,
    val track: Color
)

private val DarkPalette = BudsPalette(
    isDark = true,
    background = Color(0xFF101216),
    card = Color(0xFF1A1D24),
    cardSubtle = Color(0xFF242933),
    border = Color(0xFF2A303C),
    textPrimary = Color(0xFFF3F5F8),
    textSecondary = Color(0xFF949DAD),
    activeBlue = Color(0xFF3B82F6),
    accent = Color(0xFF3B82F6),
    onAccent = Color(0xFFFFFFFF),
    statusConnected = Color(0xFF22C55E),
    statusDanger = Color(0xFFEF4444),
    track = Color(0xFF2F3643)
)

private val LightPalette = BudsPalette(
    isDark = false,
    background = Color(0xFFECEFF3),
    card = Color(0xFFFFFFFF),
    cardSubtle = Color(0xFFF2F4F7),
    border = Color(0xFFE5E8EE),
    textPrimary = Color(0xFF15181E),
    textSecondary = Color(0xFF6B7280),
    activeBlue = Color(0xFF2F7DF6),
    accent = Color(0xFF2F7DF6),
    onAccent = Color(0xFFFFFFFF),
    statusConnected = Color(0xFF16A34A),
    statusDanger = Color(0xFFDC2626),
    track = Color(0xFFDDE2EA)
)

val LocalBudsPalette = staticCompositionLocalOf { LightPalette }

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
