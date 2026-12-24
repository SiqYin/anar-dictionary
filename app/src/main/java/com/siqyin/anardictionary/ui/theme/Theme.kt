package com.siqyin.anardictionary.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val AnarCrimson = Color(0xFFB8332A)
private val AnarCrimsonDark = Color(0xFFFF897D)
private val AnarGold = Color(0xFFC58A1B)
private val AnarTeal = Color(0xFF1F6E6C)

private val LightColors = lightColorScheme(
    primary = AnarCrimson,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDAD5),
    onPrimaryContainer = Color(0xFF410002),
    secondary = AnarTeal,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD0ECEA),
    onSecondaryContainer = Color(0xFF00201F),
    tertiary = AnarGold,
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFAF7F2),
    onBackground = Color(0xFF1E1B18),
    surface = Color(0xFFFAF7F2),
    onSurface = Color(0xFF1E1B18),
    surfaceVariant = Color(0xFFF0E9DF),
    onSurfaceVariant = Color(0xFF534B42),
    outline = Color(0xFFD5CCC0),
)

private val DarkColors = darkColorScheme(
    primary = AnarCrimsonDark,
    onPrimary = Color(0xFF690005),
    primaryContainer = Color(0xFF8C1D18),
    onPrimaryContainer = Color(0xFFFFDAD5),
    secondary = Color(0xFF7FD5D1),
    onSecondary = Color(0xFF003735),
    secondaryContainer = Color(0xFF004F4D),
    onSecondaryContainer = Color(0xFF9BF2EE),
    tertiary = Color(0xFFF0C15C),
    onTertiary = Color(0xFF3E2D00),
    background = Color(0xFF161311),
    onBackground = Color(0xFFEDE6DE),
    surface = Color(0xFF161311),
    onSurface = Color(0xFFEDE6DE),
    surfaceVariant = Color(0xFF28231F),
    onSurfaceVariant = Color(0xFFCFC4B7),
    outline = Color(0xFF4D443B),
)

private val AnarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AnarDictionaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = AnarShapes,
        content = content,
    )
}
