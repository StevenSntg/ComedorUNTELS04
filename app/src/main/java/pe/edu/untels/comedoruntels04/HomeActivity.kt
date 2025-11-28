package pe.edu.untels.comedoruntels04

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import pe.edu.untels.comedoruntels04.databinding.ActivityHomeBinding
import pe.edu.untels.comedoruntels04.fragments.MenuFragment
import pe.edu.untels.comedoruntels04.fragments.ProfileFragment
import pe.edu.untels.comedoruntels04.fragments.ReservationsFragment
import pe.edu.untels.comedoruntels04.utils.FeedbackManager
import pe.edu.untels.comedoruntels04.utils.SessionManager

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var feedbackManager: FeedbackManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        feedbackManager = FeedbackManager(this)

        // Configurar el Toolbar como ActionBar
        setSupportActionBar(binding.toolbar)

        setupBottomNavigation()

        // Mostrar el fragment de menú por defecto
        if (savedInstanceState == null) {
            loadFragment(MenuFragment())
            supportActionBar?.title = getString(R.string.menu_title)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_home_options, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_demo -> {
                startActivity(Intent(this, DemoActivity::class.java))
                true
            }
            R.id.action_realtime_demo -> {
                startActivity(Intent(this, RealtimeDemoActivity::class.java))
                true
            }
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_help -> {
                showHelpDialog()
                true
            }
            R.id.action_about -> {
                startActivity(Intent(this, AboutActivity::class.java))
                true
            }
            R.id.action_logout -> {
                showLogoutConfirmation()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showHelpDialog() {
        AlertDialog.Builder(this)
            .setTitle("Ayuda")
            .setMessage(
                "Cómo usar la aplicación:\n\n" +
                "• Menú: Consulta los alimentos disponibles para cada comida\n" +
                "• Reservaciones: Visualiza y gestiona tus reservas\n" +
                "• Perfil: Actualiza tu información personal\n\n" +
                "Para más información, contacta al comedor universitario."
            )
            .setPositiveButton("Entendido") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro de que deseas cerrar sesión?")
            .setPositiveButton("Sí") { _, _ ->
                // Reproducir sonido de advertencia al cerrar sesión
                feedbackManager.playWarning()

                sessionManager.clearSession()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("No") { _, _ ->
                // Reproducir click al cancelar
                feedbackManager.playClick()
            }
            .show()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_menu -> {
                    loadFragment(MenuFragment())
                    supportActionBar?.title = getString(R.string.menu_title)
                    true
                }
                R.id.nav_reservations -> {
                    loadFragment(ReservationsFragment())
                    supportActionBar?.title = getString(R.string.my_reservations)
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    supportActionBar?.title = getString(R.string.profile_title)
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    override fun onDestroy() {
        super.onDestroy()
        feedbackManager.release()
    }
}
