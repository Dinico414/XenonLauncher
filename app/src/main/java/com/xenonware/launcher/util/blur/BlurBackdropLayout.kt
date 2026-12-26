package com.xenonware.launcher.util.blur

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewTreeObserver
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import org.lsposed.hiddenapibypass.HiddenApiBypass
import java.lang.reflect.Method
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

class BlurBackdropLayout(context: Context) : View(context) {

    internal var backdrop: BlurBackdrop? = null
        set(value) { field = value; invalidate() }

    private data class Region(
        val left: Int, val top: Int, val right: Int, val bottom: Int,
        val tl: Float, val tr: Float, val bl: Float, val br: Float,
        val radius: Int,
        val alpha: Int,
    )

    internal var wallpaper: Bitmap? = null
        set(value) {
            if (field === value) return
            field = value
            paint.shader = value?.let { BitmapShader(it, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP) }
            invalidate()
        }

    private var regions: List<Region> = emptyList()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val shaderMatrix = Matrix()
    private val path = Path()
    private val location = IntArray(2)
    private val drawnLocation = IntArray(2)

    private val drawables = ArrayList<Drawable>()
    private var failed = false
    private var setRadius: Method? = null
    private var setCorners: Method? = null

    private val preDraw = ViewTreeObserver.OnPreDrawListener {
        val next = buildRegions()
        if (next != regions || !location.contentEquals(drawnLocation)) {
            regions = next
            location.copyInto(drawnLocation)
            invalidate()
        }
        true
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        viewTreeObserver.addOnPreDrawListener(preDraw)
    }

    override fun onDetachedFromWindow() {
        viewTreeObserver.removeOnPreDrawListener(preDraw)
        regions = emptyList()
        drawables.clear()
        super.onDetachedFromWindow()
    }

    private fun LayoutCoordinates.unclippedInWindow(): Rect {
        val a = localToWindow(Offset.Zero)
        val b = localToWindow(Offset(size.width.toFloat(), size.height.toFloat()))
        return Rect(a.x, a.y, b.x, b.y)
    }

    private fun buildRegions(): List<Region> {
        val state = backdrop ?: return emptyList()
        getLocationInWindow(location)
        val origin = Offset(location[0].toFloat(), location[1].toFloat())
        val radius = (state.maxRadius.value * resources.displayMetrics.density).roundToInt()

        val out = ArrayList<Region>()
        for (area in state.areas) {
            val coords = area.coords?.takeIf { it.isAttached } ?: continue
            val areaAlpha = area.alpha().coerceIn(0f, 1f)
            if (areaAlpha <= 0f) continue
            val full = coords.unclippedInWindow().translate(-origin)
            val visible = coords.boundsInWindow().translate(-origin)
            if (visible.isEmpty) continue

            for (item in area.items) {
                val itemCoords = item.coords?.takeIf { it.isAttached } ?: continue
                val alpha = areaAlpha * item.alpha().coerceIn(0f, 1f)
                if (alpha <= 0f) continue
                val card = itemCoords.unclippedInWindow().translate(-origin)
                addCard(out, card, item.radii(), full, visible, area.fadePx, radius, alpha)
            }
        }
        return out
    }

    private fun addCard(
        out: MutableList<Region>,
        card: Rect,
        radii: FloatArray,
        area: Rect,
        visible: Rect,
        fade: Float,
        radius: Int,
        alpha: Float,
    ) {
        val top = max(card.top, visible.top)
        val bottom = min(card.bottom, visible.bottom)
        val left = max(card.left, visible.left)
        val right = min(card.right, visible.right)
        if (bottom - top < 1f || right - left < 1f) return

        val maxCorner = max(0f, min(card.width, card.height) / 2f)
        val (tl, tr, bl, br) = FloatArray(4) { radii[it].coerceIn(0f, maxCorner) }
        val topR = max(tl, tr)
        val bottomR = max(bl, br)

        fun ramp(distance: Float): Float {
            val t = (distance / fade).coerceIn(0f, 1f)
            return (exp(CURVE * t) - 1f) / (exp(CURVE) - 1f)
        }

        fun edgeStrength(y: Float): Float =
            if (fade <= 0f) 1f else ramp(y - area.top) * ramp(area.bottom - y)

        fun inset(distance: Float, r: Float): Float =
            if (distance >= r) 0f
            else r - sqrt(max(0f, r * r - (r - distance) * (r - distance)))

        fun emit(l: Float, t: Float, r: Float, b: Float, c: FloatArray, strength: Float) {
            val region = Region(
                max(l, left).roundToInt(), t.roundToInt(),
                min(r, right).roundToInt(), b.roundToInt(),
                c[0], c[1], c[2], c[3],
                (radius * strength).roundToInt(),
                (alpha * 255f).roundToInt(),
            )
            if (region.radius > 0 && region.alpha > 0 && region.right > region.left && region.bottom > region.top) {
                out += region
            }
        }

        // The solid part (full strength) is one region with the card's exact corners.
        var solidTop = max(top, area.top + fade)
        var solidBottom = min(bottom, area.bottom - fade)
        if (solidTop > card.top && solidTop < card.top + topR) solidTop = card.top + topR
        if (solidBottom < card.bottom && solidBottom > card.bottom - bottomR) {
            solidBottom = card.bottom - bottomR
        }
        val hasTop = solidTop <= card.top + 0.5f
        val hasBottom = solidBottom >= card.bottom - 0.5f
        val minHeight = max(1f, (if (hasTop) topR else 0f) + (if (hasBottom) bottomR else 0f))

        val step = max(2f, fade / 12f)
        fun strips(from: Float, to: Float) {
            var y = from
            while (to - y > 0.5f) {
                val next = if (to - y < step * 1.5f) to else y + step
                val mid = (y + next) / 2f
                val fromTop = mid - card.top
                val fromBottom = card.bottom - mid
                val insetLeft = max(inset(fromTop, tl), inset(fromBottom, bl))
                val insetRight = max(inset(fromTop, tr), inset(fromBottom, br))
                emit(
                    card.left + insetLeft, y, card.right - insetRight, next,
                    NO_CORNERS, edgeStrength(mid)
                )
                y = next
            }
        }

        if (solidBottom - solidTop >= minHeight) {
            strips(top, solidTop)
            val corners = floatArrayOf(
                if (hasTop) tl else 0f, if (hasTop) tr else 0f,
                if (hasBottom) bl else 0f, if (hasBottom) br else 0f,
            )
            emit(card.left, solidTop, card.right, solidBottom, corners, 1f)
            strips(solidBottom, bottom)
        } else {
            strips(top, bottom)
        }
    }

    override fun onDraw(canvas: Canvas) {
        val bitmap = wallpaper
        if (bitmap == null) {
            drawSystemBlur(canvas)
            return
        }
        val state = backdrop ?: return
        val maxRadius = state.maxRadius.value * resources.displayMetrics.density

        shaderMatrix.setScale(
            rootView.width.toFloat() / bitmap.width,
            rootView.height.toFloat() / bitmap.height,
        )
        shaderMatrix.postTranslate(-location[0].toFloat(), -location[1].toFloat())
        paint.shader?.setLocalMatrix(shaderMatrix)

        for ((left1, top1, right1, bottom1, tl, tr, bl, br, radius, alpha1) in regions) {
            // The region's radius carries the edge ramp. Here it becomes opacity.
            paint.alpha = (alpha1 * radius / maxRadius).roundToInt().coerceIn(0, 255)
            val l = left1.toFloat()
            val t = top1.toFloat()
            val r = right1.toFloat()
            val b = bottom1.toFloat()
            if (tl == 0f && tr == 0f && bl == 0f && br == 0f) {
                canvas.drawRect(l, t, r, b, paint)
            } else {
                path.rewind()
                path.addRoundRect(
                    l, t, r, b,
                    floatArrayOf(
                        tl, tl, tr, tr,
                        br, br, bl, bl,
                    ),
                    Path.Direction.CW,
                )
                canvas.drawPath(path, paint)
            }
        }
    }

    private fun obtain(index: Int): Drawable? {
        if (index < drawables.size) return drawables[index]
        if (failed) return null
        return try {
            val root = View::class.java.getMethod("getViewRootImpl").invoke(this) ?: return null
            val drawable = root.javaClass.getMethod("createBackgroundBlurDrawable")
                .invoke(root) as Drawable
            if (setRadius == null) {
                val f = Float::class.javaPrimitiveType
                setRadius = drawable.javaClass
                    .getMethod("setBlurRadius", Int::class.javaPrimitiveType)
                setCorners = drawable.javaClass.getMethod("setCornerRadius", f, f, f, f)
            }
            drawables += drawable
            drawable
        } catch (_: Throwable) {
            failed = true
            null
        }
    }

    private fun drawSystemBlur(canvas: Canvas) {
        if (!canvas.isHardwareAccelerated) return
        regions.forEachIndexed { index, region ->
            val drawable = obtain(index) ?: return
            drawable.setBounds(region.left, region.top, region.right, region.bottom)
            setRadius?.invoke(drawable, region.radius)
            setCorners?.invoke(drawable, region.tl, region.tr, region.bl, region.br)
            drawable.alpha = region.alpha
            drawable.draw(canvas)
        }
    }

    private companion object {
        private const val CURVE = -3f

        private val NO_CORNERS = FloatArray(4)

        init {
            HiddenApiBypass.addHiddenApiExemptions(
                "Landroid/view/View;->getViewRootImpl",
                "Landroid/view/ViewRootImpl;->createBackgroundBlurDrawable",
                "Lcom/android/internal/graphics/drawable/BackgroundBlurDrawable;",
            )
        }
    }
}