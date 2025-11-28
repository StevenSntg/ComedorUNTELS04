package pe.edu.untels.comedoruntels04.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.LoginActivity
import pe.edu.untels.comedoruntels04.MapActivity
import pe.edu.untels.comedoruntels04.R
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.databinding.FragmentProfileBinding
import pe.edu.untels.comedoruntels04.firebase.CloudStorageManager
import pe.edu.untels.comedoruntels04.firebase.FirebaseAuthManager
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import pe.edu.untels.comedoruntels04.utils.ImagePicker
import pe.edu.untels.comedoruntels04.utils.SessionManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ComedorRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var firebaseAuthManager: FirebaseAuthManager
    private lateinit var cloudStorageManager: CloudStorageManager
    private lateinit var imagePicker: ImagePicker
    private var currentPhotoUrl: String? = null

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

        // Inicializar componentes
        val database = ComedorDatabase.getDatabase(requireContext())
        repository = ComedorRepository(
            database.studentDao(),
            database.menuDao(),
            database.reservationDao()
        )
        sessionManager = SessionManager(requireContext())
        firebaseAuthManager = FirebaseAuthManager(requireContext())
        cloudStorageManager = CloudStorageManager()

        // Inicializar ImagePicker
        imagePicker = ImagePicker(
            context = requireContext(),
            onImageSelected = { uri -> uploadProfilePhoto(uri) },
            onError = { error -> showError(error) }
        )
        imagePicker.registerLaunchers(this)

        loadStudentInfo()
        loadProfilePhoto()
        setupClickListeners()
    }

    private fun loadStudentInfo() {
        val studentCode = sessionManager.getStudentCode() ?: return

        // Cargar información desde SessionManager
        binding.tvStudentName.text = sessionManager.getStudentName()
        binding.tvStudentCode.text = studentCode
        binding.tvEmail.text = sessionManager.getStudentEmail()
        binding.tvCareer.text = sessionManager.getStudentCareer()

        // Mostrar inicial del nombre
        val name = sessionManager.getStudentName() ?: ""
        if (name.isNotEmpty()) {
            binding.tvProfileInitial.text = name.first().toString().uppercase()
        }

        // Cargar total de reservas desde la base de datos
        lifecycleScope.launch {
            val totalReservations = repository.getTotalReservations(studentCode)
            binding.tvTotalReservations.text = totalReservations.toString()
        }
    }

    private fun loadProfilePhoto() {
        // Obtener URL de la foto de perfil desde Firebase
        val photoUrl = sessionManager.getPhotoUrl()

        if (!photoUrl.isNullOrEmpty()) {
            currentPhotoUrl = photoUrl
            // Cargar foto con Glide
            Glide.with(this)
                .load(photoUrl)
                .circleCrop()
                .placeholder(R.drawable.bg_profile_placeholder)
                .into(binding.ivProfilePhoto)

            // Ocultar inicial
            binding.tvProfileInitial.visibility = View.GONE
            binding.ivProfilePhoto.visibility = View.VISIBLE
        } else {
            // Mostrar inicial
            binding.tvProfileInitial.visibility = View.VISIBLE
            binding.ivProfilePhoto.visibility = View.GONE
        }
    }

    private fun setupClickListeners() {
        // Cambiar foto de perfil
        binding.fabEditPhoto.setOnClickListener {
            showImageSourceDialog()
        }

        // Ver ubicación en mapa
        binding.layoutViewMap.setOnClickListener {
            val intent = Intent(requireContext(), MapActivity::class.java)
            startActivity(intent)
        }

        // Editar perfil
        binding.layoutEditProfile.setOnClickListener {
            Snackbar.make(binding.root, "Funcionalidad próximamente", Snackbar.LENGTH_SHORT).show()
        }

        // Configuración
        binding.layoutSettings.setOnClickListener {
            Snackbar.make(binding.root, "Funcionalidad próximamente", Snackbar.LENGTH_SHORT).show()
        }

        // Cerrar sesión
        binding.layoutLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf(
            getString(R.string.storage_select_from_gallery),
            getString(R.string.storage_take_photo)
        )

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.storage_choose_source))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> imagePicker.pickFromGallery()
                    1 -> imagePicker.pickFromCamera()
                }
            }
            .show()
    }

    private fun uploadProfilePhoto(imageUri: Uri) {
        val userId = sessionManager.getFirebaseUid() ?: run {
            showError("No se pudo obtener el ID de usuario")
            return
        }

        // Mostrar progreso
        binding.fabEditPhoto.isEnabled = false
        showProgress(getString(R.string.storage_uploading))

        lifecycleScope.launch {
            try {
                // Eliminar foto anterior si existe
                currentPhotoUrl?.let { oldUrl ->
                    cloudStorageManager.deletePhoto(oldUrl)
                }

                // Subir nueva foto
                val result = cloudStorageManager.uploadProfilePhoto(userId, imageUri)

                result.onSuccess { downloadUrl ->
                    currentPhotoUrl = downloadUrl

                    // Actualizar perfil en Firebase Auth
                    firebaseAuthManager.updateUserProfile(photoUrl = downloadUrl)

                    // Cargar nueva foto
                    loadProfilePhoto()

                    hideProgress()
                    showSuccess(getString(R.string.storage_upload_success))
                }.onFailure { exception ->
                    hideProgress()
                    showError("${getString(R.string.storage_upload_error)}: ${exception.message}")
                }

            } catch (e: Exception) {
                hideProgress()
                showError("Error: ${e.message}")
            } finally {
                binding.fabEditPhoto.isEnabled = true
            }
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
        // Cerrar sesión en Firebase
        firebaseAuthManager.signOut()

        // Limpiar sesión local
        sessionManager.clearSession()

        // Navegar a LoginActivity
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun showProgress(message: String) {
        // Aquí puedes mostrar un ProgressDialog o SnackBar
        Snackbar.make(binding.root, message, Snackbar.LENGTH_INDEFINITE).show()
    }

    private fun hideProgress() {
        // Ocultar el progreso
    }

    private fun showSuccess(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
