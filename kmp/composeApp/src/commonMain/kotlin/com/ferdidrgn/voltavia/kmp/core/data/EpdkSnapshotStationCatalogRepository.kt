package com.ferdidrgn.voltavia.kmp.core.data

import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogSnapshot
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.DataConfidence
import com.ferdidrgn.voltavia.kmp.core.model.StationFact
import com.ferdidrgn.voltavia.kmp.core.model.provinceFromTurkishAddress
import com.ferdidrgn.voltavia.kmp.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Loads the checked-in EPDK public-station snapshot. No field is presented as live. */
class EpdkSnapshotStationCatalogRepository : StationCatalogRepository {
    override suspend fun loadSnapshot(): StationCatalogSnapshot {
        return withContext(Dispatchers.Default) {
            // The bundled files are multi-megabyte resources. Keep both their
            // reads and parsing off the UI dispatcher during the first launch.
            val stationBytes = Res.readBytes("files/stations/epdk-stations.geojson")
            val socketBytes = Res.readBytes("files/stations/epdk-sockets.csv")
            val socketResult = parseSockets(socketBytes.decodeToString())
            val root = Json.parseToJsonElement(stationBytes.decodeToString()).jsonObject
            val featureValues = root["features"]?.jsonArray.orEmpty()
            var invalidPublicRecords = 0
            val stations = featureValues.mapNotNull { featureValue ->
                runCatching {
                    val feature = featureValue.jsonObject
                    val properties = feature["properties"]?.jsonObject ?: return@runCatching null
                    if (properties.string("HIZMET_SEKLI") != "HALKA_ACIK") return@runCatching null
                    val id = properties.string("ISTASYON_NO")?.trim().orEmpty()
                    if (id.isBlank()) { invalidPublicRecords++; return@runCatching null }
                    val coordinates = feature["geometry"]?.jsonObject?.get("coordinates")?.jsonArray
                    val longitude = coordinates?.getOrNull(0)?.jsonPrimitive?.content?.toDoubleOrNull()
                        ?: properties.number("LONGITUDE")
                    val latitude = coordinates?.getOrNull(1)?.jsonPrimitive?.content?.toDoubleOrNull()
                        ?: properties.number("LATITUDE")
                    if (latitude == null || longitude == null || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) {
                        invalidPublicRecords++
                        return@runCatching null
                    }

                    val socketInfo = socketResult.rowsByStation[id].orEmpty()
                    val power = socketInfo.mapNotNull { it.powerKw }.maxOrNull()
                    val connectors = socketInfo.mapNotNull { it.connector }.distinct().sorted()
                    val source = "EPDK · paket içi açık istasyon verisi"
                    val address = properties.string("ADRES")?.takeIf(String::isNotBlank) ?: "Adres bilgisi yok"
                    ChargingStation(
                        id = "epdk:$id",
                        name = properties.string("AD")?.takeIf(String::isNotBlank) ?: "İsimsiz şarj istasyonu",
                        operatorName = properties.string("AGIL_ISLETMECISI_UNVAN")
                            ?.takeIf(String::isNotBlank)
                            ?: properties.string("MARKA_TESCIL_BELGESI")?.takeIf(String::isNotBlank)
                            ?: "İşletmeci bilgisi yok",
                        address = address,
                        distanceKm = null,
                        city = properties.string("IL")?.takeIf(String::isNotBlank)
                            ?: properties.string("SEHIR")?.takeIf(String::isNotBlank)
                            ?: provinceFromTurkishAddress(address),
                        district = properties.string("ILCE")?.takeIf(String::isNotBlank),
                        connectors = connectors,
                        powerKw = power,
                        pricePerKwh = null,
                        availability = AvailabilityStatus.Unknown,
                        sourceLabel = source,
                        updatedAtLabel = "Kaynak güncelleme zamanı bilinmiyor",
                        latitude = latitude,
                        longitude = longitude,
                        connectorsFact = StationFact(connectors, source, null, DataConfidence.RegulatorPublished),
                        powerFact = power?.let { StationFact(it, source, null, DataConfidence.RegulatorPublished) },
                    )
                }.getOrElse {
                    invalidPublicRecords++
                    null
                }
            }
            val warnings = buildList {
                if (invalidPublicRecords > 0) add("$invalidPublicRecords halka açık kaynak kaydı çözümlenemedi")
                if (socketResult.unknownTypes > 0) add("${socketResult.unknownTypes} soket satırında tanınmayan tip var")
            }
            StationCatalogSnapshot(
                stations = stations,
                sourceLabel = "EPDK · statik paket kataloğu",
                isDemoData = false,
                notice = buildString {
                    append("EPDK açık istasyon snapshot’ı · kaynak güncelleme zamanı bilinmiyor. Uygunluk ve tarife canlı değildir.")
                    if (warnings.isNotEmpty()) append(" ").append(warnings.joinToString("; ")).append(".")
                },
            )
        }
    }

    private fun parseSockets(csv: String): SocketParseResult {
        val lines = csv.lineSequence().filter(String::isNotBlank).iterator()
        if (!lines.hasNext()) return SocketParseResult(emptyMap(), 0)
        val headers = splitCsv(lines.next()).map { it.trim().removePrefix("\uFEFF") }
        val index = headers.withIndex().associate { it.value to it.index }
        val stationIndex = index["ISTASYON_NO"] ?: return SocketParseResult(emptyMap(), 0)
        val powerIndex = index["SOKET_GUCU"]
        val typeIndex = index["SOKET_TURU"]
        val grouped = mutableMapOf<String, MutableList<SocketRow>>()
        var unknownTypes = 0
        while (lines.hasNext()) {
            val columns = splitCsv(lines.next())
            val id = columns.getOrNull(stationIndex)?.trim().orEmpty()
            if (id.isBlank()) continue
            val rawType = columns.getOrNull(typeIndex ?: -1)?.trim()?.uppercase().orEmpty()
            val connector = when (rawType) {
                "DC_CCS" -> "CCS2"
                "DC_CHADEMO" -> "CHAdeMO"
                "AC_TYPE2" -> "Type 2"
                else -> null
            }
            if (rawType.isNotBlank() && connector == null) unknownTypes++
            val power = columns.getOrNull(powerIndex ?: -1)?.trim()?.replace(',', '.')
                ?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
            grouped.getOrPut(id) { mutableListOf() }.add(SocketRow(connector, power))
        }
        return SocketParseResult(grouped, unknownTypes)
    }

    private fun splitCsv(line: String): List<String> {
        val cells = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            when (val char = line[i]) {
                '"' -> if (quoted && line.getOrNull(i + 1) == '"') { cell.append('"'); i++ } else quoted = !quoted
                ',' -> if (quoted) cell.append(char) else { cells += cell.toString(); cell.clear() }
                else -> cell.append(char)
            }
            i++
        }
        cells += cell.toString()
        return cells
    }

    private fun kotlinx.serialization.json.JsonObject.string(name: String): String? =
        this[name]?.jsonPrimitive?.content

    private fun kotlinx.serialization.json.JsonObject.number(name: String): Double? =
        string(name)?.toDoubleOrNull()?.takeIf(Double::isFinite)

    private data class SocketRow(val connector: String?, val powerKw: Double?)
    private data class SocketParseResult(val rowsByStation: Map<String, List<SocketRow>>, val unknownTypes: Int)
}
