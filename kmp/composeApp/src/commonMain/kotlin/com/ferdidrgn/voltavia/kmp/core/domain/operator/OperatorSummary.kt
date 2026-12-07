package com.ferdidrgn.voltavia.kmp.core.domain.operator

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation

/** Catalog-backed operator totals for the dashboard and operator discovery entry points. */
data class OperatorSummary(
    val name: String,
    val stationCount: Int,
)

/**
 * Aggregates stations by operator identity while keeping display names deterministic.
 * Unknown and blank source labels are omitted instead of being presented as companies.
 */
fun summarizeOperators(
    stations: List<ChargingStation>,
    limit: Int = 10,
): List<OperatorSummary> {
    if (limit <= 0) return emptyList()

    return stations.asSequence()
        .distinctBy(ChargingStation::id)
        .mapNotNull { station ->
            val displayName = station.operatorName.trim()
            val identity = normalizeOperatorIdentity(displayName)
            if (!isKnownOperatorName(displayName)) null else identity to displayName
        }
        .groupBy({ it.first }, { it.second })
        .map { (_, names) ->
            val displayName = names.groupingBy { it }.eachCount()
                .maxWith(compareBy<Map.Entry<String, Int>> { it.value }.thenByDescending { it.key })
                .key
            OperatorSummary(name = displayName, stationCount = names.size)
        }
        .sortedWith(compareByDescending<OperatorSummary> { it.stationCount }.thenBy { it.name.lowercase().replace("\u0307", "") })
        .take(limit)
}

/** Returns false for blank and source-generated “operator unknown” labels. */
fun isKnownOperatorName(name: String): Boolean =
    normalizeOperatorIdentity(name).let { it.isNotBlank() && it !in UNKNOWN_OPERATORS }

private fun normalizeOperatorIdentity(name: String): String =
    name.trim().lowercase().replace("\u0307", "")

private val UNKNOWN_OPERATORS = setOf(
    "bilinmiyor",
    "unknown",
    "unknown operator",
    "işletmeci kaydı yok",
    "işletmeci bilinmiyor",
    // This is the exact fallback emitted by the EPDK catalog parser. Its
    // capital dotted I is normalized to plain `i` by normalizeOperatorIdentity.
    "isletmeci bilgisi yok",
    "işletmeci bilgisi yok",
    "firma belirtilmemiş",
    "not listed",
    "-",
)
