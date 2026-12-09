package com.ferdidrgn.voltavia.kmp.feature.stations.domain

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** A validated WGS84 point, normally supplied by a foreground location fix. */
data class StationCoordinate(val latitude: Double, val longitude: Double) {
    val isValid: Boolean
        get() = latitude.isFinite() && latitude in -90.0..90.0 &&
            longitude.isFinite() && longitude in -180.0..180.0
}

/** A station and its approximate straight-line distance from the user. */
data class StationProximity(
    val station: ChargingStation,
    val straightLineDistanceKm: Double?,
)

/**
 * Ranks stations by straight-line WGS84 distance from a device coordinate.
 *
 * This is not driving distance, travel time, a route, or a claim of station suitability.
 * If the coordinate is absent/invalid, stations retain their incoming order and have no
 * calculated distance. Stations without source coordinates sort last when location is valid.
 */
fun rankStationsByDistanceFromUser(
    stations: List<ChargingStation>,
    userLocation: StationCoordinate?,
): List<StationProximity> {
    val location = userLocation?.takeIf { it.isValid }
    if (location == null) return stations.map { StationProximity(it, null) }

    return stations.map { station ->
        val stationLocation = station.latitude?.let { latitude ->
            station.longitude?.let { longitude -> StationCoordinate(latitude, longitude) }
        }?.takeIf { it.isValid }
        StationProximity(
            station = station,
            straightLineDistanceKm = stationLocation?.let {
                haversineDistanceKm(location.latitude, location.longitude, it.latitude, it.longitude)
            },
        )
    }.sortedWith(
        compareBy<StationProximity> { it.straightLineDistanceKm == null }
            .thenBy { it.straightLineDistanceKm }
            .thenBy { it.station.name.lowercase() }
            .thenBy { it.station.id },
    )
}

private fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val latitude1 = radians(lat1)
    val latitude2 = radians(lat2)
    val deltaLatitude = latitude2 - latitude1
    val deltaLongitude = radians(((lon2 - lon1 + 540.0) % 360.0) - 180.0)
    val sinLatitude = sin(deltaLatitude / 2.0)
    val sinLongitude = sin(deltaLongitude / 2.0)
    val a = sinLatitude * sinLatitude + cos(latitude1) * cos(latitude2) * sinLongitude * sinLongitude
    return 2.0 * EARTH_RADIUS_KM * asin(sqrt(a.coerceIn(0.0, 1.0)))
}

private fun radians(degrees: Double): Double = degrees * PI / 180.0

private const val EARTH_RADIUS_KM = 6_371.0088
