package com.ferdidrgn.voltavia.kmp.core.designsystem

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.delay
import com.ferdidrgn.voltavia.kmp.core.platform.currentEpochMillis

/** Retry action that respects a server-provided catalog retry window and keeps its label current. */
@Composable
fun CatalogRetryAction(
    retryAfterEpochMillis: Long?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableLongStateOf(currentEpochMillis()) }
    LaunchedEffect(retryAfterEpochMillis) {
        nowMillis = currentEpochMillis()
        val retryAt = retryAfterEpochMillis ?: return@LaunchedEffect
        while (nowMillis < retryAt) {
            delay(1_000)
            nowMillis = currentEpochMillis()
        }
    }
    val waitSeconds = retryAfterEpochMillis
        ?.let { retryAt -> ((retryAt - nowMillis).coerceAtLeast(0L) + 999L) / 1_000L }
        ?.toInt() ?: 0

    OutlinedButton(
        onClick = onRetry,
        enabled = waitSeconds == 0,
        modifier = modifier.testTag("catalog-retry-action"),
    ) {
        Text(if (waitSeconds > 0) "${waitSeconds} sn sonra" else "Yeniden dene", maxLines = 1)
    }
}
