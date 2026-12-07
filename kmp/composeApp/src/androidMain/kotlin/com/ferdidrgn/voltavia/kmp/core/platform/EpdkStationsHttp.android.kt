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
    val response = epdkClient.request(EPDK_PUBLIC_STATIONS_URL) {
        method = HttpMethod.Get
        accept(ContentType.Application.Json)
        contentType(ContentType.Application.Json)
        header(HttpHeaders.UserAgent, EPDK_USER_AGENT)
        setBody(EPDK_PUBLIC_STATIONS_REQUEST)
    }
    val contentLength = response.headers[HttpHeaders.ContentLength]?.toLongOrNull()
    require(contentLength == null || contentLength <= MAX_EPDK_RESPONSE_BYTES) {
        "EPDK yanıtı izin verilen boyutu aşıyor."
    }
    val body = response.bodyAsText()
    require(body.encodeToByteArray().size <= MAX_EPDK_RESPONSE_BYTES) {
        "EPDK yanıtı izin verilen boyutu aşıyor."
    }
    return EpdkStationsHttpResponse(
        statusCode = response.status.value,
        body = body,
        retryAfterSeconds = response.headers[HttpHeaders.RetryAfter]?.toLongOrNull(),
    )
}

private const val EPDK_PUBLIC_STATIONS_URL = "https://apigateway.epdk.gov.tr/sarjIstasyonlari"
private const val EPDK_PUBLIC_STATIONS_REQUEST = "{\"hizmetSekli\":\"HALKA_ACIK\"}"
private const val EPDK_USER_AGENT = "Voltavia/0.1.0 (https://github.com/ferdidrgn/Voltavia)"
private const val MAX_EPDK_RESPONSE_BYTES = 24 * 1024 * 1024
