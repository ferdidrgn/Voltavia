package com.ferdidrgn.voltavia.kmp.core.data

import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlaceCandidate
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlaceSearchResult
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlannerRepository
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlanningFailure
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlanningResult
import com.ferdidrgn.voltavia.kmp.core.platform.RoutingPlatformUnavailableException
import com.ferdidrgn.voltavia.kmp.core.platform.currentEpochMillis
import com.ferdidrgn.voltavia.kmp.core.platform.requestRouteHttp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** One-shot, explicit place search and route request for the Android prototype. */
class OsmRoutePlannerRepository(
    private val request: suspend (String) -> com.ferdidrgn.voltavia.kmp.core.platform.RouteHttpResponse = ::requestRouteHttp,
    private val nowMillis: () -> Long = ::currentEpochMillis,
    private val wait: suspend (Long) -> Unit = ::delay,
) : RoutePlannerRepository {
    private val requestMutex = Mutex()
    private val geocodeCache = mutableMapOf<String, List<RoutePlaceCandidate>>()
    private var lastGeocodeRequestAt = 0L
    private var lastRouteRequestAt: Long? = null

    override suspend fun planDrivingRoute(origin: String, destination: String): RoutePlanningResult =
        planDrivingRoute(origin, destination, null)

    override suspend fun planDrivingRoute(
        origin: String,
        destination: String,
        destinationCoordinate: GeoCoordinate?,
        originCoordinate: GeoCoordinate?,
    ): RoutePlanningResult =
        requestMutex.withLock {
            try {
                // Route planning accepts only coordinates already selected by the user,
                // the device location, or a station marker. Never silently route to
                // Nominatim's first text match.
                val originPoint = originCoordinate
                    ?: return@withLock RoutePlanningResult.Failure(RoutePlanningFailure.InvalidInput)
                val destinationPoint = destinationCoordinate
                    ?: return@withLock RoutePlanningResult.Failure(RoutePlanningFailure.InvalidInput)
                val previousRouteRequestAt = lastRouteRequestAt
                val routeWaitMillis = previousRouteRequestAt?.let {
                    MIN_ROUTE_REQUEST_INTERVAL_MILLIS - (nowMillis() - it)
                } ?: 0L
                if (routeWaitMillis > 0) wait(routeWaitMillis)
                val routeUrl = buildString {
                    append(OSRM_ROUTE_ENDPOINT)
                    append("/route/v1/driving/")
                    append(originPoint.longitude)
                    append(',')
                    append(originPoint.latitude)
                    append(';')
                    append(destinationPoint.longitude)
                    append(',')
                    append(destinationPoint.latitude)
                    append("?overview=full&geometries=geojson&steps=false")
                }
                lastRouteRequestAt = nowMillis()
                val response = request(routeUrl)
                if (response.statusCode == 429) {
                    return@withLock RoutePlanningResult.Failure(RoutePlanningFailure.RateLimited)
                }
                if (response.statusCode !in 200..299) {
                    return@withLock RoutePlanningResult.Failure(RoutePlanningFailure.NetworkUnavailable)
                }
                val root = Json.parseToJsonElement(response.body).jsonObject
                if (root["code"]?.jsonPrimitive?.content != "Ok") {
                    return@withLock RoutePlanningResult.Failure(RoutePlanningFailure.NoRoadRoute)
                }
                val route = root["routes"]?.jsonArray?.firstOrNull()?.jsonObject
                    ?: return@withLock RoutePlanningResult.Failure(RoutePlanningFailure.NoRoadRoute)
                val distanceMeters = route["distance"]?.jsonPrimitive?.content?.toDoubleOrNull()
                val durationSeconds = route["duration"]?.jsonPrimitive?.content?.toDoubleOrNull()
                val coordinates = route["geometry"]?.jsonObject?.get("coordinates")?.jsonArray
                    ?.mapNotNull { coordinate ->
                        val values = coordinate.jsonArray
                        val longitude = values.getOrNull(0)?.jsonPrimitive?.content?.toDoubleOrNull()
                        val latitude = values.getOrNull(1)?.jsonPrimitive?.content?.toDoubleOrNull()
                        if (latitude == null || longitude == null) null
                        else runCatching { GeoCoordinate(latitude, longitude) }.getOrNull()
                    }
                    .orEmpty()
                if (distanceMeters == null || !distanceMeters.isFinite() || distanceMeters <= 0.0 ||
                    durationSeconds == null || !durationSeconds.isFinite() || durationSeconds <= 0.0 || coordinates.size < 2
                ) {
                    return@withLock RoutePlanningResult.Failure(RoutePlanningFailure.InvalidProviderResponse)
                }
                RoutePlanningResult.Success(
                    DrivingRoutePlan(
                        originLabel = origin,
                        destinationLabel = destination,
                        origin = originPoint,
                        destination = destinationPoint,
                        distanceMeters = distanceMeters,
                        durationSeconds = durationSeconds,
                        geometry = sampleGeometry(coordinates),
                        provider = "OpenStreetMap · OSRM demo",
                        calculatedAtEpochMillis = nowMillis(),
                    ),
                )
            } catch (_: RoutingPlatformUnavailableException) {
                RoutePlanningResult.Failure(RoutePlanningFailure.UnsupportedPlatform)
            } catch (_: RouteProviderRateLimitedException) {
                RoutePlanningResult.Failure(RoutePlanningFailure.RateLimited)
            } catch (_: RouteProviderNetworkException) {
                RoutePlanningResult.Failure(RoutePlanningFailure.NetworkUnavailable)
            } catch (_: SerializationException) {
                RoutePlanningResult.Failure(RoutePlanningFailure.InvalidProviderResponse)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                RoutePlanningResult.Failure(RoutePlanningFailure.NetworkUnavailable)
            }
        }

    override suspend fun resolvePlaceCandidates(query: String): RoutePlaceSearchResult =
        requestMutex.withLock {
            try {
                val candidates = geocodeCandidates(query)
                if (candidates.isEmpty()) RoutePlaceSearchResult.Failure(RoutePlanningFailure.PlaceNotFound)
                else RoutePlaceSearchResult.Found(candidates)
            } catch (_: RoutingPlatformUnavailableException) {
                RoutePlaceSearchResult.Failure(RoutePlanningFailure.UnsupportedPlatform)
            } catch (_: RouteProviderRateLimitedException) {
                RoutePlaceSearchResult.Failure(RoutePlanningFailure.RateLimited)
            } catch (_: RouteProviderNetworkException) {
                RoutePlaceSearchResult.Failure(RoutePlanningFailure.NetworkUnavailable)
            } catch (_: SerializationException) {
                RoutePlaceSearchResult.Failure(RoutePlanningFailure.InvalidProviderResponse)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                RoutePlaceSearchResult.Failure(RoutePlanningFailure.NetworkUnavailable)
            }
        }

    private suspend fun geocodeCandidates(place: String): List<RoutePlaceCandidate> {
        val cacheKey = place.trim().lowercase()
        geocodeCache[cacheKey]?.let { return it }
        val remainingDelay = MIN_GEOCODE_INTERVAL_MILLIS - (nowMillis() - lastGeocodeRequestAt)
        if (lastGeocodeRequestAt > 0 && remainingDelay > 0) wait(remainingDelay)
        val url = "$NOMINATIM_SEARCH_ENDPOINT?format=jsonv2&limit=5&q=${encodeQuery(place)}"
        lastGeocodeRequestAt = nowMillis()
        val response = request(url)
        if (response.statusCode == 429) throw RouteProviderRateLimitedException()
        if (response.statusCode !in 200..299) throw RouteProviderNetworkException()
        val candidates = Json.parseToJsonElement(response.body).jsonArray.mapNotNull { row ->
            val item = row.jsonObject
            val displayName = item["display_name"]?.jsonPrimitive?.content?.trim()?.takeIf { it.isNotEmpty() }
                ?: return@mapNotNull null
            val latitude = item["lat"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: return@mapNotNull null
            val longitude = item["lon"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: return@mapNotNull null
            val coordinate = runCatching { GeoCoordinate(latitude, longitude) }.getOrNull() ?: return@mapNotNull null
            RoutePlaceCandidate(displayName, coordinate)
        }.distinctBy { it.coordinate }.take(MAX_GEOCODE_CANDIDATES)
        if (geocodeCache.size >= MAX_GEOCODE_CACHE_SIZE) geocodeCache.clear()
        geocodeCache[cacheKey] = candidates
        return candidates
    }

    private fun encodeQuery(value: String): String = buildString {
        value.encodeToByteArray().forEach { byte ->
            val code = byte.toInt() and 0xFF
            if (code in 'a'.code..'z'.code || code in 'A'.code..'Z'.code ||
                code in '0'.code..'9'.code || code == '-'.code || code == '.'.code ||
                code == '_'.code || code == '~'.code
            ) append(code.toChar())
            else {
                append('%')
                append(HEX[code ushr 4])
                append(HEX[code and 0x0F])
            }
        }
    }

    private fun sampleGeometry(points: List<GeoCoordinate>): List<GeoCoordinate> {
        if (points.size <= MAX_ROUTE_COORDINATES) return points
        val lastIndex = points.lastIndex
        return (0 until MAX_ROUTE_COORDINATES).map { index ->
            val sourceIndex = (index.toDouble() * lastIndex / (MAX_ROUTE_COORDINATES - 1)).toInt()
            points[sourceIndex]
        }
    }

    private class RouteProviderRateLimitedException : Exception()
    private class RouteProviderNetworkException : Exception()

    private companion object {
        const val NOMINATIM_SEARCH_ENDPOINT = "https://nominatim.openstreetmap.org/search"
        const val OSRM_ROUTE_ENDPOINT = "https://router.project-osrm.org"
        const val MIN_GEOCODE_INTERVAL_MILLIS = 1_100L
        const val MIN_ROUTE_REQUEST_INTERVAL_MILLIS = 1_100L
        const val MAX_GEOCODE_CACHE_SIZE = 100
        const val MAX_GEOCODE_CANDIDATES = 5
        const val MAX_ROUTE_COORDINATES = 1_000
        const val HEX = "0123456789ABCDEF"
    }
}
