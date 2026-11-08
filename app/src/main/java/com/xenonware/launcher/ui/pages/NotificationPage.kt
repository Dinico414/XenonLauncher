package com.xenonware.launcher.ui.pages

import android.app.ActivityOptions
import android.app.AlarmManager
import android.content.ContentUris
import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.provider.CalendarContract
import android.text.format.DateFormat
import android.util.LruCache
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import com.xenon.mylibrary.R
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
import com.xenon.mylibrary.values.HugeBiggerSpacing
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
import com.xenonware.launcher.ui.res.dock.StatusCounters
import com.xenonware.launcher.ui.res.notification.ChronoCluster
import com.xenonware.launcher.ui.res.notification.NotificationItem
import com.xenonware.launcher.ui.res.notification.NotificationTabButton
import com.xenonware.launcher.util.ClockFont
import com.xenonware.launcher.util.ColorUtils
import com.xenonware.launcher.util.PerfLog
import com.xenonware.launcher.util.blockHorizontalPagerSwipe
import com.xenonware.launcher.util.family
import com.xenonware.launcher.util.mainFontFamily
import com.xenonware.launcher.util.sanitizeClockSizeScale
import com.xenonware.launcher.util.shouldDisableLandscapeLayout
import com.xenonware.launcher.viewmodel.CalendarEvent
import com.xenonware.launcher.viewmodel.CalendarInfo
import com.xenonware.launcher.viewmodel.LauncherViewModel
import com.xenonware.launcher.viewmodel.WeatherState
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

/**
 * Process-wide cache of dominant icon colors.
 *
 * `remember(app) { ColorUtils.getDominantColor(...) }` only survives while the composable is
 * alive. Every time this page left and re-entered composition (e.g. coming back from the media
 * page), every tab and every notification recomputed its color on the main thread.
 */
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

/**
 * The calendar used to be reloaded every time the page entered composition. Re-entering within
 * this window skips the immediate reload; the periodic refresh still runs while the page is shown.
 */
private object CalendarRefreshThrottle {
    const val MIN_REENTRY_INTERVAL_MS = 30_000L

    @Volatile
    var lastLoadElapsed = 0L
}

/**
 * Last non-empty tab data, kept so the tabs don't vanish mid exit-animation when everything is
 * cleared. A plain holder, not snapshot state: it is only read in the same composition that makes
 * the notification count drop to zero, so observing it would just add recompositions.
 */
private class LastTabs {
    var packages: List<String> = emptyList()
    var groups: Map<String, List<LauncherNotification>> = emptyMap()
}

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
    wallpaperDarkIcons: Boolean = false,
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
    // User's size multiplier for the At a Glance clock, so the notification page and the settings
    // slider always describe the same thing.
    val clockSizeScale by viewModel.clockSizeScale.collectAsState()
    val clockFont by viewModel.clockFont.collectAsState()

    var selectedPackage by remember { mutableStateOf<String?>(null) }
    var showAtAGlanceMenu by remember { mutableStateOf(false) }
    var showPageMenu by remember { mutableStateOf(false) }
    var dropDownOffset by remember { mutableStateOf(Offset.Zero) }

    // Long-pressing the At a Glance counter or its arrows opens the full event list. On a
    // compact portrait screen the notification area makes way for it; in landscape or on a
    // wide screen there is room, so only the At a Glance column itself changes.
    var isGlanceExpanded by remember { mutableStateOf(false) }

    // Pin mode (persisted): the event list stays expanded and a pin button is always shown so
    // the state can be toggled. While a notification tab is selected the page falls back to the
    // normal At a Glance + notifications view, but the pin button stays put.
    val pinModeActive = pinEventList && !hideAtAGlance
    // The event list owns the whole column when explicitly expanded OR while pinned with no
    // notification tab selected. Selecting a tab (or an event, which returns to At a Glance)
    // drops back to the normal view.
    val eventListFullscreen = (isGlanceExpanded || pinModeActive) && (selectedPackage == null)
    // What the At a Glance section should actually render. In pin mode the list is shown only
    // while no notification tab is selected - choosing a tab drops straight back to the compact
    // At a Glance + notifications view, closing/clearing the tab returns to the fullscreen list.
    // When not pinned this is simply the manual expansion, so the default behaviour is untouched.
    val eventListShown = if (pinModeActive) eventListFullscreen else isGlanceExpanded

    var atAGlanceSectionPos by remember { mutableStateOf(Offset.Zero) }
    var pageContainerPos by remember { mutableStateOf(Offset.Zero) }

    val haptic = LocalHapticFeedback.current
    val offsets = remember { mutableStateMapOf<String, Float>() }
    // Kept as a State object, not a value: the delete button reports its root bounds from
    // onGloballyPositioned, which fires on every frame the pager moves. Passing the value down
    // as a parameter recomposed this page and the whole tab strip once per swipe frame; the
    // only consumer (the drag-over-delete check) reads it at gesture time instead.
    val deleteButtonBounds = remember { mutableStateOf(Rect.Zero) }

    // Owned by the ViewModel so LauncherScreen can close the reply when the app
    // drawer opens, and so the dock can freeze its IME padding while one is open.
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
    // 0 = default layout, 1 = the event list owns the whole column
    val glanceExpandProgressState = animateFloatAsState(
        targetValue = if (eventListFullscreen && glanceHidesNotifications) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "glanceExpand"
    )
    // Explicitly observe the transition so the tween keeps running for the full 300ms.
    //
    // `Modifier.weight()` / `graphicsLayer {}` reads are deferred into the measure and draw
    // phases, and while the pinned event list owns the page the notification subtree is unmounted,
    // so nothing in the *composition* was reading this value. The transition therefore got frozen
    // with no subscribers and jumped straight from 1 to 0 on the first frame after a tab opened -
    // which is what made the column snap to full height and left only AnimatedContent's own size
    // transform animating (the "grows from the top").
    //
    // Reading it here keeps a composition-phase subscriber alive for the whole transition.
    val glanceExpandProgress = glanceExpandProgressState.value
    LaunchedEffect(hideAtAGlance) {
        if (hideAtAGlance) isGlanceExpanded = false
    }
    // Unpinning leaves any leftover manual expansion behind so the page returns to the stock
    // layout. Toggling the pin on expands the list right away.
    LaunchedEffect(pinEventList) {
        isGlanceExpanded = false
        if (pinEventList) selectedPackage = null
    }
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topPadding = if (statusBarHeight < LargestSpacing) {LargestPadding - statusBarHeight} else { NoPadding }
    val navBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 72dp (dock) + 8dp (dock padding) + 8dp (gap) + 4dp (to match widget vertical padding)
    val dockAreaHeight = HugeBiggerSpacing + navBarHeight + MediumSpacing + MediumSpacing + SmallSpacing

    // Both column weights are a continuous function of the animated [glanceExpandProgress], so
    // every transition (default <-> expanded <-> pinned) morphs instead of jumping.
    //
    // When the fullscreen event list is pinned the notifications column keeps a small reserve so
    // the tab strip stays docked at the bottom. When it is NOT pinned the list is a plain
    // fullscreen with no tab strip, so the column collapses to (almost) nothing.
    //
    // The reserve itself is animated, so toggling the pin while the list is already fullscreen
    // morphs the column (and the pin button that rides its top edge) instead of snapping.
    // NOTE: Modifier.weight() rejects 0f, so an unpinned fullscreen uses a tiny epsilon instead
    // of an exact zero - visually indistinguishable but legal for the layout system.
    val fullscreenTabReserve by animateFloatAsState(
        targetValue = if (pinModeActive) 0.12f else 0.0001f,
        animationSpec = tween(durationMillis = 300),
        label = "fullscreenTabReserve"
    )
    val notifColumnWeight = androidx.compose.ui.util.lerp(1f, fullscreenTabReserve, glanceExpandProgress)
    val atAGlanceWeight = androidx.compose.ui.util.lerp(0.28f, 1f, glanceExpandProgress)

    // How far the notification column has actually collapsed, 0 = full size, 1 = nothing left.
    // While pinned the column parks at [fullscreenTabReserve] instead of zero, so this tops out
    // at ~0.88 - i.e. the list stays essentially opaque and the opened tab renders solid.
    val collectedColumnWeight = 1f - ((1f - notifColumnWeight) / (1f - fullscreenTabReserve)).coerceIn(0f, 1f)

    // Opacity of the notification list, driven by the *animated* column size rather than the raw
    // [glanceExpandProgress]: a pin toggle collapses the column back to the tab reserve, so the
    // list fades in exactly in step with it instead of snapping from fully transparent. On the
    // default layout the reserve is a no-op (0.0001f), so this stays identical to before.
    val plainCollapseProgress = (1f - collectedColumnWeight).coerceIn(0f, 1f)

    // True only while the list genuinely has no room left - the manual, unpinned fullscreen
    // expansion where the tabs are gone. A pinned page keeps its tab strip, so its content stays
    // composed and simply fades/slides back in with the crossfade.
    val listHasNoRoom = collectedColumnWeight <= 0.001f

    // Tab-strip visibility is intentionally NOT driven by a "fully expanded" boolean (which lags
    // behind the animation): doing so made the tabs blink out on the first frame of a pin -> unpin
    // transition, while the layout was still animating back to the normal view. Instead, the tabs
    // only go away in a genuinely *unpinned, manually expanded* fullscreen (the long-press expand),
    // and once the column has physically collapsed to its reserve - see [listHasNoRoom].
    // Based on the [isGlanceExpanded] flag (not the derived [eventListShown]) so it never flips a
    // frame early while the unpin LaunchedEffect has not cleared the flag yet.
    val unpinnedFullscreenNoTabs = isGlanceExpanded && !pinModeActive && glanceHidesNotifications

    // The notification list is blacked out for the WHOLE pinned fullscreen, not just once the
    // column has finished collapsing. Reading only the animated column size left a gap: the list
    // crossfade, its edge fade and the items' own animations kept rendering at full opacity for a
    // frame or two while the event list took over, and again on the first frame after closing a
    // tab and dropping back to the fullscreen list.
    val pinnedBlackout = pinModeActive && eventListShown
    val notificationContentAlpha = if (pinnedBlackout) 0f else 1f - plainCollapseProgress

    // Opacity of the tab strip, so it dissolves in step with the column instead of blinking out.
    //
    // This must be a continuously-varying value, NOT an `if` on [unpinnedFullscreenNoTabs]: that
    // flag is derived from the raw [isGlanceExpanded] state and flips on the very first frame of the
    // expansion, so wrapping the strip in an `if` removed it before any fade could run. Reading the
    // animated [glanceExpandProgress] instead keeps the strip composed for the whole 300ms, letting
    // it fade out in lock-step with the column weights.
    //
    // A pin toggle keeps the strip fully visible (the pinned list docks its tabs at the bottom and
    // the pin button rides this edge), so the fade is folded away whenever the strip is not part of
    // the collapsing layout. The visible, *selected* tab is how the page shows which notification
    // group is open, so this must stay fully opaque in the normal and pinned views.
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

    // Bounds of the notification being replied to, with our own shift removed so the
    // value is a stable fixed point instead of feeding back into itself.
    var replyTopPx by remember { mutableFloatStateOf(0f) }
    var replyBottomPx by remember { mutableFloatStateOf(0f) }

    // With a hardware keyboard there is no IME, so the dock is the obstruction.
    val obstructionPx = if (isReplying && hasHardwareKeyboard) {
        maxOf(imeBottomPx, dockAreaPx)
    } else {
        imeBottomPx
    }

    // Gated on an open reply: without this, any other IME (the app drawer's search,
    // for example) would re-trigger the lift using the last measured bounds.
    val targetShiftPx = if (!isReplying || replyBottomPx <= 0f || obstructionPx <= 0f) 0f else {
        val targetBottom = windowHeightPx - obstructionPx - gapPx
        val needed = (replyBottomPx - targetBottom).coerceAtLeast(0f)
        // Never push the top of the item off-screen; if the item is taller than the
        // available space this pins its top instead and the list stays scrollable.
        val maxShift = (replyTopPx - minTopPx).coerceAtLeast(0f)
        needed.coerceAtMost(maxShift)
    }

    // Kept as a State and only read in effects, callbacks and the offset lambda, so the
    // animation itself never recomposes the page.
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

    // Bounds are per-reply, so clear them on every transition — including close, so
    // nothing is left behind for an unrelated keyboard to pick up.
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

    // Hide keyboard when the main list is scrolled (outside the reply field)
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
                // If the user pulls down (available.y > 0) and the list is at the top (consumed.y == 0)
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
        .pointerInput(notificationCount, selectedPackage) {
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
        .pointerInput(notificationCount, selectedPackage) {
            var totalVerticalDrag = 0f
            detectVerticalDragGestures(
                onVerticalDrag = { _, dragAmount ->
                    if (notificationCount == 0 || selectedPackage == null) {
                        totalVerticalDrag += dragAmount
                    }
                },
                onDragEnd = {
                    if (totalVerticalDrag < -50f && (notificationCount == 0 || selectedPackage == null)) {
                        viewModel.setAppDrawerVisible(true)
                    } else if (totalVerticalDrag > 50f && (notificationCount == 0 || selectedPackage == null)) {
                        XenonAccessibilityService.openNotificationsOrRequestAccess(context)
                    }
                    totalVerticalDrag = 0f
                },
                onDragCancel = { totalVerticalDrag = 0f }
            )
        }
    ) {
        if (useLandscapeLayout) {
            // Landscape side-by-side layout
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = dockAreaHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: At a Glance
                // Sits beside the list, not above it, so it only moves when the whole
                // screen moves (hardware keyboard).
                if (!hideAtAGlance) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(wholeScreenOffset)
                            .padding(horizontal = ExtraLargerPadding)
                            .onGloballyPositioned { atAGlanceSectionPos = it.positionInRoot() }
                            .combinedClickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    // Approximation of center for menu anchor if no specific offset is provided by combinedClickable
                                    dropDownOffset = atAGlanceSectionPos + Offset(100f, 100f)
                                    showAtAGlanceMenu = true
                                },
                                onClick = {}
                            ),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center
                    ) {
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
                            expanded = eventListShown,
                            pinModeActive = pinModeActive,
                            onExpandedChange = { if (!pinModeActive) isGlanceExpanded = it },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                dropDownOffset = atAGlanceSectionPos + Offset(100f, 100f)
                                showAtAGlanceMenu = true
                            },
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                }

                // Right Side: Notifications and Tabs
                //
                // Same blackout as the portrait column: in the side-by-side layout the event list
                // never takes the column over, so without this the notification summary stayed on
                // screen (at full opacity) even with the pin enabled.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer { alpha = if (pinnedBlackout) 0f else 1f }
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
                    // Reserve the dock area once for the whole column so both weighted children
                    // (At a Glance and the notifications/tabs) always end above the dock pill,
                    // regardless of how the weights are split.
                    .padding(bottom = dockAreaHeight),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // At a Glance section — sits above the list, so it lifts with it. It is a Box
                // so the pin button can sit at its bottom-right corner: pinned to the bottom of
                // the event list while expanded, and between At a Glance and the notifications
                // list otherwise (the section's own bottom edge).
                if (!hideAtAGlance) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            // One continuous weight driven by the single animated expansion value, so
                            // every state (default, expanded, pinned) morphs smoothly into the next
                            // instead of switching between hard-coded weights.
                            .weight(atAGlanceWeight)
                            // Draw (and hit-test) this section above the notifications column so the
                            // pin button, which overhangs into that column, stays tappable.
                            .zIndex(1f)
                            .then(wholeScreenOffset)
                            .padding(horizontal = ExtraLargerPadding)
                            .padding(top = LargestPadding)
                            .onGloballyPositioned { atAGlanceSectionPos = it.positionInRoot() }
                    ) {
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
                                    onClick = {}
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
                                expanded = eventListShown,
                                pinModeActive = pinModeActive,
                                onExpandedChange = { if (!pinModeActive) isGlanceExpanded = it },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    dropDownOffset = atAGlanceSectionPos + Offset(100f, 100f)
                                    showAtAGlanceMenu = true
                                }
                            )
                        }

                        // Pin toggle: shown while pinned (fullscreen or with a notification tab
                        // open) and while the list is manually expanded, so it can be turned on
                        // from the expanded event list and off again while pinned.
                        if (pinModeActive || eventListShown) {
                            // The downward nudge exists to reach the tab strip: in the pinned
                            // fullscreen the tabs are docked at the very bottom, further down than
                            // this section's own edge, so the button has to ride out over them.
                            //
                            // It tracks the *animated* tab reserve so the button slides smoothly
                            // in lock-step with the layout, but it is also gated on the tabs
                            // actually being there. With no notifications the strip is not
                            // composed, and previously the button still sagged into the empty
                            // space below - so with zero notifications it now sits in exactly the
                            // same spot as the unpinned/compact state.
                            val tabsReserveFraction = if (notificationCount > 0) {
                                ((fullscreenTabReserve - 0.0001f) / 0.1199f).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            val pinButtonNudge = androidx.compose.ui.util.lerp((-12).dp.value, 32.dp.value, tabsReserveFraction).dp
                            // While pinned the button is always fully visible. In the unpinned
                            // state it fades in only very late in the expand animation, so it
                            // appears once the event list has almost fully taken over.
                            val pinButtonAlpha = if (pinModeActive) 1f else {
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
                                    .offset(y = pinButtonNudge)
                                    .graphicsLayer { alpha = pinButtonAlpha }
                            )
                        }
                    }
                }

                // The notification list and the tab strip move as one unit: the whole column is
                // sized by the single animated [notifColumnWeight], the list fades out as it
                // shrinks, and the tab strip stays docked at the bottom (no separate grow/shrink
                // animation) so nothing ever looks like two disjoint pieces.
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
                        // Kept composed at 0 alpha while the pinned event list owns the page.
                        //
                        // Unmounting it here was tried and had to be reverted: with the content
                        // gone, nothing in the composition observed [glanceExpandProgress], so its
                        // 300ms tween was frozen while pinned and then ran to completion during
                        // the first (janky, ~700ms) frame after a tab was tapped. The column
                        // weight therefore snapped from 0.12 to 1.0 and the panel jumped
                        // 271px -> 1680px in a single frame, leaving only AnimatedContent's own
                        // size transform animating - the "grows from the top" that kept coming
                        // back. Staying composed keeps the tween alive, so the panel grows from
                        // the bottom like the default layout.
                        //
                        // The remaining size jump is handled where it originates: the
                        // AnimatedContent inside [NotificationContent] no longer animates its
                        // size at all (see the `using null` there).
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
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // The tab strip belongs to the normal notification layout. In a genuinely
                    // unpinned, manually expanded fullscreen the list owns the whole column and the
                    // strip has to go; during a pin toggle it stays put.
                    //
                    // The strip is always composed (never wrapped in an `if`): an `if` tied to
                    // [unpinnedFullscreenNoTabs] - which is driven by the raw [isGlanceExpanded]
                    // flag - dropped it on the very first frame, so its alpha never got to run and
                    // the tabs blinked out instead of fading. The whole strip is instead driven by
                    // the animated [glanceExpandProgress], which ramps across the same 300ms tween
                    // as the column weights, so it dissolves in step with the layout.
                    //
                    // A pin toggle keeps the strip fully visible: only the unpinned manual expand
                    // fades it, and the pin button that rides this edge stays put.
                    if (notificationCount > 0) {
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
                                    // Folded into a single animated scalar rather than read as a raw
                                    // boolean, so the strip keeps rendering while it fades out.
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

/**
 * The notification area shared by the landscape and portrait layouts. These branches used to be
 * written out twice, once per orientation, and differed only in the list state and label.
 */
@Composable
private fun NotificationContent(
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
    contentOffset: Modifier,
    overscrollConnection: NestedScrollConnection,
    onDismissNotification: (String) -> Unit,
    // Shared with the rest of the launcher, handed to the summary/empty states so their vector
    // glyphs survive being re-rasterised when the state swaps.
    hazeState: HazeState? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    AnimatedContent(
        targetState = stateKey,
        transitionSpec = {
            (fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.98f, animationSpec = tween(150)))
                .togetherWith(fadeOut(animationSpec = tween(80)))
                // No size animation, on purpose.
                //
                // By default AnimatedContent animates its own height to the *union* of the
                // outgoing and incoming content and clips to it. In this page that union is
                // wildly asymmetric: while the pinned event list owns the page the panel is only
                // a ~12% sliver, so the outgoing "summary" state measures that sliver, while the
                // opened tab measures the full height. Growing from the top edge and clipping the
                // list until the box catches up is exactly the "scales up from top to bottom"
                // jump - and it only shows up when the tab holds less than a screenful, because a
                // full list needs the whole height anyway.
                //
                // Passing `null` makes AnimatedContent take the incoming content's size straight
                // away and removes the clip, so the crossfade happens at a constant size. The
                // panel then simply appears at its final height and the content fades in "from
                // the bottom" like it does on the default layout.
                .using(null)
        },
        // Pinned to the top on purpose.
        //
        // AnimatedContent sizes this container to the *union* of the outgoing and the incoming
        // content (the default SizeTransform) and clips it. The notification box, however, has a
        // completely different origin depending on the state: while the event list owns the page
        // the column is parked at ~12% of the height, so the box starts near the bottom of the
        // screen; as soon as a tab is opened the box starts directly below At a Glance instead.
        //
        // With the stock TopStart alignment the outgoing summary/empty state kept its old offset
        // during the transition, so the container grew *downwards* to reach it and the incoming
        // tab items - laid out from the top of the new, taller box - were revealed progressively:
        // the "scales up from top to bottom" jump. Only visible when the opened tab has less than a
        // screenful, because a full list needs the whole height anyway, which is already the size
        // of the union.
        //
        // TopStart drops that vertical offset, so a size change can only ever push content down
        // from a common origin and never translate it.
        contentAlignment = Alignment.TopStart,
        label = label,
        modifier = modifier
    ) { targetState ->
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
                NotificationLazyList(listState, contentOffset, overscrollConnection) {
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

                NotificationLazyList(listState, contentOffset, overscrollConnection) {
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

                NotificationLazyList(listState, contentOffset, overscrollConnection) {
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
    contentOffset: Modifier,
    overscrollConnection: NestedScrollConnection,
    content: LazyListScope.() -> Unit
) {
    // A short list sits at the BOTTOM of the content box; a long one fills it and scrolls.
    //
    // `verticalArrangement = Arrangement.spacedBy(..., Alignment.Bottom)` on a LazyColumn does
    // nothing for the alignment part: LazyListMeasure only calls `density.arrange()` in its
    // `hasSpareSpace` branch, and that branch is unreachable because the scroll-back at
    // LazyListMeasure.kt:250-273 always tops the offset up to the full viewport. Items are always
    // positioned by top-down accumulation, so leftover space due to a short list all ends up
    // BELOW the items.
    //
    // That is invisible on the default layout - the panel is full height from the first frame, so
    // top-anchored items are simply already in their final place and just fade in - but it is
    // exactly what makes a pinned fullscreen -> tab transition reveal the cards top-down while the
    // panel grows.
    //
    // Wrapping in a bottom-aligned Column gives the list what it actually costs to be short: it
    // measures to its content, parks at the bottom edge, and grows upward as the panel opens.
    // A list taller than the viewport still measures to the viewport, so [weight] keeps it
    // filling the box and scrolling exactly as before.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(contentOffset),
        verticalArrangement = Arrangement.Bottom
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                // Fill when the content overflows, shrink to the content when it does not.
                .weight(1f, fill = false)
                .nestedScroll(overscrollConnection)
                .verticalEdgeFade(LargestSpacing)
                .drawVerticalScrollbar(listState, MaterialTheme.colorScheme.primary),
            verticalArrangement = Arrangement.spacedBy(SmallerSpacer),
            contentPadding = PaddingValues(top = LargestPadding, bottom = LargestPadding),
            content = content
        )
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

/**
 * Keeps the glyph of the empty/summary states alive while this composable is unmounted.
 *
 * These two states are the only ones left that draw a *vector* (a Material icon) next to text.
 * Compose rasterises an ImageVector on first draw into a cache keyed on size only, so an unmount
 * means the next mount re-renders the glyph from the vector - i.e. the check/pin/bell icon would
 * pop in a frame after the text every time a tab is closed and the pinned event list comes back.
 *
 * Making the glyph a haze source stashes its pixels into [HazeState], which the library keeps
 * redrawing while the composable is gone. Purely additive from our side: the summarised
 * background is transparent, so nothing is tinted while the content is actually present.
 */
private fun Modifier.retainGlyph(hazeState: HazeState?): Modifier =
    if (hazeState == null) this else this.hazeSource(hazeState)

@Composable
private fun EmptyNotificationsState(
    indicatorType: Int,
    messageType: Int,
    baseColor: Color,
    hazeState: HazeState? = null
) {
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

    // fillMaxHeight, not fillMaxSize: this state owns the whole content box vertically, so
    // centring here keeps it in the same spot no matter what size the panel currently is.
    //
    // [retainGlyph] is the one thing this composable needs help with: it is a vector, and Compose
    // only rasterises an ImageVector on first draw into a cache keyed on size. While the pinned
    // fullscreen is showing we unmount this whole composable (see the call site), so without the
    // haze stash the glyph would be re-rendered a frame after the text on every tab close.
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
                Icon(
                    imageVector = emptyIcon,
                    contentDescription = null,
                    tint = baseColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(HugerSpacing)
                )
            }
            if (emptyMessage.isNotEmpty()) {
                Text(
                    text = emptyMessage,
                    color = baseColor.copy(alpha = 0.8f),
                    fontSize = 18.sp,
                    fontFamily = mainFontFamily,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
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
    // Same reasoning as [EmptyNotificationsState]: centre in the content box, and keep the glyph
    // alive through the unmount that happens while the pinned fullscreen is showing.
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
            Icon(
                imageVector = if (allMuted) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = baseColor.copy(alpha = 0.8f),
                modifier = Modifier.size(HugerSpacing)
            )
            Text(
                text = if (allMuted) stringResource(string.notification_message_no_notification) else pluralStringResource(com.xenonware.launcher.R.plurals.notification_count, notificationCount, notificationCount),
                color = baseColor.copy(alpha = 0.8f),
                fontSize = 18.sp,
                fontFamily = mainFontFamily,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun sendContentIntent(
    context: android.content.Context,
    notification: LauncherNotification
) {
    val intent = notification.contentIntent ?: return
    try {
        @Suppress("DEPRECATION")
        val options = ActivityOptions.makeBasic().apply {
            pendingIntentBackgroundActivityStartMode =
                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
        }
        intent.send(context, 0, null, null, null, null, options.toBundle())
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

/**
 * Single-line text that scrolls only when it doesn't fit. The right edge fades whenever the text
 * overflows, the left edge only while it is moving, like the event titles.
 */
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
        // Follows basicMarquee's cycle so the left fade only shows while the text moves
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

@Composable
fun AtAGlance(
    currentTime: String,
    currentDate: String,
    showClock: Boolean,
    // Multiplier for the clock line. See [MIN_CLOCK_SIZE_SCALE].
    clockSizeScale: Float = 1f,
    // Which of the two configured fonts the clock is drawn in.
    clockFont: ClockFont = ClockFont.MAIN,
    calendarEvents: List<CalendarEvent>,
    availableCalendars: List<CalendarInfo>,
    isLandscape: Boolean,
    nextAlarm: AlarmManager.AlarmClockInfo?,
    timers: List<LauncherNotification>,
    stopwatches: List<LauncherNotification>,
    weatherState: WeatherState,
    isWallpaperDark: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    expanded: Boolean = false,
    // When the event list is pinned, tapping an event opens it directly instead of jumping the
    // compact pager, so the page never falls back to the default At a Glance view.
    pinModeActive: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val baseColor = if (isWallpaperDark) Color.Black else Color.White
    // Only the clock itself follows the size setting. The date, the timers and the event text all
    // keep their stock sizes, so a large clock never drags the rest of the layout along with it.
    val clockScale = sanitizeClockSizeScale(clockSizeScale)
    val dateFontSize = if (isLandscape) 18.sp else 16.sp
    // Reserved height for the clock/date line, so a scaled-up clock grows upward instead of making
    // the row taller and stretching the gap to the events below.
    //
    // This must match what the row measured BEFORE the clock could be scaled, or the line itself
    // gets taller and the gap grows even at 100%. A 16sp text box is ~19-20dp, so this is the font
    // size with no extra multiplier - the 1.5x slack that was here before made the row ~24dp and
    // added spacing on its own.
    val dateLineHeight = with(LocalDensity.current) { dateFontSize.toDp() }
    val eventTitleFontSize = if (isLandscape) 32.sp else 24.sp
    val subtitleFontSize = if (isLandscape) 16.sp else 14.sp
    val spacing = if (isLandscape) MediumSpacing else SmallSpacing
    // A fixed height for the event carousel, deliberately independent of the clock size.
    //
    // The Column above stacks the clock row and the carousel, so a taller clock already pushes the
    // carousel down by exactly the right amount on its own. Growing this value too would count the
    // clock's growth twice: once as real layout, once as extra carousel height - which is what put
    // a large empty band between the clock and the events.
    val pageHeight = if (isLandscape) 80.dp else 60.dp

    val pagerState = rememberPagerState { calendarEvents.size + 1 }
    val scope = rememberCoroutineScope()

    var weatherViewMode by remember { mutableStateOf(WeatherViewMode.TODAY) }

    val isDay = remember(currentTime) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        hour in 6..18
    }

    fun getWeatherIcon(condition: String, currentIsDay: Boolean): Int {
        val c = condition.lowercase()
        val (day, night) = when {
            c.contains("thunder shower") || c.contains("t-shower") || c.contains("gewitterregen") -> R.drawable.wi_tshower1 to R.drawable.wi_tshower0
            c.contains("thunder") || c.contains("storm") || c.contains("gewitter") || c.contains("sturm") -> R.drawable.wi_tstorm1 to R.drawable.wi_tstorm0
            c.contains("tornado") -> R.drawable.wi_tornado1 to R.drawable.wi_tornado0
            c.contains("hail") || c.contains("hagel") -> R.drawable.wi_hail1 to R.drawable.wi_hail0
            c.contains("sleet") || c.contains("schneeregen") -> R.drawable.wi_sleet1 to R.drawable.wi_sleet0
            c.contains("light snow") || c.contains("flurr") || c.contains("leichter schnee") -> R.drawable.wi_lsnow1 to R.drawable.wi_lsnow0
            c.contains("snow") || c.contains("ice") || c.contains("schnee") || c.contains("eis") -> R.drawable.wi_snow1 to R.drawable.wi_snow0
            c.contains("shower") || c.contains("drizzle") || c.contains("schauer") || c.contains("niesel") -> R.drawable.wi_shower1 to R.drawable.wi_shower0
            c.contains("rain") || c.contains("regen") -> R.drawable.wi_rain1 to R.drawable.wi_rain0
            c.contains("fog") || c.contains("mist") || c.contains("haze") || c.contains("nebel") || c.contains("dunst") -> R.drawable.wi_fog1 to R.drawable.wi_fog0
            c.contains("wind") -> R.drawable.wi_windy1 to R.drawable.wi_windy0
            c.contains("partly") || c.contains("teilweise") || c.contains("leicht bewölkt") -> R.drawable.wi_pcloudy1 to R.drawable.wi_pcloudy0
            c.contains("overcast") || c.contains("cloud") || c.contains("bedeckt") || c.contains("wolken") || c.contains("wolkig") || c.contains("bewölkt") -> R.drawable.wi_mcloudy1 to R.drawable.wi_mcloudy0
            c.contains("clear") || c.contains("sunny") || c.contains("klar") || c.contains("sonnig") -> R.drawable.wi_clear1 to R.drawable.wi_clear0
            else -> R.drawable.wi_unknown1 to R.drawable.wi_unknown0
        }
        return if (currentIsDay) day else night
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

    // Compact centres the clock/date row inside the section; expanded pins it to the top. Those
    // two layouts used to swap in a single frame, which made the row teleport the moment the list
    // took over. Everything below is one top-aligned, full-height column instead, and a single
    // animated spacer lifts the row so it slides between the two positions instead of jumping.
    val expandProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "glanceRowLift"
    )
    // Measured, not hard-coded, so a scaled clock or a different date format is accounted for.
    // Seeded with the expected sizes so the first frame lands in the right place rather than being
    // nudged a frame later.
    val density = LocalDensity.current
    var clockRowHeightPx by remember(density) {
        mutableIntStateOf(with(density) { dateLineHeight.toPx().roundToInt() })
    }
    var compactContentHeightPx by remember(density) {
        mutableIntStateOf(with(density) { pageHeight.toPx().roundToInt() })
    }
    // The *settled, collapsed* height of the section. The section itself grows during a transition,
    // so deriving the lift from the live height made the row drift down first and then snap up: a
    // growing height times a shrinking lift is not a monotonic curve. Sampling only while the lift
    // is at rest keeps this constant, so the row travels in one clean direction.
    var collapsedHeightPx by remember(density) { mutableIntStateOf(0) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            // Swiping pages the compact pager; the expanded list scrolls on its own
            .pointerInput(calendarEvents.size + 1, expanded) {
                if (expanded || calendarEvents.size + 1 <= 1) return@pointerInput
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
            },
        contentAlignment = Alignment.Center
    ) {
        // Track the collapsed height only while nothing is moving (see [collapsedHeightPx]). Once
        // the run finishes the container has settled too, so this self-corrects to the exact value.
        val currentHeightPx = with(density) { maxHeight.roundToPx() }
        SideEffect {
            if (!expanded && expandProgress == 0f && collapsedHeightPx != currentHeightPx) {
                collapsedHeightPx = currentHeightPx
            }
        }

        // The compact layout centres the whole group, so the space it would have above it is
        // exactly the distance the lift has to fade out to reach the expanded, top-aligned spot.
        // Falls back to the live height for the single frame before the first sample lands.
        val settledHeight = with(density) {
            (if (collapsedHeightPx != 0) collapsedHeightPx else currentHeightPx).toDp()
        }
        val clockRowHeight = with(density) { clockRowHeightPx.toDp() }
        val compactContentHeight = with(density) { compactContentHeightPx.toDp() }
        val restingLift = ((settledHeight - (clockRowHeight + spacing + compactContentHeight)) / 2)
            .coerceAtLeast(0.dp)
        val rowLift = restingLift * (1f - expandProgress)

        // The "Old Style" layout: Stationary Column with Date row and a compact Pager
        Column(modifier = Modifier.fillMaxHeight()) {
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
                        // The clock, the separator and the date all align on one BASELINE.
                        //
                        // Baseline, not Bottom: a text box carries descender padding that scales
                        // with the font, so aligning bottom edges leaves a big clock sitting above
                        // the date even with flush boxes.
                        //
                        // The clock is the tallest child; the row's height is pinned separately
                        // (see the Column's spacing below) so it cannot push the events down.
                        Text(
                            text = currentTime,
                            fontSize = dateFontSize * clockScale,
                            fontFamily = clockFont.family(),
                            fontWeight = FontWeight.Bold,
                            color = baseColor.copy(alpha = 0.95f),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.alignByBaseline()
                        )
                        Text(
                            // The separator belongs to the date, not the clock: it keeps the
                            // date's size and colour, so it never balloons with the clock.
                            text = " · ",
                            fontSize = dateFontSize,
                            fontWeight = FontWeight.Medium,
                            color = baseColor.copy(alpha = 0.7f),
                            maxLines = 1,
                            modifier = Modifier.alignByBaseline()
                        )
                    }
                    Text(
                        text = currentDate,
                        fontSize = dateFontSize,
                        fontWeight = FontWeight.Medium,
                        color = baseColor.copy(alpha = 0.7f),
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline()
                    )
                }

                ChronoCluster(
                    timers = timers,
                    stopwatches = stopwatches,
                    nextAlarm = nextAlarm,
                    fontSize = dateFontSize,
                    isWallpaperDark = isWallpaperDark
                )
            }

            Spacer(modifier = Modifier.height(spacing))

            AnimatedContent(
                targetState = expanded,
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "glanceContent",
                // The list takes whatever the row leaves; the compact pager keeps its own size.
                // Either way the row above is positioned by the animated spacer, so the pager/list
                // swap below it can never move the clock.
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (expanded) Modifier.weight(1f) else Modifier)
            ) { showList ->
                if (showList) {
                    GlanceEventList(
                        calendarEvents = calendarEvents,
                        availableCalendars = availableCalendars,
                        weatherState = weatherState,
                        weatherIconRes = getWeatherIcon(weatherState.dailyCondition ?: weatherState.condition, true),
                        timeFormatter = timeFormatter,
                        baseColor = baseColor,
                        titleFontSize = dateFontSize,
                        subtitleFontSize = subtitleFontSize,
                        onPick = { page ->
                            scope.launch { pagerState.scrollToPage(page) }
                            onExpandedChange(false)
                        },
                        openEventsDirectly = pinModeActive
                    )
                } else {
                    if (calendarEvents.isEmpty()) {
                        Text(
                            text = stringResource(string.no_upcoming_events),
                            fontSize = eventTitleFontSize,
                            fontWeight = FontWeight.Bold,
                            color = baseColor,
                            modifier = Modifier
                                .height(pageHeight)
                                .wrapContentHeight(Alignment.CenterVertically)
                                .onSizeChanged { compactContentHeightPx = it.height }
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onSizeChanged { compactContentHeightPx = it.height }
                        ) {
                            // This is the visible pager, using the same state but fixed height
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
                                        val conditionText = if (mode == WeatherViewMode.TODAY) {
                                            weatherState.dailyCondition ?: weatherState.condition
                                        } else {
                                            weatherState.condition
                                        }
                                        val iconRes = if (mode == WeatherViewMode.TODAY) {
                                            getWeatherIcon(conditionText, true)
                                        } else {
                                            getWeatherIcon(conditionText, isDay)
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null,
                                                    onClick = {
                                                        weatherViewMode = if (weatherViewMode == WeatherViewMode.NOW) WeatherViewMode.TODAY else WeatherViewMode.NOW
                                                    }
                                                )
                                        ) {
                                            // The weather icon opens the pull page on a short press;
                                            // long press also opens it, so the gesture is
                                            // discoverable either way.
                                            Box(
                                                modifier = Modifier
                                                    .size(BigSpacing)
                                                    .combinedClickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null,
                                                        onClick = { onExpandedChange(true) },
                                                        onLongClick = { onExpandedChange(true) }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    painter = painterResource(id = iconRes),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(BigSpacing)
                                                )
                                            }

                                            Column(
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                val todayLabel = stringResource(string.today)
                                                val currentLocale = LocalConfiguration.current.locales[0]
                                                val nowLabel = stringResource(string.now).replaceFirstChar { if (it.isLowerCase()) it.titlecase(currentLocale) else it.toString() }
                                                val tempText = if (mode == WeatherViewMode.TODAY) {
                                                    if (weatherState.maxTemp != null && weatherState.minTemp != null) {
                                                        "$todayLabel ${weatherState.maxTemp.replace("+", "")}/${weatherState.minTemp.replace("+", "")}"
                                                    } else {
                                                        weatherState.temperature.replace("+", "")
                                                    }
                                                } else {
                                                    "$nowLabel ${weatherState.temperature.replace("+", "")}"
                                                }
                                                FadingMarqueeText(
                                                    text = tempText,
                                                    fontSize = eventTitleFontSize,
                                                    fontWeight = FontWeight.Bold,
                                                    color = baseColor
                                                )
                                                FadingMarqueeText(
                                                    text = conditionText,
                                                    fontSize = subtitleFontSize,
                                                    color = baseColor.copy(alpha = 0.7f)
                                                )
                                            }
                                        }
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
                                                        // Fallback to opening calendar at specific time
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
                                            calInfo?.color?.let { Color(it) } ?: baseColor.copy(alpha = 0.5f)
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
                                                color = baseColor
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
                                                color = baseColor.copy(alpha = 0.7f)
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
                                        tint = if (pagerState.currentPage > 0) baseColor.copy(alpha = 0.5f) else baseColor.copy(alpha = 0.15f),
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

                                    // The counter is the pull-page handle: a short press expands the
                                    // list, while a long press keeps working as before. The arrows
                                    // keep their own tap = scroll one page behaviour.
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
                                                calendarColor = baseColor.copy(alpha = 0.7f),
                                                calendarTextColor = if (isWallpaperDark) Color.White else Color.Black,
                                                modifier = Modifier.padding(bottom = SmallPadding)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier.fillMaxWidth().padding(bottom = SmallPadding).height(ExtraLargeSpacing),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${pagerState.currentPage}/${calendarEvents.size}",
                                                    color = baseColor.copy(alpha = 0.5f),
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
                                        tint = if (pagerState.currentPage < calendarEvents.size) baseColor.copy(alpha = 0.5f) else baseColor.copy(alpha = 0.15f),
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
    onDeleteButtonBoundsChanged: (Rect) -> Unit,
    modifier: Modifier = Modifier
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
        // Plain map, not snapshot state. It was written during composition on every pass with a
        // fresh CachedTabInfo instance, which counted as a change and invalidated the tab strip
        // that reads it, causing extra recompositions. It is only a fallback for tabs that are
        // leaving, and the change that makes a tab leave already recomposes this scope.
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
            //    leaving tab back where it was, so it collapses in place instead of jumping.
            val newDisplayed = sortedAppPackages.toMutableList()
            var anchor: String? = null
            for (pkg in displayedPackages) {
                if (pkg in currentSet) {
                    anchor = pkg
                    continue
                }
                val insertAt = if (pkg in special) {
                    // Keep special tabs after all normal tabs and in their fixed order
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
                    .height(ExtraBigSpacing)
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

    // Check if the event is currently active (ongoing)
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

/**
 * A small round toggle in the bottom-right corner that pins the At a Glance event list.
 *
 * M3 filled / tonal fill pair: solid `primary` when pinned, opaque `secondaryContainer` when
 * not, so the state reads at a glance against any wallpaper.
 */
@Composable
private fun PinEventListButton(
    pinned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // pinned   = filled  -> primary / onPrimary
    // unpinned = tonal   -> secondaryContainer / onSecondaryContainer
    //
    // Both fills are fully opaque (no alpha on the container), so the untoggled state never
    // depends on what the wallpaper happens to be behind it.
    val colorScheme = MaterialTheme.colorScheme
    val fillColor = if (pinned) colorScheme.primary else colorScheme.primaryContainer
    val contentColor = if (pinned) colorScheme.onPrimary else colorScheme.onPrimaryContainer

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

/**
 * Opens the system calendar at [event]. Falls back to the calendar's time view (which jumps to
 * the event's start) when no deep link is available for the event itself.
 */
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
            // Nothing to open the calendar with; ignore.
        }
    }
}

/**
 * At a Glance, expanded: the weather on top and every event below it in a scrolling list.
 * Tapping a row either jumps the pager to that page (default layout) or, when
 * [openEventsDirectly] is set, opens the calendar event straight away - which is what the pinned
 * event list does so tapping an event never falls back to At a Glance.
 */
@Composable
private fun GlanceEventList(
    calendarEvents: List<CalendarEvent>,
    availableCalendars: List<CalendarInfo>,
    weatherState: WeatherState,
    weatherIconRes: Int,
    timeFormatter: SimpleDateFormat,
    baseColor: Color,
    titleFontSize: TextUnit,
    subtitleFontSize: TextUnit,
    onPick: (page: Int) -> Unit,
    openEventsDirectly: Boolean = false,
    modifier: Modifier = Modifier
) {
    val todayLabel = stringResource(string.today)
    val tomorrowLabel = stringResource(string.tomorrow)
    val allDayLabel = stringResource(string.all_day)
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(LargeMediumSpacing),
        contentPadding = PaddingValues(vertical = SmallPadding)
    ) {
        item {
            val conditionText = weatherState.dailyCondition ?: weatherState.condition
            val tempText = if (weatherState.maxTemp != null && weatherState.minTemp != null) {
                "$todayLabel ${weatherState.maxTemp.replace("+", "")}/${weatherState.minTemp.replace("+", "")}"
            } else {
                weatherState.temperature.replace("+", "")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onPick(0) }
            ) {
                Image(
                    painter = painterResource(id = weatherIconRes),
                    contentDescription = null,
                    modifier = Modifier.size(BigSpacing)
                )
                Column(verticalArrangement = Arrangement.Center, modifier = Modifier.weight(1f)) {
                    Text(
                        text = tempText,
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        color = baseColor,
                        fontFamily = mainFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = conditionText,
                        fontSize = subtitleFontSize,
                        color = baseColor.copy(alpha = 0.7f),
                        fontFamily = mainFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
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