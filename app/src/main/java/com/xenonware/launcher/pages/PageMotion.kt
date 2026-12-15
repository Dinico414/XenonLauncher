package com.xenonware.launcher.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import kotlin.math.absoluteValue
import kotlin.math.ceil
import kotlin.math.floor

enum class PageType(
    val blursWallpaper: Boolean,
    val parallaxFraction: Float,
    val scaleDelta: Float,
    val fades: Boolean,
    val elevation: Float,
) {
    Default(blursWallpaper = false, parallaxFraction = 0.25f, scaleDelta = 0.06f, fades = true, elevation = 0f),
    Blur(blursWallpaper = true, parallaxFraction = 0.25f, scaleDelta = 0.06f, fades = true, elevation = 0f),

    Card(blursWallpaper = true, parallaxFraction = 0f, scaleDelta = 0f, fades = false, elevation = 1f),

    OverlayCard(blursWallpaper = false, parallaxFraction = 0.25f, scaleDelta = 0.06f, fades = true, elevation = 0f),
    ;

    val moves: Boolean get() = parallaxFraction > 0f || scaleDelta > 0f || fades
}
fun signedDistance(position: Float, index: Int, pageCount: Int): Float {
    if (pageCount <= 0) return 0f
    val nf = pageCount.toFloat()
    var d = position - index
    d -= floor(d / nf + 0.5f) * nf
    return d
}
fun recedeProgress(position: Float, index: Int, pageCount: Int): Float =
    signedDistance(position, index, pageCount).absoluteValue.coerceIn(0f, 1f)
fun cardProgress(position: Float, mediaIndex: Int, pageCount: Int): Float =
    1f - recedeProgress(position, mediaIndex, pageCount)

fun Modifier.pageMotion(
    pagePosition: () -> Float,
    pageIndex: Int,
    type: PageType,
    pageCount: Int,
): Modifier {
    if (!type.moves) return this.zIndex(type.elevation)

    return this
        .zIndex(type.elevation)
        .clipToBounds()
        .graphicsLayer {
            val d = signedDistance(pagePosition(), pageIndex, pageCount)
            val p = d.absoluteValue.coerceIn(0f, 1f)
            if (p == 0f) return@graphicsLayer

            val scale = 1f - type.scaleDelta * p
            scaleX = scale
            scaleY = scale
            if (type.fades) alpha = 1f - p
            if (type.parallaxFraction > 0f) {
                val direction = if (d < 0f) -1f else 1f
                translationX = direction * type.parallaxFraction * size.width * p
            }
        }
}

fun wallpaperBlurFraction(position: Float, pageTypes: List<PageType>): Float {
    val n = pageTypes.size
    if (n == 0) return 0f
    if (n == 1) return if (pageTypes[0].blursWallpaper) 1f else 0f

    val nf = n.toFloat()
    val p = position - floor(position / nf) * nf
    val left = floor(p).toInt().mod(n)
    val right = ceil(p).toInt().mod(n)
    val fraction = p - floor(p)

    val from = if (pageTypes[left].blursWallpaper) 1f else 0f
    val to = if (pageTypes[right].blursWallpaper) 1f else 0f
    if (fraction <= 0f) return from
    return from + (to - from) * fraction
}

@Composable
fun rememberVirtualPagePosition(
    currentPage: () -> Int,
    offsetFraction: () -> Float,
    pageCount: Int,
    endless: Boolean,
): () -> Float = remember(endless, pageCount) {
    {
        if (endless && pageCount > 0) {
            val base = currentPage() % pageCount
            val wrapped = (base + offsetFraction() + pageCount) % pageCount
            base + ((wrapped - base + pageCount) % pageCount)
        } else {
            currentPage() + offsetFraction()
        }
    }
}