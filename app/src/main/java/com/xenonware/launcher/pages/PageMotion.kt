package com.xenonware.launcher.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import kotlin.math.absoluteValue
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
    Card(blursWallpaper = true, parallaxFraction = 0f, scaleDelta = 0f, fades = false, elevation = 1f);

    val isCard: Boolean get() = this == Card
}

fun signedDistance(position: Float, index: Int, pageCount: Int): Float {
    if (pageCount <= 0) return 0f
    val nf = pageCount.toFloat()
    var d = position - index.mod(pageCount).toFloat()
    d -= floor(d / nf + 0.5f) * nf
    return d
}

fun recedeProgress(position: Float, index: Int, pageCount: Int): Float =
    signedDistance(position, index, pageCount).absoluteValue.coerceIn(0f, 1f)

fun cardProgress(position: Float, cardIndex: Int, pageCount: Int): Float =
    1f - recedeProgress(position, cardIndex, pageCount)

fun swipePair(position: Float, pageCount: Int): Pair<Int, Int> {
    if (pageCount <= 0) return 0 to 0
    val nf = pageCount.toFloat()
    var p = position % nf
    if (p < 0f) p += nf
    val from = floor(p).toInt().mod(pageCount)
    return from to (from + 1).mod(pageCount)
}

fun cardRecedeProgress(position: Float, index: Int, pageCount: Int, cardIndex: Int): Float {
    if (pageCount <= 0) return 0f
    if (cardIndex !in 0 until pageCount) return 0f

    val page = index.mod(pageCount)
    if (page == cardIndex) return 0f

    val from = floor(position).toInt().mod(pageCount)
    val to = (from + 1).mod(pageCount)
    if (cardIndex != from && cardIndex != to) return 0f
    if (page != from && page != to) return 0f

    return recedeProgress(position, index, pageCount)
}

fun Modifier.pageMotion(
    pagePosition: () -> Float,
    pageIndex: Int,
    type: PageType,
    pageCount: Int,
    cardIndex: Int,
): Modifier {
    if (type.isCard) return this.zIndex(type.elevation)
    if (cardIndex !in 0 until pageCount) return this.zIndex(type.elevation)

    return this
        .zIndex(type.elevation)
        .clipToBounds()
        .graphicsLayer {
            val position = pagePosition()
            val d = signedDistance(position, pageIndex, pageCount)
            val p = cardRecedeProgress(position, pageIndex, pageCount, cardIndex)
            val scale = 1f - type.scaleDelta * p
            scaleX = scale
            scaleY = scale
            alpha = if (type.fades) 1f - p else 1f
            translationX = if (type.parallaxFraction > 0f) {
                val direction = if (d < 0f) -1f else 1f
                direction * type.parallaxFraction * size.width * p
            } else {
                0f
            }
        }
}

fun wallpaperBlurFraction(position: Float, pageTypes: List<PageType>): Float {
    val n = pageTypes.size
    if (n == 0) return 0f
    if (n == 1) return if (pageTypes[0].blursWallpaper) 1f else 0f

    val nf = n.toFloat()
    var p = position % nf
    if (p < 0f) p += nf
    val left = floor(p).toInt().mod(n)
    val right = (left + 1).mod(n)
    val fraction = p - floor(p)

    val from = if (pageTypes[left].blursWallpaper) 1f else 0f
    val to = if (pageTypes[right].blursWallpaper) 1f else 0f
    if (fraction <= 0f) return from
    return from + (to - from) * fraction
}

fun wrapPagePosition(page: Int, offsetFraction: Float, pageCount: Int): Float {
    if (pageCount <= 0) return 0f
    val nf = pageCount.toFloat()
    var p = (page.mod(pageCount)).toFloat() + offsetFraction
    while (p >= nf) p -= nf
    while (p < 0f) p += nf
    return p
}

@Composable
fun rememberVirtualPagePosition(
    currentPage: () -> Int,
    offsetFraction: () -> Float,
    pageCount: Int,
    endless: Boolean,
): () -> Float = remember(endless, pageCount) {
    {
        if (endless) {
            wrapPagePosition(currentPage(), offsetFraction(), pageCount)
        } else {
            currentPage() + offsetFraction()
        }
    }
}
