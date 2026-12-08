package com.ferdidrgn.voltavia.kmp.core.util

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

/** Stable Turkish decimal rendering shared by Android and Wasm Compose targets. */
fun formatDecimalTr(value: Double, fractionDigits: Int): String {
    if (!value.isFinite() || fractionDigits !in 0..6) return "—"
    val factor = 10.0.pow(fractionDigits)
    val scaled = (abs(value) * factor).roundToLong()
    val whole = scaled / factor.toLong()
    if (fractionDigits == 0) return (if (value < 0) "-" else "") + whole
    val fraction = (scaled % factor.toLong()).toString().padStart(fractionDigits, '0')
    return (if (value < 0) "-" else "") + whole + ",$fraction"
}
