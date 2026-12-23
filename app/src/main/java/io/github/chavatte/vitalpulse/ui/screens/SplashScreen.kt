package io.github.chavatte.vitalpulse.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chavatte.vitalpulse.ui.theme.ChavatteAccent
import io.github.chavatte.vitalpulse.ui.theme.RobotoMonoFontFamily

@Composable
fun SplashScreen() {
  val transition = rememberInfiniteTransition(label = "splash")
  val cursorAlpha by transition.animateFloat(
    initialValue = 1f, targetValue = 0f,
    animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "cursor",
  )
  Box(
    modifier = Modifier.fillMaxSize().background(ChavatteAccent.Background),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .border(1.dp, ChavatteAccent.Neon.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
        .background(ChavatteAccent.Surface, RoundedCornerShape(8.dp))
        .padding(horizontal = 36.dp, vertical = 28.dp),
    ) {
      Text(
        text = "> VITAL-PULSE_",
        color = ChavatteAccent.Neon,
        fontFamily = RobotoMonoFontFamily,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(10.dp))
      Text(
        text = "pressão arterial · batimentos · alertas",
        color = ChavatteAccent.Cyan,
        fontFamily = RobotoMonoFontFamily,
        fontSize = 12.sp,
      )
      Spacer(Modifier.height(18.dp))
      Text(
        text = "inicializando sensores ▮",
        color = ChavatteAccent.Neon.copy(alpha = 0.8f),
        fontFamily = RobotoMonoFontFamily,
        fontSize = 12.sp,
        modifier = Modifier.alpha(cursorAlpha),
      )
    }
  }
}
