package com.ferdidrgn.voltavia.kmp.core.platform

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.domain.map.StationMapFeatureSelection
import com.ferdidrgn.voltavia.kmp.core.domain.map.resolveStationMapFeatureSelection
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.MapStationCluster
import com.ferdidrgn.voltavia.kmp.core.model.clusterStationsForMap
import com.ferdidrgn.voltavia.kmp.core.model.nearestMapClusterForTap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.asNumber
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.condition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.eq
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.format
import org.maplibre.compose.expressions.dsl.formatToString
import org.maplibre.compose.expressions.dsl.span
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.LocalMapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.MapEvent
import org.maplibre.compose.map.StyleLoadState
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.spatialk.geojson.BoundingBox
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position

/**
 * Shared MapLibre implementation used by iOS and Wasm.
 *
 * The Android actual keeps its platform location controls and renderer tuning,
 * while this shared path keeps station selection, clustering and route drawing
 * consistent on the other KMP targets.
 */
@Composable
internal fun InteractiveStationMap(
    modifier: Modifier,
    stations: List<ChargingStation>,
    selectedStationId: String?,
    onStationSelected: (String) -> Unit,
    onStationClusterSelected: (List<String>) -> Unit,
    isDarkTheme: Boolean,
    routeCoordinates: List<GeoCoordinate>,
    onBaseMapReady: (Boolean) -> Unit,
    fallback: @Composable () -> Unit,
) {
    var clusterZoom by remember { mutableIntStateOf(5) }
    val mapScope = rememberCoroutineScope()
    var stationGeoJson by remember { mutableStateOf(EMPTY_FEATURE_COLLECTION) }
    var renderedStationClusters by remember { mutableStateOf(emptyList<MapStationCluster>()) }
    LaunchedEffect(stations, selectedStationId, clusterZoom) {
        val snapshot = stations
        val selected = selectedStationId
        val zoom = clusterZoom
        val rendered = withContext(Dispatchers.Default) {
            val clusters = clusterStationsForMap(snapshot, zoom.toDouble(), selected)
            buildJsonObject {
                put("type", "FeatureCollection")
                putJsonArray("features") {
                    clusters.forEach { cluster ->
                        addJsonObject {
                            put("type", "Feature")
                            putJsonObject("geometry") {
                                put("type", "Point")
                                putJsonArray("coordinates") {
                                    add(cluster.longitude)
                                    add(cluster.latitude)
                                }
                            }
                            putJsonObject("properties") {
                                put("stationId", cluster.stationIds.singleOrNull() ?: CLUSTER_ID)
                                put("sourceLabel", cluster.sourceLabel)
                                if (cluster.count > 1) put("clusterCount", cluster.count)
                                putJsonArray("stationIds") { cluster.stationIds.forEach(::add) }
                            }
                        }
                    }
                }
            }.toString().let { geoJson -> clusters to geoJson }
        }
        renderedStationClusters = rendered.first
        stationGeoJson = rendered.second
    }
    val routeGeoJson = remember(routeCoordinates) {
        buildJsonObject {
            put("type", "FeatureCollection")
            putJsonArray("features") {
                if (routeCoordinates.size >= 2) {
                    addJsonObject {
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
            }
        }.toString()
    }
    val validStations = remember(stations) {
        stations.mapNotNull { candidate ->
            val lat = candidate.latitude ?: return@mapNotNull null
            val lon = candidate.longitude ?: return@mapNotNull null
            if (lat.isFinite() && lat in -90.0..90.0 && lon.isFinite() && lon in -180.0..180.0) {
                candidate to Position(latitude = lat, longitude = lon)
            } else null
        }
    }
    val state = rememberMapState(
        baseStyle = org.maplibre.compose.style.BaseStyle.Uri(openFreeMapStyleUrl(isDarkTheme)),
        initialCameraPosition = CameraPosition(
            center = Position(latitude = 39.0, longitude = 35.2),
            zoom = 5.2,
        ),
    ) {
        val mapState = LocalMapState.current
        val markers = rememberGeoJsonSource(GeoJsonData.JsonString(stationGeoJson))
        val route = rememberGeoJsonSource(GeoJsonData.JsonString(routeGeoJson))
        LineLayer(
            id = "voltavia-shared-route-casing",
            source = route,
            color = const(Color.White),
            width = const(8.dp),
        )
        LineLayer(
            id = "voltavia-shared-route-line",
            source = route,
            color = const(Color(0xFF087F69)),
            width = const(5.dp),
        )
        CircleLayer(
            id = "voltavia-shared-station-markers",
            source = markers,
            color = switch(
                condition(feature.has("clusterCount"), const(Color(0xFF176B3B))),
                condition(feature["sourceLabel"].asString() eq const("epdk"), const(Color(0xFFE7A317))),
                condition(feature["sourceLabel"].asString() eq const("osm"), const(Color(0xFF7DCEC4))),
                condition(feature["sourceLabel"].asString() eq const("volt"), const(Color(0xFF1FA38A))),
                fallback = const(Color(0xFF3E8EDE)),
            ),
            radius = switch(
                condition(feature.has("clusterCount"), const(16.dp)),
                fallback = const(7.dp),
            ),
            strokeColor = const(Color.White),
            strokeWidth = const(2.5.dp),
            hitPadding = 10.dp,
            onClick = { hits ->
                val hit = hits.firstOrNull()
                if (hit == null) return@CircleLayer ClickResult.Pass
                val properties = hit.properties
                val center = (hit.geometry as? Point)?.coordinates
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
                        val zoom = mapState?.cameraPosition?.zoom ?: 5.2
                        if (center == null || zoom >= MAX_MAP_CLUSTER_TAP_ZOOM) {
                            onStationClusterSelected(selection.stationIds)
                            ClickResult.Consume
                        } else {
                            mapScope.launch {
                                mapState?.animateCamera(
                                    CameraUpdate(center = center, zoom = (zoom + 2.5).coerceAtMost(MAX_MAP_CLUSTER_TAP_ZOOM)),
                                )
                            }
                            ClickResult.Consume
                        }
                    }
                    StationMapFeatureSelection.None -> ClickResult.Pass
                }
            },
        )
        SymbolLayer(
            id = "voltavia-shared-cluster-counts",
            source = markers,
            filter = feature.has("clusterCount"),
            textField = format(span(feature["clusterCount"].asNumber().formatToString(), textColor = const(Color.White))),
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
                id = "voltavia-shared-selected-station",
                source = markers,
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
            if (event is MapEvent.Idle) onBaseMapReady(true)
        }
    }
    LaunchedEffect(state.style.loadState) {
        if (state.style.loadState is StyleLoadState.Failed) onBaseMapReady(true)
    }
    LaunchedEffect(state) {
        snapshotFlow { kotlin.math.floor(state.cameraPosition.zoom.coerceIn(0.0, 22.0)).toInt() }
            .collect { clusterZoom = it }
    }
    LaunchedEffect(state, stations, routeCoordinates) {
        val routePoints = routeCoordinates.map { Position(latitude = it.latitude, longitude = it.longitude) }
        val points = if (routePoints.size >= 2) routePoints else validStations.map { it.second }
        try {
            when (points.size) {
                0 -> Unit
                1 -> state.animateCamera(CameraUpdate(center = points.single(), zoom = 12.0))
                else -> state.animateCameraToBounds(
                    BoundingBox(
                        west = points.minOf { it.longitude },
                        south = points.minOf { it.latitude },
                        east = points.maxOf { it.longitude },
                        north = points.maxOf { it.latitude },
                    ),
                )
            }
        } catch (_: Exception) {
            // Keep the safe Turkey overview when bounds cannot be fitted yet.
        }
    }
    LaunchedEffect(state, selectedStationId, stations) {
        val selected = validStations.firstOrNull { it.first.id == selectedStationId }?.second ?: return@LaunchedEffect
        try {
            state.animateCamera(CameraUpdate(center = selected, zoom = 14.0))
        } catch (_: Exception) {
            // The map can still render and remain pannable if the style is loading.
        }
    }

    Box(modifier.fillMaxSize()) {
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
                                mapZoom >= MAX_MAP_CLUSTER_TAP_ZOOM -> {
                                    onStationClusterSelected(nearbyCluster.stationIds)
                                    ClickResult.Consume
                                }
                                else -> {
                                    val center = Position(
                                        latitude = nearbyCluster.latitude,
                                        longitude = nearbyCluster.longitude,
                                    )
                                    mapScope.launch {
                                        val nextZoom = (state.cameraPosition.zoom + 2.5)
                                            .coerceAtMost(MAX_MAP_CLUSTER_TAP_ZOOM)
                                        state.animateCamera(CameraUpdate(center = center, zoom = nextZoom))
                                    }
                                    ClickResult.Consume
                                }
                            }
                        }
                    }
                }
            },
        ) {}
        if (state.style.loadState is StyleLoadState.Failed) {
            fallback()
            Surface(
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 4.dp,
            ) {
                Column(Modifier.heightIn(max = 320.dp).padding(18.dp)) {
                    Text("Harita yüklenemedi", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("İstasyon listesi kullanılmaya devam edebilir.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Text("Bağlantını kontrol et ve harita ekranını yeniden aç.", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private const val CLUSTER_ID = "__cluster__"
private const val MAX_MAP_CLUSTER_TAP_ZOOM = 19.5
private const val EMPTY_FEATURE_COLLECTION = "{\"type\":\"FeatureCollection\",\"features\":[]}"
