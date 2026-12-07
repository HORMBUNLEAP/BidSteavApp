package com.leap.bidapplication.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

object LoadingUtil {

    /**
     * Runs [action] while showing loading state for at least [minDurationMs]
     * so page transitions feel smooth instead of flickering.
     */
    suspend fun <T> withMinimumLoading(
        minDurationMs: Long = 250L,
        onLoadingChange: (Boolean) -> Unit,
        action: suspend () -> T,
    ): T {
        val start = System.currentTimeMillis()
        onLoadingChange(true)
        return try {
            val result = action()
            val elapsed = System.currentTimeMillis() - start
            if (elapsed < minDurationMs) {
                delay(minDurationMs - elapsed)
            }
            result
        } finally {
            onLoadingChange(false)
        }
    }
}

@Composable
fun LoadingOverlay(
    visible: Boolean,
    message: String = "Loading...",
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFF3B9AE1),
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {} // block taps behind the loader
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = accentColor,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = message,
                        color = Color(0xFF111827),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

/**
 * Automatically shows a brief loading state whenever [triggerKey] changes
 * (useful when switching tabs, routes, or selected items).
 */
@Composable
fun rememberNavigationLoading(
    triggerKey: Any?,
    durationMs: Long = 250L,
): Boolean {
    var isLoading by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(triggerKey) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        isLoading = true
        delay(durationMs)
        isLoading = false
    }

    return isLoading
}