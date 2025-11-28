package pe.edu.untels.comedoruntels04.repository

import androidx.lifecycle.LiveData
import pe.edu.untels.comedoruntels04.database.dao.MenuDao
import pe.edu.untels.comedoruntels04.database.dao.ReservationDao
import pe.edu.untels.comedoruntels04.database.dao.StudentDao
import pe.edu.untels.comedoruntels04.database.entities.MenuEntity
import pe.edu.untels.comedoruntels04.database.entities.ReservationEntity
import pe.edu.untels.comedoruntels04.database.entities.StudentEntity

class ComedorRepository(
    private val studentDao: StudentDao,
    private val menuDao: MenuDao,
    private val reservationDao: ReservationDao
) {

    // ==================== STUDENT OPERATIONS ====================

    suspend fun login(studentCode: String, password: String): StudentEntity? {
        return studentDao.login(studentCode, password)
    }

    suspend fun registerStudent(student: StudentEntity) {
        studentDao.insert(student)
    }

    suspend fun getStudent(studentCode: String): StudentEntity? {
        return studentDao.getStudentByCode(studentCode)
    }

    fun getStudentLive(studentCode: String): LiveData<StudentEntity?> {
        return studentDao.getStudentByCodeLive(studentCode)
    }

    suspend fun updateStudent(student: StudentEntity) {
        studentDao.update(student)
    }

    suspend fun updateProfilePhoto(studentCode: String, photoUrl: String) {
        studentDao.updateProfilePhoto(studentCode, photoUrl)
    }

    suspend fun getTotalReservations(studentCode: String): Int {
        return reservationDao.getTotalReservations(studentCode)
    }

    // ==================== MENU OPERATIONS ====================

    suspend fun insertMenu(menu: MenuEntity) {
        menuDao.insert(menu)
    }

    suspend fun insertMenus(menus: List<MenuEntity>) {
        menuDao.insertAll(menus)
    }

    suspend fun getMenuByDate(date: String): MenuEntity? {
        return menuDao.getMenuByDate(date)
    }

    fun getMenuByDateLive(date: String): LiveData<MenuEntity?> {
        return menuDao.getMenuByDateLive(date)
    }

    suspend fun getMenusByWeek(weekNumber: Int): List<MenuEntity> {
        return menuDao.getMenusByWeek(weekNumber)
    }

    fun getMenusByWeekLive(weekNumber: Int): LiveData<List<MenuEntity>> {
        return menuDao.getMenusByWeekLive(weekNumber)
    }

    fun getAllMenus(): LiveData<List<MenuEntity>> {
        return menuDao.getAllMenus()
    }

    suspend fun deleteOldMenus(weekNumber: Int) {
        menuDao.deleteOldMenus(weekNumber)
    }

    // ==================== RESERVATION OPERATIONS ====================

    suspend fun createReservation(reservation: ReservationEntity): Long {
        // Verificar que no exista una reserva duplicada
        val existing = reservationDao.getExistingReservation(
            reservation.studentCode,
            reservation.date,
            reservation.mealType
        )

        if (existing != null) {
            throw Exception("Ya tienes una reserva para este horario")
        }

        // Verificar cupos disponibles
        val maxSlots = getMaxSlotsForMealType(reservation.mealType)
        val currentReservations = reservationDao.getReservationCountForMeal(
            reservation.date,
            reservation.mealType
        )

        if (currentReservations >= maxSlots) {
            throw Exception("No hay cupos disponibles")
        }

        // Crear la reserva
        val reservationId = reservationDao.insert(reservation)

        // Incrementar contador de reservas del estudiante
        studentDao.incrementTotalReservations(reservation.studentCode)

        return reservationId
    }

    suspend fun cancelReservation(reservationId: Int) {
        val timestamp = System.currentTimeMillis()
        reservationDao.cancelReservation(reservationId, timestamp)
    }

    fun getActiveReservations(studentCode: String): LiveData<List<ReservationEntity>> {
        return reservationDao.getActiveReservations(studentCode)
    }

    fun getReservationHistory(studentCode: String): LiveData<List<ReservationEntity>> {
        return reservationDao.getReservationHistory(studentCode)
    }

    suspend fun getAvailableSlots(date: String, mealType: String): Int {
        val maxSlots = getMaxSlotsForMealType(mealType)
        val currentReservations = reservationDao.getReservationCountForMeal(date, mealType)
        return maxSlots - currentReservations
    }

    suspend fun markPastReservationsAsCompleted(currentDate: String) {
        val timestamp = System.currentTimeMillis()
        reservationDao.markPastReservationsAsCompleted(currentDate, timestamp)
    }

    private fun getMaxSlotsForMealType(mealType: String): Int {
        return when (mealType) {
            "breakfast" -> 50
            "lunch" -> 550
            "dinner" -> 150
            else -> 0
        }
    }

    // ==================== UTILITY FUNCTIONS ====================

    suspend fun clearAllData() {
        studentDao.deleteAll()
        menuDao.deleteAll()
    }
}
