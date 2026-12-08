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
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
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
    val energyPulse = if (reduceMotion) 1f else run {
        val transition = rememberInfiniteTransition(label = "onboarding-energy")
        val pulse by transition.animateFloat(
            0.88f,
            1f,
            infiniteRepeatable(tween(760), RepeatMode.Reverse),
            label = "onboarding-energy-pulse",
        )
        pulse
    }
    Box(Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(Color(0xFF173B26), Color(0xFF0D2519), Color(0xFF07130D))),
    )) {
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
                            WelcomeStepIllustration(current, page, height = 226.dp, pulse = energyPulse)
                            Spacer(Modifier.height(17.dp))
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
    val cardShape = when (page) {
        0 -> RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp, bottomEnd = 34.dp, bottomStart = 12.dp)
        1 -> RoundedCornerShape(topStart = 34.dp, topEnd = 12.dp, bottomEnd = 34.dp, bottomStart = 34.dp)
        else -> RoundedCornerShape(topStart = 12.dp, topEnd = 34.dp, bottomEnd = 34.dp, bottomStart = 34.dp)
    }
    when (page) {
        0 -> PhotoDiscoveryIllustration(step, height, pulse, cardShape)
        1 -> StationMapIllustration(step, height, pulse, cardShape)
        else -> VehiclePreferencesIllustration(step, height, pulse, cardShape)
    }
}

@Composable
private fun PhotoDiscoveryIllustration(
    step: WelcomeStep,
    height: androidx.compose.ui.unit.Dp,
    pulse: Float,
    shape: RoundedCornerShape,
) {
    Surface(
        shape = shape,
        color = Color(0xFF24362A),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .56f)),
        shadowElevation = 14.dp,
        modifier = Modifier.fillMaxWidth().height(height)
            .semantics { contentDescription = "Şarj noktasına bağlı elektrikli araç; istasyonları keşfet" },
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(Res.drawable.voltavia_onboarding_hero),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                0f to Color(0x1607130D), .48f to Color.Transparent, 1f to Color(0xB807130D),
            )))
            ArtEyebrow("01  ·  KEŞFET", Modifier.align(Alignment.TopStart).padding(14.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xEFFFFFFF),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .72f)),
                shadowElevation = 12.dp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconMedallion(step.icon, step.accent)
                    EnergyBolt(pulse)
                    Text("ŞARJ NOKTALARINI BUL", color = VoltaviaElectricInk,
                        style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StationMapIllustration(
    step: WelcomeStep,
    height: androidx.compose.ui.unit.Dp,
    pulse: Float,
    shape: RoundedCornerShape,
) {
    Surface(
        shape = shape,
        color = Color(0xFFDDEBDD),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .82f)),
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().height(height)
            .semantics { contentDescription = "İstasyon keşfi için örnek harita görünümü ve arama filtreleri" },
    ) {
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(size.width * .08f, size.height * .82f)
                    cubicTo(size.width * .24f, size.height * .68f, size.width * .29f, size.height * .42f, size.width * .48f, size.height * .45f)
                    cubicTo(size.width * .66f, size.height * .49f, size.width * .72f, size.height * .22f, size.width * .95f, size.height * .14f)
                }
                drawPath(path, Color(0xFF8EB59B).copy(alpha = .60f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 13.dp.toPx()))
                drawPath(path, Color(0xFFF7FBF2), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7.dp.toPx()))
                drawLine(Color(0xFFB7CFBE), Offset(size.width * .04f, size.height * .23f), Offset(size.width * .94f, size.height * .73f), strokeWidth = 2.dp.toPx())
                drawLine(Color(0xFFB7CFBE), Offset(size.width * .15f, size.height * .96f), Offset(size.width * .62f, size.height * .07f), strokeWidth = 2.dp.toPx())
                drawCircle(Color(0x4065B88B), radius = 34.dp.toPx(), center = Offset(size.width * .73f, size.height * .52f))
            }
            ArtEyebrow("02  ·  İSTASYONLAR", Modifier.align(Alignment.TopStart).padding(14.dp))
            Surface(
                shape = RoundedCornerShape(19.dp), color = Color(0xFFF9FCF6),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White), shadowElevation = 10.dp,
                modifier = Modifier.align(Alignment.BottomStart).padding(13.dp),
            ) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        IconMedallion(VoltaviaIconKind.MapPin, Color(0xFF26744D))
                        Text("HARİTADA KEŞFET", color = VoltaviaElectricInk,
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    Text("Soket  ·  Güç  ·  Operatör", color = Color(0xFF476454),
                        style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
                }
            }
            MapPinMarker(Modifier.align(Alignment.Center).offset(x = 80.dp, y = 4.dp), selected = true, pulse = pulse)
            MapPinMarker(Modifier.align(Alignment.TopEnd).padding(top = 70.dp, end = 65.dp), selected = false, pulse = 1f)
        }
    }
}

@Composable
private fun VehiclePreferencesIllustration(
    step: WelcomeStep,
    height: androidx.compose.ui.unit.Dp,
    pulse: Float,
    shape: RoundedCornerShape,
) {
    Surface(
        shape = shape,
        color = Color(0xFFE7EDE2),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .86f)),
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().height(height)
            .semantics { contentDescription = "Araç tercihini ve şarj soketi ayarlarını kişiselleştirme illüstrasyonu" },
    ) {
        Box(Modifier.fillMaxSize()) {
            Surface(
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomEnd = 26.dp, bottomStart = 8.dp),
                color = Color(0xFF173B2A),
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 17.dp).size(width = 154.dp, height = 138.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Surface(shape = CircleShape, color = Color(0xFF255840), modifier = Modifier.size(104.dp)) { }
                    VoltaviaIcon(VoltaviaIconKind.Car, Color(0xFFEAF5DF), size = 76.dp, contentDescription = null)
                    Surface(shape = CircleShape, color = VoltaviaElectricLime, modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).size(35.dp)) {
                        Box(contentAlignment = Alignment.Center) { EnergyBolt(pulse) }
                    }
                }
            }
            ArtEyebrow("03  ·  TERCİHLERİN", Modifier.align(Alignment.TopStart).padding(14.dp))
            Column(Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ARACINA GÖRE", color = VoltaviaElectricInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    PreferencePill("Soket", VoltaviaElectricLime)
                    PreferencePill("Görünüm", Color(0xFF69CBB5))
                }
            }
        }
    }
}

@Composable
private fun ArtEyebrow(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp, bottomEnd = 15.dp, bottomStart = 5.dp),
        color = Color(0xF5F8FAF2),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .8f)),
        shadowElevation = 4.dp,
    ) {
        Text(text, Modifier.padding(horizontal = 11.dp, vertical = 8.dp), color = VoltaviaElectricInk,
            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
    }
}

@Composable
private fun IconMedallion(kind: VoltaviaIconKind, tint: Color) {
    Surface(shape = CircleShape, color = tint.copy(alpha = .14f), modifier = Modifier.size(32.dp)) {
        Box(contentAlignment = Alignment.Center) { VoltaviaIcon(kind, tint, size = 18.dp, contentDescription = null) }
    }
}

@Composable
private fun EnergyBolt(pulse: Float) {
    VoltaviaIcon(
        VoltaviaIconKind.Bolt, Color(0xFF397018), size = 19.dp,
        modifier = Modifier.graphicsLayer { scaleX = pulse; scaleY = pulse }, contentDescription = null,
    )
}

@Composable
private fun MapPinMarker(modifier: Modifier, selected: Boolean, pulse: Float) {
    Surface(
        modifier = modifier.then(if (selected) Modifier.graphicsLayer { scaleX = pulse; scaleY = pulse } else Modifier)
            .size(if (selected) 42.dp else 34.dp),
        shape = CircleShape,
        color = if (selected) VoltaviaElectricLime else Color(0xFF28784F),
        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
        shadowElevation = if (selected) 9.dp else 5.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            VoltaviaIcon(VoltaviaIconKind.Bolt, if (selected) VoltaviaElectricInk else Color.White, size = 20.dp, contentDescription = null)
        }
    }
}

@Composable
private fun PreferencePill(text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 5.dp),
        color = Color(0xFFF9FCF6),
        border = androidx.compose.foundation.BorderStroke(1.dp, tint.copy(alpha = .65f)),
        shadowElevation = 3.dp,
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(shape = CircleShape, color = tint, modifier = Modifier.size(7.dp)) { }
            Text(text, color = VoltaviaElectricInk, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
