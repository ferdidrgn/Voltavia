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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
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
import com.ferdidrgn.voltavia.kmp.core.data.StationFilterProfile
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaCard
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTextField
import com.ferdidrgn.voltavia.kmp.core.designsystem.CatalogRetryAction
import com.ferdidrgn.voltavia.kmp.core.domain.operator.isKnownOperatorName
import com.ferdidrgn.voltavia.kmp.core.domain.operator.summarizeOperators

private val stationFilters = listOf("Tümü", "Hızlı şarj", "Güç ≥ 100 kW", "Güç ≥ 150 kW", "Araç uyumlu", "Uygun", "Favoriler")

private fun profileSummary(profile: StationFilterProfile): String = buildList {
    if (profile.query.isNotBlank()) add("“${profile.query}”")
    if (profile.filter != "Tümü") add(profile.filter)
    profile.operatorName?.let(::add)
    profile.connector?.let(::add)
    profile.city?.let { city -> add(profile.district?.let { "$city · $it" } ?: city) }
    profile.radiusKm?.let { add("${it.toInt()} km") }
}.ifEmpty { listOf("Filtresiz arama") }.joinToString(" · ")

@Composable
fun StationsScreen(
    stations: List<ChargingStation>,
    regionStations: List<ChargingStation>,
    nearbyLoading: Boolean,
    nearbyNotice: NearbyCommunityNotice?,
    nearbyStationCount: Int,
    query: String,
    selectedFilter: String,
    selectedOperator: String?,
    vehicleConnector: String,
    vehicleProfileConfigured: Boolean,
    onOpenVehicle: () -> Unit,
    selectedConnector: String?,
    selectedRadiusKm: Double?,
    selectedCity: String?,
    selectedDistrict: String?,
    hasDistanceData: Boolean,
    supportsForegroundMapLocation: Boolean,
    sortMode: String,
    isDemoCatalog: Boolean,
    catalogNotice: String?,
    catalogRefreshWarning: String? = null,
    catalogRefreshRetryAfterEpochMillis: Long? = null,
    availabilityFilterEnabled: Boolean,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    focusSearchOnEnter: Boolean,
    onSearchFocusHandled: () -> Unit,
    onRetryCatalog: () -> Unit,
    favoriteIds: Set<String>,
    favoriteCount: Int,
    favoriteSnapshotsNeedRecovery: Boolean = false,
    onOpenMap: () -> Unit,
    filterProfiles: List<StationFilterProfile>,
    filterProfilesNeedRecovery: Boolean = false,
    savedProfilesRequestKey: Int? = null,
    onSavedProfilesRequestConsumed: () -> Unit = {},
    onApplyFilterProfile: (StationFilterProfile) -> Unit,
    onSaveFilterProfile: (name: String, replaceName: String?) -> Unit,
    onDeleteFilterProfile: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onOperatorChange: (String?) -> Unit,
    onConnectorChange: (String?) -> Unit,
    onRadiusChange: (Double?) -> Unit,
    onRegionChange: (city: String?, district: String?) -> Unit,
    onSortChange: (String) -> Unit,
    onStationClick: (ChargingStation) -> Unit,
    onOpenOperator: (String) -> Unit,
    onToggleFavorite: (ChargingStation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val windowWidthDp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val stackTextActions = LocalDensity.current.fontScale >= 1.3f || windowWidthDp <= 360.dp
    val hasPowerData = remember(regionStations) { regionStations.any { it.powerKw != null } }
    val connectorOptions = remember(regionStations) {
        regionStations.flatMap { it.connectors }
            .map(String::trim)
            .filter(String::isNotEmpty)
            .distinct()
            .sortedBy(String::lowercase)
    }
    val connectorFilterOptions: List<String?> = buildList {
        add(null)
        connectorOptions.forEach(::add)
        selectedConnector?.takeIf { it !in connectorOptions }?.let(::add)
    }
    val operatorOptions = remember(regionStations) {
        summarizeOperators(regionStations, limit = regionStations.size).map { it.name }
    }
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var showRegionDialog by remember { mutableStateOf(false) }
    var showProfilesDialog by remember { mutableStateOf(false) }
    var profileName by remember { mutableStateOf("") }
    var editingProfileName by remember { mutableStateOf<String?>(null) }
    var showProfileNameDialog by remember { mutableStateOf(false) }
    LaunchedEffect(savedProfilesRequestKey) {
        if (savedProfilesRequestKey != null) {
            if (!filterProfilesNeedRecovery) showProfilesDialog = true
            onSavedProfilesRequestConsumed()
        }
    }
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
    if (showProfileNameDialog) {
        AlertDialog(
            onDismissRequest = { showProfileNameDialog = false; editingProfileName = null },
            title = { Text(if (editingProfileName == null) "Filtreleri kaydet" else "Profili yeniden adlandır") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Arama ve seçili filtreler bu cihazda saklanır; harita ve listede birlikte uygulanır.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    VoltaviaTextField(value = profileName, onValueChange = { profileName = it.take(40) }, label = "Profil adı")
                }
            },
            confirmButton = {
                TextButton(
                    enabled = profileName.trim().isNotEmpty(),
                    onClick = {
                        onSaveFilterProfile(profileName.trim(), editingProfileName)
                        showProfileNameDialog = false
                        editingProfileName = null
                    },
                ) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showProfileNameDialog = false; editingProfileName = null }) { Text("Vazgeç") } },
        )
    }
    if (showProfilesDialog) {
        AlertDialog(
            onDismissRequest = { showProfilesDialog = false },
            title = { Text("Kayıtlı aramalar") },
            text = {
                if (filterProfilesNeedRecovery) Text("Kaydedilmiş arama verisi okunamadı. Üzerine yazmamak için kayıt ve silme işlemleri durduruldu.")
                else if (filterProfiles.isEmpty()) Text("Henüz kaydedilmiş arama yok.")
                else Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    filterProfiles.forEach { profile ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.fillMaxWidth().padding(10.dp)) {
                                Text(profile.name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(profileSummary(profile), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (stackTextActions) {
                                    Column(horizontalAlignment = Alignment.Start) {
                                        TextButton(onClick = { onApplyFilterProfile(profile); showProfilesDialog = false }) { Text("Uygula") }
                                        TextButton(onClick = { profileName = profile.name; editingProfileName = profile.name; showProfileNameDialog = true }) { Text("Adını değiştir") }
                                        TextButton(onClick = { onDeleteFilterProfile(profile.name) }) { Text("Sil", color = MaterialTheme.colorScheme.error) }
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { onApplyFilterProfile(profile); showProfilesDialog = false }) { Text("Uygula") }
                                        TextButton(onClick = { profileName = profile.name; editingProfileName = profile.name; showProfileNameDialog = true }) { Text("Adını değiştir") }
                                        TextButton(onClick = { onDeleteFilterProfile(profile.name) }) { Text("Sil", color = MaterialTheme.colorScheme.error) }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showProfilesDialog = false }) { Text("Kapat") } },
        )
    }
    LazyColumn(
        modifier = modifier.fillMaxSize().imePadding().windowInsetsPadding(WindowInsets.statusBars).testTag("stations-list-scroll"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item(key = "stations-filters", contentType = "stations-filters") {
        Column {
        Text("İstasyonlar", color = MaterialTheme.colorScheme.onSurface, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(4.dp))
        Text("Aracına uyan şarj noktalarını keşfet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        if (favoriteSnapshotsNeedRecovery && selectedFilter == "Favoriler") {
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Bazı favori ayrıntıları okunamadı", color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.SemiBold)
                    Text("Favori kimliklerin korunuyor. Kaydedilmiş harita kopyası bozuk olduğu için veriyi değiştirmedim; haritayı açıp konumunu seçerek tekrar ara.", color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 12.sp)
                    TextButton(onClick = onOpenMap) { Text("Haritayı aç") }
                }
            }
        }
        if (stackTextActions) {
            Column(horizontalAlignment = Alignment.Start) {
                TextButton(enabled = !filterProfilesNeedRecovery, onClick = { profileName = ""; editingProfileName = null; showProfileNameDialog = true }) { Text("＋ Bu aramayı kaydet") }
                if (filterProfiles.isNotEmpty() || filterProfilesNeedRecovery) {
                    TextButton(onClick = { showProfilesDialog = true }) {
                        Text(if (filterProfilesNeedRecovery) "Kayıtlı arama verisi" else "Kayıtlı aramalar · ${filterProfiles.size}")
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(enabled = !filterProfilesNeedRecovery, onClick = { profileName = ""; editingProfileName = null; showProfileNameDialog = true }) { Text("＋ Bu aramayı kaydet") }
                if (filterProfiles.isNotEmpty() || filterProfilesNeedRecovery) {
                    TextButton(onClick = { showProfilesDialog = true }) {
                        Text(if (filterProfilesNeedRecovery) "Kayıtlı arama verisi" else "Kayıtlı aramalar · ${filterProfiles.size}")
                    }
                }
            }
        }
        if (filterProfilesNeedRecovery) {
            Spacer(Modifier.height(8.dp))
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(14.dp)) {
                Text("Kayıtlı aramalar okunamıyor. Veri kaybını önlemek için düzenleme ve silme kapatıldı.",
                    color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp))
            }
        }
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
                Row(
                    Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        catalogNotice ?: "Örnek katalog · canlı istasyon ve uygunluk verisi bağlı değil",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                    if (!isDemoCatalog && !catalogRefreshWarning.isNullOrBlank()) {
                        CatalogRetryAction(catalogRefreshRetryAfterEpochMillis, onRetryCatalog)
                    }
                }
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
        Row(Modifier.horizontalScroll(rememberScrollState()).semantics {
            contentDescription = "İstasyon filtreleri, yatay kaydırılabilir"
        }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stationFilters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onFilterChange(filter) },
                    enabled = when (filter) {
                        "Hızlı şarj", "Güç ≥ 100 kW", "Güç ≥ 150 kW" -> hasPowerData
                        "Araç uyumlu" -> vehicleProfileConfigured
                        "Uygun" -> availabilityFilterEnabled
                        else -> true
                    },
                    label = { Text(filter) },
                )
            }
        }
        if (!vehicleProfileConfigured) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Araç soketini ayarlamadan uyumluluk doğrulanamaz.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onOpenVehicle) { Text("Araç ekle") }
            }
        }
        if (!hasPowerData && !catalogLoading && !catalogLoadFailed) {
            Text(
                "Bu katalog güç değerlerini paylaşmıyor; güç filtreleri kullanılamıyor.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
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
        Row(Modifier.horizontalScroll(rememberScrollState()).semantics {
            contentDescription = "Mesafe filtreleri, yatay kaydırılabilir"
        }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
        Row(Modifier.horizontalScroll(rememberScrollState()).semantics {
            contentDescription = "Soket filtreleri, yatay kaydırılabilir"
        }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            connectorFilterOptions.forEach { connector ->
                FilterChip(
                    selected = selectedConnector == connector,
                    enabled = connector == null || connector in connectorOptions || connector == selectedConnector,
                    onClick = { onConnectorChange(if (selectedConnector == connector) null else connector) },
                    label = { Text(connector ?: "Tüm soketler") },
                )
            }
        }
        if (operatorOptions.isNotEmpty()) {
            Text("İşletmeci", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).testTag("stations-operator-filters"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedOperator == null,
                    onClick = { onOperatorChange(null) },
                    label = { Text("Tüm firmalar") },
                    modifier = Modifier.testTag("stations-operator-all"),
                )
                operatorOptions.forEachIndexed { index, operator ->
                    FilterChip(
                        selected = selectedOperator.equals(operator, ignoreCase = true),
                        onClick = { onOperatorChange(if (selectedOperator.equals(operator, ignoreCase = true)) null else operator) },
                        label = { Text(operator, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("stations-operator-$index"),
                    )
                }
            }
        }
        if (connectorOptions.isEmpty()) {
            Text(
                "Bu katalogda soket türü bilgisi yok; soket filtresi kullanılamıyor.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("${stations.size} nokta", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (isDemoCatalog) "Demo katalog" else "EPDK · statik", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
      }
      }
        if (catalogLoading) {
            item(key = "stations-loading", contentType = "stations-state") { Column(Modifier.fillMaxWidth().padding(vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("İstasyon kataloğu yükleniyor…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } }
        } else if (catalogLoadFailed) {
            item(key = "stations-error", contentType = "stations-state") { Column(Modifier.fillMaxWidth().padding(vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("İstasyon kataloğu açılamadı", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Paket içindeki istasyon verisi okunamadı.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onRetryCatalog) { Text("Yeniden dene") }
            } }
        } else if (stations.isEmpty()) {
            item(key = "stations-empty", contentType = "stations-state") { EmptyStationsState(
                query = query,
                isFavorites = selectedFilter == "Favoriler",
                favoriteCount = favoriteCount,
                hasActiveFilters = query.isNotBlank() || selectedOperator != null || selectedConnector != null ||
                    selectedRadiusKm != null || selectedCity != null || selectedDistrict != null,
                onOpenMap = onOpenMap,
                onClear = {
                onQueryChange("")
                if (selectedFilter != "Favoriler") onFilterChange("Tümü")
                onConnectorChange(null)
                onOperatorChange(null)
                onRadiusChange(null)
                onRegionChange(null, null)
            }) }
        } else {
                items(stations, key = { it.id }, contentType = { "station-row" }) { station ->
                    StationListCard(
                        station = station,
                        isFavorite = station.id in favoriteIds,
                        onClick = { onStationClick(station) },
                        onOpenOperator = { onOpenOperator(station.operatorName) },
                        onToggleFavorite = { onToggleFavorite(station) },
                    )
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
internal fun StationListCard(
    station: ChargingStation,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onOpenOperator: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val availabilityLabel = when (station.availability) {
        AvailabilityStatus.Available -> "uygun"
        AvailabilityStatus.Busy -> "dolu"
        AvailabilityStatus.Offline -> "hizmet dışı"
        AvailabilityStatus.Unknown -> "durum bilinmiyor"
    }
    val operatorBrand = station.operatorName.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
    VoltaviaCard(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().semantics {
            val powerLabel = station.powerKw?.let { "${it.toInt()} kilovat" } ?: "güç bilgisi yok"
            val connectorLabel = station.connectors.takeIf { it.isNotEmpty() }?.joinToString() ?: "soket bilgisi yok"
            val tariffLabel = station.pricePerKwh?.let { "kilovatsaat başına ${it} lira" } ?: "tarife bilgisi yok"
            val distanceLabel = station.distanceKm?.let { "${(it * 10).toInt() / 10.0} kilometre uzaklıkta" } ?: "mesafesi bilinmiyor"
            contentDescription = listOf(
                station.name,
                "işletmeci ${station.operatorName}",
                station.address,
                powerLabel,
                connectorLabel,
                availabilityLabel,
                tariffLabel,
                distanceLabel,
                "kaynak ${station.sourceLabel}",
                "güncelleme ${station.updatedAtLabel}",
            ).joinToString(", ")
        }.testTag("station-list-card"),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = .14f),
                    shape = RoundedCornerShape(13.dp),
                ) { VoltaviaIcon(VoltaviaIconKind.Bolt, MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), size = 20.dp) }
                Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
                    Text(station.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (isKnownOperatorName(station.operatorName)) {
                        TextButton(
                            onClick = onOpenOperator,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            modifier = Modifier.semantics {
                                contentDescription = "İşletmeci: ${station.operatorName}"
                            },
                        ) {
                            Text(operatorBrand, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    } else {
                        Text(
                            "İşletmeci bilgisi yok",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            maxLines = 1,
                            modifier = Modifier.testTag("station-operator-unavailable"),
                        )
                    }
                }
                TextButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.semantics { contentDescription = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle" },
                ) {
                    VoltaviaIcon(
                        if (isFavorite) VoltaviaIconKind.FavoriteSelected else VoltaviaIconKind.Favorite,
                        if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(station.address, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                StationTag(station.powerKw?.let { "${it.toInt()} kW" } ?: "Güç bilinmiyor", accent = MaterialTheme.colorScheme.primary)
                station.connectors.take(2).forEach { StationTag(it, accent = MaterialTheme.colorScheme.secondary) }
                StatusTag(station.availability)
            }
            Spacer(Modifier.height(12.dp))
            Column {
                Text(
                    station.pricePerKwh?.let { "₺${it} / kWh" } ?: "Tarife bilgisi yok",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "${station.sourceLabel} · ${station.updatedAtLabel}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "Ayrıntıları aç  ›",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
        }
    }
}

@Composable
internal fun StationTag(label: String, accent: Color? = null) {
    val colors = MaterialTheme.colorScheme
    Surface(color = accent?.copy(alpha = .13f) ?: colors.surfaceVariant, shape = RoundedCornerShape(9.dp)) {
        Text(label, color = accent ?: colors.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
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
private fun EmptyStationsState(
    query: String,
    isFavorites: Boolean,
    favoriteCount: Int,
    hasActiveFilters: Boolean,
    onOpenMap: () -> Unit,
    onClear: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            when {
                isFavorites && favoriteCount == 0 -> "Henüz favori istasyon yok"
                isFavorites && hasActiveFilters -> "Filtrelere uyan favori yok"
                isFavorites -> "Favori kayıtların şu an listede görünmüyor"
                else -> "Aramana uygun nokta yok"
            },
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            when {
                isFavorites && favoriteCount == 0 -> "Bir istasyondaki kalp düğmesine dokunarak buraya ekleyebilirsin."
                isFavorites && hasActiveFilters -> "Arama veya filtreleri değiştir; kayıtlı favorilerin korunuyor."
                isFavorites -> "$favoriteCount favori kaydı korunuyor; istasyon bilgileri geçici olarak yüklenmemiş olabilir. Haritada yakın çevreyi yenile."
                query.isBlank() -> "Filtreleri değiştirip yeniden dene."
                else -> "Başka bir şehir, operatör veya istasyon adı dene."
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
        )
        if (hasActiveFilters || !isFavorites) {
            TextButton(onClick = onClear) { Text(if (isFavorites) "Filtreleri temizle" else "Aramayı ve filtreleri temizle") }
        } else if (favoriteCount > 0) {
            TextButton(onClick = onOpenMap) { Text("Haritayı aç") }
        }
    }
}
