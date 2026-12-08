package com.ferdidrgn.voltavia.kmp.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Storage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlanCodec
import com.ferdidrgn.voltavia.kmp.core.model.ManualChargeEntry
import com.ferdidrgn.voltavia.kmp.core.model.FavoriteStationSnapshot
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.toFavoriteSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

private const val SETTINGS_FILE = "voltavia.preferences_pb"

/** A named, local snapshot of the discovery controls; it contains no provider/live state. */
data class StationFilterProfile(
    val name: String,
    val query: String,
    val filter: String,
    val operatorName: String?,
    val connector: String?,
    val radiusKm: Double?,
    val city: String?,
    val district: String?,
    val sortMode: String,
)

object StationFilterProfileCodec {
    private const val SCHEMA_VERSION = 1
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(profiles: List<StationFilterProfile>): String = buildJsonObject {
        put("schemaVersion", SCHEMA_VERSION)
        put("profiles", buildJsonArray {
            profiles.take(20).forEach { profile -> add(buildJsonObject {
                put("name", profile.name.take(40))
                put("query", profile.query.take(120))
                put("filter", profile.filter)
                put("operatorName", profile.operatorName?.let(::JsonPrimitive) ?: JsonNull)
                put("connector", profile.connector?.let(::JsonPrimitive) ?: JsonNull)
                put("radiusKm", profile.radiusKm?.let(::JsonPrimitive) ?: JsonNull)
                put("city", profile.city?.let(::JsonPrimitive) ?: JsonNull)
                put("district", profile.district?.let(::JsonPrimitive) ?: JsonNull)
                put("sortMode", profile.sortMode)
            }) }
        })
    }.toString()

    fun decode(value: String?): List<StationFilterProfile> = runCatching {
        val root = json.parseToJsonElement(value ?: return emptyList()).jsonObject
        if (root["schemaVersion"]?.jsonPrimitive?.intOrNull != SCHEMA_VERSION) return emptyList()
        root["profiles"]?.jsonArray?.mapNotNull(::decodeProfile)?.distinctBy { it.name.lowercase() }?.take(20).orEmpty()
    }.getOrDefault(emptyList())

    /** Strict read used before mutations so damaged or newer data is never silently overwritten. */
    fun decodeForUpdate(value: String?): List<StationFilterProfile>? {
        if (value == null) return emptyList()
        return runCatching {
            val root = json.parseToJsonElement(value).jsonObject
            require(root["schemaVersion"]?.jsonPrimitive?.intOrNull == SCHEMA_VERSION)
            val rows = root["profiles"]?.jsonArray ?: error("Profiles array missing")
            require(rows.size <= 20)
            val profiles = rows.map { decodeProfile(it) ?: error("Invalid station profile") }
            require(profiles.map { it.name.lowercase() }.distinct().size == profiles.size)
            profiles
        }.getOrNull()
    }

    private fun decodeProfile(element: JsonElement): StationFilterProfile? = runCatching {
        val obj = element.jsonObject
        fun text(key: String) = obj[key]?.takeUnless { it == JsonNull }?.jsonPrimitive?.content
        val name = text("name")?.trim()?.take(40)?.takeIf(String::isNotEmpty) ?: return null
        val radius = obj["radiusKm"]?.takeUnless { it == JsonNull }?.jsonPrimitive?.doubleOrNull
            ?.takeIf { it.isFinite() && it in 1.0..30.0 }
        StationFilterProfile(
            name = name,
            query = text("query").orEmpty().take(120),
            filter = text("filter")?.takeIf { it in setOf("Tümü", "Hızlı şarj", "Güç ≥ 100 kW", "Güç ≥ 150 kW", "Araç uyumlu", "Uygun", "Favoriler") } ?: "Tümü",
            operatorName = text("operatorName")?.trim()?.takeIf(String::isNotEmpty),
            connector = text("connector")?.trim()?.takeIf(String::isNotEmpty),
            radiusKm = radius,
            city = text("city")?.trim()?.takeIf(String::isNotEmpty),
            district = text("district")?.trim()?.takeIf(String::isNotEmpty),
            sortMode = text("sortMode")?.takeIf { it in setOf("Yakına göre", "En güçlü") } ?: "Yakına göre",
        )
    }.getOrNull()
}

