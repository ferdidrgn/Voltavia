package com.ferdidrgn.voltavia.kmp.core.domain.map

/** A validated tap result decoded from one rendered map feature. */
sealed interface StationMapFeatureSelection {
    data class Station(val id: String) : StationMapFeatureSelection
    data class Cluster(val stationIds: List<String>) : StationMapFeatureSelection
    data object None : StationMapFeatureSelection
}

/**
 * Resolves feature metadata before it crosses the map/UI boundary.
 * Cluster features deliberately never become fake station IDs such as `__cluster__`.
 */
fun resolveStationMapFeatureSelection(
    stationId: String?,
    stationIds: List<String>,
    clusterCount: Int?,
): StationMapFeatureSelection {
    if (clusterCount != null && clusterCount > 1) {
        val validIds = stationIds.asSequence()
            .map(String::trim)
            .filter { it.isNotEmpty() && it != "__cluster__" }
            .distinct()
            .toList()
        return if (validIds.size > 1) StationMapFeatureSelection.Cluster(validIds)
        else StationMapFeatureSelection.None
    }

    val id = stationId?.trim()?.takeIf { it.isNotEmpty() && it != "__cluster__" }
        ?: return StationMapFeatureSelection.None
    return StationMapFeatureSelection.Station(id)
}
