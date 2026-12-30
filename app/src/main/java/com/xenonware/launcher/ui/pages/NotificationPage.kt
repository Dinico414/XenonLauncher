package com.xenonware.launcher.ui.pages

import android.app.ActivityOptions
import android.app.AlarmManager
import android.content.ContentUris
import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.SystemClock
import android.provider.CalendarContract
import android.text.format.DateFormat
import android.util.LruCache
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import com.xenon.mylibrary.res.MenuItem
import com.xenon.mylibrary.res.XenonDropDown
import com.xenon.mylibrary.values.BigSpacing
import com.xenon.mylibrary.values.BiggerSpacing
import com.xenon.mylibrary.values.BiggestSpacing
import com.xenon.mylibrary.values.ExtraBigSpacing
import com.xenon.mylibrary.values.ExtraBiggerSpacing
import com.xenon.mylibrary.values.ExtraLargeSpacing
import com.xenon.mylibrary.values.ExtraLargerPadding
import com.xenon.mylibrary.values.ExtraLargerSpacing
import com.xenon.mylibrary.values.ExtraLargestSpacing
import com.xenon.mylibrary.values.HugerSpacing
import com.xenon.mylibrary.values.HugestSpacing
import com.xenon.mylibrary.values.LargeMediumCornerRadius
import com.xenon.mylibrary.values.LargeMediumSpacer
import com.xenon.mylibrary.values.LargeMediumSpacing
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.LargestSpacing
import com.xenon.mylibrary.values.MassiveCornerRadius
import com.xenon.mylibrary.values.MediumSpacing
import com.xenon.mylibrary.values.NoPadding
import com.xenon.mylibrary.values.NoSpacing
import com.xenon.mylibrary.values.SmallCornerRadius
import com.xenon.mylibrary.values.SmallPadding
import com.xenon.mylibrary.values.SmallSpacing
import com.xenon.mylibrary.values.SmallerCornerRadius
import com.xenon.mylibrary.values.SmallerElevation
import com.xenon.mylibrary.values.SmallerPadding
import com.xenon.mylibrary.values.SmallerSpacer
import com.xenon.mylibrary.values.SmallestSpacing
import com.xenonware.launcher.R.string
import com.xenonware.launcher.accessibility.XenonAccessibilityService
import com.xenonware.launcher.model.AppInfo
import com.xenonware.launcher.notification.LauncherNotification
import com.xenonware.launcher.ui.res.dock.DockHeight
import com.xenonware.launcher.ui.res.dock.StatusCounters
import com.xenonware.launcher.ui.res.notification.ChronoCluster
import com.xenonware.launcher.ui.res.notification.NotificationItem
import com.xenonware.launcher.ui.res.notification.NotificationTabButton
import com.xenonware.launcher.util.ClockFont
import com.xenonware.launcher.util.ColorUtils
import com.xenonware.launcher.util.PerfLog
import com.xenonware.launcher.util.blockHorizontalPagerSwipe
import com.xenonware.launcher.util.blur.BlurBackdrop
import com.xenonware.launcher.util.blur.BlurBackdropLayer
import com.xenonware.launcher.util.blur.LocalBlurArea
import com.xenonware.launcher.util.blur.blurAreaBounds
import com.xenonware.launcher.util.blur.rememberBlurArea
import com.xenonware.launcher.util.blur.rememberStretchOverscroll
import com.xenonware.launcher.util.family
import com.xenonware.launcher.util.mainFontFamily
import com.xenonware.launcher.util.sanitizeClockSizeScale
import com.xenonware.launcher.util.scaledByDock
import com.xenonware.launcher.util.shouldDisableLandscapeLayout
import com.xenonware.launcher.viewmodel.CalendarEvent
import com.xenonware.launcher.viewmodel.CalendarInfo
import com.xenonware.launcher.viewmodel.LauncherViewModel
import com.xenonware.launcher.viewmodel.WeatherState
import com.xenonware.launcher.weather.WeatherIcon
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

private object AppColorCache {
    private val cache = LruCache<String, Color>(256)

    fun get(app: AppInfo?): Color {
        val noIcon: Drawable? = null
        if (app == null) return ColorUtils.getDominantColor(noIcon)

        app.color?.let { return Color(it) }

        val icon: Drawable = app.icon ?: return ColorUtils.getDominantColor(noIcon)
        val key = "${app.packageName}|${System.identityHashCode(icon)}"
        cache.get(key)?.let { return it }
        return PerfLog.measure("dominantColor ${app.packageName}", thresholdMs = 8) {
            ColorUtils.getDominantColor(icon)
        }.also { cache.put(key, it) }
    }
}

@Composable
private fun rememberAppColor(app: AppInfo?): Color =
    remember(app?.packageName, app?.icon) { AppColorCache.get(app) }

private object CalendarRefreshThrottle {
    const val MIN_REENTRY_INTERVAL_MS = 30_000L

    @Volatile
    var lastLoadElapsed = 0L
}

private class LastTabs {
    var packages: List<String> = emptyList()
    var groups: Map<String, List<LauncherNotification>> = emptyMap()
}


private val NotificationTabStripHeight = ExtraBigSpacing

private const val DOUBLE_TAP_TIMEOUT_MS = 300L

