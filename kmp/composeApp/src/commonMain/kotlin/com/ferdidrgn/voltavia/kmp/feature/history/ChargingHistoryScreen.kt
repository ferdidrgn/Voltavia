package com.ferdidrgn.voltavia.kmp.feature.history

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaCard
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformBackHandler

/** Honest empty state until an authorized charging-session provider is configured. */
@Composable
fun ChargingHistoryScreen(
    onBack: () -> Unit,
    onExploreStations: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .testTag("charging-history-scroll")
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
            VoltaviaIcon(VoltaviaIconKind.Back, colors.primary, contentDescription = "Geri")
            Spacer(Modifier.size(8.dp))
            Text("Ana sayfaya dön")
        }
        Spacer(Modifier.height(18.dp))
        Text("Şarj geçmişi", color = colors.onSurface, fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(5.dp))
        Text("Şarj yolculuğunun özeti", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(18.dp))

        // Graphic hero uses the active theme palette; no fabricated session data is shown.
        Column(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(colors.primary, colors.secondary)))
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(54.dp), shape = CircleShape, color = colors.onPrimary.copy(alpha = .16f)) {
                    Box(contentAlignment = Alignment.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Bolt, colors.onPrimary, size = 28.dp, contentDescription = "Şarj")
                    }
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Enerji özeti", color = colors.onPrimary.copy(alpha = .76f), style = MaterialTheme.typography.labelLarge)
                    Text("Hesabını bağla", color = colors.onPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("history-connect-title"))
                }
                Surface(shape = RoundedCornerShape(50), color = colors.onPrimary.copy(alpha = .16f)) {
                    Text("BAĞLANTI GEREKLİ", color = colors.onPrimary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp).testTag("history-connection-state"))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Oturum, enerji ve harcama özetlerin yetkili bir operatör hesabı bağlandığında burada görünür.",
                color = colors.onPrimary,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                HistoryMetric("OTURUMLAR", "—", "kayıt bekleniyor", Modifier.weight(1f))
                HistoryMetric("ENERJİ", "—", "kWh", Modifier.weight(1f))
                HistoryMetric("HARCAMA", "—", "tutar", Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(14.dp))
        VoltaviaCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("Nasıl çalışır?", color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                HistoryConnectionStep("01", "Hesabını bağla", "Desteklenen operatör seçilir")
                HistoryConnectionStep("02", "Erişim izni ver", "Oturum verisi için yetki gerekir")
                HistoryConnectionStep("03", "Özetini incele", "Gerçek oturum ve fatura bilgileri listelenir", isLast = true)
            }
        }
        Spacer(Modifier.height(14.dp))
        VoltaviaCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                Surface(modifier = Modifier.size(38.dp), shape = CircleShape, color = colors.tertiaryContainer) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("i", color = colors.onTertiaryContainer, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.size(12.dp))
                Column {
                    Text("Demo veri sınırı", color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Bu sürümde hesap veya OCPI Sessions/CDR bağlantısı etkin değil. Gerçek kaynak bağlanana kadar geçmiş kayıtları, enerji ve ücret değerleri gösterilmez.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("history-source-boundary"),
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onExploreStations, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("history-open-stations"), shape = RoundedCornerShape(16.dp)) {
            Text("İstasyonları keşfet")
            Spacer(Modifier.size(8.dp))
            VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onPrimary, contentDescription = null)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HistoryMetric(label: String, value: String, helper: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(colors.onPrimary.copy(alpha = .12f)).padding(11.dp),
    ) {
        Text(label, color = colors.onPrimary.copy(alpha = .76f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Spacer(Modifier.height(5.dp))
        Text(value, color = colors.onPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(helper, color = colors.onPrimary.copy(alpha = .76f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
private fun HistoryConnectionStep(number: String, title: String, description: String, isLast: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(modifier = Modifier.size(32.dp), shape = CircleShape, color = colors.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Text(number, color = colors.onPrimaryContainer, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            if (!isLast) Box(Modifier.padding(vertical = 3.dp).size(width = 2.dp, height = 28.dp).background(colors.outlineVariant))
        }
        Spacer(Modifier.size(12.dp))
        Column(Modifier.padding(top = 1.dp, bottom = if (isLast) 0.dp else 14.dp)) {
            Text(title, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(description, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
