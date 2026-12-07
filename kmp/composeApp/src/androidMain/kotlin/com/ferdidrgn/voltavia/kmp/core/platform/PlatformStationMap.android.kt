package com.ferdidrgn.voltavia.kmp.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.condition
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.eq
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.asNumber
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.expressions.dsl.format
import org.maplibre.compose.expressions.dsl.formatToString
import org.maplibre.compose.expressions.dsl.span
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.LocationIndicatorLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.AndroidRenderMode
import org.maplibre.compose.map.MapUiOptions
import org.maplibre.compose.map.LocalMapState
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.map.StyleLoadState
import org.maplibre.compose.map.MapEvent
import org.maplibre.compose.location.LocationPermission
import org.maplibre.compose.location.rememberLocationState
import org.maplibre.compose.location.rememberSystemSettingsLauncher
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.BoundingBox
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.MapStationCluster
import com.ferdidrgn.voltavia.kmp.core.domain.map.StationMapFeatureSelection
import com.ferdidrgn.voltavia.kmp.core.domain.map.resolveStationMapFeatureSelection
import com.ferdidrgn.voltavia.kmp.core.model.clusterStationsForMap
import com.ferdidrgn.voltavia.kmp.core.model.nearestMapClusterForTap
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.floor

actual val hasInteractiveMapBasemap: Boolean = true
actual val supportsForegroundMapLocation: Boolean = true

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    androidx.activity.compose.BackHandler(enabled = enabled, onBack = onBack)
}

@Composable
actual fun PlatformStationMap(
    modifier: Modifier,
    stations: List<ChargingStation>,
    selectedStationId: String?,
    onStationSelected: (String) -> Unit,
    onStationClusterSelected: (List<String>) -> Unit,
    onUserLocationChanged: (latitude: Double, longitude: Double) -> Unit,
    isDarkTheme: Boolean,
    routeCoordinates: List<GeoCoordinate>,
    onBaseMapReady: (Boolean) -> Unit,
    fallback: @Composable () -> Unit,
) {
    PlatformStationMapAndroid(
        modifier = modifier,
        stations = stations,
        selectedStationId = selectedStationId,
        onStationSelected = onStationSelected,
        onStationClusterSelected = onStationClusterSelected,
        onUserLocationChanged = onUserLocationChanged,
        isDarkTheme = isDarkTheme,
        routeCoordinates = routeCoordinates,
        fallback = fallback,
        baseStyle = BaseStyle.Uri(openFreeMapStyleUrl(isDarkTheme)),
        onBaseMapReady = onBaseMapReady,
        initialCameraPosition = CameraPosition(
            center = Position(latitude = 39.0, longitude = 35.2),
            zoom = 5.2,
        ),
    )
}

