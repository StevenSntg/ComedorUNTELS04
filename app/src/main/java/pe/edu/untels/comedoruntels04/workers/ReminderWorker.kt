package pe.edu.untels.comedoruntels04.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.edu.untels.comedoruntels04.HomeActivity
import pe.edu.untels.comedoruntels04.R
import pe.edu.untels.comedoruntels04.SettingsActivity
import pe.edu.untels.comedoruntels04.database.ComedorDatabase

/**
 * Worker para enviar recordatorios de reservas próximas
 * SEMANA 10: Servicios background, aplicativos en segundo plano, Hilos
 */
class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Verificar si las notificaciones están habilitadas
            if (!SettingsActivity.isNotificationsEnabled(applicationContext)) {
                return@withContext Result.success()
            }

            // Obtener reservas del día actual
            val database = ComedorDatabase.getDatabase(applicationContext)
            val studentCode = inputData.getString(KEY_STUDENT_CODE)

            if (studentCode != null) {
                checkAndSendReminders(studentCode)
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }

    private suspend fun checkAndSendReminders(studentCode: String) {
        // Aquí verificarías las reservas activas del estudiante
        // y enviarías notificaciones 1 hora antes de cada comida

        // Ejemplo: Enviar notificación de prueba
        sendNotification(
            title = "Recordatorio de Reserva",
            message = "Tu almuerzo está reservado para hoy a las 12:00 PM",
            mealType = "lunch"
        )
    }

    private fun sendNotification(title: String, message: String, mealType: String) {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Crear canal de notificación (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de Comedor",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de recordatorios de reservas"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 100, 50, 100)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Intent para abrir la app al tocar la notificación
        val intent = Intent(applicationContext, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Construir notificación
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .build()

        // Mostrar notificación
        notificationManager.notify(NOTIFICATION_ID++, notification)
    }

    companion object {
        const val WORK_NAME = "reminder_work"
        const val KEY_STUDENT_CODE = "student_code"
        private const val CHANNEL_ID = "comedor_reminders"
        private var NOTIFICATION_ID = 1000
    }
}
