package com.ferdidrgn.voltavia.kmp.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import org.jetbrains.compose.resources.painterResource
import com.ferdidrgn.voltavia.kmp.generated.resources.Res
import com.ferdidrgn.voltavia.kmp.generated.resources.voltavia_onboarding_hero
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIcon
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaIconKind
import com.ferdidrgn.voltavia.kmp.core.designsystem.LocalVoltaviaReduceMotionEnabled
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaElectricLime
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaElectricInk
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformSystemBars

private data class WelcomeStep(
    val eyebrow: String,
    val title: String,
    val description: String,
    val icon: VoltaviaIconKind,
    val accent: androidx.compose.ui.graphics.Color,
)

@Composable
fun VoltaviaSplash(onContinue: () -> Unit, enabled: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val reduceMotion = LocalVoltaviaReduceMotionEnabled.current
    val pulse = if (reduceMotion) 1f else {
        val energy = rememberInfiniteTransition(label = "hero-energy")
        val animatedPulse by energy.animateFloat(0.76f, 1f,
            infiniteRepeatable(tween(760), RepeatMode.Reverse), label = "hero-energy-pulse")
        animatedPulse
    }
    Box(
        Modifier.fillMaxSize().background(Color(0xFF08150E)),
    ) {
        Image(
            painter = painterResource(Res.drawable.voltavia_onboarding_hero),
            contentDescription = "Doğa içindeki şarj noktasına bağlı elektrikli araç",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            0f to Color(0x4807130D), .36f to Color(0x0807130D), .58f to Color(0x2207130D), 1f to Color(0xF207130D),
        )))
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val needsVerticalScroll = maxHeight < 760.dp || LocalDensity.current.fontScale >= 1.25f
            Column(
                (if (needsVerticalScroll) Modifier.fillMaxWidth().verticalScroll(rememberScrollState()) else Modifier.fillMaxSize())
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 25.dp, vertical = 18.dp),
                verticalArrangement = if (needsVerticalScroll) Arrangement.spacedBy(34.dp) else Arrangement.SpaceBetween,
            ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Surface(shape = RoundedCornerShape(16.dp), color = Color(0xDDF2F5EB), modifier = Modifier.size(46.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        VoltaviaIcon(VoltaviaIconKind.Bolt, Color(0xFF183322), size = 25.dp, contentDescription = null)
                    }
                }
                Column {
                    Text("VOLTAVIA", color = Color.White, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text("ELEKTRİKLİ YOLCULUK", color = Color.White.copy(alpha = .78f),
                        style = MaterialTheme.typography.labelSmall, letterSpacing = .8.sp)
                }
            }
            Column(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                Surface(shape = RoundedCornerShape(100.dp), color = Color(0x2EFFFFFF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .38f))) {
                    Row(Modifier.padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        EnergyPathMotif(0)
                        Text("BAĞLAN  ·  KEŞFET  ·  YOLA ÇIK", color = Color.White,
                            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = .55.sp)
                    }
                }
                Spacer(Modifier.height(17.dp))
                Text("ŞARJ YOLCULUĞUN\nKOLAYLAŞSIN", color = Color(0xFFE0FF55),
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, letterSpacing = 1.35.sp)
                Spacer(Modifier.height(5.dp))
                Text("Yolun enerjisi\nhep yanında.", color = Color.White,
                    style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, lineHeight = 42.sp,
                    modifier = Modifier.testTag("splash-headline"))
                Spacer(Modifier.height(8.dp))
                Text("Yakınındaki şarjı bul, istasyonunu seç, rotana devam et.",
                    color = Color.White.copy(alpha = .84f), style = MaterialTheme.typography.bodyLarge, lineHeight = 23.sp)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onContinue,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp).shadow(15.dp, RoundedCornerShape(22.dp),
                        ambientColor = Color(0x884D7020), spotColor = Color(0x884D7020)).testTag("splash-continue"),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VoltaviaElectricLime, contentColor = VoltaviaElectricInk),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        VoltaviaIcon(VoltaviaIconKind.Bolt, Color(0xFF19351E), size = 21.dp,
                            modifier = Modifier.graphicsLayer { scaleX = pulse; scaleY = pulse }, contentDescription = null)
                        Text(
                            if (enabled) "Keşfetmeye başla" else "Hazırlanıyor",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        VoltaviaIcon(VoltaviaIconKind.ChevronRight, Color(0xFF19351E), size = 19.dp, contentDescription = null)
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun EnergyPathMotif(page: Int) {
    when (page) {
        0 -> Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { node ->
                Surface(shape = CircleShape, color = VoltaviaElectricLime,
                    modifier = Modifier.size(if (node == 1) 9.dp else 6.dp)) { }
                if (node < 2) Box(Modifier.width(12.dp).height(2.dp).background(VoltaviaElectricLime.copy(alpha = .72f)))
            }
        }
        1 -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            VoltaviaIcon(VoltaviaIconKind.Bolt, VoltaviaElectricLime, size = 15.dp, contentDescription = null)
            Box(Modifier.width(11.dp).height(2.dp).background(VoltaviaElectricLime.copy(alpha = .72f)))
            VoltaviaIcon(VoltaviaIconKind.Car, Color.White, size = 16.dp, contentDescription = null)
        }
        else -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(VoltaviaElectricLime, Color(0xFF63D6C5), Color(0xFFB5A8FF)).forEachIndexed { index, tint ->
                Surface(shape = RoundedCornerShape(if (index == 1) 7.dp else 3.dp), color = tint,
                    modifier = Modifier.size(width = 8.dp, height = if (index == 1) 17.dp else 12.dp)) { }
            }
        }
    }
}

