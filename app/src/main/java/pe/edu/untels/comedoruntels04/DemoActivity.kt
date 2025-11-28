package pe.edu.untels.comedoruntels04

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.databinding.ActivityDemoBinding
import pe.edu.untels.comedoruntels04.utils.BackgroundTaskScheduler
import pe.edu.untels.comedoruntels04.utils.FeedbackManager
import pe.edu.untels.comedoruntels04.utils.LocationManager
import pe.edu.untels.comedoruntels04.utils.SessionManager

/**
 * Activity de demostración para probar todas las funcionalidades implementadas
 * Semanas 9, 10 y 11
 */
class DemoActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityDemoBinding
    private lateinit var feedbackManager: FeedbackManager
    private lateinit var locationManager: LocationManager
    private lateinit var sessionManager: SessionManager
    private var googleMap: GoogleMap? = null

    // Coordenadas del campus UNTELS
    private val campusLocation = LatLng(-12.204389, -76.940750)

    // Launcher para pedir permisos de ubicación
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.entries.all { it.value }
        if (granted) {
            checkLocation()
        } else {
            Toast.makeText(this, "Permisos de ubicación denegados", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        initializeManagers()
        setupButtons()
        displayTasksInfo()
    }

    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Demo - Funcionalidades"
    }

    private fun initializeManagers() {
        feedbackManager = FeedbackManager(this)
        locationManager = LocationManager(this)
        sessionManager = SessionManager(this)

        // Inicializar mapa
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    private fun setupButtons() {
        // SEMANA 9: Sonido y Vibración
        binding.btnTestSuccess.setOnClickListener {
            feedbackManager.playSuccess()
            showMessage("✅ Reproduciendo feedback de éxito")
        }

        binding.btnTestError.setOnClickListener {
            feedbackManager.playError()
            showMessage("❌ Reproduciendo feedback de error")
        }

        binding.btnTestClick.setOnClickListener {
            feedbackManager.playClick()
            showMessage("👆 Vibración de click")
        }

        binding.btnTestWarning.setOnClickListener {
            feedbackManager.playWarning()
            showMessage("⚠️ Reproduciendo feedback de advertencia")
        }

        // SEMANA 9: GPS
        binding.btnCheckLocation.setOnClickListener {
            if (hasLocationPermissions()) {
                checkLocation()
            } else {
                requestLocationPermissions()
            }
        }

        // SEMANA 10: WorkManager
        binding.btnScheduleTasks.setOnClickListener {
            val studentCode = sessionManager.getStudentCode() ?: "2020100000"
            BackgroundTaskScheduler.scheduleAllTasks(this, studentCode)
            showMessage("📅 Tareas programadas correctamente")
            displayTasksInfo()
        }

        binding.btnCancelTasks.setOnClickListener {
            BackgroundTaskScheduler.cancelAllTasks(this)
            showMessage("🚫 Tareas canceladas")
            displayTasksInfo()
        }

        binding.btnSyncNow.setOnClickListener {
            BackgroundTaskScheduler.syncMenuNow(this)
            showMessage("🔄 Sincronización inmediata iniciada")
        }

        // Configuración actual
        binding.btnShowSettings.setOnClickListener {
            showCurrentSettings()
        }
    }

    private fun hasLocationPermissions(): Boolean {
        return LocationManager.LOCATION_PERMISSIONS.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestLocationPermissions() {
        locationPermissionLauncher.launch(LocationManager.LOCATION_PERMISSIONS)
    }

    private fun checkLocation() {
        binding.tvLocationStatus.text = "Obteniendo ubicación..."

        lifecycleScope.launch {
            try {
                val currentLocation = locationManager.getCurrentLocation()
                val message = locationManager.getDistanceMessage()
                binding.tvLocationStatus.text = "📍 $message"

                // Mostrar mapa si se obtuvo la ubicación
                if (currentLocation != null) {
                    binding.cardMap.visibility = View.VISIBLE
                    showLocationOnMap(LatLng(currentLocation.latitude, currentLocation.longitude))
                }

                feedbackManager.playSuccess()
            } catch (e: Exception) {
                binding.tvLocationStatus.text = "❌ Error: ${e.message}"
                feedbackManager.playError()
            }
        }
    }

    private fun displayTasksInfo() {
        val info = BackgroundTaskScheduler.getTasksInfo(this)
        binding.tvTasksInfo.text = "Estado de tareas:\n$info"
    }

    private fun showCurrentSettings() {
        val settings = """
            📱 Configuración Actual:

            Notificaciones: ${if (SettingsActivity.isNotificationsEnabled(this)) "✅" else "❌"}
            Sonido: ${if (SettingsActivity.isSoundEnabled(this)) "✅" else "❌"}
            Vibración: ${if (SettingsActivity.isVibrationEnabled(this)) "✅" else "❌"}
            GPS: ${if (SettingsActivity.isLocationEnabled(this)) "✅" else "❌"}
            Auto Sync: ${if (SettingsActivity.isAutoSyncEnabled(this)) "✅" else "❌"}
        """.trimIndent()

        binding.tvSettingsInfo.text = settings
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Configurar el mapa
        googleMap?.apply {
            uiSettings.isZoomControlsEnabled = true
            uiSettings.isCompassEnabled = true

            // Agregar marcador del campus
            addMarker(
                MarkerOptions()
                    .position(campusLocation)
                    .title("Campus UNTELS")
                    .snippet("Universidad Nacional Tecnológica de Lima Sur")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
            )

            // Centrar cámara en el campus
            moveCamera(CameraUpdateFactory.newLatLngZoom(campusLocation, 15f))
        }
    }

    private fun showLocationOnMap(userLocation: LatLng) {
        googleMap?.apply {
            // Limpiar marcadores anteriores del usuario
            clear()

            // Agregar marcador del campus
            addMarker(
                MarkerOptions()
                    .position(campusLocation)
                    .title("Campus UNTELS")
                    .snippet("Universidad Nacional Tecnológica de Lima Sur")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
            )

            // Agregar marcador de ubicación actual
            addMarker(
                MarkerOptions()
                    .position(userLocation)
                    .title("Tu Ubicación")
                    .snippet("Ubicación actual")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
            )

            // Dibujar línea entre ubicaciones
            addPolyline(
                PolylineOptions()
                    .add(userLocation, campusLocation)
                    .width(5f)
                    .color(Color.parseColor("#667EEA"))
                    .geodesic(true)
            )

            // Ajustar cámara para mostrar ambos puntos
            val bounds = LatLngBounds.Builder()
                .include(userLocation)
                .include(campusLocation)
                .build()

            val padding = 100 // Padding en píxeles
            animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        feedbackManager.release()
    }
}
