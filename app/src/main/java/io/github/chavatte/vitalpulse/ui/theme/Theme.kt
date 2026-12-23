package io.github.chavatte.vitalpulse.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
  primary = DeepTeal,
  onPrimary = Color.White,
  primaryContainer = DeepTealContainer,
  onPrimaryContainer = OnDeepTealContainer,
  secondary = PulseCoral,
  onSecondary = Color.White,
  secondaryContainer = PulseCoralContainer,
  onSecondaryContainer = OnPulseCoralContainer,
  tertiary = SlateTeal,
  onTertiary = Color.White,
  tertiaryContainer = SlateTealContainer,
  background = WarmIvory,
  onBackground = InkPrimary,
  surface = CrispSurface,
  onSurface = InkPrimary,
  surfaceVariant = SoftSurfaceVariant,
  onSurfaceVariant = InkSecondary,
  outline = HairlineOutline,
  error = StatusStage2,
  onError = Color.White,
  errorContainer = StatusStage2Bg,
  onErrorContainer = StatusCrisis,
)

private val DarkColors = darkColorScheme(
  primary = DarkPrimary,
  onPrimary = DarkOnPrimary,
  primaryContainer = DarkPrimaryContainer,
  onPrimaryContainer = Color.White,
  secondary = DarkSecondary,
  onSecondary = OnPulseCoralContainer,
  secondaryContainer = Color(0xFF5A1622),
  onSecondaryContainer = PulseCoralContainer,
  tertiary = Color(0xFF8FB8C4),
  background = DarkBg,
  onBackground = Color(0xFFEAF1F4),
  surface = DarkSurface,
  onSurface = Color(0xFFEAF1F4),
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = Color(0xFFA9BCC2),
  outline = DarkOutline,
  error = Color(0xFFFF7B7B),
  onError = Color(0xFF520000),
  errorContainer = Color(0xFF6B141A),
  onErrorContainer = Color(0xFFFFDADA),
)

val PulsoShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PulsoVitalTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColors else LightColors
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = PulsoShapes,
    content = content,
  )
}
