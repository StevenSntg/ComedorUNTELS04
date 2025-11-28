package pe.edu.untels.comedoruntels04.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import pe.edu.untels.comedoruntels04.database.entities.StudentEntity

@Dao
interface StudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: StudentEntity)

    @Update
    suspend fun update(student: StudentEntity)

    @Delete
    suspend fun delete(student: StudentEntity)

    @Query("SELECT * FROM students WHERE studentCode = :studentCode LIMIT 1")
    suspend fun getStudentByCode(studentCode: String): StudentEntity?

    @Query("SELECT * FROM students WHERE studentCode = :studentCode LIMIT 1")
    fun getStudentByCodeLive(studentCode: String): LiveData<StudentEntity?>

    @Query("SELECT * FROM students WHERE studentCode = :studentCode AND password = :password LIMIT 1")
    suspend fun login(studentCode: String, password: String): StudentEntity?

    @Query("UPDATE students SET totalReservations = totalReservations + 1 WHERE studentCode = :studentCode")
    suspend fun incrementTotalReservations(studentCode: String)

    @Query("UPDATE students SET profilePhotoUrl = :photoUrl WHERE studentCode = :studentCode")
    suspend fun updateProfilePhoto(studentCode: String, photoUrl: String)

    @Query("SELECT EXISTS(SELECT 1 FROM students WHERE studentCode = :studentCode)")
    suspend fun studentExists(studentCode: String): Boolean

    @Query("DELETE FROM students")
    suspend fun deleteAll()
}