object ManualChargeEntryCodec {
    private const val SCHEMA_VERSION = 1
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(entries: List<ManualChargeEntry>): String = buildJsonObject {
        put("schemaVersion", SCHEMA_VERSION)
        put("entries", buildJsonArray {
            entries.takeLast(500).forEach { entry -> add(buildJsonObject {
                put("id", entry.id.take(80))
                put("dateIso", entry.dateIso)
                put("energyKwh", entry.energyKwh)
                put("costTry", entry.costTry?.let(::JsonPrimitive) ?: JsonNull)
                put("location", entry.location?.take(120)?.let(::JsonPrimitive) ?: JsonNull)
                put("note", entry.note?.take(300)?.let(::JsonPrimitive) ?: JsonNull)
            }) }
        })
    }.toString()

    fun decode(value: String?): List<ManualChargeEntry> = runCatching {
        val root = json.parseToJsonElement(value ?: return emptyList()).jsonObject
        if (root["schemaVersion"]?.jsonPrimitive?.intOrNull != SCHEMA_VERSION) return emptyList()
        root["entries"]?.jsonArray?.mapNotNull(::decodeEntry)?.distinctBy { it.id }?.takeLast(500).orEmpty()
    }.getOrDefault(emptyList())

    /** Strict read used before mutations so damaged or newer data is never silently overwritten. */
    fun decodeForUpdate(value: String?): List<ManualChargeEntry>? {
        if (value == null) return emptyList()
        return runCatching {
            val root = json.parseToJsonElement(value).jsonObject
            require(root["schemaVersion"]?.jsonPrimitive?.intOrNull == SCHEMA_VERSION)
            val rows = root["entries"]?.jsonArray ?: error("Entries array missing")
            require(rows.size <= 500)
            val entries = rows.map { decodeEntry(it) ?: error("Invalid manual charge entry") }
            require(entries.map { it.id }.distinct().size == entries.size)
            entries
        }.getOrNull()
    }

    private fun decodeEntry(element: JsonElement): ManualChargeEntry? = runCatching {
        val obj = element.jsonObject
        fun text(key: String) = obj[key]?.takeUnless { it == JsonNull }?.jsonPrimitive?.content
        fun number(key: String) = obj[key]?.takeUnless { it == JsonNull }?.jsonPrimitive?.doubleOrNull
        val id = text("id")?.takeIf(String::isNotBlank) ?: return null
        val date = text("dateIso")?.takeIf(::isValidIsoDate) ?: return null
        val energy = number("energyKwh")?.takeIf { it.isFinite() && it in 0.01..500.0 } ?: return null
        val costElement = obj["costTry"]
        val cost = when {
            costElement == null || costElement == JsonNull -> null
            else -> costElement.jsonPrimitive.doubleOrNull
                ?.takeIf { it.isFinite() && it in 0.0..1_000_000.0 }
                ?: return null
        }
        ManualChargeEntry(id, date, energy, cost, text("location")?.take(120), text("note")?.take(300))
    }.getOrNull()
}

