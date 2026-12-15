package pe.edu.unap.ayniquest.data

import android.annotation.SuppressLint
import android.content.Context
import android.os.SystemClock
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import pe.edu.unap.ayniquest.model.LocationFix
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class DevicePosition(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val elapsedNanos: Long
) {
    fun toFix() = LocationFix(
        latitude, longitude, accuracy,
        (SystemClock.elapsedRealtimeNanos() - elapsedNanos) / 1_000_000
    )
}

class LocationService(context: Context) {
    private val client = LocationServices.getFusedLocationProviderClient(context)

    /** Se llama únicamente después de comprobar el permiso; no rastrea en segundo plano. */
    @SuppressLint("MissingPermission")
    suspend fun currentPosition(): DevicePosition? = suspendCancellableCoroutine { continuation ->
        val token = CancellationTokenSource()
        continuation.invokeOnCancellation { token.cancel() }
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, token.token)
            .addOnSuccessListener { location ->
                if (continuation.isActive) continuation.resume(location?.let {
                    DevicePosition(it.latitude, it.longitude,
                        if (it.hasAccuracy()) it.accuracy else Float.POSITIVE_INFINITY,
                        it.elapsedRealtimeNanos)
                })
            }
            .addOnFailureListener { error ->
                if (continuation.isActive) continuation.resumeWithException(error)
            }
    }
}
