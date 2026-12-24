package com.xenonware.launcher.ui.res

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xenon.mylibrary.res.XenonDialog
import com.xenon.mylibrary.res.XenonSingleChoiceButtonGroup
import com.xenon.mylibrary.theme.QuicksandTitleVariable
import com.xenon.mylibrary.values.MediumSpacer
import com.xenon.mylibrary.values.SmallSpacer
import com.xenonware.launcher.util.BrightnessMode
import com.xenonware.launcher.util.BrightnessOrientation
import com.xenonware.launcher.util.BrightnessTarget
import com.xenonware.launcher.util.rememberBrightnessRevision

@Composable
fun ForegroundBrightnessDialog(
    onDismiss: () -> Unit,
    orientations: List<BrightnessOrientation>,
    initialOrientation: BrightnessOrientation,
    modeFor: (BrightnessTarget, BrightnessOrientation) -> BrightnessMode,
    onModeChange: (BrightnessTarget, BrightnessOrientation, BrightnessMode) -> Unit,
    dialogTitle: String,
    confirmText: String,
    statusBarLabel: String,
    eventLabel: String,
    contentLabel: String,
    autoLabel: String,
    darkLabel: String,
    lightLabel: String,
    postureLabels: Map<BrightnessOrientation, String>,
    mainContextFont: FontFamily = QuicksandTitleVariable,
    subContextFont: FontFamily? = null,
) {
    var manualSelection by remember(orientations) { mutableStateOf<BrightnessOrientation?>(null) }
    val selected = manualSelection
        ?.takeIf { it in orientations }
        ?: initialOrientation.takeIf { it in orientations }
        ?: orientations.first()

    rememberBrightnessRevision()

    val modes = remember(autoLabel, darkLabel, lightLabel) {
        listOf(
            BrightnessMode.AUTO to autoLabel,
            BrightnessMode.DARK to darkLabel,
            BrightnessMode.LIGHT to lightLabel,
        )
    }

    XenonDialog(
        onDismissRequest = onDismiss,
        title = dialogTitle,
        confirmButtonText = confirmText,
        onConfirmButtonClick = onDismiss,
        mainContextFont = mainContextFont,
        subContextFont = subContextFont,
    ) {
        val darkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f

        Column(modifier = Modifier.fillMaxWidth()) {
            XenonSingleChoiceButtonGroup(
                options = orientations,
                selectedOption = selected,
                onOptionSelect = { manualSelection = it },
                label = { "" },
                modifier = Modifier.fillMaxWidth(),
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedContentColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.surfaceDim,
                contentColor = MaterialTheme.colorScheme.onSurface,
                icon = { orientation, isSelected ->
                    val tint = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                    val prefersSub =
                        (isSelected && !darkTheme) || (!isSelected && darkTheme)
                    val wingIcon = orientation.wingIconRes(preferSub = prefersSub)
                    if (wingIcon != null) {
                        Icon(
                            painter = painterResource(wingIcon),
                            contentDescription = postureLabels[orientation],
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = orientation.postureIcon(),
                            contentDescription = postureLabels[orientation],
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                mainContextFont = mainContextFont,
                subContextFont = subContextFont,
            )

            Spacer(modifier = Modifier.height(MediumSpacer))

            BrightnessTargetRow(
                label = statusBarLabel,
                current = modeFor(BrightnessTarget.STATUS_BAR, selected),
                modes = modes,
                onSelect = { onModeChange(BrightnessTarget.STATUS_BAR, selected, it) },
                mainFont = mainContextFont,
                subFont = subContextFont,
            )
            Spacer(modifier = Modifier.height(SmallSpacer))
            BrightnessTargetRow(
                label = eventLabel,
                current = modeFor(BrightnessTarget.EVENT, selected),
                modes = modes,
                onSelect = { onModeChange(BrightnessTarget.EVENT, selected, it) },
                mainFont = mainContextFont,
                subFont = subContextFont,
            )
            Spacer(modifier = Modifier.height(SmallSpacer))
            BrightnessTargetRow(
                label = contentLabel,
                current = modeFor(BrightnessTarget.CONTENT, selected),
                modes = modes,
                onSelect = { onModeChange(BrightnessTarget.CONTENT, selected, it) },
                mainFont = mainContextFont,
                subFont = subContextFont,
            )
        }
    }
}

@Composable
private fun BrightnessTargetRow(
    label: String,
    current: BrightnessMode,
    modes: List<Pair<BrightnessMode, String>>,
    onSelect: (BrightnessMode) -> Unit,
    mainFont: FontFamily,
    subFont: FontFamily?,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = mainFont,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        XenonSingleChoiceButtonGroup(
            options = modes.map { it.first },
            selectedOption = current,
            onOptionSelect = onSelect,
            label = { mode -> modes.first { it.first == mode }.second },
            modifier = Modifier.fillMaxWidth(),
            selectedContainerColor = MaterialTheme.colorScheme.secondary,
            selectedContentColor = MaterialTheme.colorScheme.onSecondary,
            containerColor = MaterialTheme.colorScheme.surfaceDim,
            contentColor = MaterialTheme.colorScheme.onSurface,
            mainContextFont = mainFont,
            subContextFont = subFont,
        )
    }
}

@Composable
fun rememberPostureLabels(): Map<BrightnessOrientation, String> {
    val portrait = stringResource(com.xenonware.launcher.R.string.foreground_orientation_portrait)
    val landscape = stringResource(com.xenonware.launcher.R.string.foreground_orientation_landscape)
    return remember(portrait, landscape) {
        BrightnessOrientation.entries.associateWith { orientation ->
            if (orientation.isPortrait) portrait else landscape
        }
    }
}

private val BrightnessOrientation.isPortrait: Boolean
    get() = name.endsWith("PORTRAIT")

private fun BrightnessOrientation.postureIcon(): ImageVector {
    return when (this) {
        BrightnessOrientation.MAIN_TOP -> Icons.Rounded.KeyboardArrowUp
        BrightnessOrientation.MAIN_RIGHT -> Icons.Rounded.KeyboardArrowRight
        BrightnessOrientation.MAIN_BOTTOM -> Icons.Rounded.KeyboardArrowDown
        BrightnessOrientation.MAIN_LEFT -> Icons.Rounded.KeyboardArrowLeft
        else -> if (isPortrait) Icons.Rounded.PhoneAndroid else Icons.Rounded.ScreenRotation
    }
}

private fun BrightnessOrientation.wingIconRes(preferSub: Boolean): Int? = when (this) {
    BrightnessOrientation.MAIN_TOP -> if (preferSub) {
        com.xenonware.launcher.R.drawable.wing_top_sub
    } else {
        com.xenonware.launcher.R.drawable.wing_top_main
    }

    BrightnessOrientation.MAIN_RIGHT -> if (preferSub) {
        com.xenonware.launcher.R.drawable.wing_right_sub
    } else {
        com.xenonware.launcher.R.drawable.wing_right_main
    }

    BrightnessOrientation.MAIN_BOTTOM -> if (preferSub) {
        com.xenonware.launcher.R.drawable.wing_bottom_sub
    } else {
        com.xenonware.launcher.R.drawable.wing_bottom_main
    }

    BrightnessOrientation.MAIN_LEFT -> if (preferSub) {
        com.xenonware.launcher.R.drawable.wing_left_sub
    } else {
        com.xenonware.launcher.R.drawable.wing_left_main
    }

    else -> null
}
