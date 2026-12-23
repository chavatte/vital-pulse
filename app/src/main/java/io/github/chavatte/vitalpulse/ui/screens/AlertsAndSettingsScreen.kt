package io.github.chavatte.vitalpulse.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.chavatte.vitalpulse.R
import io.github.chavatte.vitalpulse.domain.CardioAnalyzer
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.model.UserThresholds
import io.github.chavatte.vitalpulse.notifications.AlertNotifier
import io.github.chavatte.vitalpulse.ui.components.EmptyMeasurementsCard
import io.github.chavatte.vitalpulse.ui.components.colors
import io.github.chavatte.vitalpulse.ui.components.formatMeasurementTimestamp
import io.github.chavatte.vitalpulse.ui.state.UiState
import io.github.chavatte.vitalpulse.ui.theme.RobotoMonoFontFamily
import kotlin.math.roundToInt

@Composable
fun AlertsAndSettingsScreen(
  measurementsState: UiState<List<Measurement>>,
  thresholds: UserThresholds,
  isSaving: Boolean,
  userEmail: String?,
  onAcknowledgeAlert: (String) -> Unit,
  onSaveThresholds: (UserThresholds) -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val measurements = (measurementsState as? UiState.Success)?.data ?: emptyList()
  val alertMeasurements = remember(measurements) { measurements.filter { it.hasAlert } }

  var sysHigh by remember(thresholds) { mutableFloatStateOf(thresholds.systolicHighLimit.toFloat()) }
  var sysLow by remember(thresholds) { mutableFloatStateOf(thresholds.systolicLowLimit.toFloat()) }
  var diaHigh by remember(thresholds) { mutableFloatStateOf(thresholds.diastolicHighLimit.toFloat()) }
  var diaLow by remember(thresholds) { mutableFloatStateOf(thresholds.diastolicLowLimit.toFloat()) }
  var hrHigh by remember(thresholds) { mutableFloatStateOf(thresholds.heartRateHighLimit.toFloat()) }
  var hrLow by remember(thresholds) { mutableFloatStateOf(thresholds.heartRateLowLimit.toFloat()) }
  var alertsEnabled by remember(thresholds) { mutableStateOf(thresholds.alertsEnabled) }
  var notificationPermGranted by remember {
    mutableStateOf(AlertNotifier.hasNotificationPermission(context))
  }

  val notificationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    notificationPermGranted = granted
    if (granted) {
      AlertNotifier.ensureChannel(context)
    }
  }

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = modifier.fillMaxSize(),
  ) {
    item {
      Text(
        text = "Alertas & Limites",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Revise registros fora da faixa normal e personalize seus limites de alerta.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Limites para Emissão de Alertas",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Emitir alertas automáticos",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Exibe aviso imediato e notificação quando exceder limites.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = alertsEnabled,
              onCheckedChange = { enabled ->
                alertsEnabled = enabled
                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationPermGranted) {
                  notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
              },
              modifier = Modifier.testTag("alerts_enabled_switch"),
            )
          }

          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationPermGranted && alertsEnabled) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              ) {
                Text(
                  text = "Autorize notificações do sistema para alertas fora do app.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.weight(1f),
                )
                TextButton(
                  onClick = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                  modifier = Modifier.testTag("request_notification_permission_button"),
                ) {
                  Text("Ativar")
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          ThresholdSlider(
            label = "Sistólica Máxima",
            value = sysHigh,
            unit = "mmHg",
            range = 115f..190f,
            onValueChange = { next ->
              sysHigh = next.coerceAtLeast(sysLow + 10f)
            },
          )
          ThresholdSlider(
            label = "Sistólica Mínima",
            value = sysLow,
            unit = "mmHg",
            range = 70f..110f,
            onValueChange = { next ->
              sysLow = next.coerceAtMost(sysHigh - 10f)
            },
          )
          ThresholdSlider(
            label = "Diastólica Máxima",
            value = diaHigh,
            unit = "mmHg",
            range = 75f..120f,
            onValueChange = { next ->
              diaHigh = next.coerceAtLeast(diaLow + 10f)
            },
          )
          ThresholdSlider(
            label = "Diastólica Mínima",
            value = diaLow,
            unit = "mmHg",
            range = 40f..75f,
            onValueChange = { next ->
              diaLow = next.coerceAtMost(diaHigh - 10f)
            },
          )
          ThresholdSlider(
            label = "Batimentos Máximo",
            value = hrHigh,
            unit = "bpm",
            range = 85f..150f,
            onValueChange = { next ->
              hrHigh = next.coerceAtLeast(hrLow + 15f)
            },
          )
          ThresholdSlider(
            label = "Batimentos Mínimo",
            value = hrLow,
            unit = "bpm",
            range = 40f..70f,
            onValueChange = { next ->
              hrLow = next.coerceAtMost(hrHigh - 15f)
            },
          )

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = {
              onSaveThresholds(
                thresholds.copy(
                  systolicHighLimit = sysHigh.roundToInt().toLong(),
                  systolicLowLimit = sysLow.roundToInt().toLong(),
                  diastolicHighLimit = diaHigh.roundToInt().toLong(),
                  diastolicLowLimit = diaLow.roundToInt().toLong(),
                  heartRateHighLimit = hrHigh.roundToInt().toLong(),
                  heartRateLowLimit = hrLow.roundToInt().toLong(),
                  alertsEnabled = alertsEnabled,
                )
              )
            },
            enabled = !isSaving,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("save_thresholds_button"),
          ) {
            Text(if (isSaving) "Salvando..." else "Salvar Limites de Alerta")
          }
        }
      }
    }

    item {
      Text(
        text = "Histórico de Alertas (${alertMeasurements.size})",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    if (alertMeasurements.isEmpty()) {
      item {
        EmptyMeasurementsCard(
          title = "Nenhum alerta emitido",
          subtitle = "Todas as suas aferições registradas até o momento estiveram dentro dos limites configurados.",
        )
      }
    } else {
      items(alertMeasurements, key = { it.id }) { m ->
        val eval = remember(m, thresholds) {
          CardioAnalyzer.evaluateMeasurement(
            systolic = m.systolic.toInt(),
            diastolic = m.diastolic.toInt(),
            heartRate = m.heartRate.toInt(),
            thresholds = thresholds,
          )
        }
        val (fg, bg) = m.severityEnum.colors()

        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(
            width = if (m.alertAcknowledged) 1.dp else 1.5.dp,
            color = if (m.alertAcknowledged) MaterialTheme.colorScheme.outline.copy(alpha = 0.45f) else fg.copy(alpha = 0.6f),
          ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = if (m.alertAcknowledged) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                  contentDescription = null,
                  tint = if (m.alertAcknowledged) MaterialTheme.colorScheme.onSurfaceVariant else fg,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "${m.systolic}/${m.diastolic} mmHg • ${m.heartRate} bpm",
                  fontFamily = RobotoMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Surface(color = bg, shape = RoundedCornerShape(50)) {
                Text(
                  text = m.severityEnum.shortLabelPt,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = fg,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = formatMeasurementTimestamp(m),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))
            eval.alertReasons.forEach { reason ->
              Text(
                text = "• $reason",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            if (!m.alertAcknowledged) {
              Spacer(modifier = Modifier.height(10.dp))
              OutlinedButton(
                onClick = { onAcknowledgeAlert(m.id) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(44.dp)
                  .testTag("acknowledge_alert_button_${m.id}"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.NotificationsActive,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Confirmar Ciência do Alerta")
              }
            }
          }
        }
      }
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Conta Conectada",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (!userEmail.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = userEmail,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.Logout,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.sign_out))
          }
        }
      }
    }
  }
}

@Composable
private fun ThresholdSlider(
  label: String,
  value: Float,
  unit: String,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "${value.roundToInt()} $unit",
        fontFamily = RobotoMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = range,
    )
  }
}
