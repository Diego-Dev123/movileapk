package com.dogo.klotinecommercemvvm.data.dataSource.local

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.dogo.klotinecommercemvvm.domain.model.DeviceLocation
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class DeviceLocationDataSourceImpl(private val context: Context) : DeviceLocationDataSource {

    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(context) }

    override fun hasPermission(): Boolean =
        isGranted(Manifest.permission.ACCESS_FINE_LOCATION) || isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)

    override fun hasPrecisePermission(): Boolean = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)

    override fun isLocationEnabled(): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return LocationManagerCompat.isLocationEnabled(manager)
    }

    @SuppressLint("MissingPermission") // el permiso se comprueba con hasPermission() justo antes
    override suspend fun getCurrentLocation(): DeviceLocation? {
        if (!hasPermission()) return null
        val precise = hasPrecisePermission()
        val tokenSource = CancellationTokenSource()
        return try {
            // con permiso aproximado se pide precisión equilibrada: alta precisión no está disponible
            val priority = if (precise) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
            // una posición de hace segundos y precisa sirve igual que una nueva y llega al instante
            // (el GPS puede tardar varios segundos en entregar una lectura nueva)
            val recent = runCatching { fusedClient.lastLocation.await() }.getOrNull()?.takeIf { it.isFreshAndPrecise() }
            val location = recent ?: withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
                fusedClient.getCurrentLocation(priority, tokenSource.token).await()
            } ?: fusedClient.lastLocation.await()
            location?.let {
                val accuracy = if (it.hasAccuracy()) it.accuracy else null
                DeviceLocation(
                    point = GeoPoint(it.latitude, it.longitude),
                    accuracyMeters = accuracy,
                    isApproximate = !precise || (accuracy != null && accuracy > APPROXIMATE_ACCURACY_M)
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo obtener la ubicación: ${e.javaClass.simpleName}")
            null
        } finally {
            tokenSource.cancel()
        }
    }

    private fun android.location.Location.isFreshAndPrecise(): Boolean {
        val ageMs = (android.os.SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos) / 1_000_000
        return ageMs in 0..RECENT_LOCATION_MAX_AGE_MS && hasAccuracy() && accuracy <= RECENT_LOCATION_MAX_ACCURACY_M
    }

    private fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private companion object {
        const val TAG = "DeviceLocation"
        const val LOCATION_TIMEOUT_MS = 15_000L
        const val RECENT_LOCATION_MAX_AGE_MS = 60_000L
        const val RECENT_LOCATION_MAX_ACCURACY_M = 50f
        // más allá de esto el punto no sirve para ubicar una casa: se pide al usuario ajustar el marcador
        const val APPROXIMATE_ACCURACY_M = 150f
    }
}
