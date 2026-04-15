package com.example.uber.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable


private val DarkColorScheme = darkColorScheme(
    primary = UberWhite,
    onPrimary = UberBlack,
    background = UberBlack,
    onBackground = UberWhite,
    surface = UberBlack,
    onSurface = UberWhite,
    secondary = UberBlue,
    onSecondary = UberWhite,
    tertiary = UberSuccess
)

private val LightColorScheme = lightColorScheme(
    primary = UberBlack,
    onPrimary = UberWhite,
    background = UberWhite,
    onBackground = UberBlack,
    surface = UberWhite,
    onSurface = UberBlack,
    secondary = UberBlue,
    onSecondary = UberWhite,
    tertiary = UberSuccess
)

@Composable
fun UberTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
