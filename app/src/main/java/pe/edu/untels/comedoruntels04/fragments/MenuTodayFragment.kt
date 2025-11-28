package pe.edu.untels.comedoruntels04.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.R
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.databinding.FragmentMenuTodayBinding
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import java.text.SimpleDateFormat
import java.util.*

class MenuTodayFragment : Fragment() {

    private var _binding: FragmentMenuTodayBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ComedorRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuTodayBinding.inflate(inflater, container, false)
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

        setupCurrentDate()
        loadTodayMenu()
        startEnterAnimations()
    }

    private fun setupCurrentDate() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "PE"))
        val currentDate = dateFormat.format(calendar.time)
        binding.tvCurrentDate.text = currentDate.replaceFirstChar { it.uppercase() }
    }

    private fun loadTodayMenu() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayDate = dateFormat.format(calendar.time)

        // Cargar imagen del desayuno (las otras dos cards aún no tienen ImageViews)
        binding.ivBreakfastImage.setImageResource(R.drawable.desayuno)

        lifecycleScope.launch {
            val menu = repository.getMenuByDate(todayDate)

            if (menu != null) {
                // Mostrar menú desde base de datos
                binding.tvBreakfastMenu.text = menu.breakfast
                binding.tvLunchMenu.text = menu.lunch
                binding.tvDinnerMenu.text = menu.dinner
            } else {
                // Mostrar mensaje de que no hay menú disponible
                val noMenuMessage = "No hay menú disponible para hoy"
                binding.tvBreakfastMenu.text = noMenuMessage
                binding.tvLunchMenu.text = noMenuMessage
                binding.tvDinnerMenu.text = noMenuMessage
            }
        }
    }

    private fun startEnterAnimations() {
        // Inicializar visibilidades
        binding.cardHeader.alpha = 0f
        binding.cardHeader.translationY = -50f
        binding.cardBreakfast.alpha = 0f
        binding.cardBreakfast.translationY = 60f
        binding.cardLunch.alpha = 0f
        binding.cardLunch.translationY = 60f
        binding.cardDinner.alpha = 0f
        binding.cardDinner.translationY = 60f

        lifecycleScope.launch {
            // Animar header
            delay(100)
            binding.cardHeader.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800)
                .setInterpolator(DecelerateInterpolator(1.5f))
                .start()

            // Animar card desayuno con efecto cascada
            delay(250)
            binding.cardBreakfast.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(900)
                .setInterpolator(OvershootInterpolator(0.7f))
                .start()

            // Animar card almuerzo
            delay(400)
            binding.cardLunch.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(900)
                .setInterpolator(OvershootInterpolator(0.7f))
                .start()

            // Animar card cena
            delay(550)
            binding.cardDinner.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(900)
                .setInterpolator(OvershootInterpolator(0.7f))
                .start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
