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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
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
import com.ferdidrgn.voltavia.kmp.core.data.isValidIsoDate
import com.ferdidrgn.voltavia.kmp.core.data.newManualChargeEntryId
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTextField
import com.ferdidrgn.voltavia.kmp.core.model.ManualChargeEntry
import com.ferdidrgn.voltavia.kmp.core.util.formatDecimalTr
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.launch

/** Honest empty state until an authorized charging-session provider is configured. */
@Composable
fun ChargingHistoryScreen(
    onBack: () -> Unit,
    onExploreStations: () -> Unit,
    manualEntries: List<ManualChargeEntry>,
    manualEntriesNeedRecovery: Boolean = false,
    onSaveManualEntry: suspend (ManualChargeEntry) -> Boolean,
    onDeleteManualEntry: suspend (String) -> Boolean,
    openEntryRequestKey: Int? = null,
    onEntryRequestConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showEntryDialog by rememberSaveable { mutableStateOf(false) }
    var showRecoveryHelp by rememberSaveable { mutableStateOf(false) }
    var editingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingEntry by remember { mutableStateOf(false) }
    var deleteFailed by remember { mutableStateOf(false) }
    val editingEntry = manualEntries.firstOrNull { it.id == editingEntryId }
    val deleteEntry = manualEntries.firstOrNull { it.id == deleteEntryId }
    var savingEntry by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(openEntryRequestKey) {
        if (openEntryRequestKey != null) {
            if (!manualEntriesNeedRecovery) {
                editingEntryId = null
                saveFailed = false
                showEntryDialog = true
            } else {
                showRecoveryHelp = true
            }
            onEntryRequestConsumed()
        }
    }
    if (showRecoveryHelp) {
        AlertDialog(
            onDismissRequest = { showRecoveryHelp = false },
            title = { Text("Kayıtların korunması") },
            text = {
                Text(
                    "Voltavia mevcut yerel kaydı değiştirmedi. Okunabilen kayıtlar listede kalır; " +
                        "bu demo sürümünde bozuk kaydı uygulama içinden onarmak veya dışa aktarmak mümkün değil. " +
                        "Uygulama verisini temizleme ya da uygulamayı kaldırma; bu işlem cihazdaki yerel kaydı silebilir. " +
                        "Kayıt alanı, üzerine yazmayı önlemek için salt okunur durumda."
                )
            },
            confirmButton = { TextButton(onClick = { showRecoveryHelp = false }) { Text("Anladım") } },
        )
    }
    if (showEntryDialog) {
        ManualChargeEntryDialog(
            initialEntry = editingEntry,
            saving = savingEntry,
            saveFailed = saveFailed,
            onDismiss = { if (!savingEntry) { showEntryDialog = false; editingEntryId = null; saveFailed = false } },
            onSave = { entry ->
                if (!savingEntry) {
                    scope.launch {
                        savingEntry = true
                        saveFailed = false
                        try {
                            if (onSaveManualEntry(entry)) {
                                showEntryDialog = false
                                editingEntryId = null
                                saveFailed = false
                            } else {
                                saveFailed = true
                            }
                        } finally {
                            savingEntry = false
                        }
                    }
                }
            },
        )
    }
    deleteEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { if (!deletingEntry) { deleteEntryId = null; deleteFailed = false } },
            title = { Text("Kaydı sil?") },
            text = {
                Text(if (deleteFailed) "Kayıt silinemedi. Mevcut kayıt korundu; yeniden deneyebilirsin."
                    else "${entry.dateIso} tarihli manuel kayıt bu cihazdan silinecek.")
            },
            confirmButton = {
                TextButton(enabled = !deletingEntry, onClick = {
                    if (!deletingEntry) scope.launch {
                        deletingEntry = true
                        deleteFailed = false
                        try {
                            if (onDeleteManualEntry(entry.id)) deleteEntryId = null else deleteFailed = true
                        } finally {
                            deletingEntry = false
                        }
                    }
                }) { Text(if (deletingEntry) "Siliniyor…" else if (deleteFailed) "Yeniden dene" else "Sil") }
            },
            dismissButton = {
                TextButton(enabled = !deletingEntry, onClick = { deleteEntryId = null; deleteFailed = false }) { Text("Vazgeç") }
            },
        )
    }
    PlatformBackHandler(enabled = true, onBack = onBack)
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("charging-history-scroll"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item(key = "history-top") {
       Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
            VoltaviaIcon(VoltaviaIconKind.Back, colors.primary, contentDescription = "Geri")
            Spacer(Modifier.size(8.dp)); Text("Geri")
        }
        Text("Şarj geçmişi", color = colors.onSurface, fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Text("Şarj yolculuğunun özeti", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)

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
                    Text("YEREL KAYITLARIN", color = colors.onPrimary.copy(alpha = .76f), style = MaterialTheme.typography.labelLarge)
                    Text(
                        when {
                            manualEntriesNeedRecovery && manualEntries.isEmpty() -> "Kayıtlar okunamadı"
                            manualEntries.isEmpty() -> "Henüz kayıt yok"
                            else -> "Manuel şarj özeti"
                        },
                        color = colors.onPrimary, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.testTag("history-connect-title"),
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = colors.onPrimary.copy(alpha = .16f)) {
                    Text("MANUEL", color = colors.onPrimary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp).testTag("history-connection-state"))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Girdiğin kayıtlar bu cihazda saklanır. Operatör hesabı bağlı olmadığı için bunlar doğrulanmış şarj oturumu değildir.",
                color = colors.onPrimary,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                HistoryMetric("KAYIT", manualEntries.size.toString(), "manuel", Modifier.weight(1f))
                HistoryMetric("ENERJİ", formatDecimalTr(manualEntries.sumOf { it.energyKwh }, 1), "kWh", Modifier.weight(1f))
                val costs = manualEntries.mapNotNull { it.costTry }
                HistoryMetric("TUTAR", costs.takeIf { it.isNotEmpty() }?.sum()?.let { "${formatDecimalTr(it, 2)}₺" } ?: "—", "girilen", Modifier.weight(1f))
            }
        }

        if (manualEntriesNeedRecovery) {
            Surface(color = colors.errorContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Bazı kayıtlar okunamıyor. Mevcut veriyi korumak için ekleme, düzenleme ve silme kapatıldı.",
                        color = colors.onErrorContainer, style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = { showRecoveryHelp = true }, shape = RoundedCornerShape(12.dp)) {
                        Text("Kayıtlarımı nasıl korurum?")
                    }
                }
            }
        }
        Button(enabled = !manualEntriesNeedRecovery, onClick = { editingEntryId = null; saveFailed = false; showEntryDialog = true }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Text("Manuel şarj kaydı ekle")
            Spacer(Modifier.size(8.dp))
            VoltaviaIcon(VoltaviaIconKind.Bolt, colors.onPrimary, contentDescription = null)
        }
        Text("Tarih ve enerji değerlerini sen girersin; uygulama bunları operatör kaydı gibi göstermez.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
       }
      }
      if (manualEntries.isNotEmpty()) {
        item(key = "manual-history-heading") {
            Text("Kayıtların", color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        }
        items(manualEntries.sortedByDescending { it.dateIso }, key = { it.id }, contentType = { "manual-charge-entry" }) { entry ->
                VoltaviaCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.dateIso, color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("MANUEL KAYIT · OPERATÖR VERİSİ DEĞİL", color = colors.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Text("${formatDecimalTr(entry.energyKwh, 1)} kWh", color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        entry.location?.takeIf(String::isNotBlank)?.let { Text(it, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp)) }
                        entry.costTry?.let { Text("Girilen tutar: ${formatDecimalTr(it, 2)} ₺", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                        entry.note?.takeIf(String::isNotBlank)?.let { Text(it, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp)) }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(enabled = !manualEntriesNeedRecovery, onClick = { editingEntryId = entry.id; saveFailed = false; showEntryDialog = true }) { Text("Düzenle") }
                            TextButton(enabled = !manualEntriesNeedRecovery, onClick = { deleteFailed = false; deleteEntryId = entry.id }) { Text("Sil") }
                        }
                    }
                }
        }
      }
      item(key = "history-provider-info") {
       Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        VoltaviaCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("Bu alan nasıl kullanılacak?", color = colors.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                HistoryConnectionStep("01", "Operatör desteği", "Henüz hesap bağlama sağlayıcısı yok")
                HistoryConnectionStep("02", "Gerçek kayıtlar", "Oturum ve ücretler yalnızca kaynaktan gelir")
                HistoryConnectionStep("03", "Şeffaf özet", "Bağlantı sağlandığında burada listelenir", isLast = true)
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
                        "Operatör oturumu, fatura ve otomatik ücret verisi bağlı değil. Yukarıdaki manuel kayıtlar yalnızca senin girdiğin değerlerden oluşur.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("history-source-boundary"),
                    )
                }
            }
        }
        Button(onClick = onExploreStations, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("history-open-stations"), shape = RoundedCornerShape(16.dp)) {
            Text("İstasyonları keşfet")
            Spacer(Modifier.size(8.dp))
            VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onPrimary, contentDescription = null)
        }
       }
      }
    }
}

