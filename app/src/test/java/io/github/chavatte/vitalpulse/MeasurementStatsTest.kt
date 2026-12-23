package io.github.chavatte.vitalpulse

import com.google.firebase.Timestamp
import io.github.chavatte.vitalpulse.domain.MeasurementStats
import io.github.chavatte.vitalpulse.model.Measurement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class MeasurementStatsTest {
  private fun m(sys: Long, daysAgo: Long, now: Long) = Measurement(
    systolic = sys, diastolic = 80, heartRate = 70,
    createdAt = Timestamp(Date(now - daysAgo * 86_400_000L)),
  )

  @Test fun periodFiltersAndAverages() {
    val now = System.currentTimeMillis()
    val stats = MeasurementStats.period(listOf(m(120, 1, now), m(140, 2, now), m(200, 40, now)), 7, now)
    assertEquals(2, stats.count)
    assertEquals(130, stats.avgSystolic)
  }

  @Test fun csvHasHeaderAndEscapesNotes() {
    val now = System.currentTimeMillis()
    val csv = MeasurementStats.toCsv(listOf(m(120, 0, now).copy(notes = "a\"b")))
    assertTrue(csv.startsWith("data_hora,"))
    assertTrue(csv.contains("\"a\"\"b\""))
  }
}
