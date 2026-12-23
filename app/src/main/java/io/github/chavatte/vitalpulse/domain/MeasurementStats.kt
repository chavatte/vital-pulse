package io.github.chavatte.vitalpulse.domain

import io.github.chavatte.vitalpulse.model.BpSeverity
import io.github.chavatte.vitalpulse.model.Measurement
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class PeriodStats(
  val count: Int,
  val avgSystolic: Int?,
  val avgDiastolic: Int?,
  val avgHeartRate: Int?,
  val normalPercent: Int?,
  val morningAvgSystolic: Int?,
  val eveningAvgSystolic: Int?,
  val streakDays: Int,
)

object MeasurementStats {
  fun period(measurements: List<Measurement>, days: Int, nowMillis: Long = System.currentTimeMillis()): PeriodStats {
    val cutoff = nowMillis - days * 86_400_000L
    val recent = measurements.filter { (it.createdAt?.toDate()?.time ?: 0L) >= cutoff }
    fun avg(values: List<Long>): Int? = if (values.isEmpty()) null else values.average().toInt()
    fun hourAvg(range: IntRange): Int? = avg(recent.filter {
      val cal = Calendar.getInstance().apply { timeInMillis = it.createdAt?.toDate()?.time ?: 0L }
      cal.get(Calendar.HOUR_OF_DAY) in range
    }.map { it.systolic })

    val daysWith = measurements.mapNotNull { it.createdAt?.toDate()?.time }.map { it / 86_400_000L }.toSet()
    var streak = 0
    var cursor = nowMillis / 86_400_000L
    if (cursor !in daysWith) cursor--
    while (cursor in daysWith) { streak++; cursor-- }
    return PeriodStats(
      count = recent.size,
      avgSystolic = avg(recent.map { it.systolic }),
      avgDiastolic = avg(recent.map { it.diastolic }),
      avgHeartRate = avg(recent.map { it.heartRate }),
      normalPercent = if (recent.isEmpty()) null else recent.count { it.severityEnum == BpSeverity.NORMAL } * 100 / recent.size,
      morningAvgSystolic = hourAvg(5..11),
      eveningAvgSystolic = hourAvg(18..23),
      streakDays = streak,
    )
  }

  fun toCsv(measurements: List<Measurement>): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    fun esc(s: String?): String = "\"" + (s ?: "").replace("\"", "\"\"") + "\""
    val rows = measurements.sortedBy { it.createdAt?.toDate()?.time ?: 0L }.map { m ->
      listOf(
        m.createdAt?.toDate()?.let { fmt.format(it) } ?: "",
        m.systolic.toString(), m.diastolic.toString(), m.heartRate.toString(),
        m.severityEnum.labelPt, m.armEnum.labelPt, m.postureEnum.labelPt,
        esc(m.symptoms.joinToString(";")), esc(m.notes),
      ).joinToString(",")
    }
    return (listOf("data_hora,sistolica_mmhg,diastolica_mmhg,batimentos_bpm,classificacao,braco,postura,sintomas,observacoes") + rows)
      .joinToString("\n")
  }
}
