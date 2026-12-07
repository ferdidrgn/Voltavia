package com.ferdidrgn.voltavia.kmp.feature.stations.domain

import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.StationFilters
import com.ferdidrgn.voltavia.kmp.core.domain.stations.normalizeConnector

enum class StationSortOrder { NearestFirst, HighestPowerFirst }

/** Pure discovery use case shared by map and list surfaces. */
fun discoverStations(
    stations: List<ChargingStation>,
    filters: StationFilters,
    favoriteIds: Set<String> = emptySet(),
    sortOrder: StationSortOrder = StationSortOrder.NearestFirst,
): List<ChargingStation> {
    val query = normalize(filters.query)
    val filtered = stations.filter { station ->
        // Search across the same business concepts the station directory uses:
        // station, operator, address, city, and district. City and district are
        // separate source fields so a user can find a region even when the
        // source address omits it.
        val searchable = normalize(
            listOfNotNull(
                station.name,
                station.operatorName,
                station.address,
                station.city,
                station.district,
            ).joinToString(" "),
        )
        val connectorMatches = filters.connector == null || station.connectors.any {
            normalizeConnector(it) == normalizeConnector(filters.connector)
        }
        val cityMatches = filters.city == null || normalize(station.city.orEmpty()) == normalize(filters.city)
        val districtMatches = filters.district == null || normalize(station.district.orEmpty()) == normalize(filters.district)
        val compatibleMatches = filters.compatibleConnector == null || station.connectors.any {
            normalizeConnector(it) == normalizeConnector(filters.compatibleConnector)
        }
        // Unknown power is never treated as meeting a minimum-power filter.
        val powerMatches = filters.minimumPowerKw == null ||
            (station.powerKw != null && station.powerKw >= filters.minimumPowerKw)
        // An unknown tariff never passes a price ceiling.
        val priceMatches = filters.maximumPricePerKwh == null ||
            (station.pricePerKwh != null && station.pricePerKwh <= filters.maximumPricePerKwh)
        // A radius is only meaningful when distance is known. Unknown locations
        // must not appear inside a user's selected radius by assumption.
        val distanceMatches = filters.maximumDistanceKm == null ||
            (station.distanceKm != null && station.distanceKm <= filters.maximumDistanceKm)
        val statusMatches = filters.status == null || station.availability == filters.status
        val favoriteMatches = !filters.favoritesOnly || station.id in favoriteIds
        val operatorMatches = filters.operatorName == null ||
            normalize(station.operatorName) == normalize(filters.operatorName)
        (query.isBlank() || searchable.contains(query)) && cityMatches && districtMatches &&
            connectorMatches && compatibleMatches && powerMatches && priceMatches && distanceMatches &&
            statusMatches && favoriteMatches && operatorMatches
    }
    return when (sortOrder) {
        StationSortOrder.NearestFirst -> filtered.sortedWith(compareBy<ChargingStation> { it.distanceKm == null }.thenBy { it.distanceKm })
        // Keep unknown power values after known values instead of presenting them as the fastest.
        StationSortOrder.HighestPowerFirst -> filtered.sortedByDescending {
            it.powerKw ?: Double.NEGATIVE_INFINITY
        }
    }
}

fun toggleStationFavorite(favoriteIds: Set<String>, stationId: String): Set<String> =
    if (stationId in favoriteIds) favoriteIds - stationId else favoriteIds + stationId

private fun normalize(value: String): String = value.replace('İ', 'i').lowercase()
    .replace('ı', 'i').replace('ş', 's').replace('ğ', 'g')
    .replace('ü', 'u').replace('ö', 'o').replace('ç', 'c').trim()
