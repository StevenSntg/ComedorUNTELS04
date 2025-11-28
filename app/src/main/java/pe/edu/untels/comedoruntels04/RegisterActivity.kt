package pe.edu.untels.comedoruntels04

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.database.entities.StudentEntity
import pe.edu.untels.comedoruntels04.databinding.ActivityRegisterBinding
import pe.edu.untels.comedoruntels04.firebase.FirebaseAuthManager
import pe.edu.untels.comedoruntels04.firebase.FirebaseRepository
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import pe.edu.untels.comedoruntels04.utils.FeedbackManager
import pe.edu.untels.comedoruntels04.utils.SessionManager

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var firebaseAuthManager: FirebaseAuthManager
    private lateinit var firebaseRepository: FirebaseRepository
    private lateinit var localRepository: ComedorRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var feedbackManager: FeedbackManager

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    // Web Client ID de Google (obtenido de strings.xml)
    private lateinit var webClientId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Web Client ID desde strings.xml
        webClientId = getString(R.string.default_web_client_id)

        // Inicializar componentes
        firebaseAuthManager = FirebaseAuthManager(this)
        firebaseRepository = FirebaseRepository()
        sessionManager = SessionManager(this)
        feedbackManager = FeedbackManager(this)

        val database = ComedorDatabase.getDatabase(this)
        localRepository = ComedorRepository(
            database.studentDao(),
            database.menuDao(),
            database.reservationDao()
        )

        setupListeners()
        startEnterAnimations()
    }

    private fun startEnterAnimations() {
        // Animaciones de entrada similares al LoginActivity
        binding.tvRegisterTitle.alpha = 0f
        binding.tvRegisterSubtitle.alpha = 0f
        binding.cardRegister.alpha = 0f
        binding.cardRegister.translationY = 100f

        lifecycleScope.launch {
            delay(200)
            binding.tvRegisterTitle.animate()
                .alpha(1f)
                .setDuration(800)
                .start()

            delay(300)
            binding.tvRegisterSubtitle.animate()
                .alpha(1f)
                .setDuration(800)
                .start()

            delay(400)
            binding.cardRegister.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(1000)
                .start()
        }
    }

    private fun setupListeners() {
        // Botón de volver
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Botón de registro
        binding.btnRegister.setOnClickListener {
            animateButton(it)
            performRegistration()
        }

        // Toggle visibilidad de contraseña
        binding.btnTogglePassword.setOnClickListener {
            togglePasswordVisibility(
                binding.etPassword,
                binding.btnTogglePassword,
                isPasswordVisible
            ) { isPasswordVisible = it }
        }

        binding.btnToggleConfirmPassword.setOnClickListener {
            togglePasswordVisibility(
                binding.etConfirmPassword,
                binding.btnToggleConfirmPassword,
                isConfirmPasswordVisible
            ) { isConfirmPasswordVisible = it }
        }

        // Google Sign-In
        binding.btnGoogleSignIn.setOnClickListener {
            animateButton(it)
            performGoogleSignIn()
        }

        // Ya tienes cuenta
        binding.tvAlreadyHaveAccount.setOnClickListener {
            finish()
        }

        // Animaciones de focus
        setupFocusAnimations()
    }

    private fun setupFocusAnimations() {
        binding.etStudentCode.setOnFocusChangeListener { _, hasFocus ->
            animateFocusChange(binding.cardStudentCode, hasFocus)
        }
        binding.etName.setOnFocusChangeListener { _, hasFocus ->
            animateFocusChange(binding.cardName, hasFocus)
        }
        binding.etEmail.setOnFocusChangeListener { _, hasFocus ->
            animateFocusChange(binding.cardEmail, hasFocus)
        }
        binding.etCareer.setOnFocusChangeListener { _, hasFocus ->
            animateFocusChange(binding.cardCareer, hasFocus)
        }
        binding.etPassword.setOnFocusChangeListener { _, hasFocus ->
            animateFocusChange(binding.cardPassword, hasFocus)
        }
        binding.etConfirmPassword.setOnFocusChangeListener { _, hasFocus ->
            animateFocusChange(binding.cardConfirmPassword, hasFocus)
        }
    }

    private fun togglePasswordVisibility(
        editText: android.widget.EditText,
        button: android.widget.ImageButton,
        isVisible: Boolean,
        updateVisibility: (Boolean) -> Unit
    ) {
        val newVisibility = !isVisible
        updateVisibility(newVisibility)

        if (newVisibility) {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            button.setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
        } else {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            button.setImageResource(android.R.drawable.ic_menu_view)
        }

        editText.setSelection(editText.text?.length ?: 0)

        // Animación del botón
        button.animate()
            .rotation(360f)
            .scaleX(0.8f)
            .scaleY(0.8f)
            .setDuration(200)
            .withEndAction {
                button.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(200)
                    .withEndAction { button.rotation = 0f }
                    .start()
            }
            .start()
    }

    private fun performRegistration() {
        val studentCode = binding.etStudentCode.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val career = binding.etCareer.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        // Validar entrada
        if (!validateInput(studentCode, name, email, career, password, confirmPassword)) {
            return
        }

        // Mostrar loading
        binding.btnRegister.visibility = View.INVISIBLE
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                // Registrar en Firebase Authentication
                val result = firebaseAuthManager.registerWithEmail(email, password)

                result.onSuccess { firebaseUser ->
                    // Actualizar perfil de Firebase con el nombre
                    firebaseAuthManager.updateUserProfile(displayName = name)

                    // Crear entidad de estudiante
                    val student = StudentEntity(
                        studentCode = studentCode,
                        name = name,
                        email = email,
                        password = password, // En producción, no guardar password en texto plano
                        career = career,
                        createdAt = System.currentTimeMillis()
                    )

                    // Guardar en base de datos local
                    localRepository.registerStudent(student)

                    // Guardar en Firestore
                    firebaseRepository.saveStudent(student)

                    // Enviar email de verificación
                    firebaseAuthManager.sendEmailVerification()

                    // Guardar sesión
                    sessionManager.saveSession(
                        studentCode = studentCode,
                        name = name,
                        email = email,
                        career = career
                    )

                    // Feedback de éxito
                    feedbackManager.playSuccess()
                    showSuccess("Cuenta creada exitosamente")

                    delay(1000)
                    navigateToHome()

                }.onFailure { exception ->
                    handleRegistrationError(exception)
                }

            } catch (e: Exception) {
                handleRegistrationError(e)
            }
        }
    }

    private fun performGoogleSignIn() {
        binding.btnGoogleSignIn.isEnabled = false

        lifecycleScope.launch {
            try {
                val result = firebaseAuthManager.signInWithGoogle(this@RegisterActivity, webClientId)

                result.onSuccess { firebaseUser ->
                    // Obtener datos del usuario de Google
                    val email = firebaseUser.email ?: ""
                    val name = firebaseUser.displayName ?: ""

                    // Verificar si el estudiante ya existe en Firestore
                    val studentResult = firebaseRepository.getStudentByEmail(email)

                    studentResult.onSuccess { existingStudent ->
                        if (existingStudent != null) {
                            // El estudiante ya existe, iniciar sesión
                            sessionManager.saveSession(
                                studentCode = existingStudent.studentCode,
                                name = existingStudent.name,
                                email = existingStudent.email,
                                career = existingStudent.career
                            )
                            navigateToHome()
                        } else {
                            // Nuevo usuario, solicitar datos adicionales
                            showError("Por favor, completa tu perfil con el código de estudiante y carrera")
                            binding.etEmail.setText(email)
                            binding.etName.setText(name)
                        }
                    }

                    feedbackManager.playSuccess()

                }.onFailure { exception ->
                    showError("Error con Google Sign-In: ${exception.message}")
                    feedbackManager.playError()
                }

            } catch (e: Exception) {
                showError("Error: ${e.message}")
                feedbackManager.playError()
            } finally {
                binding.btnGoogleSignIn.isEnabled = true
            }
        }
    }

    private fun validateInput(
        studentCode: String,
        name: String,
        email: String,
        career: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        // Validar campos vacíos
        when {
            studentCode.isEmpty() -> {
                showError("El código de estudiante es requerido")
                shakeView(binding.cardStudentCode)
                return false
            }
            studentCode.length != 10 -> {
                showError("El código de estudiante debe tener 10 dígitos")
                shakeView(binding.cardStudentCode)
                return false
            }
            name.isEmpty() -> {
                showError("El nombre es requerido")
                shakeView(binding.cardName)
                return false
            }
            email.isEmpty() -> {
                showError("El email es requerido")
                shakeView(binding.cardEmail)
                return false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                showError("Email inválido")
                shakeView(binding.cardEmail)
                return false
            }
            career.isEmpty() -> {
                showError("La carrera es requerida")
                shakeView(binding.cardCareer)
                return false
            }
            password.isEmpty() -> {
                showError("La contraseña es requerida")
                shakeView(binding.cardPassword)
                return false
            }
            password.length < 6 -> {
                showError("La contraseña debe tener al menos 6 caracteres")
                shakeView(binding.cardPassword)
                return false
            }
            password != confirmPassword -> {
                showError("Las contraseñas no coinciden")
                shakeView(binding.cardConfirmPassword)
                return false
            }
        }

        return true
    }

    private fun handleRegistrationError(exception: Throwable) {
        binding.btnRegister.visibility = View.VISIBLE
        binding.progressBar.visibility = View.GONE

        val errorMessage = when (exception) {
            is FirebaseAuthUserCollisionException -> "Este email ya está registrado"
            is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil"
            else -> "Error: ${exception.message}"
        }

        showError(errorMessage)
        feedbackManager.playError()
        shakeView(binding.cardRegister)
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.cardError.visibility = View.VISIBLE
        val slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom)
        binding.cardError.startAnimation(slideIn)
    }

    private fun showSuccess(message: String) {
        binding.cardError.visibility = View.GONE
        // Puedes agregar un Snackbar o Toast para mensajes de éxito
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun animateButton(view: View) {
        view.animate()
            .scaleX(0.92f)
            .scaleY(0.92f)
            .setDuration(120)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(250)
                    .start()
            }
            .start()
    }

    private fun animateFocusChange(cardView: View, hasFocus: Boolean) {
        val targetElevation = if (hasFocus) 12f else 2f
        val targetScale = if (hasFocus) 1.03f else 1f

        cardView.animate()
            .scaleX(targetScale)
            .scaleY(targetScale)
            .setDuration(300)
            .start()

        android.animation.ObjectAnimator.ofFloat(cardView, "elevation", targetElevation).apply {
            duration = 300
            start()
        }
    }

    private fun shakeView(view: View) {
        val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
        view.startAnimation(shake)
    }

    override fun onDestroy() {
        super.onDestroy()
        feedbackManager.release()
    }
}
