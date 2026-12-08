package com.ferdidrgn.voltavia.kmp

import android.graphics.Bitmap
import android.content.Context
import android.os.Build
import android.view.inputmethod.InputMethodManager
import android.view.WindowInsets
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.click
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferencesSerializer
import com.ferdidrgn.voltavia.kmp.core.data.VoltaviaSettingsRepository
import com.ferdidrgn.voltavia.kmp.core.data.createSettingsStore
import com.ferdidrgn.voltavia.kmp.core.data.createVoltaviaSettingsStore
import com.ferdidrgn.voltavia.kmp.core.model.AvailabilityStatus
import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.model.MapStationCluster
import com.ferdidrgn.voltavia.kmp.core.domain.route.PlanDrivingRoute
import com.ferdidrgn.voltavia.kmp.core.domain.route.ResolveRoutePlaceCandidates
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlannerRepository
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlanningFailure
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlanningResult
import com.ferdidrgn.voltavia.kmp.core.domain.route.RoutePlaceSearchResult
import com.ferdidrgn.voltavia.kmp.core.platform.PlatformStationMapAndroid
import com.ferdidrgn.voltavia.kmp.core.designsystem.ThemePreset
import com.ferdidrgn.voltavia.kmp.core.designsystem.ThemePresetPicker
import com.ferdidrgn.voltavia.kmp.core.designsystem.VoltaviaTheme
import com.ferdidrgn.voltavia.kmp.feature.home.MapClusterPickerSheet
import com.ferdidrgn.voltavia.kmp.feature.home.MapStationCarousel
import com.ferdidrgn.voltavia.kmp.feature.onboarding.VoltaviaOnboarding
import com.ferdidrgn.voltavia.kmp.feature.route.RoutePlannerScreen
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.map.MapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path.Companion.toPath
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import org.junit.Rule
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertEquals
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VoltaviaNavigationInstrumentedTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun completeFirstRunBeforeNavigationAssertions() {
        compose.waitUntil(timeoutMillis = 20_000) {
            compose.onAllNodesWithText("Keşfetmeye başla").fetchSemanticsNodes().isNotEmpty() ||
                compose.onAllNodesWithText("Atla").fetchSemanticsNodes().isNotEmpty() ||
                compose.onAllNodesWithTag("nav-Home").fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodesWithText("Keşfetmeye başla").fetchSemanticsNodes().isNotEmpty()) {
            // Settings restore can advance from the first-run splash while the
            // semantics query is returning; tolerate that state transition.
            runCatching { compose.onNodeWithText("Keşfetmeye başla").performClick() }
        }
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("Atla").fetchSemanticsNodes().isNotEmpty() ||
                compose.onAllNodesWithTag("nav-Home").fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodesWithText("Atla").fetchSemanticsNodes().isNotEmpty()) {
            runCatching { compose.onNodeWithText("Atla").performClick() }
        }
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("nav-Home").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun onboardingActionsRemainReachableOnNarrowLargeTextViewport() {
        val finished = AtomicBoolean(false)
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    val density = LocalDensity.current
                    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                        MaterialTheme {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.width(320.dp).height(360.dp)) {
                                    VoltaviaOnboarding(onFinish = { finished.set(true) }, onSkip = { finished.set(true) })
                                }
                            }
                        }
                    }
                }
            })
        }

        compose.onNodeWithTag("onboarding-next").assertIsDisplayed().performClick()
        compose.onNodeWithTag("onboarding-step-title").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("onboarding-back").assertIsDisplayed().performClick()
        compose.onNodeWithText("Şarjı kolayca keşfet").assertIsDisplayed()
        compose.onNodeWithTag("onboarding-next").assertIsDisplayed().performClick()
        compose.onNodeWithTag("onboarding-next").assertIsDisplayed().performClick()
        compose.onNodeWithTag("onboarding-step-title").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("onboarding-progress").assertIsDisplayed()
        compose.onNodeWithText("Ana sayfaya geç").assertIsDisplayed().performClick()
        assertTrue("Finishing the third onboarding step should enter the app", finished.get())
    }

    @Test
    fun onboardingGraphicScreensRenderAtPhoneSize() {
        val finished = AtomicBoolean(false)
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    VoltaviaTheme {
                        Box(Modifier.fillMaxSize().testTag("app-theme-root")) {
                            VoltaviaOnboarding(onFinish = { finished.set(true) }, onSkip = { finished.set(true) })
                        }
                    }
                }
            })
        }
        compose.onNodeWithTag("onboarding-step-title").assertIsDisplayed()
        saveScreenshot("voltavia-onboarding-step-01.png")
        compose.onNodeWithTag("onboarding-next").performClick()
        compose.onNodeWithTag("onboarding-step-title").performScrollTo().assertIsDisplayed()
        saveScreenshot("voltavia-onboarding-step-02.png")
        compose.onNodeWithTag("onboarding-next").performClick()
        compose.onNodeWithTag("onboarding-step-title").performScrollTo().assertIsDisplayed()
        saveScreenshot("voltavia-onboarding-step-03.png")
    }

    @Test
    fun nativeMapPinSelectsAndScrollsToItsProductionCarouselCard() {
        val styleReady = AtomicBoolean(false)
        val stations = (0..5).map { index ->
            val isPinTarget = index == 5
            ChargingStation(
                id = "pin-fixture-$index",
                name = if (isPinTarget) "Pin Fixture Station" else "Fixture Station $index",
                operatorName = "Voltavia Test",
                address = "Test coordinate $index",
                distanceKm = null,
                connectors = listOf("Type 2"),
                powerKw = 22.0,
                availability = AvailabilityStatus.Unknown,
                sourceLabel = "EPDK test fixture",
                updatedAtLabel = "Test fixture",
                latitude = if (isPinTarget) 39.0 else 41.0 + index,
                longitude = if (isPinTarget) 35.2 else 20.0 + index * 5.0,
            )
        }
        val station = stations.last()

        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    MaterialTheme {
                        var selectedStationId by remember { mutableStateOf<String?>(null) }
                        Column(Modifier.fillMaxSize()) {
                            PlatformStationMapAndroid(
                                modifier = Modifier.weight(1f).fillMaxWidth().testTag("station-map-view"),
                                stations = stations,
                                selectedStationId = selectedStationId,
                                onStationSelected = { selectedStationId = it },
                                onStationClusterSelected = {},
                                onUserLocationChanged = { _, _ -> },
                                isDarkTheme = false,
                                routeCoordinates = emptyList(),
                                fallback = {},
                                baseStyle = BaseStyle.Json(
                                    """{"version":8,"sources":{},"layers":[{"id":"test-background","type":"background","paint":{"background-color":"#F5F7F5"}}]}""",
                                ),
                                initialCameraPosition = CameraPosition(
                                    center = Position(latitude = 39.0, longitude = 35.2),
                                    zoom = 13.0,
                                ),
                                onMapStyleReadyForTest = { styleReady.set(true) },
                                fitInitialCameraToStations = false,
                            )
                            MapStationCarousel(
                                stations = stations,
                                selectedStationId = selectedStationId,
                                onStationSelected = { selectedStationId = it },
                                onOpenStationDetails = {},
                                modifier = Modifier.fillMaxWidth().height(240.dp),
                            )
                        }
                    }
                }
            })
        }

        compose.waitUntil(timeoutMillis = 20_000) { styleReady.get() }
        // Let the local GeoJSON source reach the rendered style before tapping
        // the deterministic map-center feature. This path makes no network request.
        Thread.sleep(600)
        compose.onNodeWithTag("station-map-view").performTouchInput { click(center) }
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes().any { card ->
                card.config[SemanticsProperties.Selected] &&
                    card.config[SemanticsProperties.ContentDescription].any { it.contains(station.name) }
            }
        }
        val selectedCard = compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
            .single { it.config[SemanticsProperties.Selected] }
        assertTrue(
            "Tapping the rendered map pin must scroll the production carousel to the same station card",
            selectedCard.config[SemanticsProperties.ContentDescription].any { it.contains(station.name) },
        )
        assertTrue(
            "The selected map card's spoken summary must include station-source freshness",
            selectedCard.config[SemanticsProperties.ContentDescription].any { it.contains(station.updatedAtLabel) },
        )
    }

    @Test
    fun overlappingMapPinHitAreasDoNotSelectByDrawOrder() {
        val styleReady = AtomicBoolean(false)
        val renderedClusters = AtomicReference<List<MapStationCluster>>(emptyList())
        val selectedStationId = AtomicReference<String?>(null)
        val zoom = 13
        val worldSize = 512.0 * (1 shl zoom)
        val centerLongitude = 35.0
        val centerWorldX = (centerLongitude + 180.0) / 360.0 * worldSize
        val boundaryWorldX = (kotlin.math.floor(centerWorldX / 56.0) + 1.0) * 56.0
        val boundaryLongitude = boundaryWorldX / worldSize * 360.0 - 180.0
        val sixWorldPixelsInDegrees = 6.0 / worldSize * 360.0
        val stations = listOf(
            ChargingStation(
                id = "overlap-left", name = "Overlap left", operatorName = "Voltavia Test",
                address = "Test", distanceKm = null, connectors = listOf("CCS"), powerKw = 150.0,
                availability = AvailabilityStatus.Unknown, sourceLabel = "EPDK test fixture",
                updatedAtLabel = "Test fixture", latitude = 39.0,
                longitude = boundaryLongitude - sixWorldPixelsInDegrees,
            ),
            ChargingStation(
                id = "overlap-right", name = "Overlap right", operatorName = "Voltavia Test",
                address = "Test", distanceKm = null, connectors = listOf("CCS"), powerKw = 150.0,
                availability = AvailabilityStatus.Unknown, sourceLabel = "EPDK test fixture",
                updatedAtLabel = "Test fixture", latitude = 39.0,
                longitude = boundaryLongitude + sixWorldPixelsInDegrees,
            ),
        )

        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    MaterialTheme {
                        PlatformStationMapAndroid(
                            modifier = Modifier.fillMaxSize().testTag("overlapping-map-view"),
                            stations = stations,
                            selectedStationId = null,
                            onStationSelected = { selectedStationId.set(it) },
                            onStationClusterSelected = {},
                            onUserLocationChanged = { _, _ -> },
                            isDarkTheme = false,
                            routeCoordinates = emptyList(),
                            fallback = {},
                            baseStyle = BaseStyle.Json(
                                """{"version":8,"sources":{},"layers":[{"id":"test-background","type":"background","paint":{"background-color":"#F5F7F5"}}]}""",
                            ),
                            initialCameraPosition = CameraPosition(
                                center = Position(latitude = 39.0, longitude = boundaryLongitude),
                                zoom = zoom.toDouble(),
                            ),
                            onMapStyleReadyForTest = { styleReady.set(true) },
                            onMapClustersComputedForTest = { renderedClusters.set(it) },
                            fitInitialCameraToStations = false,
                        )
                    }
                }
            })
        }

        compose.waitUntil(timeoutMillis = 20_000) { styleReady.get() }
        compose.waitUntil(timeoutMillis = 10_000) {
            renderedClusters.get().flatMap { it.stationIds }.toSet() == setOf("overlap-left", "overlap-right") &&
                renderedClusters.get().all { it.count == 1 }
        }
        Thread.sleep(600)
        compose.onNodeWithTag("overlapping-map-view").performTouchInput { click(center) }
        Thread.sleep(500)

        assertEquals(
            "Ambiguous overlapping pin hit areas must not select whichever feature MapLibre draws first",
            null,
            selectedStationId.get(),
        )
    }

    @Test
    fun unknownOperatorIsInformationNotAFakeAction() {
        val station = ChargingStation(
            id = "unknown-operator-fixture",
            name = "Unknown operator station",
            operatorName = "İşletmeci kaydı yok",
            address = "Test address",
            distanceKm = 1.2,
            connectors = listOf("Type 2"),
            powerKw = 22.0,
            availability = AvailabilityStatus.Unknown,
            sourceLabel = "OpenStreetMap · test",
            updatedAtLabel = "Test fixture",
            pricePerKwh = 2.5,
            latitude = 39.0,
            longitude = 35.2,
        )

        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    VoltaviaTheme(preset = ThemePreset.EnergyGlass, darkMode = false) {
                        com.ferdidrgn.voltavia.kmp.feature.stations.StationListCard(
                            station = station,
                            isFavorite = false,
                            onClick = {},
                            onOpenOperator = {},
                            onToggleFavorite = {},
                        )
                    }
                }
            })
        }

        compose.onNodeWithTag("station-operator-unavailable", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertHasNoClickAction()
        val cardDescription = compose.onNodeWithTag("station-list-card").fetchSemanticsNode()
            .config[SemanticsProperties.ContentDescription].joinToString()
        assertTrue("Station card accessibility summary must retain its visible address", cardDescription.contains("Test address"))
        assertTrue("Station card accessibility summary must retain its tariff", cardDescription.contains("2.5 lira"))
        assertTrue("Station card accessibility summary must identify source freshness", cardDescription.contains("OpenStreetMap") && cardDescription.contains("Test fixture"))

        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    VoltaviaTheme(preset = ThemePreset.EnergyGlass, darkMode = false) {
                        com.ferdidrgn.voltavia.kmp.feature.stations.StationListCard(
                            station = station.copy(id = "known-operator-fixture", operatorName = "ZES"),
                            isFavorite = false,
                            onClick = {},
                            onOpenOperator = {},
                            onToggleFavorite = {},
                        )
                    }
                }
            })
        }
        compose.onNodeWithContentDescription("İşletmeci: ZES", useUnmergedTree = true)
            .assertHasClickAction()

        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    VoltaviaTheme(preset = ThemePreset.EnergyGlass, darkMode = false) {
                        val deviceDensity = LocalDensity.current.density
                        CompositionLocalProvider(LocalDensity provides Density(deviceDensity, fontScale = 2f)) {
                            Box(Modifier.width(320.dp).height(760.dp)) {
                                com.ferdidrgn.voltavia.kmp.feature.stations.StationDetailScreen(
                                    station = station,
                                    isDemoCatalog = false,
                                    catalogNotice = null,
                                    isFavorite = false,
                                    onBack = {},
                                    onToggleFavorite = {},
                                    onViewOperator = {},
                                    onOpenDirections = {},
                                    onOpenOperator = {},
                                )
                            }
                        }
                    }
                }
            })
        }

        compose.onNodeWithTag("station-detail-operator-unavailable", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertHasNoClickAction()
        val powerBadge = compose.onNodeWithText("22 kW çıkış", useUnmergedTree = true).assertIsDisplayed()
        val statusBadge = compose.onNodeWithText("Durum bilinmiyor", useUnmergedTree = true).assertIsDisplayed()
        assertTrue(
            "Power and status badges must stack at enlarged text to avoid horizontal collision",
            statusBadge.fetchSemanticsNode().boundsInRoot.top >= powerBadge.fetchSemanticsNode().boundsInRoot.bottom,
        )
        val stationDetailViewport = compose.onNodeWithTag("station-detail-scroll").fetchSemanticsNode().boundsInRoot
        var stationDetailDensity = 1f
        compose.activityRule.scenario.onActivity { activity ->
            stationDetailDensity = activity.resources.displayMetrics.density
        }
        listOf("station-detail-back", "station-detail-favorite").forEach { actionTag ->
            val action = compose.onNodeWithTag(actionTag).assertIsDisplayed().assertHasClickAction()
            val bounds = action.fetchSemanticsNode().boundsInRoot
            assertTrue("$actionTag must remain inside the narrow detail viewport", bounds.left >= stationDetailViewport.left && bounds.right <= stationDetailViewport.right)
            assertTrue("$actionTag must preserve the 48dp minimum touch width", bounds.width / stationDetailDensity >= 48f)
        }
    }

    @Test
    fun nativeMapClusterTapOpensProductionPicker() {
        val styleReady = AtomicBoolean(false)
        val renderedClusters = AtomicReference<List<MapStationCluster>>(emptyList())
        val mapState = AtomicReference<MapState?>(null)
        val cameraZoom = AtomicReference(5.2)
        val renderedClusterZoom = AtomicReference(-1)
        val openedStationId = AtomicReference<String?>(null)
        val stations = listOf("Cluster Fixture A", "Cluster Fixture B").mapIndexed { index, name ->
            ChargingStation(
                id = "map-cluster-fixture-$index",
                name = name,
                operatorName = "Voltavia Test",
                address = "Shared test coordinate",
                distanceKm = null,
                connectors = listOf("CCS"),
                powerKw = 150.0,
                availability = AvailabilityStatus.Unknown,
                sourceLabel = "EPDK test fixture",
                updatedAtLabel = "Test fixture",
                latitude = 39.0,
                longitude = 35.2,
            )
        }

        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    MaterialTheme {
                        var clusterStationIds by remember { mutableStateOf(emptyList<String>()) }
                        Column(Modifier.fillMaxSize()) {
                            PlatformStationMapAndroid(
                                modifier = Modifier.weight(1f).fillMaxWidth().testTag("cluster-map-view"),
                                stations = stations,
                                selectedStationId = null,
                                onStationSelected = {},
                                onStationClusterSelected = { clusterStationIds = it },
                                onUserLocationChanged = { _, _ -> },
                                isDarkTheme = false,
                                routeCoordinates = emptyList(),
                                fallback = {},
                                baseStyle = BaseStyle.Json(
                                    """{"version":8,"sources":{},"layers":[{"id":"test-background","type":"background","paint":{"background-color":"#F5F7F5"}}]}""",
                                ),
                                initialCameraPosition = CameraPosition(
                                    center = Position(latitude = 38.5, longitude = 33.5),
                                    zoom = 5.2,
                                ),
                                onMapStyleReadyForTest = { styleReady.set(true) },
                                onMapClustersComputedForTest = { renderedClusters.set(it) },
                                onMapCameraZoomChangedForTest = { cameraZoom.set(it) },
                                onMapClusterZoomComputedForTest = { renderedClusterZoom.set(it) },
                                onMapStateAvailableForTest = { mapState.set(it) },
                                fitInitialCameraToStations = false,
                            )
                        }
                        if (clusterStationIds.isNotEmpty()) {
                            MapClusterPickerSheet(
                                stations = stations.filter { it.id in clusterStationIds },
                                onDismiss = { clusterStationIds = emptyList() },
                                onSelectOnMap = { candidate ->
                                    openedStationId.set("map:${candidate.id}")
                                    clusterStationIds = emptyList()
                                },
                                onOpenStationDetail = {
                                    openedStationId.set(it.id)
                                    clusterStationIds = emptyList()
                                },
                            )
                        }
                    }
                }
            })
        }

        compose.waitUntil(timeoutMillis = 20_000) {
            styleReady.get() && mapState.get() != null && renderedClusters.get().any { it.count == 2 }
        }
        val mapNode = compose.onNodeWithTag("cluster-map-view")
        val mapDensity = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics.density
        var tapCount = 0
        while (
            tapCount < 8 &&
            compose.onAllNodesWithText("Bu bölgede 2 istasyon var").fetchSemanticsNodes().isEmpty()
        ) {
            val cluster = renderedClusters.get().single { it.count == 2 }
            val clusterPosition = Position(latitude = cluster.latitude, longitude = cluster.longitude)
            compose.waitUntil(timeoutMillis = 5_000) {
                mapState.get()?.projectToMapOverlay(clusterPosition) != null
            }
            val location = mapState.get()!!.projectToMapOverlay(clusterPosition) ?: error("MapLibre did not project the cluster position")
            val mapSize = mapNode.fetchSemanticsNode().size
            val tapPx = Offset(location.x.value * mapDensity, location.y.value * mapDensity)
            assertTrue("MapLibre must project the cluster marker within the actual map viewport: $location vs $mapSize", tapPx.x in 0f..mapSize.width.toFloat() && tapPx.y in 0f..mapSize.height.toFloat())
            assertNotEquals("The cluster fixture is intentionally offset from map center", Offset(mapSize.width / 2f, mapSize.height / 2f), tapPx)
            val zoomBeforeTap = cameraZoom.get()
            mapNode.performTouchInput { click(tapPx) }
            tapCount++
            if (zoomBeforeTap >= 19.5) {
                break
            }
            val targetZoom = (zoomBeforeTap + 2.5).coerceAtMost(19.5)
            compose.waitUntil(timeoutMillis = 10_000) { kotlin.math.abs(cameraZoom.get() - targetZoom) < 0.05 }
            assertTrue("Tapping a dense cluster should increase map zoom", cameraZoom.get() > zoomBeforeTap)
            compose.waitUntil(timeoutMillis = 10_000) { renderedClusterZoom.get() == targetZoom.toInt() && renderedClusters.get().any { it.count == 2 } }
        }
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("Bu bölgede 2 istasyon var").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Cluster Fixture A").assertIsDisplayed()
        compose.onNodeWithTag("map-cluster-detail-map-cluster-fixture-1")
            .performScrollTo().assertIsDisplayed().performClick()
        assertEquals("map-cluster-fixture-1", openedStationId.get())
    }

    @Test
    fun productionClusterPickerOpensStationDetail() {
        val selectedClusterIds = AtomicReference<List<String>?>(null)
        val stations = listOf("Cluster Fixture A", "Cluster Fixture B").mapIndexed { index, name ->
            ChargingStation(
                id = "cluster-fixture-$index",
                name = name,
                operatorName = "Voltavia Test",
                address = "Shared test coordinate",
                distanceKm = null,
                connectors = listOf("CCS"),
                powerKw = 150.0,
                availability = AvailabilityStatus.Unknown,
                sourceLabel = "EPDK test fixture",
                updatedAtLabel = "Test fixture",
                latitude = 39.0,
                longitude = 35.2,
            )
        }

        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    MaterialTheme {
                        var clusterStationIds by remember { mutableStateOf(emptyList<String>()) }
                        var openedStationId by remember { mutableStateOf("") }
                        var selectedMapStationId by remember { mutableStateOf("") }
                        Button(onClick = {
                            val ids = stations.map { it.id }
                            selectedClusterIds.set(ids)
                            clusterStationIds = ids
                        }) { Text("Open cluster fixture") }
                        Text(openedStationId, modifier = Modifier.testTag("cluster-detail-result"))
                        Text(selectedMapStationId, modifier = Modifier.testTag("cluster-map-selection-result"))
                        if (clusterStationIds.isNotEmpty()) {
                            MapClusterPickerSheet(
                                stations = stations.filter { it.id in clusterStationIds },
                                onDismiss = { clusterStationIds = emptyList() },
                                onSelectOnMap = { station ->
                                    selectedMapStationId = station.id
                                    clusterStationIds = emptyList()
                                },
                                onOpenStationDetail = { station ->
                                    openedStationId = station.id
                                    clusterStationIds = emptyList()
                                },
                            )
                        }
                    }
                }
            })
        }

        compose.onNodeWithText("Open cluster fixture").performClick()
        compose.waitUntil(timeoutMillis = 10_000) { selectedClusterIds.get() != null }
        assertEquals(stations.map { it.id }, selectedClusterIds.get())
        compose.onNodeWithText("Bu bölgede 2 istasyon var").assertIsDisplayed()
        compose.onNodeWithTag("map-cluster-select-cluster-fixture-1").performScrollTo().performClick()
        compose.onNodeWithTag("cluster-map-selection-result").assertTextContains("cluster-fixture-1")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("Bu bölgede 2 istasyon var").fetchSemanticsNodes().isEmpty()
        }

        compose.onNodeWithText("Open cluster fixture").performClick()
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("Bu bölgede 2 istasyon var").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("map-cluster-detail-cluster-fixture-1").performScrollTo().performClick()
        compose.onNodeWithTag("cluster-detail-result").assertTextContains("cluster-fixture-1")
    }

    @Test
    fun homeScrollsAndPrimaryDestinationsOpen() {
        // Exercise cross-destination scroll behavior with Voltavia's largest
        // in-app type setting. A separate test applies the real 200% Android
        // system font scale and narrow 320dp viewport.
        compose.onNodeWithTag("nav-Profile").performClick()
        compose.onNodeWithText("Yazı boyutu").performScrollTo()
        compose.onNodeWithText("En büyük").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("nav-Home").performClick()
        compose.onNodeWithText("Yolun açık.").assertIsDisplayed()

        // Deliver actual upward finger gestures to the dashboard's LazyColumn.
        var favoritesReached = false
        repeat(20) {
            if (!favoritesReached) {
                compose.onNodeWithTag("home-dashboard-list").performTouchInput { swipeUp() }
                compose.waitForIdle()
                favoritesReached = runCatching {
                    compose.onNodeWithText("Favori istasyonların").assertIsDisplayed()
                }.isSuccess
            }
        }
        assertTrue("Repeated real swipes must reach dashboard favorites at the largest in-app text setting", favoritesReached)
        compose.onNodeWithText("Favori istasyonların").assertIsDisplayed()

        compose.onNodeWithTag("nav-Map").performClick()
        compose.onNodeWithText("Şarj noktaları").assertIsDisplayed()
        compose.onNodeWithText("Türkiye geneli", substring = true).assertIsDisplayed()
        compose.onNodeWithTag("map-quick-filters").performScrollToIndex(4)
        compose.onNodeWithTag("map-filter-favorites").assertIsDisplayed().performClick().assertIsSelected()
        compose.onNodeWithTag("map-quick-filters").performScrollToIndex(0)
        compose.onNodeWithTag("map-filter-all").assertIsDisplayed().performClick().assertIsSelected()
        compose.onNodeWithTag("map-discovery-scroll-hint").assertIsDisplayed().performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("map-discovery-scroll-hint").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("map-discovery-controls").performTouchInput { swipeDown() }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Harita sağlayıcıları ve veri lisansını görüntüle").performClick()
        compose.onNodeWithTag("map-attribution-list").performScrollToIndex(1)
        compose.onNodeWithText("OpenStreetMap contributors", substring = true).assertIsDisplayed()
        // At 200% font scale the attribution sheet is intentionally capped to
        // the viewport; reach its close action through the sheet's own scroll.
        compose.onNodeWithTag("map-attribution-list").performTouchInput { swipeUp() }
        compose.onNodeWithText("Kapat").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            // The text leaves semantics before the sheet/backdrop finishes its
            // exit animation; wait for the whole modal before tapping behind it.
            compose.onAllNodesWithTag("map-attribution-list").fetchSemanticsNodes().isEmpty()
        }
        // Leave a deterministic discovery baseline so a previously persisted
        // city/connector/favorites/radius choice cannot hide valid search hits.
        // Advanced filters stay beside search, independent of the capped panel's scroll.
        compose.onNodeWithTag("map-filter-open").assertIsDisplayed().performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("map-filter-list").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(0)
        compose.waitUntil(timeoutMillis = 5_000) {
            runCatching { compose.onNodeWithText("İstasyon filtreleri").assertIsDisplayed() }.isSuccess
        }
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(14)
        compose.onNodeWithText("Filtreleri temizle").performClick()
        compose.onNodeWithText("Sonuçları göster").performClick()
        compose.waitForIdle()
        waitForStableMapCards()
        compose.onNodeWithTag("map-discovery-controls").performTouchInput { swipeDown() }
        compose.onNodeWithTag("map-retry-button").assertIsDisplayed().performClick()
        waitForStableMapCards()
        assertTrue("Refreshing the basemap must keep station cards available", compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes().isNotEmpty())
        saveScreenshot("voltavia-map-layout.png")
        Thread.sleep(400)
        compose.onNodeWithTag("map-search-field").performClick().performTextInput("ZES")
        compose.onNodeWithTag("map-search-field").assertTextContains("ZES")
        dismissSearchKeyboard()
        waitForStableMapCards()
        assertTrue(
            "Operator search should keep ZES stations in the map carousel",
            compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes().any { node ->
                node.config[SemanticsProperties.ContentDescription]
                    .any { description -> description.contains("ZES", ignoreCase = true) }
            },
        )
        compose.onNodeWithContentDescription("Aramayı temizle").performClick()
        compose.onNodeWithTag("map-filter-open").performClick()
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(8)
        compose.onNodeWithTag("map-operator-filter-options").assertIsDisplayed()
        compose.onNodeWithTag("map-operator-filter-options").performScrollToIndex(21)
        val lateCompany = compose.onNodeWithTag("map-operator-filter-company-20").assertIsDisplayed()
        val companyDescription = lateCompany.fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
        val companyName = companyDescription.removePrefix("Firma filtresi: ")
        assertTrue("Company search should make operators beyond the former 20-item cap reachable", companyName.isNotBlank())
        compose.onNodeWithTag("map-operator-search").performClick().performTextInput(companyName)
        dismissSearchKeyboard()
        compose.onNodeWithTag("map-operator-filter-options").performScrollToIndex(0)
        compose.onNodeWithTag("map-operator-filter-company-20").assertIsDisplayed().performClick()
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(14)
        compose.onNodeWithText("Sonuçları göster").performClick()
        waitForStableMapCards()
        val companyFilteredCards = compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
        assertTrue("The company facet must update map cards and results together", companyFilteredCards.isNotEmpty())
        assertTrue("Every visible result should belong to the selected operator", companyFilteredCards.all { node ->
            node.config[SemanticsProperties.ContentDescription].any { it.contains(companyName, ignoreCase = true) }
        })
        compose.onNodeWithTag("nav-Stations").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("stations-list-scroll").performScrollToIndex(1)
        val companyFilteredListCards = compose.onAllNodesWithTag("station-list-card").fetchSemanticsNodes()
        assertTrue("The same company filter should carry from the map into the station directory", companyFilteredListCards.isNotEmpty())
        assertTrue("Station directory cards should keep the selected company filter", companyFilteredListCards.all { node ->
            node.config[SemanticsProperties.ContentDescription].any { it.contains(companyName, ignoreCase = true) }
        })
        compose.onNodeWithTag("stations-list-scroll").performScrollToIndex(0)
        compose.onNodeWithTag("nav-Map").performClick()
        compose.onNodeWithContentDescription("Araç profili ayarlanmadı", substring = true).assertIsDisplayed()
        compose.onNodeWithTag("map-filter-open").performClick()
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(8)
        compose.onNodeWithTag("map-operator-filter-all").performClick()
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(14)
        compose.onNodeWithText("Sonuçları göster").performClick()
        compose.onNodeWithTag("map-filter-open").performClick()
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(4)
        saveScreenshot("map-filter-quick-presets.png")
        compose.onNodeWithTag("map-filter-preset-fast").assertIsDisplayed()
        val fastPreset = compose.onNodeWithTag("map-filter-preset-fast")
        val fastPresetSemantics = fastPreset.fetchSemanticsNode().config
        if (SemanticsProperties.Disabled !in fastPresetSemantics) {
            fastPreset.performClick()
            fastPreset.assertIsSelected()
        } else {
            // Do not manufacture power/connector output when the source lacks it.
            assertTrue("Unavailable power data must not activate fast-charge", !fastPresetSemantics[SemanticsProperties.Selected])
        }
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(3)
        val allPreset = compose.onNodeWithTag("map-filter-preset-all").assertIsDisplayed()
        allPreset.performClick().assertIsSelected()
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(14)
        compose.onNodeWithText("Sonuçları göster").performClick()
        waitForStableMapCards()
        val mapDescription = compose.onNodeWithTag("station-map-view")
            .fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString(" ")
        assertTrue("Screen readers should be told how to explore the interactive map and its accessible station list", mapDescription.contains("yatay kart listesinden"))
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onNodeWithTag("station-map-view").fetchSemanticsNode().config[SemanticsActions.CustomActions]
                .any { it.label.startsWith("Sonraki harita istasyonu:") }
        }
        val mapActions = compose.onNodeWithTag("station-map-view").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertTrue("Map should expose screen-reader actions for nearby station selection", mapActions.any { it.label.startsWith("Sonraki harita istasyonu:") })
        val selectedMapCard = compose.onAllNodesWithTag("map-station-card").get(0)
        val mapBounds = compose.onNodeWithTag("station-map-view").fetchSemanticsNode().boundsInRoot
        val controlsBounds = compose.onNodeWithTag("map-discovery-controls").fetchSemanticsNode().boundsInRoot
        val cardBounds = selectedMapCard.fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Scale-adaptive map controls must preserve at least 58% of the viewport for map browsing",
            controlsBounds.height < mapBounds.height * .42f,
        )
        assertTrue("Map station cards should fit the viewport with only a small next-card peek", cardBounds.width in (mapBounds.width * .80f)..mapBounds.width)
        assertTrue(
            "The compact station preview must leave most of the map visible",
            cardBounds.height < mapBounds.height * .24f,
        )
        selectedMapCard.performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
                .any { it.config[SemanticsProperties.Selected] }
        }
        val originallySelectedName = selectedMapCard.fetchSemanticsNode().config[SemanticsProperties.Text]
            .map { it.text }.firstOrNull { it != "Seçili" }
        assertTrue("The initially selected card should expose its station title", !originallySelectedName.isNullOrBlank())
        compose.onNodeWithTag("map-station-carousel").performTouchInput { swipeLeft() }
        compose.waitForIdle()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
                .maxByOrNull { it.boundsInRoot.width }
                ?.let { card ->
                    val title = card.config[SemanticsProperties.Text].map { it.text }.firstOrNull { it != "Seçili" }
                    runCatching { card.config[SemanticsProperties.Selected] }.getOrNull() == true &&
                        title != originallySelectedName
                } == true
        }
        val snappedCard = compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
            .maxBy { it.boundsInRoot.width }
        assertTrue(
            "Settling the horizontal carousel on a station must select that station and move the map highlight",
            snappedCard.config[SemanticsProperties.Selected],
        )
        val carouselBounds = compose.onNodeWithTag("map-station-carousel").fetchSemanticsNode().boundsInRoot
        assertTrue("A horizontal fling should settle a readable card, not leave a narrow fragment", snappedCard.boundsInRoot.width >= carouselBounds.width * .80f)
        assertTrue("The snapped station card should remain within the carousel viewport", snappedCard.boundsInRoot.left >= carouselBounds.left && snappedCard.boundsInRoot.right <= carouselBounds.right)
        val cardAnnouncement = snappedCard.config[SemanticsProperties.ContentDescription].joinToString(" ")
        assertTrue("Station card accessibility should announce data confidence", cardAnnouncement.contains("Uygunluk:"))
        assertTrue("Station card accessibility should announce its data source", cardAnnouncement.contains("Kaynak:"))
        val carouselCollection = compose.onNodeWithTag("map-station-carousel")
            .fetchSemanticsNode().config[SemanticsProperties.CollectionInfo]
        assertTrue("Station carousel should expose its real item count", carouselCollection.columnCount > 1)
        compose.onNodeWithTag("map-station-carousel").performScrollToIndex(carouselCollection.columnCount - 1)
        compose.waitForIdle()
        val finalCard = compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
            .maxBy { it.boundsInRoot.width }
        assertTrue("The final carousel position must show a real station card", finalCard.boundsInRoot.width >= carouselBounds.width * .80f)
        assertTrue("The final station card must remain within the carousel", finalCard.boundsInRoot.left >= carouselBounds.left && finalCard.boundsInRoot.right <= carouselBounds.right)
        compose.waitUntil(timeoutMillis = 5_000) {
            val visibleCard = compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
                .maxByOrNull { it.boundsInRoot.width }
            visibleCard != null && runCatching { visibleCard.config[SemanticsProperties.Selected] }.getOrNull() == true
        }
        val finalSelectedCard = compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
            .maxBy { it.boundsInRoot.width }
        val finalStationName = finalSelectedCard.config[SemanticsProperties.Text]
            .map { it.text }.firstOrNull { it != "Seçili" }
            ?: error("The final selected station card must expose its station name")
        compose.onNodeWithTag("map-fullscreen-toggle").performClick()
        assertTrue(compose.onAllNodesWithTag("nav-Map").fetchSemanticsNodes().isEmpty())
        val fullscreenSummary = compose.onNodeWithTag("map-fullscreen-selected-station")
        fullscreenSummary.assertIsDisplayed()
        fun readFullscreenSummaryTexts(): List<String> {
            val texts = mutableListOf<String>()
            val summaryNodes = mutableListOf(fullscreenSummary.fetchSemanticsNode())
            while (summaryNodes.isNotEmpty()) {
                val node = summaryNodes.removeAt(summaryNodes.lastIndex)
                texts += runCatching { node.config[SemanticsProperties.Text] }
                    .getOrNull().orEmpty().map { it.text }
                summaryNodes += node.children
            }
            return texts
        }
        compose.waitUntil(timeoutMillis = 5_000) {
            readFullscreenSummaryTexts().any { it.contains(finalStationName) } &&
                readFullscreenSummaryTexts().any { it.startsWith("Kaynak güncellemesi:") }
        }
        val fullscreenSummaryTexts = readFullscreenSummaryTexts()
        assertTrue(
            "The fullscreen summary must reflect the selected final carousel card. Expected '$finalStationName'; showed ${fullscreenSummaryTexts.joinToString()}",
            fullscreenSummaryTexts.any { it.contains(finalStationName) },
        )
        compose.onNodeWithTag("station-map-view").performTouchInput { swipeLeft() }
        compose.onNodeWithTag("station-map-view").performTouchInput { swipeUp() }
        compose.onNodeWithTag("map-fullscreen-search-filters").performClick()
        compose.onNodeWithText("İstasyon filtreleri").assertIsDisplayed()
        compose.onNodeWithTag("map-search-field").performClick().performTextInput("ZES")
        dismissSearchKeyboard()
        compose.onNodeWithTag("map-filter-list").performScrollToIndex(14)
        compose.onNodeWithText("Sonuçları göster").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("map-filter-list").fetchSemanticsNodes().isEmpty()
        }
        // The sheet leaves semantics before its scrim finishes the exit motion.
        compose.mainClock.advanceTimeBy(600)
        compose.onNodeWithTag("map-fullscreen-exit").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("map-fullscreen-exit").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("map-discovery-controls").assertIsDisplayed()
        compose.onNodeWithTag("map-search-field").assertTextContains("ZES")
        waitForStableMapCards()
        assertTrue(
            "Fullscreen search should update the same station card results",
            compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes().any { node ->
                node.config[SemanticsProperties.ContentDescription].any { it.contains("ZES", ignoreCase = true) }
            },
        )
        compose.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        compose.waitForIdle()
        compose.onNodeWithTag("nav-Map").assertIsDisplayed()
        compose.onNodeWithTag("nav-Map").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("map-fullscreen-toggle").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("map-fullscreen-exit").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("map-fullscreen-exit").assertIsDisplayed().performClick()
        compose.onNodeWithTag("nav-Map").assertIsDisplayed()
        compose.waitForIdle()
        compose.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        compose.waitForIdle()
        compose.onNodeWithTag("nav-Home").assertIsSelected()

        compose.onNodeWithTag("nav-Stations").performClick()
        compose.onNodeWithText("Aracına uyan şarj noktalarını keşfet.").assertIsDisplayed()
        // The station screen is a lazy list: move through its large header before
        // expecting the first station card to enter the composed viewport.
        var stationCardReached = false
        repeat(16) {
            if (!stationCardReached) {
                compose.onNodeWithTag("stations-list-scroll").performTouchInput { swipeUp() }
                compose.waitForIdle()
                stationCardReached = compose.onAllNodesWithTag("station-list-card").fetchSemanticsNodes().isNotEmpty()
            }
        }
        assertTrue("Repeated real swipes must reach station cards at maximum text scaling", stationCardReached)
        compose.onNodeWithTag("stations-list-scroll").performTouchInput { swipeUp() }
        compose.waitForIdle()
        compose.onAllNodesWithTag("station-list-card").get(0).performClick()
        compose.onNodeWithText("İstasyonlara dön").assertIsDisplayed()
        compose.onNodeWithTag("station-detail-scroll").performTouchInput { swipeUp() }
        compose.onNodeWithText("İstasyonlara dön").performScrollTo().performClick()
        compose.onNodeWithTag("stations-list-scroll").assertIsDisplayed()

        compose.onNodeWithTag("nav-Profile").performClick()
        compose.onNodeWithText("Profil ve görünüm").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Açık").performScrollTo().performClick().assertIsSelected()
        compose.waitForIdle()
        val originalCanvas = compose.onNodeWithTag("app-theme-root").captureToImage().toPixelMap()[20, 100]
        compose.onNodeWithText("Gül cam").performScrollTo().performClick().assertIsSelected()
        val roseCanvas = compose.onNodeWithTag("app-theme-root").captureToImage().toPixelMap()[20, 100]
        assertNotEquals("Selecting a palette must repaint the actual app canvas", originalCanvas, roseCanvas)
        compose.onNodeWithText("Orman").performScrollTo().performClick().assertIsSelected()
        val forestCanvas = compose.onNodeWithTag("app-theme-root").captureToImage().toPixelMap()[20, 100]
        assertNotEquals("A second palette must render its own canvas token", roseCanvas, forestCanvas)
        compose.waitForIdle()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("nav-Profile").performClick()
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("Orman").fetchSemanticsNodes().any {
                it.config[SemanticsProperties.Selected]
            }
        }
        val restoredForestCanvas = compose.onNodeWithTag("app-theme-root").captureToImage().toPixelMap()[20, 100]
        assertEquals("Selected theme must survive activity recreation", forestCanvas, restoredForestCanvas)
        compose.onNodeWithTag("profile-settings-scroll").performTouchInput { swipeUp() }
        compose.waitForIdle()
        compose.onNodeWithText("Aracım").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Aracı değiştir veya düzenle →").performScrollTo().performClick()
        compose.onNodeWithText("Araç profilim").assertIsDisplayed()
        compose.onNodeWithTag("vehicle-profile-scroll").performTouchInput { swipeUp() }

        compose.onNodeWithTag("nav-Route").performClick()
        compose.onNodeWithTag("route-planner-scroll").assertIsDisplayed()
        compose.onNodeWithTag("route-distance-input").performScrollTo().performTextInput("120")
        compose.onNodeWithText("Mesafeyle enerji tahmini oluştur").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("route-reserve-result").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("route-reserve-result").performScrollTo().assertIsDisplayed()

        compose.onNodeWithTag("nav-Home").performClick()
        repeat(8) { compose.onNodeWithTag("home-dashboard-list").performTouchInput { swipeUp() } }
        compose.onNodeWithText("ŞARJ GEÇMİŞİ").performClick()
        compose.onNodeWithTag("charging-history-scroll").assertIsDisplayed()
        compose.onNodeWithTag("charging-history-scroll").performTouchInput { swipeUp() }

        // Restore the virtual user's settings after this worst-case scale run.
        compose.onNodeWithTag("nav-Profile").performClick()
        compose.onNodeWithText("Enerji camı").performScrollTo().performClick()
        compose.onNodeWithText("Açık").performScrollTo().performClick()
        compose.onNodeWithText("Standart").performScrollTo().performClick()
        compose.waitForIdle()
    }

    @Test
    fun dashboardInsightScopesUpdateTheirCountsAndKeepRealDataBoundaries() {
        compose.onNodeWithTag("home-dashboard-list").performScrollToIndex(9)
        compose.onNodeWithTag("home-station-insights").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("home-insights-scope-0").assertIsSelected()
        compose.waitUntil(timeoutMillis = 30_000) {
            runCatching {
                compose.onNodeWithTag("home-insights-scope-count")
                    .fetchSemanticsNode().config[SemanticsProperties.Text]
                    .joinToString(" ") { it.text }
                    .startsWith("0 ").not()
            }.getOrDefault(false)
        }
        compose.onNodeWithTag("home-insights-scope-count").assertTextContains("istasyon kaydı", substring = true)

        compose.onNodeWithTag("home-insights-scope-1").performClick().assertIsSelected()
        compose.onNodeWithTag("home-insights-scope-label").assertTextContains("Favoriler", substring = true)
        compose.onNodeWithTag("home-insights-scope-2").performClick().assertIsSelected()
        compose.onNodeWithTag("home-insights-scope-label").assertTextContains("Aracıma uygun", substring = true)
        val compatibleCountText = compose.onNodeWithTag("home-insights-scope-count")
            .fetchSemanticsNode().config[SemanticsProperties.Text].joinToString(" ") { it.text }
        val compatibleCount = compatibleCountText.substringBefore(' ').toInt()
        compose.onNodeWithText("Soket").performClick()
        compose.onNodeWithText("Güç").performClick()
        compose.onNodeWithTag("home-insights-mode-3").performClick().assertIsSelected()
        compose.onNodeWithTag("home-insights-scope-label").assertTextContains("Tarife", substring = true)
        compose.onNodeWithTag("home-insights-sort-1").performClick().assertIsSelected()
        compose.onNodeWithTag("home-insights-reset").performClick()
        compose.onNodeWithTag("home-insights-scope-label").assertTextContains("Tüm katalog", substring = true)
        compose.onNodeWithText("Operatör").performClick()
        compose.onNodeWithText("Kaynak: katalog kayıtları", substring = true).assertIsDisplayed()

        compose.onNodeWithTag("home-insights-scope-2").performClick().assertIsSelected()

        compose.onNodeWithTag("home-insights-open-stations").performClick()
        compose.onNodeWithTag("stations-list-scroll").assertIsDisplayed()
        compose.onNodeWithText("Araç uyumlu").assertIsSelected()
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("$compatibleCount nokta").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("$compatibleCount nokta").assertIsDisplayed()
        compose.onNodeWithTag("nav-Map").performClick()
        compose.onNodeWithTag("map-filter-compatible").assertIsDisplayed().assertIsSelected()
    }

    @Test
    fun dashboardOverviewFavoritesMetricOpensStationDiscovery() {
        compose.onNodeWithTag("nav-Home").performClick()
        compose.onNodeWithTag("home-vehicle-card").assertIsDisplayed()
        compose.onNodeWithText("TAHMİNİ MENZİL").assertIsDisplayed()
        val batteryProgress = compose.onNodeWithTag("home-vehicle-battery-progress", useUnmergedTree = true)
            .fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0.64f, batteryProgress.current, 0.001f)
        compose.onNodeWithTag("home-vehicle-card").performClick()
        compose.onNodeWithTag("vehicle-profile-scroll").assertIsDisplayed()
        compose.onNodeWithTag("nav-Home").performClick()
        compose.onNodeWithTag("home-overview-card").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Şarj rehberin").assertIsDisplayed()
        compose.onNodeWithTag("home-overview-favoriler").performClick()
        compose.onNodeWithTag("nav-Stations").assertIsSelected()
        compose.onNodeWithTag("stations-list-scroll").assertIsDisplayed()
        compose.onNodeWithTag("nav-Home").performClick()
        compose.onNodeWithText("Şarj ağları").performScrollTo().assertIsDisplayed()
        val zesCardTag = "home-operator-card-ZES DİJİTAL TİCARET ANONİM ŞİRKETİ"
        val operatorCarousel = compose.onNodeWithTag("home-operator-carousel")
        operatorCarousel.performScrollTo().assertIsDisplayed()
        var zesCardVisible = false
        for (index in 0 until 10) {
            operatorCarousel.performScrollToIndex(index)
            zesCardVisible = runCatching { compose.onNodeWithTag(zesCardTag).assertIsDisplayed(); true }.getOrDefault(false)
            if (zesCardVisible) break
        }
        assertTrue("The ZES operator card should become visible while scrolling the carousel", zesCardVisible)
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("ZES", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag(zesCardTag).assertIsDisplayed().assertHasClickAction().performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("operator-detail-scroll").fetchSemanticsNodes().isNotEmpty() ||
                compose.onAllNodesWithText("Bu istasyon için operatör bilgisi bulunmuyor.").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Bu istasyon için operatör bilgisi bulunmuyor.").assertDoesNotExist()
        compose.onNodeWithTag("operator-detail-scroll").assertIsDisplayed()
        compose.onNodeWithText("ZES", substring = true).assertExists()
        compose.onNodeWithText("Geri dön").performClick()
        compose.onNodeWithTag("nav-Home").assertIsSelected()
    }

    @Test
    fun unfinishedRouteDraftSurvivesTabSwitch() {
        compose.onNodeWithTag("nav-Route").performClick()
        compose.onNodeWithTag("route-sample-vehicle-notice").assertIsDisplayed()
        compose.onNodeWithTag("route-origin-input").performTextClearance()
        compose.onNodeWithTag("route-origin-input").performTextInput("İstanbul")
        compose.onNodeWithTag("route-destination-input").performTextClearance()
        compose.onNodeWithTag("route-destination-input").performTextInput("Eskişehir")

        compose.onNodeWithTag("nav-Home").performClick()
        compose.onNodeWithTag("nav-Route").performClick()

        compose.onNodeWithTag("route-origin-input").assertTextContains("İstanbul", substring = true)
        compose.onNodeWithTag("route-destination-input").assertTextContains("Eskişehir", substring = true)
    }

    @Test
    fun manualEnergyEstimateDoesNotCarryIntoNewStationRouteContext() {
        val repository = object : RoutePlannerRepository {
            override suspend fun planDrivingRoute(origin: String, destination: String) =
                RoutePlanningResult.Failure(RoutePlanningFailure.NoRoadRoute)

            override suspend fun resolvePlaceCandidates(query: String) =
                RoutePlaceSearchResult.Failure(RoutePlanningFailure.PlaceNotFound)
        }
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    var requestKey by remember { mutableStateOf("manual-flow") }
                    MaterialTheme {
                        Column {
                            Button(onClick = { requestKey = "station-flow" }, modifier = Modifier.testTag("route-test-new-context")) {
                                Text("Open a new station route")
                            }
                            RoutePlannerScreen(
                                initialRequestKey = requestKey,
                                initialOrigin = "İstanbul",
                                initialDestination = if (requestKey == "station-flow") "Mayi Hotel, İstanbul" else "Bursa",
                                stationDestinationLabel = if (requestKey == "station-flow") "Mayi Hotel" else null,
                                planDrivingRoute = PlanDrivingRoute(repository),
                                resolveRoutePlaceCandidates = ResolveRoutePlaceCandidates(repository),
                            )
                        }
                    }
                }
            })
        }

        compose.onNodeWithTag("route-distance-input").performTextInput("100")
        compose.onNodeWithText("Mesafeyle enerji tahmini oluştur").performScrollTo().performClick()
        compose.onNodeWithText("Enerji tahmini").performScrollTo().assertIsDisplayed()

        compose.onNodeWithTag("route-test-new-context").performClick()

        compose.onNodeWithText("Mayi Hotel", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Enerji tahmini").assertDoesNotExist()
        compose.onNodeWithTag("route-distance-input").assertTextEquals("")
    }

    @Test
    fun largestTextSettingResizesUiAndKeepsMapCardsReachable() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val repository = VoltaviaSettingsRepository(createVoltaviaSettingsStore(appContext))
        compose.onNodeWithTag("nav-Profile").performClick()
        compose.onNodeWithText("Yazı boyutu").performScrollTo()
        compose.onNodeWithText("Standart").performScrollTo().performClick()
        compose.waitForIdle()
        val standardHeading = compose.onNodeWithText("Profil ve görünüm").performScrollTo()
        val standardHeadingImage = standardHeading.captureToImage().asAndroidBitmap()
        val standardHeadingHeight = standardHeading.fetchSemanticsNode().boundsInRoot.height

        compose.onNodeWithText("En büyük").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("En büyük").assertIsSelected()
        compose.waitUntil(timeoutMillis = 5_000) {
            runBlocking { repository.settings.first().textScale == 1.3f }
        }
        val largeHeading = compose.onNodeWithText("Profil ve görünüm").performScrollTo()
        val largeHeadingImage = largeHeading.captureToImage().asAndroidBitmap()
        val largeHeadingHeight = largeHeading.fetchSemanticsNode().boundsInRoot.height
        assertTrue(
            "The largest in-app text preset must enlarge real screen typography (standard=$standardHeadingHeight, large=$largeHeadingHeight)",
            largeHeadingHeight > standardHeadingHeight,
        )
        assertFalse(
            "The title glyphs must visibly change when the largest text preset is selected",
            standardHeadingImage.sameAs(largeHeadingImage),
        )

        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("nav-Profile").performClick()
        compose.onNodeWithText("En büyük").performScrollTo().assertIsSelected()
        val restoredLargeHeadingHeight = compose.onNodeWithText("Profil ve görünüm")
            .performScrollTo().fetchSemanticsNode().boundsInRoot.height
        assertTrue(
            "The selected text scale must survive activity recreation and remain active",
            restoredLargeHeadingHeight > standardHeadingHeight,
        )

        compose.onNodeWithTag("nav-Map").performClick()
        compose.onNodeWithText("Şarj noktaları").assertIsDisplayed()
        waitForStableMapCards()
        compose.onNodeWithTag("map-station-carousel").performTouchInput { swipeLeft() }
        compose.waitForIdle()
        val snappedCard = compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes()
            .maxBy { it.boundsInRoot.width }
        val carouselBounds = compose.onNodeWithTag("map-station-carousel").fetchSemanticsNode().boundsInRoot
        assertTrue("Large text must keep the snapped card readable", snappedCard.boundsInRoot.width >= carouselBounds.width * .80f)
        assertTrue("Large-text station card must remain inside its carousel viewport", snappedCard.boundsInRoot.left >= carouselBounds.left && snappedCard.boundsInRoot.right <= carouselBounds.right)
        saveScreenshot("voltavia-map-large-text.png")

        compose.onNodeWithTag("nav-Profile").performClick()
        compose.onNodeWithText("Standart").performScrollTo().performClick()
        compose.waitForIdle()
    }

    @Test
    fun narrowSystemAndAppLargeTextKeepsDashboardMapAndSettingsUsableWhenImeAvailable() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val settingsRepository = VoltaviaSettingsRepository(createVoltaviaSettingsStore(appContext))
        val originalAppSettings = runBlocking { settingsRepository.settings.first() }
        val originalFontScale = executeUiShell("settings get system font_scale").trim()
        val originalImeWithHardwareKeyboard = executeUiShell("settings get secure show_ime_with_hard_keyboard").trim()
        val originalWmSize = wmOverride("wm size", executeUiShell("wm size"), "size")
        val originalWmDensity = wmOverride("wm density", executeUiShell("wm density"), "density")

        try {
            executeUiShell("settings put system font_scale 2.0")
            // The headless AVD exposes a hardware keyboard. Explicitly request
            // software IME visibility so this test exercises the narrow layout
            // with the same on-screen keyboard occlusion as a phone user.
            executeUiShell("settings put secure show_ime_with_hard_keyboard 1")
            executeUiShell("wm size 840x2400")
            executeUiShell("wm density 420")
            waitForDeviceConfiguration(fontScale = 2f, widthDp = 320f)

            compose.onNodeWithTag("app-theme-root").assertIsDisplayed()
            val systemScale = AtomicReference<Float>()
            val displayDensity = AtomicReference<Float>()
            compose.activityRule.scenario.onActivity { activity ->
                systemScale.set(activity.resources.configuration.fontScale)
                displayDensity.set(activity.resources.displayMetrics.density)
            }
            assertTrue("The test must configure Android at 200% text", kotlin.math.abs(systemScale.get() - 2f) < .01f)
            val rootWidthDp = compose.onNodeWithTag("app-theme-root").fetchSemanticsNode().boundsInRoot.width / displayDensity.get()
            assertTrue("The test must configure a 320dp viewport, was ${rootWidthDp}dp", rootWidthDp <= 321f)

            // Select the app's additional +30% scale on top of Android's 200%.
            compose.onNodeWithTag("nav-Profile").performClick()
            compose.onNodeWithText("Yazı boyutu").performScrollTo()
            compose.onNodeWithText("En büyük").performScrollTo().performClick()
            compose.waitForIdle()

            compose.onNodeWithTag("nav-Home").performClick()
            compose.onNodeWithTag("nav-Home").assertIsSelected()
            compose.onNodeWithTag("home-dashboard-list").assertIsDisplayed()
            compose.onNodeWithTag("home-brand-block").assertIsDisplayed()
            compose.onNodeWithTag("home-notifications-shortcut").assertIsDisplayed().assertHasClickAction()
            compose.onNodeWithTag("home-map-shortcut").assertIsDisplayed().assertHasClickAction()
            val brandBounds = compose.onNodeWithTag("home-brand-block").fetchSemanticsNode().boundsInRoot
            val actionBounds = compose.onNodeWithTag("home-header-actions").fetchSemanticsNode().boundsInRoot
            assertTrue("Large-text Home actions must sit below the brand without overlap", brandBounds.bottom <= actionBounds.top)
            compose.onNodeWithTag("home-dashboard-list").performScrollToIndex(1)
            compose.onNodeWithTag("home-quick-actions-row").assertIsDisplayed()
            listOf("Harita", "Şarj ara", "Yol planı", "Aracım").forEach { action ->
                compose.onNodeWithTag("home-action-$action").performScrollTo().assertIsDisplayed().assertHasClickAction()
                compose.onNodeWithText(action).assertIsDisplayed()
            }
            // Target the LazyColumn item by index because a very large text scale
            // can fling past short content during a test swipe.
            compose.onNodeWithTag("home-dashboard-list").performScrollToIndex(1)
            compose.onNodeWithTag("home-vehicle-card").assertIsDisplayed()
            compose.onNodeWithText("Togg T10X · V1 RWD Uzun Menzil").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("home-dashboard-list").performScrollToIndex(2)
            compose.onNodeWithTag("home-overview-card").assertIsDisplayed()
            compose.onNodeWithTag("home-dashboard-list").performScrollToIndex(6)
            compose.onNodeWithTag("home-nearby-summary").performScrollTo()
            compose.onNodeWithText("Yakınındaki istasyonlar").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Konumuna göre aramak için haritayı aç.").assertIsDisplayed()

            // Search remains reachable while the software keyboard consumes most
            // of the already narrow viewport when this AVD can render its IME.
            // Headless AVDs do not expose an IME window, so the same test still
            // verifies the narrow viewport controls without claiming keyboard coverage.
            compose.onNodeWithTag("nav-Map").performClick()
            compose.onNodeWithTag("map-search-field").assertIsDisplayed()
            compose.onNodeWithTag("map-search-field").performClick().performTextInput("ZES")
            val mapImeVisible = waitForImeVisibleIfAvailable()
            compose.onNodeWithTag("map-search-field").assertTextContains("ZES")
            if (mapImeVisible) assertImeVisibleNow("The map search should open the software keyboard when available")
            compose.onNodeWithTag("map-filter-open").assertIsDisplayed().performClick()
            compose.waitUntil(timeoutMillis = 10_000) {
                compose.onAllNodesWithTag("map-filter-list").fetchSemanticsNodes().isNotEmpty()
            }
            // Opening the modal intentionally transfers focus and lets Android
            // dismiss the search IME; the filter list owns its own bounded scroll.
            compose.onNodeWithTag("map-filter-list").performTouchInput { swipeUp() }
            compose.onNodeWithTag("map-filter-list").performScrollToIndex(14)
            compose.onNodeWithText("Sonuçları göster").performScrollTo().assertIsDisplayed().performClick()
            compose.waitForIdle()
            dismissSearchKeyboard()

            // Profile is a single scroll viewport. With the accent field focused,
            // the user can still reach and activate a lower settings destination.
            compose.onNodeWithTag("nav-Profile").performClick()
            val accentField = compose.onNodeWithTag("profile-accent-field").performScrollTo()
            accentField.performClick()
            accentField.performTextClearance()
            accentField.performTextInput("#176B3B")
            val profileImeVisible = waitForImeVisibleIfAvailable()
            accentField.assertIsDisplayed()
            compose.onNodeWithText("Aracım").performScrollTo().assertIsDisplayed()
            if (profileImeVisible) assertImeVisibleNow("The profile IME should remain open while its settings list scrolls")
            compose.onNodeWithText("Aracı değiştir veya düzenle →").performScrollTo().assertIsDisplayed().performClick()
            compose.onNodeWithText("Araç profilim").assertIsDisplayed()
            val vehicleViewport = compose.onNodeWithTag("vehicle-profile-scroll").fetchSemanticsNode().boundsInRoot
            val saveVehicle = compose.onNodeWithText("Araç profilini kaydet").performScrollTo().assertIsDisplayed().assertHasClickAction()
            val saveBounds = saveVehicle.fetchSemanticsNode().boundsInRoot
            assertTrue("The vehicle save action must fit the narrow form viewport", saveBounds.left >= vehicleViewport.left && saveBounds.right <= vehicleViewport.right)

        } finally {
            val restoreFailures = mutableListOf<String>()
            runCatching {
                runBlocking {
                    settingsRepository.saveTheme(
                        preset = originalAppSettings.themePreset,
                        darkMode = originalAppSettings.darkMode,
                        accentHex = originalAppSettings.accentHex,
                        textScale = originalAppSettings.textScale,
                        useSystemTheme = originalAppSettings.useSystemTheme,
                    )
                    val restored = settingsRepository.settings.first()
                    check(
                        restored.themePreset == originalAppSettings.themePreset &&
                            restored.darkMode == originalAppSettings.darkMode &&
                            restored.useSystemTheme == originalAppSettings.useSystemTheme &&
                            restored.accentHex == originalAppSettings.accentHex &&
                            restored.textScale == originalAppSettings.textScale,
                    ) { "App theme, accent, and text settings did not return to their original values." }
                }
            }.onFailure { restoreFailures += "app theme/text settings: ${it.message}" }
            fun restore(command: String) {
                runCatching { executeUiShell(command) }.onFailure { restoreFailures += "$command: ${it.message}" }
            }
            restore(wmRestoreCommand("wm size", originalWmSize))
            restore(wmRestoreCommand("wm density", originalWmDensity))
            restore(if (originalFontScale == "null" || originalFontScale.isBlank()) {
                "settings delete system font_scale"
            } else {
                "settings put system font_scale $originalFontScale"
            })
            restore(if (originalImeWithHardwareKeyboard == "null" || originalImeWithHardwareKeyboard.isBlank()) {
                "settings delete secure show_ime_with_hard_keyboard"
            } else {
                "settings put secure show_ime_with_hard_keyboard $originalImeWithHardwareKeyboard"
            })
            assertTrue("Failed to restore AVD settings: ${restoreFailures.joinToString()}", restoreFailures.isEmpty())
            assertEquals(originalFontScale, executeUiShell("settings get system font_scale").trim())
            assertEquals(originalWmSize, wmOverride("wm size", executeUiShell("wm size"), "size"))
            assertEquals(originalWmDensity, wmOverride("wm density", executeUiShell("wm density"), "density"))
        }
    }

    @Test
    fun stationRadiusRepositoryWritesAndValidatesPersistedValue() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val path = context.cacheDir.resolve("radius-${System.nanoTime()}.preferences_pb").absolutePath.toPath()
        val repository = VoltaviaSettingsRepository(
            createSettingsStore(
                OkioStorage(
                    fileSystem = FileSystem.SYSTEM,
                    serializer = PreferencesSerializer,
                    producePath = { path },
                ),
            ),
        )

        repository.saveStationRadius(15.0)
        assertEquals("Saved radius should be visible through the DataStore flow", 15.0, repository.settings.first().radiusKm)
        repository.saveStationRadius(300.0)
        assertEquals("Out-of-range radius must clear instead of persisting", null, repository.settings.first().radiusKm)
        repository.saveStationRadius(5.0)
        repository.saveStationRadius(null)
        assertEquals("Clearing the filter should remove the stored radius", null, repository.settings.first().radiusKm)
    }

    @Test
    fun partialAccentDraftCannotReplaceSavedHexWhenDarkModeChanges() {
        compose.onNodeWithTag("nav-Profile").performClick()
        compose.onNodeWithTag("profile-settings-scroll").assertIsDisplayed()
        compose.onNodeWithText("Açık").performScrollTo().performClick().assertIsSelected()
        compose.waitForIdle()
        val accentField = compose.onNodeWithTag("profile-accent-field")
        accentField.performScrollTo().performClick()
        accentField.performTextClearance()
        accentField.performTextInput("#1A2B3C")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onNodeWithTag("profile-accent-field").fetchSemanticsNode().config
                .get(SemanticsProperties.EditableText).text.contains("1A2B3C")
        }
        accentField.performTextClearance()
        accentField.performTextInput("#1A")
        compose.onNodeWithText("Koyu").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onNodeWithTag("profile-accent-field").fetchSemanticsNode().config
                .get(SemanticsProperties.EditableText).text.contains("1A2B3C")
        }
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("nav-Profile").performClick()
        val restoredAccent = compose.onNodeWithTag("profile-accent-field")
        restoredAccent.performScrollTo().assertTextContains("1A2B3C")
    }

    @Test
    fun customAccentShowsLiveWcagContrastPreview() {
        compose.onNodeWithTag("nav-Profile").performClick()
        val accentField = compose.onNodeWithTag("profile-accent-field")
        accentField.performScrollTo().performClick()
        accentField.performTextClearance()
        accentField.performTextInput("#FFFF00")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("profile-accent-contrast-preview").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("profile-accent-contrast-preview").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Vurgu rengi metin kontrastı", substring = true).assertIsDisplayed()
        compose.onNodeWithContentDescription("Vurgu düğmesi metin kontrastı", substring = true).assertIsDisplayed()
    }

    @Test
    fun quickAccentSwatchAppliesAndPersistsAcrossActivityRecreation() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val repository = VoltaviaSettingsRepository(createVoltaviaSettingsStore(appContext))
        val original = runBlocking { repository.settings.first() }
        try {
            compose.onNodeWithTag("nav-Profile").performClick()
            val emerald = compose.onNodeWithTag("profile-accent-swatch-008a5b")
            emerald.performScrollTo().performClick()
            compose.waitUntil(timeoutMillis = 5_000) {
                runBlocking { repository.settings.first().accentHex == "008A5B" }
            }
            compose.onNodeWithTag("profile-accent-swatch-008a5b").assertIsSelected()

            compose.activityRule.scenario.recreate()
            compose.onNodeWithTag("nav-Profile").performClick()
            compose.onNodeWithTag("profile-accent-swatch-008a5b").performScrollTo().assertIsSelected()
        } finally {
            runBlocking {
                repository.saveTheme(
                    preset = original.themePreset,
                    darkMode = original.darkMode,
                    accentHex = original.accentHex,
                    textScale = original.textScale,
                    useSystemTheme = original.useSystemTheme,
                )
            }
        }
    }

    @Test
    fun themeChosenInProfileSurvivesActivityRecreation() {
        compose.onNodeWithTag("nav-Profile").performClick()
        val violetTheme = compose.onNodeWithTag("theme-preset-violet")
        violetTheme.performScrollTo().performClick()
        compose.onNodeWithTag("theme-preset-violet").assertIsSelected()

        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("nav-Profile").performClick()
        compose.onNodeWithTag("theme-preset-violet").performScrollTo().assertIsSelected()
    }

    @Test
    fun systemAppearanceChoicePersistsAcrossActivityRecreation() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val repository = VoltaviaSettingsRepository(createVoltaviaSettingsStore(appContext))
        val original = runBlocking { repository.settings.first() }
        try {
            compose.onNodeWithTag("nav-Profile").performClick()
            compose.onNodeWithTag("profile-appearance-system").performScrollTo().performClick().assertIsSelected()
            compose.waitUntil(timeoutMillis = 5_000) {
                runBlocking { repository.settings.first().useSystemTheme }
            }

            compose.activityRule.scenario.recreate()
            compose.onNodeWithTag("nav-Profile").performClick()
            compose.onNodeWithTag("profile-appearance-system").performScrollTo().assertIsSelected()
        } finally {
            runBlocking {
                repository.saveTheme(
                    preset = original.themePreset,
                    darkMode = original.darkMode,
                    accentHex = original.accentHex,
                    textScale = original.textScale,
                    useSystemTheme = original.useSystemTheme,
                )
            }
        }
    }

    @Test
    fun explicitLightAndDarkAppearanceRepaintAndPersist() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val repository = VoltaviaSettingsRepository(createVoltaviaSettingsStore(appContext))
        val original = runBlocking { repository.settings.first() }
        try {
            compose.onNodeWithTag("nav-Profile").performClick()
            compose.onNodeWithTag("profile-appearance-light").performScrollTo().performClick()
            compose.waitUntil(timeoutMillis = 5_000) {
                runBlocking {
                    val settings = repository.settings.first()
                    !settings.darkMode && !settings.useSystemTheme
                }
            }
            val lightCanvas = compose.onNodeWithTag("app-theme-root")
                .captureToImage().toPixelMap()[20, 100]

            compose.onNodeWithTag("profile-appearance-dark").performScrollTo().performClick()
            compose.waitUntil(timeoutMillis = 5_000) {
                runBlocking {
                    val settings = repository.settings.first()
                    settings.darkMode && !settings.useSystemTheme
                }
            }
            compose.waitUntil(timeoutMillis = 5_000) {
                compose.onNodeWithTag("app-theme-root")
                    .captureToImage().toPixelMap()[20, 100] != lightCanvas
            }
            compose.onNodeWithTag("profile-appearance-dark").assertIsSelected()
            val darkCanvas = compose.onNodeWithTag("app-theme-root")
                .captureToImage().toPixelMap()[20, 100]
            assertNotEquals("Dark appearance must recolor the app surface, not only the selection chip", lightCanvas, darkCanvas)

            compose.activityRule.scenario.recreate()
            compose.onNodeWithTag("nav-Profile").performClick()
            compose.onNodeWithTag("profile-appearance-dark").performScrollTo().assertIsSelected()
            val restoredDarkCanvas = compose.onNodeWithTag("app-theme-root")
                .captureToImage().toPixelMap()[20, 100]
            assertEquals("Dark appearance must remain active after recreation", darkCanvas, restoredDarkCanvas)
        } finally {
            runBlocking {
                repository.saveTheme(
                    preset = original.themePreset,
                    darkMode = original.darkMode,
                    accentHex = original.accentHex,
                    textScale = original.textScale,
                    useSystemTheme = original.useSystemTheme,
                )
            }
        }
    }

    @Test
    fun themePresetsRemainScrollableAndInBoundsAt320DpAnd200PercentText() {
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply {
                setContent {
                    val deviceDensity = LocalDensity.current.density
                    CompositionLocalProvider(LocalDensity provides Density(deviceDensity, fontScale = 2f)) {
                        VoltaviaTheme(preset = ThemePreset.EnergyGlass, darkMode = false) {
                            Column(
                                Modifier.width(320.dp).height(700.dp).verticalScroll(rememberScrollState())
                                    .testTag("narrow-large-text-theme-list"),
                            ) {
                                ThemePresetPicker(
                                    selected = ThemePreset.EnergyGlass,
                                    darkMode = false,
                                    accentOverride = null,
                                    onSelected = {},
                                )
                            }
                        }
                    }
                }
            })
        }
        compose.waitForIdle()

        val viewport = compose.onNodeWithTag("narrow-large-text-theme-list").fetchSemanticsNode().boundsInRoot
        ThemePreset.entries.forEach { preset ->
            val cardDescription = "${preset.title} · açık görünüm · ${if (preset.isGlass) "cam yüzeyler" else "saten yüzeyler"} · ${if (preset == ThemePreset.EnergyGlass) "seçili" else "temayı uygula"}"
            val card = compose.onNodeWithContentDescription(cardDescription)
            card.performScrollTo().assertIsDisplayed()
            val bounds = card.fetchSemanticsNode().boundsInRoot
            assertTrue("${preset.title} theme card must fit within 320dp viewport", bounds.left >= viewport.left && bounds.right <= viewport.right)
        }
        compose.onNodeWithContentDescription("Enerji camı", substring = true).assertIsSelected()
    }

    private fun saveScreenshot(fileName: String) {
        val bitmap = compose.onNodeWithTag("app-theme-root").captureToImage().asAndroidBitmap()
        val outputFile = File(InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null), fileName)
        FileOutputStream(outputFile).use { output -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, output) }
    }

    private fun waitForStableMapCards() {
        compose.waitUntil(timeoutMillis = 15_000) {
            if (compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes().isEmpty()) {
                false
            } else {
                Thread.sleep(250)
                compose.onAllNodesWithTag("map-station-card").fetchSemanticsNodes().isNotEmpty()
            }
        }
        compose.waitForIdle()
    }

    private fun dismissSearchKeyboard() {
        compose.activityRule.scenario.onActivity { activity ->
            val focusedView = activity.currentFocus ?: activity.window.decorView
            val inputMethodManager = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(focusedView.windowToken, 0)
            focusedView.clearFocus()
        }
        compose.waitForIdle()
    }

    private fun waitForImeVisibleIfAvailable(): Boolean = runCatching {
        compose.waitUntil(timeoutMillis = 2_000) { imeVisibleNow() }
    }.isSuccess

    private fun waitForDeviceConfiguration(fontScale: Float, widthDp: Float) {
        compose.waitUntil(timeoutMillis = 15_000) {
            runCatching {
                var currentFontScale = 0f
                var currentWidthDp = 0
                compose.activityRule.scenario.onActivity { activity ->
                    currentFontScale = activity.resources.configuration.fontScale
                    currentWidthDp = activity.resources.configuration.screenWidthDp
                }
                kotlin.math.abs(currentFontScale - fontScale) < .01f && kotlin.math.abs(currentWidthDp - widthDp) <= 1f
            }.getOrDefault(false)
        }
    }

    @Test
    fun chargingHistoryExplainsProviderBoundaryAndOpensStationCatalog() {
        repeat(8) { compose.onNodeWithTag("home-dashboard-list").performTouchInput { swipeUp() } }
        compose.onNodeWithText("ŞARJ GEÇMİŞİ").performClick()
        compose.onNodeWithTag("charging-history-scroll").assertIsDisplayed()
        compose.onNodeWithTag("history-connect-title").assertIsDisplayed()
        compose.onNodeWithTag("history-connection-state").assertIsDisplayed()
        compose.onNodeWithText("kayıt bekleniyor").assertIsDisplayed()
        compose.onNodeWithTag("history-source-boundary").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("history-open-stations").performScrollTo().performClick()
        compose.onNodeWithTag("stations-list-scroll").assertIsDisplayed()
    }

    private fun executeUiShell(command: String): String {
        val descriptor = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
        return android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).bufferedReader().use { it.readText() }
    }

    private fun wmOverride(command: String, output: String, property: String): String? {
        val regex = Regex("(?m)^Override ${Regex.escape(property)}: ([^\\r\\n]+)$")
        return regex.find(output)?.groupValues?.get(1)?.trim()?.takeUnless { it.equals("none", ignoreCase = true) }
    }

    private fun wmRestoreCommand(command: String, override: String?): String =
        override?.let { "$command $it" } ?: "$command reset"

    private fun assertImeVisibleNow(message: String) {
        assertTrue(message, imeVisibleNow())
    }

    private fun imeVisibleNow(): Boolean {
        val visible = AtomicBoolean(false)
        compose.activityRule.scenario.onActivity { activity ->
            val insets = activity.window.decorView.rootWindowInsets
            visible.set(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    insets?.isVisible(WindowInsets.Type.ime()) == true
                } else {
                    insets?.systemWindowInsetBottom?.let { it > 0 } == true
                },
            )
        }
        return visible.get()
    }

    /** Uses MapLibre's own native overlay projection for an actual rendered marker target. */
    private fun MapState.projectToMapOverlay(position: Position): DpOffset? {
        val projection = javaClass.methods.firstOrNull { method ->
            method.name.startsWith("overlayScreenLocationFromPosition") &&
                method.parameterTypes.contentEquals(arrayOf(Position::class.java))
        } ?: return null
        return runCatching { projection.invoke(this, position) as? DpOffset }.getOrNull()
    }
}
