package com.ferdidrgn.voltavia.kmp.core.domain.route

import com.ferdidrgn.voltavia.kmp.core.model.VehicleProfile

/** Energy-only estimate for a user-supplied distance; it does not claim a road route or live range. */
data class RouteEnergyEstimate(
    val energyNeededKwh: Double,
    val arrivalBatteryPercent: Int,
    val reserveMet: Boolean,
)

fun estimateRouteEnergy(distanceKm: Double, vehicle: VehicleProfile): RouteEnergyEstimate? {
    if (!distanceKm.isFinite() || distanceKm <= 0 || vehicle.batteryCapacityKwh <= 0 || vehicle.consumptionWhPerKm <= 0) return null
    val energy = distanceKm * vehicle.consumptionWhPerKm / 1000.0
    val currentBatteryPercent = vehicle.currentBatteryPercent.coerceIn(0, 100)
    val reservePercent = vehicle.reservePercent.coerceIn(0, 100)
    val startingEnergy = vehicle.batteryCapacityKwh * currentBatteryPercent / 100.0
    val remainingEnergy = startingEnergy - energy
    val arrivalPercent = ((remainingEnergy / vehicle.batteryCapacityKwh) * 100.0)
        .toInt()
        .coerceIn(0, 100)
    return RouteEnergyEstimate(
        energyNeededKwh = energy,
        arrivalBatteryPercent = arrivalPercent,
        reserveMet = remainingEnergy >= vehicle.batteryCapacityKwh * reservePercent / 100.0,
    )
}
