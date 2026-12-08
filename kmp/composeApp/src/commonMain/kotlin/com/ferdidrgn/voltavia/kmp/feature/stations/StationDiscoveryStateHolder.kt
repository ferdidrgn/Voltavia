package com.ferdidrgn.voltavia.kmp.feature.stations

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.ferdidrgn.voltavia.kmp.feature.stations.domain.toggleStationFavorite

data class StationDiscoveryState(
    val query: String = "",
    val operatorName: String? = null,
    val filter: String = "Tümü",
    val connector: String? = null,
    val radiusKm: Double? = null,
    val city: String? = null,
    val district: String? = null,
    val sortMode: String = "Yakına göre",
    val favoriteIds: Set<String> = emptySet(),
)

/** User intents for the shared map/list discovery feature. */
sealed interface StationDiscoveryAction {
    data class QueryChanged(val value: String) : StationDiscoveryAction
    data class OperatorSelected(val value: String?) : StationDiscoveryAction
    data class FilterSelected(val value: String) : StationDiscoveryAction
    data class ConnectorSelected(val value: String?) : StationDiscoveryAction
    data class RadiusSelected(val value: Double?) : StationDiscoveryAction
    data class RegionSelected(val city: String?, val district: String?) : StationDiscoveryAction
    data class SortSelected(val value: String) : StationDiscoveryAction
    data class FavoritesChanged(val values: Set<String>) : StationDiscoveryAction
    data class PreferencesRestored(
        val filter: String,
        val operatorName: String? = null,
        val connector: String?,
        val city: String?,
        val district: String?,
        val sortMode: String,
        val favoriteIds: Set<String>,
        val radiusKm: Double? = null,
    ) : StationDiscoveryAction
}

/** Pure reducer keeps discovery behavior platform-independent and easy to reason about. */
fun reduceStationDiscoveryState(
    state: StationDiscoveryState,
    action: StationDiscoveryAction,
): StationDiscoveryState = when (action) {
    is StationDiscoveryAction.QueryChanged -> state.copy(query = action.value)
    is StationDiscoveryAction.OperatorSelected -> state.copy(operatorName = action.value?.takeIf(String::isNotBlank))
    is StationDiscoveryAction.FilterSelected -> state.copy(filter = action.value)
    is StationDiscoveryAction.ConnectorSelected -> state.copy(connector = action.value)
    is StationDiscoveryAction.RadiusSelected -> state.copy(radiusKm = action.value)
    is StationDiscoveryAction.RegionSelected -> state.copy(
        city = action.city,
        district = action.district.takeIf { action.city != null },
    )
    is StationDiscoveryAction.SortSelected -> state.copy(sortMode = action.value)
    is StationDiscoveryAction.FavoritesChanged -> state.copy(favoriteIds = action.values)
    is StationDiscoveryAction.PreferencesRestored -> state.copy(
        filter = action.filter,
        operatorName = action.operatorName?.trim()?.takeIf(String::isNotEmpty),
        connector = action.connector,
        city = action.city,
        district = action.district.takeIf { action.city != null },
        sortMode = action.sortMode,
        favoriteIds = action.favoriteIds,
        radiusKm = action.radiusKm?.takeIf { it.isFinite() && it in 1.0..30.0 },
    )
}

/** MVI state holder shared by the map, station list, and home summary. */
class StationDiscoveryStateHolder(initialState: StationDiscoveryState = StationDiscoveryState()) {
    private val _state = MutableStateFlow(initialState)
    private val favoriteMutationMutex = Mutex()
    val state: StateFlow<StationDiscoveryState> = _state.asStateFlow()

    fun dispatch(action: StationDiscoveryAction) {
        _state.update { current -> reduceStationDiscoveryState(current, action) }
    }

    /** Serialize favorite writes and derive each mutation from the latest applied state. */
    suspend fun updateFavoritesPersisted(
        persist: suspend (Set<String>) -> Unit,
        transform: (Set<String>) -> Set<String>,
    ): Set<String> = favoriteMutationMutex.withLock {
        val current = _state.value.favoriteIds
        val updated = transform(current)
        if (updated != current) {
            persist(updated)
            dispatch(StationDiscoveryAction.FavoritesChanged(updated))
        }
        updated
    }

    suspend fun toggleFavoritePersisted(
        stationId: String,
        persist: suspend (Set<String>) -> Unit,
    ): Set<String> = toggleFavoritesPersisted(setOf(stationId), persist)

    /** Toggle a logical favorite represented by one or several source IDs as one atomic mutation. */
    suspend fun toggleFavoritesPersisted(
        stationIds: Set<String>,
        persist: suspend (Set<String>) -> Unit,
    ): Set<String> {
        require(stationIds.isNotEmpty())
        return updateFavoritesPersisted(persist) { current ->
            if (stationIds.any { it in current }) current - stationIds else current + stationIds
        }
    }
}
