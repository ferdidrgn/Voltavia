package com.ferdidrgn.voltavia.kmp.data

import com.ferdidrgn.voltavia.kmp.core.data.CachedEpdkResponse
import com.ferdidrgn.voltavia.kmp.core.data.OkioEpdkCatalogCache
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path.Companion.toPath

class OkioEpdkCatalogCacheTest {
    @Test
    fun writesAndRestoresResponseUsingAtomicFileReplacement() = runBlocking {
        val path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY.resolve(
            "voltavia-epdk-cache-${Random.nextLong().toString(16)}.cache",
        )
        val cache = OkioEpdkCatalogCache(path, FileSystem.SYSTEM)
        val recreatedCache = OkioEpdkCatalogCache(path, FileSystem.SYSTEM)
        val expected = CachedEpdkResponse(
            body = """{"data":[{"sarjIstasyonuNo":"one"}]}""",
            fetchedAtEpochMillis = 1_765_000_000_000L,
        )
        val refreshed = CachedEpdkResponse(
            body = """{"data":[{"sarjIstasyonuNo":"two"}]}""",
            fetchedAtEpochMillis = expected.fetchedAtEpochMillis + 1_000L,
        )
        try {
            cache.write(expected)
            assertEquals(expected, recreatedCache.read())
            cache.write(refreshed)
            assertEquals(refreshed, recreatedCache.read())
        } finally {
            if (FileSystem.SYSTEM.exists(path)) FileSystem.SYSTEM.delete(path)
            val temporary = (path.toString() + ".tmp").toPath()
            if (FileSystem.SYSTEM.exists(temporary)) FileSystem.SYSTEM.delete(temporary)
        }
    }
}
