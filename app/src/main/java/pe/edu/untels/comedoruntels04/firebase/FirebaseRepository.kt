package pe.edu.untels.comedoruntels04.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import pe.edu.untels.comedoruntels04.database.entities.MenuEntity
import pe.edu.untels.comedoruntels04.database.entities.ReservationEntity
import pe.edu.untels.comedoruntels04.database.entities.StudentEntity

/**
 * Repositorio profesional para gestionar datos en Firebase Firestore
 * Proporciona sincronización de datos entre la base de datos local y la nube
 */
class FirebaseRepository {

    private val db: FirebaseFirestore = Firebase.firestore

    // Referencias a colecciones
    private val studentsCollection = db.collection("students")
    private val menusCollection = db.collection("menus")
    private val reservationsCollection = db.collection("reservations")

    /**
     * GESTIÓN DE ESTUDIANTES
     */

    /**
     * Guarda o actualiza un estudiante en Firestore
     */
    suspend fun saveStudent(student: StudentEntity): Result<Unit> {
        return try {
            studentsCollection
                .document(student.studentCode)
                .set(student)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene un estudiante por su código
     */
    suspend fun getStudent(studentCode: String): Result<StudentEntity?> {
        return try {
            val document = studentsCollection
                .document(studentCode)
                .get()
                .await()

            val student = document.toObject(StudentEntity::class.java)
            Result.success(student)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene un estudiante por su email
     */
    suspend fun getStudentByEmail(email: String): Result<StudentEntity?> {
        return try {
            val querySnapshot = studentsCollection
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .await()

            val student = querySnapshot.documents.firstOrNull()?.toObject(StudentEntity::class.java)
            Result.success(student)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza los datos de un estudiante
     */
    suspend fun updateStudent(studentCode: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            studentsCollection
                .document(studentCode)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * GESTIÓN DE MENÚS
     */

    /**
     * Guarda o actualiza un menú en Firestore
     */
    suspend fun saveMenu(menu: MenuEntity): Result<Unit> {
        return try {
            menusCollection
                .document(menu.date)
                .set(menu)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene todos los menús
     */
    suspend fun getAllMenus(): Result<List<MenuEntity>> {
        return try {
            val querySnapshot = menusCollection
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .await()

            val menus = querySnapshot.documents.mapNotNull {
                it.toObject(MenuEntity::class.java)
            }
            Result.success(menus)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene menús por fecha
     */
    suspend fun getMenusByDate(date: String): Result<List<MenuEntity>> {
        return try {
            val querySnapshot = menusCollection
                .whereEqualTo("date", date)
                .get()
                .await()

            val menus = querySnapshot.documents.mapNotNull {
                it.toObject(MenuEntity::class.java)
            }
            Result.success(menus)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observa cambios en los menús en tiempo real
     */
    fun observeMenus(): Flow<List<MenuEntity>> = callbackFlow {
        val listener = menusCollection
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val menus = snapshot?.documents?.mapNotNull {
                    it.toObject(MenuEntity::class.java)
                } ?: emptyList()

                trySend(menus)
            }

        awaitClose { listener.remove() }
    }

    /**
     * GESTIÓN DE RESERVACIONES
     */

    /**
     * Guarda o actualiza una reservación en Firestore
     */
    suspend fun saveReservation(reservation: ReservationEntity): Result<Unit> {
        return try {
            reservationsCollection
                .document(reservation.id.toString())
                .set(reservation)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene todas las reservaciones de un estudiante
     */
    suspend fun getReservationsByStudent(studentCode: String): Result<List<ReservationEntity>> {
        return try {
            val querySnapshot = reservationsCollection
                .whereEqualTo("studentCode", studentCode)
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .await()

            val reservations = querySnapshot.documents.mapNotNull {
                it.toObject(ReservationEntity::class.java)
            }
            Result.success(reservations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene reservaciones por fecha
     */
    suspend fun getReservationsByDate(date: String): Result<List<ReservationEntity>> {
        return try {
            val querySnapshot = reservationsCollection
                .whereEqualTo("date", date)
                .get()
                .await()

            val reservations = querySnapshot.documents.mapNotNull {
                it.toObject(ReservationEntity::class.java)
            }
            Result.success(reservations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observa cambios en las reservaciones de un estudiante en tiempo real
     */
    fun observeStudentReservations(studentCode: String): Flow<List<ReservationEntity>> = callbackFlow {
        val listener = reservationsCollection
            .whereEqualTo("studentCode", studentCode)
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val reservations = snapshot?.documents?.mapNotNull {
                    it.toObject(ReservationEntity::class.java)
                } ?: emptyList()

                trySend(reservations)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Cancela una reservación
     */
    suspend fun cancelReservation(reservationId: Int): Result<Unit> {
        return try {
            reservationsCollection
                .document(reservationId.toString())
                .update("status", "cancelled")
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Elimina una reservación
     */
    suspend fun deleteReservation(reservationId: Int): Result<Unit> {
        return try {
            reservationsCollection
                .document(reservationId.toString())
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * SINCRONIZACIÓN DE DATOS
     */

    /**
     * Sincroniza estudiantes desde local a Firestore
     */
    suspend fun syncStudentsToFirestore(students: List<StudentEntity>): Result<Unit> {
        return try {
            val batch = db.batch()
            students.forEach { student ->
                val docRef = studentsCollection.document(student.studentCode)
                batch.set(docRef, student)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sincroniza menús desde local a Firestore
     */
    suspend fun syncMenusToFirestore(menus: List<MenuEntity>): Result<Unit> {
        return try {
            val batch = db.batch()
            menus.forEach { menu ->
                val docRef = menusCollection.document(menu.date)
                batch.set(docRef, menu)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sincroniza reservaciones desde local a Firestore
     */
    suspend fun syncReservationsToFirestore(reservations: List<ReservationEntity>): Result<Unit> {
        return try {
            val batch = db.batch()
            reservations.forEach { reservation ->
                val docRef = reservationsCollection.document(reservation.id.toString())
                batch.set(docRef, reservation)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * ESTADÍSTICAS Y ANALÍTICAS
     */

    /**
     * Obtiene el conteo de reservaciones por tipo de comida
     */
    suspend fun getReservationsCountByMealType(mealType: String): Result<Int> {
        return try {
            val querySnapshot = reservationsCollection
                .whereEqualTo("mealType", mealType)
                .get()
                .await()

            Result.success(querySnapshot.size())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene las reservaciones más recientes
     */
    suspend fun getRecentReservations(limit: Long = 10): Result<List<ReservationEntity>> {
        return try {
            val querySnapshot = reservationsCollection
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .await()

            val reservations = querySnapshot.documents.mapNotNull {
                it.toObject(ReservationEntity::class.java)
            }
            Result.success(reservations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
