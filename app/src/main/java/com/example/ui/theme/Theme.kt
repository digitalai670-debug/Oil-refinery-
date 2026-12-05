package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IndustrialDarkColorScheme = darkColorScheme(
  primary = IndustrialAmber,
  onPrimary = SteelVoid,
  primaryContainer = IndustrialAmberDim,
  onPrimaryContainer = IndustrialAmber,
  secondary = ColdCrudeCyan,
  onSecondary = SteelVoid,
  secondaryContainer = ColdCrudeDim,
  onSecondaryContainer = ColdCrudeCyan,
  tertiary = HotFluidOrange,
  onTertiary = SteelVoid,
  background = SteelBackground,
  onBackground = TextPrimary,
  surface = SteelPanel,
  onSurface = TextPrimary,
  surfaceVariant = InstrumentWell,
  onSurfaceVariant = TextSecondary,
  outline = SteelBorder,
  outlineVariant = SteelBorderBright,
  error = AlarmRed,
  onError = TextPrimary,
  errorContainer = AlarmRedDim,
  onErrorContainer = AlarmRed,
)

private val IndustrialShapes = Shapes(
  extraSmall = RoundedCornerShape(4.dp),
  small = RoundedCornerShape(6.dp),
  medium = RoundedCornerShape(8.dp),
  large = RoundedCornerShape(12.dp),
  extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun RefineryOtsTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = IndustrialDarkColorScheme,
    typography = RefineryTypography,
    shapes = IndustrialShapes,
    content = content,
  )
}
