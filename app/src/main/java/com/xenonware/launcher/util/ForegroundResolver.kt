@file:Suppress("unused")

package com.xenonware.launcher.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import com.xenonware.launcher.data.SharedPreferenceManager

data class ResolvedForeground(
    val darkStatusBarIcons: Boolean,
    val darkEventForeground: Boolean,
    val darkContentForeground: Boolean,
) {
    companion object {
        val Light = ResolvedForeground(
            darkStatusBarIcons = false,
            darkEventForeground = false,
            darkContentForeground = false,
        )
    }
}

@Composable
fun rememberResolvedForeground(
    preferences: SharedPreferenceManager,
    posture: DevicePostureState,
    measured: MeasuredBrightness,
): ResolvedForeground {
    val revision = rememberBrightnessRevision()

    return remember(revision, posture, measured) {
        fun modeFor(target: BrightnessTarget): BrightnessMode =
            preferences.foregroundBrightnessMode(target, posture.orientation)

        fun resolve(mode: BrightnessMode, autoDark: Boolean): Boolean = when (mode) {
            BrightnessMode.DARK -> true
            BrightnessMode.LIGHT -> false
            BrightnessMode.AUTO -> autoDark
        }

        ResolvedForeground(
            darkStatusBarIcons = resolve(modeFor(BrightnessTarget.STATUS_BAR), measured.statusBarIsLight),
            darkEventForeground = resolve(modeFor(BrightnessTarget.EVENT), measured.eventIsLight),
            darkContentForeground = resolve(modeFor(BrightnessTarget.CONTENT), measured.contentIsLight),
        )
    }
}

data class MeasuredBrightness(
    val statusBarIsLight: Boolean,
    val eventIsLight: Boolean,
    val contentIsLight: Boolean,
) {
    companion object {
        val Unknown = MeasuredBrightness(
            statusBarIsLight = false,
            eventIsLight = false,
            contentIsLight = false
        )
    }
}

private val brightnessRevisionState = mutableIntStateOf(0)

fun notifyBrightnessChanged() {
    brightnessRevisionState.intValue++
}
@Composable
fun rememberBrightnessRevision(): Int {
    return brightnessRevisionState.intValue
}
