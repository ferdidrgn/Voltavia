package com.ferdidrgn.voltavia.kmp.core.platform

import android.app.Activity
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

@Composable
actual fun PlatformSystemBars(background: Color, darkIcons: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        window.statusBarColor = background.toArgb()
        window.navigationBarColor = background.toArgb()
        val lightIconFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        val requestedFlags = if (darkIcons) lightIconFlags else 0
        window.decorView.systemUiVisibility =
            (window.decorView.systemUiVisibility and lightIconFlags.inv()) or requestedFlags
    }
}
