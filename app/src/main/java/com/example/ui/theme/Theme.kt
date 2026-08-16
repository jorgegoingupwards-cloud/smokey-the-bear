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

private val DarkColorScheme =
  darkColorScheme(
    primary = SleekAccentLime,
    onPrimary = SleekPrimaryDark,
    primaryContainer = SleekPrimary,
    onPrimaryContainer = SleekAccentLime,
    secondary = SleekSurfaceContainer,
    background = SleekDarkHudBg,
    surface = SleekDarkCardBg,
    onBackground = SleekBg,
    onSurface = SleekBg
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SleekPrimary,
    onPrimary = SleekSurface,
    primaryContainer = SleekSurfaceContainer,
    onPrimaryContainer = SleekPrimaryDark,
    secondary = SleekPrimaryDark,
    background = SleekBg,
    surface = SleekSurface,
    surfaceVariant = SleekSurfaceVariant,
    onBackground = SleekTextDark,
    onSurface = SleekTextDark,
    outline = SleekBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  // Use consistent custom Sleek styling
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