@Composable
fun NotificationPage(
    viewModel: LauncherViewModel,
    notificationCount: Int,
    currentTime: String,
    currentDate: String,
    showClock: Boolean,
    hideAtAGlance: Boolean,
    pinEventList: Boolean = false,
    onTogglePinEventList: () -> Unit = {},
    indicatorType: Int,
    messageType: Int,
    notifications: List<LauncherNotification>,
    apps: List<AppInfo>,
    calendarEvents: List<CalendarEvent>,
    hazeState: HazeState?,
    blurSetting: Boolean,
    blurBackdrop: BlurBackdrop? = null,
    wallpaperDarkIcons: Boolean = false,
    headerDarkIcons: Boolean = wallpaperDarkIcons,
    onDismissNotification: (String) -> Unit,
    onDismissAllNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onContentShiftChanged: (Float) -> Unit = {},
) {
    val weatherState by viewModel.weatherState.collectAsState()
    val baseColor = if (wallpaperDarkIcons) Color.Black else Color.White
    val nextAlarm by viewModel.nextAlarm.collectAsState()
    val availableCalendars by viewModel.availableCalendars.collectAsState()
    val timers by viewModel.activeTimers.collectAsState(initial = emptyList())
    val stopwatches by viewModel.activeStopwatches.collectAsState(initial = emptyList())
    val showMuteNotifications by viewModel.showMuteNotifications.collectAsState()
    val showPermanentNotifications by viewModel.showPermanentNotifications.collectAsState()
    val disableGrouping by viewModel.disableGrouping.collectAsState()
    val clockSizeScale by viewModel.clockSizeScale.collectAsState()
    val clockFont by viewModel.clockFont.collectAsState()
    val dockSizeScale by viewModel.dockSizeScale.collectAsState()

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val disableLandscape = shouldDisableLandscapeLayout(context)
    val useLandscapeLayout = isLandscape && !disableLandscape
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val windowWidthDp = with(density) { windowInfo.containerSize.width.toDp() }
    val isWideScreen = windowWidthDp >= 600.dp
    val glanceHidesNotifications = !useLandscapeLayout && !isWideScreen
    val glanceKeepsNotifications = !glanceHidesNotifications

    var selectedPackage by remember { mutableStateOf<String?>(null) }
    var showAtAGlanceMenu by remember { mutableStateOf(false) }
    var showPageMenu by remember { mutableStateOf(false) }
    var dropDownOffset by remember { mutableStateOf(Offset.Zero) }
    var isGlanceExpanded by remember { mutableStateOf(false) }
    val pinModeActive = pinEventList && !hideAtAGlance
    val eventListFullscreen = (isGlanceExpanded || pinModeActive) && (selectedPackage == null)
    val eventListShown = when {
        glanceKeepsNotifications -> pinModeActive || isGlanceExpanded
        pinModeActive -> eventListFullscreen
        else -> isGlanceExpanded
    }

    var atAGlanceSectionPos by remember { mutableStateOf(Offset.Zero) }
    var pageContainerPos by remember { mutableStateOf(Offset.Zero) }
    var atAGlanceSectionWidth by remember { mutableIntStateOf(0) }

    val haptic = LocalHapticFeedback.current
    val offsets = remember { mutableStateMapOf<String, Float>() }
    val deleteButtonBounds = remember { mutableStateOf(Rect.Zero) }

    val replyingNotificationKey by viewModel.replyingNotificationKey.collectAsState()

    BackHandler(enabled = selectedPackage != null || showAtAGlanceMenu || showPageMenu || isGlanceExpanded) {
        if (showAtAGlanceMenu) showAtAGlanceMenu = false
        else if (showPageMenu) showPageMenu = false
        else if (isGlanceExpanded) isGlanceExpanded = false
        else selectedPackage = null
    }

    val groupedNotifications = remember(notifications, showMuteNotifications, showPermanentNotifications, disableGrouping) {
        val filtered = notifications.filter {
            val isMuted = it.isMuted && showMuteNotifications
            val isPermanent = it.isOngoing && showPermanentNotifications
            !isMuted && !isPermanent
        }
        if (disableGrouping) {
            if (filtered.isNotEmpty()) mapOf("__ALL__" to filtered) else emptyMap()
        } else {
            filtered.groupBy { it.packageName }
        }
    }

    val mutedNotifications = remember(notifications, showMuteNotifications) {
        if (showMuteNotifications) {
            notifications.filter { it.isMuted && !it.isOngoing }
        } else {
            emptyList()
        }
    }

    val permanentNotifications = remember(notifications, showPermanentNotifications) {
        if (showPermanentNotifications) {
            notifications.filter { it.isOngoing }
        } else {
            emptyList()
        }
    }

    // One map lookup per item instead of a linear search through every installed app.
    val appsByPackage = remember(apps) { apps.associateBy { it.packageName } }

    LaunchedEffect(Unit) {
        while (true) {
            val last = CalendarRefreshThrottle.lastLoadElapsed
            val sinceLast = SystemClock.elapsedRealtime() - last
            if (last == 0L || sinceLast >= CalendarRefreshThrottle.MIN_REENTRY_INTERVAL_MS) {
                PerfLog.measure("loadCalendarEvents", thresholdMs = 8) { viewModel.loadCalendarEvents() }
                CalendarRefreshThrottle.lastLoadElapsed = SystemClock.elapsedRealtime()
                delay(5.minutes)
            } else {
                delay((CalendarRefreshThrottle.MIN_REENTRY_INTERVAL_MS - sinceLast).milliseconds)
            }
        }
    }

    // Reset selection if the selected app has no notifications left
    LaunchedEffect(notifications, showMuteNotifications, showPermanentNotifications, disableGrouping) {
        if (selectedPackage != null && selectedPackage != "__MUTED__" && selectedPackage != "__PERMANENT__" && selectedPackage != "__ALL__" && !groupedNotifications.containsKey(selectedPackage)) {
            selectedPackage = null
        }
        if (selectedPackage == "__ALL__" && !groupedNotifications.containsKey("__ALL__")) {
            selectedPackage = null
        }
        if (selectedPackage == "__MUTED__" && mutedNotifications.isEmpty()) {
            selectedPackage = null
        }
        if (selectedPackage == "__PERMANENT__" && permanentNotifications.isEmpty()) {
            selectedPackage = null
        }
    }

    val sortedAppPackages = remember(groupedNotifications, mutedNotifications, permanentNotifications, disableGrouping) {
        val apps = if (disableGrouping) {
            if (groupedNotifications.containsKey("__ALL__")) mutableListOf("__ALL__") else mutableListOf()
        } else {
            val list = groupedNotifications.keys.toMutableList()
            list.sortWith(compareByDescending { pkg ->
                groupedNotifications[pkg]?.maxOfOrNull { it.postTime } ?: 0L
            })
            list
        }

        if (mutedNotifications.isNotEmpty()) {
            apps.add("__MUTED__")
        }
        if (permanentNotifications.isNotEmpty()) {
            apps.add("__PERMANENT__")
        }
        apps
    }

    // A fresh holder whenever grouping is toggled, seeded in the same composition below.
    val lastTabs = remember(disableGrouping) { LastTabs() }
    if (sortedAppPackages.isNotEmpty()) {
        lastTabs.packages = sortedAppPackages
        lastTabs.groups = groupedNotifications
    }
    LaunchedEffect(disableGrouping) {
        selectedPackage = null
    }
    val effectiveTabs = if (notificationCount > 0) sortedAppPackages else lastTabs.packages
    val effectiveGroups = if (notificationCount > 0) groupedNotifications else lastTabs.groups

    // 0 = default layout, 1 = the event list owns the whole column
    val glanceExpandProgressState = animateFloatAsState(
        targetValue = if (eventListFullscreen && glanceHidesNotifications) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "glanceExpand"
    )
    val glanceExpandProgress = glanceExpandProgressState.value
    LaunchedEffect(hideAtAGlance) {
        if (hideAtAGlance) isGlanceExpanded = false
    }
    LaunchedEffect(pinEventList) {
        isGlanceExpanded = false
        if (pinEventList && glanceHidesNotifications) selectedPackage = null
    }
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topPadding = if (statusBarHeight < LargestSpacing) {LargestPadding - statusBarHeight} else { NoPadding }
    val navBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dockAreaHeight = DockHeight.scaledByDock(dockSizeScale) +
            navBarHeight + MediumSpacing + MediumSpacing + SmallSpacing
    val hasPortraitTabStrip = !glanceHidesNotifications || notificationCount > 0
    val fullscreenTabReserve by animateFloatAsState(
        targetValue = if (pinModeActive && hasPortraitTabStrip) 0.12f else 0.0001f,
        animationSpec = tween(durationMillis = 300),
        label = "fullscreenTabReserve"
    )
    val notifColumnWeight = androidx.compose.ui.util.lerp(1f, fullscreenTabReserve, glanceExpandProgress)

    val portraitLauncherWeight = androidx.compose.ui.util.lerp(0.28f, 1f, glanceExpandProgress)

    val glanceClockRow = if (isLandscape) 24.dp else 20.dp
    val glanceGap = if (isLandscape) MediumSpacing else SmallSpacing
    val glanceWeatherBlock = if (isLandscape) 80.dp else 60.dp

    val glanceListenerBlock = if (calendarEvents.isEmpty()) 0.dp else glanceWeatherBlock + SmallPadding
    val glanceCollapsedHeight = glanceClockRow + glanceGap + glanceWeatherBlock + glanceListenerBlock

    val glanceColumnRoom = LocalConfiguration.current.screenHeightDp.dp - dockAreaHeight

    val glanceTopPadding = LargestPadding
    val glanceWeightHeight = (glanceColumnRoom * (0.28f / (0.28f + 1f))) - glanceTopPadding

    val glanceCollapsedFits = glanceWeightHeight >= glanceCollapsedHeight

    val portraitPinButtonNudge: Dp = run {
        val tabsReserveFraction = if (notificationCount > 0 && glanceHidesNotifications) {
            ((fullscreenTabReserve - 0.0001f) / 0.1199f).coerceIn(0f, 1f)
        } else {
            0f
        }
        androidx.compose.ui.util.lerp((-12).dp.value, 32.dp.value, tabsReserveFraction).dp
    }

    val portraitPinButtonTopReserve: Dp =
        if (pinModeActive || eventListShown) {
            (NotificationTabStripHeight / 2 + portraitPinButtonNudge).coerceAtLeast(0.dp)
        } else {
            0.dp
        }

    val collectedColumnWeight = 1f - ((1f - notifColumnWeight) / (1f - fullscreenTabReserve)).coerceIn(0f, 1f)

    val plainCollapseProgress = (1f - collectedColumnWeight).coerceIn(0f, 1f)

    val listHasNoRoom = collectedColumnWeight <= 0.001f

    val unpinnedFullscreenNoTabs = isGlanceExpanded && !pinModeActive && glanceHidesNotifications

    val pinnedBlackout = pinModeActive && eventListShown && glanceHidesNotifications
    val notificationContentAlpha = if (pinnedBlackout) 0f else 1f - plainCollapseProgress

    val tabStripAlpha =
        if (unpinnedFullscreenNoTabs) 1f - glanceExpandProgress else 1f

    // --- Keyboard-aware lift for the notification being replied to ---

    val windowHeightPx = windowInfo.containerSize.height.toFloat()
    val isReplying = replyingNotificationKey != null

    val imeInsets = WindowInsets.ime
    val imeBottomPx = if (isReplying) imeInsets.getBottom(density).toFloat() else 0f

    val hasHardwareKeyboard = configuration.keyboard != Configuration.KEYBOARD_NOKEYS &&
            configuration.hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_NO

    val gapPx = with(density) { LargestSpacing.toPx() }
    val minTopPx = with(density) { (statusBarHeight + topPadding).toPx() }
    val dockAreaPx = with(density) { dockAreaHeight.toPx() }

    var replyTopPx by remember { mutableFloatStateOf(0f) }
    var replyBottomPx by remember { mutableFloatStateOf(0f) }

    // With a hardware keyboard there is no IME, so the dock is the obstruction.
    val obstructionPx = if (isReplying && hasHardwareKeyboard) {
        maxOf(imeBottomPx, dockAreaPx)
    } else {
        imeBottomPx
    }

    val targetShiftPx = if (!isReplying || replyBottomPx <= 0f || obstructionPx <= 0f) 0f else {
        val targetBottom = windowHeightPx - obstructionPx - gapPx
        val needed = (replyBottomPx - targetBottom).coerceAtLeast(0f)
        val maxShift = (replyTopPx - minTopPx).coerceAtLeast(0f)
        needed.coerceAtMost(maxShift)
    }

    val contentShift = animateFloatAsState(
        targetValue = targetShiftPx,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "notificationKeyboardShift"
    )

    val currentOnContentShiftChanged by rememberUpdatedState(onContentShiftChanged)
    LaunchedEffect(hasHardwareKeyboard) {
        snapshotFlow { contentShift.value }.collect { shift ->
            currentOnContentShiftChanged(if (hasHardwareKeyboard) shift else 0f)
        }
    }

    LaunchedEffect(replyingNotificationKey) {
        replyTopPx = 0f
        replyBottomPx = 0f
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.setReplyingNotification(null) }
    }

    val onReplyBounds: (Rect) -> Unit = remember(contentShift) {
        { rect ->
            replyTopPx = rect.top + contentShift.value
            replyBottomPx = rect.bottom + contentShift.value
        }
    }
    val onReplyOpen: (String?) -> Unit = remember(viewModel) {
        { key -> viewModel.setReplyingNotification(key) }
    }

    val focusManager = LocalFocusManager.current

    val landscapeListState = rememberLazyListState()
    val portraitListState = rememberLazyListState()
    val portraitEventListState = rememberLazyListState()

    LaunchedEffect(landscapeListState.isScrollInProgress, portraitListState.isScrollInProgress) {
        if (landscapeListState.isScrollInProgress || portraitListState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    val hideKeyboardOnOverscroll = remember(focusManager) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 10f && consumed.y == 0f) {
                    focusManager.clearFocus()
                }
                return Offset.Zero
            }
        }
    }

    val contentOffset = remember(contentShift) {
        Modifier.offset { IntOffset(0, -contentShift.value.roundToInt()) }
    }
    val wholeScreenOffset = if (hasHardwareKeyboard) contentOffset else Modifier

    val stateKey = when {
        notificationCount == 0 -> "empty"
        selectedPackage == null -> "summary"
        selectedPackage == "__MUTED__" -> "muted"
        selectedPackage == "__PERMANENT__" -> "permanent"
        selectedPackage == "__ALL__" -> "all"
        else -> "details|$selectedPackage"
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .padding(top = topPadding)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        .onGloballyPositioned { pageContainerPos = it.positionInRoot() }
        .pointerInput(notificationCount, selectedPackage, eventListShown) {
            detectTapGestures(
                onLongPress = { offset ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    dropDownOffset = pageContainerPos + offset
                    showPageMenu = true
                },
                onDoubleTap = {
                    if (notificationCount == 0 || selectedPackage == null) {
                        XenonAccessibilityService.lockScreenOrRequestAccess(context)
                    }
                }
            )
        }
        .pointerInput(notificationCount, selectedPackage, eventListShown) {
            fun canIntercept(dragDown: Boolean): Boolean {
                if (notificationCount > 0 && selectedPackage != null) return false
                if (eventListShown) {
                    val info = portraitEventListState.layoutInfo
                    return info.visibleItemsInfo.isEmpty() || if (dragDown) {
                        !portraitEventListState.canScrollBackward
                    } else {
                        !portraitEventListState.canScrollForward
                    }
                }
                return true
            }

            var totalVerticalDrag = 0f
            var claimedByPage: Boolean? = null

            detectVerticalDragGestures(
                onDragStart = {
                    totalVerticalDrag = 0f
                    claimedByPage = null
                },
                onVerticalDrag = { _, dragAmount ->
                    val claimed = claimedByPage
                        ?: canIntercept(dragDown = dragAmount > 0f).also { claimedByPage = it }
                    if (claimed) totalVerticalDrag += dragAmount
                },
                onDragEnd = {
                    if (claimedByPage == true) {
                        if (totalVerticalDrag < -50f) {
                            viewModel.setAppDrawerVisible(true)
                        } else if (totalVerticalDrag > 50f) {
                            XenonAccessibilityService.openNotificationsOrRequestAccess(context)
                        }
                    }
                    totalVerticalDrag = 0f
                    claimedByPage = null
                },
                onDragCancel = {
                    totalVerticalDrag = 0f
                    claimedByPage = null
                }
            )
        }
    ) {
        if (blurBackdrop != null) {
            BlurBackdropLayer(state = blurBackdrop)
        }
        if (useLandscapeLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = dockAreaHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!hideAtAGlance) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(wholeScreenOffset)
                            .padding(horizontal = ExtraLargerPadding)
                            .onGloballyPositioned {
                                atAGlanceSectionPos = it.positionInRoot()
                                atAGlanceSectionWidth = it.size.width
                            }
                            .combinedClickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    dropDownOffset = atAGlanceSectionPos + Offset(100f, 100f)
                                    showAtAGlanceMenu = true
                                },
                                onClick = {}
                            )
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AtAGlance(
                                currentTime = currentTime,
                                currentDate = currentDate,
                                showClock = showClock,
                                clockSizeScale = clockSizeScale,
                                clockFont = clockFont,
                                calendarEvents = calendarEvents,
                                availableCalendars = availableCalendars,
                                isLandscape = true,
                                nextAlarm = nextAlarm,
                                timers = timers,
                                stopwatches = stopwatches,
                                weatherState = weatherState,
                                isWallpaperDark = wallpaperDarkIcons,
                                headerIsWallpaperDark = headerDarkIcons,
                                expanded = eventListShown,
                                pinModeActive = pinModeActive,
                                onExpandedChange = { if (!pinModeActive) isGlanceExpanded = it },
                                onOpenWeather = { viewModel.handleShortcutClick(LauncherViewModel.ShortcutType.WEATHER) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    dropDownOffset = atAGlanceSectionPos + Offset(100f, 100f)
                                    showAtAGlanceMenu = true
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        if (pinModeActive || eventListShown) {
                            val pinButtonAlpha = if (pinModeActive || glanceKeepsNotifications) 1f else {
                                ((glanceExpandProgress - 0.85f) / 0.15f).coerceIn(0f, 1f)
                            }
                            PinEventListButton(
                                pinned = pinModeActive,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePinEventList()
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(horizontal = ExtraLargerPadding, vertical = 8.dp)
                                    .graphicsLayer { alpha = pinButtonAlpha }
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                ) {
                    NotificationContent(
                        stateKey = stateKey,
                        label = "notification_content_landscape",
                        listState = landscapeListState,
                        notificationCount = notificationCount,
                        notifications = notifications,
                        indicatorType = indicatorType,
                        messageType = messageType,
                        baseColor = baseColor,
                        groupedNotifications = groupedNotifications,
                        mutedNotifications = mutedNotifications,
                        permanentNotifications = permanentNotifications,
                        appsByPackage = appsByPackage,
                        offsets = offsets,
                        replyingNotificationKey = replyingNotificationKey,
                        onReplyOpen = onReplyOpen,
                        onReplyBounds = onReplyBounds,
                        contentOffset = contentOffset,
                        overscrollConnection = hideKeyboardOnOverscroll,
                        onDismissNotification = onDismissNotification,
                        blurBackdrop = blurBackdrop,
                        fadeStartEdge = true,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )

                    AnimatedVisibility(
                        visible = notificationCount > 0,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut(animationSpec = tween(150)) +
                                shrinkVertically(animationSpec = tween(durationMillis = 200, delayMillis = 150))
                    ) {
                        NotificationTabs(
                            sortedAppPackages = effectiveTabs,
                            groupedNotifications = effectiveGroups,
                            mutedNotifications = if (showMuteNotifications) mutedNotifications else emptyList(),
                            permanentNotifications = if (showPermanentNotifications) permanentNotifications else emptyList(),
                            selectedPackage = selectedPackage,
                            apps = apps,
                            viewModel = viewModel,
                            onDismissAllNotifications = onDismissAllNotifications,
                            onPackageSelected = { selectedPackage = it },
                            deleteButtonBounds = deleteButtonBounds,
                            onDeleteButtonBoundsChanged = { deleteButtonBounds.value = it },
                            modifier = wholeScreenOffset
                        )
                    }
                }
            }
        } else {
            // Portrait Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = dockAreaHeight),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!hideAtAGlance) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                when {
                                    eventListShown || pinModeActive ->
                                        Modifier.weight(portraitLauncherWeight)
                                    !glanceCollapsedFits ->
                                        Modifier.height(glanceCollapsedHeight + glanceTopPadding)

                                    else -> Modifier.weight(portraitLauncherWeight)
                                }
                            )
                            .zIndex(1f)
                            .then(wholeScreenOffset)
                            .padding(horizontal = ExtraLargerPadding)
                            .padding(top = LargestPadding)
                            .onGloballyPositioned { atAGlanceSectionPos = it.positionInRoot() }
                    ) {
                        var lastTapAt by remember { mutableLongStateOf(0L) }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        dropDownOffset = atAGlanceSectionPos + Offset(100f, 100f)
                                        showAtAGlanceMenu = true
                                    },
                                    onClick = {
                                        if (eventListShown && selectedPackage == null) {
                                            val now = SystemClock.elapsedRealtime()
                                            if (now - lastTapAt <= DOUBLE_TAP_TIMEOUT_MS) {
                                                lastTapAt = 0L
                                                XenonAccessibilityService
                                                    .lockScreenOrRequestAccess(context)
                                            } else {
                                                lastTapAt = now
                                            }
                                        }
                                    }
                                ),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.Top
                        ) {
                            AtAGlance(
                                currentTime = currentTime,
                                currentDate = currentDate,
                                showClock = showClock,
                                clockSizeScale = clockSizeScale,
                                clockFont = clockFont,
                                calendarEvents = calendarEvents,
                                availableCalendars = availableCalendars,
                                isLandscape = false,
                                nextAlarm = nextAlarm,
                                timers = timers,
                                stopwatches = stopwatches,
                                weatherState = weatherState,
                                isWallpaperDark = wallpaperDarkIcons,
                                headerIsWallpaperDark = headerDarkIcons,
                                expanded = eventListShown,
                                pinModeActive = pinModeActive,
                                eventListState = portraitEventListState,
                                onOpenWeather = { viewModel.handleShortcutClick(LauncherViewModel.ShortcutType.WEATHER) },
                                onExpandedChange = { expanding ->
                                    if (!pinModeActive) {
                                        isGlanceExpanded = expanding
                                        if (expanding && glanceHidesNotifications) {
                                            selectedPackage = null
                                        }
                                    }
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    dropDownOffset = atAGlanceSectionPos + Offset(100f, 100f)
                                    showAtAGlanceMenu = true
                                },
                            )
                        }

                        if (pinModeActive || eventListShown) {
                            val pinButtonAlpha = if (pinModeActive || glanceKeepsNotifications) 1f else {
                                ((glanceExpandProgress - 0.85f) / 0.15f).coerceIn(0f, 1f)
                            }
                            PinEventListButton(
                                pinned = pinEventList,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePinEventList()
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(y = portraitPinButtonNudge)
                                    .graphicsLayer { alpha = pinButtonAlpha }
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(notifColumnWeight)
                        .clipToBounds()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer { alpha = notificationContentAlpha }
                    ) {
                        if (!listHasNoRoom) {
                            NotificationContent(
                                stateKey = stateKey,
                                label = "notification_content_portrait",
                                listState = portraitListState,
                                notificationCount = notificationCount,
                                notifications = notifications,
                                indicatorType = indicatorType,
                                messageType = messageType,
                                baseColor = baseColor,
                                groupedNotifications = groupedNotifications,
                                mutedNotifications = mutedNotifications,
                                permanentNotifications = permanentNotifications,
                                appsByPackage = appsByPackage,
                                offsets = offsets,
                                replyingNotificationKey = replyingNotificationKey,
                                onReplyOpen = onReplyOpen,
                                onReplyBounds = onReplyBounds,
                                contentOffset = contentOffset,
                                overscrollConnection = hideKeyboardOnOverscroll,
                                onDismissNotification = onDismissNotification,
                                hazeState = if (blurSetting) hazeState else null,
                                blurBackdrop = blurBackdrop,
                                blurAlpha = { notificationContentAlpha },
                                topContentReserve = portraitPinButtonTopReserve,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = notificationCount > 0,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut(animationSpec = tween(150)) +
                                shrinkVertically(animationSpec = tween(durationMillis = 200, delayMillis = 150))
                    ) {
                        NotificationTabs(
                            sortedAppPackages = effectiveTabs,
                            groupedNotifications = effectiveGroups,
                            mutedNotifications = if (showMuteNotifications) mutedNotifications else emptyList(),
                            permanentNotifications = if (showPermanentNotifications) permanentNotifications else emptyList(),
                            selectedPackage = selectedPackage,
                            apps = apps,
                            viewModel = viewModel,
                            onDismissAllNotifications = onDismissAllNotifications,
                            onPackageSelected = { selectedPackage = it },
                            deleteButtonBounds = deleteButtonBounds,
                            onDeleteButtonBoundsChanged = { deleteButtonBounds.value = it },
                            modifier = wholeScreenOffset.then(
                                Modifier.graphicsLayer {
                                    alpha = tabStripAlpha
                                }
                            )
                        )
                    }
                }
            }
        }

        // Dropdown menus
        if (showAtAGlanceMenu) {
            val selectWallpaperLabel = stringResource(string.select_wallpaper)
            XenonDropDown(
                expanded = true,
                onDismissRequest = { showAtAGlanceMenu = false },
                items = listOf(
                    MenuItem(
                        text = stringResource(string.wallpaper),
                        onClick = {
                            val intent = Intent(Intent.ACTION_SET_WALLPAPER)
                            context.startActivity(Intent.createChooser(intent, selectWallpaperLabel))
                        },
                        leadingIcon = { Icon(Icons.Rounded.Wallpaper, null) }
                    ),
                    MenuItem(
                        text = stringResource(string.settings),
                        onClick = { onOpenSettings() },
                        leadingIcon = { Icon(Icons.Rounded.Settings, null) }
                    ),
                    MenuItem(
                        text = stringResource(string.at_a_glance_settings),
                        onClick = { viewModel.setShowCalendarSelectionDialog(true) },
                        leadingIcon = { Icon(Icons.Rounded.CalendarToday, null) }
                    )
                ),
                hazeState = if (blurSetting) hazeState else null,
                anchorPos = dropDownOffset,
                alignment = Alignment.Center,
                mainContextFont = mainFontFamily
            )
        }

        if (showPageMenu) {
            val selectWallpaperLabel = stringResource(string.select_wallpaper)
            XenonDropDown(
                expanded = true,
                onDismissRequest = { showPageMenu = false },
                items = listOf(
                    MenuItem(
                        text = stringResource(string.wallpaper),
                        onClick = {
                            val intent = Intent(Intent.ACTION_SET_WALLPAPER)
                            context.startActivity(Intent.createChooser(intent, selectWallpaperLabel))
                        },
                        leadingIcon = { Icon(Icons.Rounded.Wallpaper, null) }
                    ),
                    MenuItem(
                        text = stringResource(string.settings),
                        onClick = { onOpenSettings() },
                        leadingIcon = { Icon(Icons.Rounded.Settings, null) }
                    ),
                    MenuItem(
                        text = stringResource(string.notification_manager),
                        onClick = { viewModel.setShowNotificationManagerDialog(true) },
                        leadingIcon = { Icon(Icons.Rounded.NotificationsActive, null) }
                    )
                ),
                hazeState = if (blurSetting) hazeState else null,
                anchorPos = dropDownOffset,
                alignment = Alignment.Center,
                mainContextFont = mainFontFamily
            )
        }
    }
}

