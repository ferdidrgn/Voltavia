package com.ferdidrgn.voltavia.kmp.core.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual val supportsOnlineRoutePlanning: Boolean = true

actual suspend fun requestRouteHttp(url: String): RouteHttpResponse = suspendCancellableCoroutine { continuation ->
    val connection = (URL(url).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8_000
        readTimeout = 20_000
        setRequestProperty("User-Agent", ROUTE_USER_AGENT)
        setRequestProperty("Accept", "application/json")
        setRequestProperty("Referer", "https://github.com/ferdidrgn/Voltavia")
    }
    continuation.invokeOnCancellation { connection.disconnect() }
    try {
        Dispatchers.IO.dispatch(continuation.context) routeTask@{
            if (!continuation.isActive) {
                connection.disconnect()
                return@routeTask
            }
            try {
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
                        check(total <= MAX_ROUTE_RESPONSE_BYTES) { "Rota servisi yanıtı izin verilen boyutu aştı." }
                        output.write(buffer, 0, read)
                    }
                    output.toString(Charsets.UTF_8.name())
                }.orEmpty()
                continuation.resume(RouteHttpResponse(status, body))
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

private const val ROUTE_USER_AGENT = "Voltavia/0.1.0 (https://github.com/ferdidrgn/Voltavia)"
private const val MAX_ROUTE_RESPONSE_BYTES = 2 * 1024 * 1024
