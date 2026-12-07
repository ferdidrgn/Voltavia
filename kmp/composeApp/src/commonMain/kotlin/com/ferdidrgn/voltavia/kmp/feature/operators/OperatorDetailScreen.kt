package com.ferdidrgn.voltavia.kmp.feature.operators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaCard
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformBackHandler

/** Operator details are derived from the station catalog; no partnership or live-service claims are inferred. */
@Composable
fun OperatorDetailScreen(
    operatorName: String,
    stations: List<ChargingStation>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onStationClick: (ChargingStation) -> Unit,
    onToggleFavorite: (ChargingStation) -> Unit,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)
    val colors = MaterialTheme.colorScheme
    val sources = stations.map { it.sourceLabel }.distinct().take(2).joinToString(" · ")
    LazyColumn(
        modifier = modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("operator-detail-scroll"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "operator-header", contentType = "operator-header") {
            Column {
                TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 6.dp)) {
                    VoltaviaIcon(VoltaviaIconKind.Back, colors.primary, contentDescription = "Geri")
                    Text("Geri dön")
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(shape = CircleShape, color = colors.primaryContainer, modifier = Modifier.size(60.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(operatorName.firstOrNull()?.uppercase() ?: "Ş", color = colors.onPrimaryContainer,
                                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(operatorName, color = colors.onSurface, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                        Text("${stations.size} istasyon kaydı", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(12.dp))
                VoltaviaCard(containerColor = colors.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Operatör özeti", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (sources.isBlank()) "Bu operatör için kaynak bilgisi bulunmuyor."
                            else "Kaynak: $sources. Kayıt sayısı katalog verisinden hesaplandı.",
                            color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(Modifier.height(5.dp))
                        Text("Canlı uygunluk, tarife ve Voltavia üzerinden şarj başlatma desteği ayrıca doğrulanmış değildir.",
                            color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("İstasyonları", color = colors.onSurface, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            }
        }
        if (stations.isEmpty()) {
            item(key = "operator-empty", contentType = "operator-state") {
                VoltaviaCard(shape = RoundedCornerShape(18.dp)) {
                    Text("Bu operatör için katalogda istasyon kaydı bulunmuyor.", color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(stations, key = { it.id }, contentType = { "operator-station-row" }) { station ->
                VoltaviaCard(
                    onClick = { onStationClick(station) },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(station.name, color = colors.onSurface, style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(station.address, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { onToggleFavorite(station) }) {
                                VoltaviaIcon(
                                    if (station.id in favoriteIds) VoltaviaIconKind.FavoriteSelected else VoltaviaIconKind.Favorite,
                                    if (station.id in favoriteIds) colors.tertiary else colors.onSurfaceVariant,
                                    contentDescription = if (station.id in favoriteIds) "Favorilerden çıkar" else "Favorilere ekle",
                                )
                            }
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            listOfNotNull(station.powerKw?.let { "${it.toInt()} kW" }, station.connectors.takeIf { it.isNotEmpty() }?.joinToString())
                                .ifEmpty { listOf("Güç ve soket bilgisi yok") }.joinToString(" · "),
                            color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                        )
                        Text("${station.sourceLabel} · ${station.updatedAtLabel}", color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
