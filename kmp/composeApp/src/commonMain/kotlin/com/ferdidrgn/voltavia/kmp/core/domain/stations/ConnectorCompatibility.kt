package com.ferdidrgn.voltavia.kmp.core.domain.stations

/** Connector labels from different station feeds often differ only in spacing or hyphens. */
fun areConnectorsCompatible(first: String, second: String): Boolean =
    normalizeConnector(first) == normalizeConnector(second)

fun normalizeConnector(value: String): String = value.uppercase().filterNot { it.isWhitespace() || it == '-' }
