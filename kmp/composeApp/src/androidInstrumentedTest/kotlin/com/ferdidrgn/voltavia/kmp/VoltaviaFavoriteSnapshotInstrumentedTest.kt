package com.ferdidrgn.voltavia.kmp

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ferdidrgn.voltavia.kmp.core.data.VoltaviaSettingsRepository
import com.ferdidrgn.voltavia.kmp.core.data.createSettingsStore
import com.ferdidrgn.voltavia.kmp.core.domain.stations.favoriteIdsToToggleForStation
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.DataConfidence
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDiscoveryState
import com.ferdidrgn.voltavia.kmp.feature.stations.StationDiscoveryStateHolder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path.Companion.toPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VoltaviaFavoriteSnapshotInstrumentedTest {
    @Test
    fun matchedRegulatorRowPersistsAndRemovesOsmFavoriteSnapshotAtomically() = runBlocking {
        val repository = newRepository("matched")
        val communityId = "osm:node:741"
        val regulatorId = "epdk:station-42"
        val station = communityStation(communityId)
        val aliases = mapOf(communityId to regulatorId)
        val holder = StationDiscoveryStateHolder()

        val addIds = favoriteIdsToToggleForStation(regulatorId, holder.state.value.favoriteIds, aliases)
        assertEquals(setOf(communityId), addIds)
        holder.toggleFavoritesPersisted(addIds) { favorites -> repository.saveFavorites(favorites, station) }

        val saved = repository.settings.first()
        assertEquals(setOf(communityId), saved.favoriteStationIds)
        val snapshot = saved.favoriteStationSnapshots.single()
        assertEquals(communityId, snapshot.id)
        assertEquals(station.name, snapshot.name)
        val restored = snapshot.asStation()
        assertEquals(station.connectors, restored.connectors)
        assertEquals(station.powerKw, restored.powerKw)
        assertEquals(DataConfidence.CommunityReported, restored.connectorsFact?.confidence)
        assertEquals(DataConfidence.CommunityReported, restored.powerFact?.confidence)
        assertEquals(null, restored.pricePerKwh)

        val removeIds = favoriteIdsToToggleForStation(regulatorId, holder.state.value.favoriteIds, aliases)
        assertEquals(setOf(communityId), removeIds)
        holder.toggleFavoritesPersisted(removeIds) { favorites -> repository.saveFavorites(favorites, station) }

        val removed = repository.settings.first()
        assertTrue(removed.favoriteStationIds.isEmpty())
        assertTrue(removed.favoriteStationSnapshots.isEmpty())
    }

    @Test
    fun corruptSnapshotCacheRejectsAdditionButPreservesExistingRemoval() = runBlocking {
        val corrupt = "{broken snapshot bytes"
        val station = communityStation("osm:node:900")

        val addStore = newStore("corrupt-add")
        addStore.edit { it[stringPreferencesKey(SNAPSHOT_KEY)] = corrupt }
        val addRepository = VoltaviaSettingsRepository(addStore)
        val addHolder = StationDiscoveryStateHolder()
        val failedAdd = runCatching {
            addHolder.toggleFavoritesPersisted(setOf(station.id)) { favorites ->
                addRepository.saveFavorites(favorites, station)
            }
        }
        assertTrue("Adding an OSM snapshot must fail closed on damaged stored data", failedAdd.isFailure)
        assertTrue(addHolder.state.value.favoriteIds.isEmpty())
        val afterFailedAdd = addRepository.settings.first()
        assertTrue(afterFailedAdd.favoriteStationIds.isEmpty())
        assertTrue(afterFailedAdd.favoriteStationSnapshotsNeedRecovery)
        assertEquals(corrupt, addStore.data.first()[stringPreferencesKey(SNAPSHOT_KEY)])

        val removeStore = newStore("corrupt-remove")
        removeStore.edit {
            it[stringSetPreferencesKey(FAVORITES_KEY)] = setOf(station.id)
            it[stringPreferencesKey(SNAPSHOT_KEY)] = corrupt
        }
        val removeRepository = VoltaviaSettingsRepository(removeStore)
        val removeHolder = StationDiscoveryStateHolder(StationDiscoveryState(favoriteIds = setOf(station.id)))
        removeHolder.toggleFavoritesPersisted(setOf(station.id)) { favorites ->
            removeRepository.saveFavorites(favorites, station)
        }
        val afterRemove = removeRepository.settings.first()
        assertTrue(afterRemove.favoriteStationIds.isEmpty())
        assertTrue(afterRemove.favoriteStationSnapshotsNeedRecovery)
        assertEquals(corrupt, removeStore.data.first()[stringPreferencesKey(SNAPSHOT_KEY)])
    }

    private fun newRepository(name: String) = VoltaviaSettingsRepository(newStore(name))

    private fun newStore(name: String) = with(InstrumentationRegistry.getInstrumentation().targetContext) {
        val path = cacheDir.resolve("favorite-snapshot-$name-${System.nanoTime()}.preferences_pb").absolutePath.toPath()
        createSettingsStore(
            OkioStorage(
                fileSystem = FileSystem.SYSTEM,
                serializer = PreferencesSerializer,
                producePath = { path },
            ),
        )
    }

    private fun communityStation(id: String) = ChargingStation(
        id = id,
        name = "Community charging point",
        operatorName = "Sample Network",
        address = "Example Road 5",
        distanceKm = null,
        city = "Istanbul",
        district = "Kadikoy",
        connectors = listOf("CCS2", "Type 2"),
        powerKw = 120.0,
        sourceLabel = "OpenStreetMap community data",
        updatedAtLabel = "Source timestamp unknown",
        latitude = 40.9901,
        longitude = 29.0274,
    )

    private companion object {
        const val SNAPSHOT_KEY = "favorite_osm_snapshots_v1"
        const val FAVORITES_KEY = "favorite_station_ids"
    }
}
