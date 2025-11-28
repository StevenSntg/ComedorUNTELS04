package pe.edu.untels.comedoruntels04

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.adapters.MealTypeAdapter
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.database.entities.ReservationEntity
import pe.edu.untels.comedoruntels04.databinding.ActivityNewReservationBinding
import pe.edu.untels.comedoruntels04.models.MealType
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import pe.edu.untels.comedoruntels04.utils.FeedbackManager
import pe.edu.untels.comedoruntels04.utils.SessionManager
import java.text.SimpleDateFormat
import java.util.*

class NewReservationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNewReservationBinding
    private lateinit var repository: ComedorRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var feedbackManager: FeedbackManager
    private var selectedMealType: MealType? = null
    private var selectedDate: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewReservationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar repository y session
        val database = ComedorDatabase.getDatabase(this)
        repository = ComedorRepository(
            database.studentDao(),
            database.menuDao(),
            database.reservationDao()
        )
        sessionManager = SessionManager(this)
        feedbackManager = FeedbackManager(this)

        setupToolbar()
        setupMealTypes()
        setupDateSelector()
        setupReserveButton()
        updateSelectedDate()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupMealTypes() {
        val mealTypes = getMealTypes()
        val adapter = MealTypeAdapter(mealTypes) { mealType ->
            selectedMealType = mealType
            updateSlotsInfo()
            updateReserveButton()
        }

        binding.recyclerViewMealTypes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewMealTypes.adapter = adapter
    }

    private fun setupDateSelector() {
        binding.tvSelectedDate.setOnClickListener {
            showDatePickerDialog()
        }
    }

    private fun setupReserveButton() {
        binding.btnReserve.setOnClickListener {
            performReservation()
        }
    }

    private fun getMealTypes(): List<MealType> {
        val mealTypes = mutableListOf<MealType>()

        lifecycleScope.launch {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val selectedDateString = dateFormat.format(selectedDate.time)

            // Obtener cupos disponibles para cada tipo de comida
            val breakfastSlots = repository.getAvailableSlots(selectedDateString, "breakfast")
            val lunchSlots = repository.getAvailableSlots(selectedDateString, "lunch")
            val dinnerSlots = repository.getAvailableSlots(selectedDateString, "dinner")

            // Crear lista de tipos de comida actualizada
            val updatedMealTypes = listOf(
                MealType(
                    id = "breakfast",
                    name = getString(R.string.breakfast),
                    time = getString(R.string.breakfast_time),
                    maxSlots = 50,
                    availableSlots = breakfastSlots,
                    colorResId = R.drawable.bg_breakfast_card
                ),
                MealType(
                    id = "lunch",
                    name = getString(R.string.lunch),
                    time = getString(R.string.lunch_time),
                    maxSlots = 550,
                    availableSlots = lunchSlots,
                    colorResId = R.drawable.bg_lunch_card
                ),
                MealType(
                    id = "dinner",
                    name = getString(R.string.dinner),
                    time = getString(R.string.dinner_time),
                    maxSlots = 150,
                    availableSlots = dinnerSlots,
                    colorResId = R.drawable.bg_dinner_card
                )
            )

            // Actualizar RecyclerView en el hilo principal
            runOnUiThread {
                val adapter = MealTypeAdapter(updatedMealTypes) { mealType ->
                    selectedMealType = mealType
                    updateSlotsInfo()
                    updateReserveButton()
                }
                binding.recyclerViewMealTypes.adapter = adapter
            }
        }

        // Retornar lista temporal mientras se cargan los datos
        return listOf(
            MealType(
                id = "breakfast",
                name = getString(R.string.breakfast),
                time = getString(R.string.breakfast_time),
                maxSlots = 50,
                availableSlots = 50,
                colorResId = R.drawable.bg_breakfast_card
            ),
            MealType(
                id = "lunch",
                name = getString(R.string.lunch),
                time = getString(R.string.lunch_time),
                maxSlots = 550,
                availableSlots = 550,
                colorResId = R.drawable.bg_lunch_card
            ),
            MealType(
                id = "dinner",
                name = getString(R.string.dinner),
                time = getString(R.string.dinner_time),
                maxSlots = 150,
                availableSlots = 150,
                colorResId = R.drawable.bg_dinner_card
            )
        )
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate.set(year, month, dayOfMonth)
                updateSelectedDate()
                updateSlotsInfo()
                validateReservation()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Configurar fecha mínima (hoy)
        datePickerDialog.datePicker.minDate = System.currentTimeMillis()

        // Configurar fecha máxima (1 semana adelante)
        val maxDate = Calendar.getInstance()
        maxDate.add(Calendar.DAY_OF_MONTH, 7)
        datePickerDialog.datePicker.maxDate = maxDate.timeInMillis

        datePickerDialog.show()
    }

    private fun updateSelectedDate() {
        val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "PE"))
        val dateString = dateFormat.format(selectedDate.time)
        binding.tvSelectedDate.text = dateString.replaceFirstChar { it.uppercase() }
    }

    private fun updateSlotsInfo() {
        selectedMealType?.let { mealType ->
            binding.cardSlotsInfo.visibility = View.VISIBLE
            binding.tvAvailableSlots.text = "${mealType.availableSlots}/${mealType.maxSlots}"
            binding.tvMealTime.text = mealType.time

            // Cambiar color según disponibilidad
            val slotsColor = when {
                mealType.availableSlots == 0 -> getColor(R.color.error)
                mealType.availableSlots < 50 -> getColor(R.color.warning)
                else -> getColor(R.color.success)
            }
            binding.tvAvailableSlots.setTextColor(slotsColor)
        } ?: run {
            binding.cardSlotsInfo.visibility = View.GONE
        }
    }

    private fun validateReservation(): Boolean {
        // Validar que se haya seleccionado un tipo de comida
        if (selectedMealType == null) {
            return false
        }

        // Validar que haya cupos disponibles
        if (selectedMealType!!.availableSlots <= 0) {
            return false
        }

        // Validar horarios según el tipo de comida
        val currentDate = Calendar.getInstance()
        val isToday = selectedDate.get(Calendar.DAY_OF_YEAR) == currentDate.get(Calendar.DAY_OF_YEAR) &&
                selectedDate.get(Calendar.YEAR) == currentDate.get(Calendar.YEAR)

        when (selectedMealType!!.id) {
            "breakfast" -> {
                // Desayuno: se habilita el día anterior a las 14:00
                // Si es para hoy, verificar que aún no sean las 14:00 del día anterior
                if (isToday && currentDate.get(Calendar.HOUR_OF_DAY) >= 14) {
                    showError("Ya no se pueden reservar desayunos para hoy")
                    return false
                }
            }
            "lunch" -> {
                // Almuerzo: se habilita el mismo día a las 10:30
                if (isToday && currentDate.get(Calendar.HOUR_OF_DAY) < 10) {
                    showError("Las reservas de almuerzo se habilitan a las 10:30")
                    return false
                }
            }
            "dinner" -> {
                // Cena: se habilita el mismo día a las 15:30
                if (isToday && currentDate.get(Calendar.HOUR_OF_DAY) < 15) {
                    showError("Las reservas de cena se habilitan a las 15:30")
                    return false
                }
            }
        }

        return true
    }

    private fun updateReserveButton() {
        binding.btnReserve.isEnabled = validateReservation()
    }

    private fun performReservation() {
        val studentCode = sessionManager.getStudentCode() ?: return
        val mealType = selectedMealType ?: return

        // Formatear fechas
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateFormattedFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "PE"))

        val dateString = dateFormat.format(selectedDate.time)
        val dateFormatted = dateFormattedFormat.format(selectedDate.time)
            .replaceFirstChar { it.uppercase() }

        // Deshabilitar botón
        binding.btnReserve.isEnabled = false
        binding.btnReserve.text = getString(R.string.loading)

        lifecycleScope.launch {
            try {
                // Crear la reserva
                val reservation = ReservationEntity(
                    studentCode = studentCode,
                    mealType = mealType.id,
                    date = dateString,
                    dateFormatted = dateFormatted,
                    time = mealType.time,
                    status = "confirmed",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                repository.createReservation(reservation)

                // Reproducir sonido de éxito
                feedbackManager.playSuccess()

                // Mostrar mensaje de éxito
                Snackbar.make(
                    binding.root,
                    getString(R.string.reservation_success),
                    Snackbar.LENGTH_LONG
                ).show()

                // Esperar un poco y cerrar la actividad
                binding.root.postDelayed({
                    setResult(RESULT_OK)
                    finish()
                }, 1500)

            } catch (e: Exception) {
                // Reproducir sonido de error
                feedbackManager.playError()

                // Mostrar error
                Snackbar.make(
                    binding.root,
                    e.message ?: getString(R.string.reservation_error),
                    Snackbar.LENGTH_LONG
                ).show()

                // Rehabilitar botón
                binding.btnReserve.isEnabled = true
                binding.btnReserve.text = getString(R.string.reserve_button)
            }
        }
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        feedbackManager.release()
    }
}
