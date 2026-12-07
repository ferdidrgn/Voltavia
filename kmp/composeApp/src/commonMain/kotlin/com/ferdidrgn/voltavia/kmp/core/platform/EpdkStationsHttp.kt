package com.ferdidrgn.voltavia.kmp.core.platform

data class EpdkStationsHttpResponse(
    val statusCode: Int,
    val body: String,
    val retryAfterSeconds: Long? = null,
)

/** The EPDK public-station gateway requires a JSON body even though its method is GET. */
expect val supportsOnlineEpdkStations: Boolean

expect suspend fun requestEpdkStations(): EpdkStationsHttpResponse
