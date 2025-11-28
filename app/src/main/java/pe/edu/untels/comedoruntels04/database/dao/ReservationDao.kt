package pe.edu.untels.comedoruntels04.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import pe.edu.untels.comedoruntels04.database.entities.ReservationEntity

@Dao
interface ReservationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reservation: ReservationEntity): Long

    @Update
    suspend fun update(reservation: ReservationEntity)

    @Delete
    suspend fun delete(reservation: ReservationEntity)

    @Query("SELECT * FROM reservations WHERE id = :id LIMIT 1")
    suspend fun getReservationById(id: Int): ReservationEntity?

    @Query("SELECT * FROM reservations WHERE studentCode = :studentCode AND status = 'confirmed' ORDER BY date ASC")
    fun getActiveReservations(studentCode: String): LiveData<List<ReservationEntity>>

    @Query("SELECT * FROM reservations WHERE studentCode = :studentCode AND status IN ('completed', 'cancelled') ORDER BY date DESC LIMIT 20")
    fun getReservationHistory(studentCode: String): LiveData<List<ReservationEntity>>

    @Query("SELECT * FROM reservations WHERE studentCode = :studentCode ORDER BY createdAt DESC")
    fun getAllReservations(studentCode: String): LiveData<List<ReservationEntity>>

    @Query("SELECT COUNT(*) FROM reservations WHERE date = :date AND mealType = :mealType AND status = 'confirmed'")
    suspend fun getReservationCountForMeal(date: String, mealType: String): Int

    @Query("SELECT * FROM reservations WHERE studentCode = :studentCode AND date = :date AND mealType = :mealType AND status = 'confirmed' LIMIT 1")
    suspend fun getExistingReservation(studentCode: String, date: String, mealType: String): ReservationEntity?

    @Query("UPDATE reservations SET status = 'cancelled', updatedAt = :timestamp WHERE id = :id")
    suspend fun cancelReservation(id: Int, timestamp: Long)

    @Query("UPDATE reservations SET status = 'completed', updatedAt = :timestamp WHERE date < :currentDate AND status = 'confirmed'")
    suspend fun markPastReservationsAsCompleted(currentDate: String, timestamp: Long)

    @Query("SELECT COUNT(*) FROM reservations WHERE studentCode = :studentCode AND status != 'cancelled'")
    suspend fun getTotalReservations(studentCode: String): Int

    @Query("DELETE FROM reservations WHERE studentCode = :studentCode")
    suspend fun deleteAllForStudent(studentCode: String)
}
