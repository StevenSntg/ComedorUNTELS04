package pe.edu.untels.comedoruntels04.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menus")
data class MenuEntity(
    @PrimaryKey
    val date: String, // Formato: "2024-10-02" - Ahora es la clave primaria
    val dayName: String, // "Lunes, 2 de Octubre"
    val breakfast: String,
    val lunch: String,
    val dinner: String,
    val weekNumber: Int // Número de semana del año
)
