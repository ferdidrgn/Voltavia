package com.ferdidrgn.voltavia.kmp.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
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
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.nil
import org.maplibre.compose.expressions.dsl.eq
import org.maplibre.compose.expressions.dsl.neq
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.LocationIndicatorLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.LocalMapState
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.map.StyleLoadState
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
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    onStationSelected: (String) -> Unit,
    onUserLocationChanged: (latitude: Double, longitude: Double) -> Unit,
    routeCoordinates: List<GeoCoordinate>,
    fallback: @Composable () -> Unit,
) {
    var mapRetryKey by remember { mutableIntStateOf(0) }
    var locationRequestPending by remember { mutableStateOf(false) }
    var userRequestedLocation by remember { mutableStateOf(false) }
    var showLocationDisclosure by remember { mutableStateOf(false) }
    var locationDisclosureAccepted by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var locationRequestStartedAt by remember { mutableLongStateOf(0L) }
    val mapScope = rememberCoroutineScope()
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
    val stationGeoJson = remember(stations) { buildJsonObject {
        put("type", "FeatureCollection")
        putJsonArray("features") {
            stations.forEach { station ->
                val latitude = station.latitude ?: return@forEach
                val longitude = station.longitude ?: return@forEach
                addJsonObject {
                    put("type", "Feature")
                    putJsonObject("geometry") {
                        put("type", "Point")
                        putJsonArray("coordinates") {
                            add(longitude)
                            add(latitude)
                        }
                    }
                    putJsonObject("properties") { put("stationId", station.id) }
                }
            }
        }
    } }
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
    val state = rememberMapState(
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
        initialCameraPosition = CameraPosition(
            center = Position(latitude = 39.0, longitude = 35.2),
            zoom = 5.2,
        ),
    ) {
        val mapState = LocalMapState.current
        LocationIndicatorLayer(id = "voltavia-user-location", locationState = locationState)
        val demoStations = rememberGeoJsonSource(
            GeoJsonData.JsonString(stationGeoJson.toString()),
            block = {
                cluster = true
                clusterRadius = 52
                clusterMaxZoom = 14
            },
        )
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
            id = "voltavia-station-clusters",
            source = demoStations,
            filter = feature["cluster_id"] neq nil(),
            color = const(Color(0xFF087F69)),
            radius = const(19.dp),
            strokeColor = const(Color.White),
            strokeWidth = const(3.dp),
            onClick = { features ->
                val cluster = features.firstOrNull()
                val center = (cluster?.geometry as? Point)?.coordinates
                if (cluster != null && center != null && mapState != null) {
                    mapScope.launch {
                        try {
                            val sourceHandle = mapState.style.sources[demoStations]
                            val expansionZoom = sourceHandle?.getClusterExpansionZoom(cluster)
                            val nextZoom = maxOf(
                                mapState.cameraPosition.zoom + 1.0,
                                expansionZoom ?: mapState.cameraPosition.zoom + 2.0,
                            ).coerceAtMost(18.0)
                            mapState.animateCamera(CameraUpdate(center = center, zoom = nextZoom))
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            // Keep the map responsive if a cluster became stale while the user tapped it.
                        }
                    }
                }
                ClickResult.Consume
            },
        )
        SymbolLayer(
            id = "voltavia-station-cluster-count",
            source = demoStations,
            filter = feature["cluster_id"] neq nil(),
            textField = feature["point_count_abbreviated"].asString(),
            textColor = const(Color.White),
            textSize = const(12.sp),
            textAllowOverlap = const(true),
        )
        CircleLayer(
            id = "voltavia-stations",
            source = demoStations,
            filter = feature["cluster_id"] eq nil(),
            color = const(Color(0xFF087F69)),
            radius = const(9.dp),
            strokeColor = const(Color.White),
            strokeWidth = const(3.dp),
            onClick = { features ->
                features.firstOrNull()?.properties?.get("stationId")?.jsonPrimitive?.contentOrNull
                    ?.let(onStationSelected)
                ClickResult.Consume
            },
        )
    }
    LaunchedEffect(state, stations, routeCoordinates) {
        try {
            val routePoints = routeCoordinates.filter {
                it.latitude.isFinite() && it.longitude.isFinite() &&
                    it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0
            }
            if (routePoints.size >= 2) {
                state.animateCameraToBounds(
                    BoundingBox(
                        west = routePoints.minOf { it.longitude },
                        south = routePoints.minOf { it.latitude },
                        east = routePoints.maxOf { it.longitude },
                        north = routePoints.maxOf { it.latitude },
                    ),
                )
                return@LaunchedEffect
            }

            // Keep station markers in view when the user changes region/search filters.
            // Without this, an İstanbul-filtered list can be paired with a Turkey-wide
            // camera and appear to contain no stations.
            val stationPoints = stations.mapNotNull { station ->
                val latitude = station.latitude ?: return@mapNotNull null
                val longitude = station.longitude ?: return@mapNotNull null
                if (!latitude.isFinite() || !longitude.isFinite() ||
                    latitude !in -90.0..90.0 || longitude !in -180.0..180.0
                ) return@mapNotNull null
                Position(latitude = latitude, longitude = longitude)
            }
            when (stationPoints.size) {
                0 -> Unit
                1 -> state.animateCamera(
                    CameraUpdate(center = stationPoints.single(), zoom = 12.0),
                )
                else -> state.animateCameraToBounds(
                    BoundingBox(
                        west = stationPoints.minOf { it.longitude },
                        south = stationPoints.minOf { it.latitude },
                        east = stationPoints.maxOf { it.longitude },
                        north = stationPoints.maxOf { it.latitude },
                    ),
                )
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Keep the map usable if a stale route or filtered point cannot be fit.
        }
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
        MaplibreMap(state = state, modifier = Modifier.fillMaxSize())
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

private const val MAX_LOCATION_AGE_MILLIS = 60_000L
