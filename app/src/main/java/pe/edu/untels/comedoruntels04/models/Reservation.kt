package pe.edu.untels.comedoruntels04.models

data class Reservation(
    val id: Int,
    val mealType: String,
    val date: String,
    val time: String,
    val status: String,
    val mealTypeCode: String // "breakfast", "lunch", "dinner"
)
