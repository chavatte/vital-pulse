package io.github.chavatte.vitalpulse.domain

import io.github.chavatte.vitalpulse.model.BpSeverity
import io.github.chavatte.vitalpulse.model.HrStatus
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.model.Posture
import io.github.chavatte.vitalpulse.model.SymptomTag
import io.github.chavatte.vitalpulse.model.UserThresholds
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class MeasurementEvaluation(
  val severity: BpSeverity,
  val hrStatus: HrStatus,
  val hasAlert: Boolean,
  val alertReasons: List<String>,
  val isUrgent: Boolean,
)

enum class LikelihoodLevel(val labelPt: String) {
  HIGH("Atenção Alta"),
  MODERATE("Atenção Moderada"),
  LOW("Informativo"),
  OPTIMAL("Saudável"),
}

data class ConditionInsight(
  val id: String,
  val title: String,
  val likelihood: LikelihoodLevel,
  val category: String,
  val summary: String,
  val evidence: String,
  val guidance: String,
)

data class CardioSummaryStats(
  val totalCount: Int,
  val avgSystolic: Int,
  val avgDiastolic: Int,
  val avgHeartRate: Int,
  val avgMap: Int,
  val avgPulsePressure: Int,
  val maxSystolic: Int,
  val minSystolic: Int,
  val alertCount: Int,
  val unacknowledgedAlerts: Int,
)

object CardioAnalyzer {

  fun classifyBloodPressure(systolic: Int, diastolic: Int): BpSeverity {
    return when {
      systolic >= 180 || diastolic >= 120 -> BpSeverity.CRISIS
      systolic >= 140 || diastolic >= 90 -> BpSeverity.STAGE_2
      systolic in 130..139 || diastolic in 80..89 -> BpSeverity.STAGE_1
      systolic < 90 || diastolic < 60 -> BpSeverity.HYPOTENSION
      systolic in 120..129 && diastolic < 80 -> BpSeverity.ELEVATED
      else -> BpSeverity.NORMAL
    }
  }

  fun classifyHeartRate(heartRate: Int, thresholds: UserThresholds): HrStatus {
    return when {
      heartRate < thresholds.heartRateLowLimit -> HrStatus.BRADYCARDIA
      heartRate > thresholds.heartRateHighLimit -> HrStatus.TACHYCARDIA
      else -> HrStatus.NORMAL
    }
  }

  fun evaluateMeasurement(
    systolic: Int,
    diastolic: Int,
    heartRate: Int,
    thresholds: UserThresholds,
  ): MeasurementEvaluation {
    val severity = classifyBloodPressure(systolic, diastolic)
    val hrStatus = classifyHeartRate(heartRate, thresholds)
    val reasons = mutableListOf<String>()

    if (systolic >= thresholds.systolicHighLimit) {
      reasons += "Pressão sistólica acima do limite (${systolic} ≥ ${thresholds.systolicHighLimit} mmHg)"
    } else if (systolic < thresholds.systolicLowLimit) {
      reasons += "Pressão sistólica abaixo do limite (${systolic} < ${thresholds.systolicLowLimit} mmHg)"
    }

    if (diastolic >= thresholds.diastolicHighLimit) {
      reasons += "Pressão diastólica acima do limite (${diastolic} ≥ ${thresholds.diastolicHighLimit} mmHg)"
    } else if (diastolic < thresholds.diastolicLowLimit) {
      reasons += "Pressão diastólica abaixo do limite (${diastolic} < ${thresholds.diastolicLowLimit} mmHg)"
    }

    if (heartRate > thresholds.heartRateHighLimit) {
      reasons += "Batimentos elevados — taquicardia (${heartRate} > ${thresholds.heartRateHighLimit} bpm)"
    } else if (heartRate < thresholds.heartRateLowLimit) {
      reasons += "Batimentos reduzidos — bradicardia (${heartRate} < ${thresholds.heartRateLowLimit} bpm)"
    }

    if (severity == BpSeverity.CRISIS && reasons.none { it.contains("180") }) {
      reasons += "Nível compatível com crise hipertensiva (≥ 180/120 mmHg)"
    }

    val isUrgent = severity == BpSeverity.CRISIS ||
      heartRate >= 140 ||
      heartRate <= 40 ||
      systolic <= 75

    return MeasurementEvaluation(
      severity = severity,
      hrStatus = hrStatus,
      hasAlert = reasons.isNotEmpty(),
      alertReasons = reasons,
      isUrgent = isUrgent,
    )
  }

