package com.ferdidrgn.voltavia.kmp.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MapStationClusteringTest {
    @Test
    fun nearbyStationsShareOneMapCellAtOverviewZoom() {
        val clusters = clusterStationsForMap(
            stations = listOf(station("a", 41.0082, 28.9784), station("b", 41.0182, 28.9884)),
            zoom = 5.2,
        )

        assertEquals(1, clusters.size)
        assertEquals(2, clusters.single().count)
        assertEquals(setOf("a", "b"), clusters.single().stationIds.toSet())
    }

    @Test
    fun zoomSeparatesStationsAndSelectedStationStaysIndividuallyTappable() {
        val stations = listOf(station("a", 41.0082, 28.9784), station("b", 41.0182, 28.9884))

        val zoomed = clusterStationsForMap(stations, zoom = 18.0)
        val selected = clusterStationsForMap(stations, zoom = 5.2, selectedStationId = "a")

        assertEquals(2, zoomed.size)
        assertEquals(2, selected.size)
        assertEquals(1, selected.single { it.stationIds == listOf("a") }.count)
        assertTrue(selected.any { it.stationIds.contains("b") })
    }

    @Test
    fun stationsWithoutCoordinatesDoNotBecomeMapFeatures() {
        val clusters = clusterStationsForMap(
            listOf(station("known", 41.0, 29.0), station("unknown", null, null)),
            zoom = 8.0,
        )

        assertEquals(listOf("known"), clusters.flatMap { it.stationIds })
    }

    @Test
    fun clusterRecordsItsSourceKindForDistinctMapMarkers() {
        val clusters = clusterStationsForMap(
            stations = listOf(
                station("epdk", 41.0082, 28.9784, source = "EPDK güncel katalog"),
                station("osm", 41.0182, 28.9884, source = "OpenStreetMap · topluluk"),
                station("volt", 41.0282, 28.9984, source = "EPDK + OpenStreetMap"),
            ),
            zoom = 18.0,
        )

        assertEquals(
            mapOf("epdk" to "epdk", "osm" to "osm", "volt" to "volt"),
            clusters.associate { it.stationIds.single() to it.sourceLabel },
        )
    }

    @Test
    fun sourceCountsKeepCombinedRecordsFromMakingOtherCountNegative() {
        val counts = countMapStationSources(
            listOf(
                station("epdk", 41.0, 29.0, source = "EPDK"),
                station("osm", 41.01, 29.01, source = "OpenStreetMap"),
                station("combined", 41.02, 29.02, source = "EPDK + OpenStreetMap"),
            ),
        )

        assertEquals(MapStationSourceCounts(epdk = 1, osm = 1, combined = 1, other = 0), counts)
    }

    @Test
    fun stationsWithoutCoordinatesAreExcludedFromMapSourceCountsAndFeatures() {
        val stations = listOf(
            station("valid", 41.0, 29.0, source = "EPDK"),
            station("unknown", null, null, source = "OpenStreetMap"),
        )

        assertEquals(MapStationSourceCounts(epdk = 1, osm = 0, combined = 0, other = 0), countMapStationSources(stations))
        assertEquals(listOf("valid"), clusterStationsForMap(stations, zoom = 8.0).flatMap { it.stationIds })
    }

    @Test
    fun missedMapLayerTapOnlyResolvesAClusterInsideItsMarkerRadius() {
        val cluster = MapStationCluster(listOf("near"), latitude = 41.0, longitude = 29.0, sourceLabel = "epdk")
        val nearTap = nearestMapClusterForTap(
            clusters = listOf(cluster),
            latitude = 41.00001,
            longitude = 29.00001,
            zoom = 17.0,
        )
        val farTap = nearestMapClusterForTap(
            clusters = listOf(cluster),
            latitude = 41.01,
            longitude = 29.01,
            zoom = 17.0,
        )

        assertEquals(cluster, nearTap)
        assertNull(farTap)
    }

    @Test
    fun missedMapLayerTapDoesNotGuessBetweenEquidistantClusters() {
        val clusters = listOf(
            MapStationCluster(listOf("a"), latitude = 41.0, longitude = 29.0, sourceLabel = "epdk"),
            MapStationCluster(listOf("b"), latitude = 41.0, longitude = 29.0, sourceLabel = "osm"),
        )

        assertNull(nearestMapClusterForTap(clusters, latitude = 41.0, longitude = 29.0, zoom = 15.0))
    }

    private fun station(
        id: String,
        latitude: Double?,
        longitude: Double?,
        source: String = "EPDK",
    ) = ChargingStation(
        id = id,
        name = id,
        operatorName = "Operator",
        address = "İstanbul",
        distanceKm = null,
        connectors = emptyList(),
        powerKw = null,
        sourceLabel = source,
        updatedAtLabel = "Bilinmiyor",
        latitude = latitude,
        longitude = longitude,
    )
}
