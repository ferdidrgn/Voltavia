package com.ferdidrgn.voltavia.kmp.core.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

/** The raw regulator response and the time this app fetched it; source publication time remains unknown. */
data class CachedEpdkResponse(val body: String, val fetchedAtEpochMillis: Long)

interface EpdkCatalogCache {
    suspend fun read(): CachedEpdkResponse?
    suspend fun write(response: CachedEpdkResponse)
}

object NoopEpdkCatalogCache : EpdkCatalogCache {
    override suspend fun read(): CachedEpdkResponse? = null
    override suspend fun write(response: CachedEpdkResponse) = Unit
}

/** File-backed snapshot cache. It is deliberately a replaceable blob, not a settings value or live-data claim. */
class OkioEpdkCatalogCache(
    private val path: Path,
    private val fileSystem: FileSystem,
) : EpdkCatalogCache {
    override suspend fun read(): CachedEpdkResponse? = withContext(Dispatchers.Default) {
        if (!fileSystem.exists(path)) return@withContext null
        val fileSize = fileSystem.metadata(path).size ?: error("EPDK önbellek boyutu okunamadı.")
        require(fileSize in 1..MAX_CACHE_FILE_BYTES) { "EPDK önbellek dosyası geçersiz boyutta." }
        val contents = fileSystem.read(path) { readUtf8() }
        val separator = contents.indexOf('\n')
        require(separator > 0) { "EPDK önbellek başlığı eksik." }
        val fetchedAt = contents.substring(0, separator).toLongOrNull()
            ?.takeIf { it > 0L }
            ?: error("EPDK önbellek zamanı geçersiz.")
        val body = contents.substring(separator + 1)
        require(body.isNotBlank() && body.encodeToByteArray().size <= MAX_RESPONSE_BYTES) {
            "EPDK önbellek içeriği boş veya sınırın üzerinde."
        }
        CachedEpdkResponse(body, fetchedAt)
    }

    override suspend fun write(response: CachedEpdkResponse) = withContext(Dispatchers.Default) {
        require(response.fetchedAtEpochMillis > 0L) { "EPDK önbellek zamanı geçersiz." }
        require(response.body.isNotBlank() && response.body.encodeToByteArray().size <= MAX_RESPONSE_BYTES) {
            "EPDK yanıtı önbellek sınırını aşıyor."
        }
        val parent = path.parent ?: error("EPDK önbellek yolu üst dizin içermiyor.")
        val temporaryPath = (path.toString() + ".tmp").toPath()
        fileSystem.createDirectories(parent)
        try {
            fileSystem.write(temporaryPath) {
                writeUtf8(response.fetchedAtEpochMillis.toString())
                writeByte('\n'.code)
                writeUtf8(response.body)
            }
            fileSystem.atomicMove(temporaryPath, path)
        } finally {
            if (fileSystem.exists(temporaryPath)) fileSystem.delete(temporaryPath)
        }
    }

    private companion object {
        const val MAX_RESPONSE_BYTES = 24L * 1024 * 1024
        const val MAX_CACHE_FILE_BYTES = MAX_RESPONSE_BYTES + 32
    }
}

expect fun createEpdkCatalogCache(platformContext: Any? = null): EpdkCatalogCache