@Composable
private fun NotificationContent(
    modifier: Modifier = Modifier,
    contentOffset: Modifier,
    stateKey: String,
    label: String,
    listState: LazyListState,
    notificationCount: Int,
    notifications: List<LauncherNotification>,
    indicatorType: Int,
    messageType: Int,
    baseColor: Color,
    groupedNotifications: Map<String, List<LauncherNotification>>,
    mutedNotifications: List<LauncherNotification>,
    permanentNotifications: List<LauncherNotification>,
    appsByPackage: Map<String, AppInfo>,
    offsets: SnapshotStateMap<String, Float>,
    replyingNotificationKey: String?,
    onReplyOpen: (String?) -> Unit,
    onReplyBounds: (Rect) -> Unit,
    overscrollConnection: NestedScrollConnection,
    onDismissNotification: (String) -> Unit,
    hazeState: HazeState? = null,
    blurBackdrop: BlurBackdrop? = null,
    topContentReserve: Dp = 0.dp,
    blurAlpha: () -> Float = { 1f },
    fadeStartEdge: Boolean = false,
) {
    val context = LocalContext.current

    AnimatedContent(
        targetState = stateKey,
        transitionSpec = {
            (fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.98f, animationSpec = tween(150)))
                .togetherWith(fadeOut(animationSpec = tween(80)))
                .using(null)
        },
        contentAlignment = Alignment.TopStart,
        label = label,
        modifier = modifier
    ) { targetState ->
        val visibility = transition.animateFloat(
            transitionSpec = {
                tween(if (this.targetState == EnterExitState.Visible) 150 else 80)
            },
            label = "blurVisibility"
        ) { if (it == EnterExitState.Visible) 1f else 0f }
        val contentBlurAlpha = { blurAlpha() * visibility.value }

        when {
            targetState == "empty" -> {
                EmptyNotificationsState(
                    indicatorType = indicatorType,
                    messageType = messageType,
                    baseColor = baseColor,
                    hazeState = hazeState
                )
            }
            targetState == "summary" -> {
                NotificationSummaryState(
                    notifications = notifications,
                    notificationCount = notificationCount,
                    baseColor = baseColor,
                    hazeState = hazeState
                )
            }
            targetState == "muted" || targetState == "permanent" -> {
                val list = if (targetState == "muted") mutedNotifications else permanentNotifications
                NotificationLazyList(listState, contentOffset, overscrollConnection, topContentReserve, blurBackdrop, contentBlurAlpha, fadeStartEdge) {
                    itemsIndexed(list, key = { _, it -> it.key }) { index, notification ->
                        val appColor = rememberAppColor(appsByPackage[notification.packageName])

                        NotificationItem(
                            notification = notification,
                            appColor = appColor,
                            isFirst = index == 0,
                            isLast = index == list.size - 1,
                            offsetAbove = 0f,
                            offsetBelow = 0f,
                            replyingNotificationKey = replyingNotificationKey,
                            onReplyOpen = onReplyOpen,
                            onReplyBoundsChanged = onReplyBounds,
                            onOffsetChanged = { offsets[notification.key] = it },
                            modifier = notificationItemAnimation(),
                            blurBackdrop = blurBackdrop,
                            onOpen = { sendContentIntent(context, notification) },
                            onDismiss = { onDismissNotification(notification.key) },
                            forceRounded = true
                        )
                    }
                }
            }
            targetState == "all" -> {
                val allNotificationsList = groupedNotifications["__ALL__"] ?: emptyList()
                val groupedByApp = remember(allNotificationsList) {
                    val map = linkedMapOf<String, MutableList<LauncherNotification>>()
                    for (notification in allNotificationsList) {
                        map.getOrPut(notification.packageName) { mutableListOf() }.add(notification)
                    }
                    map.values.toList()
                }

                NotificationLazyList(listState, contentOffset, overscrollConnection, topContentReserve, blurBackdrop, contentBlurAlpha, fadeStartEdge) {
                    groupedByApp.forEachIndexed { groupIndex, notificationsInGroup ->
                        itemsIndexed(notificationsInGroup, key = { _, it -> it.key }) { indexInGroup, notification ->
                            val isFirst = indexInGroup == 0
                            val isLast = indexInGroup == notificationsInGroup.size - 1
                            val isLastGroup = groupIndex == groupedByApp.size - 1
                            val offsetAbove = if (indexInGroup > 0) offsets[notificationsInGroup[indexInGroup - 1].key] ?: 0f else 0f
                            val offsetBelow = if (indexInGroup < notificationsInGroup.size - 1) offsets[notificationsInGroup[indexInGroup + 1].key] ?: 0f else 0f
                            val appColor = rememberAppColor(appsByPackage[notification.packageName])

                            NotificationItem(
                                notification = notification,
                                appColor = appColor,
                                isFirst = isFirst,
                                isLast = isLast,
                                offsetAbove = offsetAbove,
                                offsetBelow = offsetBelow,
                                replyingNotificationKey = replyingNotificationKey,
                                onReplyOpen = onReplyOpen,
                                onReplyBoundsChanged = onReplyBounds,
                                onOffsetChanged = { offsets[notification.key] = it },
                                modifier = notificationItemAnimation().then(
                                    if (isLast && !isLastGroup) Modifier.padding(bottom = SmallerPadding) else Modifier
                                ),
                                blurBackdrop = blurBackdrop,
                                onOpen = { sendContentIntent(context, notification) },
                                onDismiss = { onDismissNotification(notification.key) }
                            )
                        }
                    }
                }
            }
            targetState.startsWith("details|") -> {
                val pkg = targetState.substringAfter("|")
                val appColor = rememberAppColor(appsByPackage[pkg])
                val notificationsInGroup = remember(groupedNotifications, pkg) {
                    groupedNotifications[pkg]?.reversed() ?: emptyList()
                }

                NotificationLazyList(listState, contentOffset, overscrollConnection, topContentReserve, blurBackdrop, contentBlurAlpha, fadeStartEdge) {
                    itemsIndexed(notificationsInGroup, key = { _, it -> it.key }) { index, notification ->
                        val offsetAbove = if (index > 0) offsets[notificationsInGroup[index - 1].key] ?: 0f else 0f
                        val offsetBelow = if (index < notificationsInGroup.size - 1) offsets[notificationsInGroup[index + 1].key] ?: 0f else 0f

                        NotificationItem(
                            notification = notification,
                            appColor = appColor,
                            isFirst = index == 0,
                            isLast = index == notificationsInGroup.size - 1,
                            offsetAbove = offsetAbove,
                            offsetBelow = offsetBelow,
                            replyingNotificationKey = replyingNotificationKey,
                            onReplyOpen = onReplyOpen,
                            onReplyBoundsChanged = onReplyBounds,
                            onOffsetChanged = { offsets[notification.key] = it },
                            modifier = notificationItemAnimation(),
                            blurBackdrop = blurBackdrop,
                            onOpen = { sendContentIntent(context, notification) },
                            onDismiss = { onDismissNotification(notification.key) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationLazyList(
    listState: LazyListState,
    modifier: Modifier,
    overscrollConnection: NestedScrollConnection,
    topReserve: Dp = 0.dp,
    blurBackdrop: BlurBackdrop? = null,
    blurAlpha: () -> Float = { 1f },
    fadeStartEdge: Boolean = false,
    content: LazyListScope.() -> Unit
) {
    val edgeFade = LargestSpacing
    val blurArea = rememberBlurArea(blurBackdrop, edgeFade, blurAlpha)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(modifier),
        verticalArrangement = Arrangement.Bottom
    ) {
        if (topReserve > 0.dp) {
            Spacer(modifier = Modifier.height(topReserve / 2 + 4.dp))
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomStart,
        ) {
            CompositionLocalProvider(LocalBlurArea provides blurArea) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .nestedScroll(overscrollConnection)
                        .blurAreaBounds(blurArea)
                        .verticalEdgeFade(edgeFade)
                        .then(if (fadeStartEdge) Modifier.startEdgeFade(edgeFade) else Modifier)
                        .drawVerticalScrollbar(listState, MaterialTheme.colorScheme.primary),
                    overscrollEffect = rememberStretchOverscroll(),
                    verticalArrangement = Arrangement.spacedBy(SmallerSpacer, Alignment.Bottom),
                    contentPadding = PaddingValues(top = LargestPadding, bottom = LargestPadding),
                    content = content
                )
            }
        }
    }
}

private fun LazyItemScope.notificationItemAnimation(): Modifier = Modifier.animateItem(
    fadeInSpec = tween(durationMillis = 120),
    placementSpec = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh
    ),
    fadeOutSpec = tween(durationMillis = 120)
)

private fun Modifier.verticalEdgeFade(fade: Dp): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val fadeHeight = fade.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                fadeHeight / size.height to Color.Black
            ),
            blendMode = BlendMode.DstIn
        )
        drawRect(
            brush = Brush.verticalGradient(
                (size.height - fadeHeight) / size.height to Color.Black,
                1f to Color.Transparent
            ),
            blendMode = BlendMode.DstIn
        )
    }

