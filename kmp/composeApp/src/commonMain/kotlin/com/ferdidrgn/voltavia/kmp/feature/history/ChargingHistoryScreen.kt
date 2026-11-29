package com.ferdidrgn.voltavia.kmp.feature.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            .padding(horizontal = 22.dp, vertical = 18.dp),
    ) {
        OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
            VoltaviaIcon(VoltaviaIconKind.Back, colors.primary, contentDescription = "Geri")
            Spacer(Modifier.size(8.dp))
            Text("Ana sayfaya dön")
        }
        Spacer(Modifier.height(20.dp))
        Text("Şarj geçmişi", color = colors.onSurface, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(6.dp))
        Text(
            "Hesap ve operatör bağlantısı kurulduğunda oturum, enerji ve fatura özetleri burada görünür.",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(22.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.outline.copy(alpha = .32f)),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    color = colors.primaryContainer,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Bolt, colors.onPrimaryContainer, size = 28.dp, contentDescription = "Şarj oturumu")
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Oturum kaynağı bağlı değil", color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Bu demo sürümde hesabın veya yetkili bir şarj operatörünün oturum servisi bağlı değil. Bu nedenle burada sahte şarj, enerji ya da ödeme kaydı gösterilmiyor.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onExploreStations, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(15.dp)) {
                    Text("İstasyon kataloğunu aç")
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Gerçek geçmiş için hesap, operatör yetkilendirmesi ve OCPI Sessions/CDR entegrasyonu gerekir. Bağlantı kurulunca oturum durumu ve fatura verileri operatör kaynağıyla gösterilir.",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
