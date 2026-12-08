package com.ferdidrgn.voltavia.kmp.core.domain.stations

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation

/** Data provenance travels with the catalogue so screens do not imply a live provider. */
data class StationCatalogSnapshot(
    val stations: List<ChargingStation>,
    val sourceLabel: String,
    val isDemoData: Boolean,
    val fetchedAtEpochMillis: Long? = null,
    val notice: String? = null,
    /** Non-null when an online refresh failed; the notice explains which prior source is still shown. */
    val refreshWarning: String? = null,
    /** Earliest time a throttled online refresh may be attempted again. */
    val refreshRetryAfterEpochMillis: Long? = null,
    val isLoading: Boolean = false,
    val loadFailed: Boolean = false,
)

/** Replaceable boundary for operator, regulator, community, and local-cache adapters. */
interface StationCatalogRepository {
    suspend fun loadSnapshot(): StationCatalogSnapshot

    /** Explicit user refresh; offline and snapshot-only repositories keep their normal behavior. */
    suspend fun refreshSnapshot(): StationCatalogSnapshot = loadSnapshot()
}