@Composable
private fun ManualChargeEntryDialog(
    initialEntry: ManualChargeEntry?,
    saving: Boolean,
    saveFailed: Boolean,
    onDismiss: () -> Unit,
    onSave: (ManualChargeEntry) -> Unit,
) {
    val entryId by rememberSaveable(initialEntry?.id) { mutableStateOf(initialEntry?.id ?: newManualChargeEntryId()) }
    var date by rememberSaveable(initialEntry?.id) { mutableStateOf(initialEntry?.dateIso.orEmpty()) }
    var energy by rememberSaveable(initialEntry?.id) { mutableStateOf(initialEntry?.energyKwh?.toString().orEmpty()) }
    var cost by rememberSaveable(initialEntry?.id) { mutableStateOf(initialEntry?.costTry?.toString().orEmpty()) }
    var location by rememberSaveable(initialEntry?.id) { mutableStateOf(initialEntry?.location.orEmpty()) }
    var note by rememberSaveable(initialEntry?.id) { mutableStateOf(initialEntry?.note.orEmpty()) }
    val parsedEnergy = energy.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.01..500.0 }
    val parsedCost = cost.takeIf(String::isNotBlank)?.replace(',', '.')?.toDoubleOrNull()
    val dateValid = isValidIsoDate(date.trim())
    val costValid = cost.isBlank() || parsedCost?.let { it.isFinite() && it in 0.0..1_000_000.0 } == true
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (initialEntry == null) "Manuel şarj kaydı" else "Kaydı düzenle") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Bu kayıt yalnızca senin girdiğin bilgidir; operatör tarafından doğrulanmaz.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                if (saveFailed) {
                    Text(
                        "Kayıt eklenemedi. Bilgilerin korunuyor. 500 kayıt sınırına ulaştıysan önce bir kaydı sil; depolama hatasında yeniden dene.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                VoltaviaTextField(date, { date = it.take(10) }, "Tarih", placeholder = "YYYY-AA-GG", isError = date.isNotBlank() && !dateValid, supportingText = if (date.isNotBlank() && !dateValid) "Geçerli bir tarih gir (ör. 2026-12-08)." else null)
                VoltaviaTextField(energy, { energy = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(7) }, "Enerji · kWh", placeholder = "Ör. 24,5", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), isError = energy.isNotBlank() && parsedEnergy == null, supportingText = "0,01–500 kWh")
                VoltaviaTextField(cost, { cost = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(10) }, "Tutar · isteğe bağlı", placeholder = "₺", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), isError = !costValid)
                VoltaviaTextField(location, { location = it.take(120) }, "Konum · isteğe bağlı")
                VoltaviaTextField(note, { note = it.take(300) }, "Not · isteğe bağlı", singleLine = false)
            }
        },
        confirmButton = {
            TextButton(enabled = dateValid && parsedEnergy != null && costValid && !saving, onClick = {
                onSave(ManualChargeEntry(
                    id = entryId,
                    dateIso = date.trim(),
                    energyKwh = parsedEnergy ?: return@TextButton,
                    costTry = parsedCost,
                    location = location.trim().takeIf(String::isNotEmpty),
                    note = note.trim().takeIf(String::isNotEmpty),
                ))
            }) { Text(if (saving) "Kaydediliyor…" else "Kaydet") }
        },
        dismissButton = { TextButton(enabled = !saving, onClick = onDismiss) { Text("Vazgeç") } },
    )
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
