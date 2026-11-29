@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ferdidrgn.voltavia.kmp.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.NearbyCommunityNotice
import com.ferdidrgn.voltavia.kmp.core.model.NoticeTone
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.GlassSurface
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.vehicle.estimateUsableRangeKm
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformStationMap
import com.ferdidrgn.voltavia.kmp.core.platform.hasInteractiveMapBasemap

@Composable
fun MapHomeScreen(
    station: ChargingStation?,
    stations: List<ChargingStation>,
    nearbyLoading: Boolean,
    nearbyNotice: NearbyCommunityNotice?,
    nearbyStationCount: Int,
    isDemoCatalog: Boolean,
    availabilityFilterEnabled: Boolean,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    onRetryCatalog: () -> Unit,
    vehicle: VehicleProfile,
    drivingRoute: DrivingRoutePlan?,
    query: String,
    selectedQuickFilter: String,
    selectedConnector: String?,
    selectedRadiusKm: Double?,
    selectedCity: String?,
    selectedDistrict: String?,
    favoriteCount: Int,
    onQueryChange: (String) -> Unit,
    onSeeStations: () -> Unit,
    onQuickFilter: (String) -> Unit,
    onClearConnector: () -> Unit,
    onClearRadius: () -> Unit,
    onClearCity: () -> Unit,
    onClearDistrict: () -> Unit,
    onStationClick: () -> Unit,
    onStationMarkerClick: (String) -> Unit,
    onUserLocationChanged: (latitude: Double, longitude: Double) -> Unit,
    onOpenVehicle: () -> Unit,
    onOpenThemes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val uriHandler = LocalUriHandler.current
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Box(modifier.fillMaxSize().background(colors.background)) {
        PlatformStationMap(
            modifier = Modifier.fillMaxSize(),
            stations = stations,
            onStationSelected = onStationMarkerClick,
            onUserLocationChanged = onUserLocationChanged,
            routeCoordinates = drivingRoute?.geometry.orEmpty(),
        ) {
            DemoMapCanvas(modifier = Modifier.fillMaxSize())
        }

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Şarj noktaları", color = colors.onSurface, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VoltaviaIcon(VoltaviaIconKind.MapPin, colors.primary, size = 15.dp)
                        Text("Türkiye genelinde istasyonlar", color = colors.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
                Surface(
                    onClick = onOpenVehicle,
                    shape = CircleShape,
                    color = colors.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .7f)),
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Araç profili: ${vehicle.name}, ${vehicle.currentBatteryPercent} yüzde batarya" },
                ) {
                    Column(Modifier.padding(horizontal = 13.dp, vertical = 8.dp), horizontalAlignment = Alignment.End) {
                        Text("${vehicle.currentBatteryPercent}%", color = colors.primary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("${estimateUsableRangeKm(vehicle)} km", color = colors.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            }

            if (nearbyLoading || nearbyStationCount > 0 || nearbyNotice != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        nearbyLoading -> "Yakındaki topluluk istasyonları aranıyor…"
                        nearbyNotice != null -> nearbyNotice.message
                        else -> "$nearbyStationCount yakın OSM kaydı · topluluk verisi"
                    },
                    color = when (nearbyNotice?.tone) {
                        NoticeTone.Error -> colors.error
                        NoticeTone.Warning -> colors.tertiary
                        else -> colors.onSurfaceVariant
                    },
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(12.dp))
            SearchSurface(
                query = query,
                onQueryChange = onQueryChange,
                onSubmit = { focusManager.clearFocus(); onSeeStations() },
            )

            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                QuickFilter("Tümü", selectedQuickFilter == "Tümü", onQuickFilter, value = "Tümü")
                QuickFilter("Hızlı", selectedQuickFilter == "Hızlı şarj", onQuickFilter, value = "Hızlı")
                QuickFilter(
                    "Uygun",
                    selectedQuickFilter == "Uygun",
                    onQuickFilter,
                    value = "Uygun",
                    enabled = availabilityFilterEnabled,
                )
                QuickFilter("Aracıma uygun", selectedQuickFilter == "Araç uyumlu", onQuickFilter, value = "Aracıma uygun")
                QuickFilter("Favoriler $favoriteCount", selectedQuickFilter == "Favoriler", onQuickFilter, value = "Favoriler")
            }
            if (selectedConnector != null || selectedRadiusKm != null || selectedCity != null || selectedDistrict != null) {
                Spacer(Modifier.height(5.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    selectedConnector?.let { connector ->
                        FilterChip(
                            selected = true,
                            onClick = onClearConnector,
                            label = { Text("Soket: $connector · kaldır", maxLines = 1) },
                            modifier = Modifier.heightIn(min = 44.dp).semantics { contentDescription = "$connector soket filtresini kaldır" },
                        )
                    }
                    selectedRadiusKm?.let { radius ->
                        val radiusLabel = if (radius % 1.0 == 0.0) radius.toInt().toString() else radius.toString()
                        FilterChip(
                            selected = true,
                            onClick = onClearRadius,
                            label = { Text("Yarıçap: $radiusLabel km · kaldır", maxLines = 1) },
                            modifier = Modifier.heightIn(min = 44.dp).semantics { contentDescription = "$radiusLabel kilometre yarıçap filtresini kaldır" },
                        )
                    }
                    selectedCity?.let { city ->
                        FilterChip(
                            selected = true,
                            onClick = onClearCity,
                            label = { Text("İl: $city · kaldır", maxLines = 1) },
                            modifier = Modifier.heightIn(min = 44.dp).semantics { contentDescription = "$city il filtresini kaldır" },
                        )
                    }
                    selectedDistrict?.let { district ->
                        FilterChip(
                            selected = true,
                            onClick = onClearDistrict,
                            label = { Text("İlçe: $district · kaldır", maxLines = 1) },
                            modifier = Modifier.heightIn(min = 44.dp).semantics { contentDescription = "$district ilçe filtresini kaldır" },
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            if (!keyboardVisible) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                GlassSurface(
                    modifier = Modifier.weight(1f).clickable {
                        runCatching { uriHandler.openUri("https://www.openstreetmap.org/copyright") }
                    }.semantics { contentDescription = "Harita ve OpenStreetMap veri atfı; lisans bilgisini aç" },
                ) {
                    Text(
                        when {
                            hasInteractiveMapBasemap && isDemoCatalog -> "OpenFreeMap · © OpenStreetMap · örnek istasyonlar"
                            hasInteractiveMapBasemap -> buildString {
                                append("OpenFreeMap · © OpenMapTiles · © OpenStreetMap contributors · ODbL")
                                if (nearbyStationCount > 0) append(" · $nearbyStationCount yakın topluluk noktası")
                                append(" · EPDK statik katalog; canlı durum/tarife yok")
                            }
                            isDemoCatalog -> "Şematik harita · pin, güç ve soket bilgileri temsili"
                            else -> "Şematik harita · canlı istasyon verisi gösterilmiyor"
                        },
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
                Surface(
                    onClick = onOpenThemes,
                    shape = CircleShape,
                    color = colors.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .7f)),
                    modifier = Modifier.size(48.dp).semantics { contentDescription = "Görünüm ayarlarını aç" },
                ) { Box(contentAlignment = Alignment.Center) { VoltaviaIcon(VoltaviaIconKind.Sun, colors.onSurface, size = 20.dp) } }
            }

            Spacer(Modifier.height(10.dp))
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
            } else if (station != null) {
                StationPeek(station, onClick = onStationClick, onSeeStations = onSeeStations)
            } else {
                Surface(
                    color = colors.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Bu filtrede istasyon yok", color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Filtreyi değiştir veya tüm istasyonları görüntüle.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = onSeeStations, modifier = Modifier.heightIn(min = 48.dp)) { Text("İstasyon listesini aç") }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun SearchSurface(query: String, onQueryChange: (String) -> Unit, onSubmit: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    GlassSurface(modifier = Modifier.fillMaxWidth().height(54.dp)) {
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
                modifier = Modifier.weight(1f).semantics { contentDescription = "İstasyon, operatör veya adres ara" },
                decorationBox = { inner ->
                    Box {
                        if (query.isBlank()) Text("İstasyon, operatör veya adres", color = colors.onSurfaceVariant, fontSize = 14.sp)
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
) {
    FilterChip(
        selected = selected,
        onClick = { onSelect(value) },
        enabled = enabled,
        label = { Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1) },
        modifier = Modifier.heightIn(min = 48.dp),
    )
}

@Composable
private fun StationPeek(station: ChargingStation, onClick: () -> Unit, onSeeStations: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = .55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()).padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Harita önizlemesi", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                    Text(station.name, color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(station.operatorName, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
                VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.primary, size = 23.dp)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                DetailPill(station.powerKw?.let { "${it.toInt()} kW" } ?: "Güç bilinmiyor")
                station.connectors.take(1).forEach { DetailPill(it) }
                DetailPill("Durum bilinmiyor")
            }
            Spacer(Modifier.height(9.dp))
            Text("${station.sourceLabel} · ${station.updatedAtLabel}", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Button(onClick = onClick, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Nokta detayları")
                }
                OutlinedButton(onClick = onSeeStations, modifier = Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Liste")
                }
            }
        }
    }
}

@Composable
private fun DetailPill(label: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(9.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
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
