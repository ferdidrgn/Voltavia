package com.ferdidrgn.voltavia.kmp.core.model

enum class AvailabilityStatus {
    Available,
    Busy,
    Offline,
    Unknown,
}

enum class DataConfidence { Verified, RegulatorPublished, OperatorReported, CommunityReported, Unverified }
enum class LiveState { Live, Cached, Stale, Unknown }

/** Provenance travels with each mutable fact so conflicting or old data is never silently trusted. */
data class StationFact<T>(
    val value: T,
    val source: String,
    val updatedAtEpochMillis: Long?,
    val confidence: DataConfidence,
) {
    fun liveState(nowEpochMillis: Long, maxAgeMillis: Long): LiveState {
        val updated = updatedAtEpochMillis ?: return LiveState.Unknown
        if (nowEpochMillis < updated) return LiveState.Unknown
        return if (nowEpochMillis - updated <= maxAgeMillis) LiveState.Live else LiveState.Stale
    }
}

/** Station shape shared by the discovery and detail screens. */
data class ChargingStation(
    val id: String,
    val name: String,
    val operatorName: String,
    val address: String,
    val distanceKm: Double?,
    /** Source-provided city/district used for regional search; unknown stays null. */
    val city: String? = null,
    val district: String? = null,
    /** Empty means connector information is not provided by the source. */
    val connectors: List<String>,
    /** Null means the source did not provide a verified power value. */
    val powerKw: Double?,
    /** TRY/kWh; null means there is no verified tariff in the current data source. */
    val pricePerKwh: Double? = null,
    val availability: AvailabilityStatus = AvailabilityStatus.Unknown,
    /** e.g. "Demo veri · canlı değil" or a named regulator/operator source. */
    val sourceLabel: String,
    /** Human-readable update time; use "Güncelleme zamanı bilinmiyor" when absent. */
    val updatedAtLabel: String,
    /** WGS84 coordinates, nullable until the data source supplies a verified location. */
    val latitude: Double? = null,
    val longitude: Double? = null,
    /** A verified deep link supplied by an operator adapter; null means no redirect is configured. */
    val operatorAppUri: String? = null,
    val connectorsFact: StationFact<List<String>>? = null,
    val powerFact: StationFact<Double>? = null,
    val availabilityFact: StationFact<AvailabilityStatus>? = null,
    val priceFact: StationFact<Double>? = null,
) {
    init {
        require(distanceKm == null || (distanceKm.isFinite() && distanceKm >= 0.0)) { "distanceKm must be null or finite and non-negative" }
        require(powerKw == null || (powerKw.isFinite() && powerKw > 0.0)) {
            "powerKw must be null or finite and positive"
        }
        require(pricePerKwh == null || (pricePerKwh.isFinite() && pricePerKwh >= 0.0)) {
            "pricePerKwh must be null or finite and non-negative"
        }
        require((latitude == null) == (longitude == null)) { "Coordinates must be both known or both unknown" }
        require(latitude == null || (latitude.isFinite() && latitude in -90.0..90.0)) {
            "latitude must be null or within WGS84 bounds"
        }
        require(longitude == null || (longitude.isFinite() && longitude in -180.0..180.0)) {
            "longitude must be null or within WGS84 bounds"
        }
        require(powerFact == null || powerFact.value == powerKw) { "powerFact must describe powerKw" }
        require(connectorsFact == null || connectorsFact.value == connectors) {
            "connectorsFact must describe connectors"
        }
        require(availabilityFact == null || availabilityFact.value == availability) {
            "availabilityFact must describe availability"
        }
        require(priceFact == null || priceFact.value == pricePerKwh) { "priceFact must describe pricePerKwh" }
    }
}

data class StationFilters(
    val query: String = "",
    val operatorName: String? = null,
    val city: String? = null,
    val district: String? = null,
    val connector: String? = null,
    val compatibleConnector: String? = null,
    val minimumPowerKw: Double? = null,
    val maximumPricePerKwh: Double? = null,
    val maximumDistanceKm: Double? = null,
    val status: AvailabilityStatus? = null,
    val favoritesOnly: Boolean = false,
)
