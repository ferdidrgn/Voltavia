package com.ferdidrgn.voltavia.kmp.core.domain.analytics

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import kotlin.test.Test
import kotlin.test.assertEquals

class StationInsightScopeTest {
    private val stations = listOf(
        station("a", "CCS2", "Type 2"),
        station("b", "Type 2"),
        station("c", "GB/T"),
        station("d", "CCS 2"),
        station("e", "CCS-2"),
    )

    @Test
    fun catalogScopeKeepsAllCatalogStations() {
        assertEquals(listOf("a", "b", "c", "d", "e"), filterStationInsights(stations, emptySet(), "CCS2", StationInsightScope.Catalog).map { it.id })
    }

    @Test
    fun favoritesScopeUsesFavoriteIdsAndIgnoresStaleIds() {
        assertEquals(listOf("b"), filterStationInsights(stations, setOf("b", "missing"), "CCS2", StationInsightScope.Favorites).map { it.id })
    }

    @Test
    fun vehicleScopeMatchesConnectorWithoutInventingUnknownCompatibility() {
        assertEquals(listOf("a", "d", "e"), filterStationInsights(stations, emptySet(), "ccs2", StationInsightScope.VehicleCompatible).map { it.id })
    }

    private fun station(id: String, vararg connectors: String) = ChargingStation(
        id = id,
        name = id,
        operatorName = "Operator",
        address = "Address",
        distanceKm = null,
        connectors = connectors.toList(),
        powerKw = null,
        sourceLabel = "Fixture",
        updatedAtLabel = "Unknown",
    )
}
