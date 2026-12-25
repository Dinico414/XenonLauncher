package com.xenonware.launcher.util.blur

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs
import kotlin.math.exp

private const val MAX_STRETCH = 0.06f

private class StretchOverscrollEffect : OverscrollEffect {
    private var pull by mutableFloatStateOf(0f)
    private var generation = 0

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        val touch = source == NestedScrollSource.UserInput
        if (touch) generation++
        var released = 0f
        if (touch && pull * delta.y < 0f) {
            val next = if (abs(delta.y) >= abs(pull)) 0f else pull + delta.y
            released = next - pull
            pull = next
        }

        val available = Offset(delta.x, delta.y - released)
        val consumed = performScroll(available)
        val rest = if (touch) available.y - consumed.y else 0f
        pull += rest
        return Offset(consumed.x, consumed.y + released + rest)
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity,
    ) {
        val left = if (pull != 0f) velocity else velocity - performFling(velocity)
        val start = generation
        animate(
            initialValue = pull,
            targetValue = 0f,
            initialVelocity = left.y,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        ) { value, _ ->
            if (start == generation) pull = value
        }
    }

    override val isInProgress: Boolean
        get() = pull != 0f

    override val node: DelegatableNode = object : Modifier.Node(), LayoutModifierNode {
        override fun MeasureScope.measure(
            measurable: Measurable,
            constraints: Constraints,
        ): MeasureResult {
            val placeable = measurable.measure(constraints)
            return layout(placeable.width, placeable.height) {
                placeable.placeWithLayer(0, 0) {
                    val distance = abs(pull) / size.height.coerceAtLeast(1f)
                    scaleY = 1f + MAX_STRETCH * (1f - exp(-3f * distance))
                    transformOrigin = TransformOrigin(0.5f, if (pull >= 0f) 0f else 1f)
                }
            }
        }
    }
}

@Composable
fun rememberStretchOverscroll(): OverscrollEffect = remember { StretchOverscrollEffect() }