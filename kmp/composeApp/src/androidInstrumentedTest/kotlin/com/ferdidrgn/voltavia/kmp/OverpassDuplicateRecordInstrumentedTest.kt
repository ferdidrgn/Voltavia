package com.ferdidrgn.voltavia.kmp

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ferdidrgn.voltavia.kmp.core.data.OverpassNearbyCommunityStationsRepository
import com.ferdidrgn.voltavia.kmp.core.platform.OverpassHttpResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OverpassDuplicateRecordInstrumentedTest {
    @Test
    fun repeatedOsmElementIsCountedAndInvalidCoordinateIsSkipped() = runBlocking {
        val repository = OverpassNearbyCommunityStationsRepository(
            request = {
                OverpassHttpResponse(
                    statusCode = 200,
                    body = """
                        {
                          "osm3s": {"timestamp_osm_base": "2026-12-06T10:00:00Z"},
                          "elements": [
                            {"type":"node","id":42,"lat":41.0,"lon":29.0,"tags":{"name":"Station A","amenity":"charging_station"}},
                            {"type":"node","id":42,"lat":41.0,"lon":29.0,"tags":{"name":"Station A","amenity":"charging_station"}},
                            {"type":"node","id":43,"lat":120.0,"lon":29.0,"tags":{"amenity":"charging_station"}}
                          ]
                        }
                    """.trimIndent(),
                )
            },
            nowMillis = { 1_000L },
        )

        val result = repository.loadNearby(latitude = 41.0, longitude = 29.0, radiusKm = 5.0)

        assertEquals(listOf("osm:node:42"), result.stations.map { it.id })
        assertEquals(1, result.duplicateCount)
        assertEquals(1, result.skippedRecordCount)
    }
}
