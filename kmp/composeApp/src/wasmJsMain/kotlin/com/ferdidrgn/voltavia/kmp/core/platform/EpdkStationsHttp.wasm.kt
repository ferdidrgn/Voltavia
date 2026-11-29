package com.ferdidrgn.voltavia.kmp.core.platform

actual val supportsOnlineEpdkStations: Boolean = false

actual suspend fun requestEpdkStations(): EpdkStationsHttpResponse =
    throw UnsupportedOperationException("EPDK canlı sorgusu bu tarayıcı hedefinde etkin değil.")
