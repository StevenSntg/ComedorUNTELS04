package pe.edu.untels.comedoruntels04.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Gestor de ubicación GPS para verificar que el estudiante esté en el campus
 * SEMANA 9: Hardware, sonido y manejo de GPS
 */
class LocationManager(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    companion object {
        // Coordenadas del campus UNTELS (Villa El Salvador)
        const val CAMPUS_LATITUDE = -12.214148
        const val CAMPUS_LONGITUDE = -76.932961

        // Coordenadas del Comedor UNTELS (ajustar si es diferente)
        const val COMEDOR_LATITUDE = -12.214148
        const val COMEDOR_LONGITUDE = -76.932961

        // Radio del campus en metros (500 metros para dar margen)
        private const val CAMPUS_RADIUS_METERS = 500.0

        // Radio del comedor en metros (100 metros para reservas)
        const val COMEDOR_RADIUS_METERS = 100.0

        // Permisos de ubicación
        val LOCATION_PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    /**
     * Verifica si los permisos de ubicación están concedidos
     */
    fun hasLocationPermissions(): Boolean {
        return LOCATION_PERMISSIONS.all { permission ->
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Obtiene la ubicación actual del dispositivo
     */
    suspend fun getCurrentLocation(): Location? {
        if (!hasLocationPermissions()) {
            throw SecurityException("Permisos de ubicación no concedidos")
        }

        return suspendCancellableCoroutine { continuation ->
            try {
                val cancellationTokenSource = CancellationTokenSource()

                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.token
                ).addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(location)
                    } else {
                        continuation.resumeWithException(
                            Exception("No se pudo obtener la ubicación")
                        )
                    }
                }.addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }

                continuation.invokeOnCancellation {
                    cancellationTokenSource.cancel()
                }
            } catch (e: SecurityException) {
                continuation.resumeWithException(e)
            }
        }
    }

    /**
     * Verifica si el estudiante está dentro del campus
     */
    suspend fun isInCampus(): Boolean {
        try {
            val currentLocation = getCurrentLocation() ?: return false
            val distance = calculateDistance(
                currentLocation.latitude,
                currentLocation.longitude,
                CAMPUS_LATITUDE,
                CAMPUS_LONGITUDE
            )
            return distance <= CAMPUS_RADIUS_METERS
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    /**
     * Obtiene la distancia al campus en metros
     */
    suspend fun getDistanceToCampus(): Double? {
        return try {
            val currentLocation = getCurrentLocation() ?: return null
            calculateDistance(
                currentLocation.latitude,
                currentLocation.longitude,
                CAMPUS_LATITUDE,
                CAMPUS_LONGITUDE
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Calcula la distancia entre dos puntos geográficos usando la fórmula de Haversine
     * @return distancia en metros
     */
    private fun calculateDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadiusKm = 6371.0

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadiusKm * c * 1000 // Convertir a metros
    }

    /**
     * Verifica si el estudiante está cerca del comedor (dentro de 100m)
     */
    suspend fun isNearComedor(): Boolean {
        return try {
            val currentLocation = getCurrentLocation() ?: return false
            val distance = calculateDistance(
                currentLocation.latitude,
                currentLocation.longitude,
                COMEDOR_LATITUDE,
                COMEDOR_LONGITUDE
            )
            return distance <= COMEDOR_RADIUS_METERS
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Obtiene la distancia al comedor en metros
     */
    suspend fun getDistanceToComedor(): Double? {
        return try {
            val currentLocation = getCurrentLocation() ?: return null
            calculateDistance(
                currentLocation.latitude,
                currentLocation.longitude,
                COMEDOR_LATITUDE,
                COMEDOR_LONGITUDE
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Obtiene un mensaje descriptivo de la distancia al campus
     */
    suspend fun getDistanceMessage(): String {
        return try {
            val distance = getDistanceToCampus()
            if (distance == null) {
                "No se pudo obtener tu ubicación"
            } else if (distance < 1000) {
                // Mostrar en metros si es menos de 1 km
                "Estás a ${distance.toInt()} metros del campus UNTELS"
            } else {
                // Mostrar en kilómetros
                val distanceKm = distance / 1000
                "Estás a ${String.format("%.2f", distanceKm)} km del campus UNTELS"
            }
        } catch (e: Exception) {
            "Error al obtener ubicación: ${e.message}"
        }
    }

    /**
     * Formatea la distancia para mostrar al usuario
     */
    fun formatDistance(distanceMeters: Double): String {
        return if (distanceMeters < 1000) {
            "${distanceMeters.toInt()} m"
        } else {
            String.format("%.1f km", distanceMeters / 1000)
        }
    }
}
