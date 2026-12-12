package com.example.guideview.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EntryRed = Color(0xFFEF5346)

private val LightColors = lightColorScheme(
    primary = EntryRed,
    onPrimary = Color.White,
    background = Color.White,
    surface = Color.White,
    onBackground = Color(0xFF333333),
    onSurface = Color(0xFF333333),
)

@Composable
fun GuideViewTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
