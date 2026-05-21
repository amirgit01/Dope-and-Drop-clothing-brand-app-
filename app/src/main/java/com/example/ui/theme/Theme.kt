package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StreetwearColorScheme = darkColorScheme(
    primary = AcidGreen,
    onPrimary = DeepBlack,
    secondary = DarkCharcoal,
    onSecondary = PureWhite,
    tertiary = StreetOrange,
    onTertiary = PureWhite,
    background = DeepBlack,
    onBackground = PureWhite,
    surface = DarkCharcoal,
    onSurface = PureWhite,
    surfaceVariant = MidnightSleek,
    onSurfaceVariant = MutedGrey,
    outline = MidnightSleek
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for the premium streetwear street aesthetic
    dynamicColor: Boolean = false, // Disable dynamic colors to keep brand brand style
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StreetwearColorScheme,
        typography = Typography,
        content = content
    )
}
