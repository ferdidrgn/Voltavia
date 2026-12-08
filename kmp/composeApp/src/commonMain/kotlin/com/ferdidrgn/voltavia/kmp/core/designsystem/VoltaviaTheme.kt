@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ferdidrgn.voltavia.kmp.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Brand action colors used for Voltavia's primary energy and discovery actions. */
val VoltaviaElectricLime = Color(0xFFD8FF3F)
val VoltaviaElectricInk = Color(0xFF17251A)
val LocalVoltaviaReduceMotionEnabled = compositionLocalOf { false }

/** Voltavia's editorial type scale: confident headings, calm body copy, legible metrics. */
private val VoltaviaTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-1.1).sp),
    displayMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 39.sp, letterSpacing = (-.7).sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-.35).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 23.sp, lineHeight = 29.sp, letterSpacing = (-.2).sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = .05.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = .15.sp),
)

/** Softer editorial corners, with circular controls kept explicitly circular. */
private val VoltaviaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

/** Ready-to-use color palettes. The palette choice is not tied to a user's gender. */
enum class ThemePreset(
    val title: String,
    val swatch: Color,
    val isDark: Boolean,
    val isGlass: Boolean,
    private val lightBackgroundColor: Color,
    private val darkBackgroundColor: Color,
    private val lightSurfaceColor: Color,
    private val darkSurfaceColor: Color,
    private val lightElevatedSurfaceColor: Color,
    private val darkElevatedSurfaceColor: Color,
    private val primaryColor: Color,
    private val secondaryColor: Color,
    private val tertiaryColor: Color,
    private val lightTextColor: Color,
    private val darkTextColor: Color,
    private val lightMutedTextColor: Color,
    private val darkMutedTextColor: Color,
    private val lightOutlineColor: Color,
    private val darkOutlineColor: Color,
) {
    Harbor(
        "Orman", Color(0xFFB8F34A), true, false,
        Color(0xFFF2F1E7), Color(0xFF10231B), Color(0xFFFBFAF3), Color(0xFF172D24), Color(0xFFE7E9D9), Color(0xFF203A2E),
        Color(0xFF477A16), Color(0xFF087F70), Color(0xFF6B61A8),
        Color(0xFF15271F), Color(0xFFF2F5E9), Color(0xFF4B6054), Color(0xFFB9C8BC), Color(0xFFBFCABF), Color(0xFF365244),
    ),
    Rose(
        "Gül", Color(0xFFFA78C7), true, false,
        Color(0xFFFFF0EC), Color(0xFF281719), Color(0xFFFFF9F5), Color(0xFF342020), Color(0xFFF6E5DF), Color(0xFF422929),
        Color(0xFFB83E55), Color(0xFF8A5D89), Color(0xFF167D76),
        Color(0xFF30201F), Color(0xFFFFF2EC), Color(0xFF6C514D), Color(0xFFD3BDB6), Color(0xFFE3C8C0), Color(0xFF62423F),
    ),
    Violet(
        "Menekşe", Color(0xFFB28AFF), true, false,
        Color(0xFFF0EDF8), Color(0xFF1C192B), Color(0xFFFAF8FF), Color(0xFF262238), Color(0xFFE6E1F0), Color(0xFF322C48),
        Color(0xFF6552A0), Color(0xFF147D70), Color(0xFFAF496F),
        Color(0xFF252137), Color(0xFFF5F1FF), Color(0xFF5E586F), Color(0xFFC0B9D1), Color(0xFFD2CBE0), Color(0xFF49415F),
    ),
    Amber(
        "Kehribar", Color(0xFFFFC15C), true, false,
        Color(0xFFF8F0DF), Color(0xFF272015), Color(0xFFFFFAEF), Color(0xFF342A1C), Color(0xFFEFE3CC), Color(0xFF443724),
        Color(0xFF94620C), Color(0xFF147762), Color(0xFF92547E),
        Color(0xFF302719), Color(0xFFFFF7E8), Color(0xFF67583D), Color(0xFFCBBEAA), Color(0xFFE0D1B8), Color(0xFF534630),
    ),
    Glass(
        "Cam", Color(0xFF8CD83D), false, true,
        Color(0xFFEBF1E8), Color(0xFF11251D), Color(0xFFF6F9F2), Color(0xFF193329), Color(0xFFE8F0E4), Color(0xFF244235),
        Color(0xFF397018), Color(0xFF087A70), Color(0xFF6A62A0),
        Color(0xFF182A21), Color(0xFFF0F5EC), Color(0xFF4D6254), Color(0xFFB9C8BC), Color(0xFFC0D0C3), Color(0xFF385344),
    ),
    RoseGlass(
        "Gül cam", Color(0xFFB4518D), false, true,
        Color(0xFFF7E9E7), Color(0xFF2B191A), Color(0xFFFFF8F4), Color(0xFF392322), Color(0xFFF2E4E0), Color(0xFF49302E),
        Color(0xFFAD3D56), Color(0xFF725B9A), Color(0xFF277A70),
        Color(0xFF302120), Color(0xFFFFF2EC), Color(0xFF6B514D), Color(0xFFD2BCB6), Color(0xFFE3CBC4), Color(0xFF634440),
    ),
    VioletGlass(
        "Mor cam", Color(0xFF7556AA), false, true,
        Color(0xFFE6E1F1), Color(0xFF251F35), Color(0xFFF7F5FC), Color(0xFF302A43), Color(0xFFE9E4F4), Color(0xFF3A3450),
        Color(0xFF634D9A), Color(0xFF16766F), Color(0xFFAB476E),
        Color(0xFF252137), Color(0xFFF3F0FB), Color(0xFF5E586F), Color(0xFFC0B9D1), Color(0xFFD1CBE0), Color(0xFF48405F),
    ),
    EnergyGlass(
        "Enerji camı", Color(0xFF176B3B), false, true,
        Color(0xFFE8F1E7), Color(0xFF0D2119), Color(0xFFF5F9F1), Color(0xFF142D22), Color(0xFFE5EFE2), Color(0xFF1D392A),
        Color(0xFF397018), Color(0xFF087A70), Color(0xFF9A690F),
        Color(0xFF17291F), Color(0xFFEAF4E8), Color(0xFF4B6253), Color(0xFFB7CBBB), Color(0xFFB9CEBE), Color(0xFF365240),
    );

    fun colorScheme(darkMode: Boolean = isDark, accentOverride: Color? = null): ColorScheme {
        val accent = accentOverride ?: primaryColor
        val baseBackground = if (darkMode) darkBackgroundColor else lightBackgroundColor
        val baseSurface = if (darkMode) darkSurfaceColor else lightSurfaceColor
        val baseElevated = if (darkMode) darkElevatedSurfaceColor else lightElevatedSurfaceColor
        // A custom accent tints the full canvas and component surfaces as well as
        // buttons and selected controls, so it behaves like a theme customization.
        val background = accentOverride?.let { blend(baseBackground, it, if (darkMode) .12f else .16f) } ?: baseBackground
        val tintedSurface = accentOverride?.let { blend(baseSurface, it, if (darkMode) .07f else .08f) } ?: baseSurface
        val tintedElevated = accentOverride?.let { blend(baseElevated, it, if (darkMode) .10f else .13f) } ?: baseElevated
        // Glass presets let the canvas softly show through all Material surfaces,
        // so the preset changes the component treatment across every screen.
        // Keep content cards nearly opaque: strong translucency stacked across
        // nested surfaces reduces text clarity and produces uneven tone bands.
        // The glass palette keeps its glass character in the palette preview,
        // outlines and restrained tint instead of fogging text-bearing cards.
        val surface = if (isGlass) tintedSurface.copy(alpha = if (darkMode) .94f else .93f) else tintedSurface
        val elevated = if (isGlass) tintedElevated.copy(alpha = if (darkMode) .91f else .89f) else tintedElevated
        val renderedSurface = if (surface.alpha < 1f) blend(background, surface, surface.alpha) else surface
        // Light glass palettes are also selectable in dark mode. Their original
        // dark teal/purple accents disappear against a dark canvas, so lift only
        // those accents enough to keep links and selected controls readable.
        // Every primary token is used for text and small icons as well as fills.
        // Built-in dark palettes can be switched into light mode, where their
        // original vivid accents have too little contrast against pale surfaces.
        val primaryAccent = ensureContrast(accent, renderedSurface, minContrast = 4.5f)
        val tertiaryCandidate = if (accentOverride == null) {
            tertiaryColor
        } else {
            blend(if (darkMode) primaryAccent else accent, tertiaryColor, .38f)
        }
        val tertiaryAccent = ensureContrast(tertiaryCandidate, renderedSurface, minContrast = 4.5f)
        val foreground = if (darkMode) darkTextColor else lightTextColor
        val muted = if (darkMode) darkMutedTextColor else lightMutedTextColor
        return if (darkMode) {
            darkColorScheme(
                primary = primaryAccent,
                onPrimary = contentColorFor(primaryAccent),
                secondary = secondaryColor,
                onSecondary = contentColorFor(secondaryColor),
                tertiary = tertiaryAccent,
                onTertiary = contentColorFor(tertiaryAccent),
                background = background,
                surface = surface,
                surfaceVariant = elevated,
                primaryContainer = blend(tintedSurface, primaryAccent, .3f),
                onPrimaryContainer = foreground,
                secondaryContainer = blend(tintedSurface, secondaryColor, .28f),
                onSecondaryContainer = foreground,
                tertiaryContainer = blend(tintedSurface, tertiaryColor, .2f),
                onTertiaryContainer = foreground,
                onSurface = foreground,
                onBackground = foreground,
                onSurfaceVariant = muted,
                surfaceTint = accent,
                error = Color(0xFFFFB4AB),
                outline = darkOutlineColor,
            )
        } else {
            lightColorScheme(
                primary = primaryAccent,
                onPrimary = contentColorFor(primaryAccent),
                secondary = secondaryColor,
                onSecondary = contentColorFor(secondaryColor),
                tertiary = tertiaryAccent,
                onTertiary = contentColorFor(tertiaryAccent),
                background = background,
                surface = surface,
                surfaceVariant = elevated,
                primaryContainer = blend(tintedSurface, accent, .14f),
                onPrimaryContainer = foreground,
                secondaryContainer = blend(tintedSurface, secondaryColor, .12f),
                onSecondaryContainer = foreground,
                tertiaryContainer = blend(tintedSurface, tertiaryColor, .1f),
                onTertiaryContainer = foreground,
                onSurface = foreground,
                onBackground = foreground,
                onSurfaceVariant = muted,
                surfaceTint = accent,
                error = Color(0xFFBA1A1A),
                outline = lightOutlineColor,
            )
        }
    }

    private fun blend(base: Color, tint: Color, amount: Float) = Color(
        red = base.red + (tint.red - base.red) * amount,
        green = base.green + (tint.green - base.green) * amount,
        blue = base.blue + (tint.blue - base.blue) * amount,
        alpha = base.alpha,
    )

    /** Keeps user supplied accent colors readable when used for text and small icons on surfaces. */
    private fun ensureContrast(foreground: Color, background: Color, minContrast: Float): Color {
        if (contrastRatio(foreground, background) >= minContrast) return foreground
        val endpoint = if (contrastRatio(Color.Black, background) >= contrastRatio(Color.White, background)) {
            Color.Black
        } else {
            Color.White
        }
        var low = 0f
        var high = 1f
        repeat(18) {
            val amount = (low + high) / 2f
            if (contrastRatio(blend(foreground, endpoint, amount), background) >= minContrast) high = amount else low = amount
        }
        return blend(foreground, endpoint, high)
    }

    private fun contrastRatio(first: Color, second: Color): Float {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        return (lighter + .05f) / (darker + .05f)
    }

    /** Selects the higher-contrast foreground; the near-black token is not pure black. */
    private fun contentColorFor(color: Color): Color {
        val darkContent = Color(0xFF17121A)
        return if (contrastRatio(darkContent, color) >= contrastRatio(Color.White, color)) darkContent else Color.White
    }
}

