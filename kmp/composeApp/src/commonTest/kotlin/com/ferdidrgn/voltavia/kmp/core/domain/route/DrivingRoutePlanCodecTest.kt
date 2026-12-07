package com.ferdidrgn.voltavia.kmp.core.domain.route

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DrivingRoutePlanCodecTest {
    @Test
    fun successfulRouteRoundTripsWithFullGeometry() {
        val route = DrivingRoutePlan(
            originLabel = "Kadıköy, İstanbul",
            destinationLabel = "Bursa, Türkiye",
            origin = GeoCoordinate(40.990, 29.025),
            destination = GeoCoordinate(40.188, 29.061),
            distanceMeters = 155_100.5,
            durationSeconds = 6_300.0,
            geometry = listOf(
                GeoCoordinate(40.990, 29.025),
                GeoCoordinate(40.55, 29.02),
                GeoCoordinate(40.188, 29.061),
            ),
            provider = "OSRM demo · OpenStreetMap",
            calculatedAtEpochMillis = 1_796_000_000_000,
        )

        assertEquals(route, DrivingRoutePlanCodec.decode(DrivingRoutePlanCodec.encode(route)))
    }

    @Test
    fun invalidOrUnknownRoutePayloadIsIgnored() {
        assertNull(DrivingRoutePlanCodec.decode(null))
        assertNull(DrivingRoutePlanCodec.decode("not-json"))
        assertNull(DrivingRoutePlanCodec.decode("""{"schemaVersion":99}"""))
        assertNull(DrivingRoutePlanCodec.decode("""{"schemaVersion":1,"geometry":[[999,999]]}"""))
    }
}