private fun Modifier.startEdgeFade(fade: Dp): Modifier = drawWithContent {
    drawContent()
    val fadeWidth = fade.toPx()
    val rtl = layoutDirection == LayoutDirection.Rtl
    val edge = if (rtl) size.width else 0f
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, Color.Black),
            startX = edge,
            endX = if (rtl) edge - fadeWidth else fadeWidth
        ),
        blendMode = BlendMode.DstIn
    )
}

private fun Modifier.retainGlyph(hazeState: HazeState?): Modifier =
    if (hazeState == null) this else this.hazeSource(hazeState)

private fun notificationGlyphShadow(): Shadow = Shadow(
    color = GlyphShadowColor,
    offset = Offset(0f, 1f),
    blurRadius = 6f
)

private val GlyphShadowColor = Color.Black.copy(alpha = 0.5f)

@Composable
private fun IconWithGlyphShadow(
    imageVector: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    blur: Dp = 3.dp,
) {
    val haloFilter = remember { ColorFilter.tint(GlyphShadowColor, BlendMode.SrcIn) }
    Box(contentAlignment = Alignment.Center) {
        GLYPH_SHADOW_OFFSETS.forEach { (x, y) ->
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = modifier
                    .offset(x = x, y = y)
                    .graphicsLayer {
                        colorFilter = haloFilter
                        renderEffect = BlurEffect(blur.toPx(), blur.toPx())
                    }
            )
        }
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
    }
}

