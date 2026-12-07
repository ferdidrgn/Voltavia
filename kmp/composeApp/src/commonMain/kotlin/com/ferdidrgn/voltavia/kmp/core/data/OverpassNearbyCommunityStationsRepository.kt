package com.ferdidrgn.voltavia.kmp.core.data

import com.ferdidrgn.voltavia.kmp.core.domain.stations.NearbyCommunityStations
import com.ferdidrgn.voltavia.kmp.core.domain.stations.NearbyCommunityStationsRepository
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.DataConfidence
import com.ferdidrgn.voltavia.kmp.core.model.StationFact
import com.ferdidrgn.voltavia.kmp.core.platform.currentEpochMillis
import com.ferdidrgn.voltavia.kmp.core.platform.requestOverpass
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.roundToInt

/** User-triggered, bounded OSM query. EPDK records remain a separate source of truth. */
class OverpassNearbyCommunityStationsRepository(
    private val request: suspend (String) -> com.ferdidrgn.voltavia.kmp.core.platform.OverpassHttpResponse = ::requestOverpass,
    private val nowMillis: () -> Long = ::currentEpochMillis,
) : NearbyCommunityStationsRepository {
    private val mutex = Mutex()
    private val cache = linkedMapOf<String, CachedResult>()
    private var lastRequestAt = 0L
    private var cooldownUntil = 0L

    override suspend fun loadNearby(latitude: Double, longitude: Double, radiusKm: Double): NearbyCommunityStations = mutex.withLock {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)
        require(radiusKm.isFinite() && radiusKm in 1.0..30.0)

        val radiusMeters = (radiusKm * 1_000.0).toInt().coerceIn(1_000, 30_000)
        // Reuse a nearby search for small GPS jitter. The extra 150m search margin
        // covers the bucket-center offset; exact 30km searches stay unexpanded.
        val coordinatePrecision = if (radiusMeters < MAX_RADIUS_METERS - CACHE_MARGIN_METERS) 1_000.0 else 10_000.0
        val queryLat = (latitude * coordinatePrecision).roundToInt() / coordinatePrecision
        val queryLon = (longitude * coordinatePrecision).roundToInt() / coordinatePrecision
        val queryRadiusMeters = (radiusMeters + CACHE_MARGIN_METERS).coerceAtMost(MAX_RADIUS_METERS)
        val cacheKey = "$queryLat:$queryLon:$queryRadiusMeters"
        val now = nowMillis()
        cache[cacheKey]?.takeIf { now - it.storedAt < CACHE_TTL_MILLIS }?.let { return it.result }
        check(now >= cooldownUntil) { "Topluluk verisi kısa süreli kullanım sınırına takıldı. Biraz sonra tekrar dene." }
        check(lastRequestAt == 0L || now - lastRequestAt >= MIN_REQUEST_INTERVAL_MILLIS) {
            "Yakındaki istasyonlar az önce istendi. Tekrar denemeden önce biraz bekle."
        }

        lastRequestAt = now
        val query = """
            [out:json][timeout:10];
            nwr(around:$queryRadiusMeters,$queryLat,$queryLon)["amenity"="charging_station"];
            out center tags;
        """.trimIndent()
        val response = try {
            request(query)
        } catch (cancelled: CancellationException) {
            throw cancelled
        }
        if (response.statusCode == 429 || response.statusCode == 406) {
            val waitMillis = (response.retryAfterSeconds ?: COOLDOWN_SECONDS).coerceIn(COOLDOWN_SECONDS, 900) * 1_000
            cooldownUntil = nowMillis() + waitMillis
            error("Topluluk harita servisi geçici olarak yoğun. Daha sonra tekrar dene.")
        }
        check(response.statusCode in 200..299) { "Yakındaki istasyonlar şu an alınamadı (${response.statusCode})." }

        val parsed = withContext(Dispatchers.Default) { parse(response.body) }
        cache[cacheKey] = CachedResult(nowMillis(), parsed)
        while (cache.size > MAX_CACHE_ENTRIES) cache.remove(cache.keys.first())
        parsed
    }

    private fun parse(body: String): NearbyCommunityStations {
        val root = Json.parseToJsonElement(body).jsonObject
        val tags = root["osm3s"]?.jsonObject?.get("timestamp_osm_base")?.jsonPrimitive?.content
        val elements = root["elements"]?.jsonArray.orEmpty()
        var skipped = 0
        val parsedStations = elements.mapNotNull { element ->
            try {
                val obj = element.jsonObject
                val type = obj["type"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val ownCoordinates = obj["lat"]?.jsonPrimitive?.content?.toDoubleOrNull()
                    ?.let { lat -> obj["lon"]?.jsonPrimitive?.content?.toDoubleOrNull()?.let { lat to it } }
                val center = obj["center"]?.jsonObject?.let { centerObj ->
                    val lat = centerObj["lat"]?.jsonPrimitive?.content?.toDoubleOrNull()
                    val lon = centerObj["lon"]?.jsonPrimitive?.content?.toDoubleOrNull()
                    if (lat != null && lon != null) lat to lon else null
                }
                val point = ownCoordinates ?: center ?: return@mapNotNull null
                if (!point.first.isFinite() || point.first !in -90.0..90.0 || !point.second.isFinite() || point.second !in -180.0..180.0) {
                    skipped++
                    return@mapNotNull null
                }
                val sourceTags = obj["tags"]?.jsonObject ?: JsonObject(emptyMap())
                val connectors = connectorTypes(sourceTags)
                val power = sourceTags.entries.asSequence()
                    .filter { it.key.endsWith(":output") || it.key == "maxpower" }
                    .mapNotNull { it.value.jsonPrimitive.content.toPowerKw() }
                    .maxOrNull()
                val source = "OpenStreetMap · topluluk bildirimi"
                val streetAddress = listOfNotNull(
                    sourceTags["addr:street"]?.textOrNull(),
                    sourceTags["addr:housenumber"]?.textOrNull(),
                    sourceTags["addr:city"]?.textOrNull(),
                ).joinToString(" ").ifBlank { "Adres kaydı yok" }
                ChargingStation(
                    id = "osm:$type:$id",
                    name = sourceTags["name"]?.textOrNull()?.takeIf(String::isNotBlank) ?: "Topluluk şarj noktası",
                    operatorName = preferredOsmOperatorName(sourceTags) ?: "İşletmeci kaydı yok",
                    address = streetAddress,
                    distanceKm = null,
                    city = sourceTags["addr:city"]?.textOrNull(),
                    district = sourceTags["addr:suburb"]?.textOrNull() ?: sourceTags["addr:district"]?.textOrNull(),
                    connectors = connectors,
                    powerKw = power,
                    pricePerKwh = null,
                    availability = AvailabilityStatus.Unknown,
                    sourceLabel = source,
                    updatedAtLabel = tags?.let { "OSM veri kesiti · $it" } ?: "OSM güncelleme zamanı bilinmiyor",
                    latitude = point.first,
                    longitude = point.second,
                    connectorsFact = connectors.takeIf { it.isNotEmpty() }?.let { StationFact(it, source, null, DataConfidence.CommunityReported) },
                    powerFact = power?.let { StationFact(it, source, null, DataConfidence.CommunityReported) },
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                skipped++
                null
            }
        }
        val stations = parsedStations.distinctBy(ChargingStation::id)
        return NearbyCommunityStations(
            stations = stations,
            sourceTimestamp = tags,
            duplicateCount = parsedStations.size - stations.size,
            skippedRecordCount = skipped,
        )
    }

/** Preserve useful company discovery when OSM has a brand/network tag but no explicit operator tag. */
internal fun preferredOsmOperatorName(tags: JsonObject): String? =
    listOf("operator", "brand", "network")
        .firstNotNullOfOrNull { key -> tags[key]?.jsonPrimitive?.content?.trim()?.takeIf(String::isNotEmpty) }

    private fun connectorTypes(tags: JsonObject): List<String> = buildList {
        val definitions = listOf(
            "socket:type2" to "Type 2",
            "socket:type2_combo" to "CCS2",
            "socket:ccs" to "CCS2",
            "socket:chademo" to "CHAdeMO",
            "socket:type1" to "Type 1",
            "socket:type1_combo" to "CCS1",
            "socket:tesla_supercharger" to "Tesla Supercharger",
        )
        definitions.forEach { (key, label) ->
            if (tags[key]?.textOrNull()?.let { value ->
                    when (value.trim().lowercase()) {
                        "", "no", "false", "0", "none" -> false
                        else -> true
                    }
                } == true) add(label)
        }
    }.distinct().sorted()

    private fun String.toPowerKw(): Double? {
        val normalized = replace(',', '.')
        val numeric = Regex("[0-9]+(?:\\.[0-9]+)?").findAll(normalized)
            .mapNotNull { it.value.toDoubleOrNull() }
            .filter { it.isFinite() && it > 0.0 }
            .maxOrNull() ?: return null
        return if (normalized.contains("mw", ignoreCase = true)) numeric * 1_000.0 else numeric
    }

    private fun kotlinx.serialization.json.JsonElement.textOrNull(): String? =
        runCatching { jsonPrimitive.content }.getOrNull()

    private data class CachedResult(val storedAt: Long, val result: NearbyCommunityStations)

    private companion object {
        const val CACHE_TTL_MILLIS = 10 * 60 * 1_000L
        const val MIN_REQUEST_INTERVAL_MILLIS = 30_000L
        const val COOLDOWN_SECONDS = 30L
        const val CACHE_MARGIN_METERS = 150
        const val MAX_RADIUS_METERS = 30_000
        const val MAX_CACHE_ENTRIES = 12
    }
}
