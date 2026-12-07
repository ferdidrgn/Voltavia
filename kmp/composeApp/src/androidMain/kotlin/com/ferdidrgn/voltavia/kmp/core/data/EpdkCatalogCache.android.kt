package com.ferdidrgn.voltavia.kmp.core.data

import android.content.Context
import okio.FileSystem
import okio.Path.Companion.toPath

actual fun createEpdkCatalogCache(platformContext: Any?): EpdkCatalogCache {
    val context = requireNotNull(platformContext as? Context) { "Android Context is required for the EPDK catalog cache." }
    return OkioEpdkCatalogCache(context.cacheDir.resolve(CACHE_FILE_NAME).absolutePath.toPath(), FileSystem.SYSTEM)
}

private const val CACHE_FILE_NAME = "epdk-public-stations-v1.cache"
