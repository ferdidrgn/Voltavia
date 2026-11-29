package com.ferdidrgn.voltavia.kmp.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate

actual val hasInteractiveMapBasemap: Boolean = false
actual val supportsForegroundMapLocation: Boolean = false

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

@Composable
actual fun PlatformStationMap(modifier: Modifier, stations: List<ChargingStation>, onStationSelected: (String) -> Unit, onUserLocationChanged: (latitude: Double, longitude: Double) -> Unit, routeCoordinates: List<GeoCoordinate>, fallback: @Composable () -> Unit) {
    fallback()
}
