package com.sisyphe.framework.utils

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun Modifier.debouncedClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier {
    var lastClickTime by remember { mutableStateOf(0L) }

    return this.clickable(
        enabled = enabled,
        indication = null,
        interactionSource = remember { MutableInteractionSource() },

        onClick = {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastClickTime >= DEBOUNCE_INTERVAL) {
                lastClickTime = currentTime
                onClick()
            }
        }
    )
}

private const val DEBOUNCE_INTERVAL = 300L // 防抖间隔300毫秒