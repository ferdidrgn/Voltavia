package com.ferdidrgn.voltavia.kmp.feature.route

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTextField
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaCard
import com.ferdidrgn.voltavia.kmp.core.domain.route.estimateRouteEnergy
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.domain.route.matchesInputs
import com.ferdidrgn.voltavia.kmp.core.domain.route.PlanDrivingRoute
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlanningFailure
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlanningResult
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlaceCandidate
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlaceSearchResult
import com.ferdidrgn.voltavia.kmp.core.domain.route.ResolveRoutePlaceCandidates
import com.ferdidrgn.voltavia.kmp.core.platform.supportsOnlineRoutePlanning
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun RoutePlannerScreen(
    initialRoutePlan: DrivingRoutePlan? = null,
    initialOrigin: String = initialRoutePlan?.originLabel.orEmpty(),
    initialDestination: String = initialRoutePlan?.destinationLabel.orEmpty(),
    initialRequestKey: String? = null,
    stationDestinationLabel: String? = null,
    initialDestinationCoordinate: GeoCoordinate? = null,
    initialOriginCoordinate: GeoCoordinate? = null,
    onStationDestinationEdited: () -> Unit = {},
    initialBatteryPercent: Int = 64,
    initialReservePercent: Int = 15,
    vehicle: VehicleProfile = VehicleProfile("Demo EV", 88, "CCS2", initialBatteryPercent, reservePercent = initialReservePercent),
    vehicleProfileConfigured: Boolean = false,
    candidateStations: List<ChargingStation> = emptyList(),
    planDrivingRoute: PlanDrivingRoute,
    resolveRoutePlaceCandidates: ResolveRoutePlaceCandidates,
    onRoutePlanChanged: (DrivingRoutePlan?) -> Unit = {},
    onSaveRoutePlan: suspend (DrivingRoutePlan) -> Boolean = { true },
    onOpenRouteMap: () -> Unit = {},
    onOpenStationDetails: (ChargingStation) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var origin by rememberSaveable(initialRequestKey) { mutableStateOf(initialOrigin) }
    var destination by rememberSaveable(initialRequestKey) { mutableStateOf(initialDestination) }
    var originCoordinate by rememberSaveable(
        initialRequestKey,
        initialOriginCoordinate?.latitude,
        initialOriginCoordinate?.longitude,
        stateSaver = GeoCoordinateSaver,
    ) { mutableStateOf(initialOriginCoordinate) }
    var destinationCoordinate by rememberSaveable(
        initialRequestKey,
        initialDestinationCoordinate?.latitude,
        initialDestinationCoordinate?.longitude,
        stateSaver = GeoCoordinateSaver,
    ) {
        mutableStateOf(initialDestinationCoordinate)
    }
    var originCandidates by remember(initialRequestKey) { mutableStateOf(emptyList<RoutePlaceCandidate>()) }
    var destinationCandidates by remember(initialRequestKey) { mutableStateOf(emptyList<RoutePlaceCandidate>()) }
    var placeLookupLoading by remember { mutableStateOf(false) }
    var placeLookupFailure by remember { mutableStateOf<RoutePlanningFailure?>(null) }
    var battery by rememberSaveable(initialBatteryPercent) { mutableStateOf(initialBatteryPercent.toFloat()) }
    var reserve by rememberSaveable(initialReservePercent) { mutableStateOf(initialReservePercent.toFloat()) }
    var distanceInput by rememberSaveable(initialRequestKey) { mutableStateOf("") }
    val initialPlanMatchesInputs = initialRoutePlan?.matchesInputs(
        origin,
        destination,
        originCoordinate,
        destinationCoordinate,
    ) == true
    var planRequested by rememberSaveable(initialRequestKey) { mutableStateOf(initialPlanMatchesInputs) }
    var routeConsent by rememberSaveable(initialRequestKey) { mutableStateOf(false) }
    var routeLoading by remember { mutableStateOf(false) }
    var routeSaveFailed by remember { mutableStateOf(false) }
    var routePlan by remember(origin, destination, originCoordinate, destinationCoordinate, initialRoutePlan) {
        mutableStateOf(initialRoutePlan?.takeIf { initialPlanMatchesInputs })
    }
    var corridorRadiusKm by rememberSaveable(routePlan?.calculatedAtEpochMillis) { mutableStateOf(5f) }
    var selectedCorridorStopIdsText by rememberSaveable(routePlan?.calculatedAtEpochMillis) {
        mutableStateOf("")
    }
    val selectedCorridorStopIds = remember(selectedCorridorStopIdsText) {
        selectedCorridorStopIdsText.split('\n').filter(String::isNotBlank).toSet()
    }
    var allCorridorCandidates by remember { mutableStateOf(emptyList<RouteCorridorStationCandidate>()) }
    var corridorCandidatesLoading by remember { mutableStateOf(false) }
    LaunchedEffect(routePlan, candidateStations) {
        val activeRoute = routePlan
        if (activeRoute == null) {
            allCorridorCandidates = emptyList()
        } else {
            corridorCandidatesLoading = true
            allCorridorCandidates = emptyList()
            try {
                allCorridorCandidates = withContext(Dispatchers.Default) {
                    findRouteCorridorStationCandidates(activeRoute, candidateStations, 30.0)
                }
            } finally {
                corridorCandidatesLoading = false
            }
        }
    }
    val corridorCandidates = remember(allCorridorCandidates, corridorRadiusKm) {
        allCorridorCandidates.filter { it.approximateDistanceFromRouteKm <= corridorRadiusKm }
    }
    var routeFailure by remember(origin, destination) { mutableStateOf<RoutePlanningFailure?>(null) }
    val scope = rememberCoroutineScope()
    val distanceKm = distanceInput.replace(',', '.').toDoubleOrNull()
    val effectiveDistanceKm = routePlan?.distanceKm ?: distanceKm
    val distanceValid = effectiveDistanceKm != null && if (routePlan != null) effectiveDistanceKm > 0.0 else effectiveDistanceKm in 1.0..5_000.0
    val distanceInvalid = routePlan == null && distanceInput.isNotBlank() && !distanceValid
    val samePlace = origin.trim().isNotEmpty() && origin.trim().equals(destination.trim(), ignoreCase = true)
    val routePlacesValid = origin.trim().length in 2..120 && destination.trim().length in 2..120 && !samePlace
    val energyEstimate = if (distanceValid) estimateRouteEnergy(effectiveDistanceKm, vehicle.copy(
        currentBatteryPercent = battery.toInt(), reservePercent = reserve.toInt(),
    )) else null
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .testTag("route-planner-scroll")
            .padding(20.dp),
    ) {
        Text("Yol planı", color = colors.onSurface, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(6.dp))
        Text(
            "Yer adını göndererek yol rotası bulabilir veya mesafeyi elle girerek yalnızca enerji tahmini alabilirsin.",
            color = colors.onSurfaceVariant,
            fontSize = 14.sp,
        )
        if (stationDestinationLabel != null) {
            Spacer(Modifier.height(12.dp))
            Surface(color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, shape = RoundedCornerShape(16.dp)) {
                Text(
                    if (destinationCoordinate != null) {
                        "Harita konumu bulunan istasyon hedef seçildi: $stationDestinationLabel"
                    } else {
                        "İstasyon hedefi: $stationDestinationLabel. Rota oluşturmadan önce adres eşleşmesini kontrol et."
                    },
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (!vehicleProfileConfigured) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("route-sample-vehicle-notice"),
            ) {
                Text(
                    "Araç profili ayarlı değil. Batarya değerleri yalnızca örnektir; rotaya göre gerçek menzil veya telemetri göstermez. Hesaplamadan önce değerleri kendi aracına göre düzenle.",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        VoltaviaCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(Modifier.padding(18.dp)) {
                VoltaviaTextField(
                    value = origin,
                    onValueChange = {
                        origin = it
                        originCoordinate = null
                        originCandidates = emptyList()
                        placeLookupFailure = null
                        routeConsent = false
                        routePlan = null
                        routeFailure = null
                        onRoutePlanChanged(null)
                        planRequested = false
                    },
                    label = "Başlangıç adı · sonuç etiketi",
                    fieldModifier = Modifier.testTag("route-origin-input"),
                    enabled = !routeLoading && !placeLookupLoading,
                )
                Spacer(Modifier.height(10.dp))
                VoltaviaTextField(
                    value = destination,
                    onValueChange = {
                        destination = it
                        destinationCoordinate = null
                        destinationCandidates = emptyList()
                        placeLookupFailure = null
                        onStationDestinationEdited()
                        routeConsent = false
                        routePlan = null
                        routeFailure = null
                        onRoutePlanChanged(null)
                        planRequested = false
                    },
                    label = "Varış adı · sonuç etiketi",
                    fieldModifier = Modifier.testTag("route-destination-input"),
                    enabled = !routeLoading && !placeLookupLoading,
                    isError = samePlace,
                    supportingText = if (samePlace) "Başlangıç ve varış farklı yerler olmalı." else null,
                )
                if (supportsOnlineRoutePlanning) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().toggleable(
                            value = routeConsent,
                            role = Role.Checkbox,
                            onValueChange = { routeConsent = it },
                        ).padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = routeConsent, onCheckedChange = null)
                        Text(
                            if (originCoordinate != null && destinationCoordinate != null) {
                                "Mevcut konumun ve seçilen istasyonun koordinatları OSRM demo servisine gönderilir."
                            } else if (originCoordinate != null) {
                                "Mevcut konumun OSRM demo servisine, varış adı Nominatim'e gönderilir; bulunan koordinat rota için OSRM'e iletilir."
                            } else if (destinationCoordinate != null) {
                                "Başlangıç adı OpenStreetMap Nominatim'e; bulunan başlangıç konumu ve seçilen istasyonun koordinatı OSRM demo servisine gönderilir."
                            } else {
                                "Bu iki yer adı OpenStreetMap Nominatim'e, bulunan koordinatlar OSRM demo servisine gönderilir."
                            },
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        "Yalnızca genel yer adları kullan. Ev adresi veya kişisel/gizli bilgi gönderme; bu herkese açık servisler demo amaçlıdır.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                    if (originCoordinate == null || destinationCoordinate == null) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    placeLookupLoading = true
                                    placeLookupFailure = null
                                    if (originCoordinate == null) originCandidates = emptyList()
                                    if (destinationCoordinate == null) destinationCandidates = emptyList()
                                    try {
                                        if (originCoordinate == null) {
                                            when (val result = resolveRoutePlaceCandidates(origin)) {
                                                is RoutePlaceSearchResult.Found -> originCandidates = result.candidates
                                                is RoutePlaceSearchResult.Failure -> placeLookupFailure = result.reason
                                            }
                                        }
                                        if (destinationCoordinate == null && placeLookupFailure == null) {
                                            when (val result = resolveRoutePlaceCandidates(destination)) {
                                                is RoutePlaceSearchResult.Found -> destinationCandidates = result.candidates
                                                is RoutePlaceSearchResult.Failure -> placeLookupFailure = result.reason
                                            }
                                        }
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (_: Exception) {
                                        placeLookupFailure = RoutePlanningFailure.NetworkUnavailable
                                    } finally {
                                        placeLookupLoading = false
                                    }
                                }
                            },
                            enabled = routeConsent && routePlacesValid && !placeLookupLoading && !routeLoading,
                            modifier = Modifier.fillMaxWidth().testTag("route-resolve-place-candidates"),
                        ) {
                            Text(if (placeLookupLoading) "Yer eşleşmeleri aranıyor…" else "Konum eşleşmelerini bul")
                        }
                        Text(
                            "Rota çizilmeden önce başlangıç ve varış eşleşmesini sen seçersin.",
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        placeLookupFailure?.let { failure ->
                            Text(routeFailureMessage(failure), color = colors.error, style = MaterialTheme.typography.bodySmall)
                        }
                        if (originCandidates.isNotEmpty()) {
                            Text("Başlangıç eşleşmeleri", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                            originCandidates.forEachIndexed { index, candidate ->
                                OutlinedButton(
                                    onClick = {
                                        origin = candidate.displayName
                                        originCoordinate = candidate.coordinate
                                        originCandidates = emptyList()
                                        routePlan = null
                                        onRoutePlanChanged(null)
                                        planRequested = false
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("route-origin-candidate-$index"),
                                ) { Text(candidate.displayName, maxLines = 2) }
                            }
                        }
                        if (destinationCandidates.isNotEmpty()) {
                            Text("Varış eşleşmeleri", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                            destinationCandidates.forEachIndexed { index, candidate ->
                                OutlinedButton(
                                    onClick = {
                                        destination = candidate.displayName
                                        destinationCoordinate = candidate.coordinate
                                        destinationCandidates = emptyList()
                                        onStationDestinationEdited()
                                        routePlan = null
                                        onRoutePlanChanged(null)
                                        planRequested = false
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("route-destination-candidate-$index"),
                                ) { Text(candidate.displayName, maxLines = 2) }
                            }
                        }
                        if (originCandidates.isNotEmpty() || destinationCandidates.isNotEmpty()) {
                            Text(
                                "Adres eşleşmeleri © OpenStreetMap contributors · Nominatim",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Yola çıkış bataryası", color = colors.onSurface, modifier = Modifier.weight(1f))
                    Text("${battery.toInt()}%", color = colors.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = battery,
                    onValueChange = { battery = it },
                    valueRange = 0f..100f,
                    modifier = Modifier.fillMaxWidth().testTag("route-departure-battery-slider")
                        .semantics { contentDescription = "Yola çıkış bataryası" },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Varışta korunacak rezerv", color = colors.onSurface, modifier = Modifier.weight(1f))
                    Text("${reserve.toInt()}%", color = colors.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = reserve,
                    onValueChange = { reserve = it },
                    valueRange = 5f..40f,
                    modifier = Modifier.fillMaxWidth().testTag("route-arrival-reserve-slider")
                        .semantics { contentDescription = "Varışta korunacak rezerv" },
                )
                Spacer(Modifier.height(8.dp))
                VoltaviaTextField(
                    value = distanceInput,
                    onValueChange = { value ->
                        distanceInput = value.filter { char -> char.isDigit() || char == '.' || char == ',' }.take(8)
                        routePlan = null
                        routeFailure = null
                        onRoutePlanChanged(null)
                        planRequested = false
                    },
                    label = "Yol mesafesi (km)",
                    fieldModifier = Modifier.testTag("route-distance-input"),
                    isError = distanceInvalid,
                    enabled = !routeLoading,
                    supportingText = when {
                        distanceInvalid && routePlan == null -> "1–5.000 km arasında geçerli bir mesafe gir. Ondalık için virgül veya nokta kullan."
                        routePlan != null -> "Mesafe yol ağı üzerinden hesaplandı; enerji değeri araç tüketim tahminidir."
                        distanceInput.isBlank() -> "Gerçek rota için yukarıdaki onayı ver; istersen manuel mesafeyi de girebilirsin."
                        else -> "Elle girilen mesafe tahminidir; harita rotasıyla doğrulanmadı."
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (energyEstimate != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = if (energyEstimate.reserveMet) colors.primary.copy(alpha = .10f) else colors.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                if (energyEstimate.reserveMet) "Rezerv hesabı karşılanıyor" else "Bu mesafede rezerv korunmuyor",
                                color = if (energyEstimate.reserveMet) colors.primary else colors.onErrorContainer,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Yaklaşık ${formatEnergyKwh(energyEstimate.energyNeededKwh)} kWh gerekir · varışta yaklaşık %${energyEstimate.arrivalBatteryPercent}",
                                color = colors.onSurfaceVariant,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (supportsOnlineRoutePlanning) {
                    Button(
                        onClick = {
                            scope.launch {
                                routeLoading = true
                                routeFailure = null
                                routeSaveFailed = false
                                planRequested = false
                                try {
                                    when (val result = planDrivingRoute(origin, destination, destinationCoordinate, originCoordinate)) {
                                        is RoutePlanningResult.Success -> {
                                            if (onSaveRoutePlan(result.plan)) {
                                                routePlan = result.plan
                                                planRequested = true
                                            } else {
                                                routeSaveFailed = true
                                            }
                                        }
                                        is RoutePlanningResult.Failure -> routeFailure = result.reason
                                    }
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    routeFailure = RoutePlanningFailure.NetworkUnavailable
                                } finally {
                                    routeLoading = false
                                }
                            }
                        },
                        enabled = routeConsent && routePlacesValid && originCoordinate != null && destinationCoordinate != null && !routeLoading,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(15.dp),
                    ) {
                        Text(if (routeLoading) "Rota aranıyor…" else "Gerçek yol rotasını bul")
                    }
                    routeFailure?.let { failure ->
                        Spacer(Modifier.height(8.dp))
                        Text(
                            routeFailureMessage(failure),
                            color = if (failure == RoutePlanningFailure.UnsupportedPlatform) colors.tertiary else colors.error,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                    if (routeSaveFailed) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Rota bulundu fakat kaydedilemedi. Önceki kayıt korunuyor; tekrar deneyebilirsin.",
                            color = colors.error,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                } else {
                    Text(
                        "Bu platformda açık rota sağlayıcısı yapılandırılmadı. Manuel enerji tahminini kullanabilirsin.",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    )
                }
                Button(
                    onClick = {
                        routePlan = null
                        routeFailure = null
                        onRoutePlanChanged(null)
                        planRequested = true
                    },
                    enabled = !routeLoading && distanceKm != null && distanceKm in 1.0..5_000.0,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(15.dp),
                ) {
                    Text("Mesafeyle enerji tahmini oluştur")
                }
            }
        }

        if (planRequested && energyEstimate != null && effectiveDistanceKm != null) {
            Spacer(Modifier.height(18.dp))
            Text("Enerji tahmini", color = colors.onSurface, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            VoltaviaCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                containerColor = colors.surfaceVariant,
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("${origin.trim()} → ${destination.trim()}", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${formatDistanceKm(effectiveDistanceKm)} km ${if (routePlan != null) "yol rotası" else "kullanıcı tahmini"} · yaklaşık ${formatEnergyKwh(energyEstimate.energyNeededKwh)} kWh",
                        color = colors.onSurfaceVariant,
                    )
                    routePlan?.let { route ->
                        val minutes = (route.durationSeconds / 60).roundToInt()
                        Text("Tahmini sürüş: ${minutes / 60} sa ${minutes % 60} dk", color = colors.onSurfaceVariant)
                        Text("Rota sağlayıcısı: ${route.provider} · OSM atfı", color = colors.onSurfaceVariant, fontSize = 12.sp)
                    }
                    Text("Tahmini varış bataryası: %${energyEstimate.arrivalBatteryPercent}", color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (energyEstimate.reserveMet) "Girilen değerlere göre rezerv hedefi karşılanıyor."
                        else "Girilen değerlere göre rezerv hedefi karşılanmıyor; ara şarj gerekebilir.",
                        color = if (energyEstimate.reserveMet) colors.primary else colors.error,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("route-reserve-result"),
                    )
                    routePlan?.let {
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onOpenRouteMap, modifier = Modifier.fillMaxWidth()) {
                            Text("Güzergâhı haritada göster")
                        }
                    }
                }
            }
            if (routePlan == null) {
                Spacer(Modifier.height(10.dp))
                Surface(color = colors.tertiaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Gerçek yol geometrisi ve istasyon kataloğu bağlı değil; bu yüzden rota veya şarj durağı önerisi üretilmedi.",
                    color = colors.onTertiaryContainer,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(14.dp),
                )
                }
            }
            routePlan?.let { route ->
                Spacer(Modifier.height(18.dp))
                Text("Rota üzerindeki istasyon adayları", color = colors.onSurface, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Sadece koordinatı bulunan katalog kayıtları. Çizgiye kuş uçuşu yakınlık; yol sapması veya şarj önerisi değildir.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5f, 15f, 30f).forEach { radius ->
                        FilterChip(
                            selected = corridorRadiusKm == radius,
                            onClick = { corridorRadiusKm = radius },
                            label = { Text("${radius.toInt()} km") },
                        )
                    }
                }
                if (corridorCandidatesLoading) {
                    Spacer(Modifier.height(8.dp))
                    Text("Rota çevresindeki koordinatlı istasyonlar taranıyor…", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                } else if (corridorCandidates.isEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Bu yarıçapta koordinatlı istasyon kaydı yok. Daha geniş alanı seçebilir veya haritada tüm istasyonları inceleyebilirsin.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (corridorCandidates.size > 12) "${corridorCandidates.size} aday · ilk 12 gösteriliyor, güzergâh sırasına göre"
                        else "${corridorCandidates.size} aday · güzergâh sırasına göre",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 2.dp, vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth().testTag("route-corridor-stations"),
                    ) {
                        items(corridorCandidates.take(12), key = { it.station.id }, contentType = { "route-corridor-station" }) { candidate ->
                            val station = candidate.station
                            val selected = station.id in selectedCorridorStopIds
                            Surface(
                                color = if (selected) colors.primaryContainer else colors.surfaceVariant,
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier.width(272.dp),
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(station.name, color = if (selected) colors.onPrimaryContainer else colors.onSurface, fontWeight = FontWeight.Bold, maxLines = 2)
                                    Text(station.operatorName, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Rotaya yaklaşık ${formatDistanceKm(candidate.approximateDistanceFromRouteKm)} km · başlangıçtan yaklaşık ${formatDistanceKm(candidate.approximateProgressAlongRouteKm)} km",
                                        color = colors.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    val connectorFit = when {
                                        !vehicleProfileConfigured -> "Araç profili ayarlı değil"
                                        station.connectors.isEmpty() -> "Soket bilgisi bilinmiyor"
                                        station.connectors.any { normalizeRouteConnector(it) == normalizeRouteConnector(vehicle.connector) } -> "${vehicle.connector} soketi eşleşiyor"
                                        else -> "Araç soketiyle eşleşmiyor"
                                    }
                                    Text(
                                        "$connectorFit · ${station.powerKw?.let { "${it.toInt()} kW" } ?: "Güç bilinmiyor"}",
                                        color = colors.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                    Text(
                                        "${station.sourceLabel} · ${station.updatedAtLabel}",
                                        color = colors.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 2,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                selectedCorridorStopIdsText = if (selected) {
                                                    (selectedCorridorStopIds - station.id).joinToString("\n")
                                                } else {
                                                    (selectedCorridorStopIds + station.id).joinToString("\n")
                                                }
                                            },
                                            label = { Text(if (selected) "Durak taslağında" else "Durak olarak ekle") },
                                        )
                                        androidx.compose.material3.TextButton(onClick = { onOpenStationDetails(station) }) { Text("Detay") }
                                    }
                                }
                            }
                        }
                    }
                    val selectedStops = allCorridorCandidates.filter { it.station.id in selectedCorridorStopIds }
                    Text(
                        "Seçili durak taslağı · ${selectedStops.size}",
                        color = colors.onSurface,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        if (selectedStops.isEmpty()) "Adaylardan istediğini seç. Bu seçim mevcut rota taslağında tutulur; sağlayıcıya gönderilmez."
                        else "Kaldırmak için durağa dokun. Liste, güzergâh üzerindeki yaklaşık sırayı izler.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (selectedStops.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 2.dp),
                            modifier = Modifier.fillMaxWidth().testTag("route-selected-stop-draft"),
                        ) {
                            items(selectedStops, key = { it.station.id }, contentType = { "selected-route-stop" }) { stop ->
                                FilterChip(
                                    selected = true,
                                    onClick = {
                                        selectedCorridorStopIdsText = (selectedCorridorStopIds - stop.station.id).joinToString("\n")
                                    },
                                    label = { Text(stop.station.name, maxLines = 1) },
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Surface(color = colors.primary.copy(alpha = .10f), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                "Menzil tahmini; hız, hava, yük, yol eğimi ve batarya sağlığına göre değişir. Canlı harita/araç verisi olmadan bu ekran rota tavsiyesi vermez.",
                color = colors.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(15.dp),
            )
        }
    }
}

private val GeoCoordinateSaver = listSaver<GeoCoordinate?, Double>(
    save = { coordinate -> coordinate?.let { listOf(it.latitude, it.longitude) } ?: emptyList() },
    restore = { values -> if (values.size == 2) GeoCoordinate(values[0], values[1]) else null },
)

private fun normalizeRouteConnector(value: String): String = value.uppercase().replace("-", "").replace(" ", "")

private fun routeFailureMessage(failure: RoutePlanningFailure): String = when (failure) {
    RoutePlanningFailure.InvalidInput -> "Başlangıç ve varış için farklı, en az iki karakterli yer adları gir."
    RoutePlanningFailure.PlaceNotFound -> "Bu adla eşleşen yer bulunamadı. Daha açık bir il, ilçe veya adres adı dene."
    RoutePlanningFailure.OriginNotFound -> "Başlangıç yeri bulunamadı. Daha açık bir il/ilçe adı dene."
    RoutePlanningFailure.DestinationNotFound -> "Varış yeri bulunamadı. Daha açık bir il/ilçe adı dene."
    RoutePlanningFailure.NoRoadRoute -> "Bu iki yer arasında yol rotası bulunamadı."
    RoutePlanningFailure.RateLimited -> "Rota servisi çok sık kullanıldı. Biraz bekleyip tekrar dene."
    RoutePlanningFailure.UnsupportedPlatform -> "Bu platformda açık rota sağlayıcısı yapılandırılmadı."
    RoutePlanningFailure.NetworkUnavailable -> "Rota servisine şu an ulaşılamıyor. Bağlantını kontrol et veya mesafeyi elle gir."
    RoutePlanningFailure.InvalidProviderResponse -> "Rota servisi geçersiz bir yanıt verdi. Daha sonra tekrar dene."
}

private fun formatDistanceKm(distanceKm: Double): String {
    val tenths = (distanceKm * 10).roundToInt()
    val whole = tenths / 10
    val decimal = tenths % 10
    return if (decimal == 0) whole.toString() else "$whole,$decimal"
}

private fun formatEnergyKwh(energyKwh: Double): String {
    val tenths = (energyKwh * 10).roundToInt()
    val whole = tenths / 10
    val decimal = tenths % 10
    return if (decimal == 0) whole.toString() else "$whole,$decimal"
}
