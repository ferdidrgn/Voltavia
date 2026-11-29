package com.ferdidrgn.voltavia.kmp.core.data

import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation

/** All values below are fabricated UI fixtures, not real charging locations or live data. */
object DemoStations {
    val all: List<ChargingStation> = listOf(
        ChargingStation(
            id = "demo-kadikoy-01",
            name = "Kadıköy demo noktası",
            operatorName = "Demo operatör",
            address = "Örnek adres · gerçek istasyon değil",
            distanceKm = 1.2,
            connectors = listOf("CCS2", "Type 2"),
            powerKw = 180.0,
            availability = AvailabilityStatus.Unknown,
            sourceLabel = "Demo veri · canlı değil",
            updatedAtLabel = "Güncelleme zamanı bilinmiyor",
            latitude = 40.9903,
            longitude = 29.0292,
        ),
        ChargingStation(
            id = "demo-besiktas-02",
            name = "Beşiktaş demo noktası",
            operatorName = "Demo operatör",
            address = "Örnek adres · gerçek istasyon değil",
            distanceKm = 3.8,
            connectors = listOf("CCS2", "CHAdeMO"),
            powerKw = 120.0,
            availability = AvailabilityStatus.Unknown,
            sourceLabel = "Demo veri · canlı değil",
            updatedAtLabel = "Güncelleme zamanı bilinmiyor",
            latitude = 41.0438,
            longitude = 29.0094,
        ),
        ChargingStation(
            id = "demo-uskudar-03",
            name = "Üsküdar demo noktası",
            operatorName = "Demo operatör",
            address = "Örnek adres · gerçek istasyon değil",
            distanceKm = 5.1,
            connectors = listOf("Type 2"),
            powerKw = 22.0,
            availability = AvailabilityStatus.Unknown,
            sourceLabel = "Demo veri · canlı değil",
            updatedAtLabel = "Güncelleme zamanı bilinmiyor",
            latitude = 41.0255,
            longitude = 29.0153,
        ),
        ChargingStation(
            id = "demo-atasehir-04",
            name = "Ataşehir demo noktası",
            operatorName = "Demo operatör",
            address = "Örnek adres · gerçek istasyon değil",
            distanceKm = 8.4,
            connectors = listOf("CCS2", "GB/T"),
            powerKw = 240.0,
            availability = AvailabilityStatus.Unknown,
            sourceLabel = "Demo veri · canlı değil",
            updatedAtLabel = "Güncelleme zamanı bilinmiyor",
            latitude = 40.9926,
            longitude = 29.1244,
        ),
    )
}
