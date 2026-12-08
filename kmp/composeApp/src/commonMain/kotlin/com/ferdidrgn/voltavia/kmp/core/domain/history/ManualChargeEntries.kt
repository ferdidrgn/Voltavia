package com.ferdidrgn.voltavia.kmp.core.domain.history

import com.ferdidrgn.voltavia.kmp.core.model.ManualChargeEntry

/** Returns null instead of silently dropping a user's entry at the storage limit. */
fun upsertManualChargeEntry(
    current: List<ManualChargeEntry>,
    entry: ManualChargeEntry,
    maxEntries: Int = 500,
): List<ManualChargeEntry>? {
    if (maxEntries <= 0) return null
    val isUpdate = current.any { it.id == entry.id }
    if (!isUpdate && current.size >= maxEntries) return null

    return (current.filterNot { it.id == entry.id } + entry).sortedBy { it.dateIso }
}
