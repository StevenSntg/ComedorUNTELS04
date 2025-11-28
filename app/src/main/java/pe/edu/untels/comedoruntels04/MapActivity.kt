package pe.edu.untels.comedoruntels04

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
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
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import kotlinx.coroutines.launch
import pe.edu.untels.comedoruntels04.databinding.ActivityMapBinding
import pe.edu.untels.comedoruntels04.utils.LocationManager

/**
 * Activity que muestra el mapa con la ubicación del comedor UNTELS
 * Implementa Google Maps, ubicación del usuario y cálculo de distancia
 */
class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapBinding
    private lateinit var locationManager: LocationManager
    private var googleMap: GoogleMap? = null

    // Coordenadas del Comedor UNTELS
    private val comedorLocation = LatLng(
        LocationManager.COMEDOR_LATITUDE,
        LocationManager.COMEDOR_LONGITUDE
    )

    // Launcher para solicitar permisos de ubicación
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
            enableMyLocation()
            updateDistanceToComedor()
        } else {
            Toast.makeText(
                this,
                "Permisos de ubicación denegados. No se puede mostrar tu ubicación.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationManager = LocationManager(this)

        setupMap()
        setupListeners()
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    private fun setupListeners() {
        // Botón de volver
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Botón de mi ubicación
        binding.fabMyLocation.setOnClickListener {
            centerOnMyLocation()
        }

        // Botón de direcciones (abre Google Maps)
        binding.btnGetDirections.setOnClickListener {
            openGoogleMapsDirections()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Configurar el mapa
        googleMap?.apply {
            uiSettings.isZoomControlsEnabled = true
            uiSettings.isCompassEnabled = true
            uiSettings.isMyLocationButtonEnabled = false // Usamos nuestro botón personalizado

            // Agregar marcador del comedor
            addMarker(
                MarkerOptions()
                    .position(comedorLocation)
                    .title("Comedor Universitario UNTELS")
                    .snippet("Av. Bolívar s/n - Villa El Salvador")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
            )

            // Centrar cámara en el comedor con zoom
            moveCamera(CameraUpdateFactory.newLatLngZoom(comedorLocation, 15f))
        }

        // Verificar permisos y habilitar ubicación
        checkLocationPermissions()
    }

    private fun checkLocationPermissions() {
        if (locationManager.hasLocationPermissions()) {
            enableMyLocation()
            updateDistanceToComedor()
        } else {
            // Solicitar permisos
            locationPermissionLauncher.launch(LocationManager.LOCATION_PERMISSIONS)
        }
    }

    private fun enableMyLocation() {
        try {
            if (locationManager.hasLocationPermissions()) {
                googleMap?.isMyLocationEnabled = true
            }
        } catch (e: SecurityException) {
            Toast.makeText(this, "Error al habilitar ubicación: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun centerOnMyLocation() {
        if (!locationManager.hasLocationPermissions()) {
            Toast.makeText(this, "Permisos de ubicación no concedidos", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val location = locationManager.getCurrentLocation()
                location?.let {
                    val myLocation = LatLng(it.latitude, it.longitude)

                    // Centrar cámara en mi ubicación
                    googleMap?.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(myLocation, 16f)
                    )

                    // Dibujar línea entre mi ubicación y el comedor
                    drawRouteToComedor(myLocation)

                    updateDistanceToComedor()
                } ?: run {
                    Toast.makeText(
                        this@MapActivity,
                        "No se pudo obtener tu ubicación",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MapActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun drawRouteToComedor(myLocation: LatLng) {
        googleMap?.addPolyline(
            PolylineOptions()
                .add(myLocation, comedorLocation)
                .color(ContextCompat.getColor(this, R.color.primary))
                .width(8f)
        )
    }

    private fun updateDistanceToComedor() {
        lifecycleScope.launch {
            try {
                val distance = locationManager.getDistanceToComedor()
                distance?.let {
                    val formattedDistance = locationManager.formatDistance(it)
                    binding.tvDistance.text = "Estás a $formattedDistance del comedor"

                    // Verificar si está cerca
                    if (it <= LocationManager.COMEDOR_RADIUS_METERS) {
                        binding.tvDistance.text = "✓ Estás en el comedor ($formattedDistance)"
                        binding.tvDistance.setTextColor(
                            ContextCompat.getColor(this@MapActivity, R.color.success)
                        )
                    }
                } ?: run {
                    binding.tvDistance.text = "No se pudo calcular la distancia"
                }
            } catch (e: Exception) {
                binding.tvDistance.text = "Error al calcular distancia"
            }
        }
    }

    private fun openGoogleMapsDirections() {
        // Crear intent para abrir Google Maps con direcciones
        val uri = Uri.parse(
            "google.navigation:q=${LocationManager.COMEDOR_LATITUDE},${LocationManager.COMEDOR_LONGITUDE}"
        )
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }

        // Verificar si Google Maps está instalado
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            // Si no está instalado, abrir en el navegador
            val browserUri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1&destination=${LocationManager.COMEDOR_LATITUDE},${LocationManager.COMEDOR_LONGITUDE}"
            )
            startActivity(Intent(Intent.ACTION_VIEW, browserUri))
        }
    }
}
