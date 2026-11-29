package com.ferdidrgn.voltavia.kmp.core.platform

data class OverpassHttpResponse(
    val statusCode: Int,
    val body: String,
    val retryAfterSeconds: Long? = null,
)

/** Platform HTTP adapter. Targets without a consented location/network implementation fail explicitly. */
expect suspend fun requestOverpass(query: String): OverpassHttpResponse

expect fun currentEpochMillis(): Long
