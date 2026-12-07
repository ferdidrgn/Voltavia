@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ferdidrgn.voltavia.kmp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.data.VoltaviaSettings
import com.ferdidrgn.voltavia.kmp.core.data.VoltaviaSettingsRepository
import com.ferdidrgn.voltavia.kmp.core.data.EpdkLiveStationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.data.OverpassNearbyCommunityStationsRepository
import com.ferdidrgn.voltavia.kmp.core.data.OsmRoutePlannerRepository
import com.ferdidrgn.voltavia.kmp.core.domain.route.PlanDrivingRoute
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlanCodec
import com.ferdidrgn.voltavia.kmp.core.domain.stations.NearbyCommunityStations
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.domain.stations.StationCatalogSnapshot
import com.ferdidrgn.voltavia.kmp.core.domain.geo.calculateDistanceKm
import com.ferdidrgn.voltavia.kmp.feature.stations.domain.StationSortOrder
import com.ferdidrgn.voltavia.kmp.feature.stations.domain.discoverStations
import com.ferdidrgn.voltavia.kmp.feature.stations.domain.toggleStationFavorite
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDiscoveryAction
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDiscoveryStateHolder
import com.ferdidrgn.voltavia.kmp.core.designsystem.ThemePreset
import com.ferdidrgn.voltavia.kmp.core.designsystem.ThemePresetPicker
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaCard
import com.ferdidrgn.voltavia.kmp.core.designsystem.wcagContrastRatio
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTextField
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTheme
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.NearbyCommunityNotice
import com.ferdidrgn.voltavia.kmp.core.model.NoticeTone
import com.ferdidrgn.voltavia.kmp.core.model.StationFilters
import com.ferdidrgn.voltavia.kmp.core.platform.supportsForegroundMapLocation
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformSystemBars
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformBackHandler
import com.ferdidrgn.voltavia.kmp.feature.home.MapHomeScreen
import com.ferdidrgn.voltavia.kmp.feature.home.HomeDashboardScreen
import com.ferdidrgn.voltavia.kmp.feature.onboarding.VoltaviaOnboarding
import com.ferdidrgn.voltavia.kmp.feature.onboarding.VoltaviaSplash
import com.ferdidrgn.voltavia.kmp.core.domain.operator.summarizeOperators
import com.ferdidrgn.voltavia.kmp.core.domain.analytics.StationInsightScope
import com.ferdidrgn.voltavia.kmp.core.domain.operator.isKnownOperatorName
import com.ferdidrgn.voltavia.kmp.core.domain.operator.OperatorSummary
import com.ferdidrgn.voltavia.kmp.feature.operators.OperatorDetailScreen
import com.ferdidrgn.voltavia.kmp.feature.history.ChargingHistoryScreen
import com.ferdidrgn.voltavia.kmp.feature.route.RoutePlannerScreen
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDetailScreen
import com.ferdidrgn.voltavia.kmp.feature.stations.StationsScreen
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.domain.vehicle.estimateUsableRangeKm
import com.ferdidrgn.voltavia.kmp.core.domain.route.googleMapsDirectionsUrl
import com.ferdidrgn.voltavia.kmp.feature.vehicle.VehicleProfileScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.withContext

private fun CoroutineScope.launchSafely(
    snackbarState: SnackbarHostState,
    failureMessage: String = "Değişiklik kaydedilemedi. Lütfen tekrar dene.",
    action: suspend () -> Unit,
) = launch {
    try {
        action()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        snackbarState.showSnackbar(failureMessage)
    }
}

private enum class AppTab(val title: String, val icon: VoltaviaIconKind) {
    Home("Ana sayfa", VoltaviaIconKind.Home),
    Map("Harita", VoltaviaIconKind.MapPin),
    Stations("İstasyonlar", VoltaviaIconKind.Bolt),
    Route("Yol planı", VoltaviaIconKind.Route),
    History("Geçmiş", VoltaviaIconKind.Bolt),
    Operator("Operatör", VoltaviaIconKind.Bolt),
    Vehicle("Aracım", VoltaviaIconKind.Car),
    Profile("Profil", VoltaviaIconKind.Profile),
}

private data class CatalogUiSummary(
    val sourceStations: List<ChargingStation>,
    val connector: String,
    val stationIds: Set<String>,
    val connectorMatchCount: Int,
    val hasKnownAvailability: Boolean,
)

private fun VehicleProfile.toSettings() = VoltaviaSettings(
    vehicleName = name,
    batteryCapacityKwh = batteryCapacityKwh,
    connector = connector,
    batteryPercent = currentBatteryPercent,
    consumptionWhPerKm = consumptionWhPerKm,
    reservePercent = reservePercent,
    vehicleCatalogId = catalogId,
)

