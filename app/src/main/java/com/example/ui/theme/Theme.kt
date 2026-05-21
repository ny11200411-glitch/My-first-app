package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = OasisPrimaryDark,
    secondary = OasisPrimaryDark,
    tertiary = OasisPrimaryDark,
    background = OasisBackgroundDark,
    surface = OasisSurfaceDark,
    surfaceVariant = OasisSurfaceVariantDark,
    onPrimary = OasisOnPrimaryDark,
    onSecondary = OasisOnPrimaryDark,
    onTertiary = OasisOnPrimaryDark,
    onBackground = OasisOnBackgroundDark,
    onSurface = OasisOnSurfaceDark,
    onSurfaceVariant = OasisOnSurfaceVariantDark,
    outline = OasisOutline
  )

private val LightColorScheme =
  lightColorScheme(
    primary = OasisPrimary,
    secondary = OasisSecondary,
    tertiary = OasisSecondary,
    background = OasisBackground,
    surface = OasisSurface,
    surfaceVariant = OasisSurfaceVariant,
    onPrimary = OasisOnPrimary,
    onSecondary = OasisOnSecondary,
    onTertiary = OasisOnSecondary,
    onBackground = OasisOnBackground,
    onSurface = OasisOnSurface,
    onSurfaceVariant = OasisOnSurfaceVariant,
    outline = OasisOutline
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic colors by default to preserve custom branding
  dynamicColor: Boolean = false,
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
