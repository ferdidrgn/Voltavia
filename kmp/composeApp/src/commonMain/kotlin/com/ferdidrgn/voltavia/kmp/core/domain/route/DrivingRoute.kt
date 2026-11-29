package com.ferdidrgn.voltavia.kmp.core.domain.route

data class GeoCoordinate(val latitude: Double, val longitude: Double) {
    init {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)
    }
}

data class DrivingRoutePlan(
    val originLabel: String,
    val destinationLabel: String,
    val origin: GeoCoordinate,
    val destination: GeoCoordinate,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val geometry: List<GeoCoordinate>,
    val provider: String,
    val calculatedAtEpochMillis: Long,
) {
    init {
        require(distanceMeters.isFinite() && distanceMeters > 0.0)
        require(durationSeconds.isFinite() && durationSeconds > 0.0)
        require(geometry.size >= 2)
    }

    val distanceKm: Double get() = distanceMeters / 1_000.0
}

enum class RoutePlanningFailure {
    InvalidInput,
    OriginNotFound,
    DestinationNotFound,
    NoRoadRoute,
    RateLimited,
    UnsupportedPlatform,
    NetworkUnavailable,
    InvalidProviderResponse,
}

sealed interface RoutePlanningResult {
    data class Success(val plan: DrivingRoutePlan) : RoutePlanningResult
    data class Failure(val reason: RoutePlanningFailure) : RoutePlanningResult
}

interface RoutePlannerRepository {
    suspend fun planDrivingRoute(origin: String, destination: String): RoutePlanningResult
}

class PlanDrivingRoute(private val repository: RoutePlannerRepository) {
    suspend operator fun invoke(origin: String, destination: String): RoutePlanningResult {
        val cleanOrigin = origin.trim()
        val cleanDestination = destination.trim()
        if (cleanOrigin.length !in 2..120 || cleanDestination.length !in 2..120 ||
            cleanOrigin.equals(cleanDestination, ignoreCase = true)
        ) {
            return RoutePlanningResult.Failure(RoutePlanningFailure.InvalidInput)
        }
        return repository.planDrivingRoute(cleanOrigin, cleanDestination)
    }
}
