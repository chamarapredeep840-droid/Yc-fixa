package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryCoral,
    onPrimary = OnPrimaryCrimson,
    primaryContainer = OnPrimaryCrimson,
    onPrimaryContainer = PrimaryCoral,
    secondary = AccentLavender,
    onSecondary = DeepViolet,
    tertiary = AccentLavender,
    background = DarkBg,
    surface = DarkSurface,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = DarkPanel,
    onSurfaceVariant = TextMuted,
    outline = OutlineGrey
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for the Elegant Dark aesthetic
    dynamicColor: Boolean = false, // Force custom color palette
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