/** Android rendering implementation with injectable style/camera for deterministic native map interaction tests. */
@Composable
internal fun PlatformStationMapAndroid(
    modifier: Modifier,
    stations: List<ChargingStation>,
    selectedStationId: String?,
    onStationSelected: (String) -> Unit,
    onStationClusterSelected: (List<String>) -> Unit,
    onUserLocationChanged: (latitude: Double, longitude: Double) -> Unit,
    isDarkTheme: Boolean,
    routeCoordinates: List<GeoCoordinate>,
    fallback: @Composable () -> Unit,
    baseStyle: BaseStyle,
    initialCameraPosition: CameraPosition,
    onMapStyleReadyForTest: (() -> Unit)? = null,
    onMapClustersComputedForTest: ((List<MapStationCluster>) -> Unit)? = null,
    onMapCameraZoomChangedForTest: ((Double) -> Unit)? = null,
    onMapClusterZoomComputedForTest: ((Int) -> Unit)? = null,
    onMapStateAvailableForTest: ((MapState) -> Unit)? = null,
    fitInitialCameraToStations: Boolean = true,
    onBaseMapReady: ((Boolean) -> Unit)? = null,
) {
    var clusterZoom by remember { mutableIntStateOf(5) }
    val mapScope = rememberCoroutineScope()
    var mapRetryKey by remember { mutableIntStateOf(0) }
    var locationRequestPending by remember { mutableStateOf(false) }
    var userRequestedLocation by remember { mutableStateOf(false) }
    var showLocationDisclosure by remember { mutableStateOf(false) }
    var locationDisclosureAccepted by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var locationRequestStartedAt by remember { mutableLongStateOf(0L) }
    val locationState = rememberLocationState(enabled = userRequestedLocation)
    val systemSettings = rememberSystemSettingsLauncher()
    var locationPermissionWasGranted by remember {
        mutableStateOf(locationState.permission is LocationPermission.Granted)
    }
    LaunchedEffect(locationState.permission) {
        val granted = locationState.permission is LocationPermission.Granted
        if (granted && !locationPermissionWasGranted) {
            locationRequestStartedAt = currentEpochMillis()
            userRequestedLocation = true
            locationRequestPending = true
            locationMessage = "Konum alınıyor…"
            locationState.retry()
        }
        locationPermissionWasGranted = granted
    }
    val requestLocation = {
        when (val permission = locationState.permission) {
            is LocationPermission.Granted -> {
                locationRequestStartedAt = currentEpochMillis()
                userRequestedLocation = true
                locationRequestPending = true
                locationMessage = "Güncel konum alınıyor…"
                locationState.retry()
            }
            is LocationPermission.NotGranted -> when {
                permission.canRequest != false -> {
                    locationMessage = "Haritada konumunu göstermek için izin gerekiyor."
                    locationState.requestPermission()
                }
                systemSettings.canOpenApplicationSettings -> systemSettings.openApplicationSettings()
                else -> locationMessage = "Konum iznini cihaz ayarlarından aç."
            }
            else -> locationMessage = "Konum izni durumu belirlenemedi."
        }
    }
    key(mapRetryKey) {
    var stationGeoJson by remember { mutableStateOf("{\"type\":\"FeatureCollection\",\"features\":[]}") }
    var renderedStationClusters by remember { mutableStateOf(emptyList<MapStationCluster>()) }
    LaunchedEffect(stations, selectedStationId, clusterZoom) {
        val sourceStations = stations
        val selectedId = selectedStationId
        val zoom = clusterZoom
        val rendered = withContext(Dispatchers.Default) {
            val clusters = clusterStationsForMap(sourceStations, zoom.toDouble(), selectedId)
            val geoJson = buildJsonObject {
                put("type", "FeatureCollection")
                putJsonArray("features") {
                    clusters.forEach { cluster ->
                        addJsonObject {
                            put("type", "Feature")
                            putJsonObject("geometry") {
                                put("type", "Point")
                                putJsonArray("coordinates") { add(cluster.longitude); add(cluster.latitude) }
                            }
                            putJsonObject("properties") {
                                put("stationId", cluster.stationIds.singleOrNull() ?: "__cluster__")
                                put("sourceLabel", cluster.sourceLabel)
                                if (cluster.count > 1) put("clusterCount", cluster.count)
                                putJsonArray("stationIds") { cluster.stationIds.forEach(::add) }
                            }
                        }
                    }
                }
            }.toString()
            clusters to geoJson
        }
        renderedStationClusters = rendered.first
        stationGeoJson = rendered.second
        onMapClustersComputedForTest?.invoke(rendered.first)
        onMapClusterZoomComputedForTest?.invoke(zoom)
    }
    val routeGeoJson = remember(routeCoordinates) { buildJsonObject {
        put("type", "FeatureCollection")
        putJsonArray("features") {
            if (routeCoordinates.size >= 2) addJsonObject {
                put("type", "Feature")
                putJsonObject("geometry") {
                    put("type", "LineString")
                    putJsonArray("coordinates") {
                        routeCoordinates.forEach { point ->
                            add(buildJsonArray {
                                add(point.longitude)
                                add(point.latitude)
                            })
                        }
                    }
                }
                putJsonObject("properties") { put("source", "OSRM") }
            }
        }
    } }
    val validRoutePoints = remember(routeCoordinates) {
        routeCoordinates.filter {
            it.latitude.isFinite() && it.longitude.isFinite() &&
                it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0
        }.map { Position(latitude = it.latitude, longitude = it.longitude) }
    }
    val validStationPoints = remember(stations) {
        stations.mapNotNull { station ->
            val latitude = station.latitude ?: return@mapNotNull null
            val longitude = station.longitude ?: return@mapNotNull null
            if (!latitude.isFinite() || !longitude.isFinite() ||
                latitude !in -90.0..90.0 || longitude !in -180.0..180.0
            ) return@mapNotNull null
            Position(latitude = latitude, longitude = longitude)
        }
    }
    val fittingRoute = validRoutePoints.size >= 2
    val fitPoints = if (fittingRoute) validRoutePoints else validStationPoints
    val cameraFitKey = remember(fitPoints, fittingRoute) {
        if (fitPoints.isEmpty()) {
            "empty"
        } else {
            buildString {
                append(if (fittingRoute) "route" else "stations")
                append(':').append(fitPoints.size)
                append(':').append(fitPoints.minOf { it.latitude }.toBits())
                append(':').append(fitPoints.minOf { it.longitude }.toBits())
                append(':').append(fitPoints.maxOf { it.latitude }.toBits())
                append(':').append(fitPoints.maxOf { it.longitude }.toBits())
            }
        }
    }
    // The SaveableStateHolder above this map restores MapLibre's last camera.
    // Remember which data bounds were already fitted so re-entering the map
    // does not immediately overwrite that restored camera with the default fit.
    var fittedCameraKey by rememberSaveable { mutableStateOf<String?>(null) }
    // A selected station should focus once when the selection changes. MapLibre
    // can recreate its state when this tab is restored; that must not steal the
    // user's saved pan/zoom just because the selected preview is still open.
    var focusedStationId by rememberSaveable { mutableStateOf<String?>(null) }
    val state = rememberMapState(
        baseStyle = baseStyle,
        initialCameraPosition = initialCameraPosition,
    ) {
        LocationIndicatorLayer(id = "voltavia-user-location", locationState = locationState)
        val mapState = LocalMapState.current
        val stationMarkers = rememberGeoJsonSource(GeoJsonData.JsonString(stationGeoJson))
        val plannedRoute = rememberGeoJsonSource(GeoJsonData.JsonString(routeGeoJson.toString()))
        LineLayer(
            id = "voltavia-route-casing",
            source = plannedRoute,
            color = const(Color.White),
            width = const(8.dp),
        )
        LineLayer(
            id = "voltavia-route-line",
            source = plannedRoute,
            color = const(Color(0xFF087F69)),
            width = const(5.dp),
        )
        CircleLayer(
            id = "voltavia-station-markers",
            source = stationMarkers,
            color = switch(
                // Aggregated records use a single, high-contrast brand color so
                // the count stays legible over both dense city labels and water.
                condition(
                    test = feature.has("clusterCount"),
                    output = const(Color(0xFF176B3B)),
                ),
                condition(
                    test = feature["sourceLabel"].asString() eq const("epdk"),
                    output = const(Color(0xFFE7A317)),
                ),
                condition(
                    test = feature["sourceLabel"].asString() eq const("osm"),
                    output = const(Color(0xFF7DCEC4)),
                ),
                condition(
                    test = feature["sourceLabel"].asString() eq const("volt"),
                    output = const(Color(0xFF1FA38A)),
                ),
                fallback = const(Color(0xFF3E8EDE)),
            ),
            radius = switch(
                condition(
                    test = feature.has("clusterCount"),
                    output = const(16.dp),
                ),
                fallback = const(7.dp),
            ),
            strokeColor = const(Color.White),
            strokeWidth = const(2.5.dp),
            hitPadding = 10.dp,
            onClick = { features ->
                // MapLibre returns every rendered feature hit by this tap. When
                // padded marker hit areas overlap, never let draw order choose
                // the station; Pass lets the coordinate resolver below select
                // the nearest unambiguous cluster (or reject a tie).
                val cluster = features.singleOrNull()
                    ?: return@CircleLayer ClickResult.Pass
                val properties = cluster.properties
                val center = (cluster.geometry as? Point)?.coordinates
                val selection = resolveStationMapFeatureSelection(
                    stationId = properties?.get("stationId")?.jsonPrimitive?.contentOrNull,
                    stationIds = properties?.get("stationIds")?.jsonArray
                        ?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
                    clusterCount = properties?.get("clusterCount")?.jsonPrimitive?.contentOrNull?.toIntOrNull(),
                )
                when (selection) {
                    is StationMapFeatureSelection.Station -> {
                        onStationSelected(selection.id)
                        ClickResult.Consume
                    }
                    is StationMapFeatureSelection.Cluster -> {
                        val currentZoom = mapState?.cameraPosition?.zoom ?: 5.2
                        if (center == null || currentZoom >= MAX_CLUSTER_TAP_ZOOM) {
                            onStationClusterSelected(selection.stationIds)
                            ClickResult.Consume
                        } else {
                            mapScope.launch {
                                val nextZoom = (mapState?.cameraPosition?.zoom ?: currentZoom)
                                    .plus(2.5).coerceAtMost(MAX_CLUSTER_TAP_ZOOM)
                                mapState?.animateCamera(CameraUpdate(center = center, zoom = nextZoom))
                            }
                            ClickResult.Consume
                        }
                    }
                    StationMapFeatureSelection.None -> ClickResult.Pass
                }
            },
        )
        // Liberty's glyph server serves Noto Sans. The renderer's default
        // Open Sans stack returned 404s on the emulator and caused this label
        // layer to fail silently together with the station circles.
        SymbolLayer(
            id = "voltavia-cluster-counts",
            source = stationMarkers,
            filter = feature.has("clusterCount"),
            textField = format(
                span(
                    feature["clusterCount"].asNumber().formatToString(),
                    textColor = const(Color.White),
                ),
            ),
            textFont = const(listOf("Noto Sans Regular")),
            textSize = const(13.sp),
            textColor = const(Color.White),
            textHaloColor = const(Color(0xFF0D1D13)),
            textHaloWidth = const(1.5.dp),
            textAllowOverlap = const(true),
            textIgnorePlacement = const(true),
        )
        if (selectedStationId != null) {
            CircleLayer(
                id = "voltavia-selected-station",
                source = stationMarkers,
                filter = feature["stationId"].asString() eq const(selectedStationId),
                color = const(Color(0xFF087F69)),
                radius = const(10.dp),
                strokeColor = const(Color.White),
                strokeWidth = const(3.dp),
            )
        }
    }
    LaunchedEffect(state) {
        state.events.collect { event ->
            // A style JSON can be ready before its visible vector tiles arrive.
            // MapLibre's idle event means the current view has loaded and rendered
            // the resources it needs, so keep feedback visible until this point.
            if (event is MapEvent.Idle) onBaseMapReady?.invoke(true)
        }
    }
    SideEffect { onMapStateAvailableForTest?.invoke(state) }
    LaunchedEffect(state.style.loadState) {
        when (state.style.loadState) {
            is StyleLoadState.Ready -> onMapStyleReadyForTest?.invoke()
            is StyleLoadState.Failed -> onBaseMapReady?.invoke(true)
            else -> Unit
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.cameraPosition.zoom }.collect { cameraZoom ->
            onMapCameraZoomChangedForTest?.invoke(cameraZoom)
            clusterZoom = floor(cameraZoom.coerceIn(0.0, 22.0)).toInt()
        }
    }
    LaunchedEffect(state, cameraFitKey) {
        if (fittedCameraKey == cameraFitKey) return@LaunchedEffect
        if (!fitInitialCameraToStations && !fittingRoute) {
            fittedCameraKey = cameraFitKey
            return@LaunchedEffect
        }
        try {
            if (fittingRoute) {
                state.animateCameraToBounds(
                    BoundingBox(
                        west = fitPoints.minOf { it.longitude },
                        south = fitPoints.minOf { it.latitude },
                        east = fitPoints.maxOf { it.longitude },
                        north = fitPoints.maxOf { it.latitude },
                    ),
                )
            } else when (fitPoints.size) {
                0 -> Unit
                1 -> state.animateCamera(CameraUpdate(center = fitPoints.single(), zoom = 12.0))
                else -> state.animateCameraToBounds(
                    BoundingBox(
                        west = fitPoints.minOf { it.longitude },
                        south = fitPoints.minOf { it.latitude },
                        east = fitPoints.maxOf { it.longitude },
                        north = fitPoints.maxOf { it.latitude },
                    ),
                )
            }
            fittedCameraKey = cameraFitKey
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Keep the map usable if a stale route or filtered point cannot be fit.
        }
    }
    LaunchedEffect(state, selectedStationId, stations) {
        if (selectedStationId == null) {
            focusedStationId = null
            return@LaunchedEffect
        }
        if (focusedStationId == selectedStationId) return@LaunchedEffect
        val selected = stations.firstOrNull { it.id == selectedStationId } ?: return@LaunchedEffect
        val latitude = selected.latitude?.takeIf { it.isFinite() && it in -90.0..90.0 } ?: return@LaunchedEffect
        val longitude = selected.longitude?.takeIf { it.isFinite() && it in -180.0..180.0 } ?: return@LaunchedEffect
        state.animateCamera(
            CameraUpdate(center = Position(latitude = latitude, longitude = longitude), zoom = 14.0),
        )
        focusedStationId = selectedStationId
    }
    LaunchedEffect(locationRequestPending, locationState.lastLocation) {
        val currentLocation = locationState.lastLocation ?: return@LaunchedEffect
        if (locationRequestPending) {
            val measurementTime = currentLocation.measuredAt.toEpochMilliseconds()
            val ageMillis = currentEpochMillis() - measurementTime
            if (measurementTime < locationRequestStartedAt || ageMillis !in 0..MAX_LOCATION_AGE_MILLIS) {
                return@LaunchedEffect
            }
            var cameraMoved = true
            try {
                state.animateCamera(CameraUpdate(center = currentLocation.position, zoom = 13.0))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                cameraMoved = false
            }
            onUserLocationChanged(currentLocation.position.latitude, currentLocation.position.longitude)
            locationRequestPending = false
            userRequestedLocation = false
            locationMessage = if (cameraMoved) "Güncel konumun haritada gösteriliyor." else "Konum alındı; harita yeniden açıldığında merkezlenecek."
        }
    }
    LaunchedEffect(locationRequestPending) {
        if (locationRequestPending) {
            delay(12_000)
            if (locationRequestPending) {
                locationRequestPending = false
                userRequestedLocation = false
                locationMessage = "Yeni konum alınamadı. Son bilinen konumla yeni istasyon araması yapılmadı."
            }
        }
    }
    Box(modifier) {
        // Replace MapLibre's default top-edge scale/compass overlay. The map
        // screen owns that space for search and filters; the default scale bar
        // was drawing over the title on compact and large-font devices.
        MaplibreMap(
            state = state,
            modifier = Modifier.fillMaxSize(),
            interactions = MapInteractions {
                callbacks {
                    click {
                        onUnhandled { event ->
                            val tapped = event.position
                            val mapZoom = state.cameraPosition.zoom
                            val nearbyCluster = tapped?.let {
                                nearestMapClusterForTap(
                                    clusters = renderedStationClusters,
                                    latitude = it.latitude,
                                    longitude = it.longitude,
                                    zoom = mapZoom,
                                )
                            }
                            when {
                                nearbyCluster == null -> ClickResult.Pass
                                nearbyCluster.count == 1 -> {
                                    onStationSelected(nearbyCluster.stationIds.single())
                                    ClickResult.Consume
                                }
                                mapZoom >= MAX_CLUSTER_TAP_ZOOM -> {
                                    onStationClusterSelected(nearbyCluster.stationIds)
                                    ClickResult.Consume
                                }
                                else -> {
                                    val center = Position(
                                        latitude = nearbyCluster.latitude,
                                        longitude = nearbyCluster.longitude,
                                    )
                                    mapScope.launch {
                                        val nextZoom = state.cameraPosition.zoom
                                            .plus(2.5).coerceAtMost(MAX_CLUSTER_TAP_ZOOM)
                                        state.animateCamera(CameraUpdate(center = center, zoom = nextZoom))
                                    }
                                    ClickResult.Consume
                                }
                            }
                        }
                    }
                }
            },
            // Keep the map in Compose's normal compositing order so opaque
            // search/filter panels and station cards fully cover map labels.
            uiOptions = MapUiOptions {
                renderMode = AndroidRenderMode.Texture
            },
        ) {}
        Surface(
            onClick = {
                if (locationDisclosureAccepted) requestLocation() else showLocationDisclosure = true
            },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = .96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .7f)),
            tonalElevation = 4.dp,
            modifier = Modifier.align(androidx.compose.ui.Alignment.CenterEnd).padding(end = 16.dp).size(52.dp)
                .semantics { contentDescription = "Mevcut konumumu göster" },
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                if (locationRequestPending) {
                    androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(23.dp), strokeWidth = 2.dp)
                } else {
                    VoltaviaIcon(VoltaviaIconKind.MyLocation, MaterialTheme.colorScheme.primary, size = 23.dp)
                }
            }
        }
        locationMessage?.let { message ->
            Surface(
                modifier = Modifier.align(androidx.compose.ui.Alignment.CenterEnd).padding(end = 78.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = .96f),
            ) {
                Text(message, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
            }
        }
        if (showLocationDisclosure) {
            AlertDialog(
                onDismissRequest = { showLocationDisclosure = false },
                title = { Text("Yakındaki istasyonları ara") },
                text = { Text("Devam ettiğinde yaklaşık konumun (harita araması için yuvarlatılmış koordinatlar) herkese açık Overpass/OSM servisine gönderilir. Harita, ekranda görünen alanın OpenFreeMap harita parçalarını da ister. Bu servisler istek ve IP adresi bilgilerini alabilir. Konum hesabına kaydedilmez; bu aramada kullanılır. İstasyon durumu ve tarifeler doğrulanmış canlı bilgi değildir.") },
                confirmButton = {
                    TextButton(onClick = {
                        showLocationDisclosure = false
                        locationDisclosureAccepted = true
                        requestLocation()
                    }) { Text("Konumla ara") }
                },
                dismissButton = { TextButton(onClick = { showLocationDisclosure = false }) { Text("Şimdi değil") } },
            )
        }
        if (state.style.loadState is StyleLoadState.Failed) {
            fallback()
            Surface(
                modifier = Modifier.align(androidx.compose.ui.Alignment.Center).padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = .97f),
                tonalElevation = 4.dp,
            ) {
                androidx.compose.foundation.layout.Column(
                    Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()).padding(20.dp),
                ) {
                    Text("Harita yüklenemedi", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text("Harita için internet bağlantısı gerekli. İstasyon listesi kullanılmaya devam edebilir.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { mapRetryKey++ }, modifier = Modifier.fillMaxWidth()) { Text("Haritayı yeniden dene") }
                }
            }
        }
    }
    }
}

private const val MAX_CLUSTER_TAP_ZOOM = 19.5

private const val MAX_LOCATION_AGE_MILLIS = 60_000L
