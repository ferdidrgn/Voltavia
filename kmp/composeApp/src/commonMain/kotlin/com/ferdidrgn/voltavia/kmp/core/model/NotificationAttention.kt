package com.ferdidrgn.voltavia.kmp.core.model

/**
 * Current in-app attention state shared by the Home badge and status center.
 * It is not an unread-push count; it only reflects actionable app/catalog failures.
 */
fun hasNotificationAttention(
    catalogLoadFailed: Boolean,
    catalogRefreshWarning: String?,
    nearbyFailure: String?,
): Boolean = catalogLoadFailed ||
    !catalogRefreshWarning.isNullOrBlank() ||
    !nearbyFailure.isNullOrBlank()
