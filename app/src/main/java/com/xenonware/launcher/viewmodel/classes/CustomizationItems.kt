package com.xenonware.launcher.viewmodel.classes

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xenon.mylibrary.R
import com.xenon.mylibrary.res.LocalSettingsDefaults
import com.xenon.mylibrary.res.LocalTilePosition
import com.xenon.mylibrary.res.SettingsGroup
import com.xenon.mylibrary.res.SettingsSwitchMenuTile
import com.xenon.mylibrary.res.SettingsSwitchTile
import com.xenon.mylibrary.res.SettingsSwitchTileContext
import com.xenon.mylibrary.res.SettingsTile
import com.xenon.mylibrary.res.SettingsTileContext
import com.xenon.mylibrary.res.XenonSingleChoiceButtonGroup
import com.xenon.mylibrary.res.resolved
import com.xenon.mylibrary.res.tileShape
import com.xenon.mylibrary.theme.LayoutType
import com.xenon.mylibrary.theme.QuicksandTitleVariable
import com.xenon.mylibrary.values.BiggestCornerRadius
import com.xenon.mylibrary.values.BiggestSpacing
import com.xenon.mylibrary.values.ExtraLargeCornerRadius
import com.xenon.mylibrary.values.HugerSpacing
import com.xenon.mylibrary.values.LargeMediumPadding
import com.xenon.mylibrary.values.LargeMediumSpacer
import com.xenon.mylibrary.values.LargerSpacing
import com.xenon.mylibrary.values.LargestBiggerSpacing
import com.xenon.mylibrary.values.LargestCornerRadius
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.MediumSmallSpacing
import com.xenon.mylibrary.values.MediumSmallerCornerRadius
import com.xenon.mylibrary.values.MediumSpacer
import com.xenon.mylibrary.values.SmallSpacer
import com.xenon.mylibrary.values.SmallerStroke
import com.xenonware.launcher.R.string
import com.xenonware.launcher.model.AppInfo
import com.xenonware.launcher.model.FabAction
import com.xenonware.launcher.ui.res.IconShape
import com.xenonware.launcher.ui.theme.LocalIsDarkTheme
import com.xenonware.launcher.util.APP_ICON_SIZE_SLIDER_STEPS
import com.xenonware.launcher.util.CLOCK_SIZE_SLIDER_STEPS
import com.xenonware.launcher.util.ClockFont
import com.xenonware.launcher.util.DEFAULT_APP_ICON_PERCENT
import com.xenonware.launcher.util.DEFAULT_DOCK_MAX_WIDTH
import com.xenonware.launcher.util.DEFAULT_DOCK_SIZE_PERCENT
import com.xenonware.launcher.util.DEFAULT_GLASS_OPACITY_PERCENT
import com.xenonware.launcher.util.DOCK_MAX_WIDTH_SLIDER_STEPS
import com.xenonware.launcher.util.DOCK_SIZE_SLIDER_STEPS
import com.xenonware.launcher.util.GLASS_OPACITY_SLIDER_STEPS
import com.xenonware.launcher.util.MAX_GLASS_OPACITY
import com.xenonware.launcher.util.MAX_GLASS_OPACITY_PERCENT
import com.xenonware.launcher.util.MAX_APP_ICON_PERCENT
import com.xenonware.launcher.util.MAX_APP_ICON_SIZE_SCALE
import com.xenonware.launcher.util.MAX_CLOCK_SIZE_SCALE
import com.xenonware.launcher.util.MAX_DOCK_MAX_WIDTH
import com.xenonware.launcher.util.MAX_DOCK_SIZE_PERCENT
import com.xenonware.launcher.util.MAX_DOCK_SIZE_SCALE
import com.xenonware.launcher.util.MIN_APP_ICON_PERCENT
import com.xenonware.launcher.util.MIN_APP_ICON_SIZE_SCALE
import com.xenonware.launcher.util.MIN_CLOCK_SIZE_SCALE
import com.xenonware.launcher.util.MIN_DOCK_MAX_WIDTH
import com.xenonware.launcher.util.MIN_DOCK_SIZE_PERCENT
import com.xenonware.launcher.util.MIN_DOCK_SIZE_SCALE
import com.xenonware.launcher.util.MIN_GLASS_OPACITY
import com.xenonware.launcher.util.MIN_GLASS_OPACITY_PERCENT
import com.xenonware.launcher.util.UsageAccessUtils
import com.xenonware.launcher.util.appIconSizePercent
import com.xenonware.launcher.util.clockSizePercent
import com.xenonware.launcher.util.dockSizePercent
import com.xenonware.launcher.util.glassOpacityPercent
import com.xenonware.launcher.viewmodel.FabConfigMode
import com.xenonware.launcher.viewmodel.SettingsViewModel
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CustomizationItems(
    viewModel: SettingsViewModel,
    layoutType: LayoutType = LayoutType.COMPACT,
    tileContentColor: Color = MaterialTheme.colorScheme.onSurface,
    useGroupStyling: Boolean = true,
    mainContextFont: FontFamily = QuicksandTitleVariable,
    subContextFont: FontFamily? = null,
    onShowHiddenApps: () -> Unit = {},
) {
    val context = LocalContext.current
    val (_, _, _, outerGroupSpacing, _, _, tileSubtitleColor) =
        LocalSettingsDefaults.current.resolved()

    val showClock by viewModel.showClockAtAGlance.collectAsState()
    val clockSizeScale by viewModel.clockSizeScale.collectAsState()
    val clockFont by viewModel.clockFont.collectAsState()
    val experimentalOptionsEnabled by viewModel.experimentalOptionsEnabled.collectAsState()
    val experimentalWidgetAdjustmentsEnabled by viewModel.experimentalWidgetAdjustmentsEnabled.collectAsState()
    val notificationIndicatorType by viewModel.notificationIndicatorType.collectAsState()
    val notificationMessageType by viewModel.notificationMessageType.collectAsState()
    val tempUnit by viewModel.tempUnit.collectAsState()
    val hideAtAGlance by viewModel.hideAtAGlance.collectAsState()
    val infiniteScroll by viewModel.infiniteScroll.collectAsState()
    val hideDockScrolling by viewModel.hideDockScrolling.collectAsState()
    val hideDockScrollingOnlySmall by viewModel.hideDockScrollingOnlySmall.collectAsState()
    val dockSwipePages by viewModel.dockSwipePages.collectAsState()
    val hideDockWidgets by viewModel.hideDockWidgets.collectAsState()
    val hideDockWidgetsLandscapeOnly by viewModel.hideDockWidgetsLandscapeOnly.collectAsState()
    val hideDockMedia by viewModel.hideDockMedia.collectAsState()
    val hideDockMediaLandscapeOnly by viewModel.hideDockMediaLandscapeOnly.collectAsState()
    val hideDockInAppDrawer by viewModel.hideDockInAppDrawer.collectAsState()
    val dockSizeScale by viewModel.dockSizeScale.collectAsState()
    val dockMaxWidth by viewModel.dockMaxWidth.collectAsState()
    val hideActionButton by viewModel.hideActionButton.collectAsState()
    val showMuteNotifications by viewModel.showMuteNotifications.collectAsState()
    val showPermanentNotifications by viewModel.showPermanentNotifications.collectAsState()
    val disableGrouping by viewModel.disableGrouping.collectAsState()
    val notificationDeleteSinglePress by viewModel.notificationDeleteSinglePress.collectAsState()
    val bubbleShortcutEnabled by viewModel.bubbleShortcutEnabled.collectAsState()
    val freeformShortcutEnabled by viewModel.freeformShortcutEnabled.collectAsState()
    val bubbleSupported by viewModel.bubbleSupported.collectAsState()
    val hasPrivilegedShell by viewModel.hasPrivilegedShell.collectAsState()
    val isRequestingPrivilegedShell by viewModel.isRequestingPrivilegedShell.collectAsState()

    val isGridLayout by viewModel.isGridLayout.collectAsState()
    val openKeyboard by viewModel.openKeyboard.collectAsState()
    val openKeyboardPortraitOnly by viewModel.openKeyboardPortraitOnly.collectAsState()
    val advancedSearchEnabled by viewModel.advancedSearchEnabled.collectAsState()
    val appSuggestionsEnabled by viewModel.appSuggestionsEnabled.collectAsState()
    val hasUsageAccess by viewModel.hasUsageAccess.collectAsState()
    val excludedSuggestionPackages by viewModel.suggestionExcludedPackages.collectAsState()
    val excludedSuggestionCount = excludedSuggestionPackages.size
    val showHiddenAppsInSearch by viewModel.showHiddenAppsInSearch.collectAsState()
    val dockSafeDrawIme by viewModel.dockSafeDrawIme.collectAsState()
    val dockSafeDrawImePortraitOnly by viewModel.dockSafeDrawImePortraitOnly.collectAsState()
    val dockSafeDrawImeHardwareKeyboardOnly by viewModel.dockSafeDrawImeHardwareKeyboardOnly.collectAsState()
    val drawerIconShape by viewModel.drawerIconShape.collectAsState()
    val drawerIconShadow by viewModel.drawerIconShadow.collectAsState()
    val globalIconPack by viewModel.globalIconPack.collectAsState()
    val badgeType by viewModel.notificationBadgeType.collectAsState()
    val appLabelsEnabled by viewModel.appLabelsEnabled.collectAsState()
    val appIconSizeScale by viewModel.appIconSizeScale.collectAsState()
    val blurEnabled by viewModel.blurEnabled.collectAsState()
    val glassOpacity by viewModel.glassOpacity.collectAsState()

    val fabSingleTapAction by viewModel.fabSingleTapAction.collectAsState()
    val fabDoubleTapAction by viewModel.fabDoubleTapAction.collectAsState()
    val fabLongPressAction by viewModel.fabLongPressAction.collectAsState()
    val fabSwipeUpAction by viewModel.fabSwipeUpAction.collectAsState()
    val fabSingleTapValue by viewModel.fabSingleTapValue.collectAsState()
    val fabDoubleTapValue by viewModel.fabDoubleTapValue.collectAsState()
    val fabLongPressValue by viewModel.fabLongPressValue.collectAsState()
    val fabSwipeUpValue by viewModel.fabSwipeUpValue.collectAsState()
    val apps by viewModel.apps.collectAsState()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(outerGroupSpacing),
    ) {        // --- Home Pages ---
        SettingsGroup {
            item {
                SettingsTile(
                    title = stringResource(string.home_pages_title),
                    subtitle = stringResource(string.home_pages_subtitle),
                    onClick = { viewModel.setShowPageOrderDialog(true) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_reorder),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
        }

        // --- App Drawer & Icons ---
        SettingsGroup {
            item {
                SettingsSwitchTile(
                    title = stringResource(id = string.grid_layout),
                    subtitle = if (isGridLayout) stringResource(id = string.using_grid_view) else stringResource(
                        id = string.using_list_view
                    ),
                    checked = isGridLayout,
                    onCheckedChange = { viewModel.setGridLayout(it) },
                    onClick = { viewModel.setGridLayout(!isGridLayout) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_grid),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsTile(
                    title = stringResource(id = string.global_icon_pack),
                    subtitle = if (globalIconPack != null) {
                        val pack = remember(globalIconPack) {
                            viewModel.getInstalledIconPacks()
                                .find { it.activityInfo.packageName == globalIconPack }
                        }
                        pack?.loadLabel(context.packageManager)?.toString() ?: globalIconPack!!
                    } else stringResource(string.system_default),
                    onClick = { viewModel.setShowGlobalIconPackDialog(true) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_package),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(string.app_icon_size),
                    subtitle = stringResource(string.app_icon_size_description),
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_grid),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    showContext = true,
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    enableRipple = false,
                    contextContent = {
                        val haptic = LocalHapticFeedback.current
                        DockSliderContainer(
                            modifier = Modifier.padding(
                                start = LargestPadding,
                                end = LargestPadding,
                                bottom = LargestPadding
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(SmallSpacer)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(string.app_icon_size),
                                        color = tileSubtitleColor,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = mainContextFont
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    val isDefaultSize =
                                        appIconSizePercent(appIconSizeScale) == DEFAULT_APP_ICON_PERCENT
                                    Text(
                                        text = if (isDefaultSize) {
                                            stringResource(
                                                string.app_icon_size_value_default,
                                                appIconSizePercent(appIconSizeScale)
                                            )
                                        } else {
                                            stringResource(
                                                string.app_icon_size_value,
                                                appIconSizePercent(appIconSizeScale)
                                            )
                                        },
                                        color = if (isDefaultSize) tileSubtitleColor else tileContentColor,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = mainContextFont,
                                            fontWeight = if (isDefaultSize) FontWeight.Normal else FontWeight.Bold
                                        )
                                    )
                                }

                                var lastIconSizeTick by remember {
                                    mutableIntStateOf(appIconSizePercent(appIconSizeScale))
                                }
                                @Suppress("DEPRECATION")
                                Slider(
                                    value = appIconSizeScale,
                                    onValueChange = { raw ->
                                        viewModel.setAppIconSizeScale(raw)
                                        val percent = appIconSizePercent(raw)
                                        if (percent != lastIconSizeTick) {
                                            lastIconSizeTick = percent
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    },
                                    valueRange = MIN_APP_ICON_SIZE_SCALE..MAX_APP_ICON_SIZE_SCALE,
                                    steps = APP_ICON_SIZE_SLIDER_STEPS,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "$MIN_APP_ICON_PERCENT%",
                                        color = tileSubtitleColor,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = subContextFont ?: mainContextFont
                                        )
                                    )
                                    Text(
                                        text = "$MAX_APP_ICON_PERCENT%",
                                        color = tileSubtitleColor,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = subContextFont ?: mainContextFont
                                        )
                                    )
                                }
                            }
                        }
                    }
                )
            }
            item {
                // --- Glass Opacity ---
                SettingsTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(string.glass_opacity),
                    subtitle = if (blurEnabled) {
                        stringResource(string.glass_opacity_description)
                    } else {
                        stringResource(string.glass_opacity_description_blur_off)
                    },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_blur),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    showContext = true,
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    enableRipple = false,
                    contextContent = {
                        val haptic = LocalHapticFeedback.current
                        DockSliderContainer(
                            modifier = Modifier.padding(
                                start = LargestPadding,
                                end = LargestPadding,
                                bottom = LargestPadding
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(SmallSpacer)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(string.glass_opacity),
                                        color = tileSubtitleColor,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = mainContextFont
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    val isDefaultOpacity =
                                        glassOpacityPercent(glassOpacity) == DEFAULT_GLASS_OPACITY_PERCENT
                                    Text(
                                        text = if (isDefaultOpacity) {
                                            stringResource(
                                                string.glass_opacity_value_default,
                                                glassOpacityPercent(glassOpacity)
                                            )
                                        } else {
                                            stringResource(
                                                string.glass_opacity_value,
                                                glassOpacityPercent(glassOpacity)
                                            )
                                        },
                                        color = if (isDefaultOpacity) tileSubtitleColor else tileContentColor,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = mainContextFont,
                                            fontWeight = if (isDefaultOpacity) FontWeight.Normal else FontWeight.Bold
                                        )
                                    )
                                }

                                var lastOpacityTick by remember {
                                    mutableIntStateOf(glassOpacityPercent(glassOpacity))
                                }
                                @Suppress("DEPRECATION")
                                Slider(
                                    value = glassOpacity,
                                    onValueChange = { raw ->
                                        viewModel.setGlassOpacity(raw)
                                        val percent = glassOpacityPercent(raw)
                                        if (percent != lastOpacityTick) {
                                            lastOpacityTick = percent
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    },
                                    valueRange = MIN_GLASS_OPACITY..MAX_GLASS_OPACITY,
                                    steps = GLASS_OPACITY_SLIDER_STEPS,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "$MIN_GLASS_OPACITY_PERCENT%",
                                        color = tileSubtitleColor,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = subContextFont ?: mainContextFont
                                        )
                                    )
                                    Text(
                                        text = "$MAX_GLASS_OPACITY_PERCENT%",
                                        color = tileSubtitleColor,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = subContextFont ?: mainContextFont
                                        )
                                    )
                                }
                            }
                        }
                    }
                )
            }
            item {
                // --- Icon Shape Selector ---
                SettingsTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(id = string.icon_shape),
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_shape),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    enableRipple = false,
                    contextContent = {
                        val entries = IconShape.entries
                        val interactionSources = remember { entries.map { MutableInteractionSource() } }
                        val pressedStates = remember {
                            mutableStateListOf<Boolean>().apply {
                                repeat(entries.size) {
                                    add(false)
                                }
                            }
                        }

                        entries.forEachIndexed { index, _ ->
                            LaunchedEffect(interactionSources[index]) {
                                var pressStartTime = 0L
                                interactionSources[index].interactions.collect { interaction ->
                                    when (interaction) {
                                        is PressInteraction.Press -> {
                                            pressedStates[index] = true
                                            pressStartTime = System.currentTimeMillis()
                                        }

                                        is PressInteraction.Release -> {
                                            val duration = System.currentTimeMillis() - pressStartTime
                                            if (duration < 200) delay((200 - duration).milliseconds)
                                            pressedStates[index] = false
                                        }

                                        is PressInteraction.Cancel -> pressedStates[index] = false
                                    }
                                }
                            }
                        }

                        val pressedIndex = pressedStates.indexOfFirst { it }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = LargestPadding,
                                    end = LargestPadding,
                                    bottom = LargestPadding
                                )
                                .clip(RoundedCornerShape(ExtraLargeCornerRadius))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = if (LocalIsDarkTheme.current) 0.5f else 1f))
                                .padding(vertical = LargeMediumPadding)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = LargeMediumPadding)
                                    .height(HugerSpacing),
                                horizontalArrangement = Arrangement.spacedBy(LargeMediumSpacer),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                entries.forEachIndexed { index, shape ->
                                    val isSelected = shape == drawerIconShape
                                    val isPressed = pressedStates[index]
                                    val isNeighborPressed =
                                        pressedIndex != -1 && abs(index - pressedIndex) == 1

                                    val targetWidth = when {
                                        isPressed -> {
                                            val neighbors =
                                                if (index == 0 || index == entries.size - 1) 1 else 2
                                            HugerSpacing + (if (neighbors == 1) MediumSmallSpacing else LargeMediumSpacer)
                                        }

                                        isNeighborPressed -> 58.dp
                                        else -> HugerSpacing
                                    }

                                    val containerWidth by animateDpAsState(
                                        targetValue = targetWidth,
                                        label = "containerWidth",
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )

                                    val containerRadius by animateDpAsState(
                                        targetValue = when {
                                            isPressed -> MediumSmallerCornerRadius
                                            isSelected -> LargestCornerRadius
                                            else -> BiggestCornerRadius
                                        },
                                        label = "containerRadius",
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )

                                    val containerShape = RoundedCornerShape(containerRadius)

                                    Box(
                                        modifier = Modifier
                                            .width(containerWidth)
                                            .fillMaxHeight()
                                            .clip(containerShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                                    alpha = 0.5f
                                                )
                                            )
                                            .border(
                                                width = SmallerStroke,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = containerShape
                                            )
                                            .clickable(
                                                interactionSource = interactionSources[index],
                                                indication = null
                                            ) { viewModel.setDrawerIconShape(shape) }
                                            .padding(LargeMediumPadding),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(BiggestSpacing)
                                                .clip(shape.getShape())
                                                .background(if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }

        // --- Appearance ---
        SettingsGroup {
            item {
                SettingsTile(
                    title = stringResource(string.foreground_colors),
                    subtitle = stringResource(string.foreground_colors_description),
                    onClick = { viewModel.onForegroundColorsClicked() },
                    icon = { Icon(painterResource(R.drawable.ic_blacked_out), null, tint = tileSubtitleColor) },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
        }

        SettingsGroup {
            item {
                SettingsSwitchTile(
                    title = stringResource(string.app_labels),
                    subtitle = if (appLabelsEnabled) stringResource(string.show_app_labels) else stringResource(
                        id = string.hide_app_labels
                    ),
                    checked = appLabelsEnabled,
                    onCheckedChange = { viewModel.setAppLabelsEnabled(it) },
                    onClick = { viewModel.setAppLabelsEnabled(!appLabelsEnabled) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_visibility_off),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsSwitchTile(
                    title = stringResource(id = string.icon_shadows),
                    subtitle = stringResource(id = string.apply_depth_description),
                    checked = drawerIconShadow,
                    onCheckedChange = { viewModel.setDrawerIconShadow(it) },
                    onClick = { viewModel.setDrawerIconShadow(!drawerIconShadow) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_shadow),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
        }

        // --- Search & Keyboard Tweaks ---
        SettingsGroup {
            item {
                SettingsSwitchTile(
                    title = stringResource(id = string.infinite_scroll),
                    subtitle = stringResource(id = string.infinite_scroll_description),
                    checked = infiniteScroll,
                    onCheckedChange = { viewModel.setInfiniteScroll(it) },
                    onClick = { viewModel.setInfiniteScroll(!infiniteScroll) },
                    icon = {
                        Icon(
                            Icons.Rounded.Refresh,
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsSwitchTile(
                    title = stringResource(id = string.advanced_search),
                    subtitle = stringResource(id = string.advanced_search_description),
                    checked = advancedSearchEnabled,
                    onCheckedChange = { viewModel.setAdvancedSearchEnabled(it) },
                    onClick = { viewModel.setAdvancedSearchEnabled(!advancedSearchEnabled) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_search_advanced),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsSwitchMenuTile(
                    title = stringResource(id = string.app_suggestions),
                    subtitle = when {
                        !appSuggestionsEnabled -> stringResource(id = string.app_suggestions_disabled)
                        !hasUsageAccess -> stringResource(id = string.app_suggestions_needs_usage_access)
                        else -> if (excludedSuggestionCount == 0) {
                            stringResource(id = string.suggestion_exclusions_description)
                        } else {
                            stringResource(id = string.suggestion_exclusions_count, excludedSuggestionCount)
                        }
                    },
                    checked = appSuggestionsEnabled,
                    onCheckedChange = { viewModel.setAppSuggestionsEnabled(it) },
                    onClick = {
                        if (appSuggestionsEnabled && !hasUsageAccess) {
                            UsageAccessUtils.requestUsageAccess(context)
                        } else {
                            viewModel.setShowSuggestionExclusionDialog(true)
                        }
                    },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_search_advanced),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsSwitchMenuTile(
                    title = stringResource(id = string.show_hidden_apps),
                    subtitle = stringResource(id = string.show_hidden_apps_description),
                    checked = showHiddenAppsInSearch,
                    onCheckedChange = { viewModel.setShowHiddenAppsInSearch(it) },
                    onClick = onShowHiddenApps,
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_hide),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsSwitchTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(id = string.move_with_keyboard),
                    subtitle = if (dockSafeDrawIme) stringResource(id = string.dock_move_up_description) else stringResource(
                        id = string.dock_stay_bottom_description
                    ),
                    checked = dockSafeDrawIme,
                    onCheckedChange = { viewModel.setDockSafeDrawIme(it) },
                    onClick = { viewModel.setDockSafeDrawIme(!dockSafeDrawIme) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_keyboard_move),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    showContext = dockSafeDrawIme && (layoutType == LayoutType.SMALL || layoutType == LayoutType.COMPACT),
                    contextContent = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = LargestPadding,
                                    end = LargestPadding,
                                    bottom = LargestPadding
                                )
                                .clip(RoundedCornerShape(ExtraLargeCornerRadius))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = if (LocalIsDarkTheme.current) 0.5f else 1f))
                                .padding(LargeMediumPadding),
                            verticalArrangement = Arrangement.spacedBy(MediumSpacer)
                        ) {
                            ContextToggleItem(
                                title = stringResource(id = string.move_only_in_portrait),
                                checked = dockSafeDrawImePortraitOnly,
                                onCheckedChange = { viewModel.setDockSafeDrawImePortraitOnly(it) },
                                description = stringResource(id = string.move_only_in_portrait_description),
                                contentColor = tileContentColor,
                                subtitleColor = tileSubtitleColor
                            )
                            ContextToggleItem(
                                title = stringResource(id = string.hardware_keyboard_only),
                                checked = dockSafeDrawImeHardwareKeyboardOnly,
                                onCheckedChange = { viewModel.setDockSafeDrawImeHardwareKeyboardOnly(it) },
                                description = stringResource(id = string.hardware_keyboard_only_description),
                                contentColor = tileContentColor,
                                subtitleColor = tileSubtitleColor
                            )
                        }
                    }
                )
            }
            item {
                SettingsSwitchTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(id = string.open_keyboard),
                    subtitle = stringResource(id = string.focus_search_description),
                    checked = openKeyboard,
                    onCheckedChange = { viewModel.setOpenKeyboard(it) },
                    onClick = { viewModel.setOpenKeyboard(!openKeyboard) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_keyboard),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    showContext = openKeyboard && (layoutType == LayoutType.SMALL || layoutType == LayoutType.COMPACT),
                    contextContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = LargestPadding,
                                    end = LargestPadding,
                                    bottom = LargestPadding
                                )
                                .clip(RoundedCornerShape(ExtraLargeCornerRadius))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = if (LocalIsDarkTheme.current) 0.5f else 1f))
                                .clickable { viewModel.setOpenKeyboardPortraitOnly(!openKeyboardPortraitOnly) }
                                .padding(LargeMediumPadding)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        stringResource(id = string.open_only_in_portrait),
                                        color = tileContentColor,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        stringResource(id = string.open_only_in_portrait_description),
                                        color = tileSubtitleColor,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(Modifier.width(MediumSpacer))
                                Checkbox(
                                    checked = openKeyboardPortraitOnly,
                                    onCheckedChange = { viewModel.setOpenKeyboardPortraitOnly(it) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = tileSubtitleColor
                                    )
                                )
                            }
                        }
                    }
                )
            }
        }

        // --- Action Button / FAB ---
        SettingsGroup {
            item {
                SettingsSwitchTile(
                    title = stringResource(string.hide_action_button),
                    subtitle = stringResource(string.hide_action_button_description),
                    checked = hideActionButton,
                    onCheckedChange = { viewModel.setHideActionButton(it) },
                    onClick = { viewModel.setHideActionButton(!hideActionButton) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_touch_off),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            if (!hideActionButton) {
                item {
                    SettingsTile(
                        title = stringResource(id = string.fab_single_tap),
                        subtitle = getFabActionTitle(fabSingleTapAction, fabSingleTapValue, apps),
                        onClick = { viewModel.setShowFabConfig(FabConfigMode.SINGLE) },
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_touch_app),
                                null,
                                tint = tileSubtitleColor
                            )
                        },
                        mainContextFont = mainContextFont,
                        subContextFont = subContextFont
                    )
                }
                item {
                    SettingsTile(
                        title = stringResource(id = string.fab_double_tap),
                        subtitle = getFabActionTitle(fabDoubleTapAction, fabDoubleTapValue, apps),
                        onClick = { viewModel.setShowFabConfig(FabConfigMode.DOUBLE) },
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_touch_double),
                                null,
                                tint = tileSubtitleColor
                            )
                        },
                        mainContextFont = mainContextFont,
                        subContextFont = subContextFont
                    )
                }
                item {
                    SettingsTile(
                        title = stringResource(id = string.fab_long_press),
                        subtitle = getFabActionTitle(fabLongPressAction, fabLongPressValue, apps),
                        onClick = { viewModel.setShowFabConfig(FabConfigMode.LONG) },
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_touch_long),
                                null,
                                tint = tileSubtitleColor
                            )
                        },
                        mainContextFont = mainContextFont,
                        subContextFont = subContextFont
                    )
                }
                item {
                    SettingsTile(
                        title = stringResource(id = string.fab_swipe_up),
                        subtitle = getFabActionTitle(fabSwipeUpAction, fabSwipeUpValue, apps),
                        onClick = { viewModel.setShowFabConfig(FabConfigMode.SWIPE_UP) },
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_touch_swipe_up),
                                null,
                                tint = tileSubtitleColor
                            )
                        },
                        mainContextFont = mainContextFont,
                        subContextFont = subContextFont
                    )
                }
            }

            // --- Notification Badges Tweaks ---
            item {
                SettingsTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(id = string.notification_badges),
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_badge),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    enableRipple = false,
                    contextContent = {
                        XenonSingleChoiceButtonGroup(
                            options = listOf(0, 1, 2),
                            selectedOption = badgeType,
                            onOptionSelect = { viewModel.setNotificationBadgeType(it) },
                            label = { type ->
                                when (type) {
                                    0 -> stringResource(id = string.none)
                                    1 -> stringResource(id = string.dot)
                                    2 -> stringResource(id = string.number)
                                    else -> ""
                                }
                            },
                            mainContextFont = mainContextFont,
                            subContextFont = subContextFont,
                            unselectedIcon = { type ->
                                Icon(
                                    imageVector = when (type) {
                                        0 -> Icons.Rounded.NotificationsOff
                                        1 -> Icons.Rounded.Circle
                                        else -> Icons.Rounded.Numbers
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(LargestBiggerSpacing),
                                    tint = tileSubtitleColor
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = LargestPadding,
                                    end = LargestPadding,
                                    bottom = LargestPadding
                                )
                        )
                    }
                )
            }

            // --- At a Glance Tweaks ---
            item {
                SettingsSwitchTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(string.show_clock_at_a_glance),
                    subtitle = stringResource(string.show_clock_at_a_glance_description),
                    checked = showClock,
                    onCheckedChange = { viewModel.setShowClockAtAGlance(it) },
                    onClick = { viewModel.setShowClockAtAGlance(!showClock) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_at_a_glance_clock),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    showContext = showClock,
                    enableRipple = false,
                    contextContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = if (LocalIsDarkTheme.current) 0.5f else 1f))
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(LargerSpacing)
                            ) {
                                // --- Font ---
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(SmallSpacer)
                                ) {
                                    Text(
                                        text = stringResource(string.clock_font),
                                        color = tileSubtitleColor,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = mainContextFont
                                        )
                                    )
                                    XenonSingleChoiceButtonGroup(
                                        options = ClockFont.entries,
                                        selectedOption = clockFont,
                                        onOptionSelect = { viewModel.setClockFont(it) },
                                        label = { font ->
                                            when (font) {
                                                ClockFont.MAIN -> stringResource(string.clock_font_main)
                                                ClockFont.SECONDARY -> stringResource(string.clock_font_secondary)
                                            }
                                        },
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                                        mainContextFont = mainContextFont,
                                        subContextFont = subContextFont,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // --- Size ---
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(SmallSpacer)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(string.clock_size),
                                            color = tileSubtitleColor,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = mainContextFont
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${clockSizePercent(clockSizeScale)}%",
                                            color = tileContentColor,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = mainContextFont,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }

                                    val haptic = LocalHapticFeedback.current
                                    var lastTickPercent by remember { mutableIntStateOf(clockSizePercent(clockSizeScale)) }
                                    @Suppress("DEPRECATION")
                                    Slider(
                                        value = clockSizeScale,
                                        onValueChange = { raw ->
                                            viewModel.setClockSizeScale(raw)
                                            val percent = clockSizePercent(raw)
                                            if (percent != lastTickPercent) {
                                                lastTickPercent = percent
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        },
                                        valueRange = MIN_CLOCK_SIZE_SCALE..MAX_CLOCK_SIZE_SCALE,
                                        steps = CLOCK_SIZE_SLIDER_STEPS,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${(MIN_CLOCK_SIZE_SCALE * 100).roundToInt()}%",
                                            color = tileSubtitleColor,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = subContextFont ?: mainContextFont
                                            )
                                        )
                                        Text(
                                            text = "${(MAX_CLOCK_SIZE_SCALE * 100).roundToInt()}%",
                                            color = tileSubtitleColor,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = subContextFont ?: mainContextFont
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
            }
            item {
                SettingsTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(string.temp_unit),
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_temperature),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    showContext = true,
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    enableRipple = false,
                    contextContent = {
                        XenonSingleChoiceButtonGroup(
                            options = listOf(0, 1),
                            selectedOption = tempUnit,
                            onOptionSelect = { viewModel.setTempUnit(it) },
                            label = { type ->
                                when (type) {
                                    0 -> "Celsius (Â°C)"
                                    1 -> "Fahrenheit (Â°F)"
                                    else -> ""
                                }
                            },
                            mainContextFont = mainContextFont,
                            subContextFont = subContextFont,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = LargestPadding,
                                    end = LargestPadding,
                                    bottom = LargestPadding
                                )
                        )
                    }
                )
            }
        }

        SettingsGroup {
            item {
                SettingsSwitchTile(
                    title = stringResource(string.hide_at_a_glance),
                    subtitle = stringResource(string.hide_at_a_glance_description),
                    checked = hideAtAGlance,
                    onCheckedChange = { viewModel.setHideAtAGlance(it) },
                    onClick = { viewModel.setHideAtAGlance(!hideAtAGlance) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_at_a_glance_show),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }

            // --- Notification Tweaks ---
            item {
                SettingsTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(string.notification_indicator),
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_notification),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    showContext = true,
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    enableRipple = false,
                    contextContent = {
                        val entries = listOf(0, 1, 2)
                        val interactionSources = remember { entries.map { MutableInteractionSource() } }
                        val pressedStates = remember {
                            mutableStateListOf<Boolean>().apply {
                                repeat(entries.size) {
                                    add(false)
                                }
                            }
                        }

                        entries.forEachIndexed { index, _ ->
                            LaunchedEffect(interactionSources[index]) {
                                var pressStartTime = 0L
                                interactionSources[index].interactions.collect { interaction ->
                                    when (interaction) {
                                        is PressInteraction.Press -> {
                                            pressedStates[index] = true
                                            pressStartTime = System.currentTimeMillis()
                                        }

                                        is PressInteraction.Release -> {
                                            val duration = System.currentTimeMillis() - pressStartTime
                                            if (duration < 200) delay((200 - duration).milliseconds)
                                            pressedStates[index] = false
                                        }

                                        is PressInteraction.Cancel -> pressedStates[index] = false
                                    }
                                }
                            }
                        }

                        val pressedIndex = pressedStates.indexOfFirst { it }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = LargestPadding,
                                    end = LargestPadding,
                                    bottom = LargestPadding
                                )
                                .clip(RoundedCornerShape(ExtraLargeCornerRadius))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = if (LocalIsDarkTheme.current) 0.5f else 1f))
                                .padding(vertical = LargeMediumPadding)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = LargeMediumPadding)
                                    .height(HugerSpacing),
                                horizontalArrangement = Arrangement.spacedBy(LargeMediumSpacer),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                entries.forEachIndexed { index, type ->
                                    val isSelected = type == notificationIndicatorType
                                    val isPressed = pressedStates[index]
                                    val isNeighborPressed =
                                        pressedIndex != -1 && abs(index - pressedIndex) == 1

                                    val targetWidth = when {
                                        isPressed -> {
                                            val neighbors =
                                                if (index == 0 || index == entries.size - 1) 1 else 2
                                            HugerSpacing + (if (neighbors == 1) MediumSmallSpacing else LargeMediumSpacer)
                                        }

                                        isNeighborPressed -> 58.dp
                                        else -> HugerSpacing
                                    }

                                    val containerWidth by animateDpAsState(
                                        targetValue = targetWidth,
                                        label = "containerWidth",
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )

                                    val containerRadius by animateDpAsState(
                                        targetValue = when {
                                            isPressed -> MediumSmallerCornerRadius
                                            isSelected -> LargestCornerRadius
                                            else -> BiggestCornerRadius
                                        },
                                        label = "containerRadius",
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )

                                    val containerShape = RoundedCornerShape(containerRadius)

                                    Box(
                                        modifier = Modifier
                                            .width(containerWidth)
                                            .fillMaxHeight()
                                            .clip(containerShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                                    alpha = 0.5f
                                                )
                                            )
                                            .border(
                                                width = SmallerStroke,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = containerShape
                                            )
                                            .clickable(
                                                interactionSource = interactionSources[index],
                                                indication = null
                                            ) { viewModel.setNotificationIndicatorType(type) }
                                            .padding(LargeMediumPadding),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val iconVector = when (type) {
                                            0 -> Icons.Rounded.Block
                                            1 -> Icons.Rounded.Check
                                            else -> Icons.Rounded.EmojiEvents
                                        }
                                        Icon(
                                            imageVector = iconVector,
                                            contentDescription = when (type) {
                                                0 -> stringResource(string.notification_indicator_none)
                                                1 -> stringResource(string.notification_indicator_checkmark)
                                                else -> stringResource(string.notification_indicator_trophy)
                                            },
                                            modifier = Modifier.size(BiggestSpacing),
                                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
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
                    title = stringResource(string.notification_message),
                    subtitle = when (notificationMessageType) {
                        0 -> stringResource(string.notification_message_none)
                        1 -> "\"${stringResource(string.notification_message_no_notification)}\""
                        else -> "\"${stringResource(string.notification_message_up_to_date)}\""
                    },
                    onClick = { viewModel.setShowNotificationMessageDialog(true) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_message),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }


            if (experimentalOptionsEnabled) {
                item {
                    SettingsSwitchTile(
                        title = stringResource(string.show_mute_notifications),
                        subtitle = stringResource(string.show_mute_notifications_description),
                        checked = showMuteNotifications,
                        onCheckedChange = { viewModel.setShowMuteNotifications(it) },
                        onClick = { viewModel.setShowMuteNotifications(!showMuteNotifications) },
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_notification_silenced),
                                null,
                                tint = tileSubtitleColor
                            )
                        },
                        mainContextFont = mainContextFont,
                        subContextFont = subContextFont
                    )
                }
            }

            if (experimentalOptionsEnabled) {
                item {
                    SettingsSwitchTile(
                        title = stringResource(string.show_permanent_notifications),
                        subtitle = stringResource(string.show_permanent_notifications_description),
                        checked = showPermanentNotifications,
                        onCheckedChange = { viewModel.setShowPermanentNotifications(it) },
                        onClick = { viewModel.setShowPermanentNotifications(!showPermanentNotifications) },
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_notification_pin),
                                null,
                                tint = tileSubtitleColor
                            )
                        },
                        mainContextFont = mainContextFont,
                        subContextFont = subContextFont
                    )
                }
            }

            item {
                SettingsSwitchTile(
                    title = stringResource(string.disable_grouping),
                    subtitle = stringResource(string.disable_grouping_description),
                    checked = disableGrouping,
                    onCheckedChange = { viewModel.setDisableGrouping(it) },
                    onClick = { viewModel.setDisableGrouping(!disableGrouping) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_block),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }

            item {
                SettingsSwitchTile(
                    title = stringResource(string.notification_delete_single_press),
                    subtitle = stringResource(string.notification_delete_single_press_description),
                    checked = notificationDeleteSinglePress,
                    onCheckedChange = { viewModel.setNotificationDeleteSinglePress(it) },
                    onClick = { viewModel.setNotificationDeleteSinglePress(!notificationDeleteSinglePress) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_delete),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }

            item {
                val freeformReady = hasPrivilegedShell
                SettingsSwitchTile(
                    title = stringResource(string.freeform_shortcut),
                    subtitle = when {
                        isRequestingPrivilegedShell ->
                            stringResource(string.freeform_shortcut_needs_privilege)

                        !freeformReady -> stringResource(string.freeform_shortcut_needs_privilege)
                        else -> stringResource(string.freeform_shortcut_description)
                    },
                    checked = freeformShortcutEnabled && freeformReady,
                    onCheckedChange = { viewModel.setFreeformShortcutEnabled(it) },
                    onClick = { viewModel.setFreeformShortcutEnabled(!freeformShortcutEnabled) },
                    icon = {
                        Icon(
                            Icons.Rounded.OpenInFull,
                            null,
                            tint = if (freeformReady) tileSubtitleColor
                            else tileSubtitleColor.copy(alpha = 0.38f)
                        )
                    },
                    contentColor = if (freeformReady) Color.Unspecified
                    else tileSubtitleColor.copy(alpha = 0.38f),
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }

            // Bubbles need Android 13 or newer, and the drawer menu already hides its Bubble
            // entry where the platform rejects it. The tile stays visible here so the reason is
            // discoverable, but it is left off and inert — no switch to flip, no tap target —
            // instead of the old behaviour of vanishing while the probe answer was still pending.
            item {
                val bubbleReady = bubbleSupported && hasPrivilegedShell
                SettingsSwitchTile(
                    title = stringResource(string.bubble_shortcut),
                    subtitle = when {
                        !bubbleSupported -> stringResource(string.bubble_shortcut_unsupported)
                        isRequestingPrivilegedShell ->
                            stringResource(string.bubble_shortcut_needs_privilege)

                        !bubbleReady -> stringResource(string.bubble_shortcut_needs_privilege)

                        bubbleShortcutEnabled -> stringResource(string.bubble_shortcut_granted)

                        else -> stringResource(string.bubble_shortcut_description)
                    },
                    checked = bubbleShortcutEnabled && bubbleReady,
                    onCheckedChange = if (bubbleSupported) {
                        { viewModel.setBubbleShortcutEnabled(it) }
                    } else null,
                    onClick = if (bubbleSupported) {
                        { viewModel.setBubbleShortcutEnabled(!bubbleShortcutEnabled) }
                    } else null,
                    icon = {
                        Icon(
                            Icons.Rounded.ChatBubbleOutline,
                            null,
                            tint = if (bubbleReady) tileSubtitleColor
                            else tileSubtitleColor.copy(alpha = 0.38f)
                        )
                    },
                    contentColor = if (bubbleReady) Color.Unspecified
                    else tileSubtitleColor.copy(alpha = 0.38f),
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
        }

        // --- Font Tweaks ---
        SettingsGroup {
            item {
                SettingsTile(
                    title = stringResource(string.font_settings),
                    subtitle = stringResource(string.font_settings_description),
                    onClick = { viewModel.setShowFontConfigDialog(true) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_font),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
        }

        // --- App Menu Tweaks ---
        SettingsGroup {
            item {
                SettingsTile(
                    title = stringResource(string.app_menu_order),
                    subtitle = stringResource(string.app_menu_order_description),
                    onClick = { viewModel.setShowAppMenuOrderDialog(true) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_reorder),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }

            // --- Dock Tweaks ---
            item {
                SettingsSwitchTile(
                    title = stringResource(string.dock_swipe_pages),
                    subtitle = stringResource(string.dock_swipe_pages_description),
                    checked = dockSwipePages,
                    onCheckedChange = { viewModel.setDockSwipePages(it) },
                    onClick = { viewModel.setDockSwipePages(!dockSwipePages) },
                    icon = {
                        Icon(
                            Icons.Rounded.Swipe,
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                SettingsSwitchTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(string.hide_dock_scrolling),
                    subtitle = stringResource(string.hide_dock_scrolling_description),
                    checked = hideDockScrolling,
                    onCheckedChange = { viewModel.setHideDockScrolling(it) },
                    onClick = { viewModel.setHideDockScrolling(!hideDockScrolling) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_scroll),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    showContext = hideDockScrolling && (layoutType == LayoutType.SMALL || layoutType == LayoutType.COMPACT),
                    contextContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = if (LocalIsDarkTheme.current) 0.5f else 1f))
                                .clickable { viewModel.setHideDockScrollingOnlySmall(!hideDockScrollingOnlySmall) }
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        stringResource(string.hide_dock_scrolling_only_small),
                                        color = tileContentColor,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        stringResource(string.hide_dock_scrolling_only_small_description),
                                        color = tileSubtitleColor,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Checkbox(
                                    checked = hideDockScrollingOnlySmall,
                                    onCheckedChange = { viewModel.setHideDockScrollingOnlySmall(it) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = tileSubtitleColor
                                    )
                                )
                            }
                        }
                    }
                )
            }
            item {
                SettingsSwitchTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(string.hide_dock_widgets),
                    subtitle = stringResource(string.hide_dock_widgets_description),
                    checked = hideDockWidgets,
                    onCheckedChange = { viewModel.setHideDockWidgets(it) },
                    onClick = { viewModel.setHideDockWidgets(!hideDockWidgets) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_widgets),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    showContext = hideDockWidgets,
                    contextContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = if (LocalIsDarkTheme.current) 0.5f else 1f))
                                .clickable { viewModel.setHideDockWidgetsLandscapeOnly(!hideDockWidgetsLandscapeOnly) }
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        stringResource(string.hide_dock_only_landscape),
                                        color = tileContentColor,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        stringResource(string.hide_dock_only_landscape_description),
                                        color = tileSubtitleColor,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Checkbox(
                                    checked = hideDockWidgetsLandscapeOnly,
                                    onCheckedChange = { viewModel.setHideDockWidgetsLandscapeOnly(it) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = tileSubtitleColor
                                    )
                                )
                            }
                        }
                    }
                )
            }
            item {
                SettingsSwitchTileContext(
                    shape = tileShape(LocalTilePosition.current),
                    title = stringResource(string.hide_dock_media),
                    subtitle = stringResource(string.hide_dock_media_description),
                    checked = hideDockMedia,
                    onCheckedChange = { viewModel.setHideDockMedia(it) },
                    onClick = { viewModel.setHideDockMedia(!hideDockMedia) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_media),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    showContext = hideDockMedia,
                    contextContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = if (LocalIsDarkTheme.current) 0.5f else 1f))
                                .clickable { viewModel.setHideDockMediaLandscapeOnly(!hideDockMediaLandscapeOnly) }
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        stringResource(string.hide_dock_only_landscape),
                                        color = tileContentColor,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        stringResource(string.hide_dock_only_landscape_description),
                                        color = tileSubtitleColor,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Checkbox(
                                    checked = hideDockMediaLandscapeOnly,
                                    onCheckedChange = { viewModel.setHideDockMediaLandscapeOnly(it) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = tileSubtitleColor
                                    )
                                )
                            }
                        }
                    }
                )
            }
        }

        SettingsGroup {
            item {
                SettingsSwitchTile(
                    title = stringResource(string.hide_dock_app_drawer),
                    subtitle = stringResource(string.hide_dock_app_drawer_description),
                    checked = hideDockInAppDrawer,
                    onCheckedChange = { viewModel.setHideDockInAppDrawer(it) },
                    onClick = { viewModel.setHideDockInAppDrawer(!hideDockInAppDrawer) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_dock_hide),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
            item {
                DockSizeTile(
                    dockSizeScale = dockSizeScale,
                    onDockSizeScaleChange = { viewModel.setDockSizeScale(it) },
                    dockMaxWidth = dockMaxWidth,
                    onDockMaxWidthChange = { viewModel.setDockMaxWidth(it) },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont,
                    useGroupStyling = useGroupStyling
                )
            }
        }

        // --- Music Visualizer Tweaks ---
        SettingsGroup {
            item {
                SettingsTile(
                    title = "Music Visualizer",
                    subtitle = "Customize the appearance and behavior of the music visualizer",
                    onClick = { viewModel.setShowVisualizerConfigDialog(true) },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_media_visualizer),
                            null,
                            tint = tileSubtitleColor
                        )
                    },
                    mainContextFont = mainContextFont,
                    subContextFont = subContextFont
                )
            }
        }

        if (experimentalOptionsEnabled) {

            SettingsGroup {
                item {
                    SettingsSwitchTile(
                        title = stringResource(string.widget_adjustments_experimental_title),
                        subtitle = stringResource(string.experimental_widget_adjustments_description),
                        checked = experimentalWidgetAdjustmentsEnabled,
                        onCheckedChange = { viewModel.setExperimentalWidgetAdjustmentsEnabled(it) },
                        onClick = { viewModel.setExperimentalWidgetAdjustmentsEnabled(!experimentalWidgetAdjustmentsEnabled) },
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_widgets),
                                null,
                                tint = tileSubtitleColor
                            )
                        },
                        mainContextFont = mainContextFont,
                        subContextFont = subContextFont
                    )
                }
            }
        }
    }
}

