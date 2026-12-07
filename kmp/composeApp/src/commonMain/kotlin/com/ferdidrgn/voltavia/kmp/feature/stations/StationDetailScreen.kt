package com.ferdidrgn.voltavia.kmp.feature.stations

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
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
    onOpenOperator: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)
    val directionsUrl = googleMapsDirectionsUrl(station.latitude, station.longitude)
    Column(
        modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .testTag("station-detail-scroll")
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) {
                VoltaviaIcon(VoltaviaIconKind.Back, MaterialTheme.colorScheme.primary, contentDescription = "Geri")
                Text("İstasyonlara dön")
            }
            TextButton(onClick = onToggleFavorite) {
                VoltaviaIcon(
                    if (isFavorite) VoltaviaIconKind.FavoriteSelected else VoltaviaIconKind.Favorite,
                    if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDescription = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
                )
                Text(if (isFavorite) "Kaydedildi" else "Kaydet", color = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(8.dp))
        if (isKnownOperatorName(station.operatorName)) {
            TextButton(onClick = onViewOperator, modifier = Modifier.heightIn(min = 40.dp)) {
                Text(station.operatorName, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                VoltaviaIcon(VoltaviaIconKind.ChevronRight, MaterialTheme.colorScheme.primary, size = 18.dp)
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
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(6.dp))
        Text(station.address, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onOpenDirections,
            enabled = directionsUrl != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            VoltaviaIcon(VoltaviaIconKind.Route, MaterialTheme.colorScheme.primary, size = 18.dp)
            Spacer(Modifier.width(8.dp))
            Text("Yol tarifi al")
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
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StationTag(station.distanceKm?.let { "${(it * 10).toInt() / 10.0} km" } ?: "Mesafe bilinmiyor")
            StationTag(station.powerKw?.let { "${it.toInt()} kW" } ?: "Güç bilgisi yok", accent = MaterialTheme.colorScheme.primary)
            StatusTag(station.availability)
        }
        Spacer(Modifier.height(18.dp))
        DetailPanel(title = "Konnektörler") {
            if (station.connectors.isEmpty()) {
                Text("Konnektör bilgisi henüz yok.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            } else {
                station.connectors.forEach { connector ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(connector, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                        Text("Uyumluluğu araç profilinde kontrol et", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        DetailPanel(title = "Tarife ve veri") {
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
            OutlinedButton(onClick = { onOpenOperator(station.operatorAppUri) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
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
private fun DetailPanel(title: String, content: @Composable ColumnScope.() -> Unit) {
    VoltaviaCard(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}
