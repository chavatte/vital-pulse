package io.github.chavatte.vitalpulse.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.github.chavatte.vitalpulse.MainActivity
import io.github.chavatte.vitalpulse.R
import io.github.chavatte.vitalpulse.domain.MeasurementEvaluation

object AlertNotifier {
  private const val CHANNEL_ID = "pulsovital_alerts"
  private const val CHANNEL_NAME = "Alertas de Pressão e Batimentos"
  private const val CHANNEL_DESC = "Notificações quando uma aferição ultrapassa os limites normais."

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val existing = manager.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          CHANNEL_NAME,
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = CHANNEL_DESC
          enableVibration(true)
        }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun emitOutOfRangeNotification(
    context: Context,
    systolic: Int,
    diastolic: Int,
    heartRate: Int,
    evaluation: MeasurementEvaluation,
  ) {
    if (!evaluation.hasAlert || !hasNotificationPermission(context)) return
    ensureChannel(context)

    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      1001,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val title = if (evaluation.isUrgent) {
      "Alerta Urgente: ${evaluation.severity.labelPt}"
    } else {
      "Alerta de Limite: ${evaluation.severity.shortLabelPt}"
    }

    val summary = "$systolic/$diastolic mmHg • $heartRate bpm\n" +
      evaluation.alertReasons.joinToString(" • ")

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_stat_pulse)
      .setContentTitle(title)
      .setContentText("$systolic/$diastolic mmHg • $heartRate bpm")
      .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    try {
      NotificationManagerCompat.from(context)
        .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    } catch (_: SecurityException) {

    }
  }
}
