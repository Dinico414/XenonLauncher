package com.xenonware.launcher.ui.layouts.settings

import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.max
import com.xenon.mylibrary.ActivityScreen
import com.xenon.mylibrary.theme.DeviceConfigProvider
import com.xenon.mylibrary.theme.LayoutType
import com.xenon.mylibrary.values.IconSizeMedium
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.MediumPadding
import com.xenon.mylibrary.values.NoSpacing
import com.xenonware.launcher.R
import com.xenonware.launcher.model.FabAction
import com.xenonware.launcher.pages.PageOrderDialog
import com.xenonware.launcher.ui.res.AppMenuOrderDialog
import com.xenonware.launcher.ui.res.FabActionConfigDialog
import com.xenonware.launcher.ui.res.FontConfigDialog
import com.xenonware.launcher.ui.res.ForegroundBrightnessDialog
import com.xenonware.launcher.ui.res.GlobalIconPackPicker
import com.xenonware.launcher.ui.res.NotificationManagerDialog
import com.xenonware.launcher.ui.res.NotificationMessageDialog
import com.xenonware.launcher.ui.res.VisualizerConfigDialog
import com.xenonware.launcher.ui.res.rememberPostureLabels
import com.xenonware.launcher.util.LocalMainFontFamily
import com.xenonware.launcher.util.LocalSubFontFamily
import com.xenonware.launcher.util.availableOrientations
import com.xenonware.launcher.util.rememberDevicePosture
import com.xenonware.launcher.viewmodel.FabConfigMode
import com.xenonware.launcher.viewmodel.SettingsViewModel
import com.xenonware.launcher.viewmodel.classes.CustomizationItems
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun CustomizationLayout(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel,
    layoutType: LayoutType,
    appSize: IntSize,
) {
    DeviceConfigProvider(appSize = appSize) {

        val windowInfo = LocalWindowInfo.current
        val density = LocalDensity.current
        val appHeight = with(density) { windowInfo.containerSize.height.toDp() }

        val isAppBarExpandable = com.xenon.mylibrary.theme.rememberIsAppBarExpandable(
            windowHeightDp = appHeight,
        )

        val hazeState = rememberHazeState()

        val mainFont = LocalMainFontFamily.current
        val subFont = LocalSubFontFamily.current

        ActivityScreen(
            titleText = stringResource(id = R.string.customization),

            expandable = isAppBarExpandable,

            navigationIconStartPadding = MediumPadding,
            navigationIconPadding = MediumPadding,
            navigationIconSpacing = NoSpacing,
            navigationIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.navigate_back_description),
                    modifier = Modifier.size(IconSizeMedium)
                )
            },
            onNavigationIconClick = onNavigateBack,
            hasNavigationIconExtraContent = false,
            actions = {},
            mainContextFont = mainFont,
            subContextFont = subFont,
            modifier = Modifier.hazeSource(hazeState),
            content = { contentPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = LargestPadding,
                            end = LargestPadding,
                            top = LargestPadding,
                            bottom = max(contentPadding.calculateBottomPadding(), LargestPadding)
                        )
                ) {
                    CustomizationItems(
                        viewModel = viewModel,
                        layoutType = layoutType,
                        mainContextFont = mainFont,
                        subContextFont = subFont,
                        onShowHiddenApps = { viewModel.setShowHiddenApps(true) }
                    )
                }
            })

        val showFontConfigDialog by viewModel.showFontConfigDialog.collectAsState()
        val showAppMenuOrderDialog by viewModel.showAppMenuOrderDialog.collectAsState()
        val fontType by viewModel.fontType.collectAsState()
        val mainFontType by viewModel.mainFontType.collectAsState()
        val robotoFlexSettings by viewModel.robotoFlexSettings.collectAsState()
        val googleSansFlexSettings by viewModel.googleSansFlexSettings.collectAsState()

        val globalIconPack by viewModel.globalIconPack.collectAsState()
        val showGlobalIconPackDialog by viewModel.showGlobalIconPackDialog.collectAsState()

        val showHiddenAppsDialog by viewModel.showHiddenAppsDialog.collectAsState()
        val hiddenApps by viewModel.hiddenApps.collectAsState()
        val apps by viewModel.apps.collectAsState()
        val iconShape by viewModel.drawerIconShape.collectAsState()
        val showShadow by viewModel.drawerIconShadow.collectAsState()

        val fabSingleTapAction by viewModel.fabSingleTapAction.collectAsState()
        val fabDoubleTapAction by viewModel.fabDoubleTapAction.collectAsState()
        val fabLongPressAction by viewModel.fabLongPressAction.collectAsState()
        val fabSwipeUpAction by viewModel.fabSwipeUpAction.collectAsState()
        val fabSingleTapValue by viewModel.fabSingleTapValue.collectAsState()
        val fabDoubleTapValue by viewModel.fabDoubleTapValue.collectAsState()
        val fabLongPressValue by viewModel.fabLongPressValue.collectAsState()
        val fabSwipeUpValue by viewModel.fabSwipeUpValue.collectAsState()
        val showFabConfigMode by viewModel.showFabConfigMode.collectAsState()
        val installedShortcuts by viewModel.installedShortcuts.collectAsState()
        val showVisualizerConfigDialog by viewModel.showVisualizerConfigDialog.collectAsState()

        val showNotificationMessageDialog by viewModel.showNotificationMessageDialog.collectAsState()
        val notificationMessageType by viewModel.notificationMessageType.collectAsState()

        val showPageOrderDialog by viewModel.showPageOrderDialog.collectAsState()

        val showSuggestionExclusionDialog by viewModel.showSuggestionExclusionDialog.collectAsState()
        val suggestionExcludedPackages by viewModel.suggestionExcludedPackages.collectAsState()

        val showForegroundColorsDialog by viewModel.showForegroundColorsDialog.collectAsState()
        val devicePosture = rememberDevicePosture()

        val isAnyDialogOpen = showFontConfigDialog || showAppMenuOrderDialog || showPageOrderDialog ||
                showNotificationMessageDialog || showGlobalIconPackDialog || showHiddenAppsDialog ||
                showVisualizerConfigDialog || showSuggestionExclusionDialog || showForegroundColorsDialog ||
                showFabConfigMode != FabConfigMode.NONE

        val dialogHazeProgress by animateFloatAsState(
            targetValue = if (isAnyDialogOpen) 1f else 0f,
            animationSpec = tween(durationMillis = 300, easing = EaseOut),
            label = "dialogHazeProgress"
        )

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

        if (showFontConfigDialog) {
            FontConfigDialog(
                initialMainFontType = mainFontType,
                initialSecondaryFontType = fontType,
                initialRobotoSettings = robotoFlexSettings,
                initialGoogleSansSettings = googleSansFlexSettings,
                onDismiss = { viewModel.setShowFontConfigDialog(false) },
                onSave = { mainType, secType, roboto, googleSans ->
                    viewModel.setMainFontType(mainType)
                    viewModel.setFontType(secType)
                    viewModel.setRobotoFlexSettings(roboto)
                    viewModel.setGoogleSansFlexSettings(googleSans)
                    viewModel.setShowFontConfigDialog(false)
                }
            )
        }

        if (showPageOrderDialog) {
            val pageRegistry by viewModel.pageRegistry.collectAsState()
            PageOrderDialog(
                registry = pageRegistry,
                onDismiss = { viewModel.setShowPageOrderDialog(false) },
                onSave = { order, enabledIds, homeId ->
                    viewModel.applyPageOrder(order, enabledIds, homeId)
                    viewModel.setShowPageOrderDialog(false)
                }
            )
        }

        if (showAppMenuOrderDialog) {
            val currentOrder by viewModel.appMenuOrder.collectAsState()
            val bubbleSupported by viewModel.bubbleSupported.collectAsState()
            AppMenuOrderDialog(
                initialOrder = currentOrder,
                onDismiss = { viewModel.setShowAppMenuOrderDialog(false) },
                onSave = { newOrder ->
                    viewModel.setAppMenuOrder(newOrder)
                    viewModel.setShowAppMenuOrderDialog(false)
                },
                bubbleSupported = bubbleSupported,
            )
        }

        if (showNotificationMessageDialog) {
            NotificationMessageDialog(
                selectedType = notificationMessageType,
                onDismiss = { viewModel.setShowNotificationMessageDialog(false) },
                onSelectType = { type ->
                    viewModel.setNotificationMessageType(type)
                    viewModel.setShowNotificationMessageDialog(false)
                }
            )
        }

        if (showGlobalIconPackDialog) {
            GlobalIconPackPicker(
                iconPacks = remember { viewModel.getInstalledIconPacks() },
                selectedPackage = globalIconPack,
                onPackSelect = { viewModel.setGlobalIconPack(it) },
                onDismiss = { viewModel.setShowGlobalIconPackDialog(false) }
            )
        }

        if (showHiddenAppsDialog) {
            NotificationManagerDialog(
                allApps = apps,
                visibleApps = hiddenApps,
                title = stringResource(R.string.hidden_apps),
                description = stringResource(R.string.hidden_apps_description),
                emptyMeansAllSelected = false,
                onDismiss = { viewModel.setShowHiddenApps(false) },
                onSave = { viewModel.setHiddenApps(it) },
                iconShape = iconShape,
                showShadow = showShadow
            )
        }

        if (showSuggestionExclusionDialog) {
            NotificationManagerDialog(
                allApps = apps,
                visibleApps = suggestionExcludedPackages,
                title = stringResource(R.string.app_suggestions),
                description = stringResource(R.string.suggestion_exclusions_description),
                emptyMeansAllSelected = false,
                onDismiss = { viewModel.setShowSuggestionExclusionDialog(false) },
                onSave = { viewModel.setSuggestionExcludedPackages(it) },
                iconShape = iconShape,
                showShadow = showShadow
            )
        }

        if (showFabConfigMode != FabConfigMode.NONE) {
            val initialAction = when (showFabConfigMode) {
                FabConfigMode.SINGLE -> fabSingleTapAction
                FabConfigMode.DOUBLE -> fabDoubleTapAction
                FabConfigMode.LONG -> fabLongPressAction
                FabConfigMode.SWIPE_UP -> fabSwipeUpAction
                else -> FabAction.NONE
            }
            val initialValue = when (showFabConfigMode) {
                FabConfigMode.SINGLE -> fabSingleTapValue
                FabConfigMode.DOUBLE -> fabDoubleTapValue
                FabConfigMode.LONG -> fabLongPressValue
                FabConfigMode.SWIPE_UP -> fabSwipeUpValue
                else -> ""
            }
            FabActionConfigDialog(
                configMode = showFabConfigMode,
                apps = apps,
                installedShortcuts = installedShortcuts,
                initialAction = initialAction,
                initialValue = initialValue,
                iconShape = iconShape,
                showShadow = showShadow,
                onDismiss = { viewModel.setShowFabConfig(FabConfigMode.NONE) },
                onSave = { action, value ->
                    viewModel.setFabAction(showFabConfigMode, action, value)
                    viewModel.setShowFabConfig(FabConfigMode.NONE)
                },
                onPickShortcut = {
                }
            )
        }

        if (showVisualizerConfigDialog) {
            VisualizerConfigDialog(
                onDismiss = { viewModel.setShowVisualizerConfigDialog(false) }
            )
        }

        if (showForegroundColorsDialog) {
            ForegroundBrightnessDialog(
                onDismiss = { viewModel.dismissForegroundColorsDialog() },
                orientations = devicePosture.availableOrientations(),
                initialOrientation = devicePosture.orientation,
                modeFor = { target, orientation -> viewModel.foregroundMode(target, orientation) },
                onModeChange = { target, orientation, mode ->
                    viewModel.setForegroundMode(target, orientation, mode)
                },
                dialogTitle = stringResource(id = R.string.foreground_colors),
                confirmText = stringResource(id = R.string.foreground_confirm),
                statusBarLabel = stringResource(id = R.string.foreground_status_bar),
                eventLabel = stringResource(id = R.string.foreground_event),
                contentLabel = stringResource(id = R.string.foreground_content),
                autoLabel = stringResource(id = R.string.foreground_auto),
                darkLabel = stringResource(id = R.string.foreground_dark),
                lightLabel = stringResource(id = R.string.foreground_light),
                postureLabels = rememberPostureLabels(),
                mainContextFont = mainFont,
                subContextFont = subFont,
            )
        }
    }
}
