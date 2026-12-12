package com.example.unturist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val UnTouristLightColorScheme = lightColorScheme(
    primary = UnTouristPrimitives.Teal800,
    onPrimary = UnTouristPrimitives.Sand50,
    primaryContainer = UnTouristPrimitives.Teal800,
    onPrimaryContainer = UnTouristPrimitives.Teal300,

    secondary = UnTouristPrimitives.Clay600,
    onSecondary = UnTouristPrimitives.Sand50,
    secondaryContainer = UnTouristPrimitives.Stone200,
    onSecondaryContainer = UnTouristPrimitives.Stone900,

    tertiary = UnTouristPrimitives.Clay600,
    onTertiary = UnTouristPrimitives.Sand50,

    background = UnTouristPrimitives.Sand50,
    onBackground = UnTouristPrimitives.Stone900,

    surface = UnTouristPrimitives.Sand50,
    onSurface = UnTouristPrimitives.Stone900,
    surfaceVariant = UnTouristPrimitives.Sand100,
    onSurfaceVariant = UnTouristPrimitives.Stone600,

    outline = UnTouristPrimitives.Sand200,
    outlineVariant = UnTouristPrimitives.Stone200,

    error = UnTouristPrimitives.Error700,
    onError = UnTouristPrimitives.Sand50,
    errorContainer = UnTouristPrimitives.Error100,
    onErrorContainer = UnTouristPrimitives.Error700
)



@Composable
fun UnTuristTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = UnTouristLightColorScheme,
        typography = Typography,
        content = content
    )
}