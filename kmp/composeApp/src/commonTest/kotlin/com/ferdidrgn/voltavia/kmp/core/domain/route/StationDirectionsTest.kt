package com.ferdidrgn.voltavia.kmp.core.domain.route

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StationDirectionsTest {
    @Test
    fun createsEncodedDrivingDirectionsUrlForKnownCoordinates() {
        assertEquals(
            "https://www.google.com/maps/dir/?api=1&destination=41.0082%2C28.9784&travelmode=driving",
            googleMapsDirectionsUrl(41.0082, 28.9784),
        )
    }

    @Test
    fun doesNotCreateDirectionsForUnknownOrInvalidCoordinates() {
        assertNull(googleMapsDirectionsUrl(null, 28.9784))
        assertNull(googleMapsDirectionsUrl(41.0082, null))
        assertNull(googleMapsDirectionsUrl(91.0, 28.9784))
        assertNull(googleMapsDirectionsUrl(41.0082, Double.NaN))
    }
}
