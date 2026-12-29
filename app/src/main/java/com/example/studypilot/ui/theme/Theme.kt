package com.example.studypilot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9CC5FF),
    onPrimary = NavyPrimary,
    primaryContainer = NavyPrimaryContainer,
    onPrimaryContainer = PureWhite,

    secondary = Color(0xFF9CC5FF),
    onSecondary = NavyPrimary,
    secondaryContainer = Color(0xFF244A7C),
    onSecondaryContainer = PureWhite,

    tertiary = AccentYellow,
    onTertiary = NavyPrimary,

    background = Color(0xFF0D1728),
    onBackground = PureWhite,

    surface = Color(0xFF142238),
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF263A55),
    onSurfaceVariant = Color(0xFFD0DCEC),

    outline = Color(0xFF526780),
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = NavyPrimaryContainer,
    onPrimaryContainer = PureWhite,

    secondary = MediumBlueSecondary,
    onSecondary = PureWhite,
    secondaryContainer = BlueSecondaryContainer,
    onSecondaryContainer = NavyPrimary,

    tertiary = AccentYellow,
    onTertiary = NavyPrimary,

    background = AppBackground,
    onBackground = TextDarkNavy,

    surface = PureWhite,
    onSurface = TextDarkNavy,
    surfaceVariant = SurfaceLightBlue,
    onSurfaceVariant = TextSecondaryGray,

    outline = BorderLightBlue,
    error = ErrorRed
)

@Composable
fun StudyPilotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
