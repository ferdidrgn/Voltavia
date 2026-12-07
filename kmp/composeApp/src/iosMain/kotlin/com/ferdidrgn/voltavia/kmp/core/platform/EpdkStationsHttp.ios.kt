package com.ferdidrgn.voltavia.kmp.core.platform

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType

actual val supportsOnlineEpdkStations: Boolean = true

private val epdkClient = HttpClient(CIO) {
    expectSuccess = false
    install(HttpTimeout) {
        connectTimeoutMillis = 8_000
        requestTimeoutMillis = 20_000
        socketTimeoutMillis = 20_000
    }
}

actual suspend fun requestEpdkStations(): EpdkStationsHttpResponse {
    val response = epdkClient.request("https://apigateway.epdk.gov.tr/sarjIstasyonlari") {
        method = HttpMethod.Get
        accept(ContentType.Application.Json)
        contentType(ContentType.Application.Json)
        header(HttpHeaders.UserAgent, "Voltavia/0.1.0 (https://github.com/ferdidrgn/Voltavia)")
        setBody("{\"hizmetSekli\":\"HALKA_ACIK\"}")
    }
    val contentLength = response.headers[HttpHeaders.ContentLength]?.toLongOrNull()
    require(contentLength == null || contentLength <= 24 * 1024 * 1024) {
        "EPDK yanıtı izin verilen boyutu aşıyor."
    }
    val body = response.bodyAsText()
    require(body.encodeToByteArray().size <= 24 * 1024 * 1024) {
        "EPDK yanıtı izin verilen boyutu aşıyor."
    }
    return EpdkStationsHttpResponse(
        statusCode = response.status.value,
        body = body,
        retryAfterSeconds = response.headers[HttpHeaders.RetryAfter]?.toLongOrNull(),
    )
}
