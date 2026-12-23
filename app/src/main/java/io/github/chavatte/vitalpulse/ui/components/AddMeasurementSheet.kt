package io.github.chavatte.vitalpulse.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.chavatte.vitalpulse.domain.CardioAnalyzer
import io.github.chavatte.vitalpulse.model.ArmSide
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.model.Posture
import io.github.chavatte.vitalpulse.model.SymptomTag
import io.github.chavatte.vitalpulse.model.UserThresholds
import io.github.chavatte.vitalpulse.ui.theme.RobotoMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddMeasurementSheet(
  initialMeasurement: Measurement?,
  thresholds: UserThresholds,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    systolic: Int,
    diastolic: Int,
    heartRate: Int,
    arm: ArmSide,
    posture: Posture,
    symptoms: List<String>,
    notes: String?,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var systolicText by remember(initialMeasurement) {
    mutableStateOf((initialMeasurement?.systolic ?: 120L).toString())
  }
  var diastolicText by remember(initialMeasurement) {
    mutableStateOf((initialMeasurement?.diastolic ?: 80L).toString())
  }
  var heartRateText by remember(initialMeasurement) {
    mutableStateOf((initialMeasurement?.heartRate ?: 72L).toString())
  }
  var selectedArm by remember(initialMeasurement) {
    mutableStateOf(initialMeasurement?.armEnum ?: ArmSide.LEFT)
  }
  var selectedPosture by remember(initialMeasurement) {
    mutableStateOf(initialMeasurement?.postureEnum ?: Posture.SITTING)
  }
  var selectedSymptoms by remember(initialMeasurement) {
    mutableStateOf(initialMeasurement?.symptoms?.toSet() ?: emptySet())
  }
  var notes by remember(initialMeasurement) {
    mutableStateOf(initialMeasurement?.notes.orEmpty())
  }

  val sysVal = systolicText.toIntOrNull()
  val diaVal = diastolicText.toIntOrNull()
  val hrVal = heartRateText.toIntOrNull()

  val validationError = when {
    sysVal == null || sysVal !in 50..300 -> "Sistólica deve estar entre 50 e 300 mmHg."
    diaVal == null || diaVal !in 30..200 -> "Diastólica deve estar entre 30 e 200 mmHg."
    diaVal >= sysVal -> "A diastólica deve ser menor que a sistólica."
    hrVal == null || hrVal !in 25..250 -> "Batimentos devem estar entre 25 e 250 bpm."
    else -> null
  }

  val liveEvaluation = remember(sysVal, diaVal, hrVal, thresholds, validationError) {
    if (validationError == null && sysVal != null && diaVal != null && hrVal != null) {
      CardioAnalyzer.evaluateMeasurement(sysVal, diaVal, hrVal, thresholds)
    } else {
      null
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .navigationBarsPadding()
        .imePadding(),
    ) {
      Text(
        text = if (initialMeasurement == null) "Registrar Aferição" else "Editar Aferição",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Informe os valores do aparelho de pressão e oxímetro/pulso.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(16.dp))

      AnimatedVisibility(visible = liveEvaluation != null) {
        liveEvaluation?.let { eval ->
          val (fg, bg) = eval.severity.colors()
          Surface(
            color = bg,
            border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 14.dp),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = if (eval.hasAlert) Icons.Outlined.WarningAmber else Icons.Outlined.MonitorHeart,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = eval.severity.labelPt,
                    style = MaterialTheme.typography.titleSmall,
                    color = fg,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Text(
                  text = eval.hrStatus.labelPt,
                  style = MaterialTheme.typography.labelMedium,
                  color = fg,
                )
              }
              if (eval.hasAlert && eval.alertReasons.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = eval.alertReasons.first(),
                  style = MaterialTheme.typography.bodySmall,
                  color = fg,
                )
              }
            }
          }
        }
      }

      MetricStepperField(
        label = "Pressão Sistólica (Máxima)",
        unit = "mmHg",
        valueText = systolicText,
        onValueChange = { systolicText = it.filter(Char::isDigit).take(3) },
        onDecrement = {
          val next = ((sysVal ?: 120) - 1).coerceIn(50, 300)
          systolicText = next.toString()
        },
        onIncrement = {
          val next = ((sysVal ?: 120) + 1).coerceIn(50, 300)
          systolicText = next.toString()
        },
        testTag = "systolic_input",
      )

      Spacer(modifier = Modifier.height(12.dp))

      MetricStepperField(
        label = "Pressão Diastólica (Mínima)",
        unit = "mmHg",
        valueText = diastolicText,
        onValueChange = { diastolicText = it.filter(Char::isDigit).take(3) },
        onDecrement = {
          val next = ((diaVal ?: 80) - 1).coerceIn(30, 200)
          diastolicText = next.toString()
        },
        onIncrement = {
          val next = ((diaVal ?: 80) + 1).coerceIn(30, 200)
          diastolicText = next.toString()
        },
        testTag = "diastolic_input",
      )

      Spacer(modifier = Modifier.height(12.dp))

      MetricStepperField(
        label = "Batimentos Cardíacos",
        unit = "bpm",
        valueText = heartRateText,
        onValueChange = { heartRateText = it.filter(Char::isDigit).take(3) },
        onDecrement = {
          val next = ((hrVal ?: 72) - 1).coerceIn(25, 250)
          heartRateText = next.toString()
        },
        onIncrement = {
          val next = ((hrVal ?: 72) + 1).coerceIn(25, 250)
          heartRateText = next.toString()
        },
        testTag = "heart_rate_input",
      )

      if (validationError != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = validationError,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Braço aferido",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ArmSide.entries.forEachIndexed { index, arm ->
          SegmentedButton(
            selected = selectedArm == arm,
            onClick = { selectedArm = arm },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = ArmSide.entries.size),
            modifier = Modifier.testTag("arm_${arm.name}"),
          ) {
            Text(arm.labelPt, maxLines = 1)
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Postura",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        Posture.entries.forEachIndexed { index, posture ->
          SegmentedButton(
            selected = selectedPosture == posture,
            onClick = { selectedPosture = posture },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = Posture.entries.size),
            modifier = Modifier.testTag("posture_${posture.name}"),
          ) {
            Text(posture.labelPt, maxLines = 1)
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Sintomas percebidos (opcional)",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        SymptomTag.entries.forEach { tag ->
          val selected = tag.name in selectedSymptoms
          FilterChip(
            selected = selected,
            onClick = {
              selectedSymptoms = if (selected) {
                selectedSymptoms - tag.name
              } else {
                selectedSymptoms + tag.name
              }
            },
            label = { Text(tag.labelPt, style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.testTag("symptom_${tag.name}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = notes,
        onValueChange = { if (it.length <= 300) notes = it },
        label = { Text("Observações (opcional)") },
        placeholder = { Text("Ex.: Em repouso, após medicação matinal...") },
        maxLines = 3,
        supportingText = { Text("${notes.length}/300") },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("notes_input"),
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("cancel_measurement_button"),
        ) {
          Text("Cancelar")
        }
        Button(
          onClick = {
            if (validationError == null && sysVal != null && diaVal != null && hrVal != null) {
              onSave(
                sysVal,
                diaVal,
                hrVal,
                selectedArm,
                selectedPosture,
                selectedSymptoms.toList(),
                notes.takeIf { it.isNotBlank() },
              )
            }
          },
          enabled = validationError == null && !isSaving,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(2f)
            .height(50.dp)
            .testTag("save_measurement_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(if (isSaving) "Salvando..." else "Salvar Aferição")
        }
      }
    }
  }
}

@Composable
private fun MetricStepperField(
  label: String,
  unit: String,
  valueText: String,
  onValueChange: (String) -> Unit,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  testTag: String,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      FilledTonalIconButton(
        onClick = onDecrement,
        modifier = Modifier
          .size(48.dp)
          .testTag("${testTag}_dec"),
      ) {
        Icon(Icons.Outlined.Remove, contentDescription = "Diminuir $label")
      }

      OutlinedTextField(
        value = valueText,
        onValueChange = onValueChange,
        singleLine = true,
        suffix = { Text(unit, style = MaterialTheme.typography.labelMedium) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = MaterialTheme.typography.titleLarge.copy(
          fontFamily = RobotoMonoFontFamily,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        ),
        modifier = Modifier
          .weight(1f)
          .testTag(testTag),
      )

      FilledTonalIconButton(
        onClick = onIncrement,
        modifier = Modifier
          .size(48.dp)
          .testTag("${testTag}_inc"),
      ) {
        Icon(Icons.Outlined.Add, contentDescription = "Aumentar $label")
      }
    }
  }
}
