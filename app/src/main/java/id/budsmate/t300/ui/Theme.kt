package id.budsmate.t300.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RealmeYellow = Color(0xFFFFC107)
val SurfaceDark = Color(0xFF0C0E12)
val CardDark = Color(0xFF161A22)
val CardBorder = Color(0xFF262D3B)
val TextPrimary = Color(0xFFF3F5F8)
val TextSecondary = Color(0xFF9AA4B2)
val StatusGreen = Color(0xFF34D399)
val StatusRed = Color(0xFFF87171)

private val DarkColors = darkColorScheme(
    primary = RealmeYellow,
    onPrimary = Color(0xFF111318),
    secondary = Color(0xFF60A5FA),
    background = SurfaceDark,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF1F2531),
    onSurfaceVariant = TextSecondary,
    outline = CardBorder
)

@Composable
fun BudsMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
