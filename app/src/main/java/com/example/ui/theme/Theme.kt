package com.example.ui.theme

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

private val LightColorScheme =
  lightColorScheme(
    primary = DeepGreenPrimary,
    onPrimary = DeepGreenOnPrimary,
    primaryContainer = DeepGreenContainer,
    onPrimaryContainer = DeepGreenOnContainer,
    secondary = TerracottaSecondary,
    onSecondary = TerracottaOnSecondary,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = TerracottaOnContainer,
    tertiary = SandAccent,
    tertiaryContainer = SandContainer,
    onTertiaryContainer = SandOnContainer,
    background = CreamBackground,
    onBackground = TextDark,
    surface = CreamSurface,
    onSurface = TextDark,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = TextMuted,
    outline = BorderLight
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFFE27B55),
    onPrimary = Color(0xFF381102),
    primaryContainer = Color(0xFF632812),
    onPrimaryContainer = Color(0xFFFFDBCF),
    secondary = Color(0xFF327360),
    onSecondary = Color(0xFF002118),
    secondaryContainer = Color(0xFF0D503E),
    onSecondaryContainer = Color(0xFF9DE0CB),
    background = Color(0xFF1E1A18),
    onBackground = Color(0xFFEFE6E1),
    surface = Color(0xFF26211E),
    onSurface = Color(0xFFEFE6E1),
    surfaceVariant = Color(0xFF3E3632),
    onSurfaceVariant = Color(0xFFCCC3BC)
  )

@Composable
fun DournaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Preserve brand theme by default
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
