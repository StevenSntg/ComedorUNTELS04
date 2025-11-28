package pe.edu.untels.comedoruntels04.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.adapters.WeekMenuAdapter
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.databinding.FragmentMenuWeekBinding
import pe.edu.untels.comedoruntels04.models.DayMenu
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import java.text.SimpleDateFormat
import java.util.*

class MenuWeekFragment : Fragment() {

    private var _binding: FragmentMenuWeekBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ComedorRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuWeekBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar repository
        val database = ComedorDatabase.getDatabase(requireContext())
        repository = ComedorRepository(
            database.studentDao(),
            database.menuDao(),
            database.reservationDao()
        )

        setupWeekRange()
        setupRecyclerView()
        startEnterAnimations()
    }

    private fun setupWeekRange() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val startDate = calendar.time

        calendar.add(Calendar.DAY_OF_MONTH, 4)
        val endDate = calendar.time

        val dateFormat = SimpleDateFormat("d 'de' MMMM", Locale("es", "PE"))
        val weekRange = "Semana del ${dateFormat.format(startDate)} al ${dateFormat.format(endDate)}"
        binding.tvWeekRange.text = weekRange
    }

    private fun setupRecyclerView() {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            val weekNumber = calendar.get(Calendar.WEEK_OF_YEAR)

            // Cargar menús de la semana desde base de datos
            val weekMenuEntities = repository.getMenusByWeek(weekNumber)

            val weekMenu = weekMenuEntities.map { entity ->
                DayMenu(
                    dayName = entity.dayName,
                    breakfast = entity.breakfast.replace("\n", ", "),
                    lunch = entity.lunch.replace("\n", ", "),
                    dinner = entity.dinner.replace("\n", ", ")
                )
            }

            val adapter = WeekMenuAdapter(weekMenu)
            binding.recyclerViewWeek.layoutManager = LinearLayoutManager(requireContext())
            binding.recyclerViewWeek.adapter = adapter
        }
    }


    private fun startEnterAnimations() {
        // Inicializar visibilidades
        binding.cardWeekHeader.alpha = 0f
        binding.cardWeekHeader.translationY = -50f
        binding.recyclerViewWeek.alpha = 0f

        lifecycleScope.launch {
            // Animar header
            delay(100)
            binding.cardWeekHeader.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800)
                .setInterpolator(DecelerateInterpolator(1.5f))
                .start()

            // Animar RecyclerView
            delay(250)
            binding.recyclerViewWeek.animate()
                .alpha(1f)
                .setDuration(600)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
