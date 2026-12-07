package com.ferdidrgn.voltavia.kmp.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaCard
import com.ferdidrgn.voltavia.kmp.core.designsystem.CatalogRetryAction
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.domain.analytics.StationInsightScope
import com.ferdidrgn.voltavia.kmp.core.domain.analytics.filterStationInsights
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.domain.vehicle.estimateUsableRangeKm
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.operator.OperatorSummary
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.painterResource
import com.ferdidrgn.voltavia.kmp.generated.resources.Res
import com.ferdidrgn.voltavia.kmp.generated.resources.voltavia_onboarding_hero

/** Dashboard summarizes the local vehicle, saved places and actual catalog state. */
@Composable
fun HomeDashboardScreen(
    vehicle: VehicleProfile,
    vehicleProfileConfigured: Boolean = false,
    drivingRoute: DrivingRoutePlan?,
    operatorPreviews: List<OperatorSummary>,
    favoriteStations: List<ChargingStation>,
    insightFavoriteIds: Set<String> = favoriteStations.mapTo(mutableSetOf()) { it.id },
    favoriteCount: Int,
    catalogCount: Int,
    catalogStations: List<ChargingStation>,
    catalogSourceLabel: String,
    nearbyStationCount: Int,
    nearbyLoading: Boolean,
    nearbySearchCompleted: Boolean,
    nearbyFailure: String?,
    connectorMatchCount: Int?,
    isDemoCatalog: Boolean,
    catalogNotice: String?,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    catalogRefreshWarning: String? = null,
    catalogRefreshRetryAfterEpochMillis: Long? = null,
    onRetryCatalog: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenStations: () -> Unit,
    onOpenStationSearch: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenFavoriteStation: (ChargingStation) -> Unit,
    onOpenRoute: () -> Unit,
    onOpenVehicle: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenOperator: (String) -> Unit,
    onOpenInsightResults: (StationInsightScope) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val largeTextLayout = LocalDensity.current.fontScale >= 1.15f
    var insightMode by rememberSaveable { mutableIntStateOf(0) }
    var insightScopeIndex by rememberSaveable { mutableIntStateOf(0) }
    var insightSortIndex by rememberSaveable { mutableIntStateOf(0) }
    LazyColumn(
        modifier = modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).testTag("home-dashboard-list"),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 18.dp),
    ) {
        item(key = "home-header", contentType = "dashboard-header") {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).testTag("home-discovery-panel")) {
                Image(
                    painter = painterResource(Res.drawable.voltavia_onboarding_hero),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = .08f), Color.Black.copy(alpha = .72f)),
                )))
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("VOLTAVIA  /  SÜRÜŞ ÖZETİ", color = Color.White.copy(alpha = .85f),
                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                    Text("Yolun açık.", color = Color.White, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                    Surface(
                        onClick = onOpenStationSearch,
                        shape = RoundedCornerShape(15.dp),
                        color = colors.surface,
                        contentColor = colors.onSurface,
                        border = BorderStroke(1.dp, colors.outline.copy(alpha = .28f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("home-station-search"),
                    ) {
                        Row(Modifier.padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                            VoltaviaIcon(VoltaviaIconKind.Search, colors.primary, size = 19.dp, contentDescription = "")
                            Spacer(Modifier.width(9.dp))
                            Text("İstasyon, şehir veya operatör ara", color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onSurfaceVariant, size = 18.dp)
                        }
                    }
                    if (largeTextLayout) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = onOpenMap, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = RoundedCornerShape(15.dp)) {
                                VoltaviaIcon(VoltaviaIconKind.MapPin, colors.onPrimary, size = 18.dp)
                                Spacer(Modifier.width(7.dp)); Text("Haritayı aç")
                            }
                            OutlinedButton(onClick = onOpenRoute, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = RoundedCornerShape(15.dp),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = .7f))) {
                                VoltaviaIcon(VoltaviaIconKind.Route, Color.White, size = 18.dp)
                                Spacer(Modifier.width(7.dp)); Text("Rota planla")
                            }
                        }
                    } else Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onOpenMap, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(15.dp)) {
                            VoltaviaIcon(VoltaviaIconKind.MapPin, colors.onPrimary, size = 18.dp)
                            Spacer(Modifier.width(6.dp)); Text("Haritayı aç", maxLines = 1)
                        }
                        OutlinedButton(onClick = onOpenRoute, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(15.dp),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = .7f))) {
                            VoltaviaIcon(VoltaviaIconKind.Route, Color.White, size = 18.dp)
                            Spacer(Modifier.width(6.dp)); Text("Rota planla", maxLines = 1)
                        }
                    }
                }
            }
        }

        item(key = "home-vehicle", contentType = "vehicle-summary") {
            Spacer(Modifier.height(16.dp))
            VehicleStatusCard(
                vehicle = vehicle,
                configured = vehicleProfileConfigured,
                largeTextLayout = largeTextLayout,
                connectorMatchCount = connectorMatchCount,
                catalogLoading = catalogLoading,
                catalogLoadFailed = catalogLoadFailed,
                onOpenVehicle = onOpenVehicle,
            )
        }

        item(key = "home-overview", contentType = "dashboard-overview") {
            Spacer(Modifier.height(18.dp))
            DashboardOverviewCard(
                catalogCount = catalogCount,
                catalogSourceLabel = catalogSourceLabel,
                catalogLoading = catalogLoading,
                catalogLoadFailed = catalogLoadFailed,
                isDemoCatalog = isDemoCatalog,
                favoriteCount = favoriteCount,
                nearbyStationCount = nearbyStationCount,
                nearbyLoading = nearbyLoading,
                nearbySearchCompleted = nearbySearchCompleted,
                nearbyFailure = nearbyFailure,
                largeTextLayout = largeTextLayout,
                onOpenStations = onOpenStations,
                onOpenMap = onOpenMap,
                onOpenFavorites = onOpenFavorites,
            )
        }

        drivingRoute?.let { route ->
            item(key = "home-route-summary", contentType = "route-summary") {
                RouteSummaryCard(route = route, onClick = onOpenRoute)
            }
        }

        item(key = "home-operators", contentType = "operator-carousel") {
          Column {
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Şarj ağları", color = colors.onSurface, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                    Text("EPDK kataloğundaki şarj ağları", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                TextButtonLabel("Tümü", onOpenStations)
            }
            Spacer(Modifier.height(10.dp))
            if (operatorPreviews.isEmpty()) {
                VoltaviaCard(
                    onClick = onOpenStations,
                    shape = RoundedCornerShape(17.dp),
                    containerColor = colors.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 15.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            val operatorStatus = when {
                                catalogLoading -> "Şarj ağları yükleniyor"
                                catalogLoadFailed -> "Şarj ağı bilgisi alınamadı"
                                catalogCount > 0 -> "Şarj ağları özetleniyor"
                                else -> "Henüz ağ bilgisi yok"
                            }
                            val operatorDescription = when {
                                catalogLoading -> "Katalog hazırlanırken istasyonları açabilirsin."
                                catalogLoadFailed -> "İstasyon kataloğunu açıp yeniden deneyebilirsin."
                                catalogCount > 0 -> "İstasyon ağı özetleri hazırlanıyor; istasyon kataloğu kullanılabilir."
                                else -> "Katalogda gösterilecek doğrulanmış ağ bulunamadı."
                            }
                            Text(operatorStatus, color = colors.onSurface,
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(operatorDescription, color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        TextButtonLabel(if (catalogLoadFailed) "Yeniden dene" else "Ağları aç",
                            if (catalogLoadFailed) onRetryCatalog else onOpenStations)
                    }
                }
            } else {
            Text("Daha fazla ağı görmek için kaydır", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            LazyRow(
                modifier = Modifier.fillMaxWidth().testTag("home-operator-carousel"),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(end = 4.dp),
            ) {
                items(
                    items = operatorPreviews.take(10),
                    key = { it.name },
                    contentType = { "operator-preview" },
                ) { operator ->
                    VoltaviaCard(
                        onClick = { onOpenOperator(operator.name) },
                        shape = RoundedCornerShape(17.dp),
                        modifier = Modifier.width(170.dp).testTag("home-operator-card-${operator.name}"),
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = CircleShape, color = colors.primaryContainer, modifier = Modifier.size(38.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Text(operator.name.firstOrNull()?.uppercase() ?: "Ş", color = colors.onPrimaryContainer,
                                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.size(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(operator.cardLabel(), color = colors.onSurface, style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                Text("${operator.stationCount} istasyon", color = colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
            }
          }
        }

        item(key = "home-insights", contentType = "catalog-insights") {
            StationInsightsCard(
                stations = catalogStations,
                favoriteIds = insightFavoriteIds,
                vehicleConnector = vehicle.connector,
                selectedMode = insightMode,
                onModeSelected = { insightMode = it },
                selectedSort = insightSortIndex,
                onSortSelected = { insightSortIndex = it },
                onResetFilters = { insightMode = 0; insightScopeIndex = 0; insightSortIndex = 0 },
                selectedScopeIndex = insightScopeIndex,
                onScopeSelected = { insightScopeIndex = it },
                onOpenResults = {
                    onOpenInsightResults(StationInsightScope.entries[insightScopeIndex.coerceIn(0, StationInsightScope.entries.lastIndex)])
                },
            )
        }

        item(key = "home-session", contentType = "session-summary") {
        Spacer(Modifier.height(18.dp))
        VoltaviaCard(
            onClick = onOpenStations,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = colors.primaryContainer, modifier = Modifier.size(42.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Bolt, colors.onPrimaryContainer, contentDescription = "Şarj")
                    }
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Şarj oturumu", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("Oturum kaynağı bağlı değil", color = colors.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Operatör hesabı veya yetkili oturum servisi bağlı değil.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(5.dp))
                    Text("İstasyonları keşfet →", color = colors.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
                VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onSurfaceVariant, size = 20.dp)
            }
        }
        }

        item(key = "home-nearby-summary", contentType = "nearby-summary") {
          Column(Modifier.fillMaxWidth().testTag("home-nearby-summary")) {
        Spacer(Modifier.height(18.dp))
        Spacer(Modifier.height(8.dp))
        VoltaviaCard(
            onClick = onOpenMap,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VoltaviaIcon(VoltaviaIconKind.MapPin, colors.primary, size = 22.dp, contentDescription = "Harita")
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Yakınındaki istasyonlar", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        when {
                            nearbyLoading -> "Yakın çevre kayıtları aranıyor…"
                            nearbyFailure != null -> "Yakın çevre aranamadı. Haritada yeniden deneyebilirsin."
                            nearbySearchCompleted && nearbyStationCount > 0 -> "$nearbyStationCount topluluk kaydı bulundu · uygunluk ve tarife doğrulanmış değildir."
                            nearbySearchCompleted -> "Bu aramada topluluk kaydı bulunamadı."
                            else -> "Konumuna göre aramak için haritayı aç."
                        },
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onSurfaceVariant, size = 20.dp)
            }
          }
        }
        }

        item(key = "home-catalog-status", contentType = "catalog-status") {
          Column {
        Spacer(Modifier.height(16.dp))
        VoltaviaCard(containerColor = if (isDemoCatalog) colors.tertiaryContainer else colors.surface,
            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 15.dp, vertical = 13.dp)) {
                Text(if (isDemoCatalog) "DEMO KATALOĞU" else "VERİ DURUMU", color = if (isDemoCatalog) colors.onTertiaryContainer else colors.primary,
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    when {
                        catalogLoading -> "İstasyon kayıtları yükleniyor."
                        catalogLoadFailed -> "İstasyon kataloğu yüklenemedi. Tekrar deneyebilirsin."
                        !catalogNotice.isNullOrBlank() -> catalogNotice
                        else -> "Paket içindeki statik istasyon kayıtları gösteriliyor. Canlı uygunluk, fiyat ve rezervasyon hizmeti bağlı değil."
                    },
                    color = if (isDemoCatalog) colors.onTertiaryContainer else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (catalogLoadFailed) TextButtonLabel("Yeniden dene", onRetryCatalog)
                else if (!isDemoCatalog && !catalogRefreshWarning.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    CatalogRetryAction(catalogRefreshRetryAfterEpochMillis, onRetryCatalog)
                }
            }
          }
        }
        }

        item(key = "home-favorites-heading", contentType = "section-heading") {
          Column {
        Spacer(Modifier.height(23.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Favori istasyonların", color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f).semantics { heading() })
            TextButtonLabel(
                if (favoriteCount == 0) "Keşfet" else "Tümünü gör",
                if (favoriteCount == 0) onOpenStations else onOpenFavorites,
            )
        }
        Spacer(Modifier.height(8.dp))
          }
        }
        if (favoriteStations.isEmpty()) {
        item(key = "home-favorites-empty", contentType = "favorite-empty-state") {
            Spacer(Modifier.height(8.dp))
            VoltaviaCard(onClick = if (catalogLoadFailed) onRetryCatalog else onOpenStations, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.heightIn(min = 62.dp).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        when {
                            catalogLoading -> "Kaydedilen istasyonlar yükleniyor…"
                            catalogLoadFailed && favoriteCount > 0 -> "$favoriteCount favori kaydın var; katalog açılamadığı için istasyonlar gösterilemiyor."
                            catalogLoadFailed -> "Katalog açılamadı; favori durumunu doğrulamak için tekrar dene."
                            favoriteCount > 0 -> "Kayıtlı favoriler bu katalog sürümüyle eşleşmiyor. Listeyi yenile."
                            else -> "Henüz favori istasyon yok. Katalogdan sık kullandığın noktaları kaydet."
                        },
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    if (catalogLoadFailed) TextButtonLabel("Yeniden dene", onRetryCatalog)
                    else VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.primary, size = 21.dp)
                }
            }
        }
        } else favoriteStations.take(3).forEach { station ->
            item(key = "home-favorite-${station.id}", contentType = "favorite-station") {
            Spacer(Modifier.height(8.dp))
            VoltaviaCard(onClick = { onOpenFavoriteStation(station) }, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(station.name, color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2)
                        Text(station.operatorName, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                    VoltaviaIcon(VoltaviaIconKind.FavoriteSelected, colors.tertiary, size = 20.dp, contentDescription = "Favori istasyon")
                }
            }
            }
        }
        item(key = "home-history", contentType = "history-summary") {
        Spacer(Modifier.height(18.dp))
        VoltaviaCard(onClick = onOpenHistory, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 15.dp, vertical = 13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ŞARJ GEÇMİŞİ", color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Hesap bağlantısı kurulduğunda oturum özetleri burada görünür.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                    VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.primary, contentDescription = "Şarj geçmişini aç")
                }
            }
        }
        }
    }
}

