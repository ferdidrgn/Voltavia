package com.ferdidrgn.voltavia.kmp.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate

actual val hasInteractiveMapBasemap: Boolean = true
actual val supportsForegroundMapLocation: Boolean = false

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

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
) = InteractiveStationMap(
    modifier = modifier,
    stations = stations,
    selectedStationId = selectedStationId,
    onStationSelected = onStationSelected,
    onStationClusterSelected = onStationClusterSelected,
    isDarkTheme = isDarkTheme,
    routeCoordinates = routeCoordinates,
    onBaseMapReady = onBaseMapReady,
    fallback = fallback,
)
