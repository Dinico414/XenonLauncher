package com.xenonware.launcher

import android.annotation.SuppressLint
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.app.WallpaperManager.getInstance
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.VibratorManager
import android.util.Log
import android.view.WindowManager.LayoutParams
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.core.view.WindowCompat.setDecorFitsSystemWindows
import com.xenon.mylibrary.res.AnimatedGradientBackground
import com.xenon.mylibrary.res.XenonSnackbar
import com.xenon.mylibrary.values.NoSpacing
import com.xenonware.launcher.R.string
import com.xenonware.launcher.data.SharedPreferenceManager
import com.xenonware.launcher.model.AppInfo
import com.xenonware.launcher.model.FabAction
import com.xenonware.launcher.notification.LauncherNotification
import com.xenonware.launcher.pages.HomePage
import com.xenonware.launcher.pages.PageRegistry
import com.xenonware.launcher.pages.cardIndex
import com.xenonware.launcher.pages.cardProgress
import com.xenonware.launcher.pages.pageMotion
import com.xenonware.launcher.pages.rememberVirtualPagePosition
import com.xenonware.launcher.pages.wallpaperBlurFraction
import com.xenonware.launcher.ui.layouts.main.AppDrawer
import com.xenonware.launcher.ui.layouts.main.AppDrawerGridSizeDialog
import com.xenonware.launcher.ui.layouts.main.DrawerKeyDispatcher
import com.xenonware.launcher.ui.layouts.main.HardwareInputState
import com.xenonware.launcher.ui.layouts.main.HomeKeyAction
import com.xenonware.launcher.ui.layouts.main.homeKeyToAction
import com.xenonware.launcher.ui.pages.MediaPage
import com.xenonware.launcher.ui.pages.NotificationPage
import com.xenonware.launcher.ui.pages.WidgetPage
import com.xenonware.launcher.ui.res.AppEditDialog
import com.xenonware.launcher.ui.res.CalendarSelectionDialog
import com.xenonware.launcher.ui.res.NotificationManagerDialog
import com.xenonware.launcher.ui.res.ShortcutConfigDialog
import com.xenonware.launcher.ui.res.dock.DockPill
import com.xenonware.launcher.ui.res.dock.openNotifications
import com.xenonware.launcher.ui.theme.ScreenEnvironment
import com.xenonware.launcher.util.AppDrawerGridSize
import com.xenonware.launcher.util.ColorUtils
import com.xenonware.launcher.util.DragHandler
import com.xenonware.launcher.util.FontAxes
import com.xenonware.launcher.util.FontType
import com.xenonware.launcher.util.LocalDragDropState
import com.xenonware.launcher.util.MeasuredBrightness
import com.xenonware.launcher.util.PerfLog
import com.xenonware.launcher.util.WallpaperBlurLayer
import com.xenonware.launcher.util.WidgetConfig
import com.xenonware.launcher.util.WidgetHostHolder
import com.xenonware.launcher.util.WindowBlurBehind
import com.xenonware.launcher.util.blur.rememberBlurBackdrop
import com.xenonware.launcher.util.createCustomFontFamily
import com.xenonware.launcher.util.glassContainerColor
import com.xenonware.launcher.util.mainFontFamily
import com.xenonware.launcher.util.rememberBlurAvailable
import com.xenonware.launcher.util.rememberBlurredWallpaper
import com.xenonware.launcher.util.rememberDevicePosture
import com.xenonware.launcher.util.rememberResolvedForeground
import com.xenonware.launcher.util.rememberWidgetHost
import com.xenonware.launcher.util.subFontFamily
import com.xenonware.launcher.viewmodel.CalendarEvent
import com.xenonware.launcher.viewmodel.CalendarInfo
import com.xenonware.launcher.viewmodel.LauncherViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

private class FrameStats {
    var frames = 0
        private set
    var dropped = 0
        private set
    var worstMs = 0L
        private set

    private var lastNanos = 0L

    fun begin() {
        frames = 0
        dropped = 0
        worstMs = 0L
        lastNanos = 0L
    }

    fun sample(nowNanos: Long) {
        val previous = lastNanos
        lastNanos = nowNanos
        if (previous == 0L) return
        val ms = (nowNanos - previous) / 1_000_000
        frames++
        if (ms > worstMs) worstMs = ms
        if (ms > BUDGET_MS) dropped++
    }

    fun idle() {
        lastNanos = 0L
    }

    private companion object {
        const val BUDGET_MS = 20L
    }
}

private const val MAX_ANIMATED_PAGE_JUMP = 3

private const val BlurRadius = 30f

private val SnackbarGap = 16.dp


