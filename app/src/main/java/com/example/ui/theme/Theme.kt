package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = OceanCyan,
    onPrimary = Color.Black,
    secondary = SunsetAmber,
    onSecondary = Color.Black,
    tertiary = GlowingEmerald,
    onTertiary = Color.White,
    background = DeepOceanNavy,
    onBackground = TextPrimaryWhite,
    surface = CardSurfaceNavy,
    onSurface = TextPrimaryWhite,
    surfaceVariant = CardBorderNavy,
    onSurfaceVariant = TextMutedGray
)

@Composable
fun FluidMotionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}

