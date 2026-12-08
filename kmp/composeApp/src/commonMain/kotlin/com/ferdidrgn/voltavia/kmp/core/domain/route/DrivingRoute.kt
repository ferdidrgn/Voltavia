package com.ferdidrgn.voltavia.kmp.core.domain.route

data class GeoCoordinate(val latitude: Double, val longitude: Double) {
    init {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)
    }
}

data class RoutePlaceCandidate(
    val displayName: String,
    val coordinate: GeoCoordinate,
)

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

/** Prevents a saved geometry from being shown beside edited or differently selected places. */
fun DrivingRoutePlan.matchesInputs(
    originLabel: String,
    destinationLabel: String,
    originCoordinate: GeoCoordinate?,
    destinationCoordinate: GeoCoordinate?,
): Boolean =
    this.originLabel == originLabel.trim() &&
        this.destinationLabel == destinationLabel.trim() &&
        originCoordinate == origin &&
        destinationCoordinate == destination

enum class RoutePlanningFailure {
    InvalidInput,
    PlaceNotFound,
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

sealed interface RoutePlaceSearchResult {
    data class Found(val candidates: List<RoutePlaceCandidate>) : RoutePlaceSearchResult
    data class Failure(val reason: RoutePlanningFailure) : RoutePlaceSearchResult
}

interface RoutePlannerRepository {
    suspend fun planDrivingRoute(origin: String, destination: String): RoutePlanningResult

    suspend fun resolvePlaceCandidates(query: String): RoutePlaceSearchResult =
        RoutePlaceSearchResult.Failure(RoutePlanningFailure.UnsupportedPlatform)

    suspend fun planDrivingRoute(
        origin: String,
        destination: String,
        destinationCoordinate: GeoCoordinate?,
        originCoordinate: GeoCoordinate? = null,
    ): RoutePlanningResult = planDrivingRoute(origin, destination)
}

class ResolveRoutePlaceCandidates(private val repository: RoutePlannerRepository) {
    suspend operator fun invoke(query: String): RoutePlaceSearchResult {
        val cleanQuery = query.trim()
        if (cleanQuery.length !in 2..120) {
            return RoutePlaceSearchResult.Failure(RoutePlanningFailure.InvalidInput)
        }
        return repository.resolvePlaceCandidates(cleanQuery)
    }
}

class PlanDrivingRoute(private val repository: RoutePlannerRepository) {
    suspend operator fun invoke(
        origin: String,
        destination: String,
        destinationCoordinate: GeoCoordinate? = null,
        originCoordinate: GeoCoordinate? = null,
    ): RoutePlanningResult {
        val cleanOrigin = origin.trim()
        val cleanDestination = destination.trim()
        if (cleanOrigin.length !in 2..120 || cleanDestination.length !in 2..120 ||
            cleanOrigin.equals(cleanDestination, ignoreCase = true)
        ) {
            return RoutePlanningResult.Failure(RoutePlanningFailure.InvalidInput)
        }
        return repository.planDrivingRoute(cleanOrigin, cleanDestination, destinationCoordinate, originCoordinate)
    }
}
