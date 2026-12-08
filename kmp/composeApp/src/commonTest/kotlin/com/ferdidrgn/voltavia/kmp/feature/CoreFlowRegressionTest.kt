package com.ferdidrgn.voltavia.kmp.feature

import com.ferdidrgn.voltavia.kmp.core.data.OsmRoutePlannerRepository
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.domain.route.PlanDrivingRoute
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlanningFailure
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlanningResult
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlaceSearchResult
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlannerRepository
import com.ferdidrgn.voltavia.kmp.core.domain.route.estimateRouteEnergy
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.StationFilters
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.model.provinceFromTurkishAddress
import com.ferdidrgn.voltavia.kmp.core.platform.RouteHttpResponse
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDiscoveryAction
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDiscoveryState
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDiscoveryStateHolder
import com.ferdidrgn.voltavia.kmp.feature.stations.reduceStationDiscoveryState
import com.ferdidrgn.voltavia.kmp.feature.stations.domain.StationSortOrder
import com.ferdidrgn.voltavia.kmp.feature.stations.domain.discoverStations
import com.ferdidrgn.voltavia.kmp.feature.stations.domain.toggleStationFavorite
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CoreFlowRegressionTest {
    @Test
    fun discoverySearchAndFiltersKeepUnknownValuesOut() {
        val stations = listOf(
            station("fast", "Kadıköy Hızlı", city = "İstanbul", power = 150.0, distance = 3.0, connector = "CCS2"),
            station("slow", "Bursa AC", city = "Bursa", power = 22.0, distance = 1.0, connector = "Type 2"),
            station("unknown", "İstanbul Bilinmeyen", city = "İstanbul", power = null, distance = null, connector = null),
        )

        val fastInIstanbul = discoverStations(
            stations,
            StationFilters(query = "istanbul", city = "İstanbul", minimumPowerKw = 50.0, maximumDistanceKm = 5.0),
        )

        assertEquals(listOf("fast"), fastInIstanbul.map { it.id })
        assertTrue(discoverStations(stations, StationFilters(minimumPowerKw = 50.0)).none { it.id == "unknown" })
        assertTrue(discoverStations(stations, StationFilters(maximumDistanceKm = 5.0)).none { it.id == "unknown" })
    }

    @Test
    fun operatorFilterMatchesCompanyNameWithoutChangingOtherFilters() {
        val stations = listOf(
            station("zes-1", "Merkez", city = "İstanbul", power = 150.0, connector = "CCS2", operatorName = "ZES"),
            station("other-1", "Hızlı", city = "İstanbul", power = 150.0, connector = "CCS2", operatorName = "Trugo"),
            station("zes-2", "Yavaş", city = "Bursa", power = 22.0, connector = "Type 2", operatorName = "zes"),
        )

        assertEquals(
            listOf("zes-1", "zes-2"),
            discoverStations(stations, StationFilters(operatorName = "ZES")).map { it.id },
        )
        assertEquals(
            listOf("zes-1"),
            discoverStations(stations, StationFilters(operatorName = "ZES", city = "İstanbul", minimumPowerKw = 50.0)).map { it.id },
        )
    }

    @Test
    fun sortingLeavesUnknownPowerAfterKnownStations() {
        val stations = listOf(
            station("unknown", "Unknown", power = null),
            station("slow", "Slow", power = 22.0),
            station("fast", "Fast", power = 180.0),
        )

        assertEquals(
            listOf("fast", "slow", "unknown"),
            discoverStations(stations, StationFilters(), sortOrder = StationSortOrder.HighestPowerFirst).map { it.id },
        )
    }

    @Test
    fun favoriteToggleAndDiscoveryReducerAreStable() {
        val once = toggleStationFavorite(emptySet(), "station-1")
        assertEquals(setOf("station-1"), once)
        assertEquals(emptySet(), toggleStationFavorite(once, "station-1"))

        val holder = StationDiscoveryStateHolder(StationDiscoveryState())
        holder.dispatch(StationDiscoveryAction.QueryChanged("Kadıköy"))
        holder.dispatch(StationDiscoveryAction.OperatorSelected("ZES"))
        holder.dispatch(StationDiscoveryAction.RadiusSelected(15.0))
        holder.dispatch(StationDiscoveryAction.FavoritesChanged(once))
        assertEquals("Kadıköy", holder.state.value.query)
        assertEquals("ZES", holder.state.value.operatorName)
        assertEquals(15.0, holder.state.value.radiusKm)
        assertEquals(once, holder.state.value.favoriteIds)
    }

    @Test
    fun persistedFavoriteTogglesUseLatestStateAndUndoInOrder() {
        val holder = StationDiscoveryStateHolder()
        val persisted = mutableListOf<Set<String>>()
        val persist: suspend (Set<String>) -> Unit = { persisted += it }

        runSuspend { holder.toggleFavoritePersisted("station-1", persist) }
        runSuspend { holder.toggleFavoritePersisted("station-1", persist) }

        assertEquals(listOf(setOf("station-1"), emptySet()), persisted)
        assertEquals(emptySet(), holder.state.value.favoriteIds)
    }

    @Test
    fun logicalFavoriteToggleRemovesLegacyMatchedIdsAtomically() {
        val holder = StationDiscoveryStateHolder(
            StationDiscoveryState(favoriteIds = setOf("osm:node:741", "epdk:42", "epdk:99")),
        )
        val persisted = mutableListOf<Set<String>>()

        runSuspend { holder.toggleFavoritesPersisted(setOf("osm:node:741", "epdk:42")) { persisted += it } }

        assertEquals(listOf(setOf("epdk:99")), persisted)
        assertEquals(setOf("epdk:99"), holder.state.value.favoriteIds)
    }

    @Test
    fun failedFavoritePersistenceDoesNotPublishAnUnsavedChange() {
        val holder = StationDiscoveryStateHolder()
        val result = runCatching {
            runSuspend {
                holder.toggleFavoritePersisted("station-1") { error("disk unavailable") }
            }
        }

        assertTrue(result.isFailure)
        assertEquals(emptySet(), holder.state.value.favoriteIds)
    }

    @Test
    fun discoveryPreferencesRestoreValidatedRadius() {
        val restored = reduceStationDiscoveryState(
            StationDiscoveryState(),
            StationDiscoveryAction.PreferencesRestored(
                filter = "Tümü",
                operatorName = "  ZES  ",
                connector = null,
                city = null,
                district = null,
                sortMode = "Yakına göre",
                favoriteIds = emptySet(),
                radiusKm = 15.0,
            ),
        )
        assertEquals(15.0, restored.radiusKm)
        assertEquals("ZES", restored.operatorName)

        val invalid = reduceStationDiscoveryState(
            restored,
            StationDiscoveryAction.PreferencesRestored(
                filter = "Tümü",
                operatorName = "   ",
                connector = null,
                city = null,
                district = null,
                sortMode = "Yakına göre",
                favoriteIds = emptySet(),
                radiusKm = 300.0,
            ),
        )
        assertNull(invalid.radiusKm)
        assertNull(invalid.operatorName)
    }

    @Test
    fun regionSelectionIsSharedAndClearingProvinceAlsoClearsDistrict() {
        val holder = StationDiscoveryStateHolder(StationDiscoveryState())
        holder.dispatch(StationDiscoveryAction.RegionSelected("İstanbul", "Silivri"))
        assertEquals("İstanbul", holder.state.value.city)
        assertEquals("Silivri", holder.state.value.district)

        holder.dispatch(StationDiscoveryAction.RegionSelected(null, "Silivri"))
        assertNull(holder.state.value.city)
        assertNull(holder.state.value.district)
    }

    @Test
    fun addressProvinceExtractionRequiresKnownProvinceSuffix() {
        assertEquals("İstanbul", provinceFromTurkishAddress("Ali Paşa Yolu Silivri / İSTANBUL"))
        assertEquals("Şanlıurfa", provinceFromTurkishAddress("Merkez / Sanliurfa"))
        assertNull(provinceFromTurkishAddress("Merkez / İstanbul Avrupa"))
    }

    @Test
    fun routeInputIsTrimmedAndRejectedBeforeRepositoryForInvalidPairs() {
        var calls = 0
        val useCase = PlanDrivingRoute(object : RoutePlannerRepository {
            override suspend fun planDrivingRoute(origin: String, destination: String): RoutePlanningResult {
                calls++
                assertEquals("Ankara", origin)
                assertEquals("İzmir", destination)
                return RoutePlanningResult.Failure(RoutePlanningFailure.NoRoadRoute)
            }
        })

        assertEquals(RoutePlanningFailure.InvalidInput, (runSuspend { useCase("A", "İzmir") } as RoutePlanningResult.Failure).reason)
        assertEquals(RoutePlanningFailure.InvalidInput, (runSuspend { useCase("Ankara", " ankara ") } as RoutePlanningResult.Failure).reason)
        assertEquals(0, calls)
        assertEquals(
            RoutePlanningFailure.NoRoadRoute,
            (runSuspend { useCase(" Ankara ", " İzmir ") } as RoutePlanningResult.Failure).reason,
        )
        assertEquals(1, calls)
    }

    @Test
    fun routeRepositoryGeocodesSequentiallyAndReturnsValidatedGeometry() {
        val requestedUrls = mutableListOf<String>()
        val waits = mutableListOf<Long>()
        val repository = OsmRoutePlannerRepository(
            request = { url ->
                requestedUrls += url
                when (requestedUrls.size) {
                    1 -> RouteHttpResponse(200, """[{"display_name":"Istanbul, Türkiye","lat":"41.0","lon":"29.0"}]""")
                    2 -> RouteHttpResponse(200, """[{"display_name":"Ankara, Türkiye","lat":"40.0","lon":"30.0"}]""")
                    else -> RouteHttpResponse(
                        200,
                        """{"code":"Ok","routes":[{"distance":25000,"duration":1800,"geometry":{"type":"LineString","coordinates":[[29.0,41.0],[29.5,40.5],[30.0,40.0]]}}]}""",
                    )
                }
            },
            nowMillis = { 1_000L },
            wait = { waits += it },
        )

        val originCandidates = assertIs<RoutePlaceSearchResult.Found>(
            runSuspend { repository.resolvePlaceCandidates("İstanbul") },
        ).candidates
        val destinationCandidates = assertIs<RoutePlaceSearchResult.Found>(
            runSuspend { repository.resolvePlaceCandidates("Ankara") },
        ).candidates
        val result = runSuspend {
            repository.planDrivingRoute(
                "İstanbul",
                "Ankara",
                destinationCoordinate = destinationCandidates.first().coordinate,
                originCoordinate = originCandidates.first().coordinate,
            )
        }

        val route = assertIs<RoutePlanningResult.Success>(result).plan
        assertEquals(25.0, route.distanceKm)
        assertEquals(1_800.0, route.durationSeconds)
        assertEquals(listOf(29.0, 29.5, 30.0), route.geometry.map { it.longitude })
        assertEquals(listOf(1_100L), waits)
        assertEquals(3, requestedUrls.size)
        assertTrue(requestedUrls.first().contains("nominatim.openstreetmap.org"))
        assertTrue(requestedUrls.last().contains("router.project-osrm.org"))
    }

    @Test
    fun routeEnergyUsesReserveAndRejectsNonPositiveDistance() {
        val vehicle = VehicleProfile("Test EV", 80, "CCS2", 80, consumptionWhPerKm = 200, reservePercent = 20)
        val estimate = estimateRouteEnergy(100.0, vehicle)

        assertEquals(20.0, estimate?.energyNeededKwh)
        assertEquals(55, estimate?.arrivalBatteryPercent)
        assertTrue(estimate?.reserveMet == true)
        assertNull(estimateRouteEnergy(0.0, vehicle))
        assertNull(estimateRouteEnergy(Double.NaN, vehicle))
    }

    private fun station(
        id: String,
        name: String,
        city: String? = null,
        power: Double?,
        distance: Double? = 2.0,
        connector: String? = null,
        operatorName: String = "Demo operator",
    ) = ChargingStation(
        id = id,
        name = name,
        operatorName = operatorName,
        address = "Test address",
        distanceKm = distance,
        city = city,
        connectors = connector?.let { listOf(it) }.orEmpty(),
        powerKw = power,
        sourceLabel = "Test fixture",
        updatedAtLabel = "Test fixture",
        availability = AvailabilityStatus.Unknown,
    )
}

private fun <T> runSuspend(block: suspend () -> T): T {
    var result: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(resumeResult: Result<T>) {
            result = resumeResult
        }
    })
    return checkNotNull(result) { "Test block unexpectedly suspended" }.getOrThrow()
}