object FavoriteStationSnapshotCodec {
    private const val SCHEMA_VERSION = 1
    private const val MAX_ROWS = 300
    private const val MAX_ENCODED_CHARS = 512 * 1024
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(snapshots: List<FavoriteStationSnapshot>): String {
        require(snapshots.size <= MAX_ROWS) { "Too many saved OSM favorite snapshots" }
        snapshots.forEach { snapshot ->
            require(snapshot.id.startsWith("osm:") && snapshot.id.length <= 120)
            require(snapshot.name.isNotBlank() && snapshot.name.length <= 120)
            require(snapshot.operatorName.length <= 120 && snapshot.address.length <= 240)
            require(snapshot.city == null || snapshot.city.length <= 80)
            require(snapshot.district == null || snapshot.district.length <= 80)
            require(snapshot.connectors.size <= 8 && snapshot.connectors.all { it.isNotBlank() && it.length <= 40 })
            require(snapshot.powerKw == null || (snapshot.powerKw.isFinite() && snapshot.powerKw > 0.0))
            require(snapshot.latitude.isFinite() && snapshot.latitude in -90.0..90.0)
            require(snapshot.longitude.isFinite() && snapshot.longitude in -180.0..180.0)
            require(snapshot.capturedAtEpochMillis > 0L)
        }
        val encoded = buildJsonObject {
            put("schemaVersion", SCHEMA_VERSION)
            put("stations", buildJsonArray {
                snapshots.distinctBy { it.id }.forEach { snapshot ->
                    add(buildJsonObject {
                        put("id", snapshot.id.take(120))
                        put("name", snapshot.name.take(120))
                        put("operatorName", snapshot.operatorName.take(120))
                        put("address", snapshot.address.take(240))
                        put("city", snapshot.city?.take(80)?.let(::JsonPrimitive) ?: JsonNull)
                        put("district", snapshot.district?.take(80)?.let(::JsonPrimitive) ?: JsonNull)
                        put("connectors", buildJsonArray { snapshot.connectors.take(8).forEach { add(JsonPrimitive(it.take(40))) } })
                        put("powerKw", snapshot.powerKw?.let(::JsonPrimitive) ?: JsonNull)
                        put("latitude", snapshot.latitude)
                        put("longitude", snapshot.longitude)
                        put("capturedAtEpochMillis", snapshot.capturedAtEpochMillis)
                    })
                }
            })
        }.toString()
        require(encoded.length <= MAX_ENCODED_CHARS) { "Saved OSM favorite snapshot cache is too large" }
        return encoded
    }

    fun decode(value: String?): List<FavoriteStationSnapshot> = decodeRows(value, strict = false).orEmpty()

    fun decodeForUpdate(value: String?): List<FavoriteStationSnapshot>? = decodeRows(value, strict = true)

    private fun decodeRows(value: String?, strict: Boolean): List<FavoriteStationSnapshot>? {
        if (value == null) return emptyList()
        if (value.length > MAX_ENCODED_CHARS) return if (strict) null else emptyList()
        return runCatching {
            val root = json.parseToJsonElement(value).jsonObject
            require(root["schemaVersion"]?.jsonPrimitive?.intOrNull == SCHEMA_VERSION)
            val rows = root["stations"]?.jsonArray ?: error("Stations array missing")
            if (strict) {
                require(rows.size <= MAX_ROWS)
                val decoded = rows.map { decodeSnapshot(it) ?: error("Invalid favorite station snapshot") }
                require(decoded.map { it.id }.distinct().size == decoded.size)
                decoded
            } else {
                rows.take(MAX_ROWS).mapNotNull(::decodeSnapshot).distinctBy { it.id }
            }
        }.getOrNull()
    }

    private fun decodeSnapshot(element: JsonElement): FavoriteStationSnapshot? = runCatching {
        val obj = element.jsonObject
        fun text(key: String) = obj[key]?.takeUnless { it == JsonNull }?.jsonPrimitive?.content
        fun number(key: String) = obj[key]?.takeUnless { it == JsonNull }?.jsonPrimitive?.doubleOrNull
        val id = text("id")?.takeIf { it.startsWith("osm:") && it.length <= 120 } ?: return null
        val name = text("name")?.trim()?.take(120)?.takeIf(String::isNotEmpty) ?: return null
        val operator = text("operatorName")?.trim()?.take(120).orEmpty()
        val address = text("address")?.trim()?.take(240).orEmpty()
        val connectors = obj["connectors"]?.jsonArray?.map { it.jsonPrimitive.content.take(40) }
            ?.takeIf { it.size <= 8 } ?: return null
        val power = number("powerKw")?.takeIf { it.isFinite() && it > 0.0 }
        val latitude = number("latitude")?.takeIf { it.isFinite() && it in -90.0..90.0 } ?: return null
        val longitude = number("longitude")?.takeIf { it.isFinite() && it in -180.0..180.0 } ?: return null
        val capturedAt = obj["capturedAtEpochMillis"]?.jsonPrimitive?.longOrNull?.takeIf { it > 0L } ?: return null
        FavoriteStationSnapshot(
            id = id,
            name = name,
            operatorName = operator,
            address = address,
            city = text("city")?.trim()?.take(80)?.takeIf(String::isNotEmpty),
            district = text("district")?.trim()?.take(80)?.takeIf(String::isNotEmpty),
            connectors = connectors,
            powerKw = power,
            latitude = latitude,
            longitude = longitude,
            capturedAtEpochMillis = capturedAt,
        )
    }.getOrNull()
}

