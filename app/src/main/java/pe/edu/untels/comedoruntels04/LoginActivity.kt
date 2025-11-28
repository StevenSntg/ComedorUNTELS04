package pe.edu.untels.comedoruntels04

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AnimationUtils
import android.view.animation.BounceInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.database.ComedorDatabase
import pe.edu.untels.comedoruntels04.databinding.ActivityLoginBinding
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import pe.edu.untels.comedoruntels04.utils.DatabaseSeeder
import pe.edu.untels.comedoruntels04.utils.FeedbackManager
import pe.edu.untels.comedoruntels04.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var repository: ComedorRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var feedbackManager: FeedbackManager
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar SessionManager
        sessionManager = SessionManager(this)

        // Inicializar FeedbackManager
        feedbackManager = FeedbackManager(this)

        // Verificar si ya hay sesión activa
        if (sessionManager.isLoggedIn()) {
            navigateToHome()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar base de datos y repository
        val database = ComedorDatabase.getDatabase(this)
        repository = ComedorRepository(
            database.studentDao(),
            database.menuDao(),
            database.reservationDao()
        )

        // Poblar base de datos con datos iniciales
        lifecycleScope.launch {
            val seeder = DatabaseSeeder(repository)
            seeder.seedDatabase()
        }

        setupListeners()
        startEnterAnimations()
    }

    private fun startEnterAnimations() {
        // Inicializar visibilidades y posiciones
        binding.tvAppTitle.alpha = 0f
        binding.tvAppTitle.translationY = -50f
        binding.tvSubtitle.alpha = 0f
        binding.tvSubtitle.translationY = -30f
        binding.cardLogin.alpha = 0f
        binding.cardLogin.translationY = 100f

        // Animar elementos decorativos
        animateDecorativeCircles()

        // Animar logo con efecto bounce mejorado
        val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
        binding.logoContainer.startAnimation(bounceAnim)

        // Animar pulse del logo
        startPulseAnimation()

        // Secuencia de animaciones profesional con timing perfecto
        lifecycleScope.launch {
            // Título con fade in y translación suave
            delay(300)
            binding.tvAppTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(1000)
                .setInterpolator(android.view.animation.DecelerateInterpolator(1.5f))
                .start()

            // Subtítulo con efecto cascada
            delay(500)
            binding.tvSubtitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(1000)
                .setInterpolator(android.view.animation.DecelerateInterpolator(1.5f))
                .start()

            // Card de login con efecto de elevación y overshoot
            delay(700)
            binding.cardLogin.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(1200)
                .setInterpolator(android.view.animation.OvershootInterpolator(0.8f))
                .start()


        }
    }

    private fun animateDecorativeCircles() {
        // Rotar círculos decorativos continuamente
        val rotateCircle1 = ObjectAnimator.ofFloat(binding.decorCircle1, "rotation", 0f, 360f)
        rotateCircle1.duration = 20000
        rotateCircle1.repeatCount = ValueAnimator.INFINITE
        rotateCircle1.start()

        val rotateCircle2 = ObjectAnimator.ofFloat(binding.decorCircle2, "rotation", 360f, 0f)
        rotateCircle2.duration = 15000
        rotateCircle2.repeatCount = ValueAnimator.INFINITE
        rotateCircle2.start()
    }

    private fun startPulseAnimation() {
        // Efecto pulse en el círculo del logo
        val scaleX = ObjectAnimator.ofFloat(binding.pulseCircle, "scaleX", 1f, 1.15f, 1f)
        scaleX.duration = 2000
        scaleX.repeatCount = ValueAnimator.INFINITE
        scaleX.interpolator = AccelerateDecelerateInterpolator()

        val scaleY = ObjectAnimator.ofFloat(binding.pulseCircle, "scaleY", 1f, 1.15f, 1f)
        scaleY.duration = 2000
        scaleY.repeatCount = ValueAnimator.INFINITE
        scaleY.interpolator = AccelerateDecelerateInterpolator()

        val alpha = ObjectAnimator.ofFloat(binding.pulseCircle, "alpha", 0.3f, 0.1f, 0.3f)
        alpha.duration = 2000
        alpha.repeatCount = ValueAnimator.INFINITE
        alpha.interpolator = AccelerateDecelerateInterpolator()

        scaleX.start()
        scaleY.start()
        alpha.start()
    }

    private fun setupListeners() {
        // Login button con animación
        binding.btnLogin.setOnClickListener {
            animateButton(it)
            val studentCode = binding.etStudentCode.text.toString()
            val password = binding.etPassword.text.toString()

            if (validateInput(studentCode, password)) {
                performLogin(studentCode, password)
            }
        }

        // Toggle password visibility
        binding.btnTogglePassword.setOnClickListener {
            togglePasswordVisibility()
        }

        // Forgot password
        binding.tvForgotPassword.setOnClickListener {
            // Animación de shake
            val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
            it.startAnimation(shake)
            showError("Funcionalidad próximamente")
        }

        // Crear cuenta - Ir a RegisterActivity
        binding.tvCreateAccount.setOnClickListener {
            animateButton(it)
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // Animaciones al hacer foco en los campos
        binding.etStudentCode.setOnFocusChangeListener { view, hasFocus ->
            animateFocusChange(binding.cardStudentCode, hasFocus)
        }

        binding.etPassword.setOnFocusChangeListener { view, hasFocus ->
            animateFocusChange(binding.cardPassword, hasFocus)
        }
    }

    private fun animateButton(view: View) {
        // Animación de click profesional con bounce effect mejorado
        view.animate()
            .scaleX(0.92f)
            .scaleY(0.92f)
            .setDuration(120)
            .setInterpolator(android.view.animation.AccelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(250)
                    .setInterpolator(android.view.animation.OvershootInterpolator(3f))
                    .start()
            }
            .start()

        // Efecto de elevación durante el click
        ObjectAnimator.ofFloat(view, "elevation", 12f, 18f, 12f).apply {
            duration = 370
            start()
        }
    }

    private fun animateFocusChange(cardView: View, hasFocus: Boolean) {
        val targetElevation = if (hasFocus) 12f else 2f
        val targetScale = if (hasFocus) 1.03f else 1f

        // Animación de escala suave
        cardView.animate()
            .scaleX(targetScale)
            .scaleY(targetScale)
            .setDuration(300)
            .setInterpolator(android.view.animation.DecelerateInterpolator(1.2f))
            .start()

        // Animación de elevación
        ObjectAnimator.ofFloat(cardView, "elevation", targetElevation).apply {
            duration = 300
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        // Efecto sutil de brillo al enfocar
        if (hasFocus) {
            ObjectAnimator.ofFloat(cardView, "alpha", 1f, 0.95f, 1f).apply {
                duration = 300
                start()
            }
        }
    }

    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible

        if (isPasswordVisible) {
            binding.etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            binding.btnTogglePassword.setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
        } else {
            binding.etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            binding.btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view)
        }

        // Mantener el cursor al final
        binding.etPassword.setSelection(binding.etPassword.text?.length ?: 0)

        // Animación mejorada del botón con rotación y escala
        binding.btnTogglePassword.animate()
            .rotation(360f)
            .scaleX(0.8f)
            .scaleY(0.8f)
            .setDuration(200)
            .setInterpolator(android.view.animation.AccelerateInterpolator())
            .withEndAction {
                binding.btnTogglePassword.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(200)
                    .setInterpolator(android.view.animation.OvershootInterpolator(2f))
                    .withEndAction {
                        binding.btnTogglePassword.rotation = 0f
                    }
                    .start()
            }
            .start()
    }

    private fun validateInput(studentCode: String, password: String): Boolean {
        // Validar que los campos no estén vacíos
        if (studentCode.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.login_error_empty))
            // Shake en los campos vacíos
            if (studentCode.isEmpty()) {
                val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
                binding.cardStudentCode.startAnimation(shake)
            }
            if (password.isEmpty()) {
                val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
                binding.cardPassword.startAnimation(shake)
            }
            return false
        }

        // Validar formato de código de estudiante (10 dígitos)
        if (studentCode.length != 10) {
            showError(getString(R.string.login_error_invalid_code))
            val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
            binding.cardStudentCode.startAnimation(shake)
            return false
        }

        return true
    }

    private fun performLogin(studentCode: String, password: String) {
        // Ocultar botón y mostrar progress
        binding.btnLogin.visibility = View.INVISIBLE
        binding.progressBar.visibility = View.VISIBLE

        // Animación del progress bar
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.progressBar.startAnimation(fadeIn)

        lifecycleScope.launch {
            try {
                // Simular un pequeño delay para mostrar la animación
                delay(800)

                // Intentar login con base de datos
                val student = repository.login(studentCode, password)

                if (student != null) {
                    // Login exitoso - guardar sesión
                    sessionManager.saveSession(
                        studentCode = student.studentCode,
                        name = student.name,
                        email = student.email,
                        career = student.career
                    )

                    hideError()

                    // Reproducir sonido de éxito
                    feedbackManager.playSuccess()

                    // Animación de éxito
                    showSuccessAnimation()

                    delay(500)
                    navigateToHome()
                } else {
                    // Credenciales incorrectas
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.visibility = View.VISIBLE

                    // Reproducir sonido de error
                    feedbackManager.playError()

                    showError(getString(R.string.login_error))

                    // Shake en el card de login
                    val shake = AnimationUtils.loadAnimation(this@LoginActivity, R.anim.shake)
                    binding.cardLogin.startAnimation(shake)
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.visibility = View.VISIBLE
                showError("Error: ${e.message}")
            }
        }
    }

    private fun showSuccessAnimation() {
        // Animación de éxito profesional con múltiples efectos
        binding.cardLogin.animate()
            .scaleX(1.06f)
            .scaleY(1.06f)
            .setDuration(200)
            .setInterpolator(android.view.animation.AccelerateInterpolator())
            .withEndAction {
                binding.cardLogin.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(500)
                    .setInterpolator(BounceInterpolator())
                    .start()
            }
            .start()

        // Efecto de brillo/flash en el card
        ObjectAnimator.ofFloat(binding.cardLogin, "alpha", 1f, 0.85f, 1f).apply {
            duration = 400
            repeatCount = 1
            start()
        }

        // Animación de elevación durante el éxito
        ObjectAnimator.ofFloat(binding.cardLogin, "elevation", 16f, 24f, 16f).apply {
            duration = 600
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        // Animación de transición
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.cardError.visibility = View.VISIBLE

        // Animación de entrada del error
        val slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom)
        binding.cardError.startAnimation(slideIn)
    }

    private fun hideError() {
        binding.cardError.visibility = View.GONE
    }

    override fun onDestroy() {
        super.onDestroy()
        feedbackManager.release()
    }
}
