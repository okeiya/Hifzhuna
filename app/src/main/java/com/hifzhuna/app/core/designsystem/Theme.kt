package com.hifzhuna.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalTajwidColors = staticCompositionLocalOf<TajwidColorPalette> {
    LightTajwidColors
}

val LocalHifzhunaColors = staticCompositionLocalOf<HifzhunaExtendedColors> {
    LightHifzhunaColors
}

private val HifzhunaLightColorScheme = lightColorScheme(
    primary = Teal600,
    onPrimary = PureWhite,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal900,
    secondary = Teal500,
    onSecondary = PureWhite,
    secondaryContainer = Teal50,
    onSecondaryContainer = Teal700,
    tertiary = Sky600,
    onTertiary = PureWhite,
    background = Slate50,
    onBackground = Slate900,
    surface = PureWhite,
    onSurface = Slate900,
    surfaceVariant = Teal50,
    onSurfaceVariant = Slate600,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Slate50,
    surfaceContainer = Slate100,
    surfaceContainerHigh = Slate100,
    surfaceContainerHighest = Slate200,
    outline = Slate200,
    outlineVariant = Slate200,
    error = Rose600,
    onError = PureWhite
)

private val HifzhunaDarkColorScheme = darkColorScheme(
    primary = Teal400,
    onPrimary = Slate950,
    primaryContainer = Teal900,
    onPrimaryContainer = Teal100,
    secondary = Teal500,
    onSecondary = Slate950,
    secondaryContainer = Slate800,
    onSecondaryContainer = Teal400,
    tertiary = Sky400,
    onTertiary = Slate950,
    background = Slate950,
    onBackground = Slate50,
    surface = Slate900,
    onSurface = Slate50,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    surfaceContainerLowest = Slate950,
    surfaceContainerLow = Slate900,
    surfaceContainer = Slate900,
    surfaceContainerHigh = Slate800,
    surfaceContainerHighest = Slate800,
    outline = Slate700,
    outlineVariant = Slate700,
    error = Rose400,
    onError = Slate950
)

@Composable
fun HifzhunaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor -> if (darkTheme) HifzhunaDarkColorScheme else HifzhunaLightColorScheme
        darkTheme -> HifzhunaDarkColorScheme
        else -> HifzhunaLightColorScheme
    }

    val tajwidColors = if (darkTheme) DarkTajwidColors else LightTajwidColors
    val extendedColors = if (darkTheme) DarkHifzhunaColors else LightHifzhunaColors

    CompositionLocalProvider(
        LocalTajwidColors provides tajwidColors,
        LocalHifzhunaColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}

object HifzhunaTheme {
    val tajwidColors: TajwidColorPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalTajwidColors.current

    val colors: HifzhunaExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHifzhunaColors.current
}