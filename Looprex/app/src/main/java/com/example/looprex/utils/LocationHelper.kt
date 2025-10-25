package com.example.looprex.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.IOException
import kotlin.coroutines.resume

data class AddressFromLocation(
    val street: String,
    val number: String,
    val comuna: String,
    val region: String
)

class LocationHelper(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    /**
     * Obtiene la ubicación actual del dispositivo
     */
    suspend fun getCurrentLocation(): Location? = suspendCancellableCoroutine { continuation ->
        if (!hasLocationPermission()) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }

        try {
            val cancellationTokenSource = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { location ->
                continuation.resume(location)
            }.addOnFailureListener {
                continuation.resume(null)
            }

            continuation.invokeOnCancellation {
                cancellationTokenSource.cancel()
            }
        } catch (e: SecurityException) {
            continuation.resume(null)
        }
    }

    /**
     * Convierte coordenadas en dirección usando Geocoder
     */
    fun getAddressFromLocation(location: Location): AddressFromLocation? {
        val geocoder = Geocoder(context, java.util.Locale("es", "CL"))

        return try {
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)

            if (addresses != null && addresses.isNotEmpty()) {
                val address = addresses[0]

                // Extraer datos de la dirección
                val street = address.thoroughfare ?: "Calle desconocida"
                val number = address.subThoroughfare ?: "S/N"
                val comuna = address.locality ?: address.subAdminArea ?: "Comuna desconocida"
                val region = address.adminArea ?: "Región desconocida"

                AddressFromLocation(
                    street = street,
                    number = number,
                    comuna = comuna,
                    region = region
                )
            } else {
                null
            }
        } catch (e: IOException) {
            null
        }
    }

    /**
     * Verifica si la app tiene permisos de ubicación
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }
}