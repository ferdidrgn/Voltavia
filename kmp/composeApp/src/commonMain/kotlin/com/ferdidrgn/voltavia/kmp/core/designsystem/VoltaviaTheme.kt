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
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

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
        Color(0xFFEFF6EB), Color(0xFF07140D), Color(0xFFF8FCF6), Color(0xFF0D1D13), Color(0xFFE6EFE1), Color(0xFF14291B),
        Color(0xFFB8F34A), Color(0xFF43DE86), Color(0xFF68D8F2),
        Color(0xFF1A2A1D), Color(0xFFF1F8EE), Color(0xFF506653), Color(0xFFB0C2AA), Color(0xFFBECDB9), Color(0xFF294A34),
    ),
    Rose(
        "Gül", Color(0xFFFA78C7), true, false,
        Color(0xFFFBF0F7), Color(0xFF130B18), Color(0xFFFFF8FC), Color(0xFF21142A), Color(0xFFF3E7EF), Color(0xFF2B1B36),
        Color(0xFFFA78C7), Color(0xFFD6A0FF), Color(0xFF68D8F2),
        Color(0xFF291B2C), Color(0xFFFFF5FC), Color(0xFF625366), Color(0xFFC5B4C6), Color(0xFFE0CBD8), Color(0xFF49354F),
    ),
    Violet(
        "Menekşe", Color(0xFFB28AFF), true, false,
        Color(0xFFF3F0FA), Color(0xFF100C19), Color(0xFFFCFAFF), Color(0xFF1D1729), Color(0xFFE9E4F2), Color(0xFF292039),
        Color(0xFFB28AFF), Color(0xFF79DCC4), Color(0xFFFF86C8),
        Color(0xFF241D32), Color(0xFFF6F2FF), Color(0xFF5F586D), Color(0xFFB8B0C8), Color(0xFFD1C9DE), Color(0xFF403653),
    ),
    Amber(
        "Kehribar", Color(0xFFFFC15C), true, false,
        Color(0xFFFFF6E8), Color(0xFF171108), Color(0xFFFFFBF2), Color(0xFF261D10), Color(0xFFF2E8D7), Color(0xFF342818),
        Color(0xFFFFC15C), Color(0xFF9FE0C3), Color(0xFF68D8F2),
        Color(0xFF332713), Color(0xFFFFF8EB), Color(0xFF685838), Color(0xFFC8B99E), Color(0xFFE3D4B7), Color(0xFF51432B),
    ),
    Glass(
        "Cam", Color(0xFF8CD83D), false, true,
        Color(0xFFF0ECF6), Color(0xFF17151E), Color(0xFFFFFCF6), Color(0xFF211F2A), Color(0xFFFFFFFF), Color(0xFF2D2938),
        Color(0xFF176B3B), Color(0xFF087F90), Color(0xFFAD367D),
        Color(0xFF1E1A24), Color(0xFFF4F0F7), Color(0xFF5E5865), Color(0xFFCAC3D1), Color(0xFFD9D1E2), Color(0xFF4E465D),
    ),
    RoseGlass(
        "Gül cam", Color(0xFFB4518D), false, true,
        Color(0xFFF0DCE8), Color(0xFF21151E), Color(0xFFFFF5FA), Color(0xFF2C1D29), Color(0xFFFFFFFF), Color(0xFF3A2735),
        Color(0xFFA63D7D), Color(0xFF6E6BAA), Color(0xFF438C51),
        Color(0xFF281822), Color(0xFFFFF3F9), Color(0xFF75616C), Color(0xFFD7C4D1), Color(0xFFE5D7DF), Color(0xFF58404E),
    ),
    VioletGlass(
        "Mor cam", Color(0xFF7556AA), false, true,
        Color(0xFFE2DCF0), Color(0xFF191522), Color(0xFFF8F5FF), Color(0xFF241E31), Color(0xFFFFFFFF), Color(0xFF322940),
        Color(0xFF68459E), Color(0xFF437F79), Color(0xFFE65B9F),
        Color(0xFF211A2A), Color(0xFFF4EEFF), Color(0xFF6A6275), Color(0xFFC9BEDA), Color(0xFFDDD7E7), Color(0xFF4B405F),
    ),
    EnergyGlass(
        "Enerji camı", Color(0xFF176B3B), false, true,
        Color(0xFFF0F8F1), Color(0xFF0A1810), Color(0xFFFBFFFC), Color(0xFF112219), Color(0xFFE8F3EA), Color(0xFF193224),
        Color(0xFF176B3B), Color(0xFF0B6963), Color(0xFFD98932),
        Color(0xFF173425), Color(0xFFE9F4E9), Color(0xFF4B6253), Color(0xFFB6CBB8), Color(0xFFB8CDBB), Color(0xFF375240),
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
        val surface = if (isGlass) tintedSurface.copy(alpha = .97f) else tintedSurface
        val elevated = if (isGlass) tintedElevated.copy(alpha = .94f) else tintedElevated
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
    ) {
        MaterialTheme(colorScheme = preset.colorScheme(darkMode, accentOverride), content = content)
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
    shape: Shape = RoundedCornerShape(22.dp),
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
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .38f))
    val elevation = CardDefaults.cardElevation(
        defaultElevation = 3.dp,
        pressedElevation = 1.dp,
        focusedElevation = 4.dp,
        hoveredElevation = 4.dp,
        draggedElevation = 6.dp,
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
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        contentColor = colors.onSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outline.copy(alpha = .72f)),
        shadowElevation = if (selected) 4.dp else 1.dp,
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
