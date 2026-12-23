package io.github.chavatte.vitalpulse.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ArmSide(val labelPt: String) {
  LEFT("Braço Esquerdo"),
  RIGHT("Braço Direito");

  companion object {
    fun fromRaw(raw: String?): ArmSide =
      entries.firstOrNull { it.name == raw } ?: LEFT
  }
}

enum class Posture(val labelPt: String) {
  SITTING("Sentado"),
  STANDING("Em pé"),
  LYING("Deitado");

  companion object {
    fun fromRaw(raw: String?): Posture =
      entries.firstOrNull { it.name == raw } ?: SITTING
  }
}

enum class BpSeverity(val labelPt: String, val shortLabelPt: String, val riskRank: Int) {
  HYPOTENSION("Hipotensão", "Baixa", 2),
  NORMAL("Pressão Normal", "Normal", 0),
  ELEVATED("Pressão Elevada", "Elevada", 1),
  STAGE_1("Hipertensão Estágio 1", "Estágio 1", 3),
  STAGE_2("Hipertensão Estágio 2", "Estágio 2", 4),
  CRISIS("Crise Hipertensiva", "Crise", 5);

  companion object {
    fun fromRaw(raw: String?): BpSeverity =
      entries.firstOrNull { it.name == raw } ?: NORMAL
  }
}

enum class HrStatus(val labelPt: String) {
  BRADYCARDIA("Bradicardia"),
  NORMAL("Ritmo Normal"),
  TACHYCARDIA("Taquicardia");

  companion object {
    fun fromRaw(raw: String?): HrStatus =
      entries.firstOrNull { it.name == raw } ?: NORMAL
  }
}

enum class SymptomTag(val labelPt: String) {
  HEADACHE("Dor de cabeça"),
  DIZZINESS("Tontura"),
  CHEST_PAIN("Dor no peito"),
  SHORTNESS_BREATH("Falta de ar"),
  PALPITATIONS("Palpitações"),
  FATIGUE("Fadiga"),
  BLURRED_VISION("Visão turva"),
  SWEATING("Sudorese");

  companion object {
    fun fromRaw(raw: String): SymptomTag? =
      entries.firstOrNull { it.name == raw }
  }
}

@Keep
@IgnoreExtraProperties
data class Measurement(
  @DocumentId val id: String = "",
  val userId: String = "",
  val systolic: Long = 120L,
  val diastolic: Long = 80L,
  val heartRate: Long = 72L,
  val arm: String = ArmSide.LEFT.name,
  val posture: String = Posture.SITTING.name,
  val notes: String? = null,
  val symptoms: List<String> = emptyList(),
  val severity: String = BpSeverity.NORMAL.name,
  val hrStatus: String = HrStatus.NORMAL.name,
  val hasAlert: Boolean = false,
  val alertAcknowledged: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val armEnum: ArmSide get() = ArmSide.fromRaw(arm)
  val postureEnum: Posture get() = Posture.fromRaw(posture)
  val severityEnum: BpSeverity get() = BpSeverity.fromRaw(severity)
  val hrStatusEnum: HrStatus get() = HrStatus.fromRaw(hrStatus)
  val pulsePressure: Long get() = (systolic - diastolic).coerceAtLeast(0L)
  val meanArterialPressure: Long get() = diastolic + ((systolic - diastolic) / 3L)
}

@Keep
@IgnoreExtraProperties
data class UserThresholds(
  val userId: String = "",
  val systolicHighLimit: Long = 140L,
  val systolicLowLimit: Long = 90L,
  val diastolicHighLimit: Long = 90L,
  val diastolicLowLimit: Long = 60L,
  val heartRateHighLimit: Long = 100L,
  val heartRateLowLimit: Long = 60L,
  val alertsEnabled: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)