internal fun shouldRejectDamagedFavoriteSnapshotWrite(
    changedStationId: String?,
    favorites: Set<String>,
    snapshotCacheWritable: Boolean,
): Boolean = !snapshotCacheWritable &&
    changedStationId?.startsWith("osm:") == true &&
    changedStationId in favorites

fun isValidIsoDate(value: String): Boolean {
    if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(value)) return false
    val year = value.substring(0, 4).toIntOrNull() ?: return false
    val month = value.substring(5, 7).toIntOrNull() ?: return false
    val day = value.substring(8, 10).toIntOrNull() ?: return false
    if (month !in 1..12) return false
    val leap = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    val days = when (month) { 2 -> if (leap) 29 else 28; 4, 6, 9, 11 -> 30; else -> 31 }
    return day in 1..days
}

fun newManualChargeEntryId(): String =
    "${kotlin.time.Clock.System.now().toEpochMilliseconds()}-${kotlin.random.Random.nextLong().toULong().toString(16)}"

expect fun createVoltaviaSettingsStore(platformContext: Any? = null): DataStore<Preferences>

fun createSettingsStore(storage: Storage<Preferences>): DataStore<Preferences> =
    // Do not replace a corrupt preferences file with emptyPreferences(): doing
    // so can destroy user data without a recovery path. Flow consumers surface
    // a read error; mutation then fails closed until the file is recovered.
    DataStoreFactory.create(storage = storage)

data class VoltaviaSettings(
    val themePreset: String = "EnergyGlass",
    val darkMode: Boolean = false,
    val useSystemTheme: Boolean = false,
    val accentHex: String = "",
    val textScale: Float = 1f,
    val reduceMotion: Boolean = false,
    val favoriteStationIds: Set<String> = emptySet(),
    val favoriteStationSnapshots: List<FavoriteStationSnapshot> = emptyList(),
    val favoriteStationSnapshotsNeedRecovery: Boolean = false,
    val stationFilter: String = "Tümü",
    val operatorFilter: String = "",
    val connectorFilter: String = "",
    val stationSort: String = "Yakına göre",
    val cityFilter: String = "",
    val districtFilter: String = "",
    val radiusKm: Double? = null,
    val vehicleName: String = "Togg T10X · V1 RWD Uzun Menzil",
    val batteryCapacityKwh: Int = 89,
    val connector: String = "CCS2",
    val batteryPercent: Int = 64,
    val consumptionWhPerKm: Int = 180,
    val reservePercent: Int = 15,
    val vehicleCatalogId: String = "togg-t10x-long",
    val vehicleProfileConfigured: Boolean = false,
    val drivingRouteJson: String = "",
    val stationFilterProfiles: List<StationFilterProfile> = emptyList(),
    val stationFilterProfilesNeedRecovery: Boolean = false,
    val manualChargeEntries: List<ManualChargeEntry> = emptyList(),
    val manualChargeEntriesNeedRecovery: Boolean = false,
    val onboardingCompleted: Boolean = false,
)

class VoltaviaSettingsRepository(private val store: DataStore<Preferences>) {
    private object Keys {
        val themePreset = stringPreferencesKey("theme_preset")
        val darkMode = booleanPreferencesKey("dark_mode")
        val useSystemTheme = booleanPreferencesKey("use_system_theme")
        val accentHex = stringPreferencesKey("accent_hex")
        val textScale = floatPreferencesKey("text_scale")
        val reduceMotion = booleanPreferencesKey("reduce_motion")
        val favorites = stringSetPreferencesKey("favorite_station_ids")
        val favoriteStationSnapshots = stringPreferencesKey("favorite_osm_snapshots_v1")
        val stationFilter = stringPreferencesKey("station_filter")
        val operatorFilter = stringPreferencesKey("station_operator_filter")
        val connectorFilter = stringPreferencesKey("connector_filter")
        val stationSort = stringPreferencesKey("station_sort")
        val cityFilter = stringPreferencesKey("station_city_filter")
        val districtFilter = stringPreferencesKey("station_district_filter")
        val stationRadiusKm = floatPreferencesKey("station_radius_km")
        val vehicleName = stringPreferencesKey("vehicle_name")
        val batteryCapacity = intPreferencesKey("battery_capacity_kwh")
        val connector = stringPreferencesKey("connector")
        val batteryPercent = intPreferencesKey("battery_percent")
        val consumption = intPreferencesKey("consumption_wh_per_km")
        val reserve = intPreferencesKey("reserve_percent")
        val vehicleCatalogId = stringPreferencesKey("vehicle_catalog_id")
        val vehicleProfileConfigured = booleanPreferencesKey("vehicle_profile_configured")
        val drivingRoute = stringPreferencesKey("last_driving_route_v1")
        val stationFilterProfiles = stringPreferencesKey("station_filter_profiles_v1")
        val manualChargeEntries = stringPreferencesKey("manual_charge_entries_v1")
        val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
    }

