package com.ferdidrgn.voltavia.kmp.core.platform

import kotlin.test.Test
import kotlin.test.assertEquals

class OpenFreeMapStyleTest {
    @Test
    fun usesDarkBasemapWhenDarkThemeIsSelected() {
        assertEquals("https://tiles.openfreemap.org/styles/dark", openFreeMapStyleUrl(isDarkTheme = true))
    }

    @Test
    fun usesLibertyBasemapWhenLightThemeIsSelected() {
        assertEquals("https://tiles.openfreemap.org/styles/liberty", openFreeMapStyleUrl(isDarkTheme = false))
    }
}