@Composable
fun VoltaviaApp(
    settingsRepository: VoltaviaSettingsRepository,
    stationRepository: StationCatalogRepository = EpdkLiveStationCatalogRepository(),
) {
    val uriHandler = LocalUriHandler.current
    // Only users without a saved choice receive EnergyGlass. Existing stored
    // palette names remain resolvable and are not rewritten during restore.
    var palette by remember { mutableStateOf(ThemePreset.EnergyGlass) }
    var darkMode by remember { mutableStateOf(false) }
    var useSystemTheme by remember { mutableStateOf(false) }
    var accentHex by remember { mutableStateOf("") }
    var savedAccentHex by remember { mutableStateOf("") }
    var customAccent by remember { mutableStateOf<Color?>(null) }
    var textScale by remember { mutableFloatStateOf(1f) }
    var selectedTab by remember { mutableStateOf(AppTab.Home) }
    var isMapFullScreen by rememberSaveable { mutableStateOf(false) }
    var operatorReturnTab by remember { mutableStateOf(AppTab.Home) }
    var operatorReturnStation by remember { mutableStateOf<ChargingStation?>(null) }
    var selectedOperatorName by remember { mutableStateOf<String?>(null) }
    var historyReturnTab by remember { mutableStateOf(AppTab.Home) }
    var vehicleReturnTab by remember { mutableStateOf(AppTab.Home) }
    var selectedStation by remember { mutableStateOf<ChargingStation?>(null) }
    var selectedMapStationId by remember { mutableStateOf<String?>(null) }
    var plannedRoute by remember { mutableStateOf<DrivingRoutePlan?>(null) }
    var focusStationSearchOnOpen by remember { mutableStateOf(false) }
    var userLocation by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var locationSearchVersion by remember { mutableIntStateOf(0) }
    var nearbyCommunity by remember { mutableStateOf<NearbyCommunityStations?>(null) }
    var nearbyLoading by remember { mutableStateOf(false) }
    var nearbyFailure by remember { mutableStateOf<String?>(null) }
    var nearbyEpdkDuplicateCount by remember { mutableIntStateOf(0) }
    var nearbyRequestId by remember { mutableIntStateOf(0) }
    var lastNearbySearch by remember { mutableStateOf<NearbySearchArea?>(null) }
    var uniqueNearbyStations by remember { mutableStateOf(emptyList<ChargingStation>()) }
    val nearbyRepository = remember { OverpassNearbyCommunityStationsRepository() }
    val planDrivingRoute = remember { PlanDrivingRoute(OsmRoutePlannerRepository()) }
    val discoveryStateHolder = remember { StationDiscoveryStateHolder() }
    val discoveryState by discoveryStateHolder.state.collectAsState()
    var vehicle by remember { mutableStateOf(VehicleProfile("Togg T10X · V1 RWD Uzun Menzil", 89, "CCS2", 64, 170, 15, "togg-t10x-long")) }
    var vehicleProfileConfigured by remember { mutableStateOf(false) }
    var settingsResolved by remember { mutableStateOf(false) }
    var onboardingCompleted by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(false) }
    val resolvedStationRepository = remember(stationRepository) { stationRepository }
    var catalogLoadAttempt by remember { mutableIntStateOf(0) }
    var stationCatalog by remember {
        mutableStateOf(StationCatalogSnapshot(
            stations = emptyList(),
            sourceLabel = "EPDK · çevrimiçi sorgu ve paket yedeği",
            isDemoData = false,
            notice = "İstasyon kataloğu yükleniyor.",
            isLoading = true,
        ))
    }
    LaunchedEffect(resolvedStationRepository, catalogLoadAttempt) {
        stationCatalog = stationCatalog.copy(isLoading = true, loadFailed = false)
        try {
            // Let the dashboard paint its honest loading state before the
            // multi-megabyte packaged catalog is read and parsed in background.
            withFrameNanos { }
            // Paint the bundled public catalog first so offline/429 conditions do
            // not hold the dashboard and map behind a network timeout.
            val bundled = resolvedStationRepository.loadSnapshot()
            stationCatalog = bundled.copy(isLoading = false, loadFailed = false)
            // Keep the online EPDK update as a background refresh. The app keeps
            // rendering bundled data and replaces it only after a valid response.
            val refreshed = resolvedStationRepository.refreshSnapshot()
            stationCatalog = refreshed.copy(isLoading = false, loadFailed = false)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            stationCatalog = stationCatalog.copy(
                isLoading = false,
                loadFailed = true,
                notice = "Paket içindeki EPDK istasyon kataloğu okunamadı.",
                refreshWarning = null,
            )
        }
    }
    var catalogUiSummary by remember { mutableStateOf<CatalogUiSummary?>(null) }
    LaunchedEffect(stationCatalog.stations, vehicle.connector) {
        val stations = stationCatalog.stations
        val connector = vehicle.connector
        catalogUiSummary = withContext(Dispatchers.Default) {
            CatalogUiSummary(
                sourceStations = stations,
                connector = connector,
                stationIds = stations.mapTo(mutableSetOf()) { it.id },
                connectorMatchCount = stations.count { station ->
                    station.connectors.any { it.equals(connector, ignoreCase = true) }
                },
                hasKnownAvailability = stations.any {
                    it.availability != com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus.Unknown
                },
            )
        }
    }
    val currentCatalogUiSummary = catalogUiSummary?.takeIf {
        it.sourceStations === stationCatalog.stations && it.connector == vehicle.connector
    }
    val retryCatalogLoad = { catalogLoadAttempt++; Unit }
    val openVehicleProfile = {
        vehicleReturnTab = selectedTab
        selectedTab = AppTab.Vehicle
    }
    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val tabStateHolder = rememberSaveableStateHolder()

    LaunchedEffect(locationSearchVersion, discoveryState.radiusKm) {
        val location = userLocation ?: return@LaunchedEffect
        if (locationSearchVersion == 0) return@LaunchedEffect
        val requestId = ++nearbyRequestId
        val requestRadiusKm = discoveryState.radiusKm ?: DEFAULT_NEARBY_RADIUS_KM
        val lastArea = lastNearbySearch
        val previousResultsAreNearby = lastArea != null && calculateDistanceKm(
            lastArea.latitude, lastArea.longitude, location.first, location.second,
        )?.let { it <= MAX_STALE_RESULT_CENTER_DISTANCE_KM } == true
        if (!previousResultsAreNearby) {
            nearbyCommunity = null
            lastNearbySearch = null
        }
        nearbyLoading = true
        nearbyFailure = null
        try {
            val result = nearbyRepository.loadNearby(
                latitude = location.first,
                longitude = location.second,
                radiusKm = requestRadiusKm,
            )
            nearbyCommunity = result
            lastNearbySearch = NearbySearchArea(location.first, location.second, requestRadiusKm)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            nearbyFailure = failure.message ?: "Yakındaki topluluk kayıtları alınamadı. EPDK kataloğu gösterilmeye devam ediyor."
        } finally {
            if (nearbyRequestId == requestId) nearbyLoading = false
        }
    }

    LaunchedEffect(stationCatalog.stations, nearbyCommunity) {
        val communityStations = nearbyCommunity?.stations.orEmpty()
        val (unique, epdkDuplicates) = withContext(Dispatchers.Default) {
            val retained = communityStations.filterNot { communityStation ->
                val communityLat = communityStation.latitude
                val communityLon = communityStation.longitude
                communityLat != null && communityLon != null && stationCatalog.stations.any { regulatorStation ->
                    val lat = regulatorStation.latitude
                    val lon = regulatorStation.longitude
                    lat != null && lon != null && calculateDistanceKm(
                        lat, lon, communityLat, communityLon,
                    )?.let { distance -> distance <= EPDK_OSM_DEDUPLICATION_KM } == true
                }
            }
            retained to (communityStations.size - retained.size)
        }
        uniqueNearbyStations = unique
        nearbyEpdkDuplicateCount = epdkDuplicates
    }

    LaunchedEffect(settingsRepository) {
        settingsRepository.settings.catch { failure ->
            if (failure is CancellationException) throw failure
            snackbarState.showSnackbar("Kaydedilmiş ayarlar okunamadı; varsayılan profil kullanılıyor.")
            emit(VoltaviaSettings())
        }.collect { settings ->
            palette = ThemePreset.entries.firstOrNull { it.name == settings.themePreset } ?: ThemePreset.EnergyGlass
            darkMode = settings.darkMode
            useSystemTheme = settings.useSystemTheme
            accentHex = settings.accentHex
            savedAccentHex = settings.accentHex
            textScale = settings.textScale.coerceIn(1f, 1.3f)
            customAccent = settings.accentHex.removePrefix("#").takeIf { it.length == 6 }
                ?.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
            discoveryStateHolder.dispatch(
                StationDiscoveryAction.PreferencesRestored(
                    filter = settings.stationFilter.takeUnless {
                        stationCatalog.stations.none { station -> station.availability != com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus.Unknown } && it == "Uygun"
                    } ?: "Tümü",
                    operatorName = settings.operatorFilter.takeIf { it.isNotBlank() },
                    connector = settings.connectorFilter.takeIf { it.isNotBlank() },
                    city = settings.cityFilter.takeIf { it.isNotBlank() },
                    district = settings.districtFilter.takeIf { it.isNotBlank() },
                    sortMode = settings.stationSort,
                    favoriteIds = settings.favoriteStationIds,
                    radiusKm = settings.radiusKm,
                ),
            )
            vehicle = VehicleProfile(
                name = settings.vehicleName,
                batteryCapacityKwh = settings.batteryCapacityKwh,
                connector = settings.connector,
                currentBatteryPercent = settings.batteryPercent,
                consumptionWhPerKm = settings.consumptionWhPerKm,
                reservePercent = settings.reservePercent,
                catalogId = settings.vehicleCatalogId,
            )
            vehicleProfileConfigured = settings.vehicleProfileConfigured
            plannedRoute = DrivingRoutePlanCodec.decode(settings.drivingRouteJson)
            onboardingCompleted = settings.onboardingCompleted
            settingsResolved = true
        }
    }
    LaunchedEffect(stationCatalog.isLoading, stationCatalog.loadFailed, currentCatalogUiSummary, discoveryState.favoriteIds) {
        val catalogStationIds = currentCatalogUiSummary?.stationIds ?: return@LaunchedEffect
        if (!stationCatalog.isLoading && !stationCatalog.loadFailed) {
            val availableFavorites = discoveryState.favoriteIds.filterTo(mutableSetOf()) {
                it in catalogStationIds || it.startsWith("osm:")
            }
            if (availableFavorites != discoveryState.favoriteIds) {
                discoveryStateHolder.dispatch(StationDiscoveryAction.FavoritesChanged(availableFavorites))
                scope.launchSafely(snackbarState) { settingsRepository.saveFavorites(availableFavorites) }
            }
        }
    }

    val effectiveDarkMode = if (useSystemTheme) isSystemInDarkTheme() else darkMode
    VoltaviaTheme(palette, effectiveDarkMode, customAccent, textScale) {
        val screenBackground = if (!settingsResolved || !onboardingCompleted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.background
        }
        PlatformSystemBars(background = screenBackground, darkIcons = screenBackground.luminance() > .5f)
        val colors = MaterialTheme.colorScheme
        val nearbyNotice = when {
            nearbyFailure != null -> NearbyCommunityNotice(
                message = buildString {
                    append(nearbyFailure)
                    if (nearbyCommunity != null) {
                        val radius = lastNearbySearch?.radiusKm?.toInt()
                        append(" Son başarılı arama")
                        if (radius != null) append(" yaklaşık $radius km kapsamındaydı")
                        append("; kayıtlar yenileme tamamlanana kadar gösteriliyor.")
                    }
                },
                tone = NoticeTone.Error,
            )
            nearbyCommunity?.skippedRecordCount?.let { it > 0 } == true -> NearbyCommunityNotice(
                message = "${nearbyCommunity?.skippedRecordCount} hatalı OSM kaydı atlandı.",
                tone = NoticeTone.Warning,
            )
            nearbyCommunity != null && nearbyCommunity?.stations.isNullOrEmpty() -> NearbyCommunityNotice(
                message = "Bu arama yarıçapında OSM topluluk kaydı bulunamadı. EPDK kataloğu gösterilmeye devam ediyor.",
                tone = NoticeTone.Info,
            )
            nearbyCommunity != null && uniqueNearbyStations.isEmpty() -> NearbyCommunityNotice(
                message = "${nearbyEpdkDuplicateCount} yakın OSM kaydı EPDK noktalarıyla eşleşti; mükerrerleri göstermeyip EPDK kayıtlarını koruduk.",
                tone = NoticeTone.Info,
            )
            nearbyCommunity != null && ((nearbyCommunity?.duplicateCount ?: 0) > 0 || nearbyEpdkDuplicateCount > 0) -> NearbyCommunityNotice(
                message = buildString {
                    val repeated = nearbyCommunity?.duplicateCount ?: 0
                    if (repeated > 0) append("${repeated} yinelenen OSM kaydı")
                    if (nearbyEpdkDuplicateCount > 0) {
                        if (isNotEmpty()) append(" · ")
                        append("${nearbyEpdkDuplicateCount} OSM kaydı EPDK ile eşleşti")
                    }
                    append(". ${uniqueNearbyStations.size} farklı topluluk istasyonu eklendi.")
                },
                tone = NoticeTone.Info,
            )
            else -> null
        }
        // Primary destinations should return to the dashboard on system Back.
        // Detail destinations provide their own more specific Back handlers.
        PlatformBackHandler(
            enabled = selectedStation == null && selectedTab in setOf(
                AppTab.Map,
                AppTab.Stations,
                AppTab.Route,
                AppTab.Profile,
            ),
            onBack = {
                if (selectedTab == AppTab.Map && isMapFullScreen) {
                    isMapFullScreen = false
                } else {
                    selectedTab = AppTab.Home
                }
            },
        )
        LaunchedEffect(selectedTab) {
            if (selectedTab != AppTab.Map) isMapFullScreen = false
        }
        var discoveryCatalog by remember { mutableStateOf(emptyList<ChargingStation>()) }
        LaunchedEffect(stationCatalog.stations, uniqueNearbyStations) {
            val regulatorStations = stationCatalog.stations
            val communityStations = uniqueNearbyStations
            discoveryCatalog = withContext(Dispatchers.Default) {
                (regulatorStations + communityStations).distinctBy { it.id }
            }
        }
        var locatedStations by remember { mutableStateOf(emptyList<ChargingStation>()) }
        LaunchedEffect(discoveryCatalog, userLocation) {
            val stations = discoveryCatalog
            val location = userLocation
            locatedStations = withContext(Dispatchers.Default) {
                stations.map { station ->
                    val distance = if (location == null) {
                        station.distanceKm
                    } else {
                        val latitude = station.latitude
                        val longitude = station.longitude
                        if (latitude == null || longitude == null) null
                        else calculateDistanceKm(location.first, location.second, latitude, longitude)
                    }
                    station.copy(distanceKm = distance)
                }
            }
        }
        var filteredStations by remember { mutableStateOf(emptyList<ChargingStation>()) }
        LaunchedEffect(locatedStations, discoveryState, vehicle.connector) {
            val stations = locatedStations
            val filterState = discoveryState
            val connector = vehicle.connector
            val filters = StationFilters(
                query = filterState.query,
                operatorName = filterState.operatorName,
                maximumDistanceKm = filterState.radiusKm,
                connector = filterState.connector,
                city = filterState.city,
                district = filterState.district,
                compatibleConnector = if (filterState.filter == "Araç uyumlu") connector else null,
                minimumPowerKw = when (filterState.filter) {
                    "Hızlı şarj" -> 50.0
                    "Güç ≥ 100 kW" -> 100.0
                    "Güç ≥ 150 kW" -> 150.0
                    else -> null
                },
                status = if (filterState.filter == "Uygun") com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus.Available else null,
                favoritesOnly = filterState.filter == "Favoriler",
            )
            val favoriteIds = filterState.favoriteIds
            val sortOrder = if (filterState.sortMode == "En güçlü") StationSortOrder.HighestPowerFirst else StationSortOrder.NearestFirst
            filteredStations = withContext(Dispatchers.Default) {
                discoverStations(stations, filters, favoriteIds, sortOrder)
            }
        }
        // A map peek is meaningful only while its station remains in the active
        // discovery results. Clear the ID as soon as search/filters hide it so
        // restoring a filter does not unexpectedly resurrect an old selection.
        LaunchedEffect(selectedMapStationId, filteredStations) {
            val selectedId = selectedMapStationId ?: return@LaunchedEffect
            if (filteredStations.none { it.id == selectedId }) {
                selectedMapStationId = null
            }
        }
        val mapStation = selectedMapStationId?.let { selectedId ->
            filteredStations.firstOrNull { it.id == selectedId }
        }
        var operatorPreviews by remember { mutableStateOf(emptyList<OperatorSummary>()) }
        LaunchedEffect(stationCatalog.stations) {
            val stations = stationCatalog.stations
            operatorPreviews = withContext(Dispatchers.Default) { summarizeOperators(stations) }
        }
        var operatorStations by remember { mutableStateOf(emptyList<ChargingStation>()) }
        LaunchedEffect(locatedStations, selectedOperatorName) {
            val stations = locatedStations
            val operatorName = selectedOperatorName?.trim()
            operatorStations = withContext(Dispatchers.Default) {
                stations.filter { it.operatorName.trim().equals(operatorName, ignoreCase = true) }
                    .distinctBy { it.id }
                    .sortedWith(compareBy(nullsLast()) { it.distanceKm })
            }
        }
        var favoriteStations by remember { mutableStateOf(emptyList<ChargingStation>()) }
        LaunchedEffect(locatedStations, discoveryState.favoriteIds) {
            val stations = locatedStations
            val favorites = discoveryState.favoriteIds
            favoriteStations = withContext(Dispatchers.Default) {
                stations.filter { it.id in favorites }.take(3)
            }
        }
        val openOperator: (String) -> Unit = { name ->
            val normalizedName = name.trim()
            if (!isKnownOperatorName(normalizedName)) {
                scope.launchSafely(snackbarState) { snackbarState.showSnackbar("Bu istasyon için operatör bilgisi bulunmuyor.") }
            } else {
                operatorReturnTab = selectedTab
                operatorReturnStation = selectedStation
                selectedOperatorName = normalizedName
                selectedStation = null
                selectedTab = AppTab.Operator
            }
        }

        Scaffold(
            modifier = Modifier.testTag("app-theme-root"),
            containerColor = colors.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarState) },
            bottomBar = {
                if (settingsResolved && onboardingCompleted && selectedStation == null && selectedTab != AppTab.Operator && !(selectedTab == AppTab.Map && isMapFullScreen)) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        // Keep all five destinations readable when either the
                        // system or in-app text scaling makes labels too wide.
                        val compactBottomNavigation = LocalDensity.current.fontScale >= 1.25f || maxWidth <= 360.dp
                        NavigationBar(
                            containerColor = colors.surface,
                            contentColor = colors.onSurface,
                            tonalElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            AppTab.entries.filter { it != AppTab.Vehicle && it != AppTab.History && it != AppTab.Operator }.forEach { item ->
                                NavigationBarItem(
                                    selected = selectedTab == item,
                                    onClick = { selectedTab = item },
                                    icon = { VoltaviaIcon(item.icon, tint = if (selectedTab == item) colors.primary else colors.onSurface.copy(alpha = .68f), contentDescription = item.title) },
                                    modifier = Modifier.semantics { contentDescription = item.title }.testTag("nav-${item.name}"),
                                    label = if (compactBottomNavigation) null else ({ Text(item.title, maxLines = 1) }),
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.primary,
                                        selectedTextColor = colors.primary,
                                        indicatorColor = colors.primary.copy(alpha = .12f),
                                        unselectedIconColor = colors.onSurface.copy(alpha = .68f),
                                        unselectedTextColor = colors.onSurface.copy(alpha = .68f),
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        ) { insets ->
            when {
                !settingsResolved -> VoltaviaSplash(onContinue = {})
                !onboardingCompleted && !showOnboarding -> VoltaviaSplash(onContinue = { showOnboarding = true })
                !onboardingCompleted -> VoltaviaOnboarding(
                    onBackToSplash = { showOnboarding = false },
                    onSkip = {
                        scope.launchSafely(snackbarState) { settingsRepository.completeOnboarding() }
                        selectedTab = AppTab.Home
                        onboardingCompleted = true
                    },
                    onFinish = {
                        scope.launchSafely(snackbarState) { settingsRepository.completeOnboarding() }
                        selectedTab = AppTab.Home
                        onboardingCompleted = true
                    },
                )
                else -> tabStateHolder.SaveableStateProvider(
            key = if (selectedStation == null) selectedTab.name else "station-detail",
        ) {
                when (val station = selectedStation) {
                null -> when (selectedTab) {
                    AppTab.Home -> HomeDashboardScreen(
                        vehicle = vehicle,
                        vehicleProfileConfigured = vehicleProfileConfigured,
                        drivingRoute = plannedRoute,
                        operatorPreviews = operatorPreviews,
                        favoriteStations = favoriteStations,
                        insightFavoriteIds = discoveryState.favoriteIds,
                        favoriteCount = discoveryState.favoriteIds.size,
                        catalogCount = stationCatalog.stations.size,
                        catalogStations = stationCatalog.stations,
                        catalogSourceLabel = stationCatalog.sourceLabel,
                        nearbyStationCount = uniqueNearbyStations.size,
                        nearbyLoading = nearbyLoading,
                        nearbySearchCompleted = lastNearbySearch != null,
                        nearbyFailure = nearbyFailure,
                        connectorMatchCount = currentCatalogUiSummary?.connectorMatchCount,
                        isDemoCatalog = stationCatalog.isDemoData,
                        catalogNotice = stationCatalog.notice,
                        catalogLoading = stationCatalog.isLoading,
                        catalogLoadFailed = stationCatalog.loadFailed,
                        catalogRefreshWarning = stationCatalog.refreshWarning,
                        catalogRefreshRetryAfterEpochMillis = stationCatalog.refreshRetryAfterEpochMillis,
                        onRetryCatalog = retryCatalogLoad,
                        onOpenMap = { selectedTab = AppTab.Map },
                        onOpenStations = {
                            focusStationSearchOnOpen = false
                            discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(""))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected("Tümü"))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.OperatorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRadius(null) }
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(null, null))
                            selectedTab = AppTab.Stations
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationFilter("Tümü") }
                            scope.launchSafely(snackbarState) { settingsRepository.saveOperatorFilter(null) }
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(null) }
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(null, null) }
                        },
                        onOpenStationSearch = {
                            focusStationSearchOnOpen = true
                            discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(""))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected("Tümü"))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.OperatorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRadius(null) }
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(null, null))
                            selectedTab = AppTab.Stations
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationFilter("Tümü") }
                            scope.launchSafely(snackbarState) { settingsRepository.saveOperatorFilter(null) }
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(null) }
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(null, null) }
                        },
                        onOpenFavorites = {
                            focusStationSearchOnOpen = false
                            discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(""))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected("Favoriler"))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRadius(null) }
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(null, null))
                            selectedTab = AppTab.Stations
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationFilter("Favoriler") }
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(null) }
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(null, null) }
                        },
                        onOpenFavoriteStation = { selectedStation = it },
                        onOpenRoute = { selectedTab = AppTab.Route },
                        onOpenVehicle = openVehicleProfile,
                        onOpenHistory = { historyReturnTab = AppTab.Home; selectedTab = AppTab.History },
                        onOpenOperator = openOperator,
                        onOpenInsightResults = { scopeFilter ->
                            val filter = when (scopeFilter) {
                                StationInsightScope.Catalog -> "Tümü"
                                StationInsightScope.Favorites -> "Favoriler"
                                StationInsightScope.VehicleCompatible -> "Araç uyumlu"
                            }
                            discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(""))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected(filter))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.OperatorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(null, null))
                            focusStationSearchOnOpen = false
                            selectedTab = AppTab.Stations
                            scope.launchSafely(snackbarState) {
                                settingsRepository.saveStationFilter(filter)
                                settingsRepository.saveOperatorFilter(null)
                                settingsRepository.saveConnectorFilter(null)
                                settingsRepository.saveStationRadius(null)
                                settingsRepository.saveStationRegion(null, null)
                            }
                        },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Map -> MapHomeScreen(
                        station = mapStation,
                        stations = filteredStations,
                        regionStations = locatedStations,
                        hasDistanceData = locatedStations.any { it.distanceKm != null },
                        nearbyLoading = nearbyLoading,
                        nearbyNotice = nearbyNotice,
                        nearbyStationCount = uniqueNearbyStations.size,
                        isDemoCatalog = stationCatalog.isDemoData,
                        catalogSourceLabel = stationCatalog.sourceLabel,
                        catalogRefreshWarning = stationCatalog.refreshWarning,
                        catalogRefreshRetryAfterEpochMillis = stationCatalog.refreshRetryAfterEpochMillis,
                        availabilityFilterEnabled = currentCatalogUiSummary?.hasKnownAvailability == true,
                        catalogLoading = stationCatalog.isLoading,
                        catalogLoadFailed = stationCatalog.loadFailed,
                        onRetryCatalog = retryCatalogLoad,
                        vehicle = vehicle,
                        drivingRoute = plannedRoute,
                        query = discoveryState.query,
                        selectedQuickFilter = discoveryState.filter,
                        selectedOperator = discoveryState.operatorName,
                        selectedConnector = discoveryState.connector,
                        selectedRadiusKm = discoveryState.radiusKm,
                        selectedCity = discoveryState.city,
                        selectedDistrict = discoveryState.district,
                        favoriteCount = discoveryState.favoriteIds.size,
                        vehicleProfileConfigured = vehicleProfileConfigured,
                        onQueryChange = { discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(it)) },
                        onSeeStations = { focusStationSearchOnOpen = false; selectedTab = AppTab.Stations },
                        onQuickFilter = { value ->
                            val filter = when (value) {
                                "Hızlı" -> "Hızlı şarj"
                                "Aracıma uygun" -> "Araç uyumlu"
                                else -> value
                            }
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected(filter))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationFilter(filter) }
                            focusStationSearchOnOpen = false
                        },
                        onOperatorChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.OperatorSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveOperatorFilter(it) }
                        },
                        onClearConnector = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(null) }
                        },
                        onClearRadius = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRadius(null) }
                        },
                        onClearCity = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(null, null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(null, null) }
                        },
                        onClearDistrict = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(discoveryState.city, null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(discoveryState.city, null) }
                        },
                        onConnectorChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(it) }
                        },
                        onRadiusChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRadius(it) }
                        },
                        onRegionChange = { city, district ->
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(city, district))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(city, district) }
                        },
                        onStationMarkerClick = { selectedMapStationId = it },
                        onOpenStationDetail = { selectedStation = it },
                        onUserLocationChanged = { latitude, longitude ->
                            userLocation = latitude to longitude
                            locationSearchVersion++
                        },
                        onOpenVehicle = openVehicleProfile,
                        onOpenThemes = { selectedTab = AppTab.Profile },
                        isFullScreen = isMapFullScreen,
                        onFullScreenChange = { isMapFullScreen = it },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Stations -> StationsScreen(
                        stations = filteredStations,
                        regionStations = locatedStations,
                        nearbyLoading = nearbyLoading,
                        nearbyNotice = nearbyNotice,
                        nearbyStationCount = uniqueNearbyStations.size,
                        query = discoveryState.query,
                        selectedFilter = discoveryState.filter,
                        selectedOperator = discoveryState.operatorName,
                        vehicleConnector = vehicle.connector,
                        selectedConnector = discoveryState.connector,
                        selectedRadiusKm = discoveryState.radiusKm,
                        selectedCity = discoveryState.city,
                        selectedDistrict = discoveryState.district,
                        hasDistanceData = locatedStations.any { it.distanceKm != null },
                        supportsForegroundMapLocation = supportsForegroundMapLocation,
                        sortMode = discoveryState.sortMode,
                        isDemoCatalog = stationCatalog.isDemoData,
                        catalogNotice = stationCatalog.notice,
                        catalogRefreshWarning = stationCatalog.refreshWarning,
                        catalogRefreshRetryAfterEpochMillis = stationCatalog.refreshRetryAfterEpochMillis,
                        availabilityFilterEnabled = currentCatalogUiSummary?.hasKnownAvailability == true,
                        catalogLoading = stationCatalog.isLoading,
                        catalogLoadFailed = stationCatalog.loadFailed,
                        focusSearchOnEnter = focusStationSearchOnOpen,
                        onSearchFocusHandled = { focusStationSearchOnOpen = false },
                        onRetryCatalog = retryCatalogLoad,
                        favoriteIds = discoveryState.favoriteIds,
                        onQueryChange = { discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(it)) },
                        onFilterChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationFilter(it) }
                        },
                        onOperatorChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.OperatorSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveOperatorFilter(it) }
                        },
                        onConnectorChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(it) }
                        },
                        onRadiusChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRadius(it) }
                        },
                        onRegionChange = { city, district ->
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(city, district))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(city, district) }
                        },
                        onSortChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.SortSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationSort(it) }
                        },
                        onStationClick = { selectedStation = it },
                        onOpenOperator = openOperator,
                        onToggleFavorite = {
                            val favorites = toggleStationFavorite(discoveryState.favoriteIds, it.id)
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FavoritesChanged(favorites))
                            scope.launchSafely(snackbarState) { settingsRepository.saveFavorites(favorites) }
                        },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Route -> RoutePlannerScreen(
                        initialBatteryPercent = vehicle.currentBatteryPercent,
                        initialReservePercent = vehicle.reservePercent,
                        vehicle = vehicle,
                        vehicleProfileConfigured = vehicleProfileConfigured,
                        planDrivingRoute = planDrivingRoute,
                        initialRoutePlan = plannedRoute,
                        onRoutePlanChanged = { route ->
                            if (plannedRoute != route) {
                                plannedRoute = route
                                scope.launchSafely(snackbarState, "Rota kaydedilemedi.") {
                                    settingsRepository.saveDrivingRoute(route)
                                }
                            }
                        },
                        onOpenRouteMap = { selectedTab = AppTab.Map },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.History -> ChargingHistoryScreen(
                        onBack = { selectedTab = historyReturnTab },
                        onExploreStations = { selectedTab = AppTab.Stations },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Operator -> OperatorDetailScreen(
                        operatorName = selectedOperatorName.orEmpty(),
                        stations = operatorStations,
                        favoriteIds = discoveryState.favoriteIds,
                        onBack = {
                            selectedStation = operatorReturnStation
                            selectedTab = operatorReturnTab
                        },
                        onStationClick = { selectedStation = it },
                        onToggleFavorite = { station ->
                            val favorites = toggleStationFavorite(discoveryState.favoriteIds, station.id)
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FavoritesChanged(favorites))
                            scope.launchSafely(snackbarState) { settingsRepository.saveFavorites(favorites) }
                        },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Vehicle -> VehicleProfileScreen(
                        initialProfile = vehicle,
                        profileConfigured = vehicleProfileConfigured,
                        onSave = { profile ->
                            settingsRepository.saveVehicle(profile.toSettings())
                            vehicle = profile
                            vehicleProfileConfigured = true
                        },
                        onBack = { selectedTab = vehicleReturnTab },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Profile -> ProfileScreen(
                        palette = palette,
                        onPaletteChange = {
                            palette = it
                            // A manual HEX accent overrides the selected palette's primary
                            // color; clear it when the user explicitly selects a palette.
                            accentHex = ""
                            savedAccentHex = ""
                            customAccent = null
                            scope.launchSafely(snackbarState) {
                                settingsRepository.saveTheme(it.name, darkMode, "", textScale, useSystemTheme)
                            }
                        },
                        darkMode = effectiveDarkMode,
                        useSystemTheme = useSystemTheme,
                        onSystemThemeChange = {
                            useSystemTheme = true
                            scope.launchSafely(snackbarState) {
                                settingsRepository.saveTheme(palette.name, darkMode, savedAccentHex, textScale, true)
                            }
                        },
                        onDarkModeChange = {
                            darkMode = it
                            useSystemTheme = false
                            scope.launchSafely(snackbarState) {
                                settingsRepository.saveTheme(palette.name, it, savedAccentHex, textScale, false)
                            }
                        },
                        accentHex = accentHex,
                        accentOverride = customAccent,
                        onClearAccent = {
                            accentHex = ""
                            savedAccentHex = ""
                            customAccent = null
                            scope.launchSafely(snackbarState) {
                                settingsRepository.saveTheme(palette.name, darkMode, "", textScale, useSystemTheme)
                            }
                        },
                        textScale = textScale,
                        onTextScaleChange = { selectedScale ->
                            val safeScale = selectedScale.coerceIn(1f, 1.3f)
                            textScale = safeScale
                            scope.launchSafely(snackbarState) {
                                settingsRepository.saveTheme(palette.name, darkMode, savedAccentHex, safeScale, useSystemTheme)
                            }
                        },
                        onAccentHexChange = { value ->
                            val entered = value.trim()
                            val normalized = entered.removePrefix("#")
                            accentHex = entered.take(7)
                            when {
                                normalized.isEmpty() -> {
                                    accentHex = ""
                                }
                                normalized.length == 6 && normalized.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' } -> {
                                    val validAccent = normalized.uppercase()
                                    accentHex = validAccent
                                    savedAccentHex = validAccent
                                    customAccent = normalized.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
                                    scope.launchSafely(snackbarState) {
                                        settingsRepository.saveTheme(palette.name, darkMode, validAccent, textScale, useSystemTheme)
                                    }
                                }
                            }
                        },
                        favoriteCount = discoveryState.favoriteIds.size,
                        vehicleName = vehicle.name,
                        vehicleBattery = vehicle.currentBatteryPercent,
                        vehicleRange = estimateUsableRangeKm(vehicle),
                        vehicleConnector = vehicle.connector,
                        onOpenVehicle = openVehicleProfile,
                        modifier = Modifier.padding(insets),
                    )
                }

                else -> StationDetailScreen(
                    station = station,
                    isDemoCatalog = stationCatalog.isDemoData,
                    catalogNotice = stationCatalog.notice,
                    isFavorite = station.id in discoveryState.favoriteIds,
                    onBack = { selectedStation = null },
                    onViewOperator = { openOperator(station.operatorName) },
                    onToggleFavorite = {
                        val favorites = toggleStationFavorite(discoveryState.favoriteIds, station.id)
                        discoveryStateHolder.dispatch(StationDiscoveryAction.FavoritesChanged(favorites))
                        scope.launchSafely(snackbarState) { settingsRepository.saveFavorites(favorites) }
                    },
                    onOpenDirections = {
                        googleMapsDirectionsUrl(station.latitude, station.longitude)?.let { directionsUri ->
                            runCatching { uriHandler.openUri(directionsUri) }
                                .onFailure { scope.launchSafely(snackbarState) { snackbarState.showSnackbar("Yol tarifi açılamadı.") } }
                        }
                    },
                    onOpenOperator = { uri ->
                        runCatching { uriHandler.openUri(uri) }
                            .onFailure { scope.launch { snackbarState.showSnackbar("Operatör uygulaması açılamadı.") } }
                    },
                    modifier = Modifier.padding(insets),
                )
                }
            }
        }
    }
    }
}

