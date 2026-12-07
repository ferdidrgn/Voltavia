package com.ferdidrgn.voltavia.kmp.core.model

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin

/** A map render group. A group with more than one id is a zoomable map cluster. */
data class MapStationCluster(
    val stationIds: List<String>,
    val latitude: Double,
    val longitude: Double,
    val sourceLabel: String,
) {
    val count: Int get() = stationIds.size
}

data class MapStationSourceCounts(
    val epdk: Int,
    val osm: Int,
    val combined: Int,
    val other: Int,
)

/** True when a station has coordinates the map renderer can project. */
fun isMapStationMappable(station: ChargingStation): Boolean {
    val latitude = station.latitude ?: return false
    val longitude = station.longitude ?: return false
    return latitude.isFinite() && latitude in -90.0..90.0 &&
        longitude.isFinite() && longitude in -180.0..180.0
}

/** Counts mutually exclusive source groups for records that can be rendered on the map. */
fun countMapStationSources(stations: List<ChargingStation>): MapStationSourceCounts {
    var epdk = 0
    var osm = 0
    var combined = 0
    var other = 0
    stations.filter(::isMapStationMappable).forEach { station ->
        when (station.sourceLabel.mapSourceKind()) {
            "epdk" -> epdk++
            "osm" -> osm++
            "volt" -> combined++
            else -> other++
        }
    }
    return MapStationSourceCounts(epdk = epdk, osm = osm, combined = combined, other = other)
}

/**
 * Groups nearby stations in screen-pixel cells at the current map zoom. This keeps
 * the station catalogue intact and only changes its map representation.
 */
fun clusterStationsForMap(
    stations: List<ChargingStation>,
    zoom: Double,
    selectedStationId: String? = null,
    cellSizePixels: Double = 56.0,
): List<MapStationCluster> {
    require(cellSizePixels.isFinite() && cellSizePixels > 0.0)
    val integerZoom = floor(zoom.coerceIn(0.0, 22.0)).toInt()
    val worldSize = 512.0 * (1 shl integerZoom)
    val cells = linkedMapOf<Pair<Long, Long>, MutableList<ChargingStation>>()
    val unclustered = mutableListOf<ChargingStation>()

    stations.forEach { station ->
        if (!isMapStationMappable(station)) return@forEach
        val latitude = station.latitude!!
        val longitude = station.longitude!!

        if (station.id == selectedStationId) {
            unclustered += station
            return@forEach
        }

        val mercatorLatitude = latitude.coerceIn(-85.05112878, 85.05112878) * PI / 180.0
        val worldX = (longitude + 180.0) / 360.0 * worldSize
        val worldY = (0.5 - ln((1.0 + sin(mercatorLatitude)) / (1.0 - sin(mercatorLatitude))) / (4.0 * PI)) * worldSize
        val cell = floor(worldX / cellSizePixels).toLong() to floor(worldY / cellSizePixels).toLong()
        cells.getOrPut(cell) { mutableListOf() } += station
    }

    return buildList {
        unclustered.forEach { station ->
            add(station.toMapStationCluster())
        }
        cells.values.forEach { members ->
            val latitude = members.mapNotNull { it.latitude }.average()
            val longitude = members.mapNotNull { it.longitude }.average()
            val sources = members.map { it.sourceLabel.mapSourceKind() }.distinct()
            add(
                MapStationCluster(
                    stationIds = members.map { it.id },
                    latitude = latitude,
                    longitude = longitude,
                    sourceLabel = sources.singleOrNull() ?: "mixed",
                ),
            )
        }
    }
}

/**
 * Resolves a tap that MapLibre did not match to a rendered layer feature.
 * The distance is bounded to the visible marker's approximate screen radius;
 * near-ties are rejected so dense stations are never guessed incorrectly.
 */
fun nearestMapClusterForTap(
    clusters: List<MapStationCluster>,
    latitude: Double,
    longitude: Double,
    zoom: Double,
    maxDistanceDp: Double = 26.0,
    ambiguityDistanceDp: Double = 4.0,
): MapStationCluster? {
    if (!latitude.isFinite() || latitude !in -90.0..90.0 ||
        !longitude.isFinite() || longitude !in -180.0..180.0 ||
        !zoom.isFinite() || !maxDistanceDp.isFinite() || maxDistanceDp <= 0.0 ||
        !ambiguityDistanceDp.isFinite() || ambiguityDistanceDp < 0.0
    ) return null

    val metersPerDp = 40_075_016.686 * kotlin.math.cos(latitude * PI / 180.0) /
        (512.0 * (2.0.pow(zoom.coerceIn(0.0, 22.0))))
    if (!metersPerDp.isFinite() || metersPerDp <= 0.0) return null
    val maxDistanceMeters = maxDistanceDp * metersPerDp
    val ambiguityMeters = ambiguityDistanceDp * metersPerDp
    val nearby = clusters.asSequence()
        .filter { it.latitude.isFinite() && it.latitude in -90.0..90.0 && it.longitude.isFinite() && it.longitude in -180.0..180.0 }
        .map { cluster -> cluster to distanceMeters(latitude, longitude, cluster.latitude, cluster.longitude) }
        .filter { (_, distance) -> distance <= maxDistanceMeters }
        .sortedBy { it.second }
        .take(2)
        .toList()
    val nearest = nearby.firstOrNull() ?: return null
    val second = nearby.getOrNull(1)
    if (second != null && second.second - nearest.second <= ambiguityMeters) return null
    return nearest.first
}

private fun distanceMeters(latA: Double, lonA: Double, latB: Double, lonB: Double): Double {
    val dLat = (latB - latA) * PI / 180.0
    val dLon = (lonB - lonA) * PI / 180.0
    val a = (kotlin.math.sin(dLat / 2.0).let { it * it } +
        kotlin.math.cos(latA * PI / 180.0) * kotlin.math.cos(latB * PI / 180.0) *
        kotlin.math.sin(dLon / 2.0).let { it * it }).coerceIn(0.0, 1.0)
    return 6_371_008.8 * 2.0 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1.0 - a))
}

private fun ChargingStation.toMapStationCluster() = MapStationCluster(
    stationIds = listOf(id),
    latitude = latitude!!,
    longitude = longitude!!,
    sourceLabel = sourceLabel.mapSourceKind(),
)

private fun String.mapSourceKind(): String = when {
    contains("+", ignoreCase = true) -> "volt"
    contains("OpenStreetMap", ignoreCase = true) -> "osm"
    contains("EPDK", ignoreCase = true) -> "epdk"
    else -> "other"
}
