package com.ferdidrgn.voltavia.kmp.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation

/** Platform map surface with an explicit fallback for targets without an online map renderer. */
@Composable
expect fun PlatformStationMap(
    modifier: Modifier = Modifier,
    stations: List<ChargingStation>,
    selectedStationId: String?,
    onStationSelected: (String) -> Unit,
    onStationClusterSelected: (List<String>) -> Unit,
    onUserLocationChanged: (latitude: Double, longitude: Double) -> Unit,
    isDarkTheme: Boolean,
    routeCoordinates: List<GeoCoordinate> = emptyList(),
    onBaseMapReady: (Boolean) -> Unit = {},
    fallback: @Composable () -> Unit,
)

/** True when this target renders an online geographic basemap. */
expect val hasInteractiveMapBasemap: Boolean

/** True when this target can obtain foreground user location from the map flow. */
expect val supportsForegroundMapLocation: Boolean

/** Platform-aware system back handling for shared detail navigation. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
