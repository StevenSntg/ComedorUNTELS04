package pe.edu.untels.comedoruntels04

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.databinding.ActivityRealtimeDemoBinding
import pe.edu.untels.comedoruntels04.firebase.CloudStorageManager
import pe.edu.untels.comedoruntels04.firebase.RealtimeDatabaseManager
import pe.edu.untels.comedoruntels04.utils.FeedbackManager
import java.text.SimpleDateFormat
import java.util.*

/**
 * Activity de demostración de Firebase Realtime Database y Cloud Storage
 * Muestra funcionalidades en tiempo real:
 * - Sincronización de cupos disponibles
 * - Mensajes/notificaciones en vivo
 * - Subida de imágenes con progreso
 * - Estado de reservaciones
 */
class RealtimeDemoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRealtimeDemoBinding
    private lateinit var realtimeDb: RealtimeDatabaseManager
    private lateinit var cloudStorage: CloudStorageManager
    private lateinit var feedbackManager: FeedbackManager

    private var selectedImageUri: Uri? = null

    // Launcher para seleccionar imagen
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.tvImageSelected.text = "Imagen seleccionada: ${it.lastPathSegment}"
            binding.btnUploadImage.isEnabled = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRealtimeDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar managers
        realtimeDb = RealtimeDatabaseManager()
        cloudStorage = CloudStorageManager()
        feedbackManager = FeedbackManager(this)

        // Habilitar persistencia offline
        realtimeDb.enablePersistence()

        setupToolbar()
        setupListeners()
        observeRealtimeData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Demo Tiempo Real"
        }
        binding.toolbar.setNavigationOnClick { finish() }
    }

    private fun setupListeners() {
        // Sección de Cupos
        binding.btnUpdateSlots.setOnClickListener {
            updateSlots()
        }

        binding.btnDecrementSlots.setOnClickListener {
            decrementSlots()
        }

        binding.btnIncrementSlots.setOnClickListener {
            incrementSlots()
        }

        // Sección de Mensajes
        binding.btnSendMessage.setOnClickListener {
            sendMessage()
        }

        binding.btnLoadMessages.setOnClickListener {
            loadRecentMessages()
        }

        // Sección de Storage
        binding.btnSelectImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnUploadImage.setOnClickListener {
            uploadImage()
        }

        // Sección de Estado de Reservación
        binding.btnUpdateReservationStatus.setOnClickListener {
            updateReservationStatus()
        }

        // Botón de limpiar consola
        binding.btnClearConsole.setOnClickListener {
            binding.tvConsoleOutput.text = ""
            logToConsole("Consola limpiada")
        }
    }

    private fun observeRealtimeData() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // Observar cupos de almuerzo en tiempo real
        lifecycleScope.launch {
            realtimeDb.observeAvailableSlots(today, RealtimeDatabaseManager.MEAL_TYPE_LUNCH)
                .catch { e ->
                    logToConsole("Error observando cupos: ${e.message}")
                }
                .collect { slots ->
                    binding.tvCurrentSlots.text = "Cupos disponibles (Almuerzo): $slots"
                    logToConsole("📊 Cupos actualizados: $slots")
                }
        }

        // Observar mensajes en tiempo real
        lifecycleScope.launch {
            realtimeDb.observeRealtimeMessages()
                .catch { e ->
                    logToConsole("Error observando mensajes: ${e.message}")
                }
                .collect { message ->
                    val emoji = when (message.type) {
                        RealtimeDatabaseManager.TYPE_INFO -> "ℹ️"
                        RealtimeDatabaseManager.TYPE_SUCCESS -> "✅"
                        RealtimeDatabaseManager.TYPE_WARNING -> "⚠️"
                        RealtimeDatabaseManager.TYPE_ERROR -> "❌"
                        else -> "📨"
                    }
                    logToConsole("$emoji Mensaje: ${message.title} - ${message.message}")

                    // Mostrar notificación
                    feedbackManager.showSuccess(message.title)
                }
        }

        // Observar todos los cupos del día
        lifecycleScope.launch {
            realtimeDb.observeTodaySlots()
                .catch { e ->
                    logToConsole("Error observando cupos del día: ${e.message}")
                }
                .collect { slotsMap ->
                    val slotsInfo = buildString {
                        append("📅 Cupos de hoy:\n")
                        slotsMap.forEach { (mealType, data) ->
                            append("  • $mealType: ${data["availableSlots"]} cupos\n")
                        }
                    }
                    binding.tvTodaySlots.text = slotsInfo
                }
        }
    }

    /**
     * FUNCIONES DE CUPOS
     */

    private fun updateSlots() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val slots = binding.etSlots.text.toString().toIntOrNull() ?: 0

        if (slots < 0) {
            Toast.makeText(this, "Ingrese un número válido", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val result = realtimeDb.updateAvailableSlots(
                date = today,
                mealType = RealtimeDatabaseManager.MEAL_TYPE_LUNCH,
                availableSlots = slots
            )

            result.onSuccess {
                logToConsole("✅ Cupos actualizados a: $slots")
                feedbackManager.showSuccess("Cupos actualizados")
                binding.etSlots.text?.clear()
            }.onFailure { e ->
                logToConsole("❌ Error actualizando cupos: ${e.message}")
                feedbackManager.showError("Error actualizando cupos")
            }
        }
    }

    private fun decrementSlots() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        lifecycleScope.launch {
            val result = realtimeDb.decrementSlots(
                date = today,
                mealType = RealtimeDatabaseManager.MEAL_TYPE_LUNCH
            )

            result.onSuccess {
                logToConsole("➖ Cupo decrementado (reserva realizada)")
                feedbackManager.vibrate(100)
            }.onFailure { e ->
                logToConsole("❌ Error decrementando: ${e.message}")
            }
        }
    }

    private fun incrementSlots() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        lifecycleScope.launch {
            val result = realtimeDb.incrementSlots(
                date = today,
                mealType = RealtimeDatabaseManager.MEAL_TYPE_LUNCH
            )

            result.onSuccess {
                logToConsole("➕ Cupo incrementado (reserva cancelada)")
                feedbackManager.vibrate(100)
            }.onFailure { e ->
                logToConsole("❌ Error incrementando: ${e.message}")
            }
        }
    }

    /**
     * FUNCIONES DE MENSAJES
     */

    private fun sendMessage() {
        val title = binding.etMessageTitle.text.toString()
        val message = binding.etMessageContent.text.toString()
        val priority = when (binding.spinnerPriority.selectedItemPosition) {
            0 -> RealtimeDatabaseManager.PRIORITY_LOW
            1 -> RealtimeDatabaseManager.PRIORITY_NORMAL
            2 -> RealtimeDatabaseManager.PRIORITY_HIGH
            else -> RealtimeDatabaseManager.PRIORITY_NORMAL
        }
        val type = when (binding.spinnerMessageType.selectedItemPosition) {
            0 -> RealtimeDatabaseManager.TYPE_INFO
            1 -> RealtimeDatabaseManager.TYPE_SUCCESS
            2 -> RealtimeDatabaseManager.TYPE_WARNING
            3 -> RealtimeDatabaseManager.TYPE_ERROR
            else -> RealtimeDatabaseManager.TYPE_INFO
        }

        if (title.isBlank() || message.isBlank()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val result = realtimeDb.sendRealtimeMessage(
                title = title,
                message = message,
                priority = priority,
                type = type
            )

            result.onSuccess { messageId ->
                logToConsole("📨 Mensaje enviado (ID: $messageId)")
                feedbackManager.showSuccess("Mensaje enviado")
                binding.etMessageTitle.text?.clear()
                binding.etMessageContent.text?.clear()
            }.onFailure { e ->
                logToConsole("❌ Error enviando mensaje: ${e.message}")
                feedbackManager.showError("Error enviando mensaje")
            }
        }
    }

    private fun loadRecentMessages() {
        lifecycleScope.launch {
            val result = realtimeDb.getRecentMessages(10)

            result.onSuccess { messages ->
                logToConsole("📬 Cargados ${messages.size} mensajes recientes:")
                messages.forEach { msg ->
                    logToConsole("  • ${msg.title}: ${msg.message}")
                }
            }.onFailure { e ->
                logToConsole("❌ Error cargando mensajes: ${e.message}")
            }
        }
    }

    /**
     * FUNCIONES DE STORAGE
     */

    private fun uploadImage() {
        val uri = selectedImageUri
        if (uri == null) {
            Toast.makeText(this, "Seleccione una imagen primero", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            cloudStorage.uploadImageWithRealtimeProgress("demo_images", uri)
                .catch { e ->
                    logToConsole("❌ Error subiendo imagen: ${e.message}")
                    binding.progressUpload.progress = 0
                }
                .collect { progress ->
                    if (!progress.isComplete) {
                        // Actualizar barra de progreso
                        binding.progressUpload.progress = progress.progress
                        binding.tvUploadProgress.text = "Subiendo: ${progress.progress}%"

                        val mbTransferred = progress.bytesTransferred / (1024.0 * 1024.0)
                        val mbTotal = progress.totalBytes / (1024.0 * 1024.0)
                        logToConsole("📤 Progreso: ${progress.progress}% (%.2f MB / %.2f MB)".format(mbTransferred, mbTotal))
                    } else {
                        if (progress.error == null) {
                            // Subida completada
                            binding.progressUpload.progress = 100
                            binding.tvUploadProgress.text = "✅ Imagen subida!"
                            logToConsole("✅ Imagen subida exitosamente")
                            logToConsole("🔗 URL: ${progress.downloadUrl}")

                            feedbackManager.showSuccess("Imagen subida")
                            feedbackManager.playSound(R.raw.success)

                            // Resetear selección
                            selectedImageUri = null
                            binding.tvImageSelected.text = "No hay imagen seleccionada"
                            binding.btnUploadImage.isEnabled = false

                            // Resetear barra de progreso después de 2 segundos
                            binding.progressUpload.postDelayed({
                                binding.progressUpload.progress = 0
                                binding.tvUploadProgress.text = "0%"
                            }, 2000)
                        } else {
                            // Error en la subida
                            binding.tvUploadProgress.text = "❌ Error en subida"
                            logToConsole("❌ Error: ${progress.error?.message}")
                        }
                    }
                }
        }
    }

    /**
     * FUNCIONES DE ESTADO DE RESERVACIÓN
     */

    private fun updateReservationStatus() {
        val reservationId = binding.etReservationId.text.toString()
        val status = when (binding.spinnerReservationStatus.selectedItemPosition) {
            0 -> RealtimeDatabaseManager.STATUS_PENDING
            1 -> RealtimeDatabaseManager.STATUS_CONFIRMED
            2 -> RealtimeDatabaseManager.STATUS_READY
            3 -> RealtimeDatabaseManager.STATUS_COMPLETED
            4 -> RealtimeDatabaseManager.STATUS_CANCELLED
            else -> RealtimeDatabaseManager.STATUS_PENDING
        }

        if (reservationId.isBlank()) {
            Toast.makeText(this, "Ingrese un ID de reservación", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val result = realtimeDb.updateReservationStatus(
                reservationId = reservationId,
                status = status,
                queuePosition = (1..20).random(),
                estimatedTime = "${(5..30).random()} minutos"
            )

            result.onSuccess {
                logToConsole("🔄 Estado de reservación actualizado: $status")
                feedbackManager.showSuccess("Estado actualizado")

                // Observar cambios en esta reservación
                observeReservationStatus(reservationId)
            }.onFailure { e ->
                logToConsole("❌ Error actualizando estado: ${e.message}")
                feedbackManager.showError("Error actualizando estado")
            }
        }
    }

    private fun observeReservationStatus(reservationId: String) {
        lifecycleScope.launch {
            realtimeDb.observeReservationStatus(reservationId)
                .catch { e ->
                    logToConsole("Error observando reservación: ${e.message}")
                }
                .collect { status ->
                    val statusText = """
                        📋 Estado de Reservación #$reservationId:
                        • Estado: ${status.status}
                        • Posición en cola: ${status.queuePosition}
                        • Tiempo estimado: ${status.estimatedTime}
                    """.trimIndent()

                    binding.tvReservationStatus.text = statusText
                    logToConsole("🔔 Actualización de reservación #$reservationId")
                }
        }
    }

    /**
     * UTILIDADES
     */

    private fun logToConsole(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val currentText = binding.tvConsoleOutput.text.toString()
        val newText = "[$timestamp] $message\n$currentText"

        runOnUiThread {
            binding.tvConsoleOutput.text = newText
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        feedbackManager.release()
    }
}