    val settings: Flow<VoltaviaSettings> = store.data.map { prefs ->
        VoltaviaSettings(
            // A missing key means a new install; keep any already-saved palette untouched.
            themePreset = prefs[Keys.themePreset] ?: "EnergyGlass",
            darkMode = prefs[Keys.darkMode] ?: false,
            // Missing keys preserve the previous explicit light/dark preference.
            useSystemTheme = prefs[Keys.useSystemTheme] ?: false,
            accentHex = prefs[Keys.accentHex] ?: "",
            textScale = (prefs[Keys.textScale] ?: 1f).coerceIn(1f, 1.3f),
            reduceMotion = prefs[Keys.reduceMotion] ?: false,
            favoriteStationIds = prefs[Keys.favorites] ?: emptySet(),
            favoriteStationSnapshots = FavoriteStationSnapshotCodec.decode(prefs[Keys.favoriteStationSnapshots]),
            favoriteStationSnapshotsNeedRecovery = prefs[Keys.favoriteStationSnapshots]?.let {
                FavoriteStationSnapshotCodec.decodeForUpdate(it) == null
            } ?: false,
            stationFilter = prefs[Keys.stationFilter] ?: "Tümü",
            operatorFilter = prefs[Keys.operatorFilter]?.trim().orEmpty(),
            connectorFilter = prefs[Keys.connectorFilter] ?: "",
            stationSort = prefs[Keys.stationSort] ?: "Yakına göre",
            cityFilter = prefs[Keys.cityFilter].orEmpty(),
            districtFilter = prefs[Keys.districtFilter].orEmpty(),
            radiusKm = prefs[Keys.stationRadiusKm]?.toDouble()?.takeIf { it.isFinite() && it in 1.0..30.0 },
            // Sanitize persisted input at the repository boundary so older or
            // externally edited preferences cannot feed out-of-range values to
            // sliders, estimates, or dashboard summaries.
            vehicleName = prefs[Keys.vehicleName]?.trim()?.takeIf { it.isNotEmpty() }
                ?: "Togg T10X · V1 RWD Uzun Menzil",
            batteryCapacityKwh = (prefs[Keys.batteryCapacity] ?: 89).coerceIn(20, 150),
            connector = prefs[Keys.connector]?.trim()?.takeIf { it.isNotEmpty() } ?: "CCS2",
            batteryPercent = (prefs[Keys.batteryPercent] ?: 64).coerceIn(0, 100),
            consumptionWhPerKm = (prefs[Keys.consumption] ?: 180).coerceIn(120, 350),
            reservePercent = (prefs[Keys.reserve] ?: 15).coerceIn(5, 40),
            vehicleCatalogId = prefs[Keys.vehicleCatalogId] ?: "togg-t10x-long",
            // Older releases wrote vehicle values only after an explicit save.
            vehicleProfileConfigured = prefs[Keys.vehicleProfileConfigured]
                ?: (prefs.contains(Keys.vehicleName) || prefs.contains(Keys.batteryCapacity) || prefs.contains(Keys.connector)),
            drivingRouteJson = prefs[Keys.drivingRoute].orEmpty(),
            stationFilterProfiles = StationFilterProfileCodec.decode(prefs[Keys.stationFilterProfiles]),
            stationFilterProfilesNeedRecovery = prefs[Keys.stationFilterProfiles]?.let {
                StationFilterProfileCodec.decodeForUpdate(it) == null
            } ?: false,
            manualChargeEntries = ManualChargeEntryCodec.decode(prefs[Keys.manualChargeEntries]),
            manualChargeEntriesNeedRecovery = prefs[Keys.manualChargeEntries]?.let {
                ManualChargeEntryCodec.decodeForUpdate(it) == null
            } ?: false,
            // Existing installs already have preferences and should not be
            // interrupted with first-run onboarding after upgrading.
            onboardingCompleted = prefs[Keys.onboardingCompleted]
                ?: (prefs.asMap().isNotEmpty()),
        )
    }

