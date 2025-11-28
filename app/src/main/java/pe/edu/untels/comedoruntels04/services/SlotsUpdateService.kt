package pe.edu.untels.comedoruntels04.services

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.*
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.repository.ComedorRepository

/**
 * Servicio para actualizar cupos disponibles en tiempo real
 * SEMANA 10: Servicios background, aplicativos en segundo plano, Hilos
 *
 * Este servicio se ejecuta en segundo plano y actualiza periódicamente
 * los cupos disponibles mientras el usuario está en la app
 */
class SlotsUpdateService : Service() {

    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var updateJob: Job? = null
    private var isRunning = false

    private lateinit var repository: ComedorRepository
    private var updateCallback: ((String) -> Unit)? = null

    companion object {
        private const val UPDATE_INTERVAL = 30_000L // 30 segundos
        const val ACTION_START_UPDATES = "pe.edu.untels.comedoruntels04.START_UPDATES"
        const val ACTION_STOP_UPDATES = "pe.edu.untels.comedoruntels04.STOP_UPDATES"
    }

    inner class LocalBinder : Binder() {
        fun getService(): SlotsUpdateService = this@SlotsUpdateService
    }

    override fun onCreate() {
        super.onCreate()
        val database = ComedorDatabase.getDatabase(applicationContext)
        repository = ComedorRepository(
            database.studentDao(),
            database.menuDao(),
            database.reservationDao()
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_UPDATES -> startUpdates()
            ACTION_STOP_UPDATES -> stopUpdates()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    /**
     * Inicia las actualizaciones periódicas
     */
    fun startUpdates() {
        if (isRunning) return

        isRunning = true
        updateJob = serviceScope.launch {
            while (isActive) {
                try {
                    updateSlots()
                    delay(UPDATE_INTERVAL)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * Detiene las actualizaciones
     */
    fun stopUpdates() {
        isRunning = false
        updateJob?.cancel()
        updateJob = null
    }

    /**
     * Actualiza los cupos disponibles
     */
    private suspend fun updateSlots() {
        withContext(Dispatchers.IO) {
            try {
                // Aquí normalmente harías una llamada a una API
                // para obtener los cupos actualizados en tiempo real

                // Simulación de actualización
                val timestamp = System.currentTimeMillis()
                val message = "Cupos actualizados: ${java.util.Date(timestamp)}"

                // Notificar al callback si existe
                withContext(Dispatchers.Main) {
                    updateCallback?.invoke(message)
                }

                println("SlotsUpdateService: $message")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Establece un callback para recibir actualizaciones
     */
    fun setUpdateCallback(callback: (String) -> Unit) {
        this.updateCallback = callback
    }

    /**
     * Remueve el callback
     */
    fun removeUpdateCallback() {
        this.updateCallback = null
    }

    /**
     * Verifica si el servicio está ejecutando actualizaciones
     */
    fun isUpdating(): Boolean = isRunning

    override fun onDestroy() {
        super.onDestroy()
        stopUpdates()
        serviceScope.cancel()
    }
}
