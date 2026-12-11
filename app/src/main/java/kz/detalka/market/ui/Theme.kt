package kz.detalka.market.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF1B1F2A)
val Accent = Color(0xFFFF8A1F)

private val colors = lightColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    secondary = Ink,
    onSecondary = Color.White,
    primaryContainer = Color(0xFFFFE3C7),
    onPrimaryContainer = Ink,
    surface = Color.White,
    background = Color(0xFFF6F7F9)
)

@Composable
fun DetalkaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}

fun formatPrice(v: Long): String =
    String.format("%,d", v).replace(',', ' ') + " ₸"
