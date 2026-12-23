package io.github.chavatte.vitalpulse.ui.screens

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MedicalInformation
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.chavatte.vitalpulse.R
import io.github.chavatte.vitalpulse.domain.ConditionInsight
import io.github.chavatte.vitalpulse.domain.LikelihoodLevel
import io.github.chavatte.vitalpulse.ui.components.EmptyMeasurementsCard
import io.github.chavatte.vitalpulse.ui.theme.RobotoMonoFontFamily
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

private fun LikelihoodLevel.colors(): Pair<Color, Color> = when (this) {
  LikelihoodLevel.HIGH -> StatusStage2 to StatusStage2Bg
  LikelihoodLevel.MODERATE -> StatusStage1 to StatusStage1Bg
  LikelihoodLevel.LOW -> StatusElevated to StatusElevatedBg
  LikelihoodLevel.OPTIMAL -> StatusNormal to StatusNormalBg
}

@Composable
fun ConditionsScreen(
  insights: List<ConditionInsight>,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = modifier.fillMaxSize(),
  ) {
    item {
      Text(
        text = "Possíveis Condições",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Correlação automática entre seu histórico de pressão, batimentos cardíacos, pressão de pulso e sintomas.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (insights.isEmpty()) {
      item {
        EmptyMeasurementsCard(
          title = "Aguardando aferições",
          subtitle = "Registre pelo menos uma medição para analisarmos padrões clínicos e possíveis condições associadas.",
        )
      }
    } else {
      items(insights, key = { it.id }) { insight ->
        ConditionInsightCard(insight = insight)
      }
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.MedicalInformation,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Tabela de Referência Clínica",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          ReferenceRow("Hipotensão", "< 90 ou < 60 mmHg", StatusHypo)
          ReferenceRow("Normal", "90–119 e 60–79 mmHg", StatusNormal)
          ReferenceRow("Elevada", "120–129 e < 80 mmHg", StatusElevated)
          ReferenceRow("Hipertensão Estágio 1", "130–139 ou 80–89 mmHg", StatusStage1)
          ReferenceRow("Hipertensão Estágio 2", "≥ 140 ou ≥ 90 mmHg", StatusStage2)
          ReferenceRow("Crise Hipertensiva", "≥ 180 ou ≥ 120 mmHg", StatusStage2)

          HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

          ReferenceRow("Bradicardia", "< 60 bpm (repouso)", StatusHypo)
          ReferenceRow("Frequência Normal", "60 – 100 bpm", StatusNormal)
          ReferenceRow("Taquicardia", "> 100 bpm (repouso)", StatusStage2)
        }
      }
    }

    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(14.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.medical_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun ConditionInsightCard(insight: ConditionInsight) {
  val (fg, bg) = insight.likelihood.colors()
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("condition_card_${insight.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = insight.category,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          color = bg,
          shape = RoundedCornerShape(50),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Icon(
              imageVector = if (insight.likelihood == LikelihoodLevel.OPTIMAL) {
                Icons.Outlined.CheckCircle
              } else {
                Icons.Outlined.WarningAmber
              },
              contentDescription = null,
              tint = fg,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = insight.likelihood.labelPt,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = fg,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = insight.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = insight.summary,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text(
            text = "Evidência nos registros",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = insight.evidence,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Orientação: ${insight.guidance}",
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
private fun ReferenceRow(label: String, range: String, color: Color) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      fontWeight = FontWeight.Medium,
      color = color,
    )
    Text(
      text = range,
      fontFamily = RobotoMonoFontFamily,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
