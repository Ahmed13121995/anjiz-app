package com.anjiz.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TealPrimary = Color(0xFF0D9488)
val BgWarmLight = Color(0xFFF8FAFC)
val SafeGreen = Color(0xFF10B981)
val TightAmber = Color(0xFFF59E0B)
val BurnoutOrange = Color(0xFFF97316)

private val LightColors = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    background = BgWarmLight,
    surface = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

@Composable
fun AnjizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