    suspend fun saveTheme(
        preset: String,
        darkMode: Boolean,
        accentHex: String,
        textScale: Float? = null,
        useSystemTheme: Boolean = false,
    ) {
        store.edit { prefs ->
            prefs[Keys.themePreset] = preset
            prefs[Keys.darkMode] = darkMode
            prefs[Keys.useSystemTheme] = useSystemTheme
            prefs[Keys.accentHex] = accentHex
            textScale?.let { prefs[Keys.textScale] = it.coerceIn(1f, 1.3f) }
        }
    }

    suspend fun saveReduceMotion(enabled: Boolean) {
        store.edit { it[Keys.reduceMotion] = enabled }
    }

    suspend fun saveFavorites(favorites: Set<String>, changedStation: ChargingStation? = null) {
        store.edit { prefs ->
            val previousRaw = prefs[Keys.favoriteStationSnapshots]
            val decoded = FavoriteStationSnapshotCodec.decodeForUpdate(previousRaw)
            val changedSnapshot = changedStation?.takeIf { it.id.startsWith("osm:") }
            // If the local snapshot key is damaged, keep its raw value intact. Favorite IDs
            // remain independently mutable; a new OSM snapshot write fails closed.
            if (shouldRejectDamagedFavoriteSnapshotWrite(changedSnapshot?.id, favorites, decoded != null)) {
                error("Saved favorite snapshots are damaged or use an unsupported schema; preserving the stored value.")
            }
            prefs[Keys.favorites] = favorites
            if (decoded != null) {
                val updated = decoded.associateBy { it.id }.toMutableMap()
                changedSnapshot?.let { station ->
                    if (station.id in favorites) {
                        val snapshot = station.toFavoriteSnapshot(kotlin.time.Clock.System.now().toEpochMilliseconds())
                        if (snapshot != null) updated[station.id] = snapshot
                    } else {
                        updated.remove(station.id)
                    }
                }
                updated.keys.retainAll(favorites)
                val snapshots = updated.values.toList()
                if (snapshots.isEmpty()) prefs.remove(Keys.favoriteStationSnapshots)
                else prefs[Keys.favoriteStationSnapshots] = FavoriteStationSnapshotCodec.encode(snapshots)
            }
        }
    }

    suspend fun saveStationFilter(filter: String) {
        store.edit { it[Keys.stationFilter] = filter }
    }

    /** Persist one discovery profile atomically so a partial write cannot restore mixed filters. */
    suspend fun saveStationDiscoveryPreferences(
        filter: String,
        operator: String?,
        connector: String?,
        radiusKm: Double?,
        city: String?,
        district: String?,
        sort: String,
    ) {
        store.edit { prefs ->
            prefs[Keys.stationFilter] = filter
            val normalizedOperator = operator?.trim().orEmpty()
            if (normalizedOperator.isEmpty()) prefs.remove(Keys.operatorFilter)
            else prefs[Keys.operatorFilter] = normalizedOperator
            prefs[Keys.connectorFilter] = connector.orEmpty()
            if (radiusKm == null || !radiusKm.isFinite() || radiusKm !in 1.0..30.0) prefs.remove(Keys.stationRadiusKm)
            else prefs[Keys.stationRadiusKm] = radiusKm.toFloat()
            prefs[Keys.cityFilter] = city.orEmpty()
            prefs[Keys.districtFilter] = district.takeIf { city != null }.orEmpty()
            prefs[Keys.stationSort] = sort
        }
    }

    suspend fun saveStationFilterProfile(profile: StationFilterProfile, replaceName: String? = null) {
        store.edit { prefs ->
            val current = StationFilterProfileCodec.decodeForUpdate(prefs[Keys.stationFilterProfiles])
                ?: error("Saved station profiles are damaged or use an unsupported schema; preserving the stored value.")
            val updated = (current.filterNot {
                it.name.equals(profile.name, ignoreCase = true) || (replaceName != null && it.name.equals(replaceName, ignoreCase = true))
            } + profile).takeLast(20)
            prefs[Keys.stationFilterProfiles] = StationFilterProfileCodec.encode(updated)
        }
    }

