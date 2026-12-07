@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.ferdidrgn.voltavia.kmp

import androidx.compose.ui.window.ComposeViewport
import com.ferdidrgn.voltavia.kmp.core.data.VoltaviaSettingsRepository
import com.ferdidrgn.voltavia.kmp.core.data.createVoltaviaSettingsStore
import kotlinx.browser.document
import org.jetbrains.skiko.wasm.onWasmReady
import org.maplibre.compose.browser.installMaplibreCompose

fun main() {
    onWasmReady {
        installMaplibreCompose()
        ComposeViewport(document.body!!) {
            VoltaviaApp(VoltaviaSettingsRepository(createVoltaviaSettingsStore()))
        }
    }
}
