package com.ferdidrgn.voltavia.kmp.core.domain.analytics

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.domain.stations.areConnectorsCompatible

/** Scopes dashboard catalog analysis to data the user can verify in the app. */
enum class StationInsightScope {
    Catalog,
    Favorites,
    VehicleCompatible,
}

fun filterStationInsights(
    stations: List<ChargingStation>,
    favoriteIds: Set<String>,
    vehicleConnector: String,
    scope: StationInsightScope,
): List<ChargingStation> = when (scope) {
    StationInsightScope.Catalog -> stations
    StationInsightScope.Favorites -> stations.filter { it.id in favoriteIds }
    StationInsightScope.VehicleCompatible -> stations.filter { station ->
        station.connectors.any { areConnectorsCompatible(it, vehicleConnector) }
    }
}