  fun computeStats(measurements: List<Measurement>): CardioSummaryStats? {
    if (measurements.isEmpty()) return null
    val count = measurements.size
    val avgSys = measurements.map { it.systolic }.average().roundToInt()
    val avgDia = measurements.map { it.diastolic }.average().roundToInt()
    val avgHr = measurements.map { it.heartRate }.average().roundToInt()
    val avgMap = measurements.map { it.meanArterialPressure }.average().roundToInt()
    val avgPp = measurements.map { it.pulsePressure }.average().roundToInt()
    val maxSys = measurements.maxOf { it.systolic.toInt() }
    val minSys = measurements.minOf { it.systolic.toInt() }
    val alertCount = measurements.count { it.hasAlert }
    val unack = measurements.count { it.hasAlert && !it.alertAcknowledged }
    return CardioSummaryStats(
      totalCount = count,
      avgSystolic = avgSys,
      avgDiastolic = avgDia,
      avgHeartRate = avgHr,
      avgMap = avgMap,
      avgPulsePressure = avgPp,
      maxSystolic = maxSys,
      minSystolic = minSys,
      alertCount = alertCount,
      unacknowledgedAlerts = unack,
    )
  }

  fun analyzePossibleConditions(
    measurements: List<Measurement>,
    thresholds: UserThresholds,
  ): List<ConditionInsight> {
    if (measurements.isEmpty()) return emptyList()

    val insights = mutableListOf<ConditionInsight>()
    val latest = measurements.first()
    val recent = measurements.take(10)
    val avgSys = recent.map { it.systolic }.average()
    val avgDia = recent.map { it.diastolic }.average()
    val avgHr = recent.map { it.heartRate }.average()
    val avgPp = recent.map { it.pulsePressure }.average()

    val crisisCount = recent.count { it.severityEnum == BpSeverity.CRISIS }
    val stage2Count = recent.count { it.severityEnum == BpSeverity.STAGE_2 }
    val stage1OrMoreCount = recent.count {
      it.severityEnum.riskRank >= BpSeverity.STAGE_1.riskRank
    }
    val hypoCount = recent.count { it.severityEnum == BpSeverity.HYPOTENSION }
    val tachyCount = recent.count { it.hrStatusEnum == HrStatus.TACHYCARDIA }
    val bradyCount = recent.count { it.hrStatusEnum == HrStatus.BRADYCARDIA }

    val hasRedFlagSymptoms = recent.any { m ->
      m.symptoms.any {
        it == SymptomTag.CHEST_PAIN.name ||
          it == SymptomTag.SHORTNESS_BREATH.name ||
          it == SymptomTag.BLURRED_VISION.name
      }
    }

    if (crisisCount > 0 || latest.severityEnum == BpSeverity.CRISIS) {
      insights += ConditionInsight(
        id = "hypertensive_crisis",
        title = "Risco de Crise ou Urgência Hipertensiva",
        likelihood = LikelihoodLevel.HIGH,
        category = "Pressão Arterial Crítica",
        summary = "Valores iguais ou superiores a 180/120 mmHg representam sobrecarga vascular aguda e risco de lesão em órgãos-alvo.",
        evidence = "$crisisCount aferição(ões) recentes em faixa crítica (última: ${latest.systolic}/${latest.diastolic} mmHg)" +
          if (hasRedFlagSymptoms) " com sintomas de alerta associados." else ".",
        guidance = if (hasRedFlagSymptoms) {
          "Procure atendimento médico de emergência imediatamente, especialmente na presença de dor torácica, falta de ar ou alteração visual."
        } else {
          "Repouse por 5 a 10 minutos e repita a aferição. Se persistir ≥ 180/120 mmHg, procure avaliação médica imediata."
        },
      )
    }

    if (avgSys >= 130.0 || avgDia >= 80.0 || stage1OrMoreCount >= 2 || stage2Count >= 1) {
      val isStage2 = avgSys >= 140.0 || avgDia >= 90.0 || stage2Count >= 2
      insights += ConditionInsight(
        id = "systemic_hypertension",
        title = if (isStage2) "Possível Hipertensão Arterial (Estágio 2)" else "Possível Hipertensão Arterial (Estágio 1)",
        likelihood = if (isStage2 || stage1OrMoreCount >= 3) LikelihoodLevel.HIGH else LikelihoodLevel.MODERATE,
        category = "Hipertensão Crônica",
        summary = "Elevação sustentada da pressão arterial aumenta o risco de hipertrofia ventricular, AVC e doença renal crônica.",
        evidence = "Média recente de ${avgSys.roundToInt()}/${avgDia.roundToInt()} mmHg em ${recent.size} aferições ($stage1OrMoreCount acima de 130/80 mmHg).",
        guidance = "Mantenha um diário em horários fixos (manhã e noite), reduza o consumo de sódio e agende avaliação cardiológica para confirmação via MAPA/MRPA.",
      )
    } else if (avgSys in 120.0..129.9 && avgDia < 80.0) {
      insights += ConditionInsight(
        id = "pre_hypertension",
        title = "Tendência a Pré-Hipertensão (Pressão Elevada)",
        likelihood = LikelihoodLevel.LOW,
        category = "Risco Cardiovascular Inicial",
        summary = "Pressão sistólica entre 120–129 mmHg indica maior probabilidade de progressão para hipertensão sem mudanças no estilo de vida.",
        evidence = "Média sistólica recente de ${avgSys.roundToInt()} mmHg.",
        guidance = "Priorize atividade física aeróbica regular, controle do estresse, sono adequado e moderação de sódio e cafeína.",
      )
    }

    if (avgSys >= 140.0 && avgDia < 90.0 && avgPp >= 60.0) {
      insights += ConditionInsight(
        id = "isolated_systolic",
        title = "Hipertensão Sistólica Isolada / Rigidez Arterial",
        likelihood = LikelihoodLevel.MODERATE,
        category = "Pressão de Pulso Alargada",
        summary = "Pressão de pulso média elevada (≥ 60 mmHg) com diastólica controlada sugere menor complacência das grandes artérias.",
        evidence = "Pressão de pulso média de ${avgPp.roundToInt()} mmHg (média ${avgSys.roundToInt()}/${avgDia.roundToInt()} mmHg).",
        guidance = "Converse com seu médico sobre avaliação vascular e controle gradual da pressão sistólica.",
      )
    }

    if (hypoCount >= 1 || avgSys < 90.0 || avgDia < 60.0) {
      val standingHypo = recent.any {
        it.severityEnum == BpSeverity.HYPOTENSION &&
          (it.postureEnum == Posture.STANDING || it.symptoms.contains(SymptomTag.DIZZINESS.name))
      }
      insights += ConditionInsight(
        id = "hypotension",
        title = if (standingHypo) "Hipotensão / Suspeita de Hipotensão Ortostática" else "Hipotensão Arterial",
        likelihood = if (hypoCount >= 2 || standingHypo) LikelihoodLevel.HIGH else LikelihoodLevel.MODERATE,
        category = "Baixa Perfusão",
        summary = "Pressão abaixo de 90/60 mmHg pode reduzir o fluxo sanguíneo cerebral, causando tontura, fraqueza ou síncope.",
        evidence = "$hypoCount aferição(ões) abaixo de 90/60 mmHg" +
          if (standingHypo) " associada(s) a postura em pé ou tontura." else ".",
        guidance = "Hidrate-se bem, levante-se devagar e investigue com médico possíveis causas (desidratação, ajuste de anti-hipertensivos ou disautonomia).",
      )
    }

    if (tachyCount >= 1 || avgHr > thresholds.heartRateHighLimit) {
      val hasPalpitations = recent.any { it.symptoms.contains(SymptomTag.PALPITATIONS.name) }
      insights += ConditionInsight(
        id = "tachycardia",
        title = if (hasPalpitations) "Taquicardia com Palpitações (Investigar Arritmia)" else "Taquicardia Sinusal / Frequência Elevada",
        likelihood = if (tachyCount >= 2 || hasPalpitations) LikelihoodLevel.HIGH else LikelihoodLevel.MODERATE,
        category = "Ritmo Cardíaco",
        summary = "Frequência cardíaca acima de ${thresholds.heartRateHighLimit} bpm em repouso pode ocorrer por estresse, febre, anemia, hipertireoidismo ou taquiarritmias.",
        evidence = "$tachyCount registro(s) acima de ${thresholds.heartRateHighLimit} bpm (média de ${avgHr.roundToInt()} bpm).",
        guidance = "Evite estimulantes (cafeína, energéticos) antes de aferir. Se houver palpitações persistentes, dor no peito ou tontura, realize um ECG.",
      )
    }

    if (bradyCount >= 1 || avgHr < thresholds.heartRateLowLimit) {
      val symptomatic = recent.any {
        it.hrStatusEnum == HrStatus.BRADYCARDIA &&
          (it.symptoms.contains(SymptomTag.DIZZINESS.name) || it.symptoms.contains(SymptomTag.FATIGUE.name))
      }
      insights += ConditionInsight(
        id = "bradycardia",
        title = "Bradicardia (Frequência Cardíaca Baixa)",
        likelihood = if (symptomatic || bradyCount >= 2) LikelihoodLevel.MODERATE else LikelihoodLevel.LOW,
        category = "Condução Elétrica",
        summary = "Batimentos abaixo de ${thresholds.heartRateLowLimit} bpm podem ser fisiológicos em atletas ou indicar efeito medicamentoso (ex.: betabloqueadores) ou bloqueio nodal.",
        evidence = "$bradyCount registro(s) abaixo de ${thresholds.heartRateLowLimit} bpm (média ${avgHr.roundToInt()} bpm).",
        guidance = if (symptomatic) {
          "Como há relato de tontura ou fadiga, procure avaliação cardiológica e eletrocardiograma."
        } else {
          "Se você não pratica esportes de alta resistência ou usa medicação cardíaca, mencione estes valores na próxima consulta."
        },
      )
    }

    if (recent.size >= 3) {
      val sysValues = recent.map { it.systolic.toDouble() }
      val mean = sysValues.average()
      val stdDev = sqrt(sysValues.map { (it - mean) * (it - mean) }.average())
      if (stdDev >= 15.0) {
        insights += ConditionInsight(
          id = "bp_variability",
          title = "Alta Variabilidade da Pressão Arterial",
          likelihood = LikelihoodLevel.MODERATE,
          category = "Estabilidade Hemodinâmica",
          summary = "Oscilações bruscas entre aferições podem estar ligadas a técnica inconsistente, estresse agudo, apneia do sono ou horários irregulares de medicação.",
          evidence = "Desvio padrão sistólico de ${stdDev.roundToInt()} mmHg entre as últimas ${recent.size} medições.",
          guidance = "Padronize 5 minutos de repouso sentado antes de medir, com braço apoiado na altura do coração e bexiga vazia.",
        )
      }
    }

    if (insights.isEmpty()) {
      insights += ConditionInsight(
        id = "healthy_profile",
        title = "Perfil Hemodinâmico Dentro da Normalidade",
        likelihood = LikelihoodLevel.OPTIMAL,
        category = "Equilíbrio Cardiovascular",
        summary = "Suas aferições recentes de pressão arterial e frequência cardíaca permanecem dentro das metas clínicas ideais.",
        evidence = "Média de ${avgSys.roundToInt()}/${avgDia.roundToInt()} mmHg e ${avgHr.roundToInt()} bpm em ${recent.size} registro(s).",
        guidance = "Continue mantendo hábitos saudáveis e registrando medições periodicamente para acompanhar sua tendência ao longo do tempo.",
      )
    }

    return insights
  }
}
