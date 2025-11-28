package pe.edu.untels.comedoruntels04

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import pe.edu.untels.comedoruntels04.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var preferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar toolbar correctamente
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Configurar el click del botón de navegación
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        preferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        loadSettings()
        setupListeners()
    }

    private fun loadSettings() {
        binding.switchNotifications.isChecked = preferences.getBoolean(KEY_NOTIFICATIONS, true)
        binding.switchReminders.isChecked = preferences.getBoolean(KEY_REMINDERS, true)
        binding.switchSound.isChecked = preferences.getBoolean(KEY_SOUND, true)
        binding.switchVibration.isChecked = preferences.getBoolean(KEY_VIBRATION, true)
        binding.switchLocation.isChecked = preferences.getBoolean(KEY_LOCATION, false)
        binding.switchAutoSync.isChecked = preferences.getBoolean(KEY_AUTO_SYNC, true)
    }

    private fun setupListeners() {
        // Notificaciones
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            savePreference(KEY_NOTIFICATIONS, isChecked)
            if (!isChecked) {
                binding.switchReminders.isChecked = false
            }
            showFeedback("Notificaciones ${if (isChecked) "activadas" else "desactivadas"}")
        }

        // Recordatorios
        binding.switchReminders.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && !binding.switchNotifications.isChecked) {
                binding.switchReminders.isChecked = false
                Toast.makeText(this, "Activa las notificaciones primero", Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }
            savePreference(KEY_REMINDERS, isChecked)
            showFeedback("Recordatorios ${if (isChecked) "activados" else "desactivados"}")
        }

        // Sonido
        binding.switchSound.setOnCheckedChangeListener { _, isChecked ->
            savePreference(KEY_SOUND, isChecked)
            showFeedback("Sonido ${if (isChecked) "activado" else "desactivado"}")
        }

        // Vibración
        binding.switchVibration.setOnCheckedChangeListener { _, isChecked ->
            savePreference(KEY_VIBRATION, isChecked)
            showFeedback("Vibración ${if (isChecked) "activada" else "desactivada"}")
        }

        // Ubicación
        binding.switchLocation.setOnCheckedChangeListener { _, isChecked ->
            savePreference(KEY_LOCATION, isChecked)
            if (isChecked) {
                Toast.makeText(
                    this,
                    "La app verificará tu ubicación al hacer reservas",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // Sincronización automática
        binding.switchAutoSync.setOnCheckedChangeListener { _, isChecked ->
            savePreference(KEY_AUTO_SYNC, isChecked)
            showFeedback("Sincronización automática ${if (isChecked) "activada" else "desactivada"}")
        }
    }

    private fun savePreference(key: String, value: Boolean) {
        preferences.edit().putBoolean(key, value).apply()
    }

    private fun showFeedback(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    companion object {
        const val PREFS_NAME = "app_settings"
        const val KEY_NOTIFICATIONS = "notifications_enabled"
        const val KEY_REMINDERS = "reminders_enabled"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_VIBRATION = "vibration_enabled"
        const val KEY_LOCATION = "location_enabled"
        const val KEY_AUTO_SYNC = "auto_sync_enabled"

        fun isNotificationsEnabled(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_NOTIFICATIONS, true)
        }

        fun isSoundEnabled(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_SOUND, true)
        }

        fun isVibrationEnabled(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_VIBRATION, true)
        }

        fun isLocationEnabled(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_LOCATION, false)
        }

        fun isAutoSyncEnabled(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_SYNC, true)
        }
    }
}
