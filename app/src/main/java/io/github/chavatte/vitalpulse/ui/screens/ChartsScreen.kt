package io.github.chavatte.vitalpulse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chavatte.vitalpulse.domain.CardioAnalyzer
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.model.UserThresholds
import io.github.chavatte.vitalpulse.ui.components.EmptyMeasurementsCard
import io.github.chavatte.vitalpulse.ui.components.formatMeasurementTimestamp
import io.github.chavatte.vitalpulse.ui.components.formatShortDate
import io.github.chavatte.vitalpulse.ui.state.ChartRange
import io.github.chavatte.vitalpulse.ui.state.UiState
import io.github.chavatte.vitalpulse.ui.theme.DeepTeal
import io.github.chavatte.vitalpulse.ui.theme.PulseCoral
import io.github.chavatte.vitalpulse.ui.theme.RobotoMonoFontFamily
import io.github.chavatte.vitalpulse.ui.theme.StatusNormal
import io.github.chavatte.vitalpulse.ui.theme.StatusStage2
import com.google.firebase.Timestamp
import kotlin.math.abs

@Composable
fun ChartsScreen(
  measurementsState: UiState<List<Measurement>>,
  thresholds: UserThresholds,
  selectedRange: ChartRange,
  onSelectRange: (ChartRange) -> Unit,
  modifier: Modifier = Modifier,
) {
  val allMeasurements = (measurementsState as? UiState.Success)?.data ?: emptyList()

  val filteredChronological = remember(allMeasurements, selectedRange) {
    val cutoffMillis = selectedRange.days?.let { days ->
      System.currentTimeMillis() - days * 24L * 60L * 60L * 1000L
    }
    allMeasurements
      .filter { m ->
        if (cutoffMillis == null) true
        else {
          val tsMillis = (m.createdAt ?: m.updatedAt ?: Timestamp.now()).toDate().time
          tsMillis >= cutoffMillis
        }
      }
      .reversed()
  }

  val stats = remember(filteredChronological) {
    CardioAnalyzer.computeStats(filteredChronological)
  }

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = modifier.fillMaxSize(),
  ) {
    item {
      Text(
        text = "Gráficos & Tendências",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Toque em qualquer ponto do gráfico para inspecionar os valores exatos.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    item {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        ChartRange.entries.forEach { range ->
          FilterChip(
            selected = selectedRange == range,
            onClick = { onSelectRange(range) },
            label = { Text(range.labelPt) },
            modifier = Modifier.testTag("chart_range_${range.name}"),
          )
        }
      }
    }

    if (filteredChronological.isEmpty()) {
      item {
        EmptyMeasurementsCard(
          title = "Sem dados neste período",
          subtitle = "Registre novas aferições ou selecione outro intervalo para visualizar os gráficos evolutivos.",
        )
      }
    } else {
      item {
        BloodPressureChartCard(
          measurements = filteredChronological,
          thresholds = thresholds,
        )
      }

      item {
        HeartRateChartCard(
          measurements = filteredChronological,
          thresholds = thresholds,
        )
      }

      if (stats != null) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "Resumo Estatístico (${selectedRange.labelPt})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(12.dp))
              StatSummaryRow("Pressão Arterial Média", "${stats.avgSystolic}/${stats.avgDiastolic} mmHg")
              StatSummaryRow("Frequência Cardíaca Média", "${stats.avgHeartRate} bpm")
              StatSummaryRow("Pressão Arterial Média (PAM)", "${stats.avgMap} mmHg")
              StatSummaryRow("Pressão de Pulso Média", "${stats.avgPulsePressure} mmHg")
              StatSummaryRow("Faixa Sistólica (Mín – Máx)", "${stats.minSystolic} – ${stats.maxSystolic} mmHg")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BloodPressureChartCard(
  measurements: List<Measurement>,
  thresholds: UserThresholds,
) {
  var selectedIndex by remember(measurements) { mutableIntStateOf(measurements.lastIndex) }
  val selected = measurements.getOrNull(selectedIndex) ?: measurements.last()

  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
  val sysColor = PulseCoral
  val diaColor = DeepTeal
  val limitColor = StatusStage2
  val guideColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("bp_chart_card"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Pressão Arterial (mmHg)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = "${selected.systolic}/${selected.diastolic}",
            fontFamily = RobotoMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = "Selecionado: ${formatMeasurementTimestamp(selected)} (${selected.severityEnum.shortLabelPt})",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LegendDot(color = sysColor, label = "Sistólica")
        LegendDot(color = diaColor, label = "Diastólica")
        LegendDot(color = limitColor, label = "Limite (${thresholds.systolicHighLimit})")
      }

      Spacer(modifier = Modifier.height(12.dp))

      val minBp = 40f
      val maxBp = maxOf(
        200f,
        measurements.maxOf { it.systolic }.toFloat() + 15f,
        thresholds.systolicHighLimit.toFloat() + 15f,
      )

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp),
      ) {
        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(measurements) {
              detectTapGestures { offset ->
                if (measurements.isNotEmpty()) {
                  val leftPad = 36.dp.toPx()
                  val rightPad = 14.dp.toPx()
                  val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                  val count = measurements.size
                  var bestIdx = 0
                  var bestDist = Float.MAX_VALUE
                  for (i in 0 until count) {
                    val x = if (count == 1) {
                      leftPad + usableW / 2f
                    } else {
                      leftPad + usableW * (i.toFloat() / (count - 1))
                    }
                    val d = abs(offset.x - x)
                    if (d < bestDist) {
                      bestDist = d
                      bestIdx = i
                    }
                  }
                  selectedIndex = bestIdx
                }
              }
            },
        ) {
          val leftPad = 34.dp.toPx()
          val rightPad = 14.dp.toPx()
          val topPad = 12.dp.toPx()
          val bottomPad = 16.dp.toPx()
          val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
          val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

          fun yFor(value: Float): Float {
            val ratio = ((value - minBp) / (maxBp - minBp)).coerceIn(0f, 1f)
            return topPad + chartH * (1f - ratio)
          }

          fun xFor(index: Int): Float {
            return if (measurements.size == 1) {
              leftPad + chartW / 2f
            } else {
              leftPad + chartW * (index.toFloat() / (measurements.size - 1))
            }
          }

          val normalTop = yFor(120f)
          val normalBot = yFor(60f)
          drawRect(
            color = StatusNormal.copy(alpha = 0.08f),
            topLeft = Offset(leftPad, normalTop),
            size = Size(chartW, (normalBot - normalTop).coerceAtLeast(0f)),
          )

          listOf(60f, 90f, 120f, 140f, 180f).forEach { ref ->
            if (ref in minBp..maxBp) {
              val y = yFor(ref)
              drawLine(
                color = gridColor,
                start = Offset(leftPad, y),
                end = Offset(leftPad + chartW, y),
                strokeWidth = 1.dp.toPx(),
              )
            }
          }

          val limitY = yFor(thresholds.systolicHighLimit.toFloat())
          drawLine(
            color = limitColor.copy(alpha = 0.7f),
            start = Offset(leftPad, limitY),
            end = Offset(leftPad + chartW, limitY),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
          )

          val sysPath = Path()
          val diaPath = Path()
          measurements.forEachIndexed { idx, m ->
            val x = xFor(idx)
            val ySys = yFor(m.systolic.toFloat())
            val yDia = yFor(m.diastolic.toFloat())
            if (idx == 0) {
              sysPath.moveTo(x, ySys)
              diaPath.moveTo(x, yDia)
            } else {
              sysPath.lineTo(x, ySys)
              diaPath.lineTo(x, yDia)
            }
          }

          if (measurements.size > 1) {
            drawPath(
              path = sysPath,
              color = sysColor,
              style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawPath(
              path = diaPath,
              color = diaColor,
              style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
          }

          val selX = xFor(selectedIndex.coerceIn(0, measurements.lastIndex))
          drawLine(
            color = guideColor,
            start = Offset(selX, topPad),
            end = Offset(selX, topPad + chartH),
            strokeWidth = 1.5.dp.toPx(),
          )

          measurements.forEachIndexed { idx, m ->
            val x = xFor(idx)
            val ySys = yFor(m.systolic.toFloat())
            val yDia = yFor(m.diastolic.toFloat())
            val isSel = idx == selectedIndex
            drawCircle(
              color = Color.White,
              radius = if (isSel) 6.5.dp.toPx() else 4.5.dp.toPx(),
              center = Offset(x, ySys),
            )
            drawCircle(
              color = sysColor,
              radius = if (isSel) 4.5.dp.toPx() else 3.dp.toPx(),
              center = Offset(x, ySys),
            )
            drawCircle(
              color = Color.White,
              radius = if (isSel) 6.5.dp.toPx() else 4.5.dp.toPx(),
              center = Offset(x, yDia),
            )
            drawCircle(
              color = diaColor,
              radius = if (isSel) 4.5.dp.toPx() else 3.dp.toPx(),
              center = Offset(x, yDia),
            )
          }
        }

        Column(
          verticalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier
            .align(Alignment.CenterStart)
            .height(190.dp),
        ) {
          Text(
            text = "${maxBp.toInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${((maxBp + minBp) / 2f).toInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${minBp.toInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (measurements.size >= 2) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 34.dp, end = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = formatShortDate(measurements.first()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = formatShortDate(measurements.last()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun HeartRateChartCard(
  measurements: List<Measurement>,
  thresholds: UserThresholds,
) {
  var selectedIndex by remember(measurements) { mutableIntStateOf(measurements.lastIndex) }
  val selected = measurements.getOrNull(selectedIndex) ?: measurements.last()

  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
  val hrColor = PulseCoral

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("hr_chart_card"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Batimentos Cardíacos (bpm)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = "${selected.heartRate} bpm",
            fontFamily = RobotoMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = "Zona normal configurada: ${thresholds.heartRateLowLimit}–${thresholds.heartRateHighLimit} bpm",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(12.dp))

      val minHr = minOf(40f, measurements.minOf { it.heartRate }.toFloat() - 10f)
      val maxHr = maxOf(
        140f,
        measurements.maxOf { it.heartRate }.toFloat() + 15f,
        thresholds.heartRateHighLimit.toFloat() + 15f,
      )

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(180.dp),
      ) {
        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(measurements) {
              detectTapGestures { offset ->
                if (measurements.isNotEmpty()) {
                  val leftPad = 36.dp.toPx()
                  val rightPad = 14.dp.toPx()
                  val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                  val count = measurements.size
                  var bestIdx = 0
                  var bestDist = Float.MAX_VALUE
                  for (i in 0 until count) {
                    val x = if (count == 1) {
                      leftPad + usableW / 2f
                    } else {
                      leftPad + usableW * (i.toFloat() / (count - 1))
                    }
                    val d = abs(offset.x - x)
                    if (d < bestDist) {
                      bestDist = d
                      bestIdx = i
                    }
                  }
                  selectedIndex = bestIdx
                }
              }
            },
        ) {
          val leftPad = 34.dp.toPx()
          val rightPad = 14.dp.toPx()
          val topPad = 12.dp.toPx()
          val bottomPad = 16.dp.toPx()
          val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
          val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

          fun yFor(value: Float): Float {
            val ratio = ((value - minHr) / (maxHr - minHr)).coerceIn(0f, 1f)
            return topPad + chartH * (1f - ratio)
          }

          fun xFor(index: Int): Float {
            return if (measurements.size == 1) {
              leftPad + chartW / 2f
            } else {
              leftPad + chartW * (index.toFloat() / (measurements.size - 1))
            }
          }

          val bandTop = yFor(thresholds.heartRateHighLimit.toFloat())
          val bandBot = yFor(thresholds.heartRateLowLimit.toFloat())
          drawRect(
            color = StatusNormal.copy(alpha = 0.08f),
            topLeft = Offset(leftPad, bandTop),
            size = Size(chartW, (bandBot - bandTop).coerceAtLeast(0f)),
          )

          listOf(
            thresholds.heartRateLowLimit.toFloat(),
            thresholds.heartRateHighLimit.toFloat(),
          ).forEach { ref ->
            val y = yFor(ref)
            drawLine(
              color = gridColor,
              start = Offset(leftPad, y),
              end = Offset(leftPad + chartW, y),
              strokeWidth = 1.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
            )
          }

          val linePath = Path()
          val fillPath = Path()
          measurements.forEachIndexed { idx, m ->
            val x = xFor(idx)
            val y = yFor(m.heartRate.toFloat())
            if (idx == 0) {
              linePath.moveTo(x, y)
              fillPath.moveTo(x, topPad + chartH)
              fillPath.lineTo(x, y)
            } else {
              linePath.lineTo(x, y)
              fillPath.lineTo(x, y)
            }
            if (idx == measurements.lastIndex) {
              fillPath.lineTo(x, topPad + chartH)
              fillPath.close()
            }
          }

          if (measurements.size > 1) {
            drawPath(
              path = fillPath,
              brush = Brush.verticalGradient(
                colors = listOf(hrColor.copy(alpha = 0.24f), Color.Transparent),
                startY = topPad,
                endY = topPad + chartH,
              ),
            )
            drawPath(
              path = linePath,
              color = hrColor,
              style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
          }

          measurements.forEachIndexed { idx, m ->
            val x = xFor(idx)
            val y = yFor(m.heartRate.toFloat())
            val isSel = idx == selectedIndex
            drawCircle(
              color = Color.White,
              radius = if (isSel) 6.5.dp.toPx() else 4.5.dp.toPx(),
              center = Offset(x, y),
            )
            drawCircle(
              color = hrColor,
              radius = if (isSel) 4.5.dp.toPx() else 3.dp.toPx(),
              center = Offset(x, y),
            )
          }
        }

        Column(
          verticalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier
            .align(Alignment.CenterStart)
            .height(160.dp),
        ) {
          Text(
            text = "${maxHr.toInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${((maxHr + minHr) / 2f).toInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${minHr.toInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(CircleShape)
        .background(color),
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun StatSummaryRow(label: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      fontFamily = RobotoMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
