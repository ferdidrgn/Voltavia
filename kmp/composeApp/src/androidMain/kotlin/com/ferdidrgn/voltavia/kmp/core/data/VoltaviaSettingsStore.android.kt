package com.ferdidrgn.voltavia.kmp.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import okio.FileSystem
import okio.Path.Companion.toPath

private var settingsDataStore: DataStore<Preferences>? = null

actual fun createVoltaviaSettingsStore(platformContext: Any?): DataStore<Preferences> {
    settingsDataStore?.let { return it }
    val context = requireNotNull(platformContext as? Context) { "Android Context is required for Voltavia DataStore." }
    return createSettingsStore(
        OkioStorage(
            fileSystem = FileSystem.SYSTEM,
            serializer = PreferencesSerializer,
            producePath = { context.filesDir.resolve(voltaviaSettingsFileName).absolutePath.toPath() },
        ),
    ).also { settingsDataStore = it }
}
