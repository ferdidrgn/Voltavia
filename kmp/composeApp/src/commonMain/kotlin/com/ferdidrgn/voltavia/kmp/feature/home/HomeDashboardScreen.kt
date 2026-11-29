package com.ferdidrgn.voltavia.kmp.feature.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile
import com.ferdidrgn.voltavia.kmp.core.domain.vehicle.estimateUsableRangeKm

/** Dashboard summarizes the local vehicle, saved places and actual catalog state. */
@Composable
fun HomeDashboardScreen(
    vehicle: VehicleProfile,
    favoriteStations: List<ChargingStation>,
    favoriteCount: Int,
    catalogCount: Int,
    catalogSourceLabel: String,
    nearbyStationCount: Int,
    nearbyLoading: Boolean,
    nearbySearchCompleted: Boolean,
    nearbyFailure: String?,
    connectorMatchCount: Int,
    isDemoCatalog: Boolean,
    catalogNotice: String?,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    onRetryCatalog: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenStations: () -> Unit,
    onOpenStationSearch: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenFavoriteStation: (ChargingStation) -> Unit,
    onOpenRoute: () -> Unit,
    onOpenVehicle: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val largeTextLayout = LocalDensity.current.fontScale >= 1.5f
    Column(
        modifier = modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("VOLTAVIA", color = colors.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(5.dp))
                Text("Merhaba, sürüşe hazırsın", color = colors.onSurface, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                Text("Aracın ve şarj noktaların tek yerde.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            Surface(onClick = onOpenVehicle, shape = CircleShape, color = colors.surfaceVariant,
                border = BorderStroke(1.dp, colors.outline.copy(alpha = .4f)), modifier = Modifier.size(48.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    VoltaviaIcon(VoltaviaIconKind.Car, colors.onSurface, contentDescription = "Araç profilini aç")
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        // A search entry point avoids sending the user into the map as the landing screen.
        Surface(onClick = onOpenStationSearch, shape = RoundedCornerShape(18.dp), color = colors.surface,
            border = BorderStroke(1.dp, colors.outline.copy(alpha = .38f)), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.heightIn(min = 58.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                VoltaviaIcon(VoltaviaIconKind.Search, colors.primary, size = 21.dp, contentDescription = "")
                Spacer(Modifier.size(12.dp))
                Text("İstasyon, şehir veya operatör ara", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onSurfaceVariant, size = 20.dp)
            }
        }

        Spacer(Modifier.height(16.dp))
        Surface(onClick = onOpenVehicle, shape = RoundedCornerShape(22.dp), color = colors.surfaceVariant,
            border = BorderStroke(1.dp, colors.outline.copy(alpha = .4f)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ARACIM", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(vehicle.name, color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2)
                    }
                    VoltaviaIcon(VoltaviaIconKind.Car, colors.primary, size = 28.dp, contentDescription = "Araç bilgileri")
                }
                Spacer(Modifier.height(16.dp))
                if (largeTextLayout) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("%${vehicle.currentBatteryPercent}", color = colors.primary, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold)
                        Text("Mevcut batarya", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text("Tahmini ${estimateUsableRangeKm(vehicle)} km menzil", color = colors.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("%${vehicle.currentBatteryPercent}", color = colors.primary, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.size(10.dp))
                        Column(Modifier.padding(bottom = 3.dp)) {
                            Text("mevcut batarya", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Text("Tahmini ${estimateUsableRangeKm(vehicle)} km menzil", color = colors.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (largeTextLayout) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryPill("Soket", vehicle.connector, Modifier.fillMaxWidth())
                        SummaryPill("Katalogda soket uyumu", if (catalogLoading || catalogLoadFailed) "—" else "$connectorMatchCount kayıt", Modifier.fillMaxWidth())
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryPill("Soket", vehicle.connector, Modifier.weight(1f))
                        SummaryPill("Katalogda soket uyumu", if (catalogLoading || catalogLoadFailed) "—" else "$connectorMatchCount kayıt", Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Menzil, araç profilindeki tüketim ve rezervden hesaplanan tahmindir.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(18.dp))
        val catalogIsOnline = catalogSourceLabel.contains("çevrimiçi", ignoreCase = true)
        if (largeTextLayout) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryCard(
                    when {
                        isDemoCatalog -> "Örnek katalog"
                        catalogIsOnline -> "Çevrimiçi katalog"
                        else -> "Statik katalog"
                    },
                    when { catalogLoading -> "…"; catalogLoadFailed -> "—"; else -> "$catalogCount" },
                    when {
                        catalogLoading -> "yükleniyor"
                        catalogLoadFailed -> "yüklenemedi"
                        isDemoCatalog -> "örnek istasyon · canlı değil"
                        catalogIsOnline -> "istasyon kaydı · uygunluk/tarife canlı değil"
                        else -> "istasyon kaydı · EPDK paket verisi"
                    },
                    Modifier.fillMaxWidth(), onClick = onOpenStations,
                )
                SummaryCard("Kaydedilenler", "$favoriteCount", "favori istasyon", Modifier.fillMaxWidth(),
                    onClick = if (favoriteCount == 0) onOpenStations else onOpenFavorites)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryCard(
                    when {
                        isDemoCatalog -> "Örnek katalog"
                        catalogIsOnline -> "Çevrimiçi katalog"
                        else -> "Statik katalog"
                    },
                    when { catalogLoading -> "…"; catalogLoadFailed -> "—"; else -> "$catalogCount" },
                    when {
                        catalogLoading -> "yükleniyor"
                        catalogLoadFailed -> "yüklenemedi"
                        isDemoCatalog -> "örnek istasyon · canlı değil"
                        catalogIsOnline -> "istasyon kaydı · uygunluk/tarife canlı değil"
                        else -> "istasyon kaydı · EPDK paket verisi"
                    },
                    Modifier.weight(1f), onClick = onOpenStations,
                )
                SummaryCard("Kaydedilenler", "$favoriteCount", "favori istasyon", Modifier.weight(1f),
                    onClick = if (favoriteCount == 0) onOpenStations else onOpenFavorites)
            }
        }
        Spacer(Modifier.height(8.dp))
        Surface(
            onClick = onOpenMap,
            color = colors.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f)),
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

        Spacer(Modifier.height(16.dp))
        Text("Hızlı işlemler", color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(11.dp))
        if (largeTextLayout) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onOpenMap, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(16.dp)) {
                    VoltaviaIcon(VoltaviaIconKind.MapPin, colors.onPrimary, size = 18.dp); Spacer(Modifier.size(7.dp)); Text("Haritayı aç")
                }
                OutlinedButton(onClick = onOpenRoute, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(16.dp)) {
                    VoltaviaIcon(VoltaviaIconKind.Route, colors.primary, size = 18.dp); Spacer(Modifier.size(7.dp)); Text("Yol planla")
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onOpenMap, modifier = Modifier.weight(1f).heightIn(min = 52.dp), shape = RoundedCornerShape(16.dp)) {
                    VoltaviaIcon(VoltaviaIconKind.MapPin, colors.onPrimary, size = 18.dp); Spacer(Modifier.size(7.dp)); Text("Haritayı aç")
                }
                OutlinedButton(onClick = onOpenRoute, modifier = Modifier.weight(1f).heightIn(min = 52.dp), shape = RoundedCornerShape(16.dp)) {
                    VoltaviaIcon(VoltaviaIconKind.Route, colors.primary, size = 18.dp); Spacer(Modifier.size(7.dp)); Text("Yol planla")
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text("Rota sonuçları tahminidir; canlı trafik ve araç telemetrisi bağlı değildir.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)

        Spacer(Modifier.height(16.dp))
        Surface(color = if (isDemoCatalog) colors.tertiaryContainer else colors.surface,
            shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f)), modifier = Modifier.fillMaxWidth()) {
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
            }
        }

        Spacer(Modifier.height(23.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Favori istasyonların", color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            TextButtonLabel(
                if (favoriteCount == 0) "Keşfet" else "Tümünü gör",
                if (favoriteCount == 0) onOpenStations else onOpenFavorites,
            )
        }
        Spacer(Modifier.height(8.dp))
        if (favoriteStations.isEmpty()) {
            Surface(onClick = if (catalogLoadFailed) onRetryCatalog else onOpenStations, shape = RoundedCornerShape(16.dp), color = colors.surface,
                border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f)), modifier = Modifier.fillMaxWidth()) {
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
        } else favoriteStations.take(3).forEach { station ->
            Spacer(Modifier.height(8.dp))
            Surface(onClick = { onOpenFavoriteStation(station) }, shape = RoundedCornerShape(15.dp), color = colors.surface,
                border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f)), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(station.name, color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2)
                        Text(station.operatorName, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                    VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.primary, size = 20.dp)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Surface(onClick = onOpenHistory, color = colors.surface, shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.outline.copy(alpha = .32f)), modifier = Modifier.fillMaxWidth()) {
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
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SummaryPill(title: String, value: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier, color = colors.surface.copy(alpha = .72f), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(title, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            Text(value, color = colors.onSurface, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, caption: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onClick ?: {}, enabled = onClick != null, modifier = modifier, color = colors.surface,
        shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f))) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            Spacer(Modifier.height(5.dp))
            Text(value, color = colors.onSurface, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(caption, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TextButtonLabel(label: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text(label, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}