@Composable
fun VoltaviaOnboarding(onFinish: () -> Unit, onSkip: () -> Unit, onBackToSplash: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    PlatformSystemBars(background = Color(0xFF07130D), darkIcons = false)
    val steps = listOf(
        WelcomeStep("YOLUNU BUL", "Şarjı kolayca keşfet", "Haritada veya listede istasyonları ara; soket, güç, operatör ve mesafeye göre filtrele.", VoltaviaIconKind.MapPin, colors.primary),
        WelcomeStep("GÜVENLE PLANLA", "İhtiyacına uygun noktayı seç", "İstasyon detaylarını, veri kaynağını ve aracınla uyum bilgisini tek ekranda incele.", VoltaviaIconKind.Bolt, colors.secondary),
        WelcomeStep("KENDİNE GÖRE", "Aracını ve tercihlerini ayarla", "Araç profilini, görünümü ve keşif filtrelerini düzenle. Kaydedilen seçimlerin cihazında korunur.", VoltaviaIconKind.Car, colors.tertiary),
    )
    var index by rememberSaveable { mutableIntStateOf(0) }
    val reduceMotion = LocalVoltaviaReduceMotionEnabled.current
    val targetProgress = (index + 1) / steps.size.toFloat()
    val progress = if (reduceMotion) targetProgress else
        animateFloatAsState(targetProgress, tween(260), label = "onboarding-progress").value
    Box(Modifier.fillMaxSize().background(Color(0xFF07130D))) {
        Image(painter = painterResource(Res.drawable.voltavia_onboarding_hero),
            contentDescription = "Doğa içindeki şarj noktasında elektrikli araç",
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            0f to Color(0x3007130D), .34f to Color(0x0507130D), .53f to Color(0x2507130D), .72f to Color(0xC807130D), 1f to Color(0xF507130D),
        )))
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 24.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 54.dp), verticalAlignment = Alignment.CenterVertically) {
                if (index > 0) {
                    TextButton(onClick = { index-- }, modifier = Modifier.heightIn(min = 48.dp).testTag("onboarding-back"),
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("← Geri") }
                } else if (onBackToSplash != null) {
                    TextButton(onClick = onBackToSplash, modifier = Modifier.heightIn(min = 48.dp).testTag("onboarding-back-to-splash"),
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("← Geri") }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VoltaviaIcon(VoltaviaIconKind.Bolt, VoltaviaElectricLime, size = 22.dp, contentDescription = null)
                        Text("VOLTAVIA", color = Color.White, style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onSkip, modifier = Modifier.heightIn(min = 48.dp).testTag("onboarding-skip"),
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("Atla") }
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("onboarding-content-scroll"),
                verticalArrangement = Arrangement.Bottom,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 8.dp),
            ) {
                item(key = "onboarding-step") {
                    AnimatedContent(
                        targetState = index,
                        transitionSpec = {
                            if (reduceMotion) EnterTransition.None togetherWith ExitTransition.None
                            else fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        },
                        label = "onboarding-step",
                    ) { page ->
                        val current = steps[page]
                        Column(Modifier.fillMaxWidth()) {
                            Surface(shape = RoundedCornerShape(100.dp), color = Color(0x42FFFFFF),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .45f))) {
                                Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    EnergyPathMotif(page)
                                    Text("${listOf("KEŞFET", "KARŞILAŞTIR", "KİŞİSELLEŞTİR")[page]}  ·  ${page + 1} / ${steps.size}",
                                        color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                                }
                            }
                            Spacer(Modifier.height(19.dp))
                            Text(current.eyebrow, color = VoltaviaElectricLime, style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black, letterSpacing = 1.45.sp)
                            Spacer(Modifier.height(7.dp))
                            Text(current.title, color = Color.White, style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold, lineHeight = 39.sp,
                                modifier = Modifier.semantics { heading() }.testTag("onboarding-step-title"))
                            Spacer(Modifier.height(8.dp))
                            Text(current.description, color = Color.White.copy(alpha = .86f), style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 24.sp, modifier = Modifier.testTag("onboarding-step-description"))
                            Spacer(Modifier.height(17.dp))
                            OnboardingJourneyTrack(page)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth().testTag("onboarding-progress"), verticalAlignment = Alignment.CenterVertically) {
                repeat(steps.size) { segment ->
                    val segmentFill = (progress * steps.size - segment).coerceIn(0f, 1f)
                    Box(Modifier.weight(1f).padding(end = if (segment < steps.lastIndex) 7.dp else 0.dp)
                        .height(if (segment == index) 6.dp else 4.dp)) {
                        Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = .28f), RoundedCornerShape(100.dp)))
                        Box(Modifier.fillMaxWidth(segmentFill).fillMaxSize()
                            .background(VoltaviaElectricLime, RoundedCornerShape(100.dp)))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text("${index + 1} / ${steps.size}", color = Color.White.copy(alpha = .82f), style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(14.dp))
            Button(onClick = { if (index == steps.lastIndex) onFinish() else index++ },
                modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp).shadow(14.dp, RoundedCornerShape(22.dp),
                    ambientColor = Color(0x884D7020), spotColor = Color(0x884D7020)).testTag("onboarding-next"),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VoltaviaElectricLime, contentColor = VoltaviaElectricInk),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    VoltaviaIcon(VoltaviaIconKind.Bolt, VoltaviaElectricInk, size = 21.dp, contentDescription = null)
                    Text(if (index == steps.lastIndex) "Ana sayfaya geç" else "Devam et", fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                    VoltaviaIcon(VoltaviaIconKind.ChevronRight, Color(0xFF1B522A), size = 19.dp, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun OnboardingJourneyTrack(page: Int) {
    val labels = listOf("İSTASYONU BUL", "BİLGİYİ DOĞRULA", "TERCİHİ KAYDET")
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { item ->
                val selected = item <= page
                Surface(shape = CircleShape,
                    color = if (selected) VoltaviaElectricLime else Color.White.copy(alpha = .16f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) VoltaviaElectricLime else Color.White.copy(alpha = .36f)),
                    modifier = Modifier.size(25.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${item + 1}", color = if (selected) Color(0xFF183322) else Color.White.copy(alpha = .82f), style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold)
                    }
                }
                if (item < 2) Box(Modifier.weight(1f).height(2.dp)
                    .background(if (item < page) VoltaviaElectricLime else Color.White.copy(alpha = .36f)))
            }
        }
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            labels.forEachIndexed { item, label ->
                Text(label, modifier = Modifier.weight(1f), color = if (item == page) Color.White else Color.White.copy(alpha = .68f),
                    style = MaterialTheme.typography.labelSmall, fontWeight = if (item == page) FontWeight.Bold else FontWeight.Medium,
                    textAlign = when(item) { 0 -> TextAlign.Start; 2 -> TextAlign.End; else -> TextAlign.Center }, maxLines = 1)
            }
        }
    }
}

