package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

object NalcoSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
}

private val DarkColorScheme =
  darkColorScheme(
    primary = NalcoPrimary,
    secondary = NalcoSecondary,
    tertiary = NalcoTertiary,
    background = NalcoBackground,
    surface = NalcoSurface,
    onPrimary = NalcoOnPrimary,
    onBackground = NalcoOnSecondary,
    onSurface = NalcoOnSecondary
  )

private val LightColorScheme =
  lightColorScheme(
    primary = NalcoPrimary,
    secondary = NalcoSecondary,
    tertiary = NalcoTertiary,
    background = NalcoBackground,
    surface = NalcoSurface,
    onPrimary = NalcoOnPrimary,
    onBackground = NalcoOnSecondary,
    onSurface = NalcoOnSecondary,
    outline = NalcoOutline
  )

@Composable
fun NalcoConnectTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color to enforce our corporate identity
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

