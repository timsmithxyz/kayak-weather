package com.fieldsboro.tides.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Brand-ish palette: deep river blue, kayak teal, sandbar gold.
val RiverBlue = Color(0xFF0B3D5C)
val KayakTeal = Color(0xFF1B9AAA)
val SandbarGold = Color(0xFFE0A100)

private val LightColors = lightColorScheme(
    primary = RiverBlue,
    secondary = KayakTeal,
    tertiary = SandbarGold,
)

private val DarkColors = darkColorScheme(
    primary = KayakTeal,
    secondary = KayakTeal,
    tertiary = SandbarGold,
)

@Composable
fun FieldsboroTidesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
