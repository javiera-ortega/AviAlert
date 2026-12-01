package com.avialert.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/** Recurso nativo 2: ubicacion (GPS). Nunca consulta la ubicacion si el permiso no fue concedido. */
@Singleton
class UbicacionProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun tienePermiso(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun obtenerActual(): Result<Pair<Double, Double>> {
        if (!tienePermiso()) return Result.failure(SecurityException("Permiso de ubicación no concedido"))
        return suspendCancellableCoroutine { continuacion ->
            val cancelacion = CancellationTokenSource()
            continuacion.invokeOnCancellation { cancelacion.cancel() }
            LocationServices.getFusedLocationProviderClient(context)
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancelacion.token)
                .addOnSuccessListener { ubicacion ->
                    continuacion.resume(
                        if (ubicacion != null) Result.success(ubicacion.latitude to ubicacion.longitude)
                        else Result.failure(IllegalStateException("No se pudo determinar la ubicación. Activa el GPS."))
                    )
                }
                .addOnFailureListener { error -> continuacion.resume(Result.failure(error)) }
        }
    }

    /**
     * Geocodificacion inversa: convierte latitud/longitud en una direccion legible
     * (ej: "Av. Vicuna Mackenna 1234, Melipilla, Region Metropolitana").
     * Usa el Geocoder de Android (gratis, sin API key). Devuelve null si no hay internet
     * o si el dispositivo no tiene servicio de geocodificacion.
     */
    suspend fun obtenerDireccion(latitud: Double, longitud: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        val resultados: List<Address> = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { continuacion ->
                    geocoder.getFromLocation(latitud, longitud, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(direcciones: MutableList<Address>) = continuacion.resume(direcciones)
                        override fun onError(mensaje: String?) = continuacion.resume(emptyList())
                    })
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitud, longitud, 1) ?: emptyList()
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
        return resultados.firstOrNull()?.let { formatear(it) }
    }

    private fun formatear(a: Address): String {
        val lineaCompleta = a.getAddressLine(0)
        if (!lineaCompleta.isNullOrBlank()) return lineaCompleta.take(200)
        val calle = listOfNotNull(a.thoroughfare, a.subThoroughfare).joinToString(" ").ifBlank { null }
        return listOfNotNull(calle, a.locality, a.adminArea).joinToString(", ").take(200)
    }
}
