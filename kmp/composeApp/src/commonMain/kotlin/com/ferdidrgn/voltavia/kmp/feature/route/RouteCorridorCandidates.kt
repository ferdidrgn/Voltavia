package com.ferdidrgn.voltavia.kmp.feature.route

import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A coordinate-backed station near the route polyline, ordered by its approximate progress.
 * These values describe proximity to sampled geometry, never road detour or charging suitability.
 */
data class RouteCorridorStationCandidate(
    val station: ChargingStation,
    val approximateDistanceFromRouteKm: Double,
    val approximateProgressAlongRouteKm: Double,
)

/**
 * Finds stations within a radius of the supplied route geometry and orders them along the line.
 *
 * Uses a local equirectangular projection for point-to-segment distance and haversine segment
 * lengths to estimate progress. Results are approximate, depend on the provider's sampled geometry,
 * and do not measure road detour, route time, energy, availability, or whether a stop is advisable.
 * Stations with missing coordinates are omitted. Invalid radii and unusable geometries return empty.
 */
fun findRouteCorridorStationCandidates(
    route: DrivingRoutePlan,
    stations: List<ChargingStation>,
    corridorRadiusKm: Double,
): List<RouteCorridorStationCandidate> {
    if (!corridorRadiusKm.isFinite() || corridorRadiusKm <= 0.0 || route.geometry.size < 2) return emptyList()

    val segments = buildSegments(route.geometry)
    if (segments.isEmpty() || segments.sumOf { it.lengthKm } <= 1e-9) return emptyList()

    return stations.mapNotNull { station ->
        val latitude = station.latitude ?: return@mapNotNull null
        val longitude = station.longitude ?: return@mapNotNull null
        if (!latitude.isFinite() || latitude !in -90.0..90.0 ||
            !longitude.isFinite() || longitude !in -180.0..180.0
        ) return@mapNotNull null

        var nearestDistanceSquaredKm = Double.POSITIVE_INFINITY
        var progressAtNearestKm = 0.0
        segments.forEach { segment ->
            val px = toRadians(shortestLongitudeDelta(segment.startLongitude, longitude)) * segment.xScaleKmPerRadian
            val py = toRadians(latitude - segment.startLatitude) * EARTH_RADIUS_KM
            val fraction = if (segment.projectedLengthSquaredKm <= DEGENERATE_SEGMENT_SQUARED_KM) {
                0.0
            } else {
                ((px * segment.deltaXKm + py * segment.deltaYKm) / segment.projectedLengthSquaredKm).coerceIn(0.0, 1.0)
            }
            val dx = px - fraction * segment.deltaXKm
            val dy = py - fraction * segment.deltaYKm
            val distanceSquared = dx * dx + dy * dy
            if (distanceSquared < nearestDistanceSquaredKm) {
                nearestDistanceSquaredKm = distanceSquared
                progressAtNearestKm = segment.progressBeforeKm + segment.lengthKm * fraction
            }
        }

        if (nearestDistanceSquaredKm <= corridorRadiusKm * corridorRadiusKm) {
            RouteCorridorStationCandidate(
                station = station,
                approximateDistanceFromRouteKm = sqrt(nearestDistanceSquaredKm),
                approximateProgressAlongRouteKm = progressAtNearestKm,
            )
        } else {
            null
        }
    }
        .sortedWith(
            compareBy<RouteCorridorStationCandidate> { it.approximateProgressAlongRouteKm }
                .thenBy { it.approximateDistanceFromRouteKm }
                .thenBy { it.station.id },
        )
        .distinctBy { it.station.id }
}

private data class RouteSegment(
    val startLatitude: Double,
    val startLongitude: Double,
    val endLatitude: Double,
    val endLongitude: Double,
    val progressBeforeKm: Double,
    val lengthKm: Double,
    val xScaleKmPerRadian: Double,
    val deltaXKm: Double,
    val deltaYKm: Double,
    val projectedLengthSquaredKm: Double,
)

private fun buildSegments(geometry: List<GeoCoordinate>): List<RouteSegment> {
    val result = ArrayList<RouteSegment>(geometry.size - 1)
    var progressKm = 0.0
    geometry.zipWithNext().forEach { (start, end) ->
        val lengthKm = haversineKm(start.latitude, start.longitude, end.latitude, end.longitude)
        if (lengthKm.isFinite()) {
            val xScaleKmPerRadian = EARTH_RADIUS_KM * cos(toRadians((start.latitude + end.latitude) / 2.0))
            val deltaXKm = toRadians(shortestLongitudeDelta(start.longitude, end.longitude)) * xScaleKmPerRadian
            val deltaYKm = toRadians(end.latitude - start.latitude) * EARTH_RADIUS_KM
            result += RouteSegment(
                startLatitude = start.latitude,
                startLongitude = start.longitude,
                endLatitude = end.latitude,
                endLongitude = end.longitude,
                progressBeforeKm = progressKm,
                lengthKm = lengthKm,
                xScaleKmPerRadian = xScaleKmPerRadian,
                deltaXKm = deltaXKm,
                deltaYKm = deltaYKm,
                projectedLengthSquaredKm = deltaXKm * deltaXKm + deltaYKm * deltaYKm,
            )
            progressKm += lengthKm
        }
    }
    return result
}

private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val lat1Radians = toRadians(lat1)
    val lat2Radians = toRadians(lat2)
    val deltaLat = lat2Radians - lat1Radians
    val deltaLon = toRadians(shortestLongitudeDelta(lon1, lon2))
    val a = sin(deltaLat / 2.0) * sin(deltaLat / 2.0) +
        cos(lat1Radians) * cos(lat2Radians) * sin(deltaLon / 2.0) * sin(deltaLon / 2.0)
    return 2.0 * EARTH_RADIUS_KM * kotlin.math.asin(sqrt(a.coerceIn(0.0, 1.0)))
}

private fun toRadians(degrees: Double): Double = degrees * PI / 180.0

private fun shortestLongitudeDelta(from: Double, to: Double): Double =
    ((to - from + 540.0) % 360.0) - 180.0

private const val EARTH_RADIUS_KM = 6_371.0088
private const val DEGENERATE_SEGMENT_SQUARED_KM = 1e-18
