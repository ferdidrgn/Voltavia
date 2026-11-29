package com.ferdidrgn.voltavia.kmp.core.platform

actual suspend fun requestOverpass(query: String): OverpassHttpResponse =
    OverpassHttpResponse(501, "Web için yakındaki topluluk istasyonu servisi yapılandırılmadı.")

actual fun currentEpochMillis(): Long = kotlin.time.Clock.System.now().toEpochMilliseconds()
