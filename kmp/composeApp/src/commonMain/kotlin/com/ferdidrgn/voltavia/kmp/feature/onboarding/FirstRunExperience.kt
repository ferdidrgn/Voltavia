package com.ferdidrgn.voltavia.kmp.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind

private data class WelcomeStep(
    val eyebrow: String,
    val title: String,
    val description: String,
    val icon: VoltaviaIconKind,
    val accent: androidx.compose.ui.graphics.Color,
)

@Composable
fun VoltaviaSplash(onContinue: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.primary, colors.primary.copy(alpha = .92f), colors.secondary.copy(alpha = .94f))),
        ).windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Surface(shape = RoundedCornerShape(14.dp), color = colors.primaryContainer, modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Bolt, colors.onPrimaryContainer, size = 24.dp, contentDescription = null)
                    }
                }
                Column {
                    Text("VOLTAVIA", color = colors.onPrimary, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                    Text("ELEKTRİKLİ YOLCULUK", color = colors.onPrimary.copy(alpha = .78f),
                        style = MaterialTheme.typography.labelSmall, letterSpacing = .8.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            WelcomeHeroArt(Modifier.fillMaxWidth().height(300.dp))
            Spacer(Modifier.height(23.dp))
            Text("Şarjı bul.\nYoluna devam et.", color = colors.onPrimary,
                style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold,
                lineHeight = 43.sp, modifier = Modifier.testTag("splash-headline"))
            Spacer(Modifier.height(9.dp))
            Text("İstasyonları keşfet, aracına göre filtrele ve yolunu güvenle planla.",
                color = colors.onPrimary.copy(alpha = .82f), style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Harita", "İstasyonlar", "Rota").forEachIndexed { index, label ->
                    val accent = when (index) { 1 -> colors.secondary; 2 -> colors.tertiary; else -> colors.primary }
                    Surface(
                        shape = RoundedCornerShape(100.dp), color = colors.surface.copy(alpha = .16f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.onPrimary.copy(alpha = .34f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            color = colors.onPrimary, style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .testTag("splash-continue"), shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.surface, contentColor = colors.primary)) {
                Text("Keşfetmeye başla", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun WelcomeHeroArt(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.clip(RoundedCornerShape(34.dp))
            .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer)))
            .border(1.dp, colors.outlineVariant.copy(alpha = .62f), RoundedCornerShape(34.dp)),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val route = Path().apply {
                moveTo(size.width * .04f, size.height * .82f)
                cubicTo(size.width * .26f, size.height * .80f, size.width * .22f, size.height * .34f,
                    size.width * .49f, size.height * .48f)
                cubicTo(size.width * .70f, size.height * .60f, size.width * .68f, size.height * .18f,
                    size.width * .98f, size.height * .24f)
            }
            drawPath(route, colors.primary.copy(alpha = .43f), style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(colors.surface.copy(alpha = .34f), radius = size.minDimension * .34f,
                center = androidx.compose.ui.geometry.Offset(size.width * .76f, size.height * .76f))
            drawCircle(colors.tertiary.copy(alpha = .78f), radius = 7.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(size.width * .49f, size.height * .48f))
        }
        Surface(shape = CircleShape, color = colors.surface.copy(alpha = .85f),
            modifier = Modifier.align(Alignment.TopStart).padding(18.dp).size(48.dp)) {
            Box(contentAlignment = Alignment.Center) {
                VoltaviaIcon(VoltaviaIconKind.MapPin, colors.primary, size = 23.dp, contentDescription = null)
            }
        }
        Surface(shape = CircleShape, color = colors.surface.copy(alpha = .88f),
            modifier = Modifier.align(Alignment.TopEnd).padding(18.dp).size(46.dp)) {
            Box(contentAlignment = Alignment.Center) {
                VoltaviaIcon(VoltaviaIconKind.Bolt, colors.tertiary, size = 22.dp, contentDescription = null)
            }
        }
        Surface(shape = RoundedCornerShape(27.dp), color = colors.surface, tonalElevation = 3.dp,
            shadowElevation = 9.dp, modifier = Modifier.align(Alignment.Center).size(124.dp)) {
            Box(contentAlignment = Alignment.Center) {
                VoltaviaIcon(VoltaviaIconKind.Car, colors.primary, size = 64.dp, contentDescription = null)
            }
        }
        Surface(shape = RoundedCornerShape(18.dp), color = colors.surface.copy(alpha = .96f),
            shadowElevation = 8.dp, modifier = Modifier.align(Alignment.BottomCenter).padding(14.dp)
                .fillMaxWidth(.88f)) {
            Row(Modifier.padding(horizontal = 15.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = CircleShape, color = colors.primaryContainer, modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Route, colors.onPrimaryContainer, size = 19.dp, contentDescription = null)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("Yolculuğun tek yerde", color = colors.onSurface,
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("Keşfet · karşılaştır · planla", color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall)
                }
                VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.primary, size = 20.dp, contentDescription = null)
            }
        }
    }
}

@Composable
fun VoltaviaOnboarding(onFinish: () -> Unit, onSkip: () -> Unit, onBackToSplash: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val steps = listOf(
        WelcomeStep("YOLUNU BUL", "Şarjı kolayca keşfet", "Haritada veya listede istasyonları ara; soket, güç, operatör ve mesafeye göre filtrele.", VoltaviaIconKind.MapPin, colors.primary),
        WelcomeStep("GÜVENLE PLANLA", "İhtiyacına uygun noktayı seç", "İstasyon detaylarını, veri kaynağını ve aracınla uyum bilgisini tek ekranda incele.", VoltaviaIconKind.Bolt, colors.secondary),
        WelcomeStep("KENDİNE GÖRE", "Aracını ve tercihlerini ayarla", "Araç profilini, görünümü ve keşif filtrelerini düzenle. Kaydedilen seçimlerin cihazında korunur.", VoltaviaIconKind.Car, colors.tertiary),
    )
    var index by remember { mutableIntStateOf(0) }
    val progress by animateFloatAsState((index + 1) / steps.size.toFloat(), tween(260), label = "onboarding-progress")
    BoxWithConstraints(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(colors.primary, colors.primary.copy(alpha = .92f), colors.secondary.copy(alpha = .94f))),
        ).windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        val heroHeight = (maxHeight * .36f).coerceIn(128.dp, 248.dp)
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (index > 0) {
                    TextButton(onClick = { index-- }, modifier = Modifier.heightIn(min = 48.dp).testTag("onboarding-back"),
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.onPrimary)) {
                        Text("← Geri")
                    }
                } else if (onBackToSplash != null) {
                    TextButton(onClick = onBackToSplash, modifier = Modifier.heightIn(min = 48.dp).testTag("onboarding-back-to-splash"),
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.onPrimary)) {
                        Text("← Geri")
                    }
                } else Spacer(Modifier.weight(1f))
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onSkip, modifier = Modifier.heightIn(min = 48.dp).testTag("onboarding-skip"),
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.onPrimary)) { Text("Atla") }
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .testTag("onboarding-content-scroll").padding(horizontal = 24.dp),
            ) {
                AnimatedContent(index, label = "onboarding-step") { page ->
                    val current = steps[page]
                    Column(Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalAlignment = Alignment.Start) {
                        WelcomeStepIllustration(current, page, heroHeight)
                        Spacer(Modifier.height(22.dp))
                        Text(current.eyebrow, color = colors.onPrimary, style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(current.title, color = colors.onPrimary, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() }.testTag("onboarding-step-title"))
                        Spacer(Modifier.height(10.dp))
                        Text(current.description, color = colors.onPrimary.copy(alpha = .84f), style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 25.sp, modifier = Modifier.testTag("onboarding-step-description"))
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                listOf("İstasyon ara", "Noktayı seç", "Rotayı gör"),
                                listOf("Gücü gör", "Soketi karşılaştır", "Kaynağı incele"),
                                listOf("Aracını ekle", "Temanı seç", "Filtreyi koru"),
                            )[page].forEachIndexed { itemIndex, label ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.onPrimary.copy(alpha = .10f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.onPrimary.copy(alpha = .20f)),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(label, modifier = Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
                                        color = if (itemIndex == 1) colors.onPrimary else colors.onPrimary.copy(alpha = .82f),
                                        style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center, maxLines = 2, minLines = 2)
                                }
                            }
                        }
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.LinearProgressIndicator(progress = { progress }, modifier = Modifier.weight(1f).height(6.dp).testTag("onboarding-progress"),
                        color = colors.tertiary, trackColor = colors.onPrimary.copy(alpha = .24f))
                    Spacer(Modifier.size(12.dp))
                    Text("${index + 1} / ${steps.size}", color = colors.onPrimary, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(13.dp))
                Button(onClick = { if (index == steps.lastIndex) onFinish() else index++ },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("onboarding-next"), shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.surface, contentColor = colors.primary)) {
                    Text(if (index == steps.lastIndex) "Ana sayfaya geç" else "Devam et", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun WelcomeStepIllustration(step: WelcomeStep, page: Int, height: androidx.compose.ui.unit.Dp) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = step.accent.copy(alpha = .18f),
        border = androidx.compose.foundation.BorderStroke(1.dp, step.accent.copy(alpha = .24f)),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().height(height),
    ) {
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                val street = Path().apply {
                    moveTo(size.width * .02f, size.height * .80f)
                    cubicTo(size.width * .28f, size.height * .77f, size.width * .24f, size.height * .27f,
                        size.width * .52f, size.height * .40f)
                    cubicTo(size.width * .75f, size.height * .52f, size.width * .72f, size.height * .16f,
                        size.width * .99f, size.height * .23f)
                }
                drawPath(street, colors.surface.copy(alpha = .60f), style = Stroke(width = 21.dp.toPx(), cap = StrokeCap.Round))
                drawPath(street, colors.onSurface.copy(alpha = .13f), style = Stroke(width = 1.4.dp.toPx()))
                val route = Path().apply {
                    moveTo(size.width * .08f, size.height * .78f)
                    cubicTo(size.width * .31f, size.height * .72f, size.width * .34f, size.height * .48f,
                        size.width * .52f, size.height * .40f)
                    cubicTo(size.width * .73f, size.height * .32f, size.width * .79f, size.height * .24f,
                        size.width * .91f, size.height * .23f)
                }
                drawPath(route, step.accent, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                listOf(.14f to .75f, .52f to .40f, .90f to .23f).forEachIndexed { index, (x, y) ->
                    val point = androidx.compose.ui.geometry.Offset(size.width * x, size.height * y)
                    drawCircle(if (index == 1) colors.tertiary else colors.primary, 10.dp.toPx(), point)
                    drawCircle(colors.surface, 3.dp.toPx(), point)
                }
                if (page == 1) {
                    drawCircle(step.accent.copy(alpha = .18f), size.minDimension * .26f,
                        androidx.compose.ui.geometry.Offset(size.width * .78f, size.height * .51f))
                    drawArc(colors.tertiary.copy(alpha = .86f), -95f, 270f, false,
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * .63f, size.height * .34f),
                        size = androidx.compose.ui.geometry.Size(size.width * .31f, size.width * .31f),
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))
                } else if (page == 2) {
                    drawCircle(colors.tertiary.copy(alpha = .40f), size.minDimension * .29f,
                        androidx.compose.ui.geometry.Offset(size.width * .79f, size.height * .47f))
                }
            }
            Surface(shape = RoundedCornerShape(23.dp), color = colors.surface.copy(alpha = .98f), shadowElevation = 12.dp,
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(.68f)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(15.dp), color = step.accent.copy(alpha = .16f), modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            VoltaviaIcon(step.icon, step.accent, size = 24.dp, contentDescription = null)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(listOf("Şarjı keşfet", "İstasyonu tanı", "Rotanı hazırla")[page],
                            color = colors.onSurface, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(listOf("Yakınındaki noktalar", "Soket · güç · kaynak", "Araç profiline göre")[page],
                            color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
            Surface(shape = RoundedCornerShape(100.dp), color = colors.surface.copy(alpha = .95f),
                border = androidx.compose.foundation.BorderStroke(1.dp, step.accent.copy(alpha = .2f)),
                modifier = Modifier.align(Alignment.TopStart).padding(14.dp)) {
                Text(listOf("HARİTADA KEŞFET", "İSTASYONU İNCELE", "TERCİHLERİNİ AYARLA")[page],
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = step.accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = .55.sp)
            }
            Surface(shape = RoundedCornerShape(17.dp), color = colors.surface.copy(alpha = .97f), shadowElevation = 5.dp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 14.dp, vertical = 12.dp).fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = step.accent.copy(alpha = .14f), modifier = Modifier.size(34.dp)) {
                        Box(contentAlignment = Alignment.Center) { VoltaviaIcon(step.icon, step.accent, size = 18.dp, contentDescription = null) }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(listOf("Harita ve liste", "Kaynak ve bağlantı", "Araç ve görünüm")[page],
                            color = colors.onSurface, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(listOf("Konumları kolayca karşılaştır", "İhtiyacın olan bilgiyi gör", "Uygulamayı kendine göre düzenle")[page],
                            color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    }
                    VoltaviaIcon(VoltaviaIconKind.ChevronRight, colors.onSurfaceVariant, size = 18.dp, contentDescription = null)
                }
            }
        }
    }
}
