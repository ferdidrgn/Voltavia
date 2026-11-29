package com.ferdidrgn.voltavia.kmp.core.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual suspend fun requestOverpass(query: String): OverpassHttpResponse = suspendCancellableCoroutine { continuation ->
    val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 8_000
        readTimeout = 18_000
        doOutput = true
        setRequestProperty("User-Agent", "Voltavia/0.1.0 (https://github.com/ferdidrgn/Voltavia)")
        setRequestProperty("Content-Type", "text/plain; charset=utf-8")
        setRequestProperty("Accept", "application/json")
    }
    continuation.invokeOnCancellation { connection.disconnect() }
    try {
        Dispatchers.IO.dispatch(continuation.context) ioTask@{
            if (!continuation.isActive) {
                connection.disconnect()
                return@ioTask
            }
            try {
                connection.outputStream.use { output -> output.write(query.toByteArray(Charsets.UTF_8)) }
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8_192)
                    var total = 0
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        check(total <= MAX_RESPONSE_BYTES) { "Overpass yanıtı izin verilen boyutu aştı." }
                        output.write(buffer, 0, read)
                    }
                    output.toString(Charsets.UTF_8.name())
                }.orEmpty()
                continuation.resume(
                    OverpassHttpResponse(
                        statusCode = status,
                        body = body,
                        retryAfterSeconds = connection.getHeaderField("Retry-After")?.toLongOrNull(),
                    ),
                )
            } catch (failure: Exception) {
                continuation.resumeWithException(failure)
            } finally {
                connection.disconnect()
            }
        }
    } catch (failure: Exception) {
        connection.disconnect()
        continuation.resumeWithException(failure)
    }
}

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

private const val ENDPOINT = "https://overpass-api.de/api/interpreter"
private const val MAX_RESPONSE_BYTES = 4 * 1024 * 1024
