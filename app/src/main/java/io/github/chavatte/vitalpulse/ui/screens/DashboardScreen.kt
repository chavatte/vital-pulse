package io.github.chavatte.vitalpulse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MedicalInformation
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chavatte.vitalpulse.R
import io.github.chavatte.vitalpulse.domain.CardioAnalyzer
import io.github.chavatte.vitalpulse.domain.MeasurementStats
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.ui.components.EmptyMeasurementsCard
import io.github.chavatte.vitalpulse.ui.components.MeasurementCard
import io.github.chavatte.vitalpulse.ui.components.SeverityPill
import io.github.chavatte.vitalpulse.ui.components.formatMeasurementTimestamp
import io.github.chavatte.vitalpulse.ui.state.UiState
import io.github.chavatte.vitalpulse.ui.theme.PulseCoral
import io.github.chavatte.vitalpulse.ui.theme.RobotoMonoFontFamily
import io.github.chavatte.vitalpulse.ui.theme.StatusStage2
import io.github.chavatte.vitalpulse.ui.theme.StatusStage2Bg

@Composable
fun DashboardScreen(
  measurementsState: UiState<List<Measurement>>,
  onAddClick: () -> Unit,
  onEditMeasurement: (Measurement) -> Unit,
  onDeleteMeasurement: (String) -> Unit,
  onAcknowledgeAlert: (String) -> Unit,
  onOpenCharts: () -> Unit,
  onOpenConditions: () -> Unit,
  onOpenAlerts: () -> Unit,
  modifier: Modifier = Modifier,
) {
  when (measurementsState) {
    is UiState.Loading -> {
      Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }

    is UiState.Error -> {
      Box(
        modifier = modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "Não foi possível carregar os dados",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = measurementsState.message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }
    }

    is UiState.Success -> {
      val measurements = measurementsState.data
      val latest = measurements.firstOrNull()
      val stats = remember(measurements) { CardioAnalyzer.computeStats(measurements) }

      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
      ) {

        item {
          LatestTelemetryHeroCard(
            latest = latest,
            onAddClick = onAddClick,
          )
        }

        if (stats != null && stats.unacknowledgedAlerts > 0) {
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = StatusStage2Bg),
              border = BorderStroke(1.dp, StatusStage2.copy(alpha = 0.4f)),
              modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenAlerts)
                .testTag("pending_alerts_banner"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.NotificationsActive,
                  contentDescription = "Alertas ativos",
                  tint = StatusStage2,
                  modifier = Modifier.size(26.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${stats.unacknowledgedAlerts} alerta(s) fora do limite normal",
                    style = MaterialTheme.typography.titleSmall,
                    color = StatusStage2,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "Toque para revisar os índices e confirmar ciência.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusStage2.copy(alpha = 0.9f),
                  )
                }
              }
            }
          }
        }

        if (stats != null) {
          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              MiniStatCard(
                label = "Média Geral",
                value = "${stats.avgSystolic}/${stats.avgDiastolic}",
                unit = "mmHg",
                modifier = Modifier.weight(1f),
              )
              MiniStatCard(
                label = "Pulso Médio",
                value = "${stats.avgHeartRate}",
                unit = "bpm",
                modifier = Modifier.weight(1f),
              )
              MiniStatCard(
                label = "Registros",
                value = "${stats.totalCount}",
                unit = "${stats.alertCount} alertas",
                modifier = Modifier.weight(1f),
              )
            }
          }

          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              QuickShortcutCard(
                icon = Icons.Outlined.ShowChart,
                title = "Ver Gráficos",
                subtitle = "Tendências e zonas",
                onClick = onOpenCharts,
                modifier = Modifier
                  .weight(1f)
                  .testTag("shortcut_charts"),
              )
              QuickShortcutCard(
                icon = Icons.Outlined.MedicalInformation,
                title = "Possíveis Condições",
                subtitle = "Análise clínica",
                onClick = onOpenConditions,
                modifier = Modifier
                  .weight(1f)
                  .testTag("shortcut_conditions"),
              )
            }
          }
        }

        if (measurements.isNotEmpty()) {
          item { PeriodSummaryCard(measurements) }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Histórico de Aferições",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            if (measurements.isNotEmpty()) {
              TextButton(onClick = onAddClick) {
                Text("+ Registrar")
              }
            }
          }
        }

        if (measurements.isEmpty()) {
          item {
            EmptyMeasurementsCard(
              title = "Nenhuma aferição registrada",
              subtitle = "Toque em \"Nova Aferição\" para cadastrar sua pressão arterial, batimentos cardíacos e acompanhar seus gráficos.",
            )
          }
        } else {
          items(measurements, key = { it.id }) { measurement ->
            MeasurementCard(
              measurement = measurement,
              onEdit = { onEditMeasurement(measurement) },
              onDelete = { onDeleteMeasurement(measurement.id) },
              onAcknowledgeAlert = { onAcknowledgeAlert(measurement.id) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LatestTelemetryHeroCard(
  latest: Measurement?,
  onAddClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(24.dp)),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_hero_banner),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.matchParentSize(),
    )
    Box(
      modifier = Modifier
        .matchParentSize()
        .background(
          Brush.linearGradient(
            colors = listOf(Color(0xE6053847), Color(0xCC0A5163)),
          )
        ),
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (latest != null) "Última Aferição" else "PulsoVital",
          style = MaterialTheme.typography.titleMedium,
          color = Color.White.copy(alpha = 0.9f),
        )
        if (latest != null) {
          SeverityPill(severity = latest.severityEnum, short = true)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (latest != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Row(verticalAlignment = Alignment.Bottom) {
              Text(
                text = "${latest.systolic}/${latest.diastolic}",
                fontFamily = RobotoMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = Color.White,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "mmHg",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 6.dp),
              )
            }
            Text(
              text = formatMeasurementTimestamp(latest),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.78f),
            )
          }

          Surface(
            color = Color.White.copy(alpha = 0.14f),
            shape = RoundedCornerShape(16.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = "Batimentos",
                tint = PulseCoral,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${latest.heartRate} bpm",
                fontFamily = RobotoMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "PAM: ${latest.meanArterialPressure} mmHg • Pulso: ${latest.pulsePressure} mmHg",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
      } else {
        Text(
          text = "Comece registrando sua primeira aferição para gerar gráficos e análise de riscos.",
          style = MaterialTheme.typography.bodyLarge,
          color = Color.White.copy(alpha = 0.92f),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Button(
        onClick = onAddClick,
        colors = ButtonDefaults.buttonColors(
          containerColor = Color.White,
          contentColor = Color(0xFF074E62),
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("hero_new_measurement_button"),
      ) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Nova Aferição", fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun MiniStatCard(
  label: String,
  value: String,
  unit: String,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        fontFamily = RobotoMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
      Text(
        text = unit,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun QuickShortcutCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.clickable(onClick = onClick),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          maxLines = 1,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun PeriodSummaryCard(measurements: List<Measurement>) {
  val context = LocalContext.current
  val week = remember(measurements) { MeasurementStats.period(measurements, 7) }
  val month = remember(measurements) { MeasurementStats.period(measurements, 30) }
  fun line(label: String, st: io.github.chavatte.vitalpulse.domain.PeriodStats): String =
    if (st.count == 0) "$label: sem aferições"
    else "$label: ${st.avgSystolic}/${st.avgDiastolic} mmHg · ${st.avgHeartRate} bpm · ${st.normalPercent}% normal (${st.count})"
  Card(modifier = Modifier.fillMaxWidth().testTag("period_summary_card")) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text("Resumo do período", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Spacer(Modifier.height(6.dp))
      Text(line("7 dias", week), style = MaterialTheme.typography.bodyMedium)
      Text(line("30 dias", month), style = MaterialTheme.typography.bodyMedium)
      if (week.morningAvgSystolic != null || week.eveningAvgSystolic != null) {
        Text(
          "Sistólica manhã ${week.morningAvgSystolic ?: "—"} · noite ${week.eveningAvgSystolic ?: "—"} mmHg",
          style = MaterialTheme.typography.bodySmall,
        )
      }
      if (month.streakDays > 1) {
        Text("Sequência: ${month.streakDays} dias seguidos aferindo", style = MaterialTheme.typography.bodySmall)
      }
      Spacer(Modifier.height(8.dp))
      TextButton(onClick = {
        val intent = Intent(Intent.ACTION_SEND).apply {
          type = "text/csv"
          putExtra(Intent.EXTRA_SUBJECT, "Vital Pulse — aferições (CSV)")
          putExtra(Intent.EXTRA_TEXT, MeasurementStats.toCsv(measurements))
        }
        context.startActivity(Intent.createChooser(intent, "Exportar aferições"))
      }) { Text("Exportar CSV (compartilhar)") }
    }
  }
}
