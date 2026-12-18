package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SignSetuLightColors = lightColorScheme(
    primary = SignIndigo,
    onPrimary = Color.White,
    primaryContainer = SignIndigoContainer,
    onPrimaryContainer = SignNight,
    secondary = SignSaffron,
    onSecondary = SignInk,
    secondaryContainer = SignSaffronContainer,
    onSecondaryContainer = SignInk,
    tertiary = SignTeal,
    onTertiary = Color.White,
    tertiaryContainer = SignTealContainer,
    onTertiaryContainer = SignInk,
    background = SignCream,
    onBackground = SignInk,
    surface = CreamSurface,
    onSurface = SignInk,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = Color(0xFF47455E),
    outline = CreamOutline,
    error = SignWarmRed,
    onError = Color.White,
    errorContainer = SignWarmRedContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val SignSetuDarkColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = SignNight,
    primaryContainer = SignIndigo,
    onPrimaryContainer = Color.White,
    secondary = SignSaffron,
    onSecondary = SignInk,
    secondaryContainer = Color(0xFF7C2D12),
    onSecondaryContainer = SignSaffronContainer,
    tertiary = SignTeal,
    onTertiary = SignNight,
    tertiaryContainer = Color(0xFF115E59),
    onTertiaryContainer = SignTealContainer,
    background = SignNight,
    onBackground = SignCream,
    surface = NightSurface,
    onSurface = SignCream,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = Color(0xFFC7C6E5),
    outline = NightOutline,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF991B1B),
    onErrorContainer = SignWarmRedContainer
)

private val SignSetuHighContrastColors = darkColorScheme(
    primary = HighContrastYellow,
    onPrimary = HighContrastBlack,
    primaryContainer = Color(0xFF1F1F1F),
    onPrimaryContainer = HighContrastYellow,
    secondary = HighContrastTeal,
    onSecondary = HighContrastBlack,
    secondaryContainer = Color(0xFF1F1F1F),
    onSecondaryContainer = HighContrastTeal,
    tertiary = HighContrastTeal,
    onTertiary = HighContrastBlack,
    background = HighContrastBlack,
    onBackground = HighContrastWhite,
    surface = Color(0xFF0A0A0A),
    onSurface = HighContrastWhite,
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = HighContrastWhite,
    outline = HighContrastWhite,
    error = Color(0xFFFF6B6B),
    onError = HighContrastBlack,
    errorContainer = Color(0xFF3F0A0A),
    onErrorContainer = HighContrastWhite
)

val SignSetuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun SignSetuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    textScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        highContrast -> SignSetuHighContrastColors
        darkTheme -> SignSetuDarkColors
        else -> SignSetuLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = signSetuTypography(textScale),
        shapes = SignSetuShapes,
        content = content
    )
}
