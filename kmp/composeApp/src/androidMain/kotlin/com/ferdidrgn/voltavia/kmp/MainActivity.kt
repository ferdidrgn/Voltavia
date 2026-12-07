package com.ferdidrgn.voltavia.kmp

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.os.Bundle
import com.ferdidrgn.voltavia.kmp.core.data.createVoltaviaSettingsStore
import com.ferdidrgn.voltavia.kmp.core.data.VoltaviaSettingsRepository
import com.ferdidrgn.voltavia.kmp.core.data.EpdkLiveStationCatalogRepository
import com.ferdidrgn.voltavia.kmp.core.data.createEpdkCatalogCache

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsRepository = VoltaviaSettingsRepository(createVoltaviaSettingsStore(applicationContext))
        val stationRepository = EpdkLiveStationCatalogRepository(
            cache = createEpdkCatalogCache(applicationContext),
        )
        setContent { VoltaviaApp(settingsRepository, stationRepository) }
    }
}
