package com.xenonware.launcher.viewmodel.classes

import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.xenon.mylibrary.res.LocalSettingsDefaults
import com.xenon.mylibrary.res.SettingsGroup
import com.xenon.mylibrary.res.SettingsSwitchTile
import com.xenon.mylibrary.res.SettingsTile
import com.xenon.mylibrary.res.SettingsTileContext
import com.xenon.mylibrary.res.XenonDialog
import com.xenon.mylibrary.res.XenonIcon
import com.xenon.mylibrary.res.resolved
import com.xenon.mylibrary.theme.QuicksandTitleVariable
import com.xenon.mylibrary.values.LargeMediumPadding
import com.xenon.mylibrary.values.LargestBiggerSpacing
import com.xenon.mylibrary.values.MediumPadding
import com.xenon.mylibrary.values.SmallSpacing
import com.xenonware.launcher.R
import com.xenonware.launcher.viewmodel.DevSettingsViewModel
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun DevSettingsItems(
    viewModel: DevSettingsViewModel,
    mainContextFont: FontFamily = QuicksandTitleVariable,
    subContextFont: FontFamily? = null,
) {
    val (_, _, _, outerGroupSpacing, _, _, _) =
        LocalSettingsDefaults.current.resolved()

    val devModeEnabled by viewModel.devModeToggleState.collectAsState()
    val experimentalOptionsEnabled by viewModel.experimentalOptionsEnabled.collectAsState()
    val crashLogExists by viewModel.crashLogExists.collectAsState()
    
    var showCrashLogDialog by remember { mutableStateOf(false) }
    var currentCrashLog by remember { mutableStateOf("") }

    var showMediaDumpDialog by remember { mutableStateOf(false) }
    var currentMediaDump by remember { mutableStateOf("") }
    
    var showNotificationDumpDialog by remember { mutableStateOf(false) }
    var currentNotificationDump by remember { mutableStateOf("") }

    val hazeState = rememberHazeState()

    val crashLogSubtitle =
        if (crashLogExists) stringResource(R.string.recent_crashes) else stringResource(R.string.no_crashes)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(outerGroupSpacing),
    ) {
        SettingsGroup {
            item {
                SettingsSwitchTile(
                    title = stringResource(R.string.enable_dev_mode),
                    checked = devModeEnabled,
                    onCheckedChange = { viewModel.setDeveloperModeEnabled(it) },
                    onClick = { viewModel.setDeveloperModeEnabled(!devModeEnabled) },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsSwitchTile(
                    title = stringResource(R.string.experimental_options),
                    subtitle = stringResource(R.string.experimental_options_description),
                    checked = experimentalOptionsEnabled,
                    onCheckedChange = { viewModel.setExperimentalOptionsEnabled(it) },
                    onClick = { viewModel.setExperimentalOptionsEnabled(!experimentalOptionsEnabled) },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
        }

        SettingsGroup {
            item {
                SettingsTileContext(
                    title = stringResource(R.string.crash_logs),
                    subtitle = crashLogSubtitle,
                    icon = { XenonIcon(Icons.Rounded.BugReport).Render(Modifier) },
                    showContext = true,
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    contextContent = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = MediumPadding)
                                .padding(horizontal = LargeMediumPadding),
                            verticalArrangement = Arrangement.spacedBy(SmallSpacing)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(SmallSpacing)
                            ) {
                                TextButton(
                                    onClick = {
                                        currentCrashLog = viewModel.readCrashLog()
                                        showCrashLogDialog = true
                                    },
                                    enabled = crashLogExists,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(SmallSpacing)
                                    ) {
                                        XenonIcon(Icons.Rounded.Description).Render(Modifier)
                                        Text(stringResource(R.string.view))
                                    }
                                }

                                TextButton(
                                    onClick = { viewModel.shareCrashLog() },
                                    enabled = crashLogExists,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(SmallSpacing)
                                    ) {
                                        XenonIcon(Icons.Rounded.Share).Render(Modifier)
                                        Text(stringResource(R.string.share))
                                    }
                                }

                                TextButton(
                                    onClick = { viewModel.clearCrashLog() },
                                    enabled = crashLogExists,
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(SmallSpacing)
                                    ) {
                                        XenonIcon(Icons.Rounded.Delete).Render(Modifier)
                                        Text(stringResource(R.string.clear))
                                    }
                                }
                            }

                            Button(
                                onClick = { viewModel.contactDeveloper() },
                                enabled = crashLogExists,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(SmallSpacing)
                                ) {
                                    Icon(Icons.Rounded.Email, null, modifier = Modifier.size(LargestBiggerSpacing))
                                    Text(stringResource(R.string.contact_developer))
                                }
                            }
                        }
                    }
                )
            }

            item {
                SettingsTileContext(
                    title = stringResource(R.string.media_debug),
                    subtitle = stringResource(R.string.media_debug_description),
                    icon = { XenonIcon(Icons.Rounded.MusicNote).Render(Modifier) },
                    showContext = true,
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    contextContent = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = MediumPadding),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(
                                onClick = {
                                    currentMediaDump = viewModel.dumpMediaControls()
                                    showMediaDumpDialog = true
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    XenonIcon(Icons.Rounded.Description).Render(Modifier)
                                    Text(stringResource(R.string.dump_media_state))
                                }
                            }
                        }
                    }
                )
            }

            item {
                SettingsTileContext(
                    title = stringResource(R.string.notification_debug),
                    subtitle = stringResource(R.string.notification_debug_description),
                    icon = { XenonIcon(Icons.Rounded.Notifications).Render(Modifier) },
                    showContext = true,
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    contextContent = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = MediumPadding),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(
                                onClick = {
                                    currentNotificationDump = viewModel.dumpNotifications()
                                    showNotificationDumpDialog = true
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    XenonIcon(Icons.Rounded.Description).Render(Modifier)
                                    Text(stringResource(R.string.dump_notifications))
                                }
                            }
                        }
                    }
                )
            }
        }

        SettingsGroup {
            item {
                SettingsTile(
                    title = stringResource(R.string.force_setup_flow),
                    subtitle = stringResource(R.string.force_setup_flow_description),
                    icon = { XenonIcon(Icons.Rounded.RestartAlt).Render(Modifier) },
                    onClick = { viewModel.restartSetup() },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
        }

        // A single scrim for whichever dialog is open. It fades in and out on its own clock
        // rather than appearing/disappearing with each dialog, so the blur ramps instead of
        // popping. One scrim also means the haze never stacks when dialogs swap.
        val isAnyDialogOpen = showCrashLogDialog || showMediaDumpDialog || showNotificationDumpDialog

        val dialogHazeProgress by animateFloatAsState(
            targetValue = if (isAnyDialogOpen) 1f else 0f,
            animationSpec = tween(durationMillis = 300, easing = EaseOut),
            label = "dialogHazeProgress"
        )

        // Haze 2 reads animated snapshot state inside the Style block, so the scrim ramps without
        // recomposing the hazeBlur call site.
        val dialogHazeStyle = remember {
            HazeBlurStyle {
                alpha(dialogHazeProgress)
            }
        }

        if (dialogHazeProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = dialogHazeStyle
                    )
            )
        }

        if (showCrashLogDialog) {
            XenonDialog(
                onDismissRequest = { showCrashLogDialog = false },
                title = stringResource(R.string.crash_log),
                confirmButtonText = stringResource(R.string.close),
                onConfirmButtonClick = { showCrashLogDialog = false },
                mainContextFont = mainContextFont,
                subContextFont = subContextFont
            ) {
                Text(
                    text = currentCrashLog,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(MediumPadding)
                )
            }
        }
        if (showMediaDumpDialog) {
            XenonDialog(
                onDismissRequest = { showMediaDumpDialog = false },
                title = stringResource(R.string.media_state_dump),
                confirmButtonText = stringResource(R.string.close),
                onConfirmButtonClick = { showMediaDumpDialog = false },
                mainContextFont = mainContextFont,
                subContextFont = subContextFont
            ) {
                val scrollState = rememberScrollState()
                Column {
                    TextButton(
                        onClick = { viewModel.copyToClipboard(currentMediaDump) },
                        modifier = Modifier.align(Alignment.End).padding(end = MediumPadding)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            XenonIcon(Icons.Rounded.ContentCopy).Render(Modifier.size(18.dp))
                            Text(stringResource(R.string.copy))
                        }
                    }
                    Box(modifier = Modifier.heightIn(max = 400.dp).verticalScroll(scrollState)) {
                        Text(
                            text = currentMediaDump,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(MediumPadding)
                        )
                    }
                }
            }
        }

        if (showNotificationDumpDialog) {
            XenonDialog(
                onDismissRequest = { showNotificationDumpDialog = false },
                title = stringResource(R.string.notification_dump),
                confirmButtonText = stringResource(R.string.close),
                onConfirmButtonClick = { showNotificationDumpDialog = false },
                mainContextFont = mainContextFont,
                subContextFont = subContextFont
            ) {
                val scrollState = rememberScrollState()
                Column {
                    TextButton(
                        onClick = { viewModel.copyToClipboard(currentNotificationDump) },
                        modifier = Modifier.align(Alignment.End).padding(end = MediumPadding)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            XenonIcon(Icons.Rounded.ContentCopy).Render(Modifier.size(18.dp))
                            Text(stringResource(R.string.copy))
                        }
                    }
                    Box(modifier = Modifier.heightIn(max = 400.dp).verticalScroll(scrollState)) {
                        Text(
                            text = currentNotificationDump,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(MediumPadding)
                        )
                    }
                }
            }
        }
    }
}
