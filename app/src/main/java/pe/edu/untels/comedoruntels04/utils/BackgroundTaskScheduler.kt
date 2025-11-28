package pe.edu.untels.comedoruntels04.utils

import android.content.Context
import androidx.work.*
import pe.edu.untels.comedoruntels04.SettingsActivity
import pe.edu.untels.comedoruntels04.workers.MenuSyncWorker
import pe.edu.untels.comedoruntels04.workers.ReminderWorker
import java.util.concurrent.TimeUnit

/**
 * Programador de tareas en segundo plano usando WorkManager
 * SEMANA 10: Servicios background, aplicativos en segundo plano, Hilos
 */
object BackgroundTaskScheduler {

    /**
     * Programa todas las tareas periódicas
     */
    fun scheduleAllTasks(context: Context, studentCode: String) {
        if (SettingsActivity.isAutoSyncEnabled(context)) {
            scheduleMenuSync(context)
        }

        if (SettingsActivity.isNotificationsEnabled(context)) {
            scheduleReminders(context, studentCode)
        }
    }

    /**
     * Programa sincronización periódica del menú (cada 6 horas)
     */
    fun scheduleMenuSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // Requiere internet
            .setRequiresBatteryNotLow(true) // Batería no baja
            .build()

        val menuSyncRequest = PeriodicWorkRequestBuilder<MenuSyncWorker>(
            6, TimeUnit.HOURS // Ejecutar cada 6 horas
        )
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.LINEAR,
                15, TimeUnit.MINUTES // Reintentar cada 15 minutos si falla
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            MenuSyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // Mantener si ya existe
            menuSyncRequest
        )
    }

    /**
     * Programa recordatorios de reservas (cada 1 hora)
     */
    fun scheduleReminders(context: Context, studentCode: String) {
        val inputData = Data.Builder()
            .putString(ReminderWorker.KEY_STUDENT_CODE, studentCode)
            .build()

        val reminderRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
            1, TimeUnit.HOURS // Ejecutar cada hora
        )
            .setInputData(inputData)
            .setInitialDelay(15, TimeUnit.MINUTES) // Esperar 15 minutos antes de la primera ejecución
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            ReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            reminderRequest
        )
    }

    /**
     * Programa una sincronización inmediata del menú
     */
    fun syncMenuNow(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<MenuSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueue(syncRequest)
    }

    /**
     * Cancela todas las tareas programadas
     */
    fun cancelAllTasks(context: Context) {
        WorkManager.getInstance(context).apply {
            cancelUniqueWork(MenuSyncWorker.WORK_NAME)
            cancelUniqueWork(ReminderWorker.WORK_NAME)
        }
    }

    /**
     * Cancela solo la sincronización del menú
     */
    fun cancelMenuSync(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(MenuSyncWorker.WORK_NAME)
    }

    /**
     * Cancela solo los recordatorios
     */
    fun cancelReminders(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(ReminderWorker.WORK_NAME)
    }

    /**
     * Obtiene el estado de las tareas programadas
     */
    fun getTasksInfo(context: Context): String {
        val workManager = WorkManager.getInstance(context)

        // Obtener info de Menu Sync
        val menuSyncInfo = workManager.getWorkInfosForUniqueWork(MenuSyncWorker.WORK_NAME)
        val reminderInfo = workManager.getWorkInfosForUniqueWork(ReminderWorker.WORK_NAME)

        return try {
            val menuState = menuSyncInfo.get().firstOrNull()?.state?.name ?: "No programado"
            val reminderState = reminderInfo.get().firstOrNull()?.state?.name ?: "No programado"

            """
            Sincronización de menú: $menuState
            Recordatorios: $reminderState
            """.trimIndent()
        } catch (e: Exception) {
            "Error al obtener información de tareas"
        }
    }
}
