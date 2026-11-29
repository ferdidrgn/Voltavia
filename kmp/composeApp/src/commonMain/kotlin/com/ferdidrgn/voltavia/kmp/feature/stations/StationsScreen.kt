@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ferdidrgn.voltavia.kmp.feature.stations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.NearbyCommunityNotice
import com.ferdidrgn.voltavia.kmp.core.model.NoticeTone
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTextField

private val stationFilters = listOf("Tümü", "Hızlı şarj", "Araç uyumlu", "Uygun", "Favoriler")

@Composable
fun StationsScreen(
    stations: List<ChargingStation>,
    regionStations: List<ChargingStation>,
    nearbyLoading: Boolean,
    nearbyNotice: NearbyCommunityNotice?,
    nearbyStationCount: Int,
    query: String,
    selectedFilter: String,
    vehicleConnector: String,
    selectedConnector: String?,
    selectedRadiusKm: Double?,
    selectedCity: String?,
    selectedDistrict: String?,
    hasDistanceData: Boolean,
    supportsForegroundMapLocation: Boolean,
    sortMode: String,
    isDemoCatalog: Boolean,
    catalogNotice: String?,
    availabilityFilterEnabled: Boolean,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    focusSearchOnEnter: Boolean,
    onSearchFocusHandled: () -> Unit,
    onRetryCatalog: () -> Unit,
    favoriteIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onConnectorChange: (String?) -> Unit,
    onRadiusChange: (Double?) -> Unit,
    onRegionChange: (city: String?, district: String?) -> Unit,
    onSortChange: (String) -> Unit,
    onStationClick: (ChargingStation) -> Unit,
    onToggleFavorite: (ChargingStation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var showRegionDialog by remember { mutableStateOf(false) }
    LaunchedEffect(focusSearchOnEnter) {
        if (focusSearchOnEnter) {
            try {
                searchFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: IllegalStateException) {
                // Navigation can outlive the focus node during a fast tab switch.
            } finally {
                onSearchFocusHandled()
            }
        }
    }
    if (showRegionDialog) {
        RegionFilterDialog(
            cities = regionStations.mapNotNull { it.city?.takeIf(String::isNotBlank) }.distinct().sorted(),
            districts = regionStations.filter { it.city == selectedCity }
                .mapNotNull { it.district?.takeIf(String::isNotBlank) }.distinct().sorted(),
            selectedCity = selectedCity,
            selectedDistrict = selectedDistrict,
            onDismiss = { showRegionDialog = false },
            onApply = { city, district ->
                onRegionChange(city, district)
                showRegionDialog = false
            },
        )
    }
    Column(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(18.dp))
        Text("İstasyonlar", color = MaterialTheme.colorScheme.onSurface, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(4.dp))
        Text("Aracına uyan şarj noktalarını keşfet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        if (nearbyLoading || nearbyStationCount > 0 || nearbyNotice != null) {
            Spacer(Modifier.height(8.dp))
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                Text(
                    when {
                        nearbyLoading -> "Yakındaki OSM topluluk kayıtları yükleniyor…"
                        nearbyNotice != null -> nearbyNotice.message
                        else -> "$nearbyStationCount yakın OSM kaydı. Uygunluk ve tarife bilinmiyor."
                    },
                    color = when (nearbyNotice?.tone) {
                        NoticeTone.Error -> MaterialTheme.colorScheme.error
                        NoticeTone.Warning -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                )
            }
        }
        if (isDemoCatalog || catalogNotice != null) {
            Spacer(Modifier.height(10.dp))
            Surface(color = MaterialTheme.colorScheme.secondary.copy(alpha = .12f), shape = RoundedCornerShape(14.dp)) {
                Text(
                    catalogNotice ?: "Örnek katalog · canlı istasyon ve uygunluk verisi bağlı değil",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        VoltaviaTextField(
            value = query,
            onValueChange = onQueryChange,
            label = "İstasyon, firma, şehir veya ilçe",
            fieldModifier = Modifier.focusRequester(searchFocusRequester),
            leadingIcon = VoltaviaIconKind.Search,
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stationFilters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onFilterChange(filter) },
                    enabled = filter != "Uygun" || availabilityFilterEnabled,
                    label = { Text(filter) },
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        FilterChip(
            selected = selectedCity != null,
            onClick = { showRegionDialog = true },
            label = {
                Text(buildString {
                    append(selectedCity ?: "İl veya ilçe seç")
                    selectedDistrict?.let { append(" · ").append(it) }
                })
            },
        )
        if (!availabilityFilterEnabled) {
            Text(
                "Uygunluk filtresi canlı istasyon verisi gerektirir.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (stations.any { it.distanceKm != null }) {
                listOf("Yakına göre", "En güçlü").forEach { sort ->
                    FilterChip(selected = sortMode == sort, onClick = { onSortChange(sort) }, label = { Text(sort) })
                }
            } else {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(100.dp)) {
                    Text(
                        "Kaynak sırası sabit",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }
        }
        Text(
            when {
                hasDistanceData && supportsForegroundMapLocation -> "Mesafeler, izin verdiğin cihaz konumuna göre hesaplanıyor."
                hasDistanceData -> "Mesafesi bilinen istasyonlar yakınlık sırasına göre gösteriliyor."
                supportsForegroundMapLocation -> "Yakınlık ve mesafe filtresi için haritada Konumumu eylemini kullan."
                else -> "Bu platformda cihaz konumu ve mesafe filtresi henüz desteklenmiyor."
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null, 5.0, 15.0, 30.0).forEach { radius ->
                FilterChip(
                    selected = selectedRadiusKm == radius,
                    enabled = radius == null || hasDistanceData,
                    onClick = { onRadiusChange(radius) },
                    label = { Text(radius?.let { "${it.toInt()} km" } ?: "Her mesafe") },
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val connectorOptions = listOf(null, "CCS2", "Type 2", "CHAdeMO", "GB/T")
            connectorOptions.forEach { connector ->
                FilterChip(
                    selected = selectedConnector == connector,
                    onClick = { onConnectorChange(connector) },
                    label = { Text(connector ?: "Tüm soketler") },
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("${stations.size} nokta", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (isDemoCatalog) "Demo katalog" else "EPDK · statik", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        if (catalogLoading) {
            Column(Modifier.fillMaxWidth().weight(1f).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("İstasyon kataloğu yükleniyor…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else if (catalogLoadFailed) {
            Column(Modifier.fillMaxWidth().weight(1f).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("İstasyon kataloğu açılamadı", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Paket içindeki istasyon verisi okunamadı.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onRetryCatalog) { Text("Yeniden dene") }
            }
        } else if (stations.isEmpty()) {
            EmptyStationsState(query = query, onClear = {
                onQueryChange("")
                onFilterChange("Tümü")
                onConnectorChange(null)
                onRadiusChange(null)
                onRegionChange(null, null)
            })
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp),
            ) {
                items(stations, key = { it.id }) { station ->
                    StationListCard(
                        station = station,
                        isFavorite = station.id in favoriteIds,
                        onClick = { onStationClick(station) },
                        onToggleFavorite = { onToggleFavorite(station) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RegionFilterDialog(
    cities: List<String>,
    districts: List<String>,
    selectedCity: String?,
    selectedDistrict: String?,
    onDismiss: () -> Unit,
    onApply: (city: String?, district: String?) -> Unit,
) {
    var draftCity by remember { mutableStateOf(selectedCity) }
    var draftDistrict by remember { mutableStateOf(selectedDistrict) }
    var query by remember { mutableStateOf("") }
    val cityResults = cities.filter { it.contains(query, ignoreCase = true) }.take(7)
    val districtResults = districts.filter { it.contains(query, ignoreCase = true) }.take(7)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Şehir ve ilçe") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    "İl seçimi kaynak adresindeki bilinen bilgileri kullanır. İlçe bilgisi yoksa uydurulmaz.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                VoltaviaTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = if (draftCity == null) "İl ara" else "İlçe ara",
                )
                if (draftCity == null) {
                    if (cities.isEmpty()) {
                        Text("Bu kaynakta bilinen il yok. İstasyon adresinde arama yapabilirsin.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    cityResults.forEach { city ->
                        TextButton(
                            onClick = { draftCity = city; draftDistrict = null; query = "" },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Text(city, modifier = Modifier.weight(1f))
                            if (draftCity == city) Text("Seçili")
                        }
                    }
                } else {
                    TextButton(
                        onClick = { draftCity = null; draftDistrict = null; query = "" },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text("İl: $draftCity · değiştir") }
                    Text("İlçe (isteğe bağlı)", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleSmall)
                    TextButton(
                        onClick = { draftDistrict = null },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text("Tüm ilçeler", modifier = Modifier.weight(1f))
                        if (draftDistrict == null) Text("Seçili")
                    }
                    if (districts.isEmpty()) {
                        Text("Bu EPDK kaynağı ilçe alanı sağlamıyor; il filtresi kullanılabilir.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    districtResults.forEach { district ->
                        TextButton(
                            onClick = { draftDistrict = district },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Text(district, modifier = Modifier.weight(1f))
                            if (draftDistrict == district) Text("Seçili")
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onApply(draftCity, draftDistrict) }) { Text("Uygula") } },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text("Vazgeç") }
                TextButton(onClick = { onApply(null, null) }) { Text("Bölgeyi temizle") }
            }
        },
    )
}

@Composable
private fun StationListCard(
    station: ChargingStation,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val availabilityLabel = when (station.availability) {
        AvailabilityStatus.Available -> "uygun"
        AvailabilityStatus.Busy -> "dolu"
        AvailabilityStatus.Offline -> "hizmet dışı"
        AvailabilityStatus.Unknown -> "durum bilinmiyor"
    }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .45f)),
        modifier = Modifier.fillMaxWidth().semantics {
            val powerLabel = station.powerKw?.let { "${it.toInt()} kilovat" } ?: "güç bilgisi yok"
            val connectorLabel = station.connectors.takeIf { it.isNotEmpty() }?.joinToString() ?: "soket bilgisi yok"
            contentDescription = "${station.name}, $powerLabel, $connectorLabel, $availabilityLabel"
        },
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = .14f),
                    shape = RoundedCornerShape(13.dp),
                ) { VoltaviaIcon(VoltaviaIconKind.Bolt, MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), size = 20.dp) }
                Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
                    Text(station.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(station.operatorName, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                TextButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.semantics { contentDescription = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle" },
                ) {
                    VoltaviaIcon(
                        if (isFavorite) VoltaviaIconKind.FavoriteSelected else VoltaviaIconKind.Favorite,
                        MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(station.address, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                StationTag(station.powerKw?.let { "${it.toInt()} kW" } ?: "Güç bilinmiyor")
                station.connectors.take(2).forEach { StationTag(it) }
                StatusTag(station.availability)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        station.pricePerKwh?.let { "₺${it} / kWh" } ?: "Tarife bilgisi yok",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                    Text("${station.sourceLabel} · ${station.updatedAtLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text("Detaylar  ›", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
internal fun StationTag(label: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(9.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
    }
}

@Composable
internal fun StatusTag(status: AvailabilityStatus) {
    val (label, tint) = when (status) {
        AvailabilityStatus.Available -> "Uygun" to MaterialTheme.colorScheme.primary
        AvailabilityStatus.Busy -> "Dolu" to MaterialTheme.colorScheme.tertiary
        AvailabilityStatus.Offline -> "Hizmet dışı" to MaterialTheme.colorScheme.error
        AvailabilityStatus.Unknown -> "Durum bilinmiyor" to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(color = tint.copy(alpha = .12f), shape = CircleShape) {
        Text(label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
    }
}

@Composable
private fun EmptyStationsState(query: String, onClear: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Aramana uygun nokta yok", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        Text(
            if (query.isBlank()) "Filtreleri değiştirip yeniden dene." else "Başka bir şehir, operatör veya istasyon adı dene.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
        )
        TextButton(onClick = onClear) { Text("Aramayı ve filtreleri temizle") }
    }
}
