package com.ferdidrgn.voltavia.kmp.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Applies theme-aware status and navigation bar icon contrast on each platform. */
@Composable
expect fun PlatformSystemBars(background: Color, darkIcons: Boolean)
