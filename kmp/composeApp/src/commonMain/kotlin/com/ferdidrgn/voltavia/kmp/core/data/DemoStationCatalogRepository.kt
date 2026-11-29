package com.ferdidrgn.voltavia.kmp.core.data

import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogSnapshot

/** Explicit demo adapter; replace only after a licensed provider is selected. */
class DemoStationCatalogRepository : StationCatalogRepository {
    override suspend fun loadSnapshot() = StationCatalogSnapshot(
        stations = DemoStations.all,
        sourceLabel = "Demo katalog · canlı değil",
        isDemoData = true,
    )
}
