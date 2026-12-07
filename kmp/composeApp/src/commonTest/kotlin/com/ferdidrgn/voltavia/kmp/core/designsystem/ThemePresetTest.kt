package com.ferdidrgn.voltavia.kmp.core.designsystem

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ThemePresetTest {
    @Test
    fun appTextMagnificationAddsToSystemScaleInsteadOfMultiplyingIt() {
        assertTrue(kotlin.math.abs(combineFontScales(2f, 1.3f) - 2.3f) < .001f)
        assertTrue(kotlin.math.abs(combineFontScales(2f, 1f) - 2f) < .001f)
        assertTrue(kotlin.math.abs(combineFontScales(1f, 1.3f) - 1.3f) < .001f)
    }

    @Test
    fun brightCustomAccentIsAdjustedForReadableTextOnLightSurface() {
        val scheme = ThemePreset.EnergyGlass.colorScheme(
            darkMode = false,
            accentOverride = Color(0xFFFFFF00),
        )

        assertTrue(contrastRatio(scheme.primary, scheme.surface, scheme.background) >= 4.5f)
    }

    @Test
    fun customAccentRemainsReadableOnDarkSurface() {
        val scheme = ThemePreset.EnergyGlass.colorScheme(
            darkMode = true,
            accentOverride = Color(0xFFFFF176),
        )

        assertTrue(contrastRatio(scheme.primary, scheme.surface, scheme.background) >= 4.5f)
    }

    @Test
    fun everyPalettePrimaryRemainsReadableInLightAndDarkModes() {
        ThemePreset.entries.forEach { preset ->
            listOf(false, true).forEach { darkMode ->
                val scheme = preset.colorScheme(darkMode = darkMode)
                assertTrue(
                    contrastRatio(scheme.primary, scheme.surface, scheme.background) >= 4.5f,
                    "${preset.name} primary must remain readable in ${if (darkMode) "dark" else "light"} mode",
                )
                assertTrue(
                    contrastRatio(scheme.onPrimary, scheme.primary) >= 4.5f,
                    "${preset.name} on-primary content must remain readable in ${if (darkMode) "dark" else "light"} mode",
                )
                listOf(
                    "onSurface/surface" to (scheme.onSurface to scheme.surface),
                    "onSurfaceVariant/surface" to (scheme.onSurfaceVariant to scheme.surface),
                    "onBackground/background" to (scheme.onBackground to scheme.background),
                    "onSecondary/secondary" to (scheme.onSecondary to scheme.secondary),
                    "onTertiary/tertiary" to (scheme.onTertiary to scheme.tertiary),
                    "onPrimaryContainer/primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
                    "onSecondaryContainer/secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
                    "onTertiaryContainer/tertiaryContainer" to (scheme.onTertiaryContainer to scheme.tertiaryContainer),
                    "onError/error" to (scheme.onError to scheme.error),
                ).forEach { (pairName, pair) ->
                    val backdrop = scheme.background.takeIf { pairName.endsWith("/surface") }
                    val ratio = contrastRatio(pair.first, pair.second, backdrop)
                    assertTrue(
                        ratio >= 4.5f,
                        "${preset.name} $pairName contrast must be at least 4.5:1 in ${if (darkMode) "dark" else "light"} mode, got $ratio",
                    )
                }
            }
        }
    }

    @Test
    fun everyPaletteKeepsItsIdentityAcrossAppearanceModes() {
        listOf(false, true).forEach { darkMode ->
            val backgrounds = ThemePreset.entries.map { it.colorScheme(darkMode).background }
            val surfaces = ThemePreset.entries.map { it.colorScheme(darkMode).surface }
            assertTrue(backgrounds.distinct().size == ThemePreset.entries.size, "Each palette needs a distinct canvas in ${if (darkMode) "dark" else "light"} mode")
            assertTrue(surfaces.distinct().size == ThemePreset.entries.size, "Each palette needs a distinct surface in ${if (darkMode) "dark" else "light"} mode")
        }
        ThemePreset.entries.forEach { preset ->
            assertNotEquals(preset.colorScheme(false).background, preset.colorScheme(true).background, "${preset.name} must have light and dark canvas colors")
            assertNotEquals(preset.colorScheme(false).surface, preset.colorScheme(true).surface, "${preset.name} must have light and dark surface colors")
        }
    }

    @Test
    fun customAccentChangesCanvasAndSurfaceAsWellAsPrimary() {
        val preset = ThemePreset.EnergyGlass
        val defaultScheme = preset.colorScheme(darkMode = false)
        val customScheme = preset.colorScheme(darkMode = false, accentOverride = Color(0xFFB52170))

        assertNotEquals(defaultScheme.background, customScheme.background)
        assertNotEquals(defaultScheme.surface, customScheme.surface)
        assertNotEquals(defaultScheme.primary, customScheme.primary)
        assertTrue(contrastRatio(customScheme.primary, customScheme.surface, customScheme.background) >= 4.5f)
        assertTrue(contrastRatio(customScheme.onPrimary, customScheme.primary) >= 4.5f)
    }

    @Test
    fun glassPresetsUseTranslucentSurfacesWhileSatinPresetsStayOpaque() {
        val glass = ThemePreset.EnergyGlass.colorScheme(darkMode = false)
        val satin = ThemePreset.Harbor.colorScheme(darkMode = false)

        assertTrue(glass.surface.alpha < 1f)
        assertTrue(satin.surface.alpha == 1f)
    }

    private fun contrastRatio(first: Color, second: Color, backdrop: Color? = null): Float =
        wcagContrastRatio(first, second, backdrop)
}
