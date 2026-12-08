package com.ferdidrgn.voltavia.kmp.feature.stations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.DataConfidence
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.domain.route.googleMapsDirectionsUrl
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformBackHandler
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaCard
import com.ferdidrgn.voltavia.kmp.core.domain.operator.isKnownOperatorName

@Composable
fun StationDetailScreen(
    station: ChargingStation,
    isDemoCatalog: Boolean,
    catalogNotice: String?,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onViewOperator: () -> Unit,
    onOpenDirections: () -> Unit,
    onPlanRouteToStation: () -> Unit = {},
    onOpenOperator: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)
    val directionsUrl = googleMapsDirectionsUrl(station.latitude, station.longitude)
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .testTag("station-detail-scroll")
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compactHeader = maxWidth < 240.dp || LocalDensity.current.fontScale >= 1.3f
            if (compactHeader) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Surface(
                        onClick = onBack, shape = RoundedCornerShape(16.dp), color = colors.surfaceVariant,
                        border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f)),
                        modifier = Modifier.size(48.dp).testTag("station-detail-back"),
                    ) {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                            VoltaviaIcon(VoltaviaIconKind.Back, colors.onSurface, contentDescription = "Geri")
                        }
                    }
                    Surface(
                        onClick = onToggleFavorite,
                        shape = RoundedCornerShape(16.dp),
                        color = if (isFavorite) colors.tertiaryContainer else colors.surface,
                        border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f)),
                        modifier = Modifier.size(48.dp).testTag("station-detail-favorite"),
                    ) {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                            VoltaviaIcon(
                                if (isFavorite) VoltaviaIconKind.FavoriteSelected else VoltaviaIconKind.Favorite,
                                if (isFavorite) colors.tertiary else colors.onSurfaceVariant,
                                contentDescription = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
                            )
                        }
                    }
                }
            } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Surface(onClick = onBack, shape = RoundedCornerShape(16.dp), color = colors.surfaceVariant,
                border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f)), modifier = Modifier.heightIn(min = 48.dp)) {
                Row(Modifier.padding(horizontal = 13.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    VoltaviaIcon(VoltaviaIconKind.Back, colors.onSurface, contentDescription = "Geri")
                    Spacer(Modifier.width(7.dp)); Text("Geri", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                }
            }
            Surface(onClick = onToggleFavorite, shape = RoundedCornerShape(16.dp), color = if (isFavorite) colors.tertiaryContainer else colors.surface,
                border = BorderStroke(1.dp, colors.outline.copy(alpha = .35f)), modifier = Modifier.heightIn(min = 48.dp)) {
                Row(Modifier.padding(horizontal = 13.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                VoltaviaIcon(
                    if (isFavorite) VoltaviaIconKind.FavoriteSelected else VoltaviaIconKind.Favorite,
                    if (isFavorite) colors.tertiary else colors.onSurfaceVariant,
                    contentDescription = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
                )
                    Spacer(Modifier.width(7.dp))
                    Text(if (isFavorite) "Kaydedildi" else "Kaydet", color = if (isFavorite) colors.tertiary else colors.onSurface, fontWeight = FontWeight.SemiBold)
                }
            }
            }
        }
        Spacer(Modifier.height(18.dp))
        if (isKnownOperatorName(station.operatorName)) {
            Surface(onClick = onViewOperator, shape = RoundedCornerShape(100.dp), color = colors.secondaryContainer,
                modifier = Modifier.heightIn(min = 40.dp)) {
                Row(Modifier.padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    VoltaviaIcon(VoltaviaIconKind.Bolt, colors.onSecondaryContainer, size = 16.dp)
                    Spacer(Modifier.width(7.dp)); Text(station.operatorName, color = colors.onSecondaryContainer, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(5.dp)); VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onSecondaryContainer, size = 16.dp)
                }
            }
        } else {
            Text(
                "İşletmeci bilgisi yok",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.heightIn(min = 40.dp).padding(vertical = 9.dp).testTag("station-detail-operator-unavailable"),
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            station.name,
            color = colors.onSurface,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(6.dp))
        Text(station.address, color = colors.onSurfaceVariant, fontSize = 15.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(20.dp))

        // Offset lime spine and oversized power figure create an editorial spec panel without inventing station imagery.
        Box(Modifier.fillMaxWidth()) {
            Surface(shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomEnd = 26.dp, bottomStart = 8.dp),
                color = colors.surfaceVariant, border = BorderStroke(1.dp, colors.outline.copy(alpha = .28f)),
                modifier = Modifier.fillMaxWidth().padding(start = 8.dp).shadow(5.dp, RoundedCornerShape(26.dp))) {
                Column(Modifier.padding(start = 21.dp, end = 17.dp, top = 18.dp, bottom = 17.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Text("ŞARJ GÜCÜ", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Text(station.powerKw?.let { "${it.toInt()}" } ?: "—", color = colors.onSurface,
                                style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
                        }
                        Text("kW", color = colors.primary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 10.dp))
                    }
                    if (LocalDensity.current.fontScale >= 1.3f || LocalConfiguration.current.screenWidthDp <= 360) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            StationTag(station.powerKw?.let { "${it.toInt()} kW çıkış" } ?: "Güç bilinmiyor", accent = colors.primary)
                            StatusTag(station.availability)
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StationTag(station.powerKw?.let { "${it.toInt()} kW çıkış" } ?: "Güç bilinmiyor", accent = colors.primary)
                            StatusTag(station.availability)
                        }
                    }
                }
            }
            Box(Modifier.width(5.dp).height(76.dp).background(colors.primary, RoundedCornerShape(8.dp)))
        }
        Spacer(Modifier.height(14.dp))
        DetailPanel(title = "Konnektör uyumu", accent = true) {
            if (station.connectors.isEmpty()) {
                Text("Konnektör bilgisi henüz yok.", color = colors.onSurfaceVariant, fontSize = 14.sp)
            } else station.connectors.forEach { connector ->
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(12.dp), color = colors.primaryContainer, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                            VoltaviaIcon(VoltaviaIconKind.Bolt, colors.onPrimaryContainer, size = 21.dp, contentDescription = "Konnektör")
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(connector, color = colors.onSurface, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Aracınla uyumunu araç profilinde kontrol et", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StationTag(station.distanceKm?.let { "${(it * 10).toInt() / 10.0} km" } ?: "Mesafe bilinmiyor")
            StationTag(station.connectors.size.let { if (it > 0) "$it soket türü" else "Soket bilgisi yok" }, accent = colors.secondary)
        }
        Spacer(Modifier.height(18.dp))
        Button(onClick = onOpenDirections, enabled = directionsUrl != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).shadow(7.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(topStart = 10.dp, topEnd = 22.dp, bottomEnd = 10.dp, bottomStart = 22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)) {
            VoltaviaIcon(VoltaviaIconKind.Route, colors.onPrimary, size = 20.dp)
            Spacer(Modifier.width(10.dp)); Text("Yol tarifi al", fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f)); VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onPrimary, size = 19.dp)
        }
        Spacer(Modifier.height(9.dp))
        OutlinedButton(
            onClick = onPlanRouteToStation,
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 10.dp, bottomEnd = 20.dp, bottomStart = 10.dp),
        ) {
            VoltaviaIcon(VoltaviaIconKind.Bolt, colors.primary, size = 19.dp)
            Spacer(Modifier.width(9.dp))
            Text("Bu istasyona rota planla", fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.primary, size = 19.dp)
        }
        if (directionsUrl == null) {
            Text(
                "Bu istasyon için yol tarifi sağlayacak koordinat yok.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (isDemoCatalog) {
            Spacer(Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Demo noktası · konum, güç ve soket değerleri temsilidir. Canlı uygunluk ve tarife bilgisi yok.",
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                )
            }
        }
        if (!isDemoCatalog && catalogNotice != null) {
            Spacer(Modifier.height(12.dp))
            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    catalogNotice,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Spacer(Modifier.height(12.dp))
        DetailPanel(title = "Tarife ve veri kaynağı") {
            Text(
                station.pricePerKwh?.let { "₺${it} / kWh" } ?: "Tarife bilgisi bulunmuyor",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text("Kaynak: ${station.sourceLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text("Son güncelleme: ${station.updatedAtLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            station.availabilityFact?.let { fact ->
                Spacer(Modifier.height(5.dp))
                Text("Uygunluk kaynağı: ${fact.source} · ${confidenceLabel(fact.confidence)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            station.priceFact?.let { fact ->
                Spacer(Modifier.height(5.dp))
                Text("Tarife kaynağı: ${fact.source} · ${confidenceLabel(fact.confidence)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            val stateDescription = when (station.availability) {
                AvailabilityStatus.Available -> "Uygun bilgisi kaynağın bildirdiği durumu yansıtır; istasyona varmadan önce operatörden doğrula."
                AvailabilityStatus.Busy -> "Dolu durumu son alınan bilgidir; güncellik zamanını kontrol et."
                AvailabilityStatus.Offline -> "Bu nokta şu an hizmet dışı olarak işaretli."
                AvailabilityStatus.Unknown -> "Canlı uygunluk verisi alınamadı. Durum bilinmiyor."
            }
            Text(stateDescription, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
        if (station.operatorAppUri != null) {
            OutlinedButton(onClick = { onOpenOperator(station.operatorAppUri) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(16.dp)) {
                Text("Operatör uygulamasında aç")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Şarj ve ödeme işlemleri operatör uygulamasında tamamlanır.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Bu demo noktada operatör bağlantısı yok. Şarj başlatma kullanılamıyor.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                )
            }
        }
    }
}

private fun confidenceLabel(confidence: DataConfidence): String = when (confidence) {
    DataConfidence.Verified -> "doğrulanmış"
    DataConfidence.RegulatorPublished -> "EPDK statik kaydı"
    DataConfidence.OperatorReported -> "operatör bildirimi"
    DataConfidence.CommunityReported -> "topluluk bildirimi"
    DataConfidence.Unverified -> "doğrulanmamış"
}

@Composable
private fun DetailPanel(title: String, accent: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    VoltaviaCard(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                if (accent) Box(Modifier.width(4.dp).height(22.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp)))
                if (accent) Spacer(Modifier.width(9.dp))
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.semantics { heading() })
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}
