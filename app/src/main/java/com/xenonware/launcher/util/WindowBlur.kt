package com.xenonware.launcher.util

import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.Window
import android.view.WindowManager
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.function.Consumer
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.compose.foundation.Canvas as ComposeCanvas

fun Context.findActivity(): Activity? {
    var ctx: Context = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
fun rememberBlurAvailable(): Boolean {
    val context = LocalContext.current
    var enabled by remember {
        mutableStateOf(
            context.getSystemService(WindowManager::class.java)?.isCrossWindowBlurEnabled == true
        )
    }
    DisposableEffect(Unit) {
        val wm = context.getSystemService(WindowManager::class.java)
        val listener = Consumer<Boolean> { enabled = it }
        wm?.addCrossWindowBlurEnabledListener(listener)
        onDispose { wm?.removeCrossWindowBlurEnabledListener(listener) }
    }
    return enabled
}

@Composable
fun WindowBlurBehind(
    radiusPx: Int,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentRadius by rememberUpdatedState(radiusPx)

    LaunchedEffect(radiusPx) {
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        applyBackgroundBlur(window, radiusPx)
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val window = context.findActivity()?.window ?: return@LifecycleEventObserver
                applyBackgroundBlur(window, currentRadius)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(Unit) {
        onDispose { context.findActivity()?.window?.let { applyBackgroundBlur(it, 0) } }
    }
}

private fun applyBackgroundBlur(window: Window, radiusPx: Int) {
    setBlurApi31(window, radiusPx)
}

private fun setBlurApi31(window: Window, radiusPx: Int) {
    val wm = window.context.getSystemService(WindowManager::class.java)
    val enabled = wm?.isCrossWindowBlurEnabled == true
    window.setBackgroundBlurRadius(if (enabled && radiusPx > 0) radiusPx else 0)
}

const val MAX_WINDOW_BLUR_PX = 54
const val MAX_CONTENT_BLUR_DP = 30f
private const val BLUR_CURVE = 3f
private const val BLUR_RADIUS_STEP_PX = 6

fun exponentialBlurProgress(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0f) return 0f
    val peak = exp(BLUR_CURVE) - 1f
    return ((exp(BLUR_CURVE * p) - 1f) / peak).coerceIn(0f, 1f)
}

fun windowBlurRadiusPx(progress: Float): Int =
    ((MAX_WINDOW_BLUR_PX * exponentialBlurProgress(progress)).toInt()
            / BLUR_RADIUS_STEP_PX) * BLUR_RADIUS_STEP_PX

fun contentBlurRadiusDp(progress: Float): Float =
    MAX_CONTENT_BLUR_DP * exponentialBlurProgress(progress)

private const val DOWNSCALE = 8

@Composable
fun rememberBlurredWallpaper(): Bitmap? {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val manager = remember { WallpaperManager.getInstance(context) }
    val size = LocalWindowInfo.current.containerSize
    val radiusPx = with(LocalDensity.current) { 10.dp.toPx() }

    var refresh by remember { mutableIntStateOf(0) }
    var granted by remember { mutableStateOf(Environment.isExternalStorageManager()) }
    var wallpaperId by remember {
        mutableIntStateOf(manager.getWallpaperId(WallpaperManager.FLAG_SYSTEM))
    }

    DisposableEffect(manager, lifecycleOwner) {
        fun check() {
            granted = Environment.isExternalStorageManager()
            wallpaperId = manager.getWallpaperId(WallpaperManager.FLAG_SYSTEM)
            refresh++
        }
        val colors = WallpaperManager.OnColorsChangedListener { _, _ -> check() }
        manager.addOnColorsChangedListener(colors, Handler(Looper.getMainLooper()))

        val resume = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) check()
        }
        lifecycleOwner.lifecycle.addObserver(resume)

        onDispose {
            manager.removeOnColorsChangedListener(colors)
            lifecycleOwner.lifecycle.removeObserver(resume)
        }
    }

    val isLive = remember(refresh) { manager.wallpaperInfo != null }

    val blurred by produceState<Bitmap?>(null, wallpaperId, granted, isLive, size) {
        value = if (!granted || isLive || size.width <= 0 || size.height <= 0) {
            null
        } else {
            withContext(Dispatchers.Default) {
                runCatching { loadBlurred(context, size, radiusPx) }.getOrNull()
            }
        }
    }
    return blurred
}

@Composable
fun WallpaperBlurLayer(wallpaper: Bitmap?, strength: () -> Float) {
    val image = remember(wallpaper) { wallpaper?.asImageBitmap() } ?: return
    ComposeCanvas(Modifier.fillMaxSize()) {
        val alpha = strength().coerceIn(0f, 1f)
        if (alpha > 0f) {
            drawImage(
                image = image,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = alpha,
            )
        }
    }
}

@SuppressLint("MissingPermission")
private fun loadBlurred(context: Context, window: IntSize, radiusPx: Float): Bitmap? {
    val manager = WallpaperManager.getInstance(context)
    manager.forgetLoadedWallpaper()
    val shared = manager.drawable ?: return null
    val drawable = shared.constantState?.newDrawable()?.mutate() ?: shared

    val width = max(1, window.width / DOWNSCALE)
    val height = max(1, window.height / DOWNSCALE)
    // WallpaperManager.drawable is the system's per-display crop, and WMS then centre-crops it
    // again: on the Pixel 11 Pro (screen 1280x2856, crop 2410x2683) WindowManagerService reports
    // frame 2565x2856 / mXOffset -641 / mHScale 1.0643 — exactly max(w/cropW, h/cropH) = 1.0645
    // with the overflow split evenly. Reproduce that same centre-crop here so the blurred bitmap
    // sits where the real wallpaper sits.
    val sourceWidth = drawable.intrinsicWidth.takeIf { it > 0 } ?: width
    val sourceHeight = drawable.intrinsicHeight.takeIf { it > 0 } ?: height
    val scale = max(width.toFloat() / sourceWidth, height.toFloat() / sourceHeight)
    val drawWidth = (sourceWidth * scale).roundToInt()
    val drawHeight = (sourceHeight * scale).roundToInt()
    val left = (width - drawWidth) / 2
    val top = (height - drawHeight) / 2

    val bitmap = createBitmap(width, height)
    drawable.setBounds(left, top, left + drawWidth, top + drawHeight)
    drawable.draw(Canvas(bitmap))

    val pixels = IntArray(width * height)
    val buffer = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
    val radius = max(1, (radiusPx / DOWNSCALE).roundToInt())
    repeat(3) {
        boxBlurTransposed(pixels, buffer, width, height, radius)
        boxBlurTransposed(buffer, pixels, height, width, radius)
    }
    bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    return bitmap
}

private fun boxBlurTransposed(src: IntArray, dst: IntArray, width: Int, height: Int, radius: Int) {
    val count = radius * 2 + 1
    for (y in 0 until height) {
        val row = y * width
        var r = 0
        var g = 0
        var b = 0
        for (x in -radius..radius) {
            val p = src[row + x.coerceIn(0, width - 1)]
            r += (p shr 16) and 0xFF
            g += (p shr 8) and 0xFF
            b += p and 0xFF
        }
        for (x in 0 until width) {
            dst[x * height + y] =
                (0xFF shl 24) or ((r / count) shl 16) or ((g / count) shl 8) or (b / count)
            val add = src[row + (x + radius + 1).coerceAtMost(width - 1)]
            val drop = src[row + (x - radius).coerceAtLeast(0)]
            r += ((add shr 16) and 0xFF) - ((drop shr 16) and 0xFF)
            g += ((add shr 8) and 0xFF) - ((drop shr 8) and 0xFF)
            b += (add and 0xFF) - (drop and 0xFF)
        }
    }
}