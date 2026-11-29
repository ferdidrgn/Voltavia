package com.ferdidrgn.voltavia.kmp.core.platform

actual val supportsOnlineRoutePlanning: Boolean = false

actual suspend fun requestRouteHttp(url: String): RouteHttpResponse = throw RoutingPlatformUnavailableException()
