package com.ferdidrgn.voltavia.kmp.core.domain.geo

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/** Great-circle distance for two valid WGS84 points; null means either point is invalid. */
fun calculateDistanceKm(
    fromLatitude: Double,
    fromLongitude: Double,
    toLatitude: Double,
    toLongitude: Double,
): Double? {
    if (!fromLatitude.isFinite() || fromLatitude !in -90.0..90.0) return null
    if (!toLatitude.isFinite() || toLatitude !in -90.0..90.0) return null
    if (!fromLongitude.isFinite() || fromLongitude !in -180.0..180.0) return null
    if (!toLongitude.isFinite() || toLongitude !in -180.0..180.0) return null

    val radiansPerDegree = PI / 180.0
    val latitudeDelta = (toLatitude - fromLatitude) * radiansPerDegree
    val longitudeDelta = (toLongitude - fromLongitude) * radiansPerDegree
    val fromLatitudeRadians = fromLatitude * radiansPerDegree
    val toLatitudeRadians = toLatitude * radiansPerDegree
    val haversine = (
        sin(latitudeDelta / 2.0) * sin(latitudeDelta / 2.0) +
            cos(fromLatitudeRadians) * cos(toLatitudeRadians) *
            sin(longitudeDelta / 2.0) * sin(longitudeDelta / 2.0)
        ).coerceIn(0.0, 1.0)

    return 6_371.0088 * 2.0 * atan2(sqrt(haversine), sqrt(1.0 - haversine))
}
