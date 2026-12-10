
package eus.julen.nootbook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = NootBookBlue,
    onPrimary = NootBookWhite,

    secondary = NootBookGold,
    onSecondary = NootBookInk,

    tertiary = NootBookSage,
    onTertiary = NootBookInk,

    background = NootBookPaper,
    onBackground = NootBookInk,

    surface = NootBookWhite,
    onSurface = NootBookInk,

    surfaceVariant = NootBookSage,
    onSurfaceVariant = NootBookMuted,

    outline = NootBookBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFAFC2D6),
    onPrimary = Color(0xFF203448),

    secondary = Color(0xFFE0BE7E),
    onSecondary = Color(0xFF38290E),

    tertiary = Color(0xFFB7CDB5),
    onTertiary = Color(0xFF263B2A),

    background = Color(0xFF202832),
    onBackground = Color(0xFFE8EAF0),

    surface = Color(0xFF293440),
    onSurface = Color(0xFFE8EAF0),

    surfaceVariant = Color(0xFF3B4855),
    onSurfaceVariant = Color(0xFFC2CBD4),

    outline = Color(0xFF778594)
)

@Composable
fun NootBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
