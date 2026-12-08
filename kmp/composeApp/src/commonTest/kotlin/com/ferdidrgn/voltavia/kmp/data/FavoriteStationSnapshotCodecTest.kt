package com.ferdidrgn.voltavia.kmp.data

import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.FavoriteStationSnapshot
import com.ferdidrgn.voltavia.kmp.core.model.DataConfidence
import com.ferdidrgn.voltavia.kmp.core.data.FavoriteStationSnapshotCodec
import com.ferdidrgn.voltavia.kmp.core.data.shouldRejectDamagedFavoriteSnapshotWrite
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FavoriteStationSnapshotCodecTest {
    @Test
    fun snapshotRoundTripsWithoutLiveAvailabilityOrTariff() {
        val saved = sample()

        val decoded = FavoriteStationSnapshotCodec.decode(FavoriteStationSnapshotCodec.encode(listOf(saved))).single()
        val station = decoded.asStation()

        assertEquals(saved, decoded)
        assertEquals(AvailabilityStatus.Unknown, station.availability)
        assertNull(station.pricePerKwh)
        assertTrue(station.sourceLabel.contains("çevrimdışı"))
        assertTrue(station.updatedAtLabel.contains("doğrulanmıyor"))
        assertEquals(DataConfidence.CommunityReported, station.connectorsFact?.confidence)
        assertEquals(DataConfidence.CommunityReported, station.powerFact?.confidence)
        assertNull(station.connectorsFact?.updatedAtEpochMillis)
        assertNull(station.powerFact?.updatedAtEpochMillis)
    }

    @Test
    fun unsupportedOrCorruptCacheIsReadableAsEmptyButStrictMutationFailsClosed() {
        val unsupported = """{"schemaVersion":2,"stations":[]}"""
        val invalidCoordinate = """{"schemaVersion":1,"stations":[{"id":"osm:node:1","name":"A","operatorName":"","address":"","connectors":[],"latitude":91,"longitude":29,"capturedAtEpochMillis":42}]}"""

        assertTrue(FavoriteStationSnapshotCodec.decode(unsupported).isEmpty())
        assertNull(FavoriteStationSnapshotCodec.decodeForUpdate(unsupported))
        assertTrue(FavoriteStationSnapshotCodec.decode(invalidCoordinate).isEmpty())
        assertNull(FavoriteStationSnapshotCodec.decodeForUpdate(invalidCoordinate))
    }

    @Test
    fun encodeRejectsAnOversizedFavoriteSnapshotCollection() {
        val snapshots = (1..301).map { sample(id = "osm:node:$it") }

        assertFalse(runCatching { FavoriteStationSnapshotCodec.encode(snapshots) }.isSuccess)
    }

    @Test
    fun encodeRejectsInvalidIdentityCoordinatesAndTimestamp() {
        assertFalse(runCatching { FavoriteStationSnapshotCodec.encode(listOf(sample().copy(id = "epdk:1"))) }.isSuccess)
        assertFalse(runCatching { FavoriteStationSnapshotCodec.encode(listOf(sample().copy(latitude = Double.NaN))) }.isSuccess)
        assertFalse(runCatching { FavoriteStationSnapshotCodec.encode(listOf(sample().copy(capturedAtEpochMillis = 0L))) }.isSuccess)
    }

    @Test
    fun damagedSnapshotCacheBlocksNewOsmCopyButStillAllowsRemovingFavoriteId() {
        assertTrue(shouldRejectDamagedFavoriteSnapshotWrite("osm:node:741", setOf("osm:node:741"), snapshotCacheWritable = false))
        assertFalse(shouldRejectDamagedFavoriteSnapshotWrite("osm:node:741", emptySet(), snapshotCacheWritable = false))
        assertFalse(shouldRejectDamagedFavoriteSnapshotWrite("epdk:42", setOf("epdk:42"), snapshotCacheWritable = false))
        assertFalse(shouldRejectDamagedFavoriteSnapshotWrite("osm:node:741", setOf("osm:node:741"), snapshotCacheWritable = true))
    }

    private fun sample(id: String = "osm:node:741") = FavoriteStationSnapshot(
        id = id,
        name = "Voltavia Yakın Şarj",
        operatorName = "İşletmeci",
        address = "Örnek Cadde 12",
        city = "İstanbul",
        district = "Kadıköy",
        connectors = listOf("CCS2", "Type 2"),
        powerKw = 120.0,
        latitude = 40.99,
        longitude = 29.02,
        capturedAtEpochMillis = 1_796_000_000_000,
    )
}
