package pe.edu.untels.comedoruntels04.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val studentCode: String,
    val mealType: String, // "breakfast", "lunch", "dinner"
    val date: String, // Formato: "2024-10-02"
    val dateFormatted: String, // "Lunes, 2 de Octubre"
    val time: String, // "12:00 - 14:00"
    val status: String, // "confirmed", "cancelled", "completed"
    val createdAt: Long, // Timestamp de creación
    val updatedAt: Long // Timestamp de última actualización
)