    suspend fun deleteStationFilterProfile(name: String) {
        store.edit { prefs ->
            val current = StationFilterProfileCodec.decodeForUpdate(prefs[Keys.stationFilterProfiles])
                ?: error("Saved station profiles are damaged or use an unsupported schema; preserving the stored value.")
            val updated = current.filterNot { it.name.equals(name, ignoreCase = true) }
            if (updated.isEmpty()) prefs.remove(Keys.stationFilterProfiles)
            else prefs[Keys.stationFilterProfiles] = StationFilterProfileCodec.encode(updated)
        }
    }

    suspend fun saveManualChargeEntries(entries: List<ManualChargeEntry>) {
        val normalized = entries.mapNotNull { entry ->
            if (entry.id.isBlank() || !isValidIsoDate(entry.dateIso) || !entry.energyKwh.isFinite() || entry.energyKwh !in 0.01..500.0) null
            else entry.copy(
                costTry = entry.costTry?.takeIf { it.isFinite() && it in 0.0..1_000_000.0 },
                location = entry.location?.trim()?.take(120)?.takeIf(String::isNotEmpty),
                note = entry.note?.trim()?.take(300)?.takeIf(String::isNotEmpty),
            )
        }.distinctBy { it.id }.takeLast(500)
        store.edit { prefs ->
            check(ManualChargeEntryCodec.decodeForUpdate(prefs[Keys.manualChargeEntries]) != null) {
                "Saved manual history is damaged or uses an unsupported schema; preserving the stored value."
            }
            if (normalized.isEmpty()) prefs.remove(Keys.manualChargeEntries)
            else prefs[Keys.manualChargeEntries] = ManualChargeEntryCodec.encode(normalized)
        }
    }

    suspend fun saveOperatorFilter(operator: String?) {
        store.edit { prefs ->
            val normalized = operator?.trim().orEmpty()
            if (normalized.isEmpty()) prefs.remove(Keys.operatorFilter)
            else prefs[Keys.operatorFilter] = normalized
        }
    }

    suspend fun saveConnectorFilter(filter: String?) {
        store.edit { it[Keys.connectorFilter] = filter.orEmpty() }
    }

    suspend fun saveStationSort(sort: String) {
        store.edit { it[Keys.stationSort] = sort }
    }

    suspend fun saveStationRegion(city: String?, district: String?) {
        store.edit { prefs ->
            prefs[Keys.cityFilter] = city.orEmpty()
            prefs[Keys.districtFilter] = district.takeIf { city != null }.orEmpty()
        }
    }

    suspend fun saveStationRadius(radiusKm: Double?) {
        store.edit { prefs ->
            if (radiusKm == null || !radiusKm.isFinite() || radiusKm !in 1.0..30.0) {
                prefs.remove(Keys.stationRadiusKm)
            } else {
                prefs[Keys.stationRadiusKm] = radiusKm.toFloat()
            }
        }
    }

    suspend fun saveVehicle(settings: VoltaviaSettings) {
        store.edit { prefs ->
            prefs[Keys.vehicleName] = settings.vehicleName
            prefs[Keys.batteryCapacity] = settings.batteryCapacityKwh
            prefs[Keys.connector] = settings.connector
            prefs[Keys.batteryPercent] = settings.batteryPercent
            prefs[Keys.consumption] = settings.consumptionWhPerKm
            prefs[Keys.reserve] = settings.reservePercent
            prefs[Keys.vehicleCatalogId] = settings.vehicleCatalogId
            prefs[Keys.vehicleProfileConfigured] = true
        }
    }

    suspend fun saveDrivingRoute(plan: DrivingRoutePlan?) {
        store.edit { prefs ->
            if (plan == null) prefs.remove(Keys.drivingRoute)
            else prefs[Keys.drivingRoute] = DrivingRoutePlanCodec.encode(plan)
        }
    }

    suspend fun completeOnboarding() {
        store.edit { it[Keys.onboardingCompleted] = true }
    }
}

internal const val voltaviaSettingsFileName = SETTINGS_FILE
