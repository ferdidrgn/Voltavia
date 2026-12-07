package com.ferdidrgn.voltavia.kmp.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.Storage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlanCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val SETTINGS_FILE = "voltavia.preferences_pb"

expect fun createVoltaviaSettingsStore(platformContext: Any? = null): DataStore<Preferences>

fun createSettingsStore(storage: Storage<Preferences>): DataStore<Preferences> =
    DataStoreFactory.create(
        storage = storage,
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    )

data class VoltaviaSettings(
    val themePreset: String = "EnergyGlass",
    val darkMode: Boolean = false,
    val useSystemTheme: Boolean = false,
    val accentHex: String = "",
    val textScale: Float = 1f,
    val favoriteStationIds: Set<String> = emptySet(),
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
    val onboardingCompleted: Boolean = false,
)

class VoltaviaSettingsRepository(private val store: DataStore<Preferences>) {
    private object Keys {
        val themePreset = stringPreferencesKey("theme_preset")
        val darkMode = booleanPreferencesKey("dark_mode")
        val useSystemTheme = booleanPreferencesKey("use_system_theme")
        val accentHex = stringPreferencesKey("accent_hex")
        val textScale = floatPreferencesKey("text_scale")
        val favorites = stringSetPreferencesKey("favorite_station_ids")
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
            favoriteStationIds = prefs[Keys.favorites] ?: emptySet(),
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

    suspend fun saveFavorites(favorites: Set<String>) {
        store.edit { it[Keys.favorites] = favorites }
    }

    suspend fun saveStationFilter(filter: String) {
        store.edit { it[Keys.stationFilter] = filter }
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