@Composable
private fun WelcomeStepIllustration(step: WelcomeStep, page: Int, height: androidx.compose.ui.unit.Dp, pulse: Float) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(32.dp), color = colors.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant.copy(alpha = .5f)),
        modifier = Modifier.fillMaxWidth().height(height)) {
        Box(Modifier.fillMaxSize()) {
            Image(painterResource(Res.drawable.voltavia_onboarding_hero),
                contentDescription = listOf("Şarj noktasına bağlı elektrikli araç", "Doğa içindeki şarj istasyonunda elektrikli araç", "Yola çıkmaya hazır elektrikli araç")[page],
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Surface(shape = RoundedCornerShape(100.dp), color = colors.surface.copy(alpha = .95f),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.onSurface.copy(alpha = .08f)),
                modifier = Modifier.align(Alignment.TopStart).padding(14.dp)) {
                Text(listOf("01  ·  KEŞFET", "02  ·  KARŞILAŞTIR", "03  ·  KİŞİSELLEŞTİR")[page],
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = colors.onSurface, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = .55.sp)
            }
            Surface(shape = RoundedCornerShape(20.dp), color = Color(0xEFFFFFFF),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .72f)),
                shadowElevation = 12.dp, modifier = Modifier.align(Alignment.BottomEnd).padding(15.dp)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = CircleShape, color = step.accent.copy(alpha = .16f), modifier = Modifier.size(31.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            VoltaviaIcon(step.icon, step.accent, size = 18.dp, contentDescription = null)
                        }
                    }
                    VoltaviaIcon(VoltaviaIconKind.Bolt, Color(0xFF397018), size = 19.dp,
                        modifier = Modifier.graphicsLayer { scaleX = pulse; scaleY = pulse }, contentDescription = null)
                    Text(listOf("ŞARJ NOKTALARINI BUL", "BİLGİLERİ KARŞILAŞTIR", "TERCİHLERİNİ SEÇ")[page],
                        color = Color(0xFF193322), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
