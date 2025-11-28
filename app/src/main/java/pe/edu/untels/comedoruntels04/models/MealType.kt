package pe.edu.untels.comedoruntels04.models

data class MealType(
    val id: String, // "breakfast", "lunch", "dinner"
    val name: String,
    val time: String,
    val maxSlots: Int,
    val availableSlots: Int,
    val colorResId: Int // ID del drawable de fondo
)
