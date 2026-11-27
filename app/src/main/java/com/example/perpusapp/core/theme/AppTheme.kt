
package com.example.perpusapp.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PerpusColorScheme = lightColorScheme(
    primary = Color(0xFF1565C0),
    secondary = Color(0xFF1976D2),
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    error = Color(0xFFB00020)
)

@Composable
fun PerpusAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PerpusColorScheme,
        content = content
    )
}
