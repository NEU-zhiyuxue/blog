package com.zhiyuxue.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MedicalBlue = Color(0xFF1A73A8)
private val Canvas = Color(0xFFF4F6F8)
private val Ink = Color(0xFF1A2332)

private val LightColors = lightColorScheme(
    primary = MedicalBlue,
    onPrimary = Color.White,
    background = Canvas,
    surface = Color.White,
    onBackground = Ink,
    onSurface = Ink
)

@Composable
fun ZhiYuXueTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
