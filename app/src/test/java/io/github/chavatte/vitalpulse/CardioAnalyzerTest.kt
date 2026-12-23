package io.github.chavatte.vitalpulse

import io.github.chavatte.vitalpulse.domain.CardioAnalyzer
import io.github.chavatte.vitalpulse.model.BpSeverity
import io.github.chavatte.vitalpulse.model.HrStatus
import io.github.chavatte.vitalpulse.model.Measurement
import io.github.chavatte.vitalpulse.model.Posture
import io.github.chavatte.vitalpulse.model.SymptomTag
import io.github.chavatte.vitalpulse.model.UserThresholds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardioAnalyzerTest {

  private val defaultThresholds = UserThresholds(userId = "u1")

  @Test
  fun classifiesNormalAndHypertensiveReadings() {
    assertEquals(BpSeverity.NORMAL, CardioAnalyzer.classifyBloodPressure(118, 76))
    assertEquals(BpSeverity.ELEVATED, CardioAnalyzer.classifyBloodPressure(125, 76))
    assertEquals(BpSeverity.STAGE_1, CardioAnalyzer.classifyBloodPressure(134, 82))
    assertEquals(BpSeverity.STAGE_2, CardioAnalyzer.classifyBloodPressure(146, 94))
    assertEquals(BpSeverity.CRISIS, CardioAnalyzer.classifyBloodPressure(185, 115))
    assertEquals(BpSeverity.HYPOTENSION, CardioAnalyzer.classifyBloodPressure(84, 54))
  }

  @Test
  fun evaluatesOutOfRangeAlertsAgainstCustomLimits() {
    val normalEval = CardioAnalyzer.evaluateMeasurement(118, 76, 72, defaultThresholds)
    assertFalse(normalEval.hasAlert)
    assertEquals(HrStatus.NORMAL, normalEval.hrStatus)

    val highEval = CardioAnalyzer.evaluateMeasurement(152, 96, 114, defaultThresholds)
    assertTrue(highEval.hasAlert)
    assertEquals(BpSeverity.STAGE_2, highEval.severity)
    assertEquals(HrStatus.TACHYCARDIA, highEval.hrStatus)
    assertTrue(highEval.alertReasons.size >= 3)

    val crisisEval = CardioAnalyzer.evaluateMeasurement(188, 122, 88, defaultThresholds)
    assertTrue(crisisEval.hasAlert)
    assertTrue(crisisEval.isUrgent)
  }

  @Test
  fun correlatesPossibleConditionsFromHistory() {
    val measurements = listOf(
      Measurement(
        id = "1",
        systolic = 154,
        diastolic = 84,
        heartRate = 112,
        posture = Posture.SITTING.name,
        symptoms = listOf(SymptomTag.PALPITATIONS.name, SymptomTag.HEADACHE.name),
        severity = BpSeverity.STAGE_2.name,
        hrStatus = HrStatus.TACHYCARDIA.name,
        hasAlert = true,
      ),
      Measurement(
        id = "2",
        systolic = 148,
        diastolic = 82,
        heartRate = 106,
        posture = Posture.SITTING.name,
        symptoms = emptyList(),
        severity = BpSeverity.STAGE_2.name,
        hrStatus = HrStatus.TACHYCARDIA.name,
        hasAlert = true,
      ),
    )

    val insights = CardioAnalyzer.analyzePossibleConditions(measurements, defaultThresholds)
    assertTrue(insights.any { it.id == "systemic_hypertension" })
    assertTrue(insights.any { it.id == "tachycardia" })
    assertTrue(insights.any { it.id == "isolated_systolic" })
  }
}
