@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ferdidrgn.voltavia.kmp.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.countMapStationSources
import com.ferdidrgn.voltavia.kmp.core.model.isMapStationMappable
import com.ferdidrgn.voltavia.kmp.core.model.MapStationSourceCounts
import com.ferdidrgn.voltavia.kmp.core.model.NearbyCommunityNotice
import com.ferdidrgn.voltavia.kmp.core.model.NoticeTone
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.GlassSurface
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTextField
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.domain.operator.summarizeOperators
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.vehicle.estimateUsableRangeKm
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformStationMap
import com.ferdidrgn.voltavia.kmp.core.platform.hasInteractiveMapBasemap
import com.ferdidrgn.voltavia.kmp.core.platform.currentEpochMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first

private data class MappableStationSummary(
    val sourceStations: List<ChargingStation>,
    val stations: List<ChargingStation>,
    val sourceCounts: MapStationSourceCounts,
)

@Composable
fun MapHomeScreen(
    station: ChargingStation?,
    stations: List<ChargingStation>,
    regionStations: List<ChargingStation>,
    hasDistanceData: Boolean,
    nearbyLoading: Boolean,
    nearbyNotice: NearbyCommunityNotice?,
    nearbyStationCount: Int,
    isDemoCatalog: Boolean,
    catalogSourceLabel: String,
    catalogRefreshWarning: String?,
    catalogRefreshRetryAfterEpochMillis: Long? = null,
    availabilityFilterEnabled: Boolean,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    onRetryCatalog: () -> Unit,
    vehicle: VehicleProfile,
    drivingRoute: DrivingRoutePlan?,
    query: String,
    selectedQuickFilter: String,
    selectedOperator: String?,
    selectedConnector: String?,
    selectedRadiusKm: Double?,
    selectedCity: String?,
    selectedDistrict: String?,
    favoriteCount: Int,
    vehicleProfileConfigured: Boolean,
    onQueryChange: (String) -> Unit,
    onSeeStations: () -> Unit,
    onQuickFilter: (String) -> Unit,
    onOperatorChange: (String?) -> Unit,
    onClearConnector: () -> Unit,
    onClearRadius: () -> Unit,
    onClearCity: () -> Unit,
    onClearDistrict: () -> Unit,
    onConnectorChange: (String?) -> Unit,
    onRadiusChange: (Double?) -> Unit,
    onRegionChange: (city: String?, district: String?) -> Unit,
    onStationMarkerClick: (String) -> Unit,
    onOpenStationDetail: (ChargingStation) -> Unit,
    onUserLocationChanged: (latitude: Double, longitude: Double) -> Unit,
    onOpenVehicle: () -> Unit,
    onOpenThemes: () -> Unit,
    isFullScreen: Boolean,
    onFullScreenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val catalogRefreshStatusLabel = when {
        catalogSourceLabel.contains("önbellek", ignoreCase = true) -> "Önbellekteki katalog korunuyor"
        catalogSourceLabel.contains("statik paket", ignoreCase = true) -> "Paket içi katalog gösteriliyor"
        else -> "Önceki EPDK kataloğu korunuyor"
    }
    val focusManager = LocalFocusManager.current
    val uriHandler = LocalUriHandler.current
    var retryClockMillis by remember { mutableLongStateOf(currentEpochMillis()) }
    LaunchedEffect(catalogRefreshRetryAfterEpochMillis) {
        val retryAt = catalogRefreshRetryAfterEpochMillis ?: return@LaunchedEffect
        retryClockMillis = currentEpochMillis()
        while (retryClockMillis < retryAt) {
            delay(1_000)
            retryClockMillis = currentEpochMillis()
        }
    }
    val retryWaitSeconds = catalogRefreshRetryAfterEpochMillis
        ?.let { retryAt -> ((retryAt - retryClockMillis).coerceAtLeast(0L) + 999L) / 1_000L }
        ?.toInt() ?: 0
    val clusterStationIds = remember { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(stations) {
        if (clusterStationIds.value.isNotEmpty()) clusterStationIds.value = emptyList()
    }
    val showFilterSheet = remember { mutableStateOf(false) }
    val showCityPicker = remember { mutableStateOf(false) }
    val showDistrictPicker = remember { mutableStateOf(false) }
    var operatorFacetQuery by remember { mutableStateOf("") }
    var showMapAttribution by remember { mutableStateOf(false) }
    var mapReloadKey by remember { mutableIntStateOf(0) }
    val isDarkMapTheme = colors.background.luminance() < .45f
    var baseMapReady by remember(mapReloadKey, isDarkMapTheme) {
        mutableStateOf(!hasInteractiveMapBasemap)
    }
    var mappableStationSummary by remember { mutableStateOf<MappableStationSummary?>(null) }
    LaunchedEffect(stations) {
        val source = stations
        mappableStationSummary = withContext(Dispatchers.Default) {
            val mapped = source.filter(::isMapStationMappable)
            MappableStationSummary(source, mapped, countMapStationSources(mapped))
        }
    }
    val currentMappableStationSummary = mappableStationSummary?.takeIf { it.sourceStations === stations }
    val mapSummaryLoading = stations.isNotEmpty() && currentMappableStationSummary == null
    val mappedStations = currentMappableStationSummary?.stations.orEmpty()
    val clusterStations = remember(stations, clusterStationIds.value) {
        val requestedIds = clusterStationIds.value.toSet()
        stations.filter { it.id in requestedIds }
    }
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val connectorOptions = remember(regionStations) {
        regionStations.flatMap { it.connectors }.map(String::trim).filter(String::isNotEmpty)
            .distinct().sortedBy(String::lowercase)
    }
    val operatorOptions = remember(regionStations) {
        summarizeOperators(regionStations, limit = regionStations.size).map { it.name }
    }
    val visibleOperatorOptions = remember(operatorOptions, operatorFacetQuery) {
        operatorOptions.filter { it.contains(operatorFacetQuery.trim(), ignoreCase = true) }
    }
    val hasPowerData = remember(regionStations) { regionStations.any { it.powerKw != null } }
    val cityOptions = remember(regionStations) {
        regionStations.mapNotNull { it.city?.trim()?.takeIf(String::isNotEmpty) }.distinct().sorted()
    }
    val districtOptions = remember(regionStations, selectedCity) {
        regionStations.asSequence().filter { it.city.equals(selectedCity, ignoreCase = true) }
            .mapNotNull { it.district?.trim()?.takeIf(String::isNotEmpty) }.distinct().sorted().toList()
    }
    val activeFilterCount = listOf(
        selectedOperator != null,
        selectedConnector != null,
        selectedRadiusKm != null,
        selectedCity != null,
        selectedDistrict != null,
        selectedQuickFilter != "Tümü",
    ).count { it }
    val mapRegionLabel = when {
        selectedDistrict != null && selectedCity != null -> "$selectedDistrict, $selectedCity"
        selectedCity != null -> "$selectedCity istasyonları"
        else -> "Türkiye geneli"
    }

    BoxWithConstraints(modifier.fillMaxSize().background(colors.background)) {
        val mapAvailableHeight = maxHeight
        val fontScale = LocalDensity.current.fontScale
        val mapControlsHeightFraction = when {
            // The map remains the main canvas, but the rail must fit its
            // heading, search field, filter chips, and scroll affordance.
            fontScale >= 2.25f -> .41f
            fontScale >= 1.75f -> .40f
            fontScale >= 1.25f -> .39f
            else -> .34f
        }
        val mapControlsMaxHeight = mapAvailableHeight * mapControlsHeightFraction
        val compactDiscoveryHeader = maxWidth < 360.dp || fontScale >= 1.25f
        val discoveryScrollState = rememberScrollState()
        val discoveryScrollScope = rememberCoroutineScope()
        key(mapReloadKey) {
            PlatformStationMap(
                modifier = Modifier.fillMaxSize().testTag("station-map-view").semantics {
                    contentDescription = buildString {
                        append("Şarj istasyonları haritası. ")
                        append("Filtreyle eşleşen ${mappedStations.size} koordinatlı kayıt. ")
                        station?.let { append("Haritada seçili istasyon: ${it.name}. ") }
                        append("Haritayı sürükleyerek gez, iki parmakla yakınlaştır. İstasyon seçimini yatay kart listesinden veya tüm listeden yapabilirsin.")
                    }
                    val selectedIndex = mappedStations.indexOfFirst { it.id == station?.id }
                    customActions = buildList {
                        if (selectedIndex > 0) {
                            val previous = mappedStations[selectedIndex - 1]
                            add(CustomAccessibilityAction("Önceki harita istasyonu: ${previous.name}") {
                                onStationMarkerClick(previous.id)
                                true
                            })
                        }
                        val nextIndex = if (selectedIndex < 0) 0 else selectedIndex + 1
                        mappedStations.getOrNull(nextIndex)?.let { next ->
                            add(CustomAccessibilityAction("Sonraki harita istasyonu: ${next.name}") {
                                onStationMarkerClick(next.id)
                                true
                            })
                        }
                    }
                },
                stations = stations,
                selectedStationId = station?.id,
                onStationSelected = onStationMarkerClick,
                onStationClusterSelected = { ids -> clusterStationIds.value = ids },
                onUserLocationChanged = onUserLocationChanged,
                isDarkTheme = isDarkMapTheme,
                routeCoordinates = drivingRoute?.geometry.orEmpty(),
                onBaseMapReady = { baseMapReady = it },
            ) {
                DemoMapCanvas(modifier = Modifier.fillMaxSize())
            }
        }

        if (!isFullScreen) Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 12.dp),
        ) {
            val sourceCounts = currentMappableStationSummary?.sourceCounts ?: MapStationSourceCounts(0, 0, 0, 0)
            Column(
                Modifier.fillMaxWidth().heightIn(max = mapControlsMaxHeight).testTag("map-discovery-controls"),
            ) {
            // Keep the primary map action in a fixed, immediately reachable
            // rail. At large accessibility font scales the discovery content
            // below can scroll without hiding or clipping station search.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SearchSurface(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSubmit = { focusManager.clearFocus(); onSeeStations() },
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    onClick = { showFilterSheet.value = true },
                    color = if (activeFilterCount > 0) colors.primaryContainer else colors.surfaceVariant.copy(alpha = .82f),
                    contentColor = if (activeFilterCount > 0) colors.onPrimaryContainer else colors.onSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .28f)),
                    modifier = Modifier.size(52.dp).testTag("map-filter-open")
                        .semantics { contentDescription = "Gelişmiş istasyon filtrelerini aç, $activeFilterCount etkin filtre" },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Filter, colors.primary, size = 22.dp)
                        if (activeFilterCount > 0) {
                            Surface(color = colors.tertiary, shape = CircleShape, modifier = Modifier.align(Alignment.TopEnd).size(17.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(activeFilterCount.toString(), color = colors.onTertiary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
            Surface(
                color = colors.surface.copy(alpha = .94f),
                contentColor = colors.onSurface,
                shape = RoundedCornerShape(28.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .30f)),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(discoveryScrollState),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val stationCountHeader: @Composable () -> Unit = {
                        Column(
                            Modifier.semantics {
                                contentDescription = if (mapSummaryLoading) {
                                    "Koordinatlı istasyon sayısı hesaplanıyor."
                                } else {
                                "Filtreyle eşleşen ${mappedStations.size} koordinatlı kayıt; EPDK ${sourceCounts.epdk}, OpenStreetMap ${sourceCounts.osm}, birleşik ${sourceCounts.combined}, diğer ${sourceCounts.other}. Katalog kaynağı: $catalogSourceLabel. Haritada görünen pin sayısı değildir."
                                }
                            },
                        ) {
                            Text("Şarj noktaları", color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                if (mapSummaryLoading) "Konumlar hazırlanıyor · $mapRegionLabel"
                                else "${mappedStations.size} nokta · $mapRegionLabel",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Kaynak · $catalogSourceLabel",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (hasInteractiveMapBasemap && !baseMapReady) {
                                Row(
                                    modifier = Modifier.testTag("map-basemap-loading"),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(13.dp), strokeWidth = 2.dp)
                                    Text(
                                        "Harita hazırlanıyor · noktalar seçilebilir",
                                        color = colors.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                    val vehicleSummary: @Composable () -> Unit = {
                        Surface(
                            onClick = onOpenVehicle,
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .28f)),
                            modifier = Modifier.heightIn(min = 48.dp).semantics {
                                contentDescription = if (vehicleProfileConfigured) {
                                    "Araç profili: ${vehicle.name}, kullanıcı ayarlı batarya ${vehicle.currentBatteryPercent} yüzde, tahmini menzil ${estimateUsableRangeKm(vehicle)} kilometre"
                                } else "Araç profili ayarlanmadı. Örnek batarya ve menzil değeri gösterilmiyor. Araç ayarını aç."
                            },
                        ) {
                            Column(Modifier.padding(horizontal = 11.dp, vertical = 5.dp), horizontalAlignment = Alignment.End) {
                                if (vehicleProfileConfigured) {
                                    Text("${vehicle.currentBatteryPercent}%", color = colors.primary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("~${estimateUsableRangeKm(vehicle)} km", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                } else {
                                    Text("Araç ekle", color = colors.primary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Menzil için ayarla", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    val vehicleShortcut: @Composable () -> Unit = {
                        Surface(
                            onClick = onOpenVehicle,
                            shape = CircleShape,
                            color = colors.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .55f)),
                            modifier = Modifier.size(48.dp).semantics {
                                contentDescription = if (vehicleProfileConfigured) {
                                    "Araç profili: ${vehicle.name}, kullanıcı ayarlı batarya ${vehicle.currentBatteryPercent} yüzde, tahmini menzil ${estimateUsableRangeKm(vehicle)} kilometre"
                                } else "Araç profili ayarlanmadı. Örnek batarya ve menzil değeri gösterilmiyor. Araç ayarını aç."
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                VoltaviaIcon(VoltaviaIconKind.Car, colors.onSurface, size = 21.dp)
                            }
                        }
                    }
                    val headerActions: @Composable () -> Unit = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = { onFullScreenChange(true) },
                            shape = CircleShape,
                            color = colors.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .62f)),
                            modifier = Modifier.size(48.dp).testTag("map-fullscreen-toggle")
                                .semantics { contentDescription = "Haritayı tam ekran aç" },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                VoltaviaIcon(VoltaviaIconKind.Fullscreen, colors.onSurface, size = 20.dp)
                            }
                        }
                        if (hasInteractiveMapBasemap) {
                            Surface(
                                onClick = { mapReloadKey++ },
                                shape = CircleShape,
                                color = colors.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .62f)),
                                modifier = Modifier.size(48.dp).testTag("map-retry-button")
                                    .semantics { contentDescription = "Harita altlığını yeniden yükle" },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    VoltaviaIcon(VoltaviaIconKind.Refresh, colors.onSurface, size = 20.dp)
                                }
                            }
                        }
                        }
                    }
                    if (compactDiscoveryHeader) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            stationCountHeader()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                vehicleShortcut()
                                headerActions()
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f)) { stationCountHeader() }
                            vehicleSummary()
                            headerActions()
                        }
                    }

                    LazyRow(
                        modifier = Modifier.fillMaxWidth().testTag("map-quick-filters")
                            .semantics { contentDescription = "Hızlı istasyon filtreleri, yatay kaydırılabilir" },
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        item(key = "filter-all") {
                            QuickFilter("Tümü", selectedQuickFilter == "Tümü", onQuickFilter, value = "Tümü",
                                modifier = Modifier.testTag("map-filter-all"))
                        }
                        item(key = "filter-fast") {
                            QuickFilter("Hızlı", selectedQuickFilter == "Hızlı şarj", onQuickFilter, value = "Hızlı", enabled = hasPowerData,
                                modifier = Modifier.testTag("map-filter-fast"))
                        }
                        item(key = "filter-available") {
                            QuickFilter("Uygun", selectedQuickFilter == "Uygun", onQuickFilter, value = "Uygun", enabled = availabilityFilterEnabled,
                                modifier = Modifier.testTag("map-filter-available"))
                        }
                        item(key = "filter-vehicle-compatible") {
                            QuickFilter("Araç", selectedQuickFilter == "Araç uyumlu", onQuickFilter, value = "Aracıma uygun",
                                enabled = vehicleProfileConfigured && regionStations.any { it.connectors.isNotEmpty() },
                                modifier = Modifier.testTag("map-filter-compatible")
                                    .semantics {
                                        contentDescription = if (vehicleProfileConfigured) "Aracıma uygun istasyonlar filtresi"
                                        else "Araç uyumluluk filtresi kapalı. Önce araç profilini ekle."
                                    })
                        }
                        item(key = "filter-favorites") {
                            QuickFilter("Favori", selectedQuickFilter == "Favoriler", onQuickFilter, value = "Favoriler",
                                modifier = Modifier.testTag("map-filter-favorites")
                                    .semantics { contentDescription = "Favoriler filtresi, $favoriteCount kayıt" })
                        }
                    }

                    if (!vehicleProfileConfigured) {
                        Surface(
                            onClick = onOpenVehicle,
                            color = colors.primaryContainer.copy(alpha = .92f),
                            contentColor = colors.onPrimaryContainer,
                            shape = RoundedCornerShape(15.dp),
                            modifier = Modifier.fillMaxWidth().testTag("map-configure-vehicle-prompt"),
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Aracını ekle, soket uyumunu doğru hesaplayalım", modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onPrimaryContainer, size = 18.dp)
                            }
                        }
                    }

                    catalogRefreshWarning?.let { warning ->
                        Surface(
                            color = colors.errorContainer,
                            contentColor = colors.onErrorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("map-catalog-refresh-warning")
                                .semantics {
                                    contentDescription = "EPDK çevrimiçi istasyon yenilemesi başarısız; $catalogRefreshStatusLabel. $warning"
                                },
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Yenileme başarısız · $catalogRefreshStatusLabel", modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                OutlinedButton(
                                    onClick = onRetryCatalog,
                                    enabled = retryWaitSeconds == 0,
                                    modifier = Modifier.heightIn(min = 40.dp),
                                ) {
                                    Text(if (retryWaitSeconds > 0) "${retryWaitSeconds} sn" else "Yenile", maxLines = 1)
                                }
                            }
                        }
                    }

                    if (nearbyLoading || nearbyNotice != null) {
                        Text(
                            if (nearbyLoading) "Yakındaki topluluk istasyonları aranıyor…" else nearbyNotice?.message.orEmpty(),
                            color = when (nearbyNotice?.tone) {
                                NoticeTone.Error -> colors.error
                                NoticeTone.Warning -> colors.tertiary
                                else -> colors.onSurfaceVariant
                            },
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (discoveryScrollState.maxValue > 0 && discoveryScrollState.value < discoveryScrollState.maxValue - 8) {
                Surface(
                    onClick = { discoveryScrollScope.launch { discoveryScrollState.animateScrollTo(discoveryScrollState.maxValue) } },
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .24f)),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        .heightIn(min = 36.dp).testTag("map-discovery-scroll-hint")
                        .semantics { contentDescription = "Daha fazla harita filtresi ve kaynak için aşağı kaydır" },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Daha fazla filtre ve kaynak", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        Text("Aşağı kaydır  ↓", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            }

            Spacer(Modifier.weight(1f))
            if (!keyboardVisible) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalAlignment = Alignment.Bottom) {
                Surface(
                    onClick = { showMapAttribution = true },
                    color = colors.surface.copy(alpha = .94f),
                    contentColor = colors.onSurface,
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .28f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                        .semantics { contentDescription = "Harita sağlayıcıları ve veri lisansını görüntüle" },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        VoltaviaIcon(VoltaviaIconKind.MapPin, colors.primary, size = 18.dp)
                        Text("Harita kaynağı", color = colors.onSurface, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
                Surface(
                    onClick = onOpenThemes,
                    shape = CircleShape,
                    color = colors.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .7f)),
                    modifier = Modifier.size(48.dp).semantics { contentDescription = "Görünüm ayarlarını aç" },
                ) { Box(contentAlignment = Alignment.Center) { VoltaviaIcon(VoltaviaIconKind.Sun, colors.onSurface, size = 20.dp) } }
            }

            Spacer(Modifier.height(6.dp))
            if (catalogLoading) {
                Surface(color = colors.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Text("EPDK istasyon kataloğu yükleniyor…", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else if (catalogLoadFailed) {
                Surface(color = colors.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("İstasyon kataloğu açılamadı", color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Paket içindeki istasyon verisi okunamadı.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(onClick = onRetryCatalog, modifier = Modifier.heightIn(min = 48.dp)) { Text("Yeniden dene") }
                    }
                }
            } else if (stations.isEmpty()) {
                Surface(
                    color = colors.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Bu filtrede istasyon yok",
                                color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Filtreyi değiştir veya tüm istasyonları listele.",
                                color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                                maxLines = 2, overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(onClick = onSeeStations, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Liste", maxLines = 1)
                        }
                    }
                }
            } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "İstasyonlar",
                                color = colors.onSurface,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val pageIndex = mappedStations.indexOfFirst { it.id == station?.id }.let { if (it < 0) 0 else it }
                            Surface(
                                color = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    "${pageIndex + 1} / ${mappedStations.size}  ↔",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = onSeeStations,
                            modifier = Modifier.heightIn(min = 44.dp).semantics {
                                contentDescription = "Filtreli istasyon listesini aç. Haritada ${mappedStations.size} koordinatlı istasyon gösteriliyor."
                            },
                        ) {
                            Text("Tüm liste", maxLines = 1)
                        }
                    }
                    MapStationCarousel(
                        stations = mappedStations,
                        selectedStationId = station?.id,
                        onStationSelected = onStationMarkerClick,
                        onOpenStationDetails = onOpenStationDetail,
                    )
                }
            }
            }
        }

        if (isFullScreen) {
            Row(
                modifier = Modifier.align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = { showFilterSheet.value = true },
                    color = colors.surface.copy(alpha = .92f),
                    contentColor = colors.onSurface,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .30f)),
                    tonalElevation = 2.dp,
                    modifier = Modifier.size(48.dp).testTag("map-fullscreen-search-filters")
                        .semantics { contentDescription = "Tam ekranda istasyon ara ve filtrele" },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Search, colors.primary, size = 20.dp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { mapReloadKey++ },
                        color = colors.surface.copy(alpha = .92f),
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .30f)),
                        tonalElevation = 2.dp,
                        modifier = Modifier.size(48.dp).semantics { contentDescription = "Harita altlığını yeniden yükle" },
                    ) { Box(contentAlignment = Alignment.Center) { VoltaviaIcon(VoltaviaIconKind.Refresh, colors.onSurface, size = 20.dp) } }
                    Surface(
                        onClick = { onFullScreenChange(false) },
                        color = colors.surface.copy(alpha = .92f),
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .30f)),
                        tonalElevation = 2.dp,
                        modifier = Modifier.size(48.dp).testTag("map-fullscreen-exit")
                            .semantics { contentDescription = "Tam ekran haritadan çık" },
                    ) { Box(contentAlignment = Alignment.Center) { VoltaviaIcon(VoltaviaIconKind.Close, colors.onSurface, size = 20.dp) } }
                }
            }

            if (station != null) {
                Surface(
                    color = colors.surface.copy(alpha = .94f),
                    contentColor = colors.onSurface,
                    shape = RoundedCornerShape(22.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .30f)),
                    tonalElevation = 3.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .widthIn(max = 440.dp)
                        .fillMaxWidth()
                        .testTag("map-fullscreen-selected-station"),
                ) {
                    Row(
                        Modifier.padding(start = 15.dp, end = 7.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("HARİTADA SEÇİLİ", color = colors.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text(station.name, color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                listOfNotNull(station.operatorName.takeIf(String::isNotBlank), station.address.takeIf(String::isNotBlank))
                                    .joinToString(" · ").ifBlank { station.sourceLabel },
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Kaynak güncellemesi: ${station.updatedAtLabel}",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        androidx.compose.material3.TextButton(onClick = { onOpenStationDetail(station) }) {
                            Text("Detay")
                        }
                    }
                }
            } else {
                Surface(
                    color = colors.surface.copy(alpha = .94f),
                    contentColor = colors.onSurfaceVariant,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .6f)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 14.dp)
                        .semantics {
                            contentDescription = if (mapSummaryLoading) "Harita istasyonları hazırlanıyor"
                            else "Filtrelere uyan ${mappedStations.size} harita istasyonu"
                        },
                ) {
                    Text(
                        if (mapSummaryLoading) "İstasyonlar hazırlanıyor · haritayı keşfet"
                        else "${mappedStations.size} istasyon · haritayı keşfet",
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        if (showMapAttribution) {
            ModalBottomSheet(onDismissRequest = { showMapAttribution = false }) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = mapAvailableHeight * .76f).testTag("map-attribution-list"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item(key = "map-attribution-title") {
                        Text("Harita verisi ve lisansı", color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    item(key = "map-attribution-copy") {
                        Text(
                            buildString {
                                if (hasInteractiveMapBasemap) {
                                    append("Harita: OpenFreeMap · © OpenMapTiles · © OpenStreetMap contributors · ODbL.")
                                } else {
                                    append("Harita şematiktir; gerçek yol altlığı değildir.")
                                }
                                if (isDemoCatalog) {
                                    append(" İstasyon kaynağı: demo verisi.")
                                } else {
                                    append(" İstasyon kaynağı: ").append(catalogSourceLabel)
                                    append(". Kaynak yayın zamanı bilinmiyor; uygunluk ve tarife canlı değildir.")
                                }
                                if (catalogRefreshWarning != null) append(" Çevrimiçi yenileme başarısız; ")
                                    .append(catalogRefreshStatusLabel).append(".")
                                if (nearbyStationCount > 0) append(" Yakında ayrıca $nearbyStationCount topluluk noktası var.")
                            },
                        )
                    }
                    item(key = "map-attribution-link") {
                        TextButton(onClick = {
                            showMapAttribution = false
                            runCatching { uriHandler.openUri("https://www.openstreetmap.org/copyright") }
                        }) { Text("OpenStreetMap lisansı") }
                    }
                    item(key = "map-attribution-close") {
                        androidx.compose.material3.FilledTonalButton(onClick = { showMapAttribution = false }) { Text("Kapat") }
                    }
                }
            }
        }

        if (showFilterSheet.value) {
            ModalBottomSheet(onDismissRequest = { showFilterSheet.value = false }) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).testTag("map-filter-list"),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                    item(key = "map-filter-heading") {
                        Column {
                            Text("İstasyon filtreleri", color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Seçimler haritaya ve yatay istasyon kartlarına anında uygulanır.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    item(key = "map-filter-search") {
                        SearchSurface(
                            query = query,
                            onQueryChange = onQueryChange,
                            onSubmit = { focusManager.clearFocus() },
                        )
                    }
                    item(key = "map-filter-quick-presets-heading") {
                        Text("Hızlı filtreler", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    item(key = "map-filter-preset-all") {
                        QuickFilter("Tümü", selectedQuickFilter == "Tümü", onQuickFilter, value = "Tümü", maxLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("map-filter-preset-all"))
                    }
                    item(key = "map-filter-preset-fast") {
                        QuickFilter("Hızlı şarj", selectedQuickFilter == "Hızlı şarj", onQuickFilter, enabled = hasPowerData, maxLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("map-filter-preset-fast"))
                    }
                    item(key = "map-filter-preset-available") {
                        QuickFilter("Uygun", selectedQuickFilter == "Uygun", onQuickFilter, enabled = availabilityFilterEnabled, maxLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("map-filter-preset-available"))
                    }
                    if (!vehicleProfileConfigured) {
                        item(key = "map-filter-preset-vehicle-prompt") {
                            Surface(
                                onClick = onOpenVehicle,
                                color = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("map-filter-configure-vehicle"),
                            ) {
                                Text("Uyumlu istasyonları görmek için araç profilini ekle.", modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    item(key = "map-filter-preset-vehicle") {
                        QuickFilter("Aracıma uygun", selectedQuickFilter == "Araç uyumlu", onQuickFilter, value = "Aracıma uygun",
                            enabled = vehicleProfileConfigured && regionStations.any { it.connectors.isNotEmpty() }, maxLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("map-filter-preset-vehicle"))
                    }
                    item(key = "map-filter-preset-favorites") {
                        QuickFilter("Favoriler $favoriteCount", selectedQuickFilter == "Favoriler", onQuickFilter, value = "Favoriler", maxLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("map-filter-preset-favorites"))
                    }
                    item(key = "map-filter-operator") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("İşletmeci", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            if (operatorOptions.isEmpty()) {
                                Text("Bu katalogda doğrulanmış işletmeci adı bulunmuyor.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            } else {
                                Text("${operatorOptions.size} işletmeci · ada göre ara", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                VoltaviaTextField(
                                    value = operatorFacetQuery,
                                    onValueChange = { operatorFacetQuery = it },
                                    label = "Firma ara",
                                    placeholder = "İşletmeci adını yaz",
                                    leadingIcon = VoltaviaIconKind.Search,
                                    fieldModifier = Modifier.testTag("map-operator-search"),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp).testTag("map-operator-filter-options"),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    item(key = "map-operator-filter-all") {
                                    FilterChip(
                                        selected = selectedOperator == null,
                                        onClick = { onOperatorChange(null) },
                                        label = { Text("Tüm firmalar") },
                                        modifier = Modifier.fillMaxWidth().testTag("map-operator-filter-all"),
                                    )
                                    }
                                    items(visibleOperatorOptions, key = { it }) { operator ->
                                        val index = operatorOptions.indexOf(operator)
                                        FilterChip(
                                            selected = selectedOperator.equals(operator, ignoreCase = true),
                                            onClick = { onOperatorChange(if (selectedOperator.equals(operator, ignoreCase = true)) null else operator) },
                                            label = { Text(operator, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.fillMaxWidth().testTag("map-operator-filter-company-$index")
                                                .semantics { contentDescription = "Firma filtresi: $operator" },
                                        )
                                    }
                                    if (visibleOperatorOptions.isEmpty()) {
                                        item(key = "map-operator-filter-empty") {
                                            Text("Aramayla eşleşen işletmeci bulunamadı.", color = colors.onSurfaceVariant,
                                                style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item(key = "map-filter-connector") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Soket türü", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(selected = selectedConnector == null, onClick = { onConnectorChange(null) }, label = { Text("Tümü") }, modifier = Modifier.heightIn(min = 48.dp))
                                connectorOptions.forEach { connector ->
                                    FilterChip(selected = selectedConnector.equals(connector, ignoreCase = true), onClick = { onConnectorChange(connector) }, label = { Text(connector) }, modifier = Modifier.heightIn(min = 48.dp))
                                }
                            }
                        }
                    }
                    item(key = "map-filter-power") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Minimum güç", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (hasPowerData) "Güç değeri kaynakta bulunan istasyonlarla sınırla."
                                else "Bu katalogda doğrulanmış güç değeri bulunmuyor.",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Tümü", "Hızlı şarj", "Güç ≥ 100 kW", "Güç ≥ 150 kW").forEach { filter ->
                                    val label = when (filter) {
                                        "Tümü" -> "Her güç"
                                        "Hızlı şarj" -> "≥ 50 kW"
                                        else -> filter.removePrefix("Güç ")
                                    }
                                    FilterChip(
                                        selected = selectedQuickFilter == filter,
                                        enabled = hasPowerData || filter == "Tümü",
                                        onClick = { onQuickFilter(filter) },
                                        label = { Text(label) },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    )
                                }
                            }
                        }
                    }
                    item(key = "map-filter-radius") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Yakınlık", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (hasDistanceData) "Mesafe, konum izniyle alınan veya kaynakta bulunan koordinatlardan hesaplanır."
                                else "Yarıçap filtresi için önce Konumumu göster eylemiyle mesafe verisi al.",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(null, 5.0, 15.0, 30.0).forEach { radius ->
                                    FilterChip(
                                        selected = selectedRadiusKm == radius,
                                        enabled = radius == null || hasDistanceData,
                                        onClick = { onRadiusChange(radius) },
                                        label = { Text(radius?.let { "${it.toInt()} km" } ?: "Her mesafe") },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    )
                                }
                            }
                        }
                    }
                    item(key = "map-filter-region") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Bölge", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = { showCityPicker.value = true }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Text(selectedCity ?: "İl seç", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (selectedCity != null) {
                                    OutlinedButton(
                                        onClick = { if (districtOptions.isNotEmpty()) showDistrictPicker.value = true },
                                        enabled = districtOptions.isNotEmpty(),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    ) { Text(selectedDistrict ?: "İlçe seç", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                }
                            }
                            Text("Bölge seçimi koordinata göre harita kadrajını yeniler.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    item(key = "map-filter-live-state-note") {
                        Surface(color = colors.secondaryContainer, shape = RoundedCornerShape(14.dp)) {
                            Text(
                                "Uygunluk ve fiyat kaynağa bağlıdır. Bu katalogda canlı uygunluk/tarife yoksa uygulama bunları filtrelemez veya tahmin etmez.",
                                color = colors.onSecondaryContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    item(key = "map-filter-actions") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("map-filter-actions"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onQuickFilter("Tümü")
                                    onConnectorChange(null)
                                    onOperatorChange(null)
                                    onRadiusChange(null)
                                    onRegionChange(null, null)
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) { Text("Filtreleri temizle") }
                            Button(
                                onClick = {
                                    operatorFacetQuery = ""
                                    focusManager.clearFocus()
                                    showFilterSheet.value = false
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) { Text("Sonuçları göster") }
                        }
                    }
                }
            }
        }

        if (showCityPicker.value) {
            AlertDialog(
                onDismissRequest = { showCityPicker.value = false },
                title = { Text("İl seç") },
                text = {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        item(key = "all-cities") {
                            TextButton(onClick = {
                                onRegionChange(null, null)
                                showCityPicker.value = false
                            }, modifier = Modifier.fillMaxWidth()) { Text("Tüm iller") }
                        }
                        items(cityOptions, key = { it }) { city ->
                            TextButton(onClick = {
                                onRegionChange(city, null)
                                showCityPicker.value = false
                                if (regionStations.any { it.city.equals(city, ignoreCase = true) && !it.district.isNullOrBlank() }) {
                                    showDistrictPicker.value = true
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text(city, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showCityPicker.value = false }) { Text("Kapat") } },
            )
        }

        if (showDistrictPicker.value && selectedCity != null) {
            AlertDialog(
                onDismissRequest = { showDistrictPicker.value = false },
                title = { Text("$selectedCity ilçesi") },
                text = {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        item(key = "all-districts") {
                            TextButton(onClick = {
                                onRegionChange(selectedCity, null)
                                showDistrictPicker.value = false
                            }, modifier = Modifier.fillMaxWidth()) { Text("Tüm ilçeler") }
                        }
                        items(districtOptions, key = { it }) { district ->
                            TextButton(onClick = {
                                onRegionChange(selectedCity, district)
                                showDistrictPicker.value = false
                            }, modifier = Modifier.fillMaxWidth()) { Text(district, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showDistrictPicker.value = false }) { Text("Kapat") } },
            )
        }

        if (clusterStationIds.value.isNotEmpty()) {
            MapClusterPickerSheet(
                stations = clusterStations,
                onDismiss = { clusterStationIds.value = emptyList() },
                onSelectOnMap = { candidate ->
                    clusterStationIds.value = emptyList()
                    onStationMarkerClick(candidate.id)
                },
                onOpenStationDetail = { candidate ->
                    clusterStationIds.value = emptyList()
                    onOpenStationDetail(candidate)
                },
            )
        }
    }
}

@Composable
internal fun MapClusterPickerSheet(
    stations: List<ChargingStation>,
    onDismiss: () -> Unit,
    onSelectOnMap: (ChargingStation) -> Unit,
    onOpenStationDetail: (ChargingStation) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(
                "Bu bölgede ${stations.size} istasyon var",
                color = colors.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Açmak istediğin istasyonu seç.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(14.dp))
            if (stations.isEmpty()) {
                Text("Filtre değişti. Haritadan kümeyi yeniden seç.", color = colors.onSurfaceVariant)
                OutlinedButton(onClick = onDismiss) { Text("Kapat") }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    items(stations, key = { it.id }) { candidate ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp),
                            color = colors.surface,
                            contentColor = colors.onSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .6f)),
                            shadowElevation = 2.dp,
                        ) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                Text(candidate.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOfNotNull(
                                        candidate.operatorName.takeIf(String::isNotBlank),
                                        candidate.address.takeIf(String::isNotBlank),
                                        candidate.connectors.takeIf { it.isNotEmpty() }?.joinToString(" / "),
                                        candidate.powerKw?.let { "${it.toInt()} kW" },
                                    ).joinToString(" · "),
                                    color = colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    TextButton(
                                        onClick = { onSelectOnMap(candidate) },
                                        modifier = Modifier.testTag("map-cluster-select-${candidate.id}"),
                                    ) { Text("Haritada seç", maxLines = 1) }
                                    TextButton(
                                        onClick = { onOpenStationDetail(candidate) },
                                        modifier = Modifier.testTag("map-cluster-detail-${candidate.id}"),
                                    ) { Text("Detay", maxLines = 1) }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SearchSurface(query: String, onQueryChange: (String) -> Unit, onSubmit: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    GlassSurface(modifier = modifier.fillMaxWidth().heightIn(min = 52.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VoltaviaIcon(VoltaviaIconKind.Search, colors.primary, size = 21.dp)
            Spacer(Modifier.size(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                modifier = Modifier.weight(1f)
                    .testTag("map-search-field")
                    .semantics { contentDescription = "İstasyon, operatör veya adres ara" },
                decorationBox = { inner ->
                    Box {
                        if (query.isBlank()) Text(
                            "İstasyon, operatör veya adres",
                            color = colors.onSurfaceVariant,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        inner()
                    }
                },
            )
            if (query.isNotBlank()) {
                Surface(
                    onClick = { onQueryChange("") },
                    shape = CircleShape,
                    color = colors.surfaceVariant,
                    modifier = Modifier.size(48.dp).semantics { contentDescription = "Aramayı temizle" },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Close, colors.onSurfaceVariant, contentDescription = "Aramayı temizle")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickFilter(
    label: String,
    selected: Boolean,
    onSelect: (String) -> Unit,
    value: String = label,
    enabled: Boolean = true,
    maxLines: Int = 1,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = { onSelect(value) },
        enabled = enabled,
        label = { Text(label, style = MaterialTheme.typography.labelMedium, maxLines = maxLines, overflow = TextOverflow.Ellipsis) },
        modifier = modifier.heightIn(min = 48.dp),
    )
}

@Composable
internal fun MapStationCarousel(
    stations: List<ChargingStation>,
    selectedStationId: String?,
    onStationSelected: (String) -> Unit,
    onOpenStationDetails: (ChargingStation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberLazyListState()
    LaunchedEffect(stations, selectedStationId) {
        val selectedIndex = selectedStationId?.let { id -> stations.indexOfFirst { it.id == id } } ?: -1
        if (selectedIndex >= 0) state.animateScrollToItem(selectedIndex)

        var lastVisibleIndex = state.firstVisibleItemIndex
        snapshotFlow { state.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { visibleIndex ->
                if (visibleIndex != lastVisibleIndex) {
                    lastVisibleIndex = visibleIndex
                    snapshotFlow { state.isScrollInProgress }.first { scrolling -> !scrolling }
                    val layout = state.layoutInfo
                    val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
                    val settledIndex = layout.visibleItemsInfo
                        .minByOrNull { item -> kotlin.math.abs(item.offset + item.size / 2 - viewportCenter) }
                        ?.index
                    val settledStation = settledIndex?.let(stations::getOrNull)
                    if (settledStation != null && settledStation.id != selectedStationId) {
                        onStationSelected(settledStation.id)
                    }
                }
            }
    }
    LazyRow(
        modifier = modifier.testTag("map-station-carousel"),
        state = state,
        flingBehavior = rememberSnapFlingBehavior(lazyListState = state),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        // Give each item a full viewport slot so the next station never looks
        // accidentally cut off. The card itself keeps a small, even gutter.
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 5.dp),
    ) {
        items(
            items = stations,
            key = { it.id },
            contentType = { "map-station-card" },
        ) { candidate ->
            MapStationCard(
                station = candidate,
                selected = selectedStationId == candidate.id,
                onSelect = { onStationSelected(candidate.id) },
                onOpenDetails = { onOpenStationDetails(candidate) },
                // One complete card per page; the pager counter above is the
                // swipe cue so neighboring cards never appear accidentally cut.
                modifier = Modifier.fillParentMaxWidth(1f).widthIn(max = 440.dp).padding(horizontal = 2.dp),
            )
        }
    }
}

@Composable
private fun MapStationCard(
    station: ChargingStation,
    selected: Boolean,
    onSelect: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(26.dp)
    val availabilityLabel = when (station.availability) {
        AvailabilityStatus.Available -> "Uygun"
        AvailabilityStatus.Busy -> "Meşgul"
        AvailabilityStatus.Offline -> "Çevrim dışı"
        AvailabilityStatus.Unknown -> "Durum bilinmiyor"
    }
    Box(modifier = modifier) {
        Card(
            onClick = onSelect,
            shape = shape,
            colors = CardDefaults.cardColors(
                // Glass presets intentionally tint the map controls, but station
                // details must be opaque so map labels cannot show through text.
                containerColor = if (selected) colors.primaryContainer else colors.surface,
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (selected) 4.dp else 1.dp,
                pressedElevation = 1.dp,
                focusedElevation = 5.dp,
                hoveredElevation = 4.dp,
                draggedElevation = 6.dp,
                disabledElevation = 1.dp,
            ),
            border = androidx.compose.foundation.BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colors.primary.copy(alpha = .68f) else colors.outline.copy(alpha = .22f),
            ),
            modifier = Modifier.fillMaxWidth()
                .testTag("map-station-card")
                .semantics(mergeDescendants = true) {
                    this.selected = selected
                    contentDescription = buildString {
                        append(station.name)
                        if (station.operatorName.isNotBlank()) append(" · ").append(station.operatorName)
                        station.powerKw?.let { append(" · ").append(it.toInt()).append(" kW") }
                        station.connectors.takeIf { it.isNotEmpty() }?.let { append(" · Soket: ").append(it.joinToString()) }
                        append(" · Uygunluk: ").append(availabilityLabel)
                        if (station.sourceLabel.isNotBlank()) append(" · Kaynak: ").append(station.sourceLabel)
                        append(" · Kaynak güncellemesi: ").append(station.updatedAtLabel)
                        append(if (selected) " · haritada seçili" else " · haritada seçmek için dokun")
                    }
                },
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    // A station-node motif gives the preview an EV identity while
                    // keeping the actual charge/availability state data-driven.
                    Surface(
                        color = if (selected) colors.primary else colors.secondaryContainer,
                        contentColor = if (selected) colors.onPrimary else colors.onSecondaryContainer,
                        shape = RoundedCornerShape(topStart = 17.dp, topEnd = 17.dp, bottomEnd = 17.dp, bottomStart = 6.dp),
                        modifier = Modifier.size(42.dp).semantics { contentDescription = "Şarj istasyonu" },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            VoltaviaIcon(
                                VoltaviaIconKind.Bolt,
                                tint = if (selected) colors.onPrimary else colors.onSecondaryContainer,
                                size = 21.dp,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                station.name,
                                color = colors.onSurface,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            station.powerKw?.let { power ->
                                Surface(color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, shape = RoundedCornerShape(999.dp)) {
                                    Text("${power.toInt()} kW", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                                }
                            }
                        }
                        val subtitle = listOfNotNull(
                            station.operatorName.takeIf(String::isNotBlank),
                            station.district?.takeIf(String::isNotBlank)?.let { district ->
                                listOfNotNull(district, station.city?.takeIf(String::isNotBlank)).joinToString(", ")
                            } ?: station.address.takeIf { it.isNotBlank() && !it.equals("Adres bilgisi yok", ignoreCase = true) },
                        ).joinToString(" · ")
                        if (subtitle.isNotBlank()) {
                            Text(subtitle, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        val availabilityColor = when (station.availability) {
                            AvailabilityStatus.Available -> colors.tertiaryContainer
                            AvailabilityStatus.Busy -> colors.secondaryContainer
                            AvailabilityStatus.Offline -> colors.errorContainer
                            AvailabilityStatus.Unknown -> colors.surfaceVariant
                        }
                        val availabilityContentColor = when (station.availability) {
                            AvailabilityStatus.Available -> colors.onTertiaryContainer
                            AvailabilityStatus.Busy -> colors.onSecondaryContainer
                            AvailabilityStatus.Offline -> colors.onErrorContainer
                            AvailabilityStatus.Unknown -> colors.onSurfaceVariant
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                            station.connectors.firstOrNull()?.let { connector ->
                                Surface(
                                    color = colors.surfaceVariant,
                                    contentColor = colors.onSurfaceVariant,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(if (station.connectors.size > 1) "$connector +${station.connectors.size - 1}" else connector,
                                        style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 5.dp))
                                }
                            } ?: Spacer(Modifier.weight(1f))
                            station.distanceKm?.let { distance ->
                                Text(if (distance < 1f) "<1 km" else "${distance.toInt()} km", color = colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            Surface(color = availabilityColor, contentColor = availabilityContentColor, shape = RoundedCornerShape(999.dp)) {
                                Text(availabilityLabel, style = MaterialTheme.typography.labelSmall, maxLines = 2,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                            }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(station.sourceLabel, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            TextButton(onClick = onOpenDetails, modifier = Modifier.heightIn(min = 44.dp)) {
                                Text("Nokta detayları")
                                VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.primary, size = 16.dp)
                            }
                        }
                        Text(
                            "Güncelleme: ${station.updatedAtLabel}",
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 1.dp, end = 12.dp, bottom = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Deliberately illustrative until the KMP map provider and station feed are selected. */
@Composable
private fun DemoMapCanvas(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier.clip(RoundedCornerShape(0.dp))) {
        drawRect(colors.background)
        val land = colors.surfaceVariant.copy(alpha = .4f)
        val park = colors.primary.copy(alpha = .065f)
        drawCircle(park, radius = size.minDimension * .2f, center = androidx.compose.ui.geometry.Offset(size.width * .17f, size.height * .52f))
        drawCircle(park, radius = size.minDimension * .15f, center = androidx.compose.ui.geometry.Offset(size.width * .84f, size.height * .68f))
        val roads = listOf(
            Path().apply { moveTo(-40f, size.height * .25f); cubicTo(size.width * .18f, size.height * .18f, size.width * .22f, size.height * .49f, size.width * .53f, size.height * .44f); cubicTo(size.width * .8f, size.height * .39f, size.width * .82f, size.height * .16f, size.width + 40f, size.height * .22f) },
            Path().apply { moveTo(size.width * .18f, -20f); cubicTo(size.width * .22f, size.height * .25f, size.width * .37f, size.height * .53f, size.width * .4f, size.height + 20f) },
            Path().apply { moveTo(size.width * .78f, -20f); cubicTo(size.width * .68f, size.height * .25f, size.width * .83f, size.height * .72f, size.width * .71f, size.height + 20f) },
            Path().apply { moveTo(-30f, size.height * .72f); cubicTo(size.width * .24f, size.height * .63f, size.width * .66f, size.height * .86f, size.width + 30f, size.height * .73f) },
        )
        roads.forEach { path ->
            drawPath(path, land, style = Stroke(width = 23.dp.toPx(), cap = StrokeCap.Round))
            drawPath(path, colors.outline.copy(alpha = .28f), style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round))
        }
        val pins = listOf(
            androidx.compose.ui.geometry.Offset(size.width * .23f, size.height * .35f),
            androidx.compose.ui.geometry.Offset(size.width * .64f, size.height * .31f),
            androidx.compose.ui.geometry.Offset(size.width * .78f, size.height * .59f),
            androidx.compose.ui.geometry.Offset(size.width * .39f, size.height * .77f),
            androidx.compose.ui.geometry.Offset(size.width * .58f, size.height * .83f),
        )
        pins.forEachIndexed { index, point ->
            val radius = if (index == 1) 14.dp.toPx() else 11.dp.toPx()
            drawCircle(colors.primary.copy(alpha = .18f), radius = radius + 7.dp.toPx(), center = point)
            drawCircle(colors.surface, radius = radius + 2.dp.toPx(), center = point)
            drawCircle(colors.primary, radius = radius, center = point)
            // Battery bolt as crisp geometric strokes rather than a font glyph.
            val bolt = Path().apply {
                moveTo(point.x + radius * .15f, point.y - radius * .62f)
                lineTo(point.x - radius * .25f, point.y + radius * .02f)
                lineTo(point.x + radius * .04f, point.y + radius * .02f)
                lineTo(point.x - radius * .13f, point.y + radius * .55f)
                lineTo(point.x + radius * .28f, point.y - radius * .08f)
                lineTo(point.x + radius * .02f, point.y - radius * .08f)
                close()
            }
            drawPath(bolt, colors.onPrimary)
        }
    }
}
