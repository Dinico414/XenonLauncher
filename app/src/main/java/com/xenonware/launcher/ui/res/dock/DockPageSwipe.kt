package com.xenonware.launcher.ui.res.dock

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import kotlin.math.abs

private const val CommitFraction = 0.15f

@Composable
internal fun Modifier.dockPageSwipe(
    enabled: Boolean,
    blocked: () -> Boolean,
    canScrollForward: () -> Boolean,
    canScrollBackward: () -> Boolean,
    onSwipe: (forward: Boolean) -> Unit,
): Modifier {
    val blockedState by rememberUpdatedState(blocked)
    val canScrollForwardState by rememberUpdatedState(canScrollForward)
    val canScrollBackwardState by rememberUpdatedState(canScrollBackward)
    val onSwipeState by rememberUpdatedState(onSwipe)

    if (!enabled) return this

    return this.pointerInput(Unit) {
        val slop = viewConfiguration.touchSlop
        val longPressTimeout = viewConfiguration.longPressTimeoutMillis

        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var totalX = 0f
            var totalY = 0f
            var forward = false
            var claimed = false

            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break

                val delta = change.positionChangeIgnoreConsumed()
                totalX += delta.x
                totalY += delta.y

                if (!claimed) {
                    val crossedHorizontal = abs(totalX) > slop && abs(totalX) > abs(totalY)
                    if (crossedHorizontal) {
                        forward = totalX < 0f
                        val rowCanScroll =
                            if (forward) canScrollForwardState() else canScrollBackwardState()
                        val heldForLongPress =
                            change.uptimeMillis - down.uptimeMillis > longPressTimeout
                        if (rowCanScroll || heldForLongPress || blockedState()) break
                        claimed = true
                    } else if (abs(totalY) > slop && abs(totalY) > abs(totalX)) {
                        break
                    }
                }

                if (claimed) {
                    event.changes.forEach { if (it.pressed) it.consume() }
                }
            }

            if (claimed) {
                val commitDistance = (size.width * CommitFraction).coerceAtLeast(slop * 2f)
                if (abs(totalX) >= commitDistance) onSwipeState(forward)
            }
        }
    }
}