/** WCAG relative contrast ratio after alpha compositing over the provided backdrop. */
fun wcagContrastRatio(foreground: Color, background: Color, backdrop: Color? = null): Float {
    val renderedBackground = backdrop?.let { composite(background, it) } ?: background
    val renderedForeground = composite(foreground, renderedBackground)
    val lighter = maxOf(renderedForeground.luminance(), renderedBackground.luminance())
    val darker = minOf(renderedForeground.luminance(), renderedBackground.luminance())
    return (lighter + .05f) / (darker + .05f)
}

private fun composite(foreground: Color, background: Color): Color {
    val alpha = foreground.alpha
    if (alpha >= 1f) return foreground
    return Color(
        red = foreground.red * alpha + background.red * (1f - alpha),
        green = foreground.green * alpha + background.green * (1f - alpha),
        blue = foreground.blue * alpha + background.blue * (1f - alpha),
        alpha = 1f,
    )
}

@Composable
@OptIn(kotlin.ExperimentalStdlibApi::class)
fun VoltaviaTheme(
    preset: ThemePreset = ThemePreset.EnergyGlass,
    darkMode: Boolean = preset.isDark,
    accentOverride: Color? = null,
    textScale: Float = 1f,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val safeTextScale = textScale.coerceIn(1f, 1.3f)
    CompositionLocalProvider(
        // The app preference is an extra magnification above Android's
        // accessibility setting. Multiplication made 200% system text and
        // the app's 130% preset jump to 260%, which is too aggressive on a
        // narrow screen. Add the app's 0–30% increment instead, while keeping
        // the system scale intact when the app preference is Standard.
        LocalDensity provides Density(density.density, combineFontScales(density.fontScale, safeTextScale)),
        LocalVoltaviaReduceMotionEnabled provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = preset.colorScheme(darkMode, accentOverride),
            typography = VoltaviaTypography,
            shapes = VoltaviaShapes,
            content = content,
        )
    }
}

