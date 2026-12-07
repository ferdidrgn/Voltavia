package com.ferdidrgn.voltavia.kmp.core.domain.map

import kotlin.test.Test
import kotlin.test.assertEquals

class StationMapFeatureSelectionTest {
    @Test
    fun individualMarkerPreservesItsStationId() {
        assertEquals(
            StationMapFeatureSelection.Station("station-42"),
            resolveStationMapFeatureSelection(" station-42 ", listOf("station-42"), 1),
        )
    }

    @Test
    fun clusterReturnsDistinctStationIdsInStableOrder() {
        assertEquals(
            StationMapFeatureSelection.Cluster(listOf("station-a", "station-b")),
            resolveStationMapFeatureSelection(
                stationId = "__cluster__",
                stationIds = listOf("station-a", "station-b", "station-a", " "),
                clusterCount = 3,
            ),
        )
    }

    @Test
    fun malformedClusterDoesNotLeakPlaceholderAsStation() {
        assertEquals(
            StationMapFeatureSelection.None,
            resolveStationMapFeatureSelection("__cluster__", listOf("station-a"), 2),
        )
    }

    @Test
    fun missingOrEmptyFeatureDoesNothing() {
        assertEquals(StationMapFeatureSelection.None, resolveStationMapFeatureSelection(null, emptyList(), null))
        assertEquals(StationMapFeatureSelection.None, resolveStationMapFeatureSelection(" ", emptyList(), 1))
    }
}
