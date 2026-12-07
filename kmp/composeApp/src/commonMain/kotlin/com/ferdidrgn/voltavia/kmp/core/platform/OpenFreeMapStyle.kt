package com.ferdidrgn.voltavia.kmp.core.platform

/** OpenFreeMap's published light and dark basemap style URLs. */
fun openFreeMapStyleUrl(isDarkTheme: Boolean): String =
    if (isDarkTheme) {
        "https://tiles.openfreemap.org/styles/dark"
    } else {
        "https://tiles.openfreemap.org/styles/liberty"
    }
