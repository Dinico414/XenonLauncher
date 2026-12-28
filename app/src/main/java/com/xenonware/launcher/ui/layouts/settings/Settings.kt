package com.xenonware.launcher.ui.layouts.settings

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.max
import androidx.core.content.IntentCompat
import com.xenon.mylibrary.ActivityScreen
import com.xenon.mylibrary.res.DialogClearDataConfirmation
import com.xenon.mylibrary.res.DialogCoverDisplaySelection
import com.xenon.mylibrary.res.DialogResetSettingsConfirmation
import com.xenon.mylibrary.res.DialogSignOut
import com.xenon.mylibrary.res.DialogThemeSelection
import com.xenon.mylibrary.res.DialogVersionNumber
import com.xenon.mylibrary.res.ThemeSetting
import com.xenon.mylibrary.theme.DeviceConfigProvider
import com.xenon.mylibrary.theme.coverValue
import com.xenon.mylibrary.values.IconSizeMedium
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.MediumPadding
import com.xenon.mylibrary.values.NoSpacing
import com.xenonware.launcher.BuildConfig
import com.xenonware.launcher.R
import com.xenonware.launcher.model.FabAction
import com.xenonware.launcher.presentation.sign_in.GoogleAuthUiClient
import com.xenonware.launcher.presentation.sign_in.SignInState
import com.xenonware.launcher.ui.res.BackupRestoreDialog
import com.xenonware.launcher.ui.res.CalendarSelectionDialog
import com.xenonware.launcher.ui.res.FabActionConfigDialog
import com.xenonware.launcher.ui.res.GlobalIconPackPicker
import com.xenonware.launcher.ui.res.NotificationManagerDialog
import com.xenonware.launcher.ui.res.PermissionsDialog
import com.xenonware.launcher.ui.res.ShortcutConfigDialog
import com.xenonware.launcher.util.LocalMainFontFamily
import com.xenonware.launcher.util.LocalSubFontFamily
import com.xenonware.launcher.viewmodel.FabConfigMode
import com.xenonware.launcher.viewmodel.LauncherViewModel
import com.xenonware.launcher.viewmodel.SettingsViewModel
import com.xenonware.launcher.viewmodel.classes.SettingsItems
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun Settings(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel,
    onNavigateToDeveloperOptions: () -> Unit,
    state: SignInState,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onConfirmSignOut: () -> Unit,
    googleAuthUiClient: GoogleAuthUiClient,
    appSize: IntSize,
) {
    DeviceConfigProvider(appSize = appSize) {

        val context = LocalContext.current

        val currentThemeTitle by viewModel.currentThemeTitle.collectAsState()
        val showThemeDialog by viewModel.showThemeDialog.collectAsState()
        val themeOptions = remember { ThemeSetting.entries.toTypedArray() }
        val dialogSelectedThemeIndex by viewModel.dialogPreviewThemeIndex.collectAsState()
        val showClearDataDialog by viewModel.showClearDataDialog.collectAsState()
        val showResetSettingsDialog by viewModel.showResetSettingsDialog.collectAsState()
        val showCoverSelectionDialog by viewModel.showCoverSelectionDialog.collectAsState()
        val coverThemeEnabled by viewModel.enableCoverTheme.collectAsState()

        val showVersionDialog by viewModel.showVersionDialog.collectAsState()
        val showBackupDialog by viewModel.showBackupDialog.collectAsState()
        val showSignOutDialog by viewModel.showSignOutDialog.collectAsState()
        val currentLanguage by viewModel.currentLanguage.collectAsState()

        val showCalendarSelectionDialog by viewModel.showCalendarSelectionDialog.collectAsState()
        val availableCalendars by viewModel.availableCalendars.collectAsState()
        val visibleCalendars by viewModel.visibleCalendars.collectAsState()
        val showNotificationManagerDialog by viewModel.showNotificationManagerDialog.collectAsState()
        val visibleNotificationApps by viewModel.visibleNotificationApps.collectAsState()
        val showHiddenAppsDialog by viewModel.showHiddenAppsDialog.collectAsState()
        val hiddenApps by viewModel.hiddenApps.collectAsState()
        val configShortcutType by viewModel.configShortcutType.collectAsState()

        val showPermissionsDialog by viewModel.showPermissionsDialog.collectAsState()
        val permissionsList by viewModel.permissionsList.collectAsState()

        val globalIconPack by viewModel.globalIconPack.collectAsState()
        val showGlobalIconPackDialog by viewModel.showGlobalIconPackDialog.collectAsState()


        val showFabConfigMode by viewModel.showFabConfigMode.collectAsState()
        val fabSingleTapAction by viewModel.fabSingleTapAction.collectAsState()
        val fabDoubleTapAction by viewModel.fabDoubleTapAction.collectAsState()
        val fabLongPressAction by viewModel.fabLongPressAction.collectAsState()
        val fabSingleTapValue by viewModel.fabSingleTapValue.collectAsState()
        val fabDoubleTapValue by viewModel.fabDoubleTapValue.collectAsState()
        val fabLongPressValue by viewModel.fabLongPressValue.collectAsState()
        val fabSwipeUpAction by viewModel.fabSwipeUpAction.collectAsState()
        val fabSwipeUpValue by viewModel.fabSwipeUpValue.collectAsState()

        val apps by viewModel.apps.collectAsState()
        val iconShape by viewModel.drawerIconShape.collectAsState()
        val showShadow by viewModel.drawerIconShadow.collectAsState()

        val timeShortcut by viewModel.timeShortcut.collectAsState()
        val dateShortcut by viewModel.dateShortcut.collectAsState()
        val weatherShortcut by viewModel.weatherShortcut.collectAsState()

        val installedShortcuts by viewModel.installedShortcuts.collectAsState()

        val shortcutLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data ?: return@rememberLauncherForActivityResult
                @Suppress("DEPRECATION")
                val shortcutIntentKey = Intent.EXTRA_SHORTCUT_INTENT
                @Suppress("DEPRECATION")
                val shortcutNameKey = Intent.EXTRA_SHORTCUT_NAME
                val intent = IntentCompat.getParcelableExtra(
                    data, shortcutIntentKey, Intent::class.java
                )
                val name = data.getStringExtra(shortcutNameKey)

                if (intent != null && name != null) {
                    val value = "$name|${intent.toUri(0)}"
                    viewModel.setFabAction(showFabConfigMode, FabAction.OPEN_SHORTCUT, value)
                }
            }
        }

        val overcastPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            viewModel.refreshPermissions()
            viewModel.refreshOvercastState()
        }

        val packageManager = context.packageManager
        val packageName = context.packageName
        val packageInfo = remember {
            try {
                packageManager.getPackageInfo(packageName, 0)
            } catch (_: Exception) {
                null
            }
        }
        val appVersion = packageInfo?.versionName ?: "N/A"
        val xenonUIVersion = BuildConfig.XENON_UI_VERSION
        val xenonCommonsVersion = BuildConfig.XENON_COMMONS_VERSION

        val containerSize = LocalWindowInfo.current.containerSize
        val applyCoverTheme = remember(containerSize, coverThemeEnabled) {
            viewModel.applyCoverTheme(containerSize)
        }

        val density = LocalDensity.current
        val appHeight = with(density) { containerSize.height.toDp() }

        val isAppBarExpandable = com.xenon.mylibrary.theme.rememberIsAppBarExpandable(
            windowHeightDp = appHeight,
        )

        val hazeState = rememberHazeState()

        val mainFont = LocalMainFontFamily.current
        val subFont = LocalSubFontFamily.current

        val contentHorizontalPadding = coverValue(LargestPadding, NoSpacing)
        val contentTopPadding = coverValue(LargestPadding, MediumPadding)
        val contentBottomPadding = coverValue(LargestPadding, MediumPadding)

        val contentSlot: @Composable (PaddingValues) -> Unit = { contentPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = contentHorizontalPadding,
                        end = contentHorizontalPadding,
                        top = contentTopPadding,
                        bottom = max(
                            contentPadding.calculateBottomPadding(),
                            contentBottomPadding
                        )
                    )
            ) {
                SettingsItems(
                    onConfigShortcut = { viewModel.setConfigShortcut(it) },
                    mainContextFont = mainFont,
                    subContextFont = subFont,
                    viewModel = viewModel,
                    currentThemeTitle = currentThemeTitle,
                    applyCoverTheme = applyCoverTheme,
                    coverThemeEnabled = coverThemeEnabled,
                    currentLanguage = currentLanguage,
                    appVersion = appVersion,
                    onNavigateToDeveloperOptions = onNavigateToDeveloperOptions,
                    state = state,
                    onSignInClick = onSignInClick,
                    onSignOutClick = onSignOutClick,
                    googleAuthUiClient = googleAuthUiClient
                )
            }
        }

        ActivityScreen(
            titleText = stringResource(id = R.string.settings),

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
            content = contentSlot
        )

        val isAnyDialogOpen = showGlobalIconPackDialog || showThemeDialog || showCoverSelectionDialog ||
                showClearDataDialog || showResetSettingsDialog || showVersionDialog || showSignOutDialog ||
                showBackupDialog || showCalendarSelectionDialog || showNotificationManagerDialog ||
                showHiddenAppsDialog || showPermissionsDialog ||
                configShortcutType != null || showFabConfigMode != FabConfigMode.NONE

        var dialogHazeTarget by remember { mutableFloatStateOf(0f) }
        LaunchedEffect(isAnyDialogOpen) { dialogHazeTarget = if (isAnyDialogOpen) 1f else 0f }
        val dialogHazeProgress by animateFloatAsState(
            targetValue = dialogHazeTarget,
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

        if (showGlobalIconPackDialog) {
            GlobalIconPackPicker(
                iconPacks = remember { viewModel.getInstalledIconPacks() },
                selectedPackage = globalIconPack,
                onPackSelect = { viewModel.setGlobalIconPack(it) },
                onDismiss = { viewModel.setShowGlobalIconPackDialog(false) }
            )
        }
        if (showThemeDialog) {
            DialogThemeSelection(
                themeOptions = themeOptions,
                currentThemeIndex = dialogSelectedThemeIndex,
                onThemeSelected = { index -> viewModel.onThemeOptionSelectedInDialog(index) },
                onDismiss = { viewModel.dismissThemeDialog() },
                onConfirm = { viewModel.applySelectedTheme() },
                dialogTitle = stringResource(id = R.string.theme),
                confirmText = stringResource(id = R.string.ok),
                mainContextFont = mainFont,
                subContextFont = subFont
            )
        }
        if (showCoverSelectionDialog) {
            DialogCoverDisplaySelection(
                onConfirm = {
                    viewModel.saveCoverDisplayMetrics(
                        containerSize
                    )
                },
                onDismiss = { viewModel.dismissCoverThemeDialog() },
                dialogTitle = stringResource(id = R.string.cover_screen_mode),
                confirmText = stringResource(id = R.string.yes),
                action2Text = stringResource(id = R.string.no),
                descriptionText = stringResource(id = R.string.cover_screen_mode_description),
                mainContextFont = mainFont,
                subContextFont = subFont
            )
        }
        if (showClearDataDialog) {
            DialogClearDataConfirmation(
                onConfirm = { viewModel.confirmClearData() },
                onDismiss = { viewModel.dismissClearDataDialog() },
                dialogTitle = stringResource(id = R.string.clear_data),
                confirmText = stringResource(id = R.string.confirm),
                descriptionText = stringResource(id = R.string.clear_data_description),
                mainContextFont = mainFont,
                subContextFont = subFont
            )
        }
        if (showResetSettingsDialog) {
            DialogResetSettingsConfirmation(
                onConfirm = { viewModel.confirmResetSettings() },
                onDismiss = { viewModel.dismissResetSettingsDialog() },
                dialogTitle = stringResource(id = R.string.reset_settings),
                confirmText = stringResource(id = R.string.confirm),
                descriptionText = stringResource(id = R.string.reset_all_settings_description),
                mainContextFont = mainFont,
                subContextFont = subFont
            )
        }
        if (showVersionDialog) {
            DialogVersionNumber(
                onDismiss = { viewModel.dismissVersionDialog() },
                dialogTitle = stringResource(id = R.string.version),
                confirmText = stringResource(id = R.string.more_infos),
                appString = stringResource(id = R.string.app_version),
                appVersion = appVersion,
                xenonUiString = stringResource(id = R.string.xenon_ui_version),
                xenonUIVersion = xenonUIVersion,
                xenonCommonsString = stringResource(id = R.string.xenon_commons_version),
                xenonCommonsVersion = xenonCommonsVersion,
                mainContextFont = mainFont,
                subContextFont = subFont
            )
        }
        if (showSignOutDialog) {
            DialogSignOut(
                onConfirm = onConfirmSignOut,
                onDismiss = { viewModel.dismissSignOutDialog() },
                dialogTitle = stringResource(id = R.string.sign_out),
                confirmText = stringResource(id = R.string.confirm),
                descriptionText = stringResource(id = R.string.sign_out_description),
                mainContextFont = mainFont,
                subContextFont = subFont
            )
        }

        if (showBackupDialog) {
            BackupRestoreDialog(
                viewModel = viewModel,
                onDismiss = { viewModel.setShowBackupDialog(false) }
            )
        }

        if (showCalendarSelectionDialog) {
            CalendarSelectionDialog(
                availableCalendars = availableCalendars,
                selectedCalendars = visibleCalendars,
                onDismiss = { viewModel.setShowCalendarSelectionDialog(false) },
                onSave = { viewModel.setVisibleCalendars(it) }
            )
        }

        if (showNotificationManagerDialog) {
            NotificationManagerDialog(
                allApps = apps,
                visibleApps = visibleNotificationApps,
                onDismiss = { viewModel.setShowNotificationManagerDialog(false) },
                onSave = { viewModel.setVisibleNotificationApps(it) },
                iconShape = iconShape,
                showShadow = showShadow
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

        if (showPermissionsDialog) {
            PermissionsDialog(
                permissions = permissionsList,
                onDismiss = { viewModel.setShowPermissionsDialog(false) },
                onOpenPermission = { permission ->
                    if (permission == com.xenonware.launcher.weather.source.OvercastContract.PERMISSION) {
                        overcastPermissionLauncher.launch(permission)
                    } else {
                        viewModel.openPermissionSettings(context, permission)
                    }
                }
            )
        }

        configShortcutType?.let { type ->
            val initialValue = when (type) {
                LauncherViewModel.ShortcutType.TIME -> timeShortcut
                LauncherViewModel.ShortcutType.DATE -> dateShortcut
                LauncherViewModel.ShortcutType.WEATHER -> weatherShortcut
            }
            ShortcutConfigDialog(
                type = type,
                apps = apps,
                initialValue = initialValue,
                iconShape = iconShape,
                showShadow = showShadow,
                onDismiss = { viewModel.setConfigShortcut(null) },
                onSave = { viewModel.saveShortcut(type, it) }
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
                onPickShortcut = { item ->
                    val intent = Intent(Intent.ACTION_CREATE_SHORTCUT).apply {
                        component = ComponentName(
                            item.shortcutInfo!!.activityInfo.packageName,
                            item.shortcutInfo.activityInfo.name
                        )
                    }
                    shortcutLauncher.launch(intent)
                }
            )
        }
    }
}
