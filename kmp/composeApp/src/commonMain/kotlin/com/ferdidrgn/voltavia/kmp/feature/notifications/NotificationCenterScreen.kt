package com.ferdidrgn.voltavia.kmp.feature.notifications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaElectricInk
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaElectricLime
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.model.hasNotificationAttention
import org.jetbrains.compose.resources.stringResource
import com.ferdidrgn.voltavia.kmp.generated.resources.Res
import com.ferdidrgn.voltavia.kmp.generated.resources.nearby_location_needed_detail
import com.ferdidrgn.voltavia.kmp.generated.resources.nearby_search_ready_detail
import com.ferdidrgn.voltavia.kmp.generated.resources.nearby_choose_location_action
import com.ferdidrgn.voltavia.kmp.generated.resources.nearby_search_action
import com.ferdidrgn.voltavia.kmp.generated.resources.notification_route_saved_detail

/** In-app status center. Push alerts are not claimed until a push provider exists. */
@Composable
fun NotificationCenterScreen(
    catalogCount: Int,
    catalogSourceLabel: String,
    catalogLoading: Boolean,
    catalogLoadFailed: Boolean,
    catalogRefreshWarning: String?,
    catalogNotice: String?,
    favoriteCount: Int,
    nearbyStationCount: Int,
    nearbyLoading: Boolean,
    nearbyFailure: String?,
    nearbySearchCompleted: Boolean,
    nearbyHasLocation: Boolean,
    hasSavedRoute: Boolean,
    onBack: () -> Unit,
    onRetryCatalog: () -> Unit,
    onOpenStations: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenRoute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val needsAttention = hasNotificationAttention(catalogLoadFailed, catalogRefreshWarning, nearbyFailure)
    LazyColumn(
        modifier = modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("notification-center-scroll"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "notification-header") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = colors.surfaceVariant,
                    contentColor = colors.onSurface,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.size(48.dp).testTag("notifications-back"),
                ) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Back, colors.onSurface, contentDescription = "Geri")
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("Bildirimler", color = colors.onSurface, style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                    Text("Yolculuğundaki önemli durumlar", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                Surface(shape = RoundedCornerShape(50), color = colors.primaryContainer) {
                    Text(
                        "UYGULAMA İÇİ",
                        color = colors.onPrimaryContainer,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                    )
                }
            }
        }
        item(key = "notification-status") {
            Surface(
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomEnd = 26.dp, bottomStart = 10.dp),
                color = if (needsAttention) colors.errorContainer else colors.primaryContainer,
                contentColor = if (needsAttention) colors.onErrorContainer else colors.onPrimaryContainer,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = .75f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(shape = CircleShape, color = if (needsAttention) colors.error else colors.primary,
                        modifier = Modifier.size(48.dp)) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            VoltaviaIcon(if (needsAttention) VoltaviaIconKind.Refresh else VoltaviaIconKind.Bolt,
                                if (needsAttention) colors.onError else colors.onPrimary, size = 23.dp)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            when {
                                needsAttention -> "Bir durum kontrol edilmeli"
                                catalogLoading || nearbyLoading -> "Bilgiler güncelleniyor"
                                catalogCount == 0 -> "Katalogda henüz istasyon yok"
                                else -> "İstasyon ve yolculuk özeti"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            when {
                                catalogLoadFailed -> "İstasyon kataloğu yenilenemedi. Bağlantını kontrol edip yeniden deneyebilirsin."
                                nearbyFailure != null -> "Yakındaki OSM topluluk araması tamamlanamadı. Haritadan tekrar deneyebilirsin."
                                catalogLoading || nearbyLoading -> "İstasyon bilgileri yükleniyor."
                                catalogCount == 0 -> catalogNotice
                                    ?: "Şu an gösterilecek istasyon kaydı yok. Kaynak: $catalogSourceLabel"
                                else -> "Katalog, kaydedilen noktalar ve rota durumun burada özetlenir."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
        if (catalogLoadFailed) {
            item(key = "notification-retry") {
                Button(
                    onClick = onRetryCatalog,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("notifications-retry-catalog"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    VoltaviaIcon(VoltaviaIconKind.Refresh, colors.onPrimary, size = 18.dp)
                    Spacer(Modifier.size(8.dp))
                    Text("İstasyon verisini yeniden dene", fontWeight = FontWeight.Bold)
                }
            }
        }
        item(key = "notification-catalog") {
            StatusEntry(
                icon = VoltaviaIconKind.Bolt,
                title = when {
                    catalogLoading -> "İstasyon verisi yükleniyor"
                    catalogLoadFailed -> "Katalog bağlantısı kesildi"
                    catalogRefreshWarning != null -> "Katalog güncellemesi gerekli"
                    catalogCount == 0 -> "Katalogda istasyon yok"
                    else -> "İstasyon kataloğu hazır"
                },
                detail = when {
                    catalogLoading -> "Yükleme sürerken istasyonları açabilirsin."
                    catalogLoadFailed -> catalogNotice ?: "Mevcut son kayıtlar görünmeye devam edebilir."
                    catalogRefreshWarning != null -> catalogRefreshWarning
                    catalogCount == 0 -> catalogNotice ?: "Şu an gösterilecek nokta bulunmuyor · $catalogSourceLabel"
                    else -> "$catalogCount nokta · $catalogSourceLabel"
                },
                onClick = onOpenStations,
                action = "İstasyonları aç",
            )
        }
        item(key = "notification-nearby") {
            StatusEntry(
                icon = VoltaviaIconKind.MapPin,
                title = if (nearbyLoading) "Yakın topluluk kayıtları aranıyor" else "Yakınındaki topluluk kayıtları",
                detail = when {
                    nearbyFailure != null && nearbySearchCompleted -> buildString {
                        append(nearbyFailure)
                        append(" Son başarılı aramanın sonuçları korunuyor; ")
                        append("${nearbyStationCount} ayrı topluluk noktası gösteriliyor.")
                    }
                    nearbyFailure != null -> nearbyFailure
                    nearbyLoading -> "Konum çevresindeki OSM topluluk kayıtları hazırlanıyor; resmî katalog ayrı gösterilir."
                    !nearbySearchCompleted && !nearbyHasLocation -> stringResource(Res.string.nearby_location_needed_detail)
                    !nearbySearchCompleted -> stringResource(Res.string.nearby_search_ready_detail)
                    nearbyStationCount == 0 -> "Bu aramada yeni OSM topluluk kaydı bulunamadı. EPDK kataloğundaki istasyonlar haritada ayrıca gösterilir."
                    else -> "$nearbyStationCount OSM topluluk kaydı bulundu"
                },
                onClick = onOpenMap,
                action = when {
                    nearbyFailure != null -> "Haritayı aç"
                    !nearbySearchCompleted && !nearbyHasLocation -> stringResource(Res.string.nearby_choose_location_action)
                    !nearbySearchCompleted -> stringResource(Res.string.nearby_search_action)
                    else -> "Haritada gör"
                },
            )
        }
        item(key = "notification-favorites") {
            StatusEntry(
                icon = VoltaviaIconKind.Favorite,
                title = "Kaydedilen istasyonlar",
                detail = if (favoriteCount == 0) "Henüz favori istasyon eklemedin." else "$favoriteCount istasyon favorilerinde",
                onClick = onOpenFavorites,
                action = "Favoriler",
            )
        }
        item(key = "notification-route") {
            StatusEntry(
                icon = VoltaviaIconKind.Route,
                title = if (hasSavedRoute) "Kaydedilmiş yol planın" else "Yol planın",
                detail = if (hasSavedRoute) stringResource(Res.string.notification_route_saved_detail) else "Bir yol ekleyerek istasyonları yolculuğuna göre incele.",
                onClick = onOpenRoute,
                action = if (hasSavedRoute) "Rotayı aç" else "Planla",
            )
        }
        item(key = "notification-push-boundary") {
            Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Bu merkez uygulama içi durumları gösterir. Push bildirimleri bu prototipte henüz bağlı değil.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
                )
            }
        }
    }
}

@Composable
private fun StatusEntry(
    icon: VoltaviaIconKind,
    title: String,
    detail: String,
    onClick: () -> Unit,
    action: String,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(21.dp),
        color = colors.surface,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = .75f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(14.dp)) {
            val compact = maxWidth < 350.dp
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = RoundedCornerShape(14.dp), color = colors.secondaryContainer, modifier = Modifier.size(42.dp)) {
                            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                VoltaviaIcon(icon, colors.onSecondaryContainer, size = 20.dp)
                            }
                        }
                        EntryCopy(title, detail, Modifier.weight(1f))
                    }
                    Text(action, color = colors.primary, style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 54.dp))
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = colors.secondaryContainer, modifier = Modifier.size(42.dp)) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            VoltaviaIcon(icon, colors.onSecondaryContainer, size = 20.dp)
                        }
                    }
                    EntryCopy(title, detail, Modifier.weight(1f))
                    Text(action, color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EntryCopy(title: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold)
        Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}
