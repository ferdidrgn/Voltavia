package com.ferdidrgn.voltavia.kmp.core.platform

data class RouteHttpResponse(val statusCode: Int, val body: String)

class RoutingPlatformUnavailableException : Exception()

expect val supportsOnlineRoutePlanning: Boolean

expect suspend fun requestRouteHttp(url: String): RouteHttpResponse
