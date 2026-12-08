package com.ferdidrgn.voltavia.kmp.core.model

/** User-entered local note. It must never be presented as an operator-confirmed session. */
data class ManualChargeEntry(
    val id: String,
    /** User-entered ISO date (yyyy-MM-dd), intentionally stored without timezone conversion. */
    val dateIso: String,
    val energyKwh: Double,
    val costTry: Double? = null,
    val location: String? = null,
    val note: String? = null,
)