private val GLYPH_SHADOW_OFFSETS = listOf(0.dp to 1.dp, 1.dp to 1.dp)

@Composable
private fun EmptyNotificationsState(
    indicatorType: Int,
    messageType: Int,
    baseColor: Color,
    hazeState: HazeState? = null
) {
    val glyphShadow = remember { notificationGlyphShadow() }
    val emptyIcon = when (indicatorType) {
        1 -> Icons.Rounded.Check
        2 -> Icons.Rounded.EmojiEvents
        else -> null
    }
    val emptyMessage = when (messageType) {
        1 -> stringResource(string.notification_message_no_notification)
        2 -> stringResource(string.notification_message_up_to_date)
        else -> ""
    }
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .retainGlyph(hazeState),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LargeMediumSpacer)
        ) {
            if (emptyIcon != null) {
                IconWithGlyphShadow(
                    imageVector = emptyIcon,
                    tint = baseColor,
                    modifier = Modifier.size(HugerSpacing)
                )
            }
            if (emptyMessage.isNotEmpty()) {
                Text(
                    text = emptyMessage,
                    color = baseColor,
                    fontSize = 18.sp,
                    fontFamily = mainFontFamily,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    style = TextStyle(shadow = glyphShadow),
                    modifier = Modifier.basicMarquee()
                )
            }
        }
    }
}

@Composable
private fun NotificationSummaryState(
    notifications: List<LauncherNotification>,
    notificationCount: Int,
    baseColor: Color,
    hazeState: HazeState? = null
) {
    val allMuted = remember(notifications) {
        notifications.isNotEmpty() && notifications.all { it.isMuted }
    }
    val glyphShadow = remember { notificationGlyphShadow() }
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .retainGlyph(hazeState),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LargeMediumSpacer)
        ) {
            IconWithGlyphShadow(
                imageVector = if (allMuted) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                tint = baseColor,
                modifier = Modifier.size(HugerSpacing)
            )
            Text(
                text = if (allMuted) stringResource(string.notification_message_no_notification) else pluralStringResource(com.xenonware.launcher.R.plurals.notification_count, notificationCount, notificationCount),
                color = baseColor,
                fontSize = 18.sp,
                fontFamily = mainFontFamily,
                fontWeight = FontWeight.Medium,
                style = TextStyle(shadow = glyphShadow)
            )
        }
    }
}

private fun sendContentIntent(
    context: android.content.Context,
    notification: LauncherNotification
) {
    val intent = notification.contentIntent ?: return

    val options = if (Build.VERSION.SDK_INT >= 34) {
        @Suppress("DEPRECATION")
        ActivityOptions.makeBasic().apply {
            pendingIntentBackgroundActivityStartMode =
                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
        }
    } else {
        null
    }

    try {
        intent.send(context, 0, null, null, null, null, options?.toBundle())
    } catch (_: Exception) {
        try { intent.send() } catch (_: Exception) {}
    }
}

fun Modifier.drawVerticalScrollbar(
    state: LazyListState,
    color: Color
): Modifier = drawWithContent {
    drawContent()
    val layoutInfo = state.layoutInfo
    val viewportHeight = layoutInfo.viewportSize.height.toFloat()
    if (layoutInfo.totalItemsCount == 0 || viewportHeight <= 0) return@drawWithContent

    val items = layoutInfo.visibleItemsInfo
    if (items.isEmpty()) return@drawWithContent

    val totalItems = layoutInfo.totalItemsCount.toFloat()
    val visibleItems = items.size.toFloat()

    val scrollbarHeight = (visibleItems / totalItems) * viewportHeight
    val scrollbarOffset = (state.firstVisibleItemIndex.toFloat() / totalItems) * viewportHeight

    if (scrollbarHeight < viewportHeight) {
        drawRoundRect(
            color = color.copy(alpha = 0.5f),
            topLeft = Offset(size.width - MediumSpacing.toPx(), scrollbarOffset + SmallSpacing.toPx()),
            size = Size(SmallSpacing.toPx(), (scrollbarHeight - MediumSpacing.toPx()).coerceAtLeast(LargestPadding.toPx())),
            cornerRadius = CornerRadius(SmallerCornerRadius.toPx())
        )
    }
}

@Composable
private fun FadingMarqueeText(
    text: String,
    fontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Normal
) {
    val textMeasurer = rememberTextMeasurer()
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = mainFontFamily
    )
    val textWidth = remember(text, textStyle) {
        textMeasurer.measure(text, textStyle, maxLines = 1).size.width
    }
    var containerWidthPx by remember { mutableIntStateOf(0) }
    val needsMarquee = containerWidthPx in 1..<textWidth

    var isScrolling by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    LaunchedEffect(text, textWidth, containerWidthPx, needsMarquee) {
        isScrolling = false
        if (!needsMarquee) return@LaunchedEffect
        val velocityPx = with(density) { BiggerSpacing.toPx() }
        val scrollDistance = textWidth + containerWidthPx / 3f
        val scrollDuration = (scrollDistance / velocityPx * 1000).toLong()
        while (true) {
            isScrolling = false
            delay(1200.milliseconds)
            isScrolling = true
            delay(scrollDuration.milliseconds)
        }
    }

    val startFadeAlpha by animateFloatAsState(
        targetValue = if (isScrolling) 1f else 0f,
        animationSpec = tween(150),
        label = "marqueeStartFade"
    )
    val endFadeAlpha by animateFloatAsState(
        targetValue = if (needsMarquee) 1f else 0f,
        animationSpec = tween(150),
        label = "marqueeEndFade"
    )

    Text(
        text = text,
        style = textStyle,
        color = color,
        maxLines = 1,
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { containerWidthPx = it.size.width }
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                if (!needsMarquee) return@drawWithContent
                val fadeWidth = BiggestSpacing.toPx()
                // Start Fade (Left)
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.Black.copy(alpha = 1f - startFadeAlpha),
                        fadeWidth / size.width to Color.Black,
                        1f to Color.Black
                    ),
                    blendMode = BlendMode.DstIn
                )
                // End Fade (Right)
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.Black,
                        (size.width - fadeWidth * endFadeAlpha) / size.width to Color.Black,
                        1f to Color.Transparent
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
            .basicMarquee(iterations = Int.MAX_VALUE, repeatDelayMillis = 1200)
    )
}

private enum class WeatherViewMode { NOW, TODAY }

// Weather icons are resolved by rememberWeatherIconRes in weather/icons/WeatherIconComposable.kt,
// which picks Overcast artwork when the rebuild is on and the stock wi_* set otherwise.

@Composable
private fun rememberWeatherLine(weatherState: WeatherState, mode: WeatherViewMode): Pair<String, String> {
    val todayLabel = stringResource(string.today)
    val currentLocale = LocalConfiguration.current.locales[0]
    val nowLabel = stringResource(string.now)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(currentLocale) else it.toString() }

    val conditionText = if (mode == WeatherViewMode.TODAY) {
        weatherState.dailyCondition ?: weatherState.condition
    } else {
        weatherState.condition
    }

    return remember(weatherState, mode, todayLabel, nowLabel, conditionText) {
        val tempText = if (mode == WeatherViewMode.TODAY) {
            if (weatherState.maxTemp != null && weatherState.minTemp != null) {
                "$todayLabel ${weatherState.maxTemp.replace("+", "")}/${weatherState.minTemp.replace("+", "")}"
            } else {
                weatherState.temperature.replace("+", "")
            }
        } else {
            "$nowLabel ${weatherState.temperature.replace("+", "")}"
        }
        conditionText to tempText
    }
}

private val WeatherOpenButtonSize = 32.dp

/** Opens the weather app: a small tonal circle with a chevron, at the end of the weather row. */
@Composable
private fun WeatherOpenButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.Unspecified,
) {
    val colorScheme = MaterialTheme.colorScheme
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier.size(WeatherOpenButtonSize),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = colorScheme.surfaceContainerHighest.copy(alpha = 0.9f),
            contentColor = if (contentColor == Color.Unspecified) colorScheme.onSurface else contentColor
        )
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = stringResource(string.weather),
            modifier = Modifier.size(ExtraLargeSpacing)
        )
    }
}

@Composable
private fun WeatherBlock(
    modifier: Modifier = Modifier,
    weatherState: WeatherState,
    mode: WeatherViewMode,
    isDay: Boolean,
    titleFontSize: TextUnit,
    subtitleFontSize: TextUnit,
    baseColor: Color,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val (conditionText, tempText) = rememberWeatherLine(weatherState, mode)
    val weatherIsDay = mode == WeatherViewMode.TODAY || isDay

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        WeatherIcon(
            condition = conditionText,
            isDay = weatherIsDay,
            iconUri = weatherState.iconUri,
            iconTintable = weatherState.iconTintable,
            tintColor = baseColor,
            modifier = Modifier.size(BigSpacing),
        )

        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            FadingMarqueeText(
                text = tempText,
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold,
                color = baseColor
            )
            FadingMarqueeText(
                text = conditionText,
                fontSize = subtitleFontSize,
                color = baseColor.copy(alpha = 0.7f)
            )
        }

        trailingContent?.invoke()
    }
}

