package com.neuroverse.app.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Prevents accidental double taps, rapid repeated submissions, and duplicate navigation events
 * on Android mobile touchscreens.
 */
@Composable
fun rememberDebouncedClick(
    debounceMs: Long = 350L,
    onClick: () -> Unit
): () -> Unit {
    var lastClickTime by remember { mutableLongStateOf(0L) }
    return {
        val now = System.currentTimeMillis()
        if (now - lastClickTime >= debounceMs) {
            lastClickTime = now
            onClick()
        }
    }
}
