package com.ferdidrgn.voltavia.kmp.data

import com.ferdidrgn.voltavia.kmp.core.data.EpdkLiveStationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.data.CachedEpdkResponse
import com.ferdidrgn.voltavia.kmp.core.data.EpdkCatalogCache
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogSnapshot
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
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

        val snapshot = runSuspend { repository.refreshSnapshot() }
        val station = snapshot.stations.single()

        assertEquals("epdk:ŞRJ/1", station.id)
        assertEquals("Ankara Merkez", station.name)
        assertEquals("Ankara", station.city)
        assertEquals(listOf("CCS2", "Type 2"), station.connectors)
        assertEquals(180.0, station.powerKw)
        assertNull(station.pricePerKwh)
        assertEquals(AvailabilityStatus.Unknown, station.availability)
        assertEquals(1234L, snapshot.fetchedAtEpochMillis)
        assertNull(snapshot.refreshWarning)
        assertTrue(snapshot.notice.orEmpty().contains("uygunluk, tarife ve rezervasyon sağlamıyor"))
    }

    @Test
    fun parsesPackagedSnapshotFieldNamesFromOnlineResponseForOperatorSearch() {
        val repository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            onlineSupported = { true },
            request = {
                EpdkStationsHttpResponse(
                    200,
                    """{"data":[{"ISTASYON_NO":"42","ISTASYON_ADI":"Merkez","AGIL_ISLETMECISI_UNVAN":"ZES DİJİTAL TİCARET A.Ş.","MARKA_TESCIL_BELGESI":"zes","ADRES":"Ankara","HIZMET_SEKLI":"HALKA_ACIK","LATITUDE":39.9,"LONGITUDE":32.8,"SOKETLER":[] }]}""",
                )
            },
        )

        val station = runSuspend { repository.refreshSnapshot() }.stations.single()

        assertEquals("epdk:42", station.id)
        assertTrue(station.operatorName.contains("ZES", ignoreCase = true))
        assertTrue(station.name.contains("Merkez"))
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

        val packaged = runSuspend { repository.loadSnapshot() }
        assertEquals(0, requestCount)
        assertEquals("packaged", packaged.stations.single().id)
        val first = runSuspend { repository.refreshSnapshot() }
        now += 1_000L
        val second = runSuspend { repository.refreshSnapshot() }

        assertEquals(1, requestCount)
        assertEquals("packaged", first.stations.single().id)
        assertEquals(first.stations, second.stations)
        assertTrue(second.notice.orEmpty().contains("429"))
        assertTrue(first.refreshWarning.orEmpty().contains("429"))
        assertTrue(second.refreshWarning.orEmpty().contains("429"))
    }

    @Test
    fun explicitRefreshRetriesTransientFailureAfterShortVisibleCooldown() {
        var now = 10_000L
        var requestCount = 0
        val repository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            nowMillis = { now },
            onlineSupported = { true },
            request = {
                requestCount++
                if (requestCount == 1) EpdkStationsHttpResponse(503, "")
                else EpdkStationsHttpResponse(200, liveResponse)
            },
        )

        val failed = runSuspend { repository.refreshSnapshot() }
        now += 5_000L
        val refreshed = runSuspend { repository.refreshSnapshot() }

        assertEquals(2, requestCount)
        assertEquals("epdk:ŞRJ/1", refreshed.stations.single().id)
        assertNull(refreshed.refreshWarning)
        assertNull(refreshed.refreshRetryAfterEpochMillis)
        assertTrue(failed.refreshRetryAfterEpochMillis != null)
    }

    @Test
    fun explicitRefreshHonorsServerRetryAfterForRateLimitedRequests() {
        var now = 10_000L
        var requestCount = 0
        val repository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            nowMillis = { now },
            onlineSupported = { true },
            request = {
                requestCount++
                if (requestCount == 1) EpdkStationsHttpResponse(429, "", retryAfterSeconds = 120)
                else EpdkStationsHttpResponse(200, liveResponse)
            },
        )

        val rateLimited = runSuspend { repository.refreshSnapshot() }
        now += 60_000L
        val stillWaiting = runSuspend { repository.refreshSnapshot() }
        assertEquals(1, requestCount)
        assertEquals(130_000L, stillWaiting.refreshRetryAfterEpochMillis)

        now += 60_000L
        val refreshed = runSuspend { repository.refreshSnapshot() }

        assertEquals(2, requestCount)
        assertEquals("epdk:ŞRJ/1", refreshed.stations.single().id)
        assertNull(refreshed.refreshRetryAfterEpochMillis)
        assertTrue(rateLimited.refreshWarning.orEmpty().contains("429"))
    }

    @Test
    fun expiredOnlineBudgetReturnsPackagedCatalogWithoutWaitingForNetwork() {
        var requestCount = 0
        val repository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            nowMillis = { 10_000L },
            onlineSupported = { true },
            request = { requestCount++; error("Zero timeout must not start a network request") },
            onlineRequestTimeoutMillis = 0L,
        )

        val packaged = runSuspend { repository.loadSnapshot() }
        assertEquals(0, requestCount)
        val snapshot = runSuspend { repository.refreshSnapshot() }

        assertEquals(0, requestCount)
        assertEquals("packaged", snapshot.stations.single().id)
        assertTrue(snapshot.notice.orEmpty().contains("0 saniye içinde yanıt vermedi"))
        assertTrue(snapshot.refreshWarning.orEmpty().contains("0 saniye içinde yanıt vermedi"))
    }

    @Test
    fun partialOnlineResponseCannotReplaceEstablishedPackagedCatalog() {
        val repository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(stationCount = 100),
            nowMillis = { 20_000L },
            onlineSupported = { true },
            request = { EpdkStationsHttpResponse(200, liveResponse) },
        )

        val refreshed = runSuspend { repository.refreshSnapshot() }

        assertEquals(100, refreshed.stations.size)
        assertEquals("packaged", refreshed.stations.first().id)
        assertTrue(refreshed.refreshWarning.orEmpty().contains("1/100"))
        assertTrue(refreshed.notice.orEmpty().contains("kapsam koruması"))
    }

    @Test
    fun successfulOnlineCatalogIsRestoredAfterRepositoryRecreation() {
        val persistentCache = InMemoryEpdkCatalogCache()
        val firstRepository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            cache = persistentCache,
            nowMillis = { 25_000L },
            onlineSupported = { true },
            request = { EpdkStationsHttpResponse(200, liveResponse) },
        )
        val firstRun = runSuspend { firstRepository.refreshSnapshot() }

        var requestCount = 0
        val restartedRepository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            cache = persistentCache,
            nowMillis = { 30_000L },
            onlineSupported = { true },
            request = { requestCount++; error("Startup must read the persisted cache without a network call") },
        )

        val restored = runSuspend { restartedRepository.loadSnapshot() }

        assertEquals("epdk:ŞRJ/1", firstRun.stations.single().id)
        assertEquals("epdk:ŞRJ/1", restored.stations.single().id)
        assertEquals(25_000L, restored.fetchedAtEpochMillis)
        assertEquals(0, requestCount)
        assertTrue(restored.sourceLabel.contains("yerel çevrimiçi"))
        assertTrue(restored.notice.orEmpty().contains("kaynak yayın zamanı bilinmiyor", ignoreCase = true))
    }

    @Test
    fun cacheWriteFailureKeepsOnlineCatalogAndSurfacesWarning() {
        val cache = object : EpdkCatalogCache {
            override suspend fun read(): CachedEpdkResponse? = null
            override suspend fun write(response: CachedEpdkResponse) { error("disk full") }
        }
        val repository = EpdkLiveStationCatalogRepository(
            snapshotRepository = fixedSnapshotRepository(),
            cache = cache,
            nowMillis = { 25_000L },
            onlineSupported = { true },
            request = { EpdkStationsHttpResponse(200, liveResponse) },
        )

        val refreshed = runSuspend { repository.refreshSnapshot() }

        assertEquals("epdk:ŞRJ/1", refreshed.stations.single().id)
        assertTrue(refreshed.refreshWarning.orEmpty().contains("önbelleğe yazılamadı"))
        assertTrue(refreshed.notice.orEmpty().contains("süreç kapanırsa paket içi katalogdan başlanır"))
    }

    private fun fixedSnapshotRepository(stationCount: Int = 1) = object : StationCatalogRepository {
        override suspend fun loadSnapshot() = StationCatalogSnapshot(
            stations = List(stationCount) { index ->
                ChargingStation(
                    id = if (index == 0) "packaged" else "packaged-$index",
                    name = "Paket yedeği",
                    operatorName = "EPDK",
                    address = "Türkiye",
                    distanceKm = null,
                    connectors = emptyList(),
                    powerKw = null,
                    sourceLabel = "Paket",
                    updatedAtLabel = "Bilinmiyor",
                )
            },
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

private class InMemoryEpdkCatalogCache : EpdkCatalogCache {
    private var response: CachedEpdkResponse? = null
    override suspend fun read(): CachedEpdkResponse? = response
    override suspend fun write(response: CachedEpdkResponse) { this.response = response }
}

private fun <T> runSuspend(block: suspend () -> T): T {
    var result: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(resumeResult: Result<T>) { result = resumeResult }
    })
    return checkNotNull(result) { "Test block unexpectedly suspended" }.getOrThrow()
}
