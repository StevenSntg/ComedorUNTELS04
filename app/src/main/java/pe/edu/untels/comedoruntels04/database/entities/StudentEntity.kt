package pe.edu.untels.comedoruntels04.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey
    val studentCode: String,
    val name: String,
    val email: String,
    val career: String,
    val password: String, // En producción, debe estar hasheada
    val profilePhotoUrl: String? = null,
    val totalReservations: Int = 0,
    val createdAt: Long
)
