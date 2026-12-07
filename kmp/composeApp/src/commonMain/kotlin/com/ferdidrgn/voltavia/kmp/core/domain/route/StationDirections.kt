package com.ferdidrgn.voltavia.kmp.core.domain.route

/** Build a cross-platform Google Maps directions URL for a known WGS84 point. */
fun googleMapsDirectionsUrl(latitude: Double?, longitude: Double?): String? {
    val lat = latitude ?: return null
    val lon = longitude ?: return null
    if (!lat.isFinite() || lat !in -90.0..90.0 || !lon.isFinite() || lon !in -180.0..180.0) {
        return null
    }
    return "https://www.google.com/maps/dir/?api=1&destination=${lat}%2C${lon}&travelmode=driving"
}
