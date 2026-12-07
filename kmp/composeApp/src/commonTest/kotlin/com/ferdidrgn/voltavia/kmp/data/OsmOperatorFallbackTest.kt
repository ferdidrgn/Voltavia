package com.ferdidrgn.voltavia.kmp.data

import com.ferdidrgn.voltavia.kmp.core.data.OverpassNearbyCommunityStationsRepository
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OsmOperatorFallbackTest {
    @Test
    fun operatorHasPriorityOverBrandAndNetwork() {
        assertEquals("Charge Operator", names("operator" to " Charge Operator ", "brand" to "Brand", "network" to "Network"))
    }

    @Test
    fun brandAndNetworkFillMissingOperatorWithoutInventingOne() {
        assertEquals("Brand Name", names("brand" to "Brand Name", "network" to "Network Name"))
        assertEquals("Network Name", names("network" to "Network Name"))
        assertNull(names())
    }

    private fun names(vararg values: Pair<String, String>): String? {
        val fields = values.joinToString(",") { (key, value) -> "\"$key\":\"$value\"" }
        val tags = Json.parseToJsonElement("{$fields}").jsonObject
        return OverpassNearbyCommunityStationsRepository().preferredOsmOperatorName(tags)
    }
}
