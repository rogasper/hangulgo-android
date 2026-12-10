package com.hangulgo.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Volt500,
    onPrimary = Onyx800,
    primaryContainer = Volt600,
    onPrimaryContainer = Onyx950,
    secondary = PopViolet,
    onSecondary = Paper50,
    tertiary = PopCoral,
    onTertiary = Paper50,
    background = Onyx900,
    onBackground = Paper50,
    surface = Onyx800,
    onSurface = Paper50,
    surfaceVariant = Onyx700,
    onSurfaceVariant = Paper200,
    outline = Volt500
)

private val LightColorScheme = lightColorScheme(
    primary = Volt500,
    onPrimary = Onyx800,
    primaryContainer = Volt300,
    onPrimaryContainer = Onyx800,
    secondary = PopViolet,
    onSecondary = Paper50,
    tertiary = PopCoral,
    onTertiary = Paper50,
    background = Paper100,
    onBackground = Onyx800,
    surface = Paper50,
    onSurface = Onyx800,
    surfaceVariant = Paper200,
    onSurfaceVariant = Onyx700,
    outline = Onyx800
)

@Composable
fun HangulgoTheme(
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
