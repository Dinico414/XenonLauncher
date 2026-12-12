package com.xenonware.launcher.ui.layouts.dev_settings

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.xenon.mylibrary.ActivityScreen
import com.xenon.mylibrary.theme.DeviceConfigProvider
import com.xenon.mylibrary.theme.LayoutType
import com.xenon.mylibrary.theme.LocalDeviceConfig
import com.xenon.mylibrary.theme.coverValue
import com.xenon.mylibrary.theme.isAppBarExpandable
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.MediumPadding
import com.xenon.mylibrary.values.NoSpacing
import com.xenonware.launcher.R
import com.xenonware.launcher.util.LocalMainFontFamily
import com.xenonware.launcher.util.LocalSubFontFamily
import com.xenonware.launcher.viewmodel.DevSettingsViewModel
import com.xenonware.launcher.viewmodel.classes.DevSettingsItems
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Developer options. Cover mode is a mode, not a second screen: the only differences are the
 * padding tokens and the app bar's expandability, and both come from Commons
 * (`coverValue`, `isAppBarExpandable`) so they cannot drift from the other Xenon apps.
 */
@Composable
fun DevSettings(
    onNavigateBack: () -> Unit,
    viewModel: DevSettingsViewModel,
    layoutType: LayoutType,
    isLandscape: Boolean,
    appSize: IntSize,
) {
    DeviceConfigProvider(appSize = appSize) {

        val hazeState = rememberHazeState()
        val context = LocalContext.current
        val mainFont = LocalMainFontFamily.current
        val subFont = LocalSubFontFamily.current

        val isCompact =
            LocalDeviceConfig.current.isCommunicator || LocalDeviceConfig.current.isMindOne
        // Window height in dp from the true container size; screenHeightDp lags resizes.
        val windowInfo = LocalWindowInfo.current
        val density = LocalDensity.current
        val appHeight = with(density) { windowInfo.containerSize.height.toDp() }

        val isAppBarExpandable = isAppBarExpandable(
            layoutType = layoutType,
            isLandscape = isLandscape,
            isCompactDevice = isCompact,
            appHeight = appHeight
        )

        // Cover mode used to get its own screen with hand-rolled padding; these values are the only
        // difference left, so they travel through `coverValue` instead of a second file.
        val contentHorizontalPadding = coverValue(LargestPadding, NoSpacing)
        val contentTopPadding = coverValue(LargestPadding, MediumPadding)
        val contentBottomPadding = coverValue(LargestPadding, MediumPadding)

        ActivityScreen(
            titleText = stringResource(id = R.string.developer_options_title),

            expandable = isAppBarExpandable,

            navigationIconStartPadding = MediumPadding,
            navigationIconPadding = MediumPadding,
            navigationIconSpacing = NoSpacing,
            navigationIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.navigate_back_description),
                    modifier = Modifier.size(24.dp)
                )
            },
            onNavigationIconClick = onNavigateBack,
            hasNavigationIconExtraContent = false,
            actions = {
                IconButton(onClick = {
                    val packageManager = context.packageManager
                    val intent = packageManager.getLaunchIntentForPackage(context.packageName)
                    val componentName = intent?.component
                    val mainIntent = Intent.makeRestartActivityTask(componentName)
                    context.startActivity(mainIntent)
                    Runtime.getRuntime().exit(0)
                }) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = stringResource(R.string.restart_app)
                    )
                }
            },
            mainContextFont = mainFont,
            subContextFont = subFont,
            modifier = Modifier.hazeSource(hazeState),
            content = { contentPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = contentHorizontalPadding,
                            end = contentHorizontalPadding,
                            // ActivityScreen already applies contentPadding.top upstream.
                            top = contentTopPadding,
                            bottom = max(
                                contentPadding.calculateBottomPadding(),
                                contentBottomPadding
                            )
                        )
                ) {
                    DevSettingsItems(
                        viewModel = viewModel,
                        mainContextFont = mainFont,
                        subContextFont = subFont
                    )
                }
            }

        )
    }
}
