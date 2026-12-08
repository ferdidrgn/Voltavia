package com.ferdidrgn.voltavia.kmp.core.data

import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogSnapshot
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.DataConfidence
import com.ferdidrgn.voltavia.kmp.core.model.StationFact
import com.ferdidrgn.voltavia.kmp.core.model.provinceFromTurkishAddress
import com.ferdidrgn.voltavia.kmp.core.platform.EpdkStationsHttpResponse
import com.ferdidrgn.voltavia.kmp.core.platform.currentEpochMillis
import com.ferdidrgn.voltavia.kmp.core.platform.requestEpdkStations
import com.ferdidrgn.voltavia.kmp.core.platform.supportsOnlineEpdkStations
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Returns the bundled catalog immediately; online EPDK updates are an explicit suspendable refresh. */
class EpdkLiveStationCatalogRepository(
    private val snapshotRepository: StationCatalogRepository = EpdkSnapshotStationCatalogRepository(),
    private val cache: EpdkCatalogCache = NoopEpdkCatalogCache,
    private val nowMillis: () -> Long = ::currentEpochMillis,
    private val onlineSupported: () -> Boolean = { supportsOnlineEpdkStations },
    private val request: suspend () -> EpdkStationsHttpResponse = ::requestEpdkStations,
    private val onlineRequestTimeoutMillis: Long = ONLINE_REQUEST_TIMEOUT_MILLIS,
) : StationCatalogRepository {
    private val mutex = Mutex()
    private var packagedSnapshot: StationCatalogSnapshot? = null
    private var loadedSnapshot: StationCatalogSnapshot? = null
    private var lastAttemptAtMillis: Long? = null
    private var lastFailureNotice: String? = null
    private var retryNotBeforeEpochMillis: Long? = null

    override suspend fun loadSnapshot(): StationCatalogSnapshot = mutex.withLock {
        loadedSnapshot ?: run {
            val packaged = packagedSnapshot ?: snapshotRepository.loadSnapshot().also { packagedSnapshot = it }
            try {
                val cached = cache.read() ?: return@withLock packaged.also { loadedSnapshot = it }
                val cacheAgeMillis = nowMillis() - cached.fetchedAtEpochMillis
                require(cacheAgeMillis in 0L..MAX_CACHE_AGE_MILLIS) {
                    if (cacheAgeMillis < 0L) "Yerel EPDK kataloğu cihaz saatine göre gelecek tarihli; paket içi katalog tercih ediliyor."
                    else "Yerel EPDK kataloğu yedi günden eski; paket içi katalog tercih ediliyor."
                }
                val decoded = decodeEpdkStations(cached.body, cached.fetchedAtEpochMillis)
                require(decoded.snapshot.stations.size >= minimumExpectedCount(packaged.stations.size)) {
                    "Yerel EPDK kataloğu kapsam korumasını geçemedi."
                }
                decoded.snapshot.copy(
                    sourceLabel = "EPDK · yerel çevrimiçi katalog önbelleği",
                    notice = buildString {
                        append("EPDK yerel önbelleğinde ").append(decoded.snapshot.stations.size)
                            .append(" halka açık istasyon kaydı var. Bu cihazda ")
                            .append(cacheAgeLabel(decoded.snapshot.fetchedAtEpochMillis, nowMillis()))
                            .append(" alındı; kaynak yayın zamanı bilinmiyor, uygunluk ve tarife canlı değildir.")
                        if (decoded.skippedRecords > 0) append(" ").append(decoded.skippedRecords).append(" geçersiz kayıt atlandı.")
                        if (decoded.duplicateRecords > 0) append(" ").append(decoded.duplicateRecords).append(" yinelenen istasyon kaydı birleştirildi.")
                    },
                ).also {
                    loadedSnapshot = it
                    lastFailureNotice = null
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                lastFailureNotice = failure.message?.takeIf {
                    it.startsWith("Yerel EPDK kataloğu")
                } ?: "Yerel EPDK kataloğu önbelleği okunamadı veya doğrulanamadı."
                withFailureNotice(packaged).also { loadedSnapshot = it }
            }
        }
    }

    override suspend fun refreshSnapshot(): StationCatalogSnapshot = refreshOnline()

    private suspend fun refreshOnline(): StationCatalogSnapshot = mutex.withLock {
        val packaged = packagedSnapshot ?: snapshotRepository.loadSnapshot().also { packagedSnapshot = it }
        val previous = loadedSnapshot ?: packaged
        if (!onlineSupported()) return@withLock previous

        val now = nowMillis()
        val retryAfter = retryNotBeforeEpochMillis
        if (retryAfter != null && now < retryAfter) {
            return@withLock withFailureNotice(previous)
        }
        val previousAttempt = lastAttemptAtMillis
        if (lastFailureNotice == null && previousAttempt != null && now - previousAttempt < MIN_REQUEST_INTERVAL_MILLIS) {
            return@withLock withFailureNotice(previous)
        }
        lastAttemptAtMillis = now

        try {
            val response = withTimeoutOrNull(onlineRequestTimeoutMillis) { request() }
            if (response == null) {
                lastFailureNotice = "EPDK çevrimiçi sorgusu ${onlineRequestTimeoutMillis / 1_000} saniye içinde yanıt vermedi."
                retryNotBeforeEpochMillis = now + TRANSIENT_FAILURE_RETRY_MILLIS
                return@withLock withFailureNotice(previous)
            }
            if (response.statusCode !in 200..299) {
                lastFailureNotice = when (response.statusCode) {
                    429 -> "EPDK çevrimiçi sorgusu istek sınırına takıldı (429)."
                    else -> "EPDK çevrimiçi sorgusu HTTP ${response.statusCode} döndürdü."
                }
                retryNotBeforeEpochMillis = if (response.statusCode == 429) {
                    now + ((response.retryAfterSeconds ?: RATE_LIMIT_RETRY_SECONDS)
                        .coerceIn(1, MAX_RETRY_AFTER_SECONDS) * 1_000L)
                } else {
                    now + TRANSIENT_FAILURE_RETRY_MILLIS
                }
                return@withLock withFailureNotice(previous)
            }

            val decoded = decodeEpdkStations(response.body, now)
            if (decoded.snapshot.stations.isEmpty()) {
                lastFailureNotice = "EPDK yanıtında kullanılabilir halka açık istasyon bulunamadı."
                retryNotBeforeEpochMillis = now + TRANSIENT_FAILURE_RETRY_MILLIS
                return@withLock withFailureNotice(previous)
            }
            val packagedCount = packaged.stations.size
            if (decoded.snapshot.stations.size < minimumExpectedCount(packagedCount)) {
                lastFailureNotice = "EPDK çevrimiçi yanıtı paket kataloğa göre eksik görünüyor " +
                    "(${decoded.snapshot.stations.size}/$packagedCount halka açık kayıt); kapsam koruması yanıtı reddetti."
                retryNotBeforeEpochMillis = now + TRANSIENT_FAILURE_RETRY_MILLIS
                return@withLock withFailureNotice(previous)
            }
            val onlineSnapshot = decoded.snapshot.copy(notice = buildString {
                append("EPDK çevrimiçi sorgusu · ").append(decoded.snapshot.stations.size).append(" halka açık istasyon kaydı.")
                append(" Kaynak yayın zamanı bilinmiyor; bu servis anlık uygunluk, tarife ve rezervasyon sağlamıyor.")
                if (decoded.skippedRecords > 0) append(" ").append(decoded.skippedRecords).append(" geçersiz kayıt atlandı.")
                if (decoded.duplicateRecords > 0) append(" ").append(decoded.duplicateRecords).append(" yinelenen istasyon kaydı birleştirildi.")
            })
            try {
                cache.write(CachedEpdkResponse(response.body, now))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                val warning = "EPDK yanıtı alındı ancak yerel önbelleğe yazılamadı; süreç kapanırsa paket içi katalogdan başlanır."
                return@withLock onlineSnapshot.copy(
                    notice = listOfNotNull(onlineSnapshot.notice, warning).joinToString(" "),
                    refreshWarning = warning,
                ).also { loadedSnapshot = it; lastFailureNotice = null; retryNotBeforeEpochMillis = null }
            }
            onlineSnapshot.also {
                loadedSnapshot = it
                lastFailureNotice = null
                retryNotBeforeEpochMillis = null
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            lastFailureNotice = "EPDK çevrimiçi sorgusuna ulaşılamadı."
            retryNotBeforeEpochMillis = now + TRANSIENT_FAILURE_RETRY_MILLIS
            withFailureNotice(previous)
        }
    }

    private fun withFailureNotice(previous: StationCatalogSnapshot): StationCatalogSnapshot {
        val preservedSourceNotice = when {
            previous.sourceLabel.contains("önbellek", ignoreCase = true) -> "Önbellekteki katalog korunuyor."
            previous.sourceLabel.contains("statik paket", ignoreCase = true) -> "Paket içi statik katalog gösteriliyor."
            else -> "Önceki başarılı EPDK katalog yanıtı korunuyor."
        }
        return previous.copy(
            notice = listOfNotNull(previous.notice, lastFailureNotice, preservedSourceNotice).joinToString(" "),
            refreshWarning = lastFailureNotice,
            refreshRetryAfterEpochMillis = retryNotBeforeEpochMillis,
        )
    }

    private fun cacheAgeLabel(fetchedAtEpochMillis: Long?, now: Long): String {
        if (fetchedAtEpochMillis == null || fetchedAtEpochMillis <= 0L) return "alınma zamanı bilinmiyor"
        val delta = now - fetchedAtEpochMillis
        if (delta < 0L) return "cihaz saatine göre ileri tarihli"
        val minutes = delta / 60_000L
        return when {
            minutes < 1L -> "bir dakikadan kısa süre önce"
            minutes < 60L -> "$minutes dakika önce"
            minutes < 24L * 60L -> "${minutes / 60L} saat önce"
            else -> "${minutes / (24L * 60L)} gün önce"
        }
    }

    private fun minimumExpectedCount(packagedCount: Int): Int = if (packagedCount >= MIN_CATALOG_SIZE_FOR_COMPLETENESS_GUARD) {
        (packagedCount + 1) / 2
    } else {
        1
    }

    private data class DecodedCatalog(
        val snapshot: StationCatalogSnapshot,
        val skippedRecords: Int,
        val duplicateRecords: Int,
    )

    private fun decodeEpdkStations(body: String, fetchedAtMillis: Long): DecodedCatalog {
        require(body.encodeToByteArray().size <= MAX_EPDK_RESPONSE_BYTES) { "EPDK yanıtı izin verilen boyutu aştı." }
        val root = Json { isLenient = true }.parseToJsonElement(body)
        val rows = findStationRows(root) ?: error("EPDK yanıtında istasyon kayıtları bulunamadı.")
        var skipped = 0
        val parsedStations = rows.mapNotNull { row ->
            runCatching { parseStation(row) }.getOrNull().also { if (it == null) skipped++ }
        }
        // Keep station counts and the completeness guard based on unique station IDs.
        val stations = parsedStations.distinctBy { it.id }
        return DecodedCatalog(
            snapshot = StationCatalogSnapshot(
                stations = stations,
                sourceLabel = "EPDK · çevrimiçi sorgu",
                isDemoData = false,
                fetchedAtEpochMillis = fetchedAtMillis,
                notice = null,
            ),
            skippedRecords = skipped,
            duplicateRecords = parsedStations.size - stations.size,
        )
    }

    private fun findStationRows(node: JsonElement): List<JsonObject>? = when (node) {
        is JsonArray -> {
            val objects = node.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
            if (objects.isNotEmpty() && objects.any { row -> row.keys.any(::isStationKey) }) objects
            else node.firstNotNullOfOrNull(::findStationRows)
        }
        is JsonObject -> {
            if (node.keys.any(::isStationKey)) listOf(node)
            else node.values.firstNotNullOfOrNull(::findStationRows)
        }
        else -> null
    }

    private fun isStationKey(key: String): Boolean = key.lowercase() in setOf(
    "sarjistasyonuno", "sarjistasyonuadi", "istasyon_no", "istasyon_adi",
    "enlem", "boylam", "latitude", "longitude", "soketler",
    )

    private fun parseStation(row: JsonObject): ChargingStation? {
        val serviceType = row.text("hizmetSekli", "HIZMET_SEKLI")
        if (serviceType != null && !serviceType.equals("HALKA_ACIK", ignoreCase = true)) return null
        // The packaged regulator snapshot uses snake/uppercase field names,
        // while the online gateway has also returned camelCase variants.
        // Accept both so online refreshes preserve operator identities used by
        // search and operator summaries.
        val stationNumber = row.text("sarjIstasyonuNo", "sarjistasyonuno", "istasyonNo", "ISTASYON_NO")?.trim().orEmpty()
        if (stationNumber.isBlank()) return null
        val latitude = row.number("enlem", "latitude", "lat", "LATITUDE")?.takeIf { it in TURKEY_LATITUDE }
            ?: return null
        val longitude = row.number("boylam", "longitude", "lon", "LONGITUDE")?.takeIf { it in TURKEY_LONGITUDE }
            ?: return null
        val address = row.text("adres", "address", "ADRES")?.trim().orEmpty().ifBlank { "Adres bilgisi yok" }
        val socketRows = row.entries.firstOrNull { it.key.equals("soketler", ignoreCase = true) }
            ?.value?.let { runCatching { it.jsonArray }.getOrNull() }.orEmpty()
        val socketInfo = socketRows.mapNotNull { socket ->
            val value = runCatching { socket.jsonObject }.getOrNull() ?: return@mapNotNull null
            val connector = normalizeConnector(value.text("soketTuru", "soketTipi", "connectorType"))
            val power = value.number("soketGucu", "guc", "powerKw")?.takeIf { it > 0.0 }
            SocketInfo(connector, power)
        }
        val connectors = socketInfo.mapNotNull { it.connector }.distinct().sorted()
        val maxPower = socketInfo.mapNotNull { it.powerKw }.maxOrNull()
        val source = "EPDK · halka açık istasyon sorgusu"
        return ChargingStation(
            id = "epdk:$stationNumber",
            name = row.text("sarjIstasyonuAdi", "istasyonAdi", "ad", "ISTASYON_ADI")?.trim()?.takeIf(String::isNotBlank)
                ?: "İsimsiz şarj istasyonu",
            operatorName = row.text(
                "sarjAgiIsletmecisiUnvan",
                "sarjIstasyonuIsletmecisi",
                "marka",
                "AGIL_ISLETMECISI_UNVAN",
                "MARKA_TESCIL_BELGESI",
            )
                ?.trim()?.takeIf(String::isNotBlank) ?: "İşletmeci bilgisi yok",
            address = address,
            distanceKm = null,
            city = row.text("il", "province", "city")?.trim()?.takeIf(String::isNotBlank)
                ?: provinceFromTurkishAddress(address),
            district = row.text("ilce", "district")?.trim()?.takeIf(String::isNotBlank),
            connectors = connectors,
            powerKw = maxPower,
            pricePerKwh = null,
            availability = AvailabilityStatus.Unknown,
            sourceLabel = source,
            updatedAtLabel = "EPDK sorgusu · kaynak yayın zamanı bilinmiyor",
            latitude = latitude,
            longitude = longitude,
            connectorsFact = StationFact(connectors, source, null, DataConfidence.RegulatorPublished),
            powerFact = maxPower?.let { StationFact(it, source, null, DataConfidence.RegulatorPublished) },
        )
    }

    private fun normalizeConnector(raw: String?): String? = when (raw?.uppercase()?.replace("_", "")?.replace("-", "")) {
        "AC_TYPE2", "ACTYPE2", "TYPE2" -> "Type 2"
        "AC_TYPE1", "ACTYPE1", "TYPE1" -> "Type 1"
        "DC_CCS", "DCCCS", "DC_CCS2", "DCCCS2", "CCS", "CCS2" -> "CCS2"
        "DC_CHADEMO", "DCCHADEMO", "CHADEMO" -> "CHAdeMO"
        "DC_GBT", "DCGBT", "GB/T", "GBT" -> "GB/T"
        "AC_GBT", "ACGBT" -> "GB/T AC"
        else -> null
    }

    private fun JsonObject.text(vararg keys: String): String? = keys.firstNotNullOfOrNull { key ->
        entries.firstOrNull { it.key.equals(key, ignoreCase = true) }
            ?.value?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }
    }

    private fun JsonObject.number(vararg keys: String): Double? = text(*keys)?.replace(',', '.')
        ?.toDoubleOrNull()?.takeIf(Double::isFinite)

    private data class SocketInfo(val connector: String?, val powerKw: Double?)

    companion object {
        private const val MIN_REQUEST_INTERVAL_MILLIS = 60_000L
        private const val TRANSIENT_FAILURE_RETRY_MILLIS = 5_000L
        private const val RATE_LIMIT_RETRY_SECONDS = 60L
        private const val MAX_RETRY_AFTER_SECONDS = 900L
        private const val ONLINE_REQUEST_TIMEOUT_MILLIS = 4_000L
        private const val MAX_CACHE_AGE_MILLIS = 7L * 24L * 60L * 60L * 1_000L
        private const val MAX_EPDK_RESPONSE_BYTES = 24 * 1024 * 1024
        // A large, established snapshot should not be replaced by a truncated or schema-drift response.
        private const val MIN_CATALOG_SIZE_FOR_COMPLETENESS_GUARD = 20
        private val TURKEY_LATITUDE = 35.0..43.0
        private val TURKEY_LONGITUDE = 25.0..46.0
    }
}