class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()
    private lateinit var sharedPreferenceManager: SharedPreferenceManager

    private val drawerKeyDispatcher = DrawerKeyDispatcher()
    private var homeKeyHandler: ((android.view.KeyEvent) -> Boolean)? = null

    private var currentPagerPage: Int = LauncherViewModel.HOME_PAGE_INDEX

    private var searchActiveInDrawer: Boolean = false

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (event.action == android.view.KeyEvent.ACTION_DOWN) {
            Log.d(
                "XenonKeys",
                "action=${event.action} keyCode=${event.keyCode} " +
                        "scanCode=${event.scanCode} deviceId=${event.deviceId} " +
                        "repeat=${event.repeatCount} source=0x${event.source.toString(16)}",
            )
        }

        if (event.action == android.view.KeyEvent.ACTION_DOWN) {
            HardwareInputState.onHardwareInput()

            if (drawerKeyDispatcher.isActive) {
                val composeEvent = androidx.compose.ui.input.key.KeyEvent(event)
                if (drawerKeyDispatcher.dispatch(composeEvent)) return true
            }
            if (homeKeyHandler?.invoke(event) == true) return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        if (ev.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
            HardwareInputState.onTouchInput()
        }
        return super.dispatchTouchEvent(ev)
    }

    private var themePreferenceState by mutableIntStateOf(0)
    private var blackedOutModeState by mutableStateOf(false)
    private var coverThemeEnabledState by mutableStateOf(false)
    private var coverDisplaySizeState by mutableStateOf(IntSize.Zero)

    companion object {
        private var bootWelcomeAlreadyShown = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val isFreshBoot = SystemClock.elapsedRealtime() < 60_000 && !bootWelcomeAlreadyShown
        if (isFreshBoot) {
            bootWelcomeAlreadyShown = true
            viewModel.setBooting(true)
            window.setFlags(LayoutParams.FLAG_NOT_TOUCHABLE, LayoutParams.FLAG_NOT_TOUCHABLE)
            window.setFlags(LayoutParams.FLAG_LAYOUT_NO_LIMITS, LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        }
        PerfLog.init(this)

        super.onCreate(savedInstanceState)
        setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()

        window.addFlags(LayoutParams.FLAG_SHOW_WALLPAPER)

        sharedPreferenceManager = SharedPreferenceManager(applicationContext)

        if (!isFreshBoot && sharedPreferenceManager.isFirstLaunch) {
            startActivity(Intent(this, PermissionActivity::class.java))
            finish()
            return
        }

        themePreferenceState = sharedPreferenceManager.theme
        blackedOutModeState = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState = sharedPreferenceManager.coverThemeEnabled
        coverDisplaySizeState = sharedPreferenceManager.coverDisplaySize

        setContent {
            val vmThemePref by viewModel.theme.collectAsState()
            val vmBlackedOut by viewModel.blackedOutModeEnabled.collectAsState()
            val vmCoverThemeEnabled by viewModel.coverThemeEnabled.collectAsState()
            LaunchedEffect(vmThemePref) { themePreferenceState = vmThemePref }
            LaunchedEffect(vmBlackedOut) { blackedOutModeState = vmBlackedOut }
            LaunchedEffect(vmCoverThemeEnabled) { coverThemeEnabledState = vmCoverThemeEnabled }

            val themePref = themePreferenceState
            val blackedOut = blackedOutModeState
            val coverThemeEnabled = coverThemeEnabledState
            val coverDisplaySize = coverDisplaySizeState
            val currentContainerSize = LocalWindowInfo.current.containerSize
            val applyCoverTheme = remember(currentContainerSize, coverThemeEnabled, coverDisplaySize) {
                viewModel.isCoverThemeApplied(currentContainerSize)
            }

            val isAppDrawerVisible by viewModel.isAppDrawerVisible.collectAsState()
            val isBooting by viewModel.isBooting.collectAsState()
            val infiniteScroll by viewModel.infiniteScroll.collectAsState()
            val sharedWidgetHost = rememberWidgetHost()
            val pageRegistry: PageRegistry = viewModel.pageRegistry.collectAsState().value
            val pages = pageRegistry.pages
            val screenCount = pages.size
            val homePageIndex = pageRegistry.homeIndex
            val loopPageCount =
                if (screenCount <= 0) 1 else (Int.MAX_VALUE / 2 / screenCount) * screenCount

            val initialPage = if (infiniteScroll) {
                (loopPageCount / 2 / screenCount) * screenCount + homePageIndex
            } else {
                homePageIndex
            }
            var pageBeforeLoop by remember { mutableIntStateOf(homePageIndex) }
            val pagerState = rememberPagerState(initialPage = initialPage) {
                if (infiniteScroll) loopPageCount else screenCount
            }

            val scope = rememberCoroutineScope()
            fun realPage(physical: Int): Int? =
                if (pagerState.pageCount <= 0) null
                else physical.mod(screenCount)
            fun navigateTo(targetPage: Int) {
                scope.launch {
                    val current = pagerState.currentPage
                    if (targetPage == current) return@launch
                    if (kotlin.math.abs(targetPage - current) > MAX_ANIMATED_PAGE_JUMP) {
                        val direction = if (targetPage > current) 1 else -1
                        pagerState.scrollToPage(targetPage - direction)
                    }
                    pagerState.animateScrollToPage(targetPage)
                }
            }

            LaunchedEffect(pagerState.currentPage) {
                currentPagerPage = realPage(pagerState.currentPage) ?: homePageIndex
            }

            LaunchedEffect(pagerState.settledPage, screenCount) {
                if (screenCount <= 0) return@LaunchedEffect
                val settled = pages[pagerState.settledPage.mod(screenCount)]
                viewModel.setMediaPageVisible(settled == HomePage.Media)
            }

            LaunchedEffect(pagerState.settledPage, infiniteScroll) {
                if (infiniteScroll) pageBeforeLoop = pagerState.settledPage.mod(screenCount)
            }

            LaunchedEffect(infiniteScroll) {
                if (!infiniteScroll) {
                    pagerState.scrollToPage(pageBeforeLoop)
                }
            }

            LaunchedEffect(homePageIndex, screenCount) {
                if (screenCount <= 0) return@LaunchedEffect
                val current = pagerState.currentPage
                val target = if (infiniteScroll) {
                    current - current.mod(screenCount) + homePageIndex
                } else {
                    homePageIndex
                }
                if (target != current) {
                    if (kotlin.math.abs(target - current) > MAX_ANIMATED_PAGE_JUMP) {
                        val direction = if (target > current) 1 else -1
                        pagerState.scrollToPage(target - direction)
                    }
                    pagerState.animateScrollToPage(target)
                }
            }

            val frameStats = remember { FrameStats() }
            LaunchedEffect(pagerState) {
                while (true) {
                    withFrameNanos { now ->
                        if (pagerState.isScrollInProgress) frameStats.sample(now) else frameStats.idle()
                    }
                }
            }

            LaunchedEffect(pagerState, infiniteScroll) {
                var fromPage = pagerState.settledPage
                var startMs = 0L
                snapshotFlow { pagerState.isScrollInProgress }.collect { scrolling ->
                    if (scrolling) {
                        fromPage = pagerState.settledPage
                        startMs = SystemClock.elapsedRealtime()
                        frameStats.begin()
                    } else if (startMs != 0L) {
                        val toPage = pagerState.settledPage
                        PerfLog.swing(
                            fromReal = fromPage.mod(screenCount),
                            toReal = toPage.mod(screenCount),
                            durationMs = SystemClock.elapsedRealtime() - startMs,
                            frames = frameStats.frames,
                            droppedFrames = frameStats.dropped,
                            worstFrameMs = frameStats.worstMs
                        )
                        PerfLog.pageSettled(toPage.mod(screenCount))
                        startMs = 0L
                    }
                }
            }

            LaunchedEffect(viewModel) {
                viewModel.navigationEvents.collect { page ->
                    val target = if (infiniteScroll) {
                        val current = pagerState.currentPage
                        current - current.mod(screenCount) + page
                    } else {
                        page
                    }
                    navigateTo(target)
                }
            }
            DisposableEffect(pagerState, isAppDrawerVisible) {
                homeKeyHandler = handler@{ nativeEvent ->
                    val action = homeKeyToAction(nativeEvent)

                    if (action == HomeKeyAction.ToggleDrawer) {
                        if (isAppDrawerVisible && searchActiveInDrawer) return@handler false
                        viewModel.setAppDrawerVisible(!isAppDrawerVisible)
                        return@handler true
                    }

                    if (isAppDrawerVisible) return@handler false

                    when (action) {
                        HomeKeyAction.PageLeft -> {
                            val target = if (infiniteScroll) pagerState.currentPage - 1
                            else (pagerState.currentPage - 1).coerceAtLeast(0)
                            navigateTo(target)
                        }
                        HomeKeyAction.PageRight -> {
                            val target = if (infiniteScroll) pagerState.currentPage + 1
                            else (pagerState.currentPage + 1).coerceAtMost(pagerState.pageCount - 1)
                            navigateTo(target)
                        }
                        HomeKeyAction.OpenDrawer -> viewModel.setAppDrawerVisible(true)
                        HomeKeyAction.OpenNotifications -> openNotifications(this@MainActivity)
                        HomeKeyAction.Home -> {
                            val target = if (infiniteScroll) {
                                val current = pagerState.currentPage
                                current - current.mod(screenCount) + homePageIndex
                            } else {
                                homePageIndex
                            }
                            navigateTo(target)
                        }
                        null -> return@handler false
                    }
                    return@handler true
                }
                onDispose { homeKeyHandler = null }
            }

            val wallpaperBrightness = rememberWallpaperBrightness()
            val statusBarWallpaperDark = wallpaperBrightness.statusBar
            val wallpaperDarkIcons = wallpaperBrightness.content

            val relativePage: () -> Float = rememberVirtualPagePosition(
                currentPage = { pagerState.currentPage },
                offsetFraction = { pagerState.currentPageOffsetFraction },
                pageCount = pages.size,
                endless = infiniteScroll,
            )

            val appIsDarkTheme = when {
                applyCoverTheme -> true
                else -> when (themePref) {
                    0 -> false
                    1 -> true
                    else -> isSystemInDarkTheme()
                }
            }
            val posture = rememberDevicePosture()
            val resolvedForeground = rememberResolvedForeground(
                preferences = sharedPreferenceManager,
                posture = posture,
                measured = MeasuredBrightness(
                    statusBarIsLight = statusBarWallpaperDark,
                    eventIsLight = statusBarWallpaperDark,
                    contentIsLight = wallpaperDarkIcons,
                ),
            )

            val statusBarDarkIcons by remember(resolvedForeground) {
                derivedStateOf {
                    val nearMediaPage = !isAppDrawerVisible && relativePage() < 0.5f
                    !nearMediaPage && resolvedForeground.darkStatusBarIcons
                }
            }

            val fontType by viewModel.fontType.collectAsState()
            val mainFontType by viewModel.mainFontType.collectAsState()
            val robotoSettings by viewModel.robotoFlexSettings.collectAsState()
            val googleSansSettings by viewModel.googleSansFlexSettings.collectAsState()

            val customSecondaryFontFamily = remember(fontType, robotoSettings, googleSansSettings) {
                createCustomFontFamily(
                    fontType = FontType.fromId(fontType),
                    robotoSettings = FontAxes.parseSettings(
                        robotoSettings,
                        FontAxes.ROBOTO_FLEX_AXES
                    ),
                    googleSansSettings = FontAxes.parseSettings(
                        googleSansSettings,
                        FontAxes.GOOGLE_SANS_AXES
                    )
                )
            }

            val customMainFontFamily = remember(mainFontType, robotoSettings, googleSansSettings) {
                createCustomFontFamily(
                    fontType = FontType.fromId(mainFontType),
                    robotoSettings = FontAxes.parseSettings(
                        robotoSettings,
                        FontAxes.ROBOTO_FLEX_AXES
                    ),
                    googleSansSettings = FontAxes.parseSettings(
                        googleSansSettings,
                        FontAxes.GOOGLE_SANS_AXES
                    )
                )
            }

            ScreenEnvironment(
                themePreference = themePref,
                coverTheme = applyCoverTheme,
                blackedOutModeEnabled = blackedOut,
                statusBarDarkIconsOverride = statusBarDarkIcons,
                fontFamily = customSecondaryFontFamily,
                mainFont = customMainFontFamily
            ) { _, _ ->
                if (isBooting) {
                    BackHandler(enabled = true) {}
                }

                val configuration = LocalConfiguration.current
                LaunchedEffect(configuration.orientation) {
                    viewModel.setIsLandscape(configuration.orientation == Configuration.ORIENTATION_LANDSCAPE)
                }

                LaunchedEffect(Unit) {
                    viewModel.loadCalendarEvents()
                }

                val apps by viewModel.apps.collectAsState()
                val pinnedApps by viewModel.pinnedApps.collectAsState()
                val recentlyOpened by viewModel.recentlyOpened.collectAsState()
                val suggestedApps by viewModel.suggestedApps.collectAsState()
                val isGridLayout by viewModel.isGridLayout.collectAsState()
                val appDrawerGridSize by viewModel.appDrawerGridSize.collectAsState()
                val appIconSizeScale by viewModel.appIconSizeScale.collectAsState()
                val appLabelsEnabled by viewModel.appLabelsEnabled.collectAsState()
                val currentTime by viewModel.currentTime.collectAsState()
                val weatherState by viewModel.weatherState.collectAsState()
                val notificationCount by viewModel.notificationCount.collectAsState()
                val notifications by viewModel.notifications.collectAsState()
                val badgeType by viewModel.notificationBadgeType.collectAsState()
                val batteryLevel by viewModel.batteryLevel.collectAsState()
                val isCharging by viewModel.isCharging.collectAsState()
                val calendarEvents by viewModel.calendarEvents.collectAsState()
                val dockSafeDrawIme by viewModel.dockSafeDrawIme.collectAsState()
                val dockSafeDrawImePortraitOnly by viewModel.dockSafeDrawImePortraitOnly.collectAsState()
                val dockSafeDrawImeHardwareKeyboardOnly by viewModel.dockSafeDrawImeHardwareKeyboardOnly.collectAsState()
                val configShortcutType by viewModel.configShortcutType.collectAsState()
                val blurSetting by viewModel.blurEnabled.collectAsState()
                val glassOpacity by viewModel.glassOpacity.collectAsState()
                val showClockAtAGlance by viewModel.showClockAtAGlance.collectAsState()
                val hideAtAGlance by viewModel.hideAtAGlance.collectAsState()
                val pinEventList by viewModel.pinEventList.collectAsState()
                val dockSizeScale by viewModel.dockSizeScale.collectAsState()
                val dockMaxWidth by viewModel.dockMaxWidth.collectAsState()
                val hideDockScrolling by viewModel.hideDockScrolling.collectAsState()
                val hideDockScrollingOnlySmall by viewModel.hideDockScrollingOnlySmall.collectAsState()
                val dockSwipePages by viewModel.dockSwipePages.collectAsState()
                val hideDockWidgets by viewModel.hideDockWidgets.collectAsState()
                val hideDockWidgetsLandscapeOnly by viewModel.hideDockWidgetsLandscapeOnly.collectAsState()
                val hideDockMedia by viewModel.hideDockMedia.collectAsState()
                val hideDockMediaLandscapeOnly by viewModel.hideDockMediaLandscapeOnly.collectAsState()
                val hideDockInAppDrawer by viewModel.hideDockInAppDrawer.collectAsState()
                val hideActionButton by viewModel.hideActionButton.collectAsState()
                val moveWebSearch by viewModel.moveWebSearch.collectAsState()
                val notificationIndicatorType by viewModel.notificationIndicatorType.collectAsState()
                val notificationMessageType by viewModel.notificationMessageType.collectAsState()

                val showCalendarSelectionDialog by viewModel.showCalendarSelectionDialog.collectAsState()
                val availableCalendars by viewModel.availableCalendars.collectAsState()
                val visibleCalendars by viewModel.visibleCalendars.collectAsState()
                val showNotificationManagerDialog by viewModel.showNotificationManagerDialog.collectAsState()
                val visibleNotificationApps by viewModel.visibleNotificationApps.collectAsState()

                val fabSingleTapAction by viewModel.fabSingleTapAction.collectAsState()
                val fabDoubleTapAction by viewModel.fabDoubleTapAction.collectAsState()
                val fabLongPressAction by viewModel.fabLongPressAction.collectAsState()
                val fabSingleTapValue by viewModel.fabSingleTapValue.collectAsState()
                val fabDoubleTapValue by viewModel.fabDoubleTapValue.collectAsState()
                val fabLongPressValue by viewModel.fabLongPressValue.collectAsState()
                val fabSwipeUpAction by viewModel.fabSwipeUpAction.collectAsState()
                val fabSwipeUpValue by viewModel.fabSwipeUpValue.collectAsState()

                LauncherScreen(
                    viewModel = viewModel,
                    keyDispatcher = drawerKeyDispatcher,
                    apps = apps,
                    pinnedApps = pinnedApps,
                    recentlyOpened = recentlyOpened,
                    suggestedApps = suggestedApps,
                    isGridLayout = isGridLayout,
                    appDrawerGridSize = appDrawerGridSize,
                    appIconSizeScale = appIconSizeScale,
                    currentTime = currentTime.format(viewModel.timeFormatter),
                    currentDate = currentTime.format(viewModel.dateFormatter),
                    weatherTemp = weatherState.temperature,
                    weatherCondition = weatherState.condition,
                    weatherIconUri = weatherState.iconUri,
                    weatherIconTintable = weatherState.iconTintable,
                    notificationCount = notificationCount,
                    notifications = notifications,
                    badgeType = badgeType,
                    batteryLevel = batteryLevel,
                    isCharging = isCharging,
                    calendarEvents = calendarEvents,
                    availableCalendars = availableCalendars,
                    visibleCalendars = visibleCalendars,
                    showCalendarSelectionDialog = showCalendarSelectionDialog,
                    showNotificationManagerDialog = showNotificationManagerDialog,
                    visibleNotificationApps = visibleNotificationApps,
                    dockSafeDrawIme = dockSafeDrawIme,
                    dockSafeDrawImePortraitOnly = dockSafeDrawImePortraitOnly,
                    dockSafeDrawImeHardwareKeyboardOnly = dockSafeDrawImeHardwareKeyboardOnly,
                    configShortcutType = configShortcutType,
                    blurSetting = blurSetting,
                    glassOpacity = glassOpacity,
                    showClockAtAGlance = showClockAtAGlance,
                    hideAtAGlance = hideAtAGlance,
                    pinEventList = pinEventList,
                    onTogglePinEventList = { viewModel.setPinEventList(!pinEventList) },
                    infiniteScroll = infiniteScroll,
                    widgetHost = sharedWidgetHost,
                    dockSizeScale = dockSizeScale,
                    dockMaxWidth = dockMaxWidth,
                    hideDockScrolling = hideDockScrolling,
                    hideDockScrollingOnlySmall = hideDockScrollingOnlySmall,
                    dockSwipePages = dockSwipePages,
                    hideDockWidgets = hideDockWidgets,
                    hideDockWidgetsLandscapeOnly = hideDockWidgetsLandscapeOnly,
                    hideDockMedia = hideDockMedia,
                    hideDockMediaLandscapeOnly = hideDockMediaLandscapeOnly,
                    hideDockInAppDrawer = hideDockInAppDrawer,
                    hideActionButton = hideActionButton,
                    moveWebSearch = moveWebSearch,
                    notificationIndicatorType = notificationIndicatorType,
                    notificationMessageType = notificationMessageType,
                    appLabelsEnabled = appLabelsEnabled,
                    isDarkTheme = appIsDarkTheme,
                    wallpaperDarkIcons = resolvedForeground.darkContentForeground,
                    eventDarkForeground = resolvedForeground.darkEventForeground,
                    isAppDrawerVisible = isAppDrawerVisible,
                    onAppDrawerVisibilityChange = { viewModel.setAppDrawerVisible(it) },
                    onSearchActiveChange = { searchActiveInDrawer = it },
                    pages = pages,
                    homePageIndex = homePageIndex,
                    pagerState = pagerState,
                    onAppClick = { viewModel.launchApp(it) },
                    onOpenSettings = {
                        startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
                    },
                    fabSingleTapAction = fabSingleTapAction,
                    onFabSingleTap = {
                        if (fabSingleTapAction == FabAction.TRIGGER_ASSISTANT) {
                            showAssist(Bundle())
                        } else {
                            viewModel.executeFabAction(fabSingleTapAction, fabSingleTapValue)
                        }
                    },
                    onFabDoubleTap = {
                        if (fabDoubleTapAction == FabAction.TRIGGER_ASSISTANT) {
                            showAssist(Bundle())
                        } else {
                            viewModel.executeFabAction(fabDoubleTapAction, fabDoubleTapValue)
                        }
                    },
                    onFabLongPress = {
                        if (fabLongPressAction != FabAction.NONE) {
                            val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
                            val vibrator = vibratorManager.defaultVibrator
                            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                        }
                        if (fabLongPressAction == FabAction.TRIGGER_ASSISTANT) {
                            showAssist(Bundle())
                        } else {
                            viewModel.executeFabAction(fabLongPressAction, fabLongPressValue)
                        }
                    },
                    onFabSwipeUp = {
                        viewModel.executeFabAction(fabSwipeUpAction, fabSwipeUpValue)
                    },
                    showBootWelcome = isBooting,
                    onBootWelcomeFinished = {
                        viewModel.setBooting(false)
                        window.clearFlags(LayoutParams.FLAG_NOT_TOUCHABLE)
                        if (sharedPreferenceManager.isFirstLaunch) {
                            startActivity(Intent(this@MainActivity, PermissionActivity::class.java))
                            finish()
                        }
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.setForeground(true)
    }

    override fun onStop() {
        super.onStop()
        viewModel.setForeground(false)
    }


    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == WidgetConfig.REQUEST_CONFIGURE ||
            requestCode == WidgetConfig.REQUEST_RECONFIGURE
        ) {
            WidgetConfig.deliver(requestCode, resultCode)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPageRegistry()
        viewModel.loadAvailableCalendars()
        viewModel.loadCalendarEvents()
        viewModel.refreshSuggestions()
        viewModel.refreshWeatherIfKeyChanged()

        themePreferenceState = sharedPreferenceManager.theme
        blackedOutModeState = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState = sharedPreferenceManager.coverThemeEnabled
        coverDisplaySizeState = sharedPreferenceManager.coverDisplaySize
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val isHomeIntent = intent.hasCategory(Intent.CATEGORY_HOME) ||
                (intent.action == Intent.ACTION_MAIN && intent.categories == null)

        if (isHomeIntent) {
            viewModel.onHomePressed(currentPagerPage)
        }
        viewModel.loadCalendarEvents()
    }
}

data class WallpaperBrightness(
    val statusBar: Boolean,
    val content: Boolean,
    val sidePanel: Boolean = content,
)

@Composable
fun rememberWallpaperBrightness(): WallpaperBrightness {
    val context = LocalContext.current
    val resources = LocalContext.current.resources
    val wallpaperManager = remember { getInstance(context) }
    val configuration = LocalConfiguration.current
    val metrics = LocalWindowInfo.current
    val statusBarHeightPx = with(LocalDensity.current) {
        WindowInsets.statusBars.getTop(this).toFloat()
    }
    var brightness by remember { mutableStateOf(WallpaperBrightness(
        statusBar = false,
        content = false
    )) }

    DisposableEffect(wallpaperManager, configuration, metrics.containerSize, statusBarHeightPx) {
        var hintSaysDarkText = false

        fun apply() {
            val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val screenWidthPx = metrics.containerSize.width.takeIf { it > 0 }
                ?: resources.displayMetrics.widthPixels
            val screenHeightPx = metrics.containerSize.height.takeIf { it > 0 }
                ?: resources.displayMetrics.heightPixels

            val barHeight = statusBarHeightPx
                .takeIf { it > 0f }
                ?: (screenHeightPx * 0.04f)

            val measuredStatusBar = isWallpaperLight(
                context,
                WallpaperRect(
                    left = 0f,
                    top = 0f,
                    right = screenWidthPx.toFloat(),
                    bottom = barHeight,
                    screenWidth = screenWidthPx,
                    screenHeight = screenHeightPx,
                )
            )
            val measuredContent = isWallpaperLight(
                context,
                WallpaperRect(
                    left = if (landscape) screenWidthPx / 2f else 0f,
                    top = barHeight,
                    right = screenWidthPx.toFloat(),
                    bottom = screenHeightPx.toFloat(),
                    screenWidth = screenWidthPx,
                    screenHeight = screenHeightPx,
                )
            )
            val measuredSide = if (landscape) {
                isWallpaperLight(
                    context,
                    WallpaperRect(
                        left = 0f,
                        top = barHeight,
                        right = screenWidthPx / 2f,
                        bottom = screenHeightPx.toFloat(),
                        screenWidth = screenWidthPx,
                        screenHeight = screenHeightPx,
                    )
                )
            } else {
                measuredContent
            }

            brightness = WallpaperBrightness(
                statusBar = hintSaysDarkText || measuredStatusBar,
                content = hintSaysDarkText || measuredContent,
                sidePanel = hintSaysDarkText || measuredSide
            )
            Log.d(
                "WallpaperDarkIcons",
                "landscape=$landscape bar=${barHeight.toInt()}px of ${screenHeightPx}px " +
                        "statusBar=$measuredStatusBar content=$measuredContent side=$measuredSide"
            )
        }

        val listener = WallpaperManager.OnColorsChangedListener { colors, _ ->
            hintSaysDarkText =
                colors?.colorHints?.let { (it and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0 } == true
            apply()
        }

        hintSaysDarkText = wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            ?.colorHints
            ?.let { (it and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0 } == true
        apply()
        wallpaperManager.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper()))

        onDispose {
            wallpaperManager.removeOnColorsChangedListener(listener)
        }
    }

    return brightness
}

private data class WallpaperRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val screenWidth: Int,
    val screenHeight: Int,
)

private fun isWallpaperLight(context: Context, rect: WallpaperRect): Boolean {
    val drawable = runCatching { getInstance(context).drawable }.getOrNull()
        ?: return false
    val source = runCatching {
        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: LUMINANCE_SAMPLE_SIZE
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: LUMINANCE_SAMPLE_SIZE
        createBitmap(width, height).also { bitmap ->
            Canvas(bitmap).drawDrawable(drawable, width, height)
        }
    }.getOrNull() ?: return false

    return runCatching {
        val sample = source.scale(LUMINANCE_SAMPLE_SIZE, LUMINANCE_SAMPLE_SIZE)
        try {
            fun band(fromPx: Float, toPx: Float, sizePx: Int): Pair<Int, Int> {
                val start = (fromPx / sizePx * LUMINANCE_SAMPLE_SIZE).toInt()
                    .coerceIn(0, LUMINANCE_SAMPLE_SIZE - 1)
                val end = (toPx / sizePx * LUMINANCE_SAMPLE_SIZE).toInt()
                    .coerceIn(start + 1, LUMINANCE_SAMPLE_SIZE)
                return start to end
            }

            val (left, right) = band(rect.left, rect.right, rect.screenWidth)
            val (top, bottom) = band(rect.top, rect.bottom, rect.screenHeight)

            var total = 0.0
            var count = 0
            val row = IntArray(right - left)
            for (y in top until bottom) {
                sample.getPixels(row, 0, row.size, left, y, row.size, 1)
                for (pixel in row) {
                    total += ColorUtils.calculateLuminance(Color(pixel))
                    count++
                }
            }
            count > 0 && (total / count) > 0.5
        } finally {
            if (sample !== source) sample.recycle()
            source.recycle()
        }
    }.getOrDefault(false)
}

private fun Canvas.drawDrawable(drawable: Drawable, width: Int, height: Int) {
    drawable.setBounds(0, 0, width, height)
    drawable.draw(this)
}

private const val LUMINANCE_SAMPLE_SIZE = 16

@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    keyDispatcher: DrawerKeyDispatcher,
    apps: List<AppInfo>,
    pinnedApps: List<AppInfo>,
    recentlyOpened: List<AppInfo>,
    suggestedApps: List<AppInfo>,
    isGridLayout: Boolean,
    appDrawerGridSize: AppDrawerGridSize,
    appIconSizeScale: Float,
    currentTime: String,
    currentDate: String,
    weatherTemp: String,
    weatherCondition: String,
    weatherIconUri: String? = null,
    weatherIconTintable: Boolean = false,
    notificationCount: Int,
    notifications: List<LauncherNotification>,
    badgeType: Int,
    batteryLevel: Float,
    isCharging: Boolean,
    calendarEvents: List<CalendarEvent>,
    availableCalendars: List<CalendarInfo>,
    visibleCalendars: List<String>,
    showCalendarSelectionDialog: Boolean,
    showNotificationManagerDialog: Boolean,
    visibleNotificationApps: List<String>,
    dockSafeDrawIme: Boolean,
    dockSafeDrawImePortraitOnly: Boolean = false,
    dockSafeDrawImeHardwareKeyboardOnly: Boolean = false,
    configShortcutType: LauncherViewModel.ShortcutType?,
    blurSetting: Boolean,
    glassOpacity: Float,
    showClockAtAGlance: Boolean,
    hideAtAGlance: Boolean,
    pinEventList: Boolean,
    onTogglePinEventList: () -> Unit,
    infiniteScroll: Boolean = false,
    widgetHost: WidgetHostHolder? = null,
    notificationIndicatorType: Int,
    notificationMessageType: Int,
    appLabelsEnabled: Boolean,
    isDarkTheme: Boolean,
    wallpaperDarkIcons: Boolean,
    eventDarkForeground: Boolean,
    isAppDrawerVisible: Boolean,
    onAppDrawerVisibilityChange: (Boolean) -> Unit,
    onSearchActiveChange: (Boolean) -> Unit,
    pages: List<HomePage>,
    homePageIndex: Int,
    pagerState: PagerState,
    onAppClick: (String) -> Unit,
    onOpenSettings: () -> Unit,
    fabSingleTapAction: FabAction,
    onFabSingleTap: () -> Unit = {},
    onFabDoubleTap: () -> Unit = {},
    onFabLongPress: () -> Unit = {},
    onFabSwipeUp: () -> Unit = {},
    dockSizeScale: Float = 1f,
    dockMaxWidth: Int = 540,
    hideDockScrolling: Boolean = false,
    hideDockScrollingOnlySmall: Boolean = false,
    dockSwipePages: Boolean = false,
    hideDockWidgets: Boolean = false,
    hideDockWidgetsLandscapeOnly: Boolean = false,
    hideDockMedia: Boolean = false,
    hideDockMediaLandscapeOnly: Boolean = false,
    hideDockInAppDrawer: Boolean = false,
    hideActionButton: Boolean = false,
    moveWebSearch: Boolean = false,
    showBootWelcome: Boolean = false,
    onBootWelcomeFinished: () -> Unit = {},
) {
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val windowWidthDp = with(density) { windowInfo.containerSize.width.toDp() }
    val pagePosition: () -> Float = rememberVirtualPagePosition(
        currentPage = { pagerState.currentPage },
        offsetFraction = { pagerState.currentPageOffsetFraction },
        pageCount = pages.size,
        endless = infiniteScroll,
    )
    val hazeState = rememberHazeState()
    val notificationBlurBackdrop = rememberBlurBackdrop()
    // Null if the wallpaper can't be read, for example a live wallpaper.
    val blurredWallpaper = rememberBlurredWallpaper()
    notificationBlurBackdrop.wallpaper = blurredWallpaper
    var showGridSizeDialog by remember { mutableStateOf(false) }
    val appDrawerIsWideScreen = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp() >= 640.dp
    }
    var appToEdit by remember { mutableStateOf<AppInfo?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val dragDropState = LocalDragDropState.current
    val removedFromDockTemplate = stringResource(string.app_removed_from_dock)
    val undoLabel = stringResource(string.undo)
    val currentRemovedFromDockTemplate by rememberUpdatedState(removedFromDockTemplate)
    val currentUndoLabel by rememberUpdatedState(undoLabel)

    LaunchedEffect(Unit) {
        viewModel.unpinEvent.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = currentRemovedFromDockTemplate.format(event.appLabel),
                actionLabel = currentUndoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.pinApp(event.appKey, event.originalIndex)
            }
        }
    }

    BackHandler(enabled = true) {
        if (isAppDrawerVisible) {
            onAppDrawerVisibilityChange(false)
        } else {
            val current = pagerState.currentPage
            val target = if (infiniteScroll) current - current.mod(pages.size) + homePageIndex else homePageIndex
            if (target != current) {
                scope.launch {
                    if (kotlin.math.abs(target - current) > MAX_ANIMATED_PAGE_JUMP) {
                        val direction = if (target > current) 1 else -1
                        pagerState.scrollToPage(target - direction)
                    }
                    pagerState.animateScrollToPage(target)
                }
            }
        }
    }

    var drawerInteractiveProgress by remember { mutableFloatStateOf(1f) }

    var closeSearchTrigger by remember { mutableIntStateOf(0) }
    var isSearchActiveInDrawer by remember { mutableStateOf(false) }
    var isDockVisibleByScroll by remember { mutableStateOf(true) }

    var notificationShift by remember { mutableFloatStateOf(0f) }

    var dockRisePx by remember { mutableIntStateOf(0) }

    val replyingNotificationKey by viewModel.replyingNotificationKey.collectAsState()
    val isReplyingToNotification = replyingNotificationKey != null

    LaunchedEffect(isAppDrawerVisible) {
        if (isAppDrawerVisible) viewModel.setReplyingNotification(null)
    }

    val appDrawerBlurProgress by animateFloatAsState(
        targetValue = if (isAppDrawerVisible && !showBootWelcome) drawerInteractiveProgress else 0f,
        animationSpec = if (drawerInteractiveProgress < 0.99f && isAppDrawerVisible) {
            snap()
        } else {
            tween(durationMillis = 250)
        },
        label = "blurProgress"
    )

    val cardPageIndex = pages.cardIndex()
    val mediaIndex = pages.indexOfFirst { it == HomePage.Media }
    val mediaProgress: () -> Float = {
        if (showBootWelcome || mediaIndex < 0) 0f
        else cardProgress(pagePosition(), mediaIndex, pages.size)
    }
    val pageTypes = remember(pages) { pages.map { it.type } }
    val currentPosition by rememberUpdatedState(pagePosition)
    val blurAvailable = rememberBlurAvailable() && blurSetting && !showBootWelcome
    val windowBlurRadiusPx by remember(showBootWelcome, pageTypes, pagePosition) {
        derivedStateOf {
            val pageBlur = wallpaperBlurFraction(currentPosition(), pageTypes)
            val p = appDrawerBlurProgress.coerceAtLeast(pageBlur).coerceIn(0f, 1f)
            ((BlurRadius * p).toInt() / 6) * 6
        }
    }

    val isAnyHazeDialogOpen = appToEdit != null || showGridSizeDialog
    val dialogBlurProgress by animateFloatAsState(
        targetValue = if (isAnyHazeDialogOpen) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "dialogBlur"
    )
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isImeVisible = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > NoSpacing

    val iconShape by viewModel.drawerIconShape.collectAsState()
    val showShadow by viewModel.drawerIconShadow.collectAsState()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isDockHiddenByWidgetPage = hideDockWidgets && (!hideDockWidgetsLandscapeOnly || isLandscape)
    val isDockHiddenByMediaPage = hideDockMedia && (!hideDockMediaLandscapeOnly || isLandscape)

    LaunchedEffect(isAppDrawerVisible) {
        if (!isAppDrawerVisible) {
            focusManager.clearFocus()
            keyboardController?.hide()
            drawerInteractiveProgress = 1f
            isSearchActiveInDrawer = false
            onSearchActiveChange(false)
            closeSearchTrigger = 0
        }
    }

    val systemBlurOff = blurredWallpaper == null &&
            Build.MANUFACTURER.equals("Google", ignoreCase = true)
    WindowBlurBehind(
        radiusPx = if (blurSetting && !showBootWelcome && blurredWallpaper == null) windowBlurRadiusPx else 0
    )

    DragHandler {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (blurAvailable && dialogBlurProgress > 0f) {
                            Modifier.blur(radius = (20 * dialogBlurProgress).dp)
                        } else {
                            Modifier
                        }
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (blurSetting && !showBootWelcome) Modifier.hazeSource(state = hazeState) else Modifier)
                ) {
                    // First child: behind the pages and the drawer.
                    if (blurSetting && !showBootWelcome) {
                        WallpaperBlurLayer(blurredWallpaper) {
                            appDrawerBlurProgress.coerceAtLeast(
                                wallpaperBlurFraction(currentPosition(), pageTypes)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (blurAvailable) {
                                    Modifier.blur(radius = (20 * appDrawerBlurProgress).dp)
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        val dragDropState = LocalDragDropState.current
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            beyondViewportPageCount = if (infiniteScroll) 1 else 2,
                            userScrollEnabled = !dragDropState.isDragging
                        ) { physicalPage ->

                            val virtualPage = physicalPage.mod(pages.size)
                            val page = pages[virtualPage]
                            val isCurrent = physicalPage == pagerState.currentPage
                            val motion = Modifier
                                .fillMaxSize()
                                .pageMotion(
                                    pagePosition = pagePosition,
                                    pageIndex = physicalPage,
                                    type = page.type,
                                    pageCount = pages.size,
                                    cardIndex = cardPageIndex,
                                )

                            when (page) {
                                HomePage.Media -> Box(motion) {
                                    MediaPage(
                                        mediaState = viewModel.mediaState,
                                        progress = mediaProgress,
                                        isPermissionGranted = viewModel.isMediaPermissionGranted,
                                        isDarkTheme = isDarkTheme,
                                        isDockVisible = !isDockHiddenByMediaPage,
                                        dockSizeScale = dockSizeScale,
                                        isVisible = isCurrent,
                                        audioAnalyzer = viewModel.audioAnalyzer,
                                        onOpenSettings = { viewModel.openNotificationAccessSettings() },
                                        onTogglePlayPause = { viewModel.togglePlayPause() },
                                        onSkipNext = { viewModel.skipNext() },
                                        onSkipPrevious = { viewModel.skipPrevious() },
                                        onSeek = { viewModel.seekTo(it) },
                                    )
                                }

                                HomePage.Notifications -> Box(motion) {
                                    NotificationPage(
                                        viewModel = viewModel,
                                        notificationCount = notificationCount,
                                        currentTime = currentTime,
                                        currentDate = currentDate,
                                        showClock = showClockAtAGlance,
                                        hideAtAGlance = hideAtAGlance,
                                        pinEventList = pinEventList,
                                        onTogglePinEventList = onTogglePinEventList,
                                        indicatorType = notificationIndicatorType,
                                        messageType = notificationMessageType,
                                        notifications = notifications,
                                        apps = apps,
                                        calendarEvents = calendarEvents,
                                        hazeState = hazeState,
                                        blurSetting = blurSetting,
                                        blurBackdrop = if (blurSetting && !showBootWelcome && (blurredWallpaper != null || (blurAvailable && !systemBlurOff))) notificationBlurBackdrop else null,
                                        wallpaperDarkIcons = wallpaperDarkIcons,
                                        headerDarkIcons = eventDarkForeground,
                                        onDismissNotification = { viewModel.dismissNotification(it) },
                                        onDismissAllNotifications = { viewModel.dismissAllNotifications() },
                                        onOpenSettings = onOpenSettings,
                                        onContentShiftChanged = { notificationShift = it }
                                    )
                                }

                                HomePage.Widgets -> Box(motion) {
                                    val ownsWidgetViews = !infiniteScroll ||
                                            kotlin.math.abs(physicalPage - pagerState.currentPage) <= 1
                                    WidgetPage(
                                        viewModel = viewModel,
                                        isDockVisible = !isDockHiddenByWidgetPage,
                                        dockSizeScale = dockSizeScale,
                                        onOpenSettings = onOpenSettings,
                                        widgetHost = widgetHost,
                                        ownsWidgetViews = ownsWidgetViews
                                    )
                                }
                            }
                        }
                    }

                    // APP LIST
                    AnimatedVisibility(
                        visible = isAppDrawerVisible,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        AppDrawer(
                            viewModel = viewModel,
                            apps = apps,
                            recentlyOpened = recentlyOpened,
                            suggestedApps = suggestedApps,
                            keyDispatcher = keyDispatcher,
                            containerColor = if (blurAvailable) {
                                glassContainerColor(
                                    surface = MaterialTheme.colorScheme.surface,
                                    opacity = glassOpacity,
                                    isDarkTheme = isDarkTheme
                                )
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                            onAppClick = onAppClick,
                            onSettingsClick = onOpenSettings,
                            onDismiss = { onAppDrawerVisibilityChange(false) },
                            isVisible = isAppDrawerVisible,
                            onPinApp = { pkg, index -> viewModel.pinApp(pkg, index) },
                            isGridLayout = isGridLayout,
                            onToggleLayout = { viewModel.setGridLayout(!isGridLayout) },
                            appDrawerGridSize = appDrawerGridSize,
                            onOpenGridSizeDialog = { showGridSizeDialog = true },
                            iconSizeScale = appIconSizeScale,
                            onProgress = { drawerInteractiveProgress = it },
                            blurEnabled = blurSetting,
                            onSearchActiveChange = {
                                isSearchActiveInDrawer = it
                                onSearchActiveChange(it)
                            },
                            closeSearchTrigger = closeSearchTrigger,
                            resetSearchOnCompose = closeSearchTrigger,
                            showLabels = appLabelsEnabled,
                            hideDockScrolling = hideDockScrolling,
                            onDockVisibilityChange = { isDockVisibleByScroll = it },
                            moveWebSearch = moveWebSearch,
                            hideDockInAppDrawer = hideDockInAppDrawer,
                            onEditApp = { appToEdit = it }
                        )
                    }
                }

                // DOCK LAYER
                val configuration = LocalConfiguration.current
                val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                val isSmallDevice = windowWidthDp < 400.dp

                val shouldAnimateDockOff = !hideDockScrollingOnlySmall || isLandscape || isSmallDevice

                val currentRealPage = pages[pagerState.currentPage.mod(pages.size)]
                val isOnWidgetPage = currentRealPage == HomePage.Widgets
                val isOnMediaPage = currentRealPage == HomePage.Media

                val isDockHiddenByPage = (isOnWidgetPage && isDockHiddenByWidgetPage) || (isOnMediaPage && isDockHiddenByMediaPage)
                val isDockHiddenByAppDrawer = hideDockInAppDrawer && isAppDrawerVisible && !dragDropState.isDragging
                val isDockHidden = isDockHiddenByPage || isDockHiddenByAppDrawer

                val dockYOffset by animateDpAsState(
                    targetValue = if (!isDockHidden && (!isAppDrawerVisible || (isDockVisibleByScroll || !shouldAnimateDockOff))) 0.dp else 120.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "dockYOffset"
                )

                val navBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

                val dockVisible = if (isAppDrawerVisible) {
                    !isDockHiddenByAppDrawer && (!shouldAnimateDockOff || isDockVisibleByScroll)
                } else {
                    !isDockHiddenByPage
                }
                val dockRise = if (dockVisible && dockRisePx > 0) {
                    with(density) { dockRisePx.toDp() }
                } else {
                    NoSpacing
                }
                val snackbarBottomPadding = if (dockRise > NoSpacing) {
                    dockRise + SnackbarGap
                } else {
                    navBarHeight + SnackbarGap
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp)
                        .widthIn(max = 560.dp)
                        .padding(bottom = snackbarBottomPadding)
                        .zIndex(10f),
                    snackbar = { snackbarData ->
                        XenonSnackbar(
                            snackbarData = snackbarData,
                            mainContextFont = mainFontFamily,
                            subContextFont = subFontFamily
                        )
                    }
                )

                DockPill(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset { IntOffset(0, -notificationShift.roundToInt() + density.run { dockYOffset.roundToPx() }) },
                    apps = pinnedApps,
                    notifications = notifications,
                    badgeType = badgeType,
                    mediaState = viewModel.mediaState,
                    isMediaPermissionGranted = viewModel.isMediaPermissionGranted,
                    notificationCount = notificationCount,
                    calendarEventCount = calendarEvents.size,
                    currentTime = currentTime,
                    currentDate = currentDate,
                    weatherTemp = weatherTemp,
                    weatherCondition = weatherCondition,
                    weatherIconUri = weatherIconUri,
                    weatherIconTintable = weatherIconTintable,
                    onAppClick = onAppClick,
                    onFabClick = {
                        if (isImeVisible) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        } else if (isAppDrawerVisible && isSearchActiveInDrawer && drawerInteractiveProgress > 0.99f) {
                            closeSearchTrigger++
                        } else {
                            onFabSingleTap()
                        }
                    },
                    onMediaPlayPause = { viewModel.togglePlayPause() },
                    onMediaSkipNext = { viewModel.skipNext() },
                    onOpenMediaPermission = { viewModel.openNotificationAccessSettings() },
                    onTimeClick = { viewModel.handleShortcutClick(LauncherViewModel.ShortcutType.TIME) },
                    onDateClick = { viewModel.handleShortcutClick(LauncherViewModel.ShortcutType.DATE) },
                    onWeatherClick = { viewModel.handleShortcutClick(LauncherViewModel.ShortcutType.WEATHER) },
                    onFabDoubleTap = onFabDoubleTap,
                    onFabLongPress = onFabLongPress,
                    onFabSwipeUp = onFabSwipeUp,
                    isAppDrawerVisible = isAppDrawerVisible,
                    hazeState = if (blurSetting) hazeState else null,
                    progress = batteryLevel,
                    isCharging = isCharging,
                    dockSizeScale = dockSizeScale,
                    dockMaxWidth = dockMaxWidth,
                    hideActionButton = hideActionButton,
                    fabSingleTapAction = fabSingleTapAction,
                    dockSafeDrawIme = dockSafeDrawIme && !isReplyingToNotification,
                    dockSafeDrawImePortraitOnly = dockSafeDrawImePortraitOnly,
                    dockSafeDrawImeHardwareKeyboardOnly = dockSafeDrawImeHardwareKeyboardOnly,
                    dockSwipePages = dockSwipePages,
                    onUnpinApp = { viewModel.unpinApp(it) },
                    onPinApp = { pkg, index -> viewModel.pinApp(pkg, index) },
                    onReorderApp = { from, to -> viewModel.reorderPinnedApp(from, to) },
                    onDockRiseChanged = { dockRisePx = it }
                )
            }

            // The backdrop is just a dim scrim now: the haze itself is the in-place blur of the
            // content layer above, which leaves the drawer visible behind the sheet. A hazeBlur
            // here would blur that already-blurred capture a second time and draw it back on
            // top of itself, which is what swallowed the drawer.
            appToEdit?.let { app ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.32f))
                ) {
                    AppEditDialog(
                        app = app,
                        viewModel = viewModel,
                        onDismiss = { appToEdit = null }
                    )
                }
            }

            if (showGridSizeDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.32f))
                ) {
                    AppDrawerGridSizeDialog(
                        selected = appDrawerGridSize,
                        isTablet = appDrawerIsWideScreen,
                        onSelect = {
                            viewModel.setAppDrawerGridSize(it)
                            showGridSizeDialog = false
                        },
                        onDismiss = { showGridSizeDialog = false }
                    )
                }
            }

            configShortcutType?.let { type ->
                val context = LocalContext.current
                val prefs = remember { SharedPreferenceManager(context) }
                val initialValue = when (type) {
                    LauncherViewModel.ShortcutType.TIME -> prefs.timeShortcut
                    LauncherViewModel.ShortcutType.DATE -> prefs.dateShortcut
                    LauncherViewModel.ShortcutType.WEATHER -> prefs.weatherShortcut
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

            // BOOT WELCOME OVERLAY
            if (showBootWelcome) {
                val alpha = remember { Animatable(0f) }
                val backgroundAlpha = remember { Animatable(0f) }

                LaunchedEffect(Unit) {
                    backgroundAlpha.animateTo(1f, tween(1000))
                    alpha.animateTo(1f, tween(1000))
                    delay(2000.milliseconds)
                    backgroundAlpha.animateTo(0f, tween(1000))
                    alpha.animateTo(0f, tween(1000))
                    onBootWelcomeFinished()
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(999f)
                        .pointerInput(Unit) {}
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Box(modifier = Modifier.fillMaxSize().alpha(backgroundAlpha.value)) {
                        AnimatedGradientBackground(modifier = Modifier.fillMaxSize()) {}
                    }
                    Text(
                        text = stringResource(string.welcome),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .alpha(alpha.value),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = mainFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 48.sp,
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}