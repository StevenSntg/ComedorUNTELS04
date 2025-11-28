package pe.edu.untels.comedoruntels04.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.NewReservationActivity
import pe.edu.untels.comedoruntels04.R
import pe.edu.untels.comedoruntels04.adapters.ReservationsAdapter
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.databinding.FragmentReservationsBinding
import pe.edu.untels.comedoruntels04.models.Reservation
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import pe.edu.untels.comedoruntels04.utils.FeedbackManager
import pe.edu.untels.comedoruntels04.utils.SessionManager

class ReservationsFragment : Fragment() {

    private var _binding: FragmentReservationsBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ComedorRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var feedbackManager: FeedbackManager

    private lateinit var activeAdapter: ReservationsAdapter
    private lateinit var historyAdapter: ReservationsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReservationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar repository y session
        val database = ComedorDatabase.getDatabase(requireContext())
        repository = ComedorRepository(
            database.studentDao(),
            database.menuDao(),
            database.reservationDao()
        )
        sessionManager = SessionManager(requireContext())
        feedbackManager = FeedbackManager(requireContext())

        setupRecyclerViews()
        setupFab()
        loadReservations()
    }

    private fun setupRecyclerViews() {
        // Reservas activas
        activeAdapter = ReservationsAdapter(
            onCancelClick = { reservation ->
                showCancelDialog(reservation)
            }
        )
        binding.recyclerViewActiveReservations.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = activeAdapter
        }

        // Historial
        historyAdapter = ReservationsAdapter(
            showCancelButton = false,
            onCancelClick = {}
        )
        binding.recyclerViewHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun setupFab() {
        binding.fabNewReservation.setOnClickListener {
            // Reproducir sonido de click al crear nueva reserva
            feedbackManager.playClick()

            val intent = Intent(requireContext(), NewReservationActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadReservations() {
        val studentCode = sessionManager.getStudentCode() ?: return

        // Observar reservas activas
        repository.getActiveReservations(studentCode).observe(viewLifecycleOwner) { reservations ->
            val activeList = reservations.map { entity ->
                Reservation(
                    id = entity.id,
                    mealType = getMealTypeName(entity.mealType),
                    date = entity.dateFormatted,
                    time = entity.time,
                    status = entity.status,
                    mealTypeCode = entity.mealType
                )
            }
            activeAdapter.submitList(activeList)

            // Mostrar mensaje si no hay reservas activas
            binding.layoutNoReservations.visibility =
                if (activeList.isEmpty()) View.VISIBLE else View.GONE
        }

        // Observar historial de reservas
        repository.getReservationHistory(studentCode).observe(viewLifecycleOwner) { reservations ->
            val historyList = reservations.map { entity ->
                Reservation(
                    id = entity.id,
                    mealType = getMealTypeName(entity.mealType),
                    date = entity.dateFormatted,
                    time = entity.time,
                    status = entity.status,
                    mealTypeCode = entity.mealType
                )
            }
            historyAdapter.submitList(historyList)
        }
    }

    private fun showCancelDialog(reservation: Reservation) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.cancel_reservation))
            .setMessage(getString(R.string.confirm_cancel))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                cancelReservation(reservation.id)
            }
            .setNegativeButton(getString(R.string.no)) { _, _ ->
                // Reproducir click al cancelar el diálogo
                feedbackManager.playClick()
            }
            .show()
    }

    private fun cancelReservation(reservationId: Int) {
        lifecycleScope.launch {
            try {
                repository.cancelReservation(reservationId)

                // Reproducir sonido de advertencia al cancelar reserva
                feedbackManager.playWarning()

                Snackbar.make(
                    binding.root,
                    getString(R.string.reservation_cancelled),
                    Snackbar.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                // Reproducir sonido de error
                feedbackManager.playError()

                Snackbar.make(
                    binding.root,
                    "Error: ${e.message}",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun getMealTypeName(mealTypeCode: String): String {
        return when (mealTypeCode) {
            "breakfast" -> getString(R.string.breakfast)
            "lunch" -> getString(R.string.lunch)
            "dinner" -> getString(R.string.dinner)
            else -> mealTypeCode
        }
    }

    // Función para compartir reserva
    fun shareReservation(reservation: Reservation) {
        val shareText = """
            📌 Mi Reserva - Comedor UNTELS

            🍽️ Tipo: ${reservation.mealType}
            📅 Fecha: ${reservation.date}
            ⏰ Hora: ${reservation.time}
            ✅ Estado: ${reservation.status}

            ¡Reservado con Comedor UNTELS App!
        """.trimIndent()

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, "Mi Reserva - Comedor UNTELS")
        }
        startActivity(Intent.createChooser(shareIntent, "Compartir reserva"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        feedbackManager.release()
        _binding = null
    }
}
