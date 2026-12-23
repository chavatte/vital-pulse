package io.github.chavatte.vitalpulse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chavatte.vitalpulse.model.BpSeverity
import io.github.chavatte.vitalpulse.model.HrStatus
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.model.SymptomTag
import io.github.chavatte.vitalpulse.ui.theme.RobotoMonoFontFamily
import io.github.chavatte.vitalpulse.ui.theme.StatusCrisis
import io.github.chavatte.vitalpulse.ui.theme.StatusCrisisBg
import io.github.chavatte.vitalpulse.ui.theme.StatusElevated
import io.github.chavatte.vitalpulse.ui.theme.StatusElevatedBg
import io.github.chavatte.vitalpulse.ui.theme.StatusHypo
import io.github.chavatte.vitalpulse.ui.theme.StatusHypoBg
import io.github.chavatte.vitalpulse.ui.theme.StatusNormal
import io.github.chavatte.vitalpulse.ui.theme.StatusNormalBg
import io.github.chavatte.vitalpulse.ui.theme.StatusStage1
import io.github.chavatte.vitalpulse.ui.theme.StatusStage1Bg
import io.github.chavatte.vitalpulse.ui.theme.StatusStage2
import io.github.chavatte.vitalpulse.ui.theme.StatusStage2Bg
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

fun BpSeverity.colors(): Pair<Color, Color> = when (this) {
  BpSeverity.NORMAL -> StatusNormal to StatusNormalBg
  BpSeverity.ELEVATED -> StatusElevated to StatusElevatedBg
  BpSeverity.STAGE_1 -> StatusStage1 to StatusStage1Bg
  BpSeverity.STAGE_2 -> StatusStage2 to StatusStage2Bg
  BpSeverity.CRISIS -> StatusCrisis to StatusCrisisBg
  BpSeverity.HYPOTENSION -> StatusHypo to StatusHypoBg
}

fun HrStatus.colors(): Pair<Color, Color> = when (this) {
  HrStatus.NORMAL -> StatusNormal to StatusNormalBg
  HrStatus.BRADYCARDIA -> StatusHypo to StatusHypoBg
  HrStatus.TACHYCARDIA -> StatusStage2 to StatusStage2Bg
}

fun formatMeasurementTimestamp(measurement: Measurement): String {
  val ts = measurement.createdAt ?: measurement.updatedAt ?: Timestamp.now()
  val formatter = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale("pt", "BR"))
  return formatter.format(ts.toDate())
}

fun formatShortDate(measurement: Measurement): String {
  val ts = measurement.createdAt ?: measurement.updatedAt ?: Timestamp.now()
  val formatter = SimpleDateFormat("dd/MM", Locale("pt", "BR"))
  return formatter.format(ts.toDate())
}

@Composable
fun SeverityPill(
  severity: BpSeverity,
  modifier: Modifier = Modifier,
  short: Boolean = false,
) {
  val (fg, bg) = severity.colors()
  Surface(
    color = bg,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      Box(
        modifier = Modifier
          .size(7.dp)
          .clip(CircleShape)
          .background(fg)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = if (short) severity.shortLabelPt else severity.labelPt,
        color = fg,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeasurementCard(
  measurement: Measurement,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onAcknowledgeAlert: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val (sevFg, _) = measurement.severityEnum.colors()
  val (hrFg, hrBg) = measurement.hrStatusEnum.colors()
  val isPendingAlert = measurement.hasAlert && !measurement.alertAcknowledged

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(
      width = if (isPendingAlert) 1.5.dp else 1.dp,
      color = if (isPendingAlert) sevFg.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
    ),
    shape = MaterialTheme.shapes.medium,
    modifier = modifier
      .fillMaxWidth()
      .testTag("measurement_card_${measurement.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = formatMeasurementTimestamp(measurement),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SeverityPill(severity = measurement.severityEnum, short = true)
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = "${measurement.systolic}/${measurement.diastolic}",
            fontFamily = RobotoMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "mmHg",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
          )
        }

        Surface(
          color = hrBg,
          shape = RoundedCornerShape(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.FavoriteBorder,
              contentDescription = "Batimentos cardíacos",
              tint = hrFg,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "${measurement.heartRate} bpm",
              fontFamily = RobotoMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.sp,
              color = hrFg,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "${measurement.armEnum.labelPt} • ${measurement.postureEnum.labelPt} • PAM ${measurement.meanArterialPressure} mmHg",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (measurement.symptoms.isNotEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          measurement.symptoms.forEach { raw ->
            val label = SymptomTag.fromRaw(raw)?.labelPt ?: raw
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      if (!measurement.notes.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = measurement.notes,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (measurement.hasAlert) {
          Surface(
            color = if (measurement.alertAcknowledged) MaterialTheme.colorScheme.surfaceVariant else sevFg.copy(alpha = 0.12f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Icon(
                imageVector = if (measurement.alertAcknowledged) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                contentDescription = "Status do alerta",
                tint = if (measurement.alertAcknowledged) MaterialTheme.colorScheme.onSurfaceVariant else sevFg,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (measurement.alertAcknowledged) "Alerta verificado" else "Fora do limite",
                style = MaterialTheme.typography.labelSmall,
                color = if (measurement.alertAcknowledged) MaterialTheme.colorScheme.onSurfaceVariant else sevFg,
              )
            }
          }
        } else {
          Spacer(modifier = Modifier.width(1.dp))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (isPendingAlert) {
            IconButton(
              onClick = onAcknowledgeAlert,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("ack_alert_${measurement.id}"),
            ) {
              Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = "Confirmar alerta",
                tint = sevFg,
              )
            }
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("edit_measurement_${measurement.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = "Editar aferição",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("delete_measurement_${measurement.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Delete,
              contentDescription = "Excluir aferição",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
fun EmptyMeasurementsCard(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .fillMaxWidth()
        .padding(28.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = CircleShape,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
