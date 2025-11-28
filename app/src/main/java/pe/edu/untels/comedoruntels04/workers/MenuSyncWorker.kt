package pe.edu.untels.comedoruntels04.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Worker para sincronizar el menú diario en segundo plano
 * SEMANA 10: Servicios background, aplicativos en segundo plano, Hilos
 */
class MenuSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Inicializar database y repository
            val database = ComedorDatabase.getDatabase(applicationContext)
            val repository = ComedorRepository(
                database.studentDao(),
                database.menuDao(),
                database.reservationDao()
            )

            // Aquí normalmente harías una llamada a una API para obtener el menú actualizado
            // Por ahora, simularemos actualización del menú local
            updateLocalMenu(repository)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            // Reintentar si falla
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    private suspend fun updateLocalMenu(repository: ComedorRepository) {
        // Simular actualización del menú
        // En una app real, aquí harías:
        // 1. Llamada a API para obtener menú actualizado
        // 2. Actualizar la base de datos local
        // 3. Enviar notificación si hay cambios importantes

        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = dateFormat.format(calendar.time)

        // Log de sincronización
        println("MenuSyncWorker: Sincronizando menú para fecha $currentDate")
    }

    companion object {
        const val WORK_NAME = "menu_sync_work"
    }
}