private data class NearbySearchArea(val latitude: Double, val longitude: Double, val radiusKm: Double)

private const val DEFAULT_NEARBY_RADIUS_KM = 15.0
private const val MAX_STALE_RESULT_CENTER_DISTANCE_KM = 0.25
private const val EPDK_OSM_DEDUPLICATION_KM = 0.12

@Composable
private fun ProfileScreen(
    palette: ThemePreset,
    onPaletteChange: (ThemePreset) -> Unit,
    darkMode: Boolean,
    useSystemTheme: Boolean,
    onSystemThemeChange: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    accentHex: String,
    accentOverride: Color?,
    onClearAccent: () -> Unit,
    textScale: Float,
    onTextScaleChange: (Float) -> Unit,
    onAccentHexChange: (String) -> Unit,
    favoriteCount: Int,
    vehicleName: String,
    vehicleBattery: Int,
    vehicleRange: Int,
    vehicleConnector: String,
    onOpenVehicle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val normalizedAccent = accentHex.trim().removePrefix("#")
    val accentInputInvalid = normalizedAccent.isNotEmpty() &&
        (normalizedAccent.length != 6 || normalizedAccent.any { !it.isDigit() && it.lowercaseChar() !in 'a'..'f' })
    Column(
        modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .testTag("profile-settings-scroll")
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(22.dp))
        Text("Profil ve görünüm", color = MaterialTheme.colorScheme.onSurface, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(5.dp))
        Text("Renklerini ve sürüş tercihlerini kişiselleştir.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        val previewColors = MaterialTheme.colorScheme
        Surface(
            modifier = Modifier.fillMaxWidth()
                .border(1.dp, previewColors.outlineVariant, RoundedCornerShape(24.dp))
                .testTag("profile-live-theme-preview")
                .semantics {
                    contentDescription = "Canlı tema önizlemesi: ${palette.title}, ${if (darkMode) "koyu" else "açık"} görünüm"
                },
            shape = RoundedCornerShape(24.dp),
            color = previewColors.surface,
            contentColor = previewColors.onSurface,
            shadowElevation = 3.dp,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("CANLI TEMA ÖNİZLEMESİ", color = previewColors.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(3.dp))
                        Text("${palette.title} · ${if (darkMode) "Koyu" else "Açık"}", color = previewColors.onSurface, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                        listOf(previewColors.primary, previewColors.secondary, previewColors.tertiary).forEachIndexed { index, color ->
                            Surface(
                                color = color,
                                shape = CircleShape,
                                modifier = Modifier.size(24.dp).border(1.dp, previewColors.outlineVariant, CircleShape)
                                    .semantics { contentDescription = listOf("Ana renk", "İkincil renk", "Vurgu rengi")[index] },
                            ) {}
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = previewColors.surfaceVariant,
                    contentColor = previewColors.onSurface,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(color = previewColors.primaryContainer, shape = RoundedCornerShape(13.dp), modifier = Modifier.size(42.dp)) {
                            BoxWithConstraints(contentAlignment = androidx.compose.ui.Alignment.Center) {
                                VoltaviaIcon(VoltaviaIconKind.Bolt, tint = previewColors.onPrimaryContainer, size = 22.dp)
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Örnek istasyon kartı", color = previewColors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Renk ve yüzeylerin uygulamadaki görünümü", color = previewColors.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Surface(color = previewColors.primary, shape = RoundedCornerShape(12.dp)) {
                            Text("Keşfet", color = previewColors.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                        }
                    }
                }
                Text("Sadece tasarım önizlemesi · canlı istasyon bilgisi içermez", color = previewColors.onSurfaceVariant, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("Tema paleti", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(5.dp))
        Text("Canlı yeşil enerji, pembe, mor ve amber tonlarında paletler. Görünümü cihaz ayarına bağlayabilir veya kendin seçebilirsin.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        ThemePresetPicker(
            selected = palette,
            darkMode = darkMode,
            accentOverride = accentOverride,
            onSelected = onPaletteChange,
        )
        Spacer(Modifier.height(16.dp))
        Text("Görünüm", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.FilterChip(
                modifier = Modifier.testTag("profile-appearance-system"),
                selected = useSystemTheme,
                onClick = onSystemThemeChange,
                label = { Text("Sistem") },
            )
            androidx.compose.material3.FilterChip(
                modifier = Modifier.testTag("profile-appearance-light"),
                selected = !useSystemTheme && !darkMode,
                onClick = { onDarkModeChange(false) },
                label = { Text("Açık") },
            )
            androidx.compose.material3.FilterChip(
                modifier = Modifier.testTag("profile-appearance-dark"),
                selected = !useSystemTheme && darkMode,
                onClick = { onDarkModeChange(true) },
                label = { Text("Koyu") },
            )
        }
        Spacer(Modifier.height(14.dp))
        Text("Yazı boyutu", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(4.dp))
        Text("Uygulama metinlerini daha rahat okumak için ayarla.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        val textScaleChoices = listOf(1f to "Standart", 1.15f to "Büyük", 1.3f to "En büyük")
        val stackedTextScaleChoices = LocalDensity.current.fontScale >= 1.2f
        if (stackedTextScaleChoices) {
            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)) {
                textScaleChoices.forEach { (scale, label) ->
                    androidx.compose.material3.FilterChip(
                        modifier = Modifier.fillMaxWidth(),
                        selected = textScale == scale,
                        onClick = { onTextScaleChange(scale) },
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
        } else {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
            ) {
                textScaleChoices.forEach { (scale, label) ->
                    androidx.compose.material3.FilterChip(
                        modifier = Modifier.weight(1f),
                        selected = textScale == scale,
                        onClick = { onTextScaleChange(scale) },
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        VoltaviaTextField(
            value = accentHex,
            onValueChange = onAccentHexChange,
            label = "Özel vurgu rengi (HEX)",
            placeholder = "#RRGGBB",
            isError = accentInputInvalid,
            fieldModifier = Modifier.testTag("profile-accent-field"),
            supportingText = if (accentInputInvalid) "Uygulamak için 6 geçerli HEX hanesi gir. Önceki geçerli renk kullanılmaya devam ediyor."
                else "6 haneli HEX rengi tamamlandığında uygulanır ve kaydedilir. Palet seçince özel renk sıfırlanır.",
        )
        Spacer(Modifier.height(8.dp))
        Text("Hızlı vurgu renkleri", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text("Bir renge dokun; uygulama görünümü anında güncellensin.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        val accentChoices = listOf(
            "Zümrüt" to "#008A5B",
            "Deniz" to "#2677C9",
            "Menekşe" to "#7652C8",
            "Fuşya" to "#C13F85",
            "Mercan" to "#C85043",
            "Amber" to "#A66500",
        )
        FlowRow(
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp),
        ) {
            accentChoices.forEach { (name, hex) ->
                val selected = normalizedAccent.equals(hex.removePrefix("#"), ignoreCase = true)
                val swatch = Color(hex.removePrefix("#").toLong(16) or 0xFF000000)
                androidx.compose.material3.FilterChip(
                    modifier = Modifier.testTag("profile-accent-swatch-${hex.removePrefix("#").lowercase()}").semantics {
                        contentDescription = "$name vurgu rengi ${if (selected) "seçili" else ""}".trim()
                    },
                    selected = selected,
                    onClick = { onAccentHexChange(hex) },
                    leadingIcon = {
                        Surface(
                            color = swatch,
                            shape = CircleShape,
                            modifier = Modifier.size(16.dp).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                        ) {}
                    },
                    label = { Text(name) },
                )
            }
        }
        if (accentOverride != null) {
            val scheme = MaterialTheme.colorScheme
            val textContrast = wcagContrastRatio(scheme.primary, scheme.surface, backdrop = scheme.background)
            val accentContentContrast = wcagContrastRatio(scheme.onPrimary, scheme.primary)
            val textContrastLabel = "${(textContrast * 10).toInt() / 10f}:1"
            val contentContrastLabel = "${(accentContentContrast * 10).toInt() / 10f}:1"
            VoltaviaCard(modifier = Modifier.fillMaxWidth().testTag("profile-accent-contrast-preview")) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                        Surface(color = scheme.primary, contentColor = scheme.onPrimary, shape = RoundedCornerShape(12.dp)) {
                            Text("Aa", modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Canlı renk önizlemesi", color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                            Text("Tema değiştikçe burada güncellenir.", color = scheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                    }
                    Text(
                        "Metin / yüzey: $textContrastLabel · ${if (textContrast >= 4.5f) "WCAG AA" else "AA altı"}",
                        color = scheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.semantics { contentDescription = "Vurgu rengi metin kontrastı $textContrastLabel; ${if (textContrast >= 4.5f) "WCAG AA geçiyor" else "WCAG AA eşiğinin altında"}" },
                    )
                    Text(
                        "Yazı / vurgu düğmesi: $contentContrastLabel · ${if (accentContentContrast >= 4.5f) "WCAG AA" else "AA altı"}",
                        color = scheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.semantics { contentDescription = "Vurgu düğmesi metin kontrastı $contentContrastLabel; ${if (accentContentContrast >= 4.5f) "WCAG AA geçiyor" else "WCAG AA eşiğinin altında"}" },
                    )
                }
            }
        }
        if (accentOverride != null || accentHex.isNotEmpty()) {
            TextButton(onClick = onClearAccent, modifier = Modifier.heightIn(min = 44.dp)) {
                Text("Özel rengi temizle · palet rengini kullan")
            }
        }
        Spacer(Modifier.height(25.dp))
        Text("Aracım", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(10.dp))
        VoltaviaCard(
            onClick = onOpenVehicle,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(vehicleName, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Batarya %$vehicleBattery · tahmini ${vehicleRange} km · $vehicleConnector", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text("Aracı değiştir veya düzenle →", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Bu cihazda kaydedilenler", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(7.dp))
        Text("Kaydedilen istasyon: $favoriteCount", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))
        Text("Favoriler, tema ve araç tercihleri bu cihazda saklanır. Hesap girişi ve cihazlar arası eşitleme bu demo sürümde bağlı değil.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}
