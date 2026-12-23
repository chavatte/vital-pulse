package io.github.chavatte.vitalpulse.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.chavatte.vitalpulse.ui.state.TriggeredAlertEvent
import io.github.chavatte.vitalpulse.ui.theme.RobotoMonoFontFamily
import io.github.chavatte.vitalpulse.ui.theme.StatusCrisis

@Composable
fun OutOfRangeAlertDialog(
  alertEvent: TriggeredAlertEvent,
  onDismiss: () -> Unit,
  onViewConditions: () -> Unit,
) {
  val (fg, bg) = alertEvent.evaluation.severity.colors()
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Surface(
        color = bg,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.size(56.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.WarningAmber,
          contentDescription = "Alerta de limite ultrapassado",
          tint = fg,
          modifier = Modifier.padding(14.dp),
        )
      }
    },
    title = {
      Text(
        text = if (alertEvent.evaluation.isUrgent) {
          "Alerta Urgente de Saúde"
        } else {
          "Índice Fora do Limite Normal"
        },
        style = MaterialTheme.typography.headlineSmall,
        color = if (alertEvent.evaluation.isUrgent) StatusCrisis else MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
          color = bg,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
          ) {
            Text(
              text = "${alertEvent.systolic}/${alertEvent.diastolic} mmHg",
              fontFamily = RobotoMonoFontFamily,
              fontWeight = FontWeight.Bold,
              color = fg,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "•  ${alertEvent.heartRate} bpm",
              fontFamily = RobotoMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
              color = fg,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "Classificação: ${alertEvent.evaluation.severity.labelPt} (${alertEvent.evaluation.hrStatus.labelPt})",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(8.dp))

        alertEvent.evaluation.alertReasons.forEach { reason ->
          Text(
            text = "• $reason",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 2.dp),
          )
        }

        if (alertEvent.evaluation.isUrgent) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Se você apresentar dor no peito, falta de ar, tontura intensa ou visão turva, procure atendimento médico de emergência (SAMU 192).",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = StatusCrisis,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onDismiss()
          onViewConditions()
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = if (alertEvent.evaluation.isUrgent) StatusCrisis else MaterialTheme.colorScheme.primary,
        ),
        modifier = Modifier.testTag("alert_dialog_view_conditions"),
      ) {
        Text("Ver Possíveis Condições")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("alert_dialog_dismiss"),
      ) {
        Text("Entendi")
      }
    },
  )
}
