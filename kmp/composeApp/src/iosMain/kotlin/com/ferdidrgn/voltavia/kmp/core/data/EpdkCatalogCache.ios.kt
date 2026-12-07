package com.ferdidrgn.voltavia.kmp.core.data

import kotlinx.cinterop.ExperimentalForeignApi
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual fun createEpdkCatalogCache(platformContext: Any?): EpdkCatalogCache {
    val caches = NSFileManager.defaultManager.URLForDirectory(
        directory = NSCachesDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )?.path ?: error("iOS uygulama önbellek dizinine erişilemedi.")
    return OkioEpdkCatalogCache("$caches/$CACHE_FILE_NAME".toPath(), FileSystem.SYSTEM)
}

private const val CACHE_FILE_NAME = "epdk-public-stations-v1.cache"
