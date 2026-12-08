package com.ferdidrgn.voltavia.kmp.core.domain.stations

import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StationFavoriteAliasTest {
    @Test
    fun equalRegulatorMatchesUseStableIdsRegardlessOfInputOrder() {
        val first = station("epdk:a", "Mavi Otel Şarj", "Enerji AŞ", "Sahil Caddesi 10", 40.99, 29.02)
        val second = station("epdk:b", "Mavi Otel Şarj", "Enerji AŞ", "Sahil Caddesi 10", 40.99, 29.02)
        val community = station("osm:node:741", "Mavi Otel Şarj", "Enerji AŞ", "Sahil Caddesi 10", 40.99, 29.02)

        val forward = reconcileStationSources(listOf(first, second), listOf(community))
        val reversed = reconcileStationSources(listOf(second, first), listOf(community))

        assertEquals("epdk:a", forward.communityStationAliases[community.id])
        assertEquals(forward.communityStationAliases, reversed.communityStationAliases)
    }

    @Test
    fun oneRegulatorRecordCannotConsumeMultipleCommunityFavorites() {
        val regulator = station("epdk:42", "Mavi Otel Şarj", "Enerji AŞ", "Sahil Caddesi 10", 40.99, 29.02)
        val firstCommunity = station("osm:node:10", "Mavi Otel Şarj", "Enerji AŞ", "Sahil Caddesi 10", 40.99, 29.02)
        val secondCommunity = station("osm:node:20", "Mavi Otel Şarj", "Enerji AŞ", "Sahil Caddesi 10", 40.99, 29.02)

        val result = reconcileStationSources(listOf(regulator), listOf(secondCommunity, firstCommunity))

        assertEquals(mapOf("osm:node:10" to "epdk:42"), result.communityStationAliases)
        assertEquals(listOf("osm:node:20"), result.unmatchedCommunityStations.map { it.id })
    }

    @Test
    fun expandedFavoritesKeepThePersistedCommunityIdentityForRecovery() {
        val expanded = expandStationFavoriteIds(
            favoriteIds = setOf("osm:node:741", "epdk:99"),
            communityStationAliases = mapOf("osm:node:741" to "epdk:42"),
        )

        assertEquals(setOf("osm:node:741", "epdk:42", "epdk:99"), expanded)
    }

    @Test
    fun duplicateMatchedRegulatorFavoriteIsRemovedWithoutDroppingOsmRecoveryIdentity() {
        val normalized = removeDuplicateMatchedFavoriteIds(
            favoriteIds = setOf("osm:node:741", "epdk:42", "epdk:99"),
            communityStationAliases = mapOf("osm:node:741" to "epdk:42"),
        )

        assertEquals(setOf("osm:node:741", "epdk:99"), normalized)
        assertTrue(normalized.contains("osm:node:741"))
    }

    @Test
    fun togglingMatchedRegulatorRowUsesExistingCommunityFavoriteId() {
        val ids = favoriteIdsToToggleForStation(
            stationId = "epdk:42",
            favoriteIds = setOf("osm:node:741"),
            communityStationAliases = mapOf("osm:node:741" to "epdk:42"),
        )

        assertEquals(setOf("osm:node:741"), ids)
        assertEquals(setOf("osm:node:741"), favoriteIdsToToggleForStation("epdk:42", emptySet(), mapOf("osm:node:741" to "epdk:42")))
        assertEquals(setOf("epdk:42"), favoriteIdsToToggleForStation("epdk:42", setOf("epdk:42"), mapOf("osm:node:741" to "epdk:42")))
        assertEquals(setOf("osm:node:741", "epdk:42"), favoriteIdsToToggleForStation("epdk:42", setOf("osm:node:741", "epdk:42"), mapOf("osm:node:741" to "epdk:42")))
        assertEquals(setOf("epdk:99"), favoriteIdsToToggleForStation("epdk:99", setOf("osm:node:741"), mapOf("osm:node:741" to "epdk:42")))
    }

    @Test
    fun savedCommunityFavoriteCanResolveToTheMatchedRegulatorIdentity() {
        val regulator = station(
            id = "epdk:42",
            name = "Mavi Otel Şarj",
            operator = "Enerji AŞ",
            address = "Sahil Caddesi 10",
            latitude = 40.99,
            longitude = 29.02,
        )
        val savedCommunity = station(
            id = "osm:node:741",
            name = "Mavi Otel Şarj",
            operator = "Enerji AŞ",
            address = "Sahil Caddesi 10",
            latitude = 40.9901,
            longitude = 29.0201,
            source = "Kaydedilmiş OpenStreetMap · çevrimdışı kopya",
        )

        val result = reconcileStationSources(listOf(regulator), listOf(savedCommunity))

        assertEquals("epdk:42", result.communityStationAliases["osm:node:741"])
        assertEquals(listOf("epdk:42"), result.regulatorStations.map { it.id })
        assertTrue(result.unmatchedCommunityStations.isEmpty())
        assertTrue(result.regulatorStations.single().sourceLabel.contains("uygunluk/tarife güncel değil"))
        assertEquals(AvailabilityStatus.Unknown, result.regulatorStations.single().availability)
    }

    private fun station(
        id: String,
        name: String,
        operator: String,
        address: String,
        latitude: Double,
        longitude: Double,
        source: String = "EPDK · yayınlanmış kayıt",
    ) = ChargingStation(
        id = id,
        name = name,
        operatorName = operator,
        address = address,
        distanceKm = null,
        connectors = listOf("CCS2"),
        powerKw = 120.0,
        availability = AvailabilityStatus.Unknown,
        sourceLabel = source,
        updatedAtLabel = "Güncellik doğrulanmıyor",
        latitude = latitude,
        longitude = longitude,
    )
}
