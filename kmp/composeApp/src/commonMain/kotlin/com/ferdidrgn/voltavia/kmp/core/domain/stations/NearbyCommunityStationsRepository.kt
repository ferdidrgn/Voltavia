package com.ferdidrgn.voltavia.kmp.core.domain.stations

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation

/** A short-lived community-data result; it never replaces the packaged EPDK snapshot. */
data class NearbyCommunityStations(
    val stations: List<ChargingStation>,
    val sourceTimestamp: String?,
    val duplicateCount: Int,
    val skippedRecordCount: Int = 0,
)

interface NearbyCommunityStationsRepository {
    suspend fun loadNearby(latitude: Double, longitude: Double, radiusKm: Double): NearbyCommunityStations
}
