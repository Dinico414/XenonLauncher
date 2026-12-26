package com.xenonware.launcher.util.blur

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Stable
class BlurBackdrop internal constructor() {
    var maxRadius: Dp = 16.dp
    var wallpaper by mutableStateOf<Bitmap?>(null)
    internal val areas = LinkedHashSet<BlurArea>()
}

internal class BlurArea(
    var fadePx: Float,
    val alpha: () -> Float,
) {
    var coords: LayoutCoordinates? = null
    val items = LinkedHashSet<BlurItem>()
}

internal class BlurItem(
    val radii: () -> FloatArray,
    val alpha: () -> Float,
) {
    var coords: LayoutCoordinates? = null
}

data class BlurCorners(
    val topStart: Dp,
    val topEnd: Dp,
    val bottomStart: Dp,
    val bottomEnd: Dp,
)

internal val LocalBlurArea = staticCompositionLocalOf<BlurArea?> { null }

@Composable
fun rememberBlurBackdrop(): BlurBackdrop = remember { BlurBackdrop() }

@Composable
internal fun rememberBlurArea(
    backdrop: BlurBackdrop?,
    fade: Dp,
    alpha: () -> Float,
): BlurArea? {
    val fadePx = with(LocalDensity.current) { fade.toPx() }
    val currentAlpha by rememberUpdatedState(alpha)
    val area = remember(backdrop) {
        backdrop?.let { BlurArea(fadePx) { currentAlpha() } }
    }
    area?.fadePx = fadePx
    DisposableEffect(area) {
        if (area != null) backdrop?.areas?.add(area)
        onDispose { backdrop?.areas?.remove(area) }
    }
    return area
}

internal fun Modifier.blurAreaBounds(area: BlurArea?): Modifier =
    if (area == null) this else onGloballyPositioned { area.coords = it }

fun Modifier.blurItem(
    corners: () -> BlurCorners,
    alpha: () -> Float,
): Modifier = composed {
    val area = LocalBlurArea.current ?: return@composed Modifier
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val currentCorners by rememberUpdatedState(corners)
    val currentAlpha by rememberUpdatedState(alpha)

    val item = remember(density, rtl) {
        BlurItem(
            radii = {
                val c = currentCorners()
                with(density) {
                    val ts = c.topStart.toPx()
                    val te = c.topEnd.toPx()
                    val bs = c.bottomStart.toPx()
                    val be = c.bottomEnd.toPx()
                    if (rtl) floatArrayOf(te, ts, be, bs) else floatArrayOf(ts, te, bs, be)
                }
            },
            alpha = { currentAlpha() },
        )
    }
    DisposableEffect(area, item) {
        area.items.add(item)
        onDispose { area.items.remove(item) }
    }
    Modifier.onGloballyPositioned { item.coords = it }
}

@Composable
fun BlurBackdropLayer(
    state: BlurBackdrop,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context -> BlurBackdropLayout(context) },
        update = { view ->
            view.backdrop = state
            view.wallpaper = state.wallpaper
        },
    )
}