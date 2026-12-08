package com.ferdidrgn.voltavia.kmp.core.model

/** Small local-only station summary for restoring an OSM favorite without claiming live status. */
data class FavoriteStationSnapshot(
    val id: String,
    val name: String,
    val operatorName: String,
    val address: String,
    val city: String?,
    val district: String?,
    val connectors: List<String>,
    val powerKw: Double?,
    val latitude: Double,
    val longitude: Double,
    val capturedAtEpochMillis: Long,
) {
    fun asStation(): ChargingStation = ChargingStation(
        id = id,
        name = name,
        operatorName = operatorName,
        address = address,
        distanceKm = null,
        city = city,
        district = district,
        connectors = connectors,
        powerKw = powerKw,
        pricePerKwh = null,
        availability = AvailabilityStatus.Unknown,
        sourceLabel = "Kaydedilmiş OpenStreetMap · çevrimdışı kopya",
        updatedAtLabel = "Cihazda saklanan kopya · güncellik doğrulanmıyor",
        latitude = latitude,
        longitude = longitude,
        connectorsFact = connectors.takeIf { it.isNotEmpty() }?.let {
            StationFact(it, "Kaydedilmiş OpenStreetMap · kaynak zamanı bilinmiyor", null, DataConfidence.CommunityReported)
        },
        powerFact = powerKw?.let {
            StationFact(it, "Kaydedilmiş OpenStreetMap · kaynak zamanı bilinmiyor", null, DataConfidence.CommunityReported)
        },
    )
}

fun ChargingStation.toFavoriteSnapshot(capturedAtEpochMillis: Long): FavoriteStationSnapshot? {
    if (!id.startsWith("osm:") || latitude == null || longitude == null) return null
    return FavoriteStationSnapshot(
        id = id,
        name = name.take(120),
        operatorName = operatorName.take(120),
        address = address.take(240),
        city = city?.take(80),
        district = district?.take(80),
        connectors = connectors.take(8).map { it.take(40) },
        powerKw = powerKw,
        latitude = latitude,
        longitude = longitude,
        capturedAtEpochMillis = capturedAtEpochMillis,
    )
}
