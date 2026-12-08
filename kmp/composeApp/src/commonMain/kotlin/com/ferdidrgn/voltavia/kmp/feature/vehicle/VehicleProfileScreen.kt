@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ferdidrgn.voltavia.kmp.feature.vehicle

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.ferdidrgn.voltavia.kmp.core.domain.vehicle.estimateUsableRangeKm
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTextField
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaCard
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformBackHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun VehicleProfileScreen(
    initialProfile: VehicleProfile = VehicleProfile(
        name = "Togg T10X · V1 RWD Uzun Menzil",
        batteryCapacityKwh = 89,
        connector = "CCS2",
        currentBatteryPercent = 64,
        catalogId = "togg-t10x-long",
    ),
    profileConfigured: Boolean = false,
    onSave: suspend (VehicleProfile) -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)
    var name by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.name) }
    var capacity by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.batteryCapacityKwh.toFloat()) }
    var connector by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.connector) }
    var battery by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.currentBatteryPercent.toFloat()) }
    var consumption by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.consumptionWhPerKm.toFloat()) }
    var reserve by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.reservePercent.toFloat()) }
    var catalogId by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.catalogId) }
    var catalogQuery by rememberSaveable(initialProfile) {
        mutableStateOf(VehicleCatalog.find(initialProfile.catalogId)?.displayName.orEmpty())
    }
    val catalogMatches = remember(catalogQuery) {
        VehicleCatalog.entries.filter { it.displayName.contains(catalogQuery, ignoreCase = true) }.take(8)
    }
    var showCatalog by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }
    // This tracks only the current screen coroutine. Persisting it across a
    // recreation could restore `true` after the coroutine was cancelled and
    // permanently disable the retry/save action.
    var saving by remember { mutableStateOf(false) }
    var saveFailed by rememberSaveable { mutableStateOf(false) }
    var sourceOpenFailed by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .testTag("vehicle-profile-scroll")
            .padding(20.dp),
    ) {
        TextButton(onClick = onBack) {
            VoltaviaIcon(VoltaviaIconKind.Back, colors.primary, contentDescription = "Geri")
            Spacer(Modifier.width(6.dp))
            Text("Geri")
        }
        Spacer(Modifier.height(4.dp))
        Text("Araç profilim", color = colors.onSurface, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(6.dp))
        Text(
            if (profileConfigured) "Soket uyumunu ve enerji tahminlerini aracına göre düzenle."
            else "Ekrandaki araç başlangıç örneğidir. Kendi aracını seçip bilgileri kaydet.",
            color = colors.onSurfaceVariant,
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(20.dp))

        VoltaviaCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    if (profileConfigured) "Kayıtlı araç" else "Örnek araç · henüz profil kaydedilmedi",
                    color = colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.layout.Box {
                    VoltaviaTextField(
                        value = catalogQuery,
                        onValueChange = { catalogQuery = it; showCatalog = true },
                        label = "Elektrikli araç kataloğunda ara",
                        placeholder = "Marka, model veya versiyon",
                    )
                    androidx.compose.material3.DropdownMenu(
                        expanded = showCatalog && catalogQuery.isNotBlank(),
                        onDismissRequest = { showCatalog = false },
                        modifier = Modifier.fillMaxWidth(.92f),
                    ) {
                        if (catalogMatches.isEmpty()) {
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("Eşleşme bulunamadı. Marka veya modeli değiştir.") },
                                enabled = false,
                                onClick = {},
                            )
                        }
                        catalogMatches.forEach { item ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(item.displayName, fontWeight = FontWeight.SemiBold)
                                            Text("${item.batteryCapacityKwh} kWh · ${item.connector}${item.wltpRangeKm?.let { " · WLTP $it km" }.orEmpty()}", fontSize = 12.sp, color = colors.onSurfaceVariant)
                                        }
                                    },
                                    onClick = {
                                        catalogId = item.id
                                        catalogQuery = item.displayName
                                        name = item.displayName
                                        capacity = item.batteryCapacityKwh.toFloat()
                                        connector = item.connector
                                        consumption = item.baselineConsumptionWhPerKm.toFloat()
                                        saved = false
                                        showCatalog = false
                                    },
                                )
                            }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Başlangıç kataloğu: ${VehicleCatalog.entries.size} varyant. Katalog tüketimi batarya/WLTP değerlerinden türetilen yaklaşık başlangıç değeridir; araç yılını ve ruhsat/üretici verisini doğrula.",
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
                val selectedCatalogVehicle = VehicleCatalog.find(catalogId)
                if (selectedCatalogVehicle != null) {
                    val item = selectedCatalogVehicle
                    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
                    androidx.compose.material3.TextButton(onClick = {
                        sourceOpenFailed = runCatching { uriHandler.openUri(item.sourceUrl) }.isFailure
                    }) {
                        Text("Teknik kaynak: ${item.sourceLabel}")
                    }
                    if (sourceOpenFailed) {
                        Text("Bağlantı açılamadı. İnternet bağlantını veya varsayılan tarayıcını kontrol et.", color = colors.error, fontSize = 12.sp)
                    }
                } else {
                    Text(
                        "Özel araç profili · katalogla eşleştirilmedi. Girdiğin batarya ve tüketim değerlerini doğrula.",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
                Spacer(Modifier.height(8.dp))
                VoltaviaTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        catalogId = "custom"
                        catalogQuery = ""
                        showCatalog = false
                        sourceOpenFailed = false
                        saved = false
                    },
                    label = "Marka ve model",
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Batarya kapasitesi", color = colors.onSurface, modifier = Modifier.weight(1f))
                    Text("${capacity.toInt()} kWh", color = colors.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = capacity,
                    onValueChange = { capacity = it; saved = false },
                    valueRange = 20f..150f,
                    modifier = Modifier.fillMaxWidth().testTag("vehicle-capacity-slider")
                        .semantics { contentDescription = "Batarya kapasitesi" },
                )
                Spacer(Modifier.height(8.dp))
                Text("Aracın soket tipi", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CCS2", "Type 2", "CHAdeMO").forEach { item ->
                        FilterChip(
                            selected = connector == item,
                            onClick = { connector = item; saved = false },
                            label = { Text(item) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Mevcut batarya", color = colors.onSurface, modifier = Modifier.weight(1f))
                    Text("${battery.toInt()}%", color = colors.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = battery,
                    onValueChange = { battery = it; saved = false },
                    valueRange = 0f..100f,
                    modifier = Modifier.fillMaxWidth().testTag("vehicle-current-battery-slider")
                        .semantics { contentDescription = "Mevcut batarya" },
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tahmini tüketim", color = colors.onSurface, modifier = Modifier.weight(1f))
                    Text("${consumption.toInt()} Wh/km", color = colors.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = consumption,
                    onValueChange = { consumption = it; saved = false },
                    valueRange = 120f..350f,
                    modifier = Modifier.fillMaxWidth().testTag("vehicle-consumption-slider")
                        .semantics { contentDescription = "Tahmini tüketim" },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Korunacak batarya rezervi", color = colors.onSurface, modifier = Modifier.weight(1f))
                    Text("${reserve.toInt()}%", color = colors.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = reserve,
                    onValueChange = { reserve = it; saved = false },
                    valueRange = 5f..40f,
                    modifier = Modifier.fillMaxWidth().testTag("vehicle-reserve-slider")
                        .semantics { contentDescription = "Korunacak batarya rezervi" },
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        scope.launch {
                            saving = true
                            saved = false
                            saveFailed = false
                            try {
                                onSave(VehicleProfile(name.trim(), capacity.toInt(), connector, battery.toInt(), consumption.toInt(), reserve.toInt(), catalogId))
                                saved = true
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                saveFailed = true
                            } finally {
                                saving = false
                            }
                        }
                    },
                    enabled = name.isNotBlank() && !saving,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(15.dp),
                ) {
                    Text(when { saving -> "Kaydediliyor…"; saved -> "Araç profili kaydedildi"; else -> "Araç profilini kaydet" })
                }
                if (saveFailed) {
                    Spacer(Modifier.height(6.dp))
                    Text("Profil kaydedilemedi. Tekrar deneyebilirsin.", color = colors.error, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        VoltaviaCard(
            containerColor = colors.surfaceVariant,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(15.dp)) {
                Text("Rezerv korunursa tahmini menzil", color = colors.onSurfaceVariant, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text("${estimateUsableRangeKm(VehicleProfile(name, capacity.toInt(), connector, battery.toInt(), consumption.toInt(), reserve.toInt()))} km", color = colors.onSurface, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Seçili tüketim değerine dayalı yaklaşık hesap; hava, hız, eğim ve batarya sağlığı dahil değildir.", color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Surface(
            color = colors.primary.copy(alpha = .10f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.Top) {
                Text("ⓘ", color = colors.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Katalogdaki batarya ve soket değerlerini aracının yılı ve donanımıyla doğrula. Batarya, tüketim ve rezerv profil değerleridir; araçtan canlı telemetri alınmaz. Menzil hesabı tahmindir, garanti değildir.",
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}
