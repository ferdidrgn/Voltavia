package com.ferdidrgn.voltavia.kmp.core.domain.route

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.put

/** Versioned, defensive persistence format for a last successful road route. */
object DrivingRoutePlanCodec {
    private const val SCHEMA_VERSION = 1
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(plan: DrivingRoutePlan): String = buildJsonObject {
        put("schemaVersion", SCHEMA_VERSION)
        put("originLabel", plan.originLabel)
        put("destinationLabel", plan.destinationLabel)
        put("origin", coordinate(plan.origin))
        put("destination", coordinate(plan.destination))
        put("distanceMeters", plan.distanceMeters)
        put("durationSeconds", plan.durationSeconds)
        put("geometry", buildJsonArray { plan.geometry.forEach { add(coordinate(it)) } })
        put("provider", plan.provider)
        put("calculatedAtEpochMillis", plan.calculatedAtEpochMillis)
    }.toString()

    fun decode(value: String?): DrivingRoutePlan? = runCatching {
        val root = json.parseToJsonElement(value ?: return null).jsonObject
        if (root.int("schemaVersion") != SCHEMA_VERSION) return null
        val coordinates = root["geometry"]?.jsonArray()?.mapNotNull(JsonElementCoordinate::from)
            ?: return null
        if (coordinates.size < 2 || root["geometry"]?.jsonArray()?.size != coordinates.size) return null
        DrivingRoutePlan(
            originLabel = root.string("originLabel") ?: return null,
            destinationLabel = root.string("destinationLabel") ?: return null,
            origin = root["origin"]?.let(JsonElementCoordinate::from) ?: return null,
            destination = root["destination"]?.let(JsonElementCoordinate::from) ?: return null,
            distanceMeters = root.double("distanceMeters") ?: return null,
            durationSeconds = root.double("durationSeconds") ?: return null,
            geometry = coordinates,
            provider = root.string("provider") ?: return null,
            calculatedAtEpochMillis = root.long("calculatedAtEpochMillis") ?: return null,
        )
    }.getOrNull()

    private fun coordinate(value: GeoCoordinate) = buildJsonArray {
        add(JsonPrimitive(value.latitude))
        add(JsonPrimitive(value.longitude))
    }

    private object JsonElementCoordinate {
        fun from(value: JsonElement): GeoCoordinate? = runCatching {
            val pair = value.jsonArray
            if (pair.size != 2) return null
            GeoCoordinate(pair[0].jsonPrimitive.doubleOrNull ?: return null, pair[1].jsonPrimitive.doubleOrNull ?: return null)
        }.getOrNull()
    }

    private fun JsonObject.string(key: String): String? = this[key]?.jsonPrimitive?.content
    private fun JsonObject.int(key: String): Int? = this[key]?.jsonPrimitive?.intOrNull
    private fun JsonObject.long(key: String): Long? = this[key]?.jsonPrimitive?.longOrNull
    private fun JsonObject.double(key: String): Double? = this[key]?.jsonPrimitive?.doubleOrNull
    private fun JsonElement.jsonArray(): JsonArray = jsonArray
}