@Composable
private fun StationInsightsCard(
    stations: List<ChargingStation>,
    favoriteIds: Set<String>,
    vehicleConnector: String,
    selectedMode: Int,
    onModeSelected: (Int) -> Unit,
    selectedSort: Int,
    onSortSelected: (Int) -> Unit,
    onResetFilters: () -> Unit,
    selectedScopeIndex: Int,
    onScopeSelected: (Int) -> Unit,
    onOpenResults: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scopes = listOf("Tüm katalog", "Favoriler", "Aracıma uygun")
    val modes = listOf("Operatör", "Soket", "Güç", "Tarife")
    val sorts = listOf("En çok", "A–Z")
    val scopedStations = remember(stations, favoriteIds, vehicleConnector, selectedScopeIndex) {
        filterStationInsights(
            stations = stations,
            favoriteIds = favoriteIds,
            vehicleConnector = vehicleConnector,
            scope = StationInsightScope.entries[selectedScopeIndex.coerceIn(0, StationInsightScope.entries.lastIndex)],
        )
    }
    val breakdown = remember(scopedStations, selectedMode) {
        when (selectedMode) {
            1 -> scopedStations.flatMap { it.connectors }.groupingBy { it.trim().ifEmpty { "Bilinmiyor" } }.eachCount()
                .entries.sortedByDescending { it.value }.take(5).map { it.key to it.value }
            2 -> scopedStations.mapNotNull { it.powerKw }.groupingBy {
                when {
                    it <= 22.0 -> "AC · 22 kW'a kadar"
                    it <= 60.0 -> "Orta güç · 23–60 kW"
                    it <= 150.0 -> "Hızlı · 61–150 kW"
                    else -> "Yüksek güç · 150+ kW"
                }
            }.eachCount().entries.sortedByDescending { it.value }.map { it.key to it.value }
            3 -> scopedStations.mapNotNull { it.pricePerKwh?.let { price -> "₺${price.toString().removeSuffix(".0")}/kWh" } }
                .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5).map { it.key to it.value }
            else -> scopedStations.groupingBy { it.operatorName.trim().ifEmpty { "Operatör bilgisi yok" } }
                .eachCount().entries.sortedByDescending { it.value }.take(5).map { it.key to it.value }
        }
    }
    val sortedBreakdown = remember(breakdown, selectedSort) {
        if (selectedSort == 1) breakdown.sortedBy { it.first.lowercase() } else breakdown.sortedByDescending { it.second }
    }
    val maxCount = sortedBreakdown.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    Column {
        Spacer(Modifier.height(18.dp))
        VoltaviaCard(shape = RoundedCornerShape(22.dp), containerColor = colors.surface, modifier = Modifier.fillMaxWidth().testTag("home-station-insights")) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("İstasyon analizi", color = colors.onSurface, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                    Text("Katalogdaki yayınlanmış kayıtların dağılımı", color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall)
                }
                androidx.compose.foundation.lazy.LazyRow(
                    modifier = Modifier.fillMaxWidth().testTag("home-insights-scope-row"),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    items(scopes.size, key = { "insight-scope-$it" }) { index ->
                        FilterChip(
                            modifier = Modifier.testTag("home-insights-scope-$index"),
                            selected = selectedScopeIndex == index,
                            onClick = { onScopeSelected(index) },
                            label = { Text(scopes[index], maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primaryContainer,
                                selectedLabelColor = colors.onPrimaryContainer,
                            ),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { index, title ->
                        FilterChip(
                            selected = selectedMode == index,
                            onClick = { onModeSelected(index) },
                            label = { Text(title, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primaryContainer,
                                selectedLabelColor = colors.onPrimaryContainer,
                            ),
                            modifier = Modifier.weight(1f).testTag("home-insights-mode-$index"),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${scopedStations.size} istasyon kaydı", color = colors.onSurface,
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("home-insights-scope-count"))
                        Text("${scopes[selectedScopeIndex.coerceIn(scopes.indices)]} · ${modes[selectedMode.coerceIn(modes.indices)]}",
                            color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.testTag("home-insights-scope-label"))
                    }
                    sorts.forEachIndexed { index, label ->
                        FilterChip(selected = selectedSort == index, onClick = { onSortSelected(index) },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.testTag("home-insights-sort-$index"),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.tertiaryContainer,
                                selectedLabelColor = colors.onTertiaryContainer))
                    }
                }
                if (sortedBreakdown.isEmpty()) {
                    Text(if (selectedMode == 3) "Katalogda doğrulanmış tarife bilgisi bulunan istasyon yok."
                        else "Bu dağılım için katalogda yeterli kaynak bilgisi yok.",
                        color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                } else sortedBreakdown.forEachIndexed { index, (label, count) ->
                    val targetProgress = count.toFloat() / maxCount
                    val animatedProgress by animateFloatAsState(targetProgress, tween(420), label = "insight-bar-$index")
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = colors.onSurface, style = MaterialTheme.typography.labelLarge,
                                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(count.toString(), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold)
                        }
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxWidth().height(7.dp),
                            color = when (index % 3) { 0 -> colors.primary; 1 -> colors.secondary; else -> colors.tertiary },
                            trackColor = colors.surfaceVariant,
                        )
                    }
                }
                TextButton(
                    onClick = onOpenResults,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).testTag("home-insights-open-stations"),
                ) {
                    Text("Bu kapsamı istasyon listesinde aç →")
                }
                TextButton(onClick = onResetFilters, modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp)
                    .testTag("home-insights-reset")) { Text("Analiz filtrelerini sıfırla") }
                Text("Kaynak: katalog kayıtları · canlı soket uygunluğu ve geçmiş şarj tüketimi değildir.",
                    color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun VehicleStatusCard(
    vehicle: VehicleProfile,
    configured: Boolean,
    largeTextLayout: Boolean,
    connectorMatchCount: Int?,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    onOpenVehicle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    VoltaviaCard(
        onClick = onOpenVehicle,
        shape = RoundedCornerShape(22.dp),
        containerColor = colors.primary,
        modifier = Modifier.fillMaxWidth().testTag("home-vehicle-card"),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (configured) "ARACIM" else "ÖRNEK ARAÇ PROFİLİ",
                        color = colors.onPrimary.copy(alpha = .76f),
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = .8.sp,
                    )
                    Text(
                        vehicle.name,
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                }
                Surface(shape = CircleShape, color = colors.onPrimary.copy(alpha = .14f), modifier = Modifier.size(38.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Car, colors.onPrimary, contentDescription = "Araç profilini düzenle")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (largeTextLayout) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Batarya · %${vehicle.currentBatteryPercent}", color = colors.onPrimary,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tahmini menzil · ${estimateUsableRangeKm(vehicle)} km", color = colors.onPrimary,
                        style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("BATARYA", color = colors.onPrimary.copy(alpha = .76f),
                            style = MaterialTheme.typography.labelSmall, letterSpacing = .6.sp)
                        Text("%${vehicle.currentBatteryPercent}", color = colors.onPrimary,
                            fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("TAHMİNİ MENZİL", color = colors.onPrimary.copy(alpha = .76f),
                            style = MaterialTheme.typography.labelSmall, letterSpacing = .3.sp)
                        Text("${estimateUsableRangeKm(vehicle)} km", color = colors.onPrimary,
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { vehicle.currentBatteryPercent.coerceIn(0, 100) / 100f },
                modifier = Modifier.fillMaxWidth().height(7.dp).testTag("home-vehicle-battery-progress"),
                color = colors.tertiary,
                trackColor = colors.onPrimary.copy(alpha = .24f),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    !configured -> "${vehicle.connector} · Örnek değerler; düzenlemek için dokun"
                    catalogLoading -> "${vehicle.connector} · Uyumlu istasyonlar yükleniyor"
                    catalogLoadFailed -> "${vehicle.connector} · Uyum bilgisi alınamadı"
                    connectorMatchCount == null -> "${vehicle.connector} · Soket uyumu hesaplanıyor"
                    else -> "${vehicle.connector} · $connectorMatchCount katalog kaydı uyumlu"
                },
                color = colors.onPrimary.copy(alpha = .82f),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DashboardOverviewCard(
    catalogCount: Int,
    catalogSourceLabel: String,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    isDemoCatalog: Boolean,
    favoriteCount: Int,
    nearbyStationCount: Int,
    nearbyLoading: Boolean,
    nearbySearchCompleted: Boolean,
    nearbyFailure: String?,
    largeTextLayout: Boolean,
    onOpenStations: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenFavorites: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val catalogCountLabel = when {
        catalogCount > 0 -> catalogCount.toString()
        catalogLoading || catalogLoadFailed -> "—"
        else -> "0"
    }
    VoltaviaCard(
        shape = RoundedCornerShape(22.dp),
        containerColor = colors.surface,
        modifier = Modifier.fillMaxWidth().testTag("home-overview-card"),
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("Şarj rehberin", color = colors.onSurface, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                    Text(
                        when {
                            catalogLoading -> "Katalog güncelleniyor · $catalogSourceLabel"
                            catalogLoadFailed -> "Kayıtlı katalog · $catalogSourceLabel"
                            isDemoCatalog -> "Örnek katalog · $catalogSourceLabel"
                            else -> "İstasyon kataloğu · $catalogSourceLabel"
                        },
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                }
                Text(catalogCountLabel, color = colors.primary, style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, modifier = Modifier.testTag("home-overview-noktalar"))
            }
            val nearbyValue = when {
                nearbyLoading -> "Aranıyor"
                nearbyFailure != null -> "Haritadan ara"
                nearbySearchCompleted -> "$nearbyStationCount nokta"
                else -> "Keşfet"
            }
            Text("Yolculuğun için tek bakışta", color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall)
            androidx.compose.material3.HorizontalDivider(color = colors.outline.copy(alpha = .24f))
            DashboardLinkRow(
                icon = VoltaviaIconKind.MapPin,
                title = "Yakınındaki noktalar",
                value = nearbyValue,
                description = when {
                    nearbyLoading -> "Yakın çevre aranıyor"
                    nearbyFailure != null -> "Aramada sorun oluştu · tekrar dene"
                    nearbySearchCompleted && nearbyStationCount > 0 -> "Topluluk kayıtları · canlı uygunluk değildir"
                    nearbySearchCompleted -> "Bu aramada kayıt bulunamadı"
                    else -> "Konum çevrende istasyon ara"
                },
                onClick = onOpenMap,
                tag = "home-overview-yakınında",
            )
            androidx.compose.material3.HorizontalDivider(color = colors.outline.copy(alpha = .24f))
            DashboardLinkRow(
                icon = VoltaviaIconKind.Favorite,
                title = "Kaydettiklerin",
                value = favoriteCount.toString(),
                description = if (favoriteCount == 0) "Sık kullandığın noktaları favorile" else "Favori istasyonların",
                onClick = onOpenFavorites,
                tag = "home-overview-favoriler",
            )
            Surface(
                onClick = onOpenStations,
                color = colors.primary.copy(alpha = .09f),
                contentColor = colors.primary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = if (largeTextLayout) 54.dp else 48.dp)
                    .testTag("home-overview-stations-action"),
            ) {
                Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    VoltaviaIcon(VoltaviaIconKind.Bolt, colors.primary, size = 18.dp, contentDescription = "")
                    Spacer(Modifier.width(9.dp))
                    Text("İstasyon kataloğunu aç · $catalogCountLabel kayıt", modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.primary, size = 19.dp)
                }
            }
        }
    }
}

@Composable
private fun DashboardLinkRow(
    icon: VoltaviaIconKind,
    title: String,
    value: String,
    description: String,
    onClick: () -> Unit,
    tag: String,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        color = androidx.compose.ui.graphics.Color.Transparent,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag(tag),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            VoltaviaIcon(icon, colors.primary, size = 21.dp, contentDescription = "")
            Column(Modifier.weight(1f)) {
                Text(title, color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(description, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall,
                    maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Text(value, color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onSurfaceVariant, size = 18.dp)
        }
    }
}

private fun OperatorSummary.cardLabel(): String = name.trim().split(Regex("\\s+")).firstOrNull().orEmpty()

@Composable
private fun RouteSummaryCard(route: DrivingRoutePlan, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    VoltaviaCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VoltaviaIcon(VoltaviaIconKind.Route, colors.primary, size = 19.dp, contentDescription = "Hesaplanan sürüş rotası")
                Spacer(Modifier.size(8.dp))
                Text("SON ROTA PLANI", color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = .6.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "${route.originLabel} → ${route.destinationLabel}",
                color = colors.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryPill("Yol", routeDistanceLabel(route.distanceKm), Modifier.weight(1f))
                SummaryPill("Sürüş tahmini", routeDurationLabel(route.durationSeconds), Modifier.weight(1f))
            }
            Spacer(Modifier.height(7.dp))
            Text("${route.provider} · trafik dahil değil", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

private fun routeDistanceLabel(distanceKm: Double): String = if (distanceKm >= 10.0) {
    "${distanceKm.roundToInt()} km"
} else {
    val tenths = (distanceKm * 10.0).roundToInt()
    "${tenths / 10},${tenths % 10} km"
}

private fun routeDurationLabel(durationSeconds: Double): String {
    val totalMinutes = (durationSeconds / 60.0).roundToInt().coerceAtLeast(1)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours == 0 -> "$minutes dk"
        minutes == 0 -> "$hours sa"
        else -> "$hours sa $minutes dk"
    }
}

@Composable
private fun SummaryPill(title: String, value: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier, color = colors.surface.copy(alpha = .72f), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(title, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(value, color = colors.onSurface, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TextButtonLabel(label: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text(label, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}
