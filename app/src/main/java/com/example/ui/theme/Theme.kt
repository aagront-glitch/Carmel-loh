package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = CarmelBrown,
    onPrimary = Color.White,
    primaryContainer = CarmelBrownContainer,
    onPrimaryContainer = OnCarmelBrownContainer,
    secondary = OchreGold,
    onSecondary = Color.White,
    secondaryContainer = OchreGoldContainer,
    onSecondaryContainer = OnOchreGoldContainer,
    tertiary = RubricCrimson,
    onTertiary = Color.White,
    tertiaryContainer = RubricCrimsonContainer,
    onTertiaryContainer = OnRubricCrimsonContainer,
    background = ParchmentBackground,
    onBackground = InkPrimary,
    surface = ParchmentBackground,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ParchmentBackground,
    surfaceContainerLow = ParchmentSurface,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = ParchmentSurfaceHighest,
    outline = HairlineOutline,
    outlineVariant = HairlineSubtle,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = NightCarmelGold,
    onPrimary = NightBackground,
    primaryContainer = NightCarmelContainer,
    onPrimaryContainer = NightOnCarmelContainer,
    secondary = NightOchre,
    onSecondary = NightBackground,
    secondaryContainer = NightOchreContainer,
    onSecondaryContainer = NightInkPrimary,
    tertiary = NightRubricCrimson,
    onTertiary = NightBackground,
    tertiaryContainer = NightRubricContainer,
    onTertiaryContainer = NightOnRubricContainer,
    background = NightBackground,
    onBackground = NightInkPrimary,
    surface = NightBackground,
    onSurface = NightInkPrimary,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightInkSecondary,
    surfaceContainerLowest = NightBackground,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineSubtle,
  )

val CarmelShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Immutable
data class CarmelSemanticColors(
  val rubricText: Color,
  val rubricSurface: Color,
  val solemnityDot: Color,
  val memorialDot: Color,
  val otherDot: Color,
)

val LocalCarmelColors =
  staticCompositionLocalOf {
    CarmelSemanticColors(
      rubricText = RubricCrimson,
      rubricSurface = RubricCrimsonContainer,
      solemnityDot = RubricCrimson,
      memorialDot = CarmelBrown,
      otherDot = OchreGold,
    )
  }

@Composable
fun DailyCarmelPrayersTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors =
    if (darkTheme) {
      CarmelSemanticColors(
        rubricText = NightRubricCrimson,
        rubricSurface = NightRubricContainer,
        solemnityDot = NightRubricCrimson,
        memorialDot = NightCarmelGold,
        otherDot = NightOchre,
      )
    } else {
      CarmelSemanticColors(
        rubricText = RubricCrimson,
        rubricSurface = RubricCrimsonContainer,
        solemnityDot = RubricCrimson,
        memorialDot = CarmelBrown,
        otherDot = OchreGold,
      )
    }

  androidx.compose.runtime.CompositionLocalProvider(LocalCarmelColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = CarmelShapes,
      content = content,
    )
  }
}
