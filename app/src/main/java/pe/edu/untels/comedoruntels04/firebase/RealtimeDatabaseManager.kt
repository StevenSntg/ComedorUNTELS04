package pe.edu.untels.comedoruntels04.firebase

import com.google.firebase.database.*
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

/**
 * Gestor profesional de Firebase Realtime Database
 * Maneja sincronización de datos en tiempo real para:
 * - Cupos disponibles
 * - Mensajes/notificaciones
 * - Estado de reservaciones
 * - Actualizaciones en vivo
 */
class RealtimeDatabaseManager {

    private val database: FirebaseDatabase = Firebase.database
    private val databaseRef: DatabaseReference = database.reference

    /**
     * GESTIÓN DE CUPOS EN TIEMPO REAL
     */

    /**
     * Referencia a los cupos disponibles
     */
    private val slotsRef: DatabaseReference
        get() = databaseRef.child("available_slots")

    /**
     * Actualiza los cupos disponibles para una fecha y tipo de comida
     * @param date Fecha en formato YYYY-MM-DD
     * @param mealType Tipo de comida (breakfast, lunch, dinner)
     * @param availableSlots Número de cupos disponibles
     */
    suspend fun updateAvailableSlots(
        date: String,
        mealType: String,
        availableSlots: Int
    ): Result<Unit> {
        return try {
            val slotData = mapOf(
                "date" to date,
                "mealType" to mealType,
                "availableSlots" to availableSlots,
                "lastUpdate" to ServerValue.TIMESTAMP
            )

            slotsRef.child(date).child(mealType).setValue(slotData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene los cupos disponibles para una fecha y tipo de comida
     */
    suspend fun getAvailableSlots(date: String, mealType: String): Result<Int> {
        return try {
            val snapshot = slotsRef.child(date).child(mealType)
                .child("availableSlots")
                .get()
                .await()

            val slots = snapshot.getValue(Int::class.java) ?: 0
            Result.success(slots)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observa cambios en los cupos disponibles en tiempo real
     * @param date Fecha en formato YYYY-MM-DD
     * @param mealType Tipo de comida
     * @return Flow que emite el número de cupos disponibles cuando cambia
     */
    fun observeAvailableSlots(date: String, mealType: String): Flow<Int> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val slots = snapshot.child("availableSlots").getValue(Int::class.java) ?: 0
                trySend(slots)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        val ref = slotsRef.child(date).child(mealType)
        ref.addValueEventListener(listener)

        awaitClose { ref.removeEventListener(listener) }
    }

    /**
     * Decrementa los cupos disponibles (cuando se hace una reserva)
     */
    suspend fun decrementSlots(date: String, mealType: String): Result<Unit> {
        return try {
            val ref = slotsRef.child(date).child(mealType).child("availableSlots")
            ref.runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    val currentSlots = currentData.getValue(Int::class.java) ?: 0
                    if (currentSlots > 0) {
                        currentData.value = currentSlots - 1
                    }
                    return Transaction.success(currentData)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) {
                    // Transaction completed
                }
            }).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Incrementa los cupos disponibles (cuando se cancela una reserva)
     */
    suspend fun incrementSlots(date: String, mealType: String): Result<Unit> {
        return try {
            val ref = slotsRef.child(date).child(mealType).child("availableSlots")
            ref.runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    val currentSlots = currentData.getValue(Int::class.java) ?: 0
                    currentData.value = currentSlots + 1
                    return Transaction.success(currentData)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) {
                    // Transaction completed
                }
            }).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * GESTIÓN DE MENSAJES/NOTIFICACIONES EN TIEMPO REAL
     */

    private val messagesRef: DatabaseReference
        get() = databaseRef.child("messages")

    /**
     * Modelo de mensaje
     */
    data class RealtimeMessage(
        val id: String = "",
        val title: String = "",
        val message: String = "",
        val timestamp: Long = 0,
        val priority: String = "normal", // low, normal, high
        val type: String = "info", // info, warning, success, error
        val targetUsers: List<String> = emptyList() // Si está vacío, es para todos
    )

    /**
     * Envía un mensaje/notificación en tiempo real
     */
    suspend fun sendRealtimeMessage(
        title: String,
        message: String,
        priority: String = "normal",
        type: String = "info",
        targetUsers: List<String> = emptyList()
    ): Result<String> {
        return try {
            val messageId = messagesRef.push().key ?: return Result.failure(
                Exception("No se pudo generar ID de mensaje")
            )

            val messageData = RealtimeMessage(
                id = messageId,
                title = title,
                message = message,
                timestamp = System.currentTimeMillis(),
                priority = priority,
                type = type,
                targetUsers = targetUsers
            )

            messagesRef.child(messageId).setValue(messageData).await()
            Result.success(messageId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observa nuevos mensajes en tiempo real
     */
    fun observeRealtimeMessages(): Flow<RealtimeMessage> = callbackFlow {
        val listener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                snapshot.getValue(RealtimeMessage::class.java)?.let { message ->
                    trySend(message)
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                snapshot.getValue(RealtimeMessage::class.java)?.let { message ->
                    trySend(message)
                }
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        messagesRef.orderByChild("timestamp")
            .limitToLast(50)
            .addChildEventListener(listener)

        awaitClose { messagesRef.removeEventListener(listener) }
    }

    /**
     * Obtiene los últimos mensajes
     */
    suspend fun getRecentMessages(limit: Int = 20): Result<List<RealtimeMessage>> {
        return try {
            val snapshot = messagesRef.orderByChild("timestamp")
                .limitToLast(limit)
                .get()
                .await()

            val messages = snapshot.children.mapNotNull {
                it.getValue(RealtimeMessage::class.java)
            }.sortedByDescending { it.timestamp }

            Result.success(messages)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * GESTIÓN DE ESTADO DE RESERVACIONES EN TIEMPO REAL
     */

    private val reservationStatusRef: DatabaseReference
        get() = databaseRef.child("reservation_status")

    /**
     * Modelo de estado de reservación
     */
    data class ReservationStatus(
        val reservationId: String = "",
        val studentCode: String = "",
        val status: String = "pending", // pending, confirmed, ready, completed, cancelled
        val queuePosition: Int = 0,
        val estimatedTime: String = "",
        val lastUpdate: Long = 0
    )

    /**
     * Actualiza el estado de una reservación
     */
    suspend fun updateReservationStatus(
        reservationId: String,
        status: String,
        queuePosition: Int = 0,
        estimatedTime: String = ""
    ): Result<Unit> {
        return try {
            val statusData = mapOf(
                "status" to status,
                "queuePosition" to queuePosition,
                "estimatedTime" to estimatedTime,
                "lastUpdate" to ServerValue.TIMESTAMP
            )

            reservationStatusRef.child(reservationId).updateChildren(statusData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observa el estado de una reservación en tiempo real
     */
    fun observeReservationStatus(reservationId: String): Flow<ReservationStatus> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.getValue(ReservationStatus::class.java)?.let { status ->
                    trySend(status)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        val ref = reservationStatusRef.child(reservationId)
        ref.addValueEventListener(listener)

        awaitClose { ref.removeEventListener(listener) }
    }

    /**
     * GESTIÓN DE PRESENCIA EN LÍNEA
     */

    private val presenceRef: DatabaseReference
        get() = databaseRef.child("presence")

    /**
     * Marca un usuario como en línea
     */
    suspend fun setUserOnline(userId: String): Result<Unit> {
        return try {
            val presenceData = mapOf(
                "online" to true,
                "lastSeen" to ServerValue.TIMESTAMP
            )

            val userPresenceRef = presenceRef.child(userId)

            // Configurar para que se marque como offline cuando se desconecte
            userPresenceRef.onDisconnect().updateChildren(
                mapOf(
                    "online" to false,
                    "lastSeen" to ServerValue.TIMESTAMP
                )
            ).await()

            // Marcar como online
            userPresenceRef.updateChildren(presenceData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observa si un usuario está en línea
     */
    fun observeUserPresence(userId: String): Flow<Boolean> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isOnline = snapshot.child("online").getValue(Boolean::class.java) ?: false
                trySend(isOnline)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        val ref = presenceRef.child(userId)
        ref.addValueEventListener(listener)

        awaitClose { ref.removeEventListener(listener) }
    }

    /**
     * UTILIDADES
     */

    /**
     * Obtiene la hora del servidor de Firebase
     */
    suspend fun getServerTime(): Result<Long> {
        return try {
            val timeRef = databaseRef.child(".info/serverTimeOffset")
            val snapshot = timeRef.get().await()
            val offset = snapshot.getValue(Long::class.java) ?: 0
            val serverTime = System.currentTimeMillis() + offset
            Result.success(serverTime)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Limpia mensajes antiguos (más de 7 días)
     */
    suspend fun cleanOldMessages(): Result<Unit> {
        return try {
            val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
            val oldMessagesQuery = messagesRef.orderByChild("timestamp")
                .endAt(sevenDaysAgo.toDouble())

            val snapshot = oldMessagesQuery.get().await()
            snapshot.children.forEach { it.ref.removeValue() }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Habilita persistencia offline
     */
    fun enablePersistence() {
        try {
            database.setPersistenceEnabled(true)
        } catch (e: Exception) {
            // Ya está habilitado o error
        }
    }

    /**
     * Obtiene todas las actualizaciones de cupos del día
     */
    fun observeTodaySlots(): Flow<Map<String, Map<String, Int>>> = callbackFlow {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val slotsMap = mutableMapOf<String, Map<String, Int>>()

                snapshot.child(today).children.forEach { mealTypeSnapshot ->
                    val mealType = mealTypeSnapshot.key ?: return@forEach
                    val availableSlots = mealTypeSnapshot.child("availableSlots")
                        .getValue(Int::class.java) ?: 0

                    slotsMap[mealType] = mapOf("availableSlots" to availableSlots)
                }

                trySend(slotsMap)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        slotsRef.addValueEventListener(listener)
        awaitClose { slotsRef.removeEventListener(listener) }
    }

    companion object {
        // Tipos de comida
        const val MEAL_TYPE_BREAKFAST = "breakfast"
        const val MEAL_TYPE_LUNCH = "lunch"
        const val MEAL_TYPE_DINNER = "dinner"

        // Estados de reservación
        const val STATUS_PENDING = "pending"
        const val STATUS_CONFIRMED = "confirmed"
        const val STATUS_READY = "ready"
        const val STATUS_COMPLETED = "completed"
        const val STATUS_CANCELLED = "cancelled"

        // Prioridades de mensaje
        const val PRIORITY_LOW = "low"
        const val PRIORITY_NORMAL = "normal"
        const val PRIORITY_HIGH = "high"

        // Tipos de mensaje
        const val TYPE_INFO = "info"
        const val TYPE_WARNING = "warning"
        const val TYPE_SUCCESS = "success"
        const val TYPE_ERROR = "error"
    }
}