@Composable
private fun DockSliderContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ExtraLargeCornerRadius))
            .background(
                MaterialTheme.colorScheme.surfaceContainerLowest.copy(
                    alpha = if (LocalIsDarkTheme.current) 0.5f else 1f
                )
            )
            .padding(LargeMediumPadding),
        verticalArrangement = Arrangement.spacedBy(MediumSpacer)
    ) {
        content()
    }
}

@Composable
private fun DockSizeTile(
    dockSizeScale: Float,
    onDockSizeScaleChange: (Float) -> Unit,
    dockMaxWidth: Int,
    onDockMaxWidthChange: (Int) -> Unit,
    mainContextFont: FontFamily,
    subContextFont: FontFamily?,
    useGroupStyling: Boolean,
) {
    val haptic = LocalHapticFeedback.current
    val valueFont = subContextFont ?: mainContextFont

    val settingsDefaults = LocalSettingsDefaults.current.resolved()
    val contentColor = settingsDefaults.tileContentColor
    val subtitleColor = settingsDefaults.tileSubtitleColor
    val groupTileBackgroundColor = settingsDefaults.tileBackgroundColor

    SettingsTileContext(
        backgroundColor = groupTileBackgroundColor,
        contentColor = contentColor,
        subtitleColor = subtitleColor,
        shape = tileShape(LocalTilePosition.current),
        title = stringResource(string.dock_size),
        subtitle = stringResource(string.dock_size_description),
        icon = {
            Icon(
                painterResource(R.drawable.ic_widgets),
                null,
                tint = subtitleColor
            )
        },
        showContext = useGroupStyling,
        mainContextFont = mainContextFont,
        subContextFont = subContextFont,
        enableRipple = false,
        contextContent = {
            DockSliderContainer(
                modifier = Modifier.padding(
                    start = LargestPadding,
                    end = LargestPadding,
                    bottom = LargestPadding
                )
            ) {
                // --- Overall size ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SmallSpacer)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(string.dock_size),
                            color = subtitleColor,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = mainContextFont
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        val isDefaultSize =
                            dockSizePercent(dockSizeScale) == DEFAULT_DOCK_SIZE_PERCENT
                        Text(
                            text = if (isDefaultSize) {
                                stringResource(
                                    string.dock_size_value_default,
                                    dockSizePercent(dockSizeScale)
                                )
                            } else {
                                stringResource(
                                    string.dock_size_value,
                                    dockSizePercent(dockSizeScale)
                                )
                            },
                            color = if (isDefaultSize) subtitleColor else contentColor,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = mainContextFont,
                                fontWeight = if (isDefaultSize) FontWeight.Normal else FontWeight.Bold
                            )
                        )
                    }

                    var lastSizeTick by remember {
                        mutableIntStateOf(dockSizePercent(dockSizeScale))
                    }
                    @Suppress("DEPRECATION")
                    Slider(
                        value = dockSizeScale,
                        onValueChange = { raw ->
                            onDockSizeScaleChange(raw)
                            val percent = dockSizePercent(raw)
                            if (percent != lastSizeTick) {
                                lastSizeTick = percent
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        valueRange = MIN_DOCK_SIZE_SCALE..MAX_DOCK_SIZE_SCALE,
                        steps = DOCK_SIZE_SLIDER_STEPS,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$MIN_DOCK_SIZE_PERCENT%",
                            color = subtitleColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = valueFont)
                        )
                        Text(
                            text = "$MAX_DOCK_SIZE_PERCENT%",
                            color = subtitleColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = valueFont)
                        )
                    }
                }

                HorizontalDivider(color = subtitleColor.copy(alpha = 0.2f))

                // --- Maximum width ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SmallSpacer)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(string.dock_max_width),
                            color = subtitleColor,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = mainContextFont
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        val isDefaultWidth = dockMaxWidth == DEFAULT_DOCK_MAX_WIDTH
                        Text(
                            text = if (isDefaultWidth) {
                                stringResource(string.dock_width_value_default, dockMaxWidth)
                            } else {
                                stringResource(string.dock_width_value, dockMaxWidth)
                            },
                            color = if (isDefaultWidth) subtitleColor else contentColor,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = mainContextFont,
                                fontWeight = if (isDefaultWidth) FontWeight.Normal else FontWeight.Bold
                            )
                        )
                    }

                    var lastWidthTick by remember { mutableIntStateOf(dockMaxWidth) }
                    @Suppress("DEPRECATION")
                    Slider(
                        value = dockMaxWidth.toFloat(),
                        onValueChange = { raw ->
                            val width = raw.roundToInt()
                            onDockMaxWidthChange(width)
                            if (width != lastWidthTick) {
                                lastWidthTick = width
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        valueRange = MIN_DOCK_MAX_WIDTH.toFloat()..MAX_DOCK_MAX_WIDTH.toFloat(),
                        steps = DOCK_MAX_WIDTH_SLIDER_STEPS,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(string.dock_width_value, MIN_DOCK_MAX_WIDTH),
                            color = subtitleColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = valueFont)
                        )
                        Text(
                            text = stringResource(string.dock_width_value, MAX_DOCK_MAX_WIDTH),
                            color = subtitleColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = valueFont)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun ContextToggleItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String,
    contentColor: Color,
    subtitleColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = contentColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                description,
                color = subtitleColor,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.width(MediumSpacer))
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = subtitleColor
            )
        )
    }
}

@Composable
fun getFabActionTitle(action: FabAction, value: String, apps: List<AppInfo>): String {
    return when (action) {
        FabAction.LOCK_DEVICE -> stringResource(string.action_lock_device)
        FabAction.TRIGGER_ASSISTANT -> stringResource(string.action_trigger_assistant)
        FabAction.OPEN_APP -> {
            val app = apps.find { it.packageName == value }
            if (app != null) "${stringResource(string.action_open_app)}: ${app.label}"
            else stringResource(string.action_open_app)
        }

        FabAction.OPEN_LINK -> {
            if (value.isNotEmpty()) "${stringResource(string.action_open_link)}: $value"
            else stringResource(string.action_open_link)
        }

        FabAction.OPEN_SHORTCUT -> {
            if (value.isNotEmpty()) {
                val name = value.substringBefore("|")
                "${stringResource(string.action_open_shortcut)}: $name"
            } else stringResource(string.action_open_shortcut)
        }

        FabAction.TOGGLE_FLASHLIGHT -> stringResource(string.action_toggle_flashlight)
        FabAction.OPEN_APP_DRAWER -> stringResource(string.action_open_app_drawer)
        FabAction.NONE -> stringResource(string.action_none)
    }
}
