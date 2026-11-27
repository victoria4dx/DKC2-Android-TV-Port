package com.deivid22srk.dkc2recomp.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.deivid22srk.dkc2recomp.launcher.config.PortBranding
import kotlinx.coroutines.delay

/**
 * Visible focus for D-pad / game controller navigation (Android TV).
 *
 * The launcher's buttons draw their own glass styling with ripples turned
 * off, so without this a controller user cannot tell what is selected.
 * Place it BEFORE the clickable/focusable modifier (or on a Button's
 * modifier) so it observes the child's focus: the focused element grows
 * slightly and gets a bright accent outline.
 */
fun Modifier.focusHighlight(
    shape: Shape = RoundedCornerShape(16.dp),
    color: Color = PortBranding.config.accent,
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        label = "focusScale"
    )
    this
        .onFocusChanged { focused = it.hasFocus || it.isFocused }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .border(
            width = if (focused) 3.dp else 0.dp,
            color = if (focused) color else Color.Transparent,
            shape = shape
        )
}

/**
 * Gives [requester] focus once the element is laid out, so a controller
 * user always starts on something selectable. Retries briefly because the
 * entrance animations and navigation transitions attach nodes late.
 */
@androidx.compose.runtime.Composable
fun RequestInitialFocus(requester: FocusRequester) {
    LaunchedEffect(requester) {
        delay(250)
        repeat(10) {
            delay(80)
            if (runCatching { requester.requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }
}
