package pe.edu.unap.ayniquest.model

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class LocationFix(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val ageMillis: Long
)

sealed interface MissionResult {
    data object Correct : MissionResult
    data object Wrong : MissionResult
    data object AlreadyCompleted : MissionResult
    data object NeedLocation : MissionResult
    data object InaccurateLocation : MissionResult
    data object StaleLocation : MissionResult
    data class TooFar(val meters: Int) : MissionResult
}

/** Reglas independientes de Android: se pueden comprobar con pruebas unitarias. */
object MissionRules {
    const val VISIT_RADIUS_METERS = 150
    const val MAX_ACCURACY_METERS = 100
    const val MAX_AGE_MILLIS = 120_000L

    fun evaluate(
        place: TouristPlace,
        answer: Int,
        progress: ExplorerProgress,
        location: LocationFix?
    ): MissionResult {
        val mission = place.mission ?: return MissionResult.Wrong
        val point = place.point
        if (place.id in progress.completedIds) return MissionResult.AlreadyCompleted
        if (answer !in mission.options.indices) return MissionResult.Wrong
        if (!progress.demoMode) {
            val fix = location ?: return MissionResult.NeedLocation
            if (!fix.latitude.isFinite() || !fix.longitude.isFinite() ||
                fix.latitude !in -90.0..90.0 || fix.longitude !in -180.0..180.0 ||
                !fix.accuracyMeters.isFinite() || fix.accuracyMeters < 0 ||
                fix.accuracyMeters > MAX_ACCURACY_METERS
            ) return MissionResult.InaccurateLocation
            if (fix.ageMillis !in 0..MAX_AGE_MILLIS) return MissionResult.StaleLocation
            val meters = distanceMeters(fix.latitude, fix.longitude, point.latitude, point.longitude)
            if (meters > VISIT_RADIUS_METERS) return MissionResult.TooFar(meters.toInt())
        }
        return if (answer == mission.correctIndex) MissionResult.Correct else MissionResult.Wrong
    }

    fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val radians = Math.PI / 180
        val deltaLat = (lat2 - lat1) * radians
        val deltaLon = (lon2 - lon1) * radians
        val a = sin(deltaLat / 2) * sin(deltaLat / 2) +
            cos(lat1 * radians) * cos(lat2 * radians) * sin(deltaLon / 2) * sin(deltaLon / 2)
        return 6_371_000 * 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }
}
