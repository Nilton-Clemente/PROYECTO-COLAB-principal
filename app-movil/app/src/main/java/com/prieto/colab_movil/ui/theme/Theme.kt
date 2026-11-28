package com.prieto.colab_movil.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext

internal val LightColorScheme = lightColorScheme(
    primary = ColabPalette.Brand,
    onPrimary = ColabPalette.White,
    primaryContainer = ColabPalette.PrimaryContainer,
    onPrimaryContainer = ColabPalette.Brand,
    inversePrimary = ColabPalette.DarkPrimary,
    secondary = ColabPalette.Success,
    onSecondary = ColabPalette.White,
    secondaryContainer = ColabPalette.SuccessContainer,
    onSecondaryContainer = ColabPalette.OnSuccessContainer,
    tertiary = ColabPalette.FormSuccess,
    onTertiary = ColabPalette.White,
    tertiaryContainer = ColabPalette.FormSuccessContainer,
    onTertiaryContainer = ColabPalette.Success,
    background = ColabPalette.Background,
    onBackground = ColabPalette.Ink,
    surface = ColabPalette.White,
    onSurface = ColabPalette.Ink,
    surfaceVariant = ColabPalette.SurfaceHigh,
    onSurfaceVariant = ColabPalette.Muted,
    surfaceTint = ColabPalette.Brand,
    inverseSurface = ColabPalette.DarkSurface,
    inverseOnSurface = ColabPalette.DarkInk,
    error = ColabPalette.Error,
    onError = ColabPalette.White,
    errorContainer = ColabPalette.ErrorContainer,
    onErrorContainer = ColabPalette.OnErrorContainer,
    outline = ColabPalette.Outline,
    outlineVariant = ColabPalette.OutlineVariant,
    scrim = ColabPalette.Black,
    surfaceBright = ColabPalette.White,
    surfaceDim = ColabPalette.SurfaceDim,
    surfaceContainerLowest = ColabPalette.White,
    surfaceContainerLow = ColabPalette.SurfaceLow,
    surfaceContainer = ColabPalette.SurfaceContainer,
    surfaceContainerHigh = ColabPalette.SurfaceHigh,
    surfaceContainerHighest = ColabPalette.SurfaceHighest,
    primaryFixed = ColabPalette.PrimaryContainer,
    primaryFixedDim = ColabPalette.DarkPrimary,
    onPrimaryFixed = ColabPalette.DarkOnPrimary,
    onPrimaryFixedVariant = ColabPalette.Brand,
    secondaryFixed = ColabPalette.SuccessContainer,
    secondaryFixedDim = ColabPalette.DarkSuccess,
    onSecondaryFixed = ColabPalette.DarkOnSuccess,
    onSecondaryFixedVariant = ColabPalette.Success,
    tertiaryFixed = ColabPalette.FormSuccessContainer,
    tertiaryFixedDim = ColabPalette.DarkSuccess,
    onTertiaryFixed = ColabPalette.DarkOnSuccess,
    onTertiaryFixedVariant = ColabPalette.Success
)

internal val DarkColorScheme = darkColorScheme(
    primary = ColabPalette.DarkPrimary,
    onPrimary = ColabPalette.DarkOnPrimary,
    primaryContainer = ColabPalette.DarkPrimaryContainer,
    onPrimaryContainer = ColabPalette.PrimaryContainer,
    inversePrimary = ColabPalette.Brand,
    secondary = ColabPalette.DarkSuccess,
    onSecondary = ColabPalette.DarkOnSuccess,
    secondaryContainer = ColabPalette.DarkSuccessContainer,
    onSecondaryContainer = ColabPalette.DarkSuccess,
    tertiary = ColabPalette.DarkSuccess,
    onTertiary = ColabPalette.DarkOnSuccess,
    tertiaryContainer = ColabPalette.DarkSuccessContainer,
    onTertiaryContainer = ColabPalette.SuccessContainer,
    background = ColabPalette.DarkBackground,
    onBackground = ColabPalette.DarkInk,
    surface = ColabPalette.DarkSurface,
    onSurface = ColabPalette.DarkInk,
    surfaceVariant = ColabPalette.DarkSurfaceHigh,
    onSurfaceVariant = ColabPalette.DarkMuted,
    surfaceTint = ColabPalette.DarkPrimary,
    inverseSurface = ColabPalette.SurfaceContainer,
    inverseOnSurface = ColabPalette.Ink,
    error = ColabPalette.DarkError,
    onError = ColabPalette.DarkErrorContainer,
    errorContainer = ColabPalette.DarkErrorContainer,
    onErrorContainer = ColabPalette.DarkOnErrorContainer,
    outline = ColabPalette.DarkOutline,
    outlineVariant = ColabPalette.DarkOutlineVariant,
    scrim = ColabPalette.Black,
    surfaceBright = ColabPalette.DarkSurfaceHighest,
    surfaceDim = ColabPalette.DarkBackground,
    surfaceContainerLowest = ColabPalette.DarkBackground,
    surfaceContainerLow = ColabPalette.DarkSurfaceLow,
    surfaceContainer = ColabPalette.DarkSurfaceContainer,
    surfaceContainerHigh = ColabPalette.DarkSurfaceHigh,
    surfaceContainerHighest = ColabPalette.DarkSurfaceHighest,
    primaryFixed = ColabPalette.PrimaryContainer,
    primaryFixedDim = ColabPalette.DarkPrimary,
    onPrimaryFixed = ColabPalette.DarkOnPrimary,
    onPrimaryFixedVariant = ColabPalette.Brand,
    secondaryFixed = ColabPalette.SuccessContainer,
    secondaryFixedDim = ColabPalette.DarkSuccess,
    onSecondaryFixed = ColabPalette.DarkOnSuccess,
    onSecondaryFixedVariant = ColabPalette.Success,
    tertiaryFixed = ColabPalette.FormSuccessContainer,
    tertiaryFixedDim = ColabPalette.DarkSuccess,
    onTertiaryFixed = ColabPalette.DarkOnSuccess,
    onTertiaryFixedVariant = ColabPalette.Success
)

@Composable
fun ColabmovilTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // La marca Colab es el valor predeterminado; Android 12+ permite optar por dinámicos.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalColabColors provides if (darkTheme) DarkColabColors else LightColabColors) {
        MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
    }
}