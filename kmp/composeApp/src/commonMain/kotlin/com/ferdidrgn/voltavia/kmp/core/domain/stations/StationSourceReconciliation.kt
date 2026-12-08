package com.ferdidrgn.voltavia.kmp.core.domain.stations

import com.ferdidrgn.voltavia.kmp.core.model.ChargingStation
import com.ferdidrgn.voltavia.kmp.core.domain.geo.calculateDistanceKm

/** Result of conservative reconciliation: unmatched community records remain independently visible. */
data class StationSourceReconciliation(
    val regulatorStations: List<ChargingStation>,
    val unmatchedCommunityStations: List<ChargingStation>,
    val matchedCommunityCount: Int,
    /** Community IDs map to regulator IDs only after identity and proximity both match. */
    val communityStationAliases: Map<String, String> = emptyMap(),
)

/** Add the current catalog identity for matched community favorites without discarding their IDs. */
fun expandStationFavoriteIds(
    favoriteIds: Set<String>,
    communityStationAliases: Map<String, String>,
): Set<String> = favoriteIds + communityStationAliases
    .filterKeys { it in favoriteIds }
    .values

/** Remove only a duplicate regulator ID when the corresponding OSM favorite is retained. */
fun removeDuplicateMatchedFavoriteIds(
    favoriteIds: Set<String>,
    communityStationAliases: Map<String, String>,
): Set<String> = favoriteIds - communityStationAliases
    .filter { (communityId, regulatorId) -> communityId in favoriteIds && regulatorId in favoriteIds }
    .values

/** Toggle the stable identity for a visible row, removing a legacy duplicate pair atomically. */
fun favoriteIdsToToggleForStation(
    stationId: String,
    favoriteIds: Set<String>,
    communityStationAliases: Map<String, String>,
): Set<String> {
    val communityId = communityStationAliases.entries.firstOrNull { it.value == stationId }?.key
        ?: return setOf(stationId)
    val hasCommunityFavorite = communityId in favoriteIds
    val hasRegulatorFavorite = stationId in favoriteIds
    return when {
        hasCommunityFavorite && hasRegulatorFavorite -> setOf(communityId, stationId)
        hasCommunityFavorite -> setOf(communityId)
        hasRegulatorFavorite -> setOf(stationId)
        else -> setOf(communityId)
    }
}

/**
 * Reconcile regulator and community points only when proximity and a useful identity agree.
 * Proximity alone is not identity: adjacent chargers and separate operators must remain visible.
 */
fun reconcileStationSources(
    regulatorStations: List<ChargingStation>,
    communityStations: List<ChargingStation>,
    maxDistanceKm: Double = 0.12,
): StationSourceReconciliation {
    require(maxDistanceKm.isFinite() && maxDistanceKm > 0.0)
    val mergedById = linkedMapOf<String, ChargingStation>()
    val claimedRegulatorIds = mutableSetOf<String>()
    val aliases = linkedMapOf<String, String>()
    val matches = communityStations.flatMap { community ->
        regulatorStations.mapNotNull { regulator ->
            val distance = distanceKm(regulator, community) ?: return@mapNotNull null
            if (distance > maxDistanceKm) return@mapNotNull null
            val confidence = identityConfidence(regulator, community) ?: return@mapNotNull null
            Match(community, regulator, distance, confidence)
        }
    }.sortedWith(
        compareByDescending<Match> { it.identityConfidence }
            .thenBy { it.distanceKm }
            .thenBy { it.community.id }
            .thenBy { it.regulator.id },
    )
    val claimedCommunityIds = mutableSetOf<String>()
    matches.forEach { match ->
        if (match.community.id !in claimedCommunityIds && match.regulator.id !in claimedRegulatorIds) {
            claimedCommunityIds += match.community.id
            claimedRegulatorIds += match.regulator.id
            aliases[match.community.id] = match.regulator.id
            val current = mergedById[match.regulator.id] ?: match.regulator
            mergedById[match.regulator.id] = mergeKnownFacts(current, match.community)
        }
    }
    val unmatched = communityStations.filter { it.id !in aliases }

    return StationSourceReconciliation(
        regulatorStations = regulatorStations.map { mergedById[it.id] ?: it },
        unmatchedCommunityStations = unmatched,
        matchedCommunityCount = aliases.size,
        communityStationAliases = aliases,
    )
}

private data class Match(
    val community: ChargingStation,
    val regulator: ChargingStation,
    val distanceKm: Double,
    val identityConfidence: Int,
)

private fun identityConfidence(regulator: ChargingStation, community: ChargingStation): Int? {
    val regulatorName = meaningfulIdentity(regulator.name)
    val communityName = meaningfulIdentity(community.name)
    val regulatorOperator = meaningfulIdentity(regulator.operatorName)
    val communityOperator = meaningfulIdentity(community.operatorName)
    val regulatorAddress = meaningfulIdentity(regulator.address)
    val communityAddress = meaningfulIdentity(community.address)

    val identityMatches = listOf(
        regulatorName != null && regulatorName == communityName,
        regulatorOperator != null && regulatorOperator == communityOperator,
        regulatorAddress != null && regulatorAddress == communityAddress,
    ).count { it }
    return identityMatches.takeIf { it >= 2 }
}

private fun mergeKnownFacts(regulator: ChargingStation, community: ChargingStation): ChargingStation {
    val connectors = regulator.connectors.ifEmpty { community.connectors }
    val powerKw = regulator.powerKw ?: community.powerKw
    val address = regulator.address.takeUnless(::isMissingAddress) ?: community.address
    val operatorName = regulator.operatorName.takeUnless(::isMissingIdentity) ?: community.operatorName
    val name = regulator.name.takeUnless(::isMissingStationName) ?: community.name
    return regulator.copy(
        name = name,
        operatorName = operatorName,
        address = address,
        city = regulator.city ?: community.city,
        district = regulator.district ?: community.district,
        connectors = connectors,
        powerKw = powerKw,
        sourceLabel = if (community.sourceLabel.startsWith("Kaydedilmiş OpenStreetMap")) {
            "EPDK + kaydedilmiş OSM bilgisi · uygunluk/tarife güncel değil"
        } else {
            "EPDK + OpenStreetMap · kimlik ve konum eşleşmesi"
        },
        updatedAtLabel = listOf(regulator.updatedAtLabel, community.updatedAtLabel)
            .filter(String::isNotBlank).distinct().joinToString(" · "),
        connectorsFact = if (regulator.connectors.isNotEmpty()) regulator.connectorsFact else community.connectorsFact,
        powerFact = if (regulator.powerKw != null) regulator.powerFact else community.powerFact,
    )
}

private fun distanceKm(first: ChargingStation, second: ChargingStation): Double? {
    val firstLat = first.latitude ?: return null
    val firstLon = first.longitude ?: return null
    val secondLat = second.latitude ?: return null
    val secondLon = second.longitude ?: return null
    return calculateDistanceKm(firstLat, firstLon, secondLat, secondLon)
}

private fun meaningfulIdentity(value: String?): String? {
    val normalized = value?.lowercase()
        ?.replace('ı', 'i')?.replace('ğ', 'g')?.replace('ü', 'u')
        ?.replace('ş', 's')?.replace('ö', 'o')?.replace('ç', 'c')
        ?.filter(Char::isLetterOrDigit)
        ?.takeIf { it.length >= 4 }
        ?: return null
    if (normalized in GENERIC_IDENTITIES) return null
    return normalized
}

private fun isMissingIdentity(value: String): Boolean = meaningfulIdentity(value) == null
private fun isMissingStationName(value: String): Boolean = isMissingIdentity(value) || value == "İsimsiz şarj istasyonu"
private fun isMissingAddress(value: String): Boolean = isMissingIdentity(value) || value == "Adres kaydı yok"

private val GENERIC_IDENTITIES = setOf(
    "topluluksarjnoktasi",
    "isimsizsarjistasyonu",
    "isletmecibilgisiyok",
    "isletmecikaydivok",
    "adresbilgisiyok",
    "adreskaydivok",
    "unknown",
    "unnamed",
)
