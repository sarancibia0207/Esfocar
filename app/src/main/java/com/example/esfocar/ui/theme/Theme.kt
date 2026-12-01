package com.example.esfocar.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BotonVerde,
    secondary = BotonVerde,
    tertiary = BotonVerde,
    background = FondoAppVerde,
    surface = FondoAppVerde,
    surfaceVariant = BotonVerde,
    surfaceContainerLowest = BotonVerde,
    surfaceContainerLow = BotonVerde,
    surfaceContainer = BotonVerde,
    surfaceContainerHigh = BotonVerde,
    surfaceContainerHighest = BotonVerde,
    primaryContainer = BotonVerde,
    secondaryContainer = BotonVerde,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onPrimaryContainer = Color.White,
    onSecondaryContainer = Color.White,
    onBackground = ColorLetraPrincipal,
    onSurface = ColorLetraPrincipal,
    onSurfaceVariant = ColorLetraPrincipal
)

private val LightColorScheme = lightColorScheme(
    primary = BotonVerde,
    secondary = BotonVerde,
    tertiary = BotonVerde,
    background = FondoAppVerde,
    surface = FondoAppVerde,
    surfaceVariant = BotonVerde,
    surfaceContainerLowest = BotonVerde,
    surfaceContainerLow = BotonVerde,
    surfaceContainer = BotonVerde,
    surfaceContainerHigh = BotonVerde,
    surfaceContainerHighest = BotonVerde,
    primaryContainer = BotonVerde,
    secondaryContainer = BotonVerde,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onPrimaryContainer = Color.White,
    onSecondaryContainer = Color.White,
    onBackground = ColorLetraPrincipal,
    onSurface = ColorLetraPrincipal,
    onSurfaceVariant = ColorLetraPrincipal
)

@Composable
fun EsfocarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}