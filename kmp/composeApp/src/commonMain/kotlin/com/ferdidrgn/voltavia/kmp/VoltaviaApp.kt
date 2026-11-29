@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ferdidrgn.voltavia.kmp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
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
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTextField
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTheme
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.NearbyCommunityNotice
import com.ferdidrgn.voltavia.kmp.core.model.NoticeTone
import com.ferdidrgn.voltavia.kmp.core.model.StationFilters
import com.ferdidrgn.voltavia.kmp.core.platform.supportsForegroundMapLocation
import com.ferdidrgn.voltavia.kmp.feature.home.MapHomeScreen
import com.ferdidrgn.voltavia.kmp.feature.home.HomeDashboardScreen
import com.ferdidrgn.voltavia.kmp.feature.history.ChargingHistoryScreen
import com.ferdidrgn.voltavia.kmp.feature.route.RoutePlannerScreen
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDetailScreen
import com.ferdidrgn.voltavia.kmp.feature.stations.StationsScreen
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.domain.vehicle.estimateUsableRangeKm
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
    Vehicle("Aracım", VoltaviaIconKind.Car),
    Profile("Profil", VoltaviaIconKind.Profile),
}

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
fun VoltaviaApp(settingsRepository: VoltaviaSettingsRepository) {
    val uriHandler = LocalUriHandler.current
    var palette by remember { mutableStateOf(ThemePreset.Glass) }
    var darkMode by remember { mutableStateOf(false) }
    var accentHex by remember { mutableStateOf("") }
    var customAccent by remember { mutableStateOf<Color?>(null) }
    var selectedTab by remember { mutableStateOf(AppTab.Home) }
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
    var nearbyRequestId by remember { mutableIntStateOf(0) }
    var lastNearbySearch by remember { mutableStateOf<NearbySearchArea?>(null) }
    var uniqueNearbyStations by remember { mutableStateOf(emptyList<ChargingStation>()) }
    val nearbyRepository = remember { OverpassNearbyCommunityStationsRepository() }
    val planDrivingRoute = remember { PlanDrivingRoute(OsmRoutePlannerRepository()) }
    val discoveryStateHolder = remember { StationDiscoveryStateHolder() }
    val discoveryState by discoveryStateHolder.state.collectAsState()
    var vehicle by remember { mutableStateOf(VehicleProfile("Togg T10X · V1 RWD Uzun Menzil", 89, "CCS2", 64, 170, 15, "togg-t10x-long")) }
    val stationRepository: StationCatalogRepository = remember { EpdkLiveStationCatalogRepository() }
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
    LaunchedEffect(stationRepository, catalogLoadAttempt) {
        stationCatalog = stationCatalog.copy(isLoading = true, loadFailed = false)
        try {
            stationCatalog = stationRepository.loadSnapshot().copy(isLoading = false, loadFailed = false)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            stationCatalog = stationCatalog.copy(
                isLoading = false,
                loadFailed = true,
                notice = "Paket içindeki EPDK istasyon kataloğu okunamadı.",
            )
        }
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
        uniqueNearbyStations = withContext(Dispatchers.Default) {
            communityStations.filterNot { communityStation ->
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
        }
    }

    LaunchedEffect(settingsRepository) {
        settingsRepository.settings.catch { failure ->
            if (failure is CancellationException) throw failure
            snackbarState.showSnackbar("Kaydedilmiş ayarlar okunamadı; varsayılan profil kullanılıyor.")
            emit(VoltaviaSettings())
        }.collect { settings ->
            palette = ThemePreset.entries.firstOrNull { it.name == settings.themePreset } ?: ThemePreset.Glass
            darkMode = settings.darkMode
            accentHex = settings.accentHex
            customAccent = settings.accentHex.removePrefix("#").takeIf { it.length == 6 }
                ?.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
            discoveryStateHolder.dispatch(
                StationDiscoveryAction.PreferencesRestored(
                    filter = settings.stationFilter.takeUnless {
                        stationCatalog.stations.none { station -> station.availability != com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus.Unknown } && it == "Uygun"
                    } ?: "Tümü",
                    connector = settings.connectorFilter.takeIf { it.isNotBlank() },
                    city = settings.cityFilter.takeIf { it.isNotBlank() },
                    district = settings.districtFilter.takeIf { it.isNotBlank() },
                    sortMode = settings.stationSort,
                    favoriteIds = settings.favoriteStationIds,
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
        }
    }
    val catalogStationIds = remember(stationCatalog.stations) { stationCatalog.stations.mapTo(mutableSetOf()) { it.id } }
    LaunchedEffect(stationCatalog.isLoading, stationCatalog.loadFailed, catalogStationIds, discoveryState.favoriteIds) {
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

    VoltaviaTheme(palette, darkMode, customAccent) {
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
                message = "Yakındaki OSM kayıtları EPDK noktalarıyla eşleşti; EPDK kayıtları korunuyor.",
                tone = NoticeTone.Info,
            )
            else -> null
        }
        val discoveryCatalog = remember(stationCatalog.stations, uniqueNearbyStations) {
            stationCatalog.stations + uniqueNearbyStations
        }
        val locatedStations = remember(discoveryCatalog, userLocation) {
            discoveryCatalog.map { station ->
                val location = userLocation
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
        val filteredStations = remember(locatedStations, discoveryState, vehicle.connector) { discoverStations(
            stations = locatedStations,
            filters = StationFilters(
                query = discoveryState.query,
                maximumDistanceKm = discoveryState.radiusKm,
                connector = discoveryState.connector,
                city = discoveryState.city,
                district = discoveryState.district,
                compatibleConnector = if (discoveryState.filter == "Araç uyumlu") vehicle.connector else null,
                minimumPowerKw = if (discoveryState.filter == "Hızlı şarj") 50.0 else null,
                status = if (discoveryState.filter == "Uygun") com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus.Available else null,
                favoritesOnly = discoveryState.filter == "Favoriler",
            ),
            favoriteIds = discoveryState.favoriteIds,
            sortOrder = if (discoveryState.sortMode == "En güçlü") StationSortOrder.HighestPowerFirst else StationSortOrder.NearestFirst,
        ) }
        val mapStation = filteredStations.firstOrNull { it.id == selectedMapStationId }
            ?: filteredStations.firstOrNull()

        Scaffold(
            containerColor = colors.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarState) },
            bottomBar = {
                if (selectedStation == null) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val compactBottomNavigation = LocalDensity.current.fontScale >= 1.5f || maxWidth <= 360.dp
                        NavigationBar(
                            containerColor = colors.surface,
                            contentColor = colors.onSurface,
                            tonalElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            AppTab.entries.filter { it != AppTab.Vehicle && it != AppTab.History }.forEach { item ->
                                NavigationBarItem(
                                    selected = selectedTab == item,
                                    onClick = { selectedTab = item },
                                    icon = { VoltaviaIcon(item.icon, tint = if (selectedTab == item) colors.primary else colors.onSurface.copy(alpha = .68f), contentDescription = item.title) },
                                    modifier = Modifier.semantics { contentDescription = item.title },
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
            tabStateHolder.SaveableStateProvider(
                key = if (selectedStation == null) selectedTab.name else "station-detail",
            ) {
                when (val station = selectedStation) {
                null -> when (selectedTab) {
                    AppTab.Home -> HomeDashboardScreen(
                        vehicle = vehicle,
                        favoriteStations = locatedStations.filter { it.id in discoveryState.favoriteIds }.take(3),
                        favoriteCount = discoveryState.favoriteIds.size,
                        catalogCount = stationCatalog.stations.size,
                        catalogSourceLabel = stationCatalog.sourceLabel,
                        nearbyStationCount = uniqueNearbyStations.size,
                        nearbyLoading = nearbyLoading,
                        nearbySearchCompleted = lastNearbySearch != null,
                        nearbyFailure = nearbyFailure,
                        connectorMatchCount = stationCatalog.stations.count { station ->
                            station.connectors.any { connector -> connector.equals(vehicle.connector, ignoreCase = true) }
                        },
                        isDemoCatalog = stationCatalog.isDemoData,
                        catalogNotice = stationCatalog.notice,
                        catalogLoading = stationCatalog.isLoading,
                        catalogLoadFailed = stationCatalog.loadFailed,
                        onRetryCatalog = retryCatalogLoad,
                        onOpenMap = { selectedTab = AppTab.Map },
                        onOpenStations = {
                            focusStationSearchOnOpen = false
                            discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(""))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected("Tümü"))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(null, null))
                            selectedTab = AppTab.Stations
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationFilter("Tümü") }
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(null) }
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(null, null) }
                        },
                        onOpenStationSearch = {
                            focusStationSearchOnOpen = true
                            discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(""))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected("Tümü"))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(null, null))
                            selectedTab = AppTab.Stations
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationFilter("Tümü") }
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(null) }
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(null, null) }
                        },
                        onOpenFavorites = {
                            focusStationSearchOnOpen = false
                            discoveryStateHolder.dispatch(StationDiscoveryAction.QueryChanged(""))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.FilterSelected("Favoriler"))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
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
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Map -> MapHomeScreen(
                        station = mapStation,
                        stations = filteredStations,
                        nearbyLoading = nearbyLoading,
                        nearbyNotice = nearbyNotice,
                        nearbyStationCount = uniqueNearbyStations.size,
                        isDemoCatalog = stationCatalog.isDemoData,
                        availabilityFilterEnabled = stationCatalog.stations.any { it.availability != com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus.Unknown },
                        catalogLoading = stationCatalog.isLoading,
                        catalogLoadFailed = stationCatalog.loadFailed,
                        onRetryCatalog = retryCatalogLoad,
                        vehicle = vehicle,
                        drivingRoute = plannedRoute,
                        query = discoveryState.query,
                        selectedQuickFilter = discoveryState.filter,
                        selectedConnector = discoveryState.connector,
                        selectedRadiusKm = discoveryState.radiusKm,
                        selectedCity = discoveryState.city,
                        selectedDistrict = discoveryState.district,
                        favoriteCount = discoveryState.favoriteIds.size,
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
                        onClearConnector = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(null) }
                        },
                        onClearRadius = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(null))
                        },
                        onClearCity = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(null, null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(null, null) }
                        },
                        onClearDistrict = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(discoveryState.city, null))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(discoveryState.city, null) }
                        },
                        onStationClick = { mapStation?.let { selectedStation = it } },
                        onStationMarkerClick = { selectedMapStationId = it },
                        onUserLocationChanged = { latitude, longitude ->
                            userLocation = latitude to longitude
                            locationSearchVersion++
                        },
                        onOpenVehicle = openVehicleProfile,
                        onOpenThemes = { selectedTab = AppTab.Profile },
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
                        availabilityFilterEnabled = stationCatalog.stations.any { it.availability != com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus.Unknown },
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
                        onConnectorChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.ConnectorSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveConnectorFilter(it) }
                        },
                        onRadiusChange = { discoveryStateHolder.dispatch(StationDiscoveryAction.RadiusSelected(it)) },
                        onRegionChange = { city, district ->
                            discoveryStateHolder.dispatch(StationDiscoveryAction.RegionSelected(city, district))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationRegion(city, district) }
                        },
                        onSortChange = {
                            discoveryStateHolder.dispatch(StationDiscoveryAction.SortSelected(it))
                            scope.launchSafely(snackbarState) { settingsRepository.saveStationSort(it) }
                        },
                        onStationClick = { selectedStation = it },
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
                        planDrivingRoute = planDrivingRoute,
                        initialRoutePlan = plannedRoute,
                        onRoutePlanChanged = { plannedRoute = it },
                        onOpenRouteMap = { selectedTab = AppTab.Map },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.History -> ChargingHistoryScreen(
                        onBack = { selectedTab = historyReturnTab },
                        onExploreStations = { selectedTab = AppTab.Stations },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Vehicle -> VehicleProfileScreen(
                        initialProfile = vehicle,
                        onSave = { profile ->
                            settingsRepository.saveVehicle(profile.toSettings())
                            vehicle = profile
                        },
                        onBack = { selectedTab = vehicleReturnTab },
                        modifier = Modifier.padding(insets),
                    )

                    AppTab.Profile -> ProfileScreen(
                        palette = palette,
                        onPaletteChange = {
                            palette = it
                            scope.launchSafely(snackbarState) { settingsRepository.saveTheme(it.name, darkMode, accentHex) }
                        },
                        darkMode = darkMode,
                        onDarkModeChange = {
                            darkMode = it
                            scope.launchSafely(snackbarState) { settingsRepository.saveTheme(palette.name, it, accentHex) }
                        },
                        accentHex = accentHex,
                        onAccentHexChange = { value ->
                            val normalized = value.trim().removePrefix("#")
                            accentHex = normalized.take(6).filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
                            customAccent = accentHex.takeIf { it.length == 6 }?.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
                            scope.launchSafely(snackbarState) { settingsRepository.saveTheme(palette.name, darkMode, accentHex) }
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
                    onToggleFavorite = {
                        val favorites = toggleStationFavorite(discoveryState.favoriteIds, station.id)
                        discoveryStateHolder.dispatch(StationDiscoveryAction.FavoritesChanged(favorites))
                        scope.launchSafely(snackbarState) { settingsRepository.saveFavorites(favorites) }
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

private data class NearbySearchArea(val latitude: Double, val longitude: Double, val radiusKm: Double)

private const val DEFAULT_NEARBY_RADIUS_KM = 15.0
private const val MAX_STALE_RESULT_CENTER_DISTANCE_KM = 0.25
private const val EPDK_OSM_DEDUPLICATION_KM = 0.12

@Composable
private fun ProfileScreen(
    palette: ThemePreset,
    onPaletteChange: (ThemePreset) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    accentHex: String,
    onAccentHexChange: (String) -> Unit,
    favoriteCount: Int,
    vehicleName: String,
    vehicleBattery: Int,
    vehicleRange: Int,
    vehicleConnector: String,
    onOpenVehicle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(22.dp))
        Text("Profil ve görünüm", color = MaterialTheme.colorScheme.onSurface, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(5.dp))
        Text("Renklerini ve sürüş tercihlerini kişiselleştir.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(Modifier.height(22.dp))
        Text("Tema paleti", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(5.dp))
        Text("Koyu pembe ve mor seçenekleri dahil 7 hazır palet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        ThemePresetPicker(selected = palette, onSelected = onPaletteChange)
        Spacer(Modifier.height(16.dp))
        Text("Görünüm", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.layout.Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.FilterChip(selected = darkMode, onClick = { onDarkModeChange(true) }, label = { Text("Koyu") })
            androidx.compose.material3.FilterChip(selected = !darkMode, onClick = { onDarkModeChange(false) }, label = { Text("Açık") })
        }
        Spacer(Modifier.height(8.dp))
        VoltaviaTextField(
            value = accentHex,
            onValueChange = onAccentHexChange,
            label = "Özel vurgu rengi (HEX)",
            placeholder = "3BE58B",
            supportingText = "6 haneli HEX gir; boş bırakınca seçili paletin rengi kullanılır.",
        )
        Spacer(Modifier.height(25.dp))
        Text("Aracım", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(10.dp))
        androidx.compose.material3.Card(
            onClick = onOpenVehicle,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
