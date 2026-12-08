package com.ferdidrgn.voltavia.kmp.core.domain.history

import com.ferdidrgn.voltavia.kmp.core.model.ManualChargeEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ManualChargeEntriesTest {
    @Test
    fun olderNewEntryIsRejectedAtLimitInsteadOfBeingSilentlyDropped() {
        val existing = listOf(
            ManualChargeEntry("newest", "2026-12-01", 20.0),
            ManualChargeEntry("older", "2026-11-01", 15.0),
        )

        assertNull(upsertManualChargeEntry(existing, ManualChargeEntry("late-entry", "2026-01-01", 9.0), maxEntries = 2))
    }

    @Test
    fun updatingExistingEntryRemainsPossibleAtLimitAndPreservesEveryEntry() {
        val existing = listOf(
            ManualChargeEntry("first", "2026-01-01", 10.0),
            ManualChargeEntry("second", "2026-02-01", 20.0),
        )

        val updated = upsertManualChargeEntry(existing, ManualChargeEntry("first", "2025-01-01", 11.0), maxEntries = 2)

        assertEquals(listOf("first", "second"), updated?.map { it.id })
        assertEquals(11.0, updated?.first()?.energyKwh)
    }
}
