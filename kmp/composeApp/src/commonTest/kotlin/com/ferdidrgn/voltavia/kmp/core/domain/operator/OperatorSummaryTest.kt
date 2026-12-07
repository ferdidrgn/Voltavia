package com.ferdidrgn.voltavia.kmp.core.domain.operator

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OperatorSummaryTest {
    @Test
    fun groupsCaseVariantsAndUsesMostFrequentSourceName() {
        val summary = summarizeOperators(
            listOf(
                station("1", "ZES"),
                station("2", "ZES"),
                station("3", "zes"),
                station("4", "bilinmiyor"),
                station("5", " "),
            ),
        )

        assertEquals(listOf(OperatorSummary("ZES", 3)), summary)
    }

    @Test
    fun ranksByStationCountDeduplicatesStationIdsAndRespectsLimit() {
        val summary = summarizeOperators(
            listOf(
                station("1", "Ağ A"),
                station("2", "Ağ A"),
                station("2", "Ağ A"),
                station("3", "Ağ B"),
            ),
            limit = 1,
        )

        assertEquals(listOf(OperatorSummary("Ağ A", 2)), summary)
        assertEquals(emptyList(), summarizeOperators(listOf(station("1", "A")), limit = 0))
    }

    @Test
    fun callerCanRequestEveryOperatorForSearchableCompanyFacets() {
        val stations = (1..35).map { index -> station("station-$index", "Şarj Ağı $index") }

        val allOperators = summarizeOperators(stations, limit = stations.size)

        assertEquals(35, allOperators.size)
        assertTrue(allOperators.any { it.name == "Şarj Ağı 35" })
    }

    @Test
    fun doesNotPresentUnknownOpenStreetMapOperatorAsACompany() {
        val summary = summarizeOperators(
            listOf(
                station("1", "İşletmeci kaydı yok"),
                station("2", "İşletmeci bilinmiyor"),
                station("3", "Firma belirtilmemiş"),
                station("4", "İşletmeci kaydı yok"),
            ),
        )

        assertEquals(emptyList(), summary)
        assertFalse(isKnownOperatorName("İşletmeci kaydı yok"))
        assertFalse(isKnownOperatorName("İşletmeci bilinmiyor"))
        assertFalse(isKnownOperatorName(" "))
        assertTrue(isKnownOperatorName("ZES DİJİTAL"))
    }

    @Test
    fun doesNotPresentEpdkMissingOperatorFallbackAsACompany() {
        val sourceFallback = "İşletmeci bilgisi yok"
        val summary = summarizeOperators(
            listOf(
                station("1", sourceFallback),
                station("2", "İŞLETMECİ BİLGİSİ YOK"),
                station("3", "isletmeci bilgisi yok"),
            ),
        )

        assertEquals(emptyList(), summary)
        assertFalse(isKnownOperatorName(sourceFallback))
        assertFalse(isKnownOperatorName("İŞLETMECİ BİLGİSİ YOK"))
        assertFalse(isKnownOperatorName("isletmeci bilgisi yok"))
    }

    private fun station(id: String, operator: String) = ChargingStation(
        id = id,
        name = "İstasyon $id",
        operatorName = operator,
        address = "Türkiye",
        distanceKm = null,
        connectors = emptyList(),
        powerKw = null,
        sourceLabel = "EPDK kataloğu",
        updatedAtLabel = "Bilinmiyor",
    )
}
