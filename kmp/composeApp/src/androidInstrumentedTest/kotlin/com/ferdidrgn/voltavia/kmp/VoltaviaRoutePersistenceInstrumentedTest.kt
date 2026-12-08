package com.ferdidrgn.voltavia.kmp

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ferdidrgn.voltavia.kmp.core.data.VoltaviaSettingsRepository
import com.ferdidrgn.voltavia.kmp.core.data.createSettingsStore
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlan
import com.ferdidrgn.voltavia.kmp.core.domain.route.DrivingRoutePlanCodec
import com.ferdidrgn.voltavia.kmp.core.domain.route.GeoCoordinate
import com.ferdidrgn.voltavia.kmp.core.domain.route.matchesInputs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path.Companion.toPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VoltaviaRoutePersistenceInstrumentedTest {
    @Test
    fun savedRouteHydratesWithItsGeometryAndCanBeClearedAfterInputChanges() = runBlocking {
        val store = newStore()
        val repository = VoltaviaSettingsRepository(store)
        val origin = GeoCoordinate(41.0082, 28.9784)
        val destination = GeoCoordinate(39.9334, 32.8597)
        val route = DrivingRoutePlan(
            originLabel = "İstanbul",
            destinationLabel = "Ankara",
            origin = origin,
            destination = destination,
            distanceMeters = 448_000.0,
            durationSeconds = 16_200.0,
            geometry = listOf(origin, GeoCoordinate(40.6, 30.3), destination),
            provider = "OSRM demo · OpenStreetMap",
            calculatedAtEpochMillis = 1_796_000_000_000,
        )

        repository.saveDrivingRoute(route)
        val hydrated = DrivingRoutePlanCodec.decode(repository.settings.first().drivingRouteJson)
        assertEquals(route, hydrated)
        assertTrue(hydrated!!.matchesInputs(" İstanbul ", "Ankara", origin, destination))
        assertTrue("A changed endpoint must invalidate the visible saved geometry", !hydrated.matchesInputs("İstanbul", "İzmir", origin, destination))

        // Mirrors editing either endpoint: stale geometry must be removed from persistent settings.
        repository.saveDrivingRoute(null)
        assertTrue(repository.settings.first().drivingRouteJson.isEmpty())
        assertNull(DrivingRoutePlanCodec.decode(repository.settings.first().drivingRouteJson))
    }

    @Test
    fun damagedSavedRouteRemainsUnrenderableWithoutBeingSilentlyRewritten() = runBlocking {
        val store = newStore()
        val repository = VoltaviaSettingsRepository(store)
        val routeKey = stringPreferencesKey("last_driving_route_v1")
        val damaged = "{not a route plan"
        store.edit { it[routeKey] = damaged }

        val persisted = repository.settings.first().drivingRouteJson
        assertEquals(damaged, persisted)
        assertNull(DrivingRoutePlanCodec.decode(persisted))
        assertEquals("Reading a damaged route must not mutate its stored source", damaged, store.data.first()[routeKey])
    }

    private fun newStore() = with(InstrumentationRegistry.getInstrumentation().targetContext) {
        val path = cacheDir.resolve("route-persistence-${System.nanoTime()}.preferences_pb").absolutePath.toPath()
        createSettingsStore(
            OkioStorage(
                fileSystem = FileSystem.SYSTEM,
                serializer = PreferencesSerializer,
                producePath = { path },
            ),
        )
    }
}
