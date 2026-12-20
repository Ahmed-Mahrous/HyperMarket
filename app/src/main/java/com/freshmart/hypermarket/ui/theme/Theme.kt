package com.freshmart.hypermarket.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Forest = Color(0xFF0F6B4C)
val ForestDark = Color(0xFF0A4D37)
val Leaf = Color(0xFF7CB342)
val Cream = Color(0xFFF6F3EC)
val CardWhite = Color(0xFFFFFCF7)
val Ink = Color(0xFF1C241F)
val Muted = Color(0xFF5E6A63)
val Sale = Color(0xFFE85D4C)
val Gold = Color(0xFFF4C430)

private val FreshMartColors = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7EDE3),
    onPrimaryContainer = ForestDark,
    secondary = Leaf,
    onSecondary = Color.White,
    background = Cream,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE8EFE8),
    onSurfaceVariant = Muted,
    error = Sale,
    outline = Color(0xFFD5DDD6)
)

@Composable
fun FreshMartTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FreshMartColors,
        content = content
    )
}
