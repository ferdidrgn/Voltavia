package com.ferdidrgn.voltavia.kmp.core.domain.vehicle

import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile

/** Conservative estimate from user-maintained inputs, not live vehicle telemetry. */
fun estimateUsableRangeKm(profile: VehicleProfile): Int {
    if (profile.batteryCapacityKwh <= 0 || profile.consumptionWhPerKm <= 0) return 0
    val currentBatteryPercent = profile.currentBatteryPercent.coerceIn(0, 100)
    val reservePercent = profile.reservePercent.coerceIn(0, 100)
    val usablePercent = (currentBatteryPercent - reservePercent).coerceAtLeast(0)
    val usableEnergyKwh = profile.batteryCapacityKwh * usablePercent / 100.0
    return (usableEnergyKwh * 1000.0 / profile.consumptionWhPerKm).toInt()
}
