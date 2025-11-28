package pe.edu.untels.comedoruntels04.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.LoginActivity
import pe.edu.untels.comedoruntels04.R
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.databinding.FragmentProfileBinding
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import pe.edu.untels.comedoruntels04.utils.SessionManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ComedorRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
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

        loadStudentInfo()
        setupClickListeners()
    }

    private fun loadStudentInfo() {
        val studentCode = sessionManager.getStudentCode() ?: return

        // Cargar información desde SessionManager
        binding.tvStudentName.text = sessionManager.getStudentName()
        binding.tvStudentCode.text = studentCode
        binding.tvEmail.text = sessionManager.getStudentEmail()
        binding.tvCareer.text = sessionManager.getStudentCareer()

        // Cargar total de reservas desde la base de datos
        lifecycleScope.launch {
            val totalReservations = repository.getTotalReservations(studentCode)
            binding.tvTotalReservations.text = totalReservations.toString()
        }
    }

    private fun setupClickListeners() {
        // Editar perfil
        binding.layoutEditProfile.setOnClickListener {
            // TODO: Navegar a pantalla de edición de perfil
            Snackbar.make(binding.root, "Funcionalidad próximamente", Snackbar.LENGTH_SHORT).show()
        }

        // Configuración
        binding.layoutSettings.setOnClickListener {
            // TODO: Navegar a pantalla de configuración
            Snackbar.make(binding.root, "Funcionalidad próximamente", Snackbar.LENGTH_SHORT).show()
        }

        // Cerrar sesión
        binding.layoutLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro de que deseas cerrar sesión?")
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                logout()
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    private fun logout() {
        // Limpiar sesión
        sessionManager.clearSession()

        // Navegar a LoginActivity
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
