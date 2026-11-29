package com.ferdidrgn.voltavia.kmp.data

import com.ferdidrgn.voltavia.kmp.core.data.EpdkLiveStationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogSnapshot
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.platform.EpdkStationsHttpResponse
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EpdkLiveStationCatalogRepositoryTest {
    @Test
    fun parsesPublicStationsAndLeavesUnavailableFactsUnknown() {
        val repository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            nowMillis = { 1234L },
            onlineSupported = { true },
            request = { EpdkStationsHttpResponse(200, liveResponse) },
        )

        val snapshot = runSuspend { repository.loadSnapshot() }
        val station = snapshot.stations.single()

        assertEquals("epdk:ŞRJ/1", station.id)
        assertEquals("Ankara Merkez", station.name)
        assertEquals("Ankara", station.city)
        assertEquals(listOf("CCS2", "Type 2"), station.connectors)
        assertEquals(180.0, station.powerKw)
        assertNull(station.pricePerKwh)
        assertEquals(AvailabilityStatus.Unknown, station.availability)
        assertEquals(1234L, snapshot.fetchedAtEpochMillis)
        assertTrue(snapshot.notice.orEmpty().contains("uygunluk, tarife ve rezervasyon sağlamıyor"))
    }

    @Test
    fun rateLimitReturnsPackagedSnapshotAndThrottlesRepeatedAttempts() {
        var now = 10_000L
        var requestCount = 0
        val repository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            nowMillis = { now },
            onlineSupported = { true },
            request = { requestCount++; EpdkStationsHttpResponse(429, "") },
        )

        val first = runSuspend { repository.loadSnapshot() }
        now += 1_000L
        val second = runSuspend { repository.loadSnapshot() }

        assertEquals(1, requestCount)
        assertEquals("packaged", first.stations.single().id)
        assertEquals(first.stations, second.stations)
        assertTrue(second.notice.orEmpty().contains("429"))
    }

    private fun fixedSnapshotRepository() = object : StationCatalogRepository {
        override suspend fun loadSnapshot() = StationCatalogSnapshot(
            stations = listOf(
                com.ferdidrgn.voltavia.kmp.core.model.ChargingStation(
                    id = "packaged",
                    name = "Paket yedeği",
                    operatorName = "EPDK",
                    address = "Türkiye",
                    distanceKm = null,
                    connectors = emptyList(),
                    powerKw = null,
                    sourceLabel = "Paket",
                    updatedAtLabel = "Bilinmiyor",
                ),
            ),
            sourceLabel = "Paket",
            isDemoData = false,
            notice = "Paket snapshot",
        )
    }

    private companion object {
        const val liveResponse = """
            {"statusCode":200,"numRows":2,"data":[
              {"sarjIstasyonuNo":"ŞRJ/1","sarjIstasyonuAdi":"Ankara Merkez","hizmetSekli":"HALKA_ACIK","sarjAgiIsletmecisiUnvan":"Volt","adres":"Kültür Mahallesi Çankaya / ANKARA","enlem":39.91,"boylam":32.86,"soketler":[{"soketTuru":"AC_TYPE2","soketGucu":"22"},{"soketTuru":"DC_CCS","soketGucu":"180"}]},
              {"sarjIstasyonuNo":"private","sarjIstasyonuAdi":"Özel","hizmetSekli":"ÖZEL","enlem":39.0,"boylam":32.0,"soketler":[]}
            ]}
        """
    }
}

private fun <T> runSuspend(block: suspend () -> T): T {
    var result: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(resumeResult: Result<T>) { result = resumeResult }
    })
    return checkNotNull(result) { "Test block unexpectedly suspended" }.getOrThrow()
}
