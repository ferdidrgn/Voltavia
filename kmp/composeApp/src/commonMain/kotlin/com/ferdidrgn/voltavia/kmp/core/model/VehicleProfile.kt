package com.ferdidrgn.voltavia.kmp.core.model

/** User-maintained vehicle inputs; values are not live telematics. */
data class VehicleProfile(
    val name: String,
    val batteryCapacityKwh: Int,
    val connector: String,
    val currentBatteryPercent: Int,
    val consumptionWhPerKm: Int = 180,
    val reservePercent: Int = 15,
    val catalogId: String = "custom",
)
