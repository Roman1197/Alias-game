package com.aliasgame.hebrew

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple = Color(0xFF5B3CC4)
val PurpleDark = Color(0xFF3B2490)
val Sun = Color(0xFFFFC83D)
val Good = Color(0xFF1FA463)
val Bad = Color(0xFFE5484D)

/** Colors used to tell teams apart on the scoreboard. */
val TeamColors = listOf(
    Color(0xFF3B82F6),
    Color(0xFFEF4444),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFF8B5CF6),
    Color(0xFFEC4899),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Purple,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE6E0FF),
            onPrimaryContainer = PurpleDark,
            secondary = Sun,
            onSecondary = Color(0xFF3A2A00),
            background = Color(0xFFF6F4FF),
            surface = Color.White,
        ),
        content = content,
    )
}