@Composable
fun AtAGlance(
    modifier: Modifier = Modifier,
    currentTime: String,
    currentDate: String,
    showClock: Boolean,
    clockSizeScale: Float = 1f,
    clockFont: ClockFont = ClockFont.MAIN,
    calendarEvents: List<CalendarEvent>,
    availableCalendars: List<CalendarInfo>,
    isLandscape: Boolean,
    nextAlarm: AlarmManager.AlarmClockInfo?,
    timers: List<LauncherNotification>,
    stopwatches: List<LauncherNotification>,
    weatherState: WeatherState,
    isWallpaperDark: Boolean = false,
    headerIsWallpaperDark: Boolean = isWallpaperDark,
    onLongClick: (() -> Unit)? = null,
    onOpenWeather: (() -> Unit)? = null,
    expanded: Boolean = false,
    pinModeActive: Boolean = false,
    eventListState: LazyListState = rememberLazyListState(),
    onExpandedChange: (Boolean) -> Unit = {},
) {
    val headerColor = if (headerIsWallpaperDark) Color.Black else Color.White
    val clockScale = sanitizeClockSizeScale(clockSizeScale)
    val dateFontSize = if (isLandscape) 18.sp else 16.sp

    val dateLineHeight = with(LocalDensity.current) { dateFontSize.toDp() }
    val eventTitleFontSize = if (isLandscape) 32.sp else 24.sp
    val subtitleFontSize = if (isLandscape) 16.sp else 14.sp
    val spacing = if (isLandscape) MediumSpacing else SmallSpacing

    val pageHeight = if (isLandscape) 80.dp else 60.dp

    val pagerState = rememberPagerState { calendarEvents.size + 1 }
    val scope = rememberCoroutineScope()

    var weatherViewMode by remember { mutableStateOf(WeatherViewMode.TODAY) }

    val isDay = remember(currentTime) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        hour in 6..18
    }

    var totalDrag by remember { mutableFloatStateOf(0f) }
    var dragTriggered by remember { mutableStateOf(false) }
    val swipeThreshold = with(LocalDensity.current) { ExtraLargerSpacing.toPx() }
    val haptic = LocalHapticFeedback.current

    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormatter = remember(is24Hour) {
        val locale = Locale.getDefault()
        if (is24Hour) {
            if (locale.language == "de") {
                SimpleDateFormat("HH:mm'Uhr'", locale)
            } else {
                SimpleDateFormat("HH:mm", locale)
            }
        } else {
            SimpleDateFormat("h:mm a", locale)
        }
    }

    val expandProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "glanceRowLift"
    )

    val density = LocalDensity.current
    var clockRowHeightPx by remember(density) {
        mutableIntStateOf(with(density) { dateLineHeight.toPx().roundToInt() })
    }
    var compactContentHeightPx by remember(density) {
        mutableIntStateOf(with(density) { pageHeight.toPx().roundToInt() })
    }
    var collapsedHeightPx by remember(density) { mutableIntStateOf(0) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (expanded || calendarEvents.size + 1 <= 1) {
                    Modifier
                } else {
                    Modifier.pointerInput(calendarEvents.size + 1) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                totalDrag = 0f
                                dragTriggered = false
                            },
                            onVerticalDrag = { _, dragAmount ->
                                if (dragTriggered) return@detectVerticalDragGestures
                                totalDrag += dragAmount
                                if (abs(totalDrag) > swipeThreshold) {
                                    dragTriggered = true
                                    scope.launch {
                                        if (totalDrag < 0 && pagerState.currentPage < calendarEvents.size) {
                                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                        } else if (totalDrag > 0 && pagerState.currentPage > 0) {
                                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        val useUnpinnedPortraitLayout = !isLandscape && !pinModeActive
        val useLatchedRowLift = !useUnpinnedPortraitLayout
        var weatherBlockHeightPx by remember(density) {
            mutableIntStateOf(with(density) { pageHeight.toPx().roundToInt() })
        }
        var eventListenerHeightPx by remember(density) { mutableIntStateOf(0) }

        val currentHeightPx = with(density) { maxHeight.roundToPx() }
        SideEffect {
            if (useLatchedRowLift && !expanded && expandProgress == 0f &&
                collapsedHeightPx != currentHeightPx
            ) {
                collapsedHeightPx = currentHeightPx
            }
        }

        val settledHeight = with(density) {
            (if (collapsedHeightPx != 0) collapsedHeightPx else currentHeightPx).toDp()
        }
        val clockRowHeight = with(density) { clockRowHeightPx.toDp() }
        val compactContentHeight = with(density) { compactContentHeightPx.toDp() }
        val restingLift = ((settledHeight - (clockRowHeight + spacing + compactContentHeight)) / 2)
            .coerceAtLeast(0.dp)
        val rowLift = if (useLatchedRowLift) restingLift * (1f - expandProgress) else 0.dp

        Column(
            modifier = if (useUnpinnedPortraitLayout && !expanded) {
                Modifier.wrapContentHeight()
            } else {
                Modifier.fillMaxHeight()
            },
            verticalArrangement = if (useUnpinnedPortraitLayout) {
                Arrangement.spacedBy(spacing)
            } else {
                Arrangement.Top
            }
        ) {
            if (rowLift > 0.dp) {
                Spacer(modifier = Modifier.height(rowLift))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { clockRowHeightPx = it.height },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (showClock) {
                        Text(
                            text = currentTime,
                            fontSize = dateFontSize * clockScale,
                            fontFamily = clockFont.family(),
                            fontWeight = FontWeight.Bold,
                            color = headerColor.copy(alpha = 0.95f),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.alignByBaseline()
                        )
                        Text(
                            text = " · ",
                            fontSize = dateFontSize,
                            fontWeight = FontWeight.Medium,
                            color = headerColor.copy(alpha = 0.7f),
                            maxLines = 1,
                            modifier = Modifier.alignByBaseline()
                        )
                    }
                    Text(
                        text = currentDate,
                        fontSize = dateFontSize,
                        fontWeight = FontWeight.Medium,
                        color = headerColor.copy(alpha = 0.7f),
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline()
                    )
                }

                ChronoCluster(
                    timers = timers,
                    stopwatches = stopwatches,
                    nextAlarm = nextAlarm,
                    fontSize = dateFontSize,
                    // Same band as the rest of the header, not the body underneath it.
                    isWallpaperDark = headerIsWallpaperDark
                )
            }

            if (useLatchedRowLift) {
                Spacer(modifier = Modifier.height(spacing))
            }

            AnimatedContent(
                targetState = expanded,
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "glanceContent",
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (expanded) Modifier.weight(1f) else Modifier)
            ) { showList ->
                if (showList) {
                    GlanceEventList(
                        modifier = Modifier.onSizeChanged { eventListenerHeightPx = it.height },
                        calendarEvents = calendarEvents,
                        availableCalendars = availableCalendars,
                        weatherState = weatherState,
                        timeFormatter = timeFormatter,
                        baseColor = headerColor,
                        titleFontSize = dateFontSize,
                        subtitleFontSize = subtitleFontSize,
                        onPick = { page ->
                            scope.launch { pagerState.scrollToPage(page) }
                            onExpandedChange(false)
                        },
                        openEventsDirectly = pinModeActive,
                        listState = eventListState,
                        weatherViewMode = weatherViewMode,
                        onWeatherViewModeChange = { weatherViewMode = it },
                        onOpenWeather = onOpenWeather,
                        isDay = isDay
                    )
                } else {
                    if (calendarEvents.isEmpty()) {
                        WeatherBlock(
                            weatherState = weatherState,
                            mode = weatherViewMode,
                            isDay = isDay,
                            titleFontSize = eventTitleFontSize,
                            subtitleFontSize = subtitleFontSize,
                            baseColor = headerColor,
                            modifier = Modifier.onSizeChanged {
                                weatherBlockHeightPx = it.height
                                compactContentHeightPx = it.height
                            },
                            trailingContent = {
                                onOpenWeather?.let { openWeather ->
                                    WeatherOpenButton(onClick = openWeather, contentColor = headerColor)
                                }
                            }
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onSizeChanged { compactContentHeightPx = it.height }
                        ) {
                            VerticalPager(
                                state = pagerState,
                                userScrollEnabled = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(pageHeight)
                                    .verticalEdgeFade(MediumSpacing),
                                horizontalAlignment = Alignment.Start
                            ) { index ->
                                if (index == 0) {
                                    // WEATHER PAGE
                                    AnimatedContent(
                                        targetState = weatherViewMode,
                                        transitionSpec = {
                                            fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
                                        },
                                        label = "weatherFade"
                                    ) { mode ->
                                        WeatherBlock(
                                            weatherState = weatherState,
                                            mode = mode,
                                            isDay = isDay,
                                            titleFontSize = eventTitleFontSize,
                                            subtitleFontSize = subtitleFontSize,
                                            baseColor = headerColor,
                                            modifier = Modifier
                                                .onSizeChanged { weatherBlockHeightPx = it.height }
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null,
                                                    onClick = {
                                                        weatherViewMode = if (weatherViewMode == WeatherViewMode.NOW) WeatherViewMode.TODAY else WeatherViewMode.NOW
                                                    }
                                                ),
                                            trailingContent = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(SmallSpacing)
                                                ) {
                                                    onOpenWeather?.let { openWeather ->
                                                        WeatherOpenButton(onClick = openWeather, contentColor = headerColor)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                } else {
                                    val event = calendarEvents[index - 1]
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(LargeMediumSpacing),
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .combinedClickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onLongClick = {
                                                    onLongClick?.invoke()
                                                },
                                                onClick = {
                                                    try {
                                                        val uri = ContentUris.withAppendedId(
                                                            CalendarContract.Events.CONTENT_URI,
                                                            event.id
                                                        )
                                                        val intent = Intent(Intent.ACTION_VIEW).setData(uri)
                                                        context.startActivity(intent)
                                                    } catch (_: Exception) {
                                                        val builder = CalendarContract.CONTENT_URI.buildUpon()
                                                            .appendPath("time")
                                                        ContentUris.appendId(builder, event.startTime)
                                                        val intent = Intent(Intent.ACTION_VIEW).setData(builder.build())
                                                        context.startActivity(intent)
                                                    }
                                                }
                                            )
                                    ) {
                                        val calInfo = availableCalendars.find { it.id == event.calendarId }
                                        val pillColor = if (event.color != null && event.color != 0) {
                                            Color(event.color)
                                        } else {
                                            calInfo?.color?.let { Color(it) } ?: headerColor.copy(alpha = 0.5f)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .width(MediumSpacing)
                                                .height(ExtraLargestSpacing)
                                                .shadow(elevation = SmallerElevation, shape = RoundedCornerShape(MassiveCornerRadius))
                                                .background(pillColor, RoundedCornerShape(MassiveCornerRadius))
                                        )

                                        Column(
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            FadingMarqueeText(
                                                text = event.title,
                                                fontSize = eventTitleFontSize,
                                                fontWeight = FontWeight.Bold,
                                                color = headerColor
                                            )
                                            val todayLabel = stringResource(string.today)
                                            val tomorrowLabel = stringResource(string.tomorrow)
                                            val allDayLabel = stringResource(string.all_day)
                                            val timeText = remember(event, timeFormatter, todayLabel, tomorrowLabel, allDayLabel) {
                                                eventTimeText(event, timeFormatter, todayLabel, tomorrowLabel, allDayLabel)
                                            }
                                            Text(
                                                text = timeText,
                                                fontSize = subtitleFontSize,
                                                color = headerColor.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                }
                            }

                            if (calendarEvents.isNotEmpty()) {
                                val expand = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onExpandedChange(true)
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(SmallSpacing, Alignment.CenterVertically),
                                    modifier = Modifier
                                        .width(ExtraBiggerSpacing)
                                        .height(HugestSpacing + SmallSpacing)
                                        .pointerInput(Unit) {
                                            awaitEachGesture {
                                                awaitFirstDown(requireUnconsumed = false).consume()
                                            }
                                        }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowUp,
                                        contentDescription = stringResource(string.scroll_up),
                                        tint = if (pagerState.currentPage > 0) headerColor.copy(alpha = 0.5f) else headerColor.copy(alpha = 0.15f),
                                        modifier = Modifier
                                            .size(ExtraLargerSpacing)
                                            .combinedClickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onLongClick = expand
                                            ) {
                                                if (pagerState.currentPage > 0) {
                                                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                                                }
                                            }
                                    )
                                    Box(
                                        modifier = Modifier.combinedClickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onLongClick = expand,
                                            onClick = expand
                                        )
                                    ) {
                                        if (pagerState.currentPage == 0) {
                                            StatusCounters(
                                                notificationCount = 0,
                                                calendarEventCount = calendarEvents.size,
                                                calendarColor = headerColor.copy(alpha = 0.7f),
                                                calendarTextColor = if (headerIsWallpaperDark) Color.White else Color.Black,
                                                modifier = Modifier.padding(bottom = SmallPadding)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier.fillMaxWidth().padding(bottom = SmallPadding).height(ExtraLargeSpacing),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${pagerState.currentPage}/${calendarEvents.size}",
                                                    color = headerColor.copy(alpha = 0.5f),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = mainFontFamily
                                                )
                                            }
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = stringResource(string.scroll_down),
                                        tint = if (pagerState.currentPage < calendarEvents.size) headerColor.copy(alpha = 0.5f) else headerColor.copy(alpha = 0.15f),
                                        modifier = Modifier
                                            .size(ExtraLargerSpacing)
                                            .combinedClickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onLongClick = expand
                                            ) {
                                                if (pagerState.currentPage < calendarEvents.size) {
                                                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class CachedTabInfo(
    val app: AppInfo?,
    val iconBitmap: ImageBitmap?,
    val iconKey: String?,
    val notificationCount: Int,
    val appColor: Color,
    val contrastColor: Color,
    val isSelected: Boolean
)

@Composable
fun NotificationTabs(
    modifier: Modifier = Modifier,
    sortedAppPackages: List<String>,
    groupedNotifications: Map<String, List<LauncherNotification>>,
    mutedNotifications: List<LauncherNotification> = emptyList(),
    permanentNotifications: List<LauncherNotification> = emptyList(),
    selectedPackage: String?,
    apps: List<AppInfo>,
    viewModel: LauncherViewModel,
    onDismissAllNotifications: () -> Unit,
    onPackageSelected: (String?) -> Unit,
    deleteButtonBounds: State<Rect>,
    onDeleteButtonBoundsChanged: (Rect) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .blockHorizontalPagerSwipe()
    ) {
        val context = LocalContext.current
        val notificationDeleteSinglePress by viewModel.notificationDeleteSinglePress.collectAsState()
        val containerWidth = maxWidth
        val horizontalPadding = LargestPadding
        val availableWidth = containerWidth - (horizontalPadding * 2)

        val tabCount = sortedAppPackages.size
        val tabSpacing = SmallSpacing
        val maxVisible = 5
        val totalItems = tabCount + 1

        val isScrollable = totalItems > maxVisible

        val visibleCount = totalItems.coerceAtMost(maxVisible)
        val totalSpacing = tabSpacing * (visibleCount - 1)
        val targetItemWidth = ((availableWidth - totalSpacing) / visibleCount).coerceAtLeast(40.dp)

        val animatedItemWidth by animateDpAsState(
            targetValue = targetItemWidth,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "tab_item_width"
        )

        var displayedPackages by remember { mutableStateOf(sortedAppPackages) }
        val leavingPackages = remember { mutableStateMapOf<String, Boolean>() }
        val cachedTabInfo = remember { HashMap<String, CachedTabInfo>() }

        LaunchedEffect(sortedAppPackages) {
            val currentSet = sortedAppPackages.toSet()
            val special = listOf("__MUTED__", "__PERMANENT__")

            // 1. Mark removed tabs as leaving; forget tabs that came back.
            displayedPackages.forEach { pkg ->
                if (pkg in currentSet) {
                    leavingPackages.remove(pkg)
                } else if (leavingPackages[pkg] != true) {
                    leavingPackages[pkg] = true
                }
            }

            // 2. Start from the live order (special tabs are already last there) and put every
            val newDisplayed = sortedAppPackages.toMutableList()
            var anchor: String? = null
            for (pkg in displayedPackages) {
                if (pkg in currentSet) {
                    anchor = pkg
                    continue
                }
                val insertAt = if (pkg in special) {
                    val order = special.indexOf(pkg)
                    newDisplayed.indexOfFirst { it in special && special.indexOf(it) > order }
                        .takeIf { it >= 0 } ?: newDisplayed.size
                } else {
                    anchor?.let { newDisplayed.indexOf(it) + 1 } ?: 0
                }
                newDisplayed.add(insertAt, pkg)
                anchor = pkg
            }

            displayedPackages = newDisplayed
        }

        val scrollState = rememberScrollState()
        val view = LocalView.current
        val haptic = LocalHapticFeedback.current

        val blockPagerScroll = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput && abs(available.x) > abs(available.y)) {
                        view.parent?.requestDisallowInterceptTouchEvent(true)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    return if (source == NestedScrollSource.UserInput) Offset(x = available.x, y = 0f) else Offset.Zero
                }
            }
        }

        val deleteInteractionSource = remember { MutableInteractionSource() }
        val isDeletePressed by deleteInteractionSource.collectIsPressedAsState()
        val deleteCornerRadius by animateDpAsState(
            targetValue = if (isDeletePressed) SmallCornerRadius else LargeMediumCornerRadius,
            label = "delete_corner"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .nestedScroll(blockPagerScroll)
                    .then(
                        if (isScrollable) {
                            Modifier
                                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                                .drawWithContent {
                                    drawContent()
                                    val fadeWidth = LargestSpacing.toPx()
                                    val contentRight = size.width - animatedItemWidth.toPx()

                                    if (scrollState.value > 0.5f) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(Color.Transparent, Color.Black),
                                                startX = 0f, endX = fadeWidth
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                                    if (scrollState.maxValue > 0 && scrollState.value < scrollState.maxValue - 0.5f) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(Color.Black, Color.Transparent),
                                                startX = contentRight - fadeWidth, endX = contentRight
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                                }
                        } else {
                            Modifier
                        }
                    )
                    .horizontalScroll(scrollState, enabled = isScrollable)
                    .graphicsLayer {
                        shape = RoundedCornerShape(
                            topStart = deleteCornerRadius,
                            bottomStart = deleteCornerRadius,
                            topEnd = deleteCornerRadius,
                            bottomEnd = deleteCornerRadius
                        )
                        clip = true
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (pkg in displayedPackages) {
                    key(pkg) {
                        val isLeaving = leavingPackages[pkg] == true
                        val isVisible = !isLeaving

                        val tabWidth by animateDpAsState(
                            targetValue = if (isVisible) animatedItemWidth + tabSpacing else NoSpacing,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "tab_width_$pkg",
                            finishedListener = { finalWidth ->
                                if (isLeaving && finalWidth <= 0.5.dp) {
                                    leavingPackages.remove(pkg)
                                    cachedTabInfo.remove(pkg)
                                    displayedPackages = displayedPackages.filter { it != pkg }
                                }
                            }
                        )

                        if (tabWidth > 0.1.dp) {
                            Box(
                                modifier = Modifier
                                    .width(tabWidth)
                                    .graphicsLayer {
                                        alpha = (tabWidth / (animatedItemWidth + tabSpacing).coerceAtLeast(SmallestSpacing)).coerceIn(0f, 1f)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                val isMutedTab = pkg == "__MUTED__"
                                val isPermanentTab = pkg == "__PERMANENT__"
                                val isAllTab = pkg == "__ALL__"
                                val liveApp = remember(apps, pkg) {
                                    if (isMutedTab || isPermanentTab || isAllTab) null else apps.find { it.packageName == pkg }
                                }
                                val liveNotifications = when {
                                    isMutedTab -> mutedNotifications
                                    isPermanentTab -> permanentNotifications
                                    else -> groupedNotifications[pkg] ?: emptyList()
                                }
                                val liveLatestNotification = liveNotifications.firstOrNull()

                                val liveAppColor = when {
                                    isMutedTab -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    isPermanentTab -> MaterialTheme.colorScheme.primary
                                    isAllTab -> MaterialTheme.colorScheme.primary
                                    else -> rememberAppColor(liveApp)
                                }

                                val liveContrastColor = remember(liveAppColor) { ColorUtils.getContrastColor(liveAppColor) }
                                val isSelected = selectedPackage == pkg

                                val liveIconBitmap = remember(liveLatestNotification?.iconKey, liveLatestNotification?.icon, liveApp?.icon) {
                                    if (isMutedTab || isPermanentTab || isAllTab) return@remember null
                                    val drawable = liveLatestNotification?.icon ?: liveApp?.icon
                                    try {
                                        drawable?.toBitmap(width = 40, height = 40)?.asImageBitmap()
                                    } catch (_: Exception) {
                                        null
                                    }
                                }

                                if (liveNotifications.isNotEmpty() && (liveIconBitmap != null || isMutedTab || isPermanentTab || isAllTab)) {
                                    val iconKeyPrefix = when {
                                        isMutedTab -> "muted_tab"
                                        isPermanentTab -> "permanent_tab"
                                        isAllTab -> "all_tab"
                                        else -> liveLatestNotification?.iconKey
                                    }
                                    cachedTabInfo[pkg] = CachedTabInfo(
                                        app = liveApp,
                                        iconBitmap = liveIconBitmap,
                                        iconKey = iconKeyPrefix,
                                        notificationCount = liveNotifications.size,
                                        appColor = liveAppColor,
                                        contrastColor = liveContrastColor,
                                        isSelected = isSelected
                                    )
                                }

                                val cached = cachedTabInfo[pkg]

                                val appToUse = liveApp ?: cached?.app
                                val iconBitmapToUse = cached?.iconBitmap ?: liveIconBitmap
                                val iconKeyToUse = cached?.iconKey ?: when {
                                    isMutedTab -> "muted_tab"
                                    isPermanentTab -> "permanent_tab"
                                    isAllTab -> "all_tab"
                                    else -> liveLatestNotification?.iconKey
                                }
                                val countToUse = if (liveNotifications.isEmpty()) (cached?.notificationCount ?: 1) else liveNotifications.size
                                val appColorToUse = if (liveNotifications.isEmpty()) (cached?.appColor ?: liveAppColor) else liveAppColor
                                val contrastColorToUse = if (liveNotifications.isEmpty()) (cached?.contrastColor ?: liveContrastColor) else liveContrastColor
                                val isSelectedToUse = if (liveNotifications.isEmpty()) (cached?.isSelected ?: isSelected) else isSelected

                                NotificationTabButton(
                                    app = appToUse,
                                    notificationIconBitmap = iconBitmapToUse,
                                    overrideIcon = when {
                                        isMutedTab -> Icons.Rounded.NotificationsOff
                                        isPermanentTab -> Icons.Rounded.PushPin
                                        isAllTab -> Icons.Rounded.Notifications
                                        else -> null
                                    },
                                    notificationCount = countToUse,
                                    isSelected = isSelectedToUse,
                                    appColor = appColorToUse,
                                    contrastColor = contrastColorToUse,
                                    onClick = { onPackageSelected(if (isSelected) null else pkg) },
                                    onDismiss = {
                                        when {
                                            isMutedTab -> viewModel.dismissMutedNotifications()
                                            isPermanentTab -> viewModel.dismissPermanentNotifications()
                                            isAllTab -> onDismissAllNotifications()
                                            else -> viewModel.dismissNotificationsByPackage(pkg)
                                        }
                                    },
                                    isOverDelete = { tabRect ->
                                        val bounds = deleteButtonBounds.value
                                        if (bounds.isEmpty) return@NotificationTabButton false
                                        val intersection = bounds.intersect(tabRect)
                                        val overlapRatio = if (intersection.isEmpty) 0f else {
                                            (intersection.width * intersection.height) / (bounds.width * bounds.height)
                                        }
                                        overlapRatio >= 0.5f || tabRect.center.x >= bounds.left
                                    },
                                    iconKey = iconKeyToUse,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = tabSpacing)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.width(animatedItemWidth))
            }

            Surface(
                shape = RoundedCornerShape(deleteCornerRadius),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .height(NotificationTabStripHeight)
                    .width(animatedItemWidth)
                    .onGloballyPositioned { onDeleteButtonBoundsChanged(it.boundsInRoot()) }
                    .clip(RoundedCornerShape(deleteCornerRadius))
                    .combinedClickable(
                        interactionSource = deleteInteractionSource,
                        indication = LocalIndication.current,
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDismissAllNotifications()
                        },
                        onClick = {
                            if (notificationDeleteSinglePress) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDismissAllNotifications()
                            } else {
                                Toast.makeText(
                                    context,
                                    string.long_press_to_delete_all,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(string.clear_all),
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(ExtraLargeSpacing)
                    )
                }
            }
        }
    }
}

private fun eventTimeText(
    event: CalendarEvent,
    timeFormatter: SimpleDateFormat,
    todayLabel: String,
    tomorrowLabel: String,
    allDayLabel: String
): String {
    val now = System.currentTimeMillis()
    val nowCal = Calendar.getInstance()
    val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

    val isOngoing = now in event.startTime..event.endTime

    val eventStartMillis = if (event.isAllDay) {
        event.startTime - TimeZone.getDefault().getOffset(event.startTime)
    } else {
        event.startTime
    }
    val eventStartCal = Calendar.getInstance().apply { timeInMillis = eventStartMillis }

    val isToday = eventStartCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
            eventStartCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)
    val isTomorrow = eventStartCal.get(Calendar.YEAR) == tomorrowCal.get(Calendar.YEAR) &&
            eventStartCal.get(Calendar.DAY_OF_YEAR) == tomorrowCal.get(Calendar.DAY_OF_YEAR)

    val dayPrefix = when {
        isToday || isOngoing -> "$todayLabel "
        isTomorrow -> "$tomorrowLabel "
        else -> SimpleDateFormat("EEE, d MMM ", Locale.getDefault()).format(eventStartMillis)
    }

    return if (event.isAllDay) {
        dayPrefix + allDayLabel
    } else {
        dayPrefix + "${timeFormatter.format(event.startTime)} - ${timeFormatter.format(event.endTime)}"
    }
}

@Composable
private fun PinEventListButton(
    pinned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val fillColor = if (pinned) colorScheme.primary else colorScheme.surface
    val contentColor = if (pinned) colorScheme.onPrimary else colorScheme.onSurface

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(ExtraBigSpacing)
            .shadow(elevation = SmallerElevation, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(fillColor, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = Icons.Rounded.PushPin,
            contentDescription = stringResource(
                if (pinned) string.at_a_glance else string.pin_event_list
            ),
            tint = contentColor,
            modifier = Modifier.size(ExtraLargeSpacing)
        )
    }
}

private fun openCalendarEvent(context: android.content.Context, event: CalendarEvent) {
    try {
        val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, event.id)
        val intent = Intent(Intent.ACTION_VIEW).setData(uri)
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            val builder = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
            ContentUris.appendId(builder, event.startTime)
            val intent = Intent(Intent.ACTION_VIEW).setData(builder.build())
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
@Composable
private fun GlanceEventList(
    modifier: Modifier = Modifier,
    calendarEvents: List<CalendarEvent>,
    availableCalendars: List<CalendarInfo>,
    weatherState: WeatherState,
    timeFormatter: SimpleDateFormat,
    baseColor: Color,
    titleFontSize: TextUnit,
    subtitleFontSize: TextUnit,
    onPick: (page: Int) -> Unit,
    openEventsDirectly: Boolean = false,
    listState: LazyListState = rememberLazyListState(),
    weatherViewMode: WeatherViewMode = WeatherViewMode.TODAY,
    onWeatherViewModeChange: (WeatherViewMode) -> Unit = {},
    onOpenWeather: (() -> Unit)? = null,
    isDay: Boolean = true
) {
    val todayLabel = stringResource(string.today)
    val tomorrowLabel = stringResource(string.tomorrow)
    val allDayLabel = stringResource(string.all_day)
    val context = LocalContext.current
    val listCanScroll by remember {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.isNotEmpty() &&
                    (listState.canScrollForward || listState.canScrollBackward)
        }
    }

    val edgeFade = if (listCanScroll) LargestSpacing else 0.dp

    val edgeInset = edgeFade + SmallPadding

    LazyColumn(
        state = listState,
        userScrollEnabled = listCanScroll,
        modifier = modifier
            .fillMaxSize()
            .verticalEdgeFade(edgeFade),
        verticalArrangement = Arrangement.spacedBy(LargeMediumSpacing),
        contentPadding = PaddingValues(vertical = edgeInset)
    ) {
        item {
            // The tap means different things depending on why this list is on screen.
            //
            // Pinned, the list is the whole At a Glance surface and nothing else can reach a
            // forecast, so the tap switches TODAY <-> NOW.
            //
            // Unpinned, the list is only the pull-up view over an At a Glance that is still
            // there underneath. A tap there has always meant "put me back", so it returns to the
            // compact card instead of silently changing the reading - the mode stays something
            // you can only flip from the compact card itself.
            WeatherBlock(
                weatherState = weatherState,
                mode = weatherViewMode,
                isDay = isDay,
                titleFontSize = titleFontSize,
                subtitleFontSize = subtitleFontSize,
                baseColor = baseColor,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (openEventsDirectly) {
                        onWeatherViewModeChange(
                            if (weatherViewMode == WeatherViewMode.TODAY) {
                                WeatherViewMode.NOW
                            } else {
                                WeatherViewMode.TODAY
                            }
                        )
                    } else {
                        onPick(0)
                    }
                },
                trailingContent = {
                    onOpenWeather?.let { openWeather ->
                        WeatherOpenButton(onClick = openWeather, contentColor = baseColor)
                    }
                }
            )
        }

        // No keys: instances of a recurring event share one event id
        itemsIndexed(calendarEvents) { index, event ->
            val calInfo = availableCalendars.find { it.id == event.calendarId }
            val pillColor = if (event.color != null && event.color != 0) {
                Color(event.color)
            } else {
                calInfo?.color?.let { Color(it) } ?: baseColor.copy(alpha = 0.5f)
            }
            val timeText = remember(event, timeFormatter, todayLabel, tomorrowLabel, allDayLabel) {
                eventTimeText(event, timeFormatter, todayLabel, tomorrowLabel, allDayLabel)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LargeMediumSpacing),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (openEventsDirectly) openCalendarEvent(context, event) else onPick(index + 1)
                    }
            ) {
                Box(
                    modifier = Modifier
                        .width(MediumSpacing)
                        .height(ExtraLargestSpacing)
                        .shadow(elevation = SmallerElevation, shape = RoundedCornerShape(MassiveCornerRadius))
                        .background(pillColor, RoundedCornerShape(MassiveCornerRadius))
                )
                Column(verticalArrangement = Arrangement.Center, modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        color = baseColor,
                        fontFamily = mainFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = timeText,
                        fontSize = subtitleFontSize,
                        color = baseColor.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}