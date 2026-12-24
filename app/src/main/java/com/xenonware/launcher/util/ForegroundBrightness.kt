package com.xenonware.launcher.util

import android.content.Context
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.view.Display
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

enum class BrightnessTarget {
    STATUS_BAR,
    EVENT,
    CONTENT,
}

enum class BrightnessMode {
    AUTO,
    DARK,
    LIGHT;

    companion object {
        fun fromName(name: String?): BrightnessMode =
            entries.firstOrNull { it.name == name } ?: AUTO
    }
}

enum class DevicePostureKind {
    PHONE,
    FOLDABLE,
    SWIVEL,
    DUAL_SCREEN,
}
enum class BrightnessOrientation {
    PORTRAIT,
    LANDSCAPE,
    CLOSED_PORTRAIT,
    CLOSED_LANDSCAPE,
    OPENED_PORTRAIT,
    OPENED_LANDSCAPE,
    LEFT_PORTRAIT,
    LEFT_LANDSCAPE,
    RIGHT_PORTRAIT,
    RIGHT_LANDSCAPE,
    MAIN_TOP,
    MAIN_RIGHT,
    MAIN_LEFT,
    MAIN_BOTTOM;

    fun belongsTo(kind: DevicePostureKind): Boolean = when (kind) {
        DevicePostureKind.PHONE -> this == PORTRAIT || this == LANDSCAPE

        DevicePostureKind.FOLDABLE -> this == CLOSED_PORTRAIT || this == CLOSED_LANDSCAPE ||
            this == OPENED_PORTRAIT || this == OPENED_LANDSCAPE

        // Swivelled, the tall main screen ends up at one of four edges of the opened device.
        DevicePostureKind.SWIVEL -> this == MAIN_TOP || this == MAIN_RIGHT ||
            this == MAIN_LEFT || this == MAIN_BOTTOM

        DevicePostureKind.DUAL_SCREEN -> this == LEFT_PORTRAIT || this == LEFT_LANDSCAPE ||
            this == RIGHT_PORTRAIT || this == RIGHT_LANDSCAPE
    }

    companion object {
        /** Postures offered for a device kind, in display order. */
        fun forKind(kind: DevicePostureKind): List<BrightnessOrientation> =
            entries.filter { it.belongsTo(kind) }
    }
}

fun DevicePostureState.availableOrientations(): List<BrightnessOrientation> = when (kind) {
    DevicePostureKind.PHONE -> BrightnessOrientation.forKind(DevicePostureKind.PHONE)

    DevicePostureKind.FOLDABLE,
    DevicePostureKind.DUAL_SCREEN,
    -> BrightnessOrientation.forKind(kind)

    DevicePostureKind.SWIVEL -> if (secondScreenOn) {
        BrightnessOrientation.forKind(DevicePostureKind.SWIVEL)
    } else {
        BrightnessOrientation.forKind(DevicePostureKind.PHONE)
    }
}

data class DevicePostureState(
    val kind: DevicePostureKind,
    val orientation: BrightnessOrientation,
    val secondScreenOn: Boolean,
    val isFolded: Boolean,
)

@Composable
fun rememberDevicePosture(): DevicePostureState {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val displayManager = remember(context) {
        context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
    }
    val windowInfoTracker = remember(context) { WindowInfoTracker.getOrCreate(context) }

    var displays by remember { mutableStateOf(readDisplays(displayManager)) }
    var isFolded by remember { mutableStateOf(false) }
    var hasHinge by remember { mutableStateOf(false) }

    DisposableEffect(displayManager) {
        if (displayManager == null) return@DisposableEffect onDispose {}
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) {
                displays = readDisplays(displayManager)
            }

            override fun onDisplayRemoved(displayId: Int) {
                displays = readDisplays(displayManager)
            }

            override fun onDisplayChanged(displayId: Int) {
                displays = readDisplays(displayManager)
            }
        }
        displayManager.registerDisplayListener(listener, android.os.Handler(android.os.Looper.getMainLooper()))
        displays = readDisplays(displayManager)
        onDispose { displayManager.unregisterDisplayListener(listener) }
    }

    LaunchedEffect(windowInfoTracker, context) {
        windowInfoTracker.windowLayoutInfo(context)
            .map { layoutInfo ->
                val feature = layoutInfo.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull()
                feature?.state to (feature != null)
            }
            .distinctUntilChanged()
            .collect { (state, present) ->
                hasHinge = present
                isFolded = state == FoldingFeature.State.HALF_OPENED
            }
    }

    val displayRotation = remember(displays, configuration) {
        displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
            ?: if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                android.view.Surface.ROTATION_90
            } else {
                android.view.Surface.ROTATION_0
            }
    }
    val landscape = displayRotation == android.view.Surface.ROTATION_90 ||
        displayRotation == android.view.Surface.ROTATION_270
    val secondScreenOn = displays.secondPanelLit

    val kind = when {
        hasHinge -> DevicePostureKind.FOLDABLE
        displays.displayCount > 1 && displays.comparablePanels -> DevicePostureKind.DUAL_SCREEN
        displays.displayCount > 1 -> DevicePostureKind.SWIVEL
        else -> DevicePostureKind.PHONE
    }

    val orientation = resolveOrientation(kind, landscape, secondScreenOn, isFolded, displayRotation)

    android.util.Log.d(
        "DevicePosture",
        "kind=$kind orient=$orientation landscape=$landscape " +
            "secondScreen=$secondScreenOn folded=$isFolded hinge=$hasHinge " +
            "displays=${displays.displayCount} comparable=${displays.comparablePanels} " +
            "cfgOrient=${configuration.orientation}",
    )

    return DevicePostureState(
        kind = kind,
        orientation = orientation,
        secondScreenOn = secondScreenOn,
        isFolded = isFolded,
    )
}

private fun resolveOrientation(
    kind: DevicePostureKind,
    landscape: Boolean,
    secondScreenOn: Boolean,
    isFolded: Boolean,
    rotation: Int = android.view.Surface.ROTATION_0,
): BrightnessOrientation = when (kind) {
    DevicePostureKind.PHONE ->
        if (landscape) BrightnessOrientation.LANDSCAPE else BrightnessOrientation.PORTRAIT

    DevicePostureKind.FOLDABLE -> when {
        isFolded && landscape -> BrightnessOrientation.OPENED_LANDSCAPE
        isFolded -> BrightnessOrientation.OPENED_PORTRAIT
        landscape -> BrightnessOrientation.CLOSED_LANDSCAPE
        else -> BrightnessOrientation.CLOSED_PORTRAIT
    }

    DevicePostureKind.SWIVEL -> when {
        !secondScreenOn -> if (landscape) {
            BrightnessOrientation.LANDSCAPE
        } else {
            BrightnessOrientation.PORTRAIT
        }
        rotation == android.view.Surface.ROTATION_0 -> BrightnessOrientation.MAIN_RIGHT
        rotation == android.view.Surface.ROTATION_90 -> BrightnessOrientation.MAIN_TOP
        rotation == android.view.Surface.ROTATION_180 -> BrightnessOrientation.MAIN_LEFT
        rotation == android.view.Surface.ROTATION_270 -> BrightnessOrientation.MAIN_BOTTOM
        else -> BrightnessOrientation.MAIN_RIGHT
    }

    DevicePostureKind.DUAL_SCREEN ->
        if (landscape) BrightnessOrientation.LEFT_LANDSCAPE else BrightnessOrientation.LEFT_PORTRAIT
}

private data class DisplaySnapshot(
    val secondPanelLit: Boolean,
    val displayCount: Int,
    val comparablePanels: Boolean,
)

private fun readDisplays(displayManager: DisplayManager?): DisplaySnapshot {
    if (displayManager == null) {
        return DisplaySnapshot(secondPanelLit = false, displayCount = 1, comparablePanels = false)
    }
    val displays = displayManager.displays
    val primary = displays.firstOrNull { it.displayId == Display.DEFAULT_DISPLAY }
    val secondary = displays.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }

    val lit = secondary != null && secondary.state != Display.STATE_OFF

    android.util.Log.d(
        "DevicePosture",
        "displays=" + displays.joinToString { d ->
            "id=${d.displayId} state=${d.state} name=${d.name}"
        } + " secondaryLit=$lit",
    )

    val comparable = runCatching {
        if (primary == null || secondary == null) return@runCatching false
        val primaryPoint = android.graphics.Point()
        @Suppress("DEPRECATION")
        primary.getSize(primaryPoint)
        val secondaryPoint = android.graphics.Point()
        @Suppress("DEPRECATION")
        secondary.getSize(secondaryPoint)

        val primaryLong = maxOf(primaryPoint.x, primaryPoint.y)
        val secondaryLong = maxOf(secondaryPoint.x, secondaryPoint.y)
        if (primaryLong <= 0 || secondaryLong <= 0) return@runCatching false
        val ratio = secondaryLong.toFloat() / primaryLong
        android.util.Log.d(
            "DevicePosture",
            "panels primary=${primaryPoint.x}x${primaryPoint.y} " +
                "secondary=${secondaryPoint.x}x${secondaryPoint.y} ratio=$ratio",
        )
        ratio in 0.75f..1.33f
    }.getOrDefault(false)

    return DisplaySnapshot(
        secondPanelLit = lit,
        displayCount = displays.size,
        comparablePanels = comparable,
    )
}
