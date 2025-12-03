package com.bluetoothlechat.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.bluetoothlechat.common.util.EmptyCompose

private val LightColors = lightColorScheme()
private val DarkColors = darkColorScheme()

@Composable
fun AppTheme(darkTheme: Boolean = false, content: EmptyCompose) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
