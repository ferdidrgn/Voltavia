package com.ferdidrgn.voltavia.kmp.core.domain.stations

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation

/** Data provenance travels with the catalogue so screens do not imply a live provider. */
data class StationCatalogSnapshot(
    val stations: List<ChargingStation>,
    val sourceLabel: String,
    val isDemoData: Boolean,
    val fetchedAtEpochMillis: Long? = null,
    val notice: String? = null,
    val isLoading: Boolean = false,
    val loadFailed: Boolean = false,
)

/** Replaceable boundary for operator, regulator, community, and local-cache adapters. */
interface StationCatalogRepository {
    suspend fun loadSnapshot(): StationCatalogSnapshot
}