/** Adds the app's optional text-size increment without multiplying system accessibility scale. */
fun combineFontScales(systemFontScale: Float, appFontScale: Float): Float =
    systemFontScale + (appFontScale.coerceIn(1f, 1.3f) - 1f)

/** Shared raised card surface for dashboard and feature content. */
@Composable
fun VoltaviaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    shape: Shape = RoundedCornerShape(24.dp),
    preserveContainerAlpha: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Keep the selected surface token intact so Glass preset settings affect
    // every shared card. Opaque presets already provide opaque surface colors.
    val cardContainerColor = if (preserveContainerAlpha) containerColor else containerColor.copy(alpha = 1f)
    val colors = CardDefaults.cardColors(
        containerColor = cardContainerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .46f))
    val elevation = CardDefaults.cardElevation(
        defaultElevation = 4.dp,
        pressedElevation = 2.dp,
        focusedElevation = 5.dp,
        hoveredElevation = 5.dp,
        draggedElevation = 7.dp,
        disabledElevation = 1.dp,
    )

    if (onClick == null) {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border,
            content = content,
        )
    } else {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border,
            content = content,
        )
    }
}

/** Palette choices show a live, token-backed miniature of the actual app surface. */
@Composable
fun ThemePresetPicker(
    selected: ThemePreset,
    darkMode: Boolean,
    accentOverride: Color?,
    onSelected: (ThemePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val oneColumn = LocalDensity.current.fontScale >= 1.25f || maxWidth < 350.dp
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemePreset.entries.chunked(if (oneColumn) 1 else 2).forEach { rowPresets ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowPresets.forEach { preset ->
                        ThemePresetCard(
                            preset = preset,
                            selected = preset == selected,
                            colors = preset.colorScheme(
                                darkMode = darkMode,
                                accentOverride = accentOverride.takeIf { preset == selected },
                            ),
                            darkMode = darkMode,
                            onClick = { onSelected(preset) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowPresets.size == 1 && !oneColumn) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemePresetCard(
    preset: ThemePreset,
    selected: Boolean,
    colors: ColorScheme,
    darkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 136.dp)
            .testTag("theme-preset-${preset.name.lowercase()}")
            .semantics(mergeDescendants = true) {
            this.selected = selected
            contentDescription = buildString {
                append(preset.title)
                append(" · ${if (darkMode) "koyu" else "açık"} görünüm")
                append(if (preset.isGlass) " · cam yüzeyler" else " · saten yüzeyler")
                append(if (selected) " · seçili" else " · temayı uygula")
            }
        },
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        contentColor = colors.onSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outline.copy(alpha = .72f)),
        shadowElevation = if (selected) 5.dp else 2.dp,
    ) {
        Column(
            Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier.fillMaxWidth().height(58.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.horizontalGradient(listOf(colors.background, colors.primary.copy(alpha = .16f), colors.tertiary.copy(alpha = .18f)))),
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    listOf(colors.primary, colors.secondary, colors.tertiary).forEach { tokenColor ->
                        Surface(
                            color = tokenColor,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.weight(1f).height(34.dp),
                            border = BorderStroke(1.dp, colors.onSurface.copy(alpha = .10f)),
                        ) {}
                    }
                }
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(preset.title, color = colors.onSurface, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(
                        "${if (darkMode) "Koyu" else "Açık"} · ${if (preset.isGlass) "cam" else "saten"}",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }
                if (selected) {
                    Surface(color = colors.primary, shape = CircleShape, modifier = Modifier.size(24.dp)) {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Text("✓", color = colors.onPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/** A layered surface for small overlays on top of map or image content. */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    VoltaviaCard(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .96f),
        shape = RoundedCornerShape(20.dp),
        preserveContainerAlpha = true,
    ) {
        Box(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            content()
        }
    }
}
