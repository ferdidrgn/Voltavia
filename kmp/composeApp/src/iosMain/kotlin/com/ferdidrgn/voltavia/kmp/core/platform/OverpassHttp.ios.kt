package com.ferdidrgn.voltavia.kmp.core.platform

actual suspend fun requestOverpass(query: String): OverpassHttpResponse =
    OverpassHttpResponse(501, "iOS için yakındaki topluluk istasyonu servisi yapılandırılmadı.")

actual fun currentEpochMillis(): Long = (platform.Foundation.NSDate().timeIntervalSince1970 * 1_000).toLong()
