package com.ferdidrgn.voltavia.kmp

import androidx.compose.ui.window.ComposeUIViewController
import com.ferdidrgn.voltavia.kmp.core.data.VoltaviaSettingsRepository
import com.ferdidrgn.voltavia.kmp.core.data.createVoltaviaSettingsStore
import com.ferdidrgn.voltavia.kmp.core.data.EpdkLiveStationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.data.createEpdkCatalogCache

fun MainViewController() = ComposeUIViewController {
    VoltaviaApp(
        settingsRepository = VoltaviaSettingsRepository(createVoltaviaSettingsStore()),
        stationRepository = EpdkLiveStationCatalogRepository(cache = createEpdkCatalogCache()),
    )
}
