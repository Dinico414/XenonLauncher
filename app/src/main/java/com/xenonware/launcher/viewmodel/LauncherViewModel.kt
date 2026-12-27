package com.xenonware.launcher.viewmodel

import android.Manifest
import android.accounts.Account
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentCallbacks2
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.content.pm.ShortcutInfo
import android.content.res.Configuration
import android.content.res.Resources
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.hardware.camera2.CameraManager
import android.location.Location
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.provider.CalendarContract
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.MediaStore
import android.provider.MediaStore.Files.FileColumns
import android.provider.Telephony
import android.telecom.TelecomManager
import android.util.Log
import android.util.Size
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntSize
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.xenonware.launcher.R
import com.xenonware.launcher.SplitScreenPickerActivity
import com.xenonware.launcher.accessibility.XenonAccessibilityService
import com.xenonware.launcher.data.AppPrediction
import com.xenonware.launcher.data.AppPredictionEngine
import com.xenonware.launcher.data.AppUsageRepository
import com.xenonware.launcher.data.DismissDuration
import com.xenonware.launcher.data.DismissedPrediction
import com.xenonware.launcher.data.LauncherCache
import com.xenonware.launcher.data.PinnedShortcutStore
import com.xenonware.launcher.data.SharedPreferenceManager
import com.xenonware.launcher.media.MediaControllerManager
import com.xenonware.launcher.media.MediaState
import com.xenonware.launcher.model.AppInfo
import com.xenonware.launcher.model.AppOverride
import com.xenonware.launcher.model.AppWidgetGroup
import com.xenonware.launcher.model.FabAction
import com.xenonware.launcher.model.SearchHistoryEntry
import com.xenonware.launcher.model.SearchHistoryType
import com.xenonware.launcher.model.SearchResult
import com.xenonware.launcher.model.ShortcutKeys
import com.xenonware.launcher.model.WidgetItem
import com.xenonware.launcher.model.WidgetPickerItemData
import com.xenonware.launcher.model.key
import com.xenonware.launcher.notification.NotificationManager
import com.xenonware.launcher.notification.XenonNotificationService
import com.xenonware.launcher.pages.PageRegistry
import com.xenonware.launcher.ui.res.IconShape
import com.xenonware.launcher.util.AppBubble
import com.xenonware.launcher.util.AppDrawerGridSize
import com.xenonware.launcher.util.AppFreeform
import com.xenonware.launcher.util.AudioSpectrumAnalyzer
import com.xenonware.launcher.util.ClockFont
import com.xenonware.launcher.util.ColorUtils
import com.xenonware.launcher.util.PrivilegedShell
import com.xenonware.launcher.util.compactWidgetPages
import com.xenonware.launcher.util.generateCustomIcon
import com.xenonware.launcher.util.getIconPackMap
import com.xenonware.launcher.util.loadIconFromPack
import com.xenonware.launcher.util.matches
import com.xenonware.launcher.util.matchesSearch
import com.xenonware.launcher.util.normalizeIcon
import com.xenonware.launcher.util.orderedDefaultDockPackages
import com.xenonware.launcher.util.widgetPageCount
import com.xenonware.launcher.weather.WeatherPresentation
import com.xenonware.launcher.weather.WeatherRefreshSignal
import com.xenonware.launcher.weather.model.WeatherLocation
import com.xenonware.launcher.weather.source.OpenMeteoWeatherSource
import com.xenonware.launcher.weather.source.OvercastContract
import com.xenonware.launcher.weather.source.OvercastWeatherSource
import com.xenonware.launcher.weather.model.WeatherSnapshot
import com.xenonware.launcher.weather.source.WeatherSourceException
import com.xenonware.launcher.weather.source.WeatherSourceRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Collections
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

data class WeatherState(
    val temperature: String,
    val condition: String,
    val maxTemp: String? = null,
    val minTemp: String? = null,
    val dailyCondition: String? = null,
    /** Overcast's icon for the current condition, as a content URI. Null for other sources. */
    val iconUri: String? = null,
    /** True when [iconUri] is a single-colour glyph that should be tinted by the caller. */
    val iconTintable: Boolean = false,
)

data class CalendarInfo(
    val id: String,
    val name: String,
    val color: Int,
    val accountName: String,
    val syncEvents: Boolean = true,
    val visible: Boolean = true,
    val accountType: String = "",
)

data class CalendarEvent(
    val id: Long,
    val title: String,
    val startTime: Long,
    val endTime: Long,
    val location: String?,
    val isAllDay: Boolean,
    val calendarId: String,
    val color: Int? = null,
)

data class UnpinnedAppEvent(
    val appKey: String,
    val appLabel: String,
    val originalIndex: Int,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "LauncherViewModel"

        const val HOME_PAGE_INDEX = 1

        private const val DAY_MILLIS = 24 * 60 * 60 * 1000L

        private const val SUGGESTION_LIMIT = 8
        private const val SUGGESTION_CANDIDATE_LIMIT = 20
        private const val SUGGESTION_REFRESH_INTERVAL_MS = 10L * 60 * 1000

        private const val LOCATION_MAX_AGE_MS = 30L * 60 * 1000
        private const val LOCATION_FIX_TIMEOUT_MS = 10_000L

        private const val WEATHER_TTL_MS = 15L * 60 * 1000

        private const val PACKAGE_EVENT_DEBOUNCE_MS = 500L

        private const val RESOLVER_PACKAGE = "android"

        private const val CALENDAR_DEBOUNCE_MS = 250L

        private val sharedApps = MutableStateFlow<List<AppInfo>>(emptyList())

        val launchableApps: StateFlow<List<AppInfo>> = sharedApps

        private val appReloadRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

        val appReloads: SharedFlow<Unit> = appReloadRequests

        fun requestAppReload() {
            appReloadRequests.tryEmit(Unit)
        }
    }

    private val prefManager = SharedPreferenceManager(application)

    private val cache = LauncherCache(application)

    private val initialized = AtomicBoolean(false)

    private val _isForeground = MutableStateFlow(false)

    private var foregroundReceiversRegistered = false

    @Volatile
    private var appsDirty = false

    @Volatile
    private var calendarDirty = false

    private var appsJob: Job? = null
    private var calendarJob: Job? = null
    private var weatherJob: Job? = null

    private val appMemCache = ConcurrentHashMap<String, LauncherCache.CachedApp>()

    private val syncAttemptedCalendars: MutableSet<String> =
        Collections.synchronizedSet(HashSet())

    private var torchCallback: CameraManager.TorchCallback? = null

    val audioAnalyzer = AudioSpectrumAnalyzer()

    private val _audioPermissionGranted = MutableStateFlow(hasAudioPermission())

    private val _isMediaPageVisible = MutableStateFlow(false)

    @Volatile
    private var lastConfigKey: String = ""

    private val configCallbacks = object : ComponentCallbacks2 {
        override fun onConfigurationChanged(newConfig: Configuration) {
            onConfigMaybeChanged()
        }

        @Deprecated("Deprecated in Java")
        override fun onLowMemory() {}

        override fun onTrimMemory(level: Int) {}
    }

    private val preferenceListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            "suggestion_excluded_packages" -> {
                _suggestionExcludedPackages.value = prefManager.suggestionExcludedPackages
                refreshSuggestions(force = true)
            }
            "app_suggestions_enabled" -> {
                _appSuggestionsEnabled.value = prefManager.appSuggestionsEnabled
                refreshSuggestions(force = true)
            }
            "is_grid_layout" -> _isGridLayout.value = prefManager.isGridLayout
            "app_drawer_grid_size" -> _appDrawerGridSize.value = AppDrawerGridSize.fromId(prefManager.appDrawerGridSize)
            "app_icon_size_scale" -> _appIconSizeScale.value = prefManager.appIconSizeScale
            "notification_badge_type" -> _notificationBadgeType.value = prefManager.notificationBadgeType
            "open_keyboard" -> _openKeyboard.value = prefManager.openKeyboard
            "open_keyboard_portrait_only" -> _openKeyboardPortraitOnly.value = prefManager.openKeyboardPortraitOnly
            "widget_columns_portrait", "widget_columns_landscape" -> {
                _widgetColumns.value = if (_isLandscape.value) prefManager.widgetColumnsLandscape else prefManager.widgetColumnsPortrait
            }
            "widget_layout_portrait", "widget_layout_landscape" -> loadWidgets()
            "advanced_search_enabled" -> _advancedSearchEnabled.value = prefManager.advancedSearchEnabled
            "search_history" -> _searchHistory.value = loadSearchHistory()
            "dock_safedraw_ime" -> _dockSafeDrawIme.value = prefManager.dockSafeDrawIme
            "dock_safedraw_ime_portrait_only" -> _dockSafeDrawImePortraitOnly.value = prefManager.dockSafeDrawImePortraitOnly
            "dock_safedraw_ime_hardware_keyboard_only" -> _dockSafeDrawImeHardwareKeyboardOnly.value = prefManager.dockSafeDrawImeHardwareKeyboardOnly
            "show_hidden_apps_in_search" -> _showHiddenAppsInSearch.value = prefManager.showHiddenAppsInSearch
            "hidden_apps" -> {
                _hiddenApps.value = prefManager.hiddenApps.toSet()
                loadApps()
            }
            "drawer_icon_shape" -> {
                _drawerIconShape.value = IconShape.valueOf(prefManager.drawerIconShape)
                loadApps()
            }
            "drawer_icon_shadow" -> _drawerIconShadow.value = prefManager.drawerIconShadow
            "app_labels_enabled" -> _appLabelsEnabled.value = prefManager.appLabelsEnabled
            "blur_enabled" -> _blurEnabled.value = prefManager.blurEnabled
            "glass_opacity" -> _glassOpacity.value = prefManager.glassOpacity
            "experimental_widget_adjustments_enabled" -> _experimentalWidgetAdjustmentsEnabled.value = prefManager.experimentalWidgetAdjustmentsEnabled
            "app_overrides" -> loadApps()
            "visible_calendars" -> {
                _visibleCalendars.value = prefManager.visibleCalendars
                loadCalendarEvents()
            }
            "visible_notification_apps" -> {
                _visibleNotificationApps.value = prefManager.visibleNotificationApps
            }
            "theme" -> _theme.value = prefManager.theme
            "blacked_out_mode_enabled" -> _blackedOutModeEnabled.value = prefManager.blackedOutModeEnabled
            "cover_theme_enabled" -> _coverThemeEnabled.value = prefManager.coverThemeEnabled
            "fab_single_tap_action" -> _fabSingleTapAction.value = FabAction.fromString(prefManager.fabSingleTapAction)
            "fab_double_tap_action" -> _fabDoubleTapAction.value = FabAction.fromString(prefManager.fabDoubleTapAction)
            "fab_long_press_action" -> _fabLongPressAction.value = FabAction.fromString(prefManager.fabLongPressAction)
            "fab_single_tap_value" -> _fabSingleTapValue.value = prefManager.fabSingleTapValue
            "fab_double_tap_value" -> _fabDoubleTapValue.value = prefManager.fabDoubleTapValue
            "fab_long_press_value" -> _fabLongPressValue.value = prefManager.fabLongPressValue
            "fab_swipe_up_action" -> _fabSwipeUpAction.value = FabAction.fromString(prefManager.fabSwipeUpAction)
            "fab_swipe_up_value" -> _fabSwipeUpValue.value = prefManager.fabSwipeUpValue
            "global_icon_pack" -> {
                _globalIconPack.value = prefManager.globalIconPack
                loadApps()
            }
            "show_clock_at_a_glance" -> _showClockAtAGlance.value = prefManager.showClockAtAGlance
            "clock_size_scale" -> _clockSizeScale.value = prefManager.clockSizeScale
            "clock_font" -> _clockFont.value = prefManager.clockFont
            "hide_at_a_glance" -> _hideAtAGlance.value = prefManager.hideAtAGlance
            "pin_event_list" -> _pinEventList.value = prefManager.pinEventList
            "infinite_scroll" -> _infiniteScroll.value = prefManager.infiniteScroll
            "dock_size_scale" -> _dockSizeScale.value = prefManager.dockSizeScale
            "dock_max_width" -> _dockMaxWidth.value = prefManager.dockMaxWidth
            "dock_swipe_pages" -> _dockSwipePages.value = prefManager.dockSwipePages
            "hide_dock_scrolling" -> _hideDockScrolling.value = prefManager.hideDockScrolling
            "hide_dock_scrolling_only_small" -> _hideDockScrollingOnlySmall.value = prefManager.hideDockScrollingOnlySmall
            "hide_dock_widgets" -> _hideDockWidgets.value = prefManager.hideDockWidgets
            "hide_dock_widgets_landscape_only" -> _hideDockWidgetsLandscapeOnly.value = prefManager.hideDockWidgetsLandscapeOnly
            "hide_dock_media" -> _hideDockMedia.value = prefManager.hideDockMedia
            "hide_dock_media_landscape_only" -> _hideDockMediaLandscapeOnly.value = prefManager.hideDockMediaLandscapeOnly
            "hide_dock_app_drawer" -> _hideDockInAppDrawer.value = prefManager.hideDockInAppDrawer
            "hide_action_button" -> _hideActionButton.value = prefManager.hideActionButton
            "move_web_search" -> _moveWebSearch.value = prefManager.moveWebSearch
            "show_mute_notifications" -> {
                _showMuteNotifications.value = prefManager.showMuteNotifications
                NotificationManager.showMuteNotifications = prefManager.showMuteNotifications
            }
            "show_permanent_notifications" -> {
                _showPermanentNotifications.value = prefManager.showPermanentNotifications
                NotificationManager.showPermanentNotifications = prefManager.showPermanentNotifications
            }
            "disable_grouping" -> {
                _disableGrouping.value = prefManager.disableGrouping
                NotificationManager.disableGrouping = prefManager.disableGrouping
            }
            "notification_delete_single_press" -> _notificationDeleteSinglePress.value = prefManager.notificationDeleteSinglePress
            "bubble_shortcut_enabled" -> {
                _bubbleShortcutEnabled.value = prefManager.bubbleShortcutEnabled
                _hasPrivilegedShell.value = PrivilegedShell.isUsable()
            }
            // Same as bubbles: the capability is re-probed because the drawer menu gates the
            // freeform entry on it, and access can be granted or revoked in Shizuku's own app.
            "freeform_shortcut_enabled" -> {
                _freeformShortcutEnabled.value = prefManager.freeformShortcutEnabled
                _hasPrivilegedShell.value = PrivilegedShell.isUsable()
                refreshWindowCapabilities()
            }
            "notification_indicator_type" -> _notificationIndicatorType.value = prefManager.notificationIndicatorType
            "notification_message_type" -> _notificationMessageType.value = prefManager.notificationMessageType
            "temp_unit" -> {
                viewModelScope.launch { updateWeatherOnce() }
            }
            "font_type" -> _fontType.value = prefManager.fontType
            "main_font_type" -> _mainFontType.value = prefManager.mainFontType
            "roboto_flex_settings" -> _robotoFlexSettings.value = prefManager.robotoFlexSettings
            "google_sans_flex_settings" -> _googleSansFlexSettings.value = prefManager.googleSansFlexSettings
            "app_menu_order" -> _appMenuOrder.value = prefManager.appMenuOrder
        }
    }

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val allApps: StateFlow<List<AppInfo>> = _allApps

    private val _hiddenApps = MutableStateFlow(prefManager.hiddenApps.toSet())
    val hiddenApps: StateFlow<Set<String>> = _hiddenApps

    private val _showHiddenAppsInSearch = MutableStateFlow(prefManager.showHiddenAppsInSearch)
    val showHiddenAppsInSearch: StateFlow<Boolean> = _showHiddenAppsInSearch

    private val _drawerIconShape = MutableStateFlow(IconShape.valueOf(prefManager.drawerIconShape))
    val drawerIconShape: StateFlow<IconShape> = _drawerIconShape

    private val _drawerIconShadow = MutableStateFlow(prefManager.drawerIconShadow)
    val drawerIconShadow: StateFlow<Boolean> = _drawerIconShadow

    private val _appLabelsEnabled = MutableStateFlow(prefManager.appLabelsEnabled)
    val appLabelsEnabled: StateFlow<Boolean> = _appLabelsEnabled

    private val _blurEnabled = MutableStateFlow(prefManager.blurEnabled)
    val blurEnabled: StateFlow<Boolean> = _blurEnabled

    private val _glassOpacity = MutableStateFlow(prefManager.glassOpacity)
    val glassOpacity: StateFlow<Float> = _glassOpacity

    private val _experimentalWidgetAdjustmentsEnabled = MutableStateFlow(prefManager.experimentalWidgetAdjustmentsEnabled)
    val experimentalWidgetAdjustmentsEnabled: StateFlow<Boolean> = _experimentalWidgetAdjustmentsEnabled

    private val _globalIconPack = MutableStateFlow(prefManager.globalIconPack)

    private val _pinnedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val pinnedApps: StateFlow<List<AppInfo>> = _pinnedApps

    private val _isGridLayout = MutableStateFlow(prefManager.isGridLayout)
    val isGridLayout: StateFlow<Boolean> = _isGridLayout

    private val _appDrawerGridSize = MutableStateFlow(AppDrawerGridSize.fromId(prefManager.appDrawerGridSize))
    val appDrawerGridSize: StateFlow<AppDrawerGridSize> = _appDrawerGridSize

    private val _appIconSizeScale = MutableStateFlow(prefManager.appIconSizeScale)
    val appIconSizeScale: StateFlow<Float> = _appIconSizeScale

    private val _notificationBadgeType = MutableStateFlow(prefManager.notificationBadgeType)
    val notificationBadgeType: StateFlow<Int> = _notificationBadgeType

    private val _openKeyboard = MutableStateFlow(prefManager.openKeyboard)
    val openKeyboard: StateFlow<Boolean> = _openKeyboard

    private val _openKeyboardPortraitOnly = MutableStateFlow(prefManager.openKeyboardPortraitOnly)
    val openKeyboardPortraitOnly: StateFlow<Boolean> = _openKeyboardPortraitOnly

    private val _recentlyOpened = MutableStateFlow<List<AppInfo>>(emptyList())
    val recentlyOpened: StateFlow<List<AppInfo>> = _recentlyOpened

    private val _suggestedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val suggestedApps: StateFlow<List<AppInfo>> = _suggestedApps

    private val appUsageRepository = AppUsageRepository(application, prefManager)
    private val predictionEngine = AppPredictionEngine()

    private var suggestionsJob: Job? = null

    @Volatile
    private var usageAccessGranted: Boolean = appUsageRepository.hasUsageAccess()

    private val _appSuggestionsEnabled = MutableStateFlow(prefManager.appSuggestionsEnabled)
    val appSuggestionsEnabled: StateFlow<Boolean> = _appSuggestionsEnabled

    private val _suggestionExcludedPackages =
        MutableStateFlow(prefManager.suggestionExcludedPackages)
    val suggestionExcludedPackages: StateFlow<List<String>> = _suggestionExcludedPackages

    private val suggestionsJson = Json { ignoreUnknownKeys = true }

    private val _isLandscape = MutableStateFlow(false)
    val isLandscape: StateFlow<Boolean> = _isLandscape

    private val _widgetColumns = MutableStateFlow(prefManager.widgetColumnsPortrait)
    val widgetColumns: StateFlow<Int> = _widgetColumns

    private val _widgets = MutableStateFlow<List<WidgetItem>>(emptyList())
    val widgets: StateFlow<List<WidgetItem>> = _widgets

    private val _widgetPage = MutableStateFlow(prefManager.widgetPage.coerceAtLeast(0))
    val widgetPage: StateFlow<Int> = _widgetPage

    private val _installedWidgets = MutableStateFlow<Map<AppWidgetGroup, List<WidgetPickerItemData>>>(emptyMap())
    val installedWidgets: StateFlow<Map<AppWidgetGroup, List<WidgetPickerItemData>>> = _installedWidgets

    private val _advancedSearchEnabled = MutableStateFlow(prefManager.advancedSearchEnabled)
    val advancedSearchEnabled: StateFlow<Boolean> = _advancedSearchEnabled

    private val _dockSafeDrawIme = MutableStateFlow(prefManager.dockSafeDrawIme)
    val dockSafeDrawIme: StateFlow<Boolean> = _dockSafeDrawIme

    private val _dockSafeDrawImePortraitOnly = MutableStateFlow(prefManager.dockSafeDrawImePortraitOnly)
    val dockSafeDrawImePortraitOnly: StateFlow<Boolean> = _dockSafeDrawImePortraitOnly

    private val _dockSafeDrawImeHardwareKeyboardOnly = MutableStateFlow(prefManager.dockSafeDrawImeHardwareKeyboardOnly)
    val dockSafeDrawImeHardwareKeyboardOnly: StateFlow<Boolean> = _dockSafeDrawImeHardwareKeyboardOnly

    private val _searchHistory = MutableStateFlow(loadSearchHistory())
    val searchHistory: StateFlow<List<SearchHistoryEntry>> = _searchHistory

    private val _configShortcutType = MutableStateFlow<ShortcutType?>(null)
    val configShortcutType: StateFlow<ShortcutType?> = _configShortcutType

    private val _theme = MutableStateFlow(prefManager.theme)
    val theme: StateFlow<Int> = _theme

    private val _fabSingleTapAction = MutableStateFlow(FabAction.fromString(prefManager.fabSingleTapAction))
    val fabSingleTapAction: StateFlow<FabAction> = _fabSingleTapAction

    private val _fabDoubleTapAction = MutableStateFlow(FabAction.fromString(prefManager.fabDoubleTapAction))
    val fabDoubleTapAction: StateFlow<FabAction> = _fabDoubleTapAction

    private val _fabLongPressAction = MutableStateFlow(FabAction.fromString(prefManager.fabLongPressAction))
    val fabLongPressAction: StateFlow<FabAction> = _fabLongPressAction

    private val _fabSingleTapValue = MutableStateFlow(prefManager.fabSingleTapValue)
    val fabSingleTapValue: StateFlow<String> = _fabSingleTapValue

    private val _fabDoubleTapValue = MutableStateFlow(prefManager.fabDoubleTapValue)
    val fabDoubleTapValue: StateFlow<String> = _fabDoubleTapValue

    private val _fabLongPressValue = MutableStateFlow(prefManager.fabLongPressValue)
    val fabLongPressValue: StateFlow<String> = _fabLongPressValue

    private val _fabSwipeUpAction = MutableStateFlow(FabAction.fromString(prefManager.fabSwipeUpAction))
    val fabSwipeUpAction: StateFlow<FabAction> = _fabSwipeUpAction

    private val _fabSwipeUpValue = MutableStateFlow(prefManager.fabSwipeUpValue)
    val fabSwipeUpValue: StateFlow<String> = _fabSwipeUpValue

    private val _isAppDrawerVisible = MutableStateFlow(false)
    val isAppDrawerVisible: StateFlow<Boolean> = _isAppDrawerVisible

    private val _showClockAtAGlance = MutableStateFlow(prefManager.showClockAtAGlance)
    val showClockAtAGlance: StateFlow<Boolean> = _showClockAtAGlance

    private val _clockSizeScale = MutableStateFlow(prefManager.clockSizeScale)
    val clockSizeScale: StateFlow<Float> = _clockSizeScale

    private val _clockFont = MutableStateFlow(prefManager.clockFont)
    val clockFont: StateFlow<ClockFont> = _clockFont

    private val _hideAtAGlance = MutableStateFlow(prefManager.hideAtAGlance)
    val hideAtAGlance: StateFlow<Boolean> = _hideAtAGlance

    private val _pinEventList = MutableStateFlow(prefManager.pinEventList)
    val pinEventList: StateFlow<Boolean> = _pinEventList

    fun setPinEventList(enabled: Boolean) {
        prefManager.pinEventList = enabled
        _pinEventList.value = enabled
    }

    private val _infiniteScroll = MutableStateFlow(prefManager.infiniteScroll)
    val infiniteScroll: StateFlow<Boolean> = _infiniteScroll

    private val _pageRegistry = MutableStateFlow(PageRegistry.build(prefManager))

    val pageRegistry: StateFlow<PageRegistry> = _pageRegistry

    fun refreshPageRegistry() {
        _pageRegistry.value = PageRegistry.build(prefManager)
    }

    private val _dockSizeScale = MutableStateFlow(prefManager.dockSizeScale)
    val dockSizeScale: StateFlow<Float> = _dockSizeScale

    private val _dockMaxWidth = MutableStateFlow(prefManager.dockMaxWidth)
    val dockMaxWidth: StateFlow<Int> = _dockMaxWidth

    private val _dockSwipePages = MutableStateFlow(prefManager.dockSwipePages)
    val dockSwipePages: StateFlow<Boolean> = _dockSwipePages

    private val _hideDockScrolling = MutableStateFlow(prefManager.hideDockScrolling)
    val hideDockScrolling: StateFlow<Boolean> = _hideDockScrolling

    private val _hideDockScrollingOnlySmall = MutableStateFlow(prefManager.hideDockScrollingOnlySmall)
    val hideDockScrollingOnlySmall: StateFlow<Boolean> = _hideDockScrollingOnlySmall

    private val _hideDockWidgets = MutableStateFlow(prefManager.hideDockWidgets)
    val hideDockWidgets: StateFlow<Boolean> = _hideDockWidgets

    private val _hideDockWidgetsLandscapeOnly = MutableStateFlow(prefManager.hideDockWidgetsLandscapeOnly)
    val hideDockWidgetsLandscapeOnly: StateFlow<Boolean> = _hideDockWidgetsLandscapeOnly

    private val _hideDockMedia = MutableStateFlow(prefManager.hideDockMedia)
    val hideDockMedia: StateFlow<Boolean> = _hideDockMedia

    private val _hideDockMediaLandscapeOnly = MutableStateFlow(prefManager.hideDockMediaLandscapeOnly)
    val hideDockMediaLandscapeOnly: StateFlow<Boolean> = _hideDockMediaLandscapeOnly

    private val _hideDockInAppDrawer = MutableStateFlow(prefManager.hideDockInAppDrawer)
    val hideDockInAppDrawer: StateFlow<Boolean> = _hideDockInAppDrawer

    private val _unpinEvent = MutableSharedFlow<UnpinnedAppEvent>(extraBufferCapacity = 1)
    val unpinEvent: SharedFlow<UnpinnedAppEvent> = _unpinEvent.asSharedFlow()

    private val _hideActionButton = MutableStateFlow(prefManager.hideActionButton)
    val hideActionButton: StateFlow<Boolean> = _hideActionButton

    private val _moveWebSearch = MutableStateFlow(prefManager.moveWebSearch)
    val moveWebSearch: StateFlow<Boolean> = _moveWebSearch

    private val _showMuteNotifications = MutableStateFlow(prefManager.showMuteNotifications)
    val showMuteNotifications: StateFlow<Boolean> = _showMuteNotifications

    private val _showPermanentNotifications = MutableStateFlow(prefManager.showPermanentNotifications)
    val showPermanentNotifications: StateFlow<Boolean> = _showPermanentNotifications

    private val _disableGrouping = MutableStateFlow(prefManager.disableGrouping)
    val disableGrouping: StateFlow<Boolean> = _disableGrouping

    private val _notificationDeleteSinglePress = MutableStateFlow(prefManager.notificationDeleteSinglePress)
    val notificationDeleteSinglePress: StateFlow<Boolean> = _notificationDeleteSinglePress

    private val _notificationIndicatorType = MutableStateFlow(prefManager.notificationIndicatorType)
    val notificationIndicatorType: StateFlow<Int> = _notificationIndicatorType

    private val _notificationMessageType = MutableStateFlow(prefManager.notificationMessageType)
    val notificationMessageType: StateFlow<Int> = _notificationMessageType

    private val _fontType = MutableStateFlow(prefManager.fontType)
    val fontType: StateFlow<Int> = _fontType

    private val _mainFontType = MutableStateFlow(prefManager.mainFontType)
    val mainFontType: StateFlow<Int> = _mainFontType

    private val _robotoFlexSettings = MutableStateFlow(prefManager.robotoFlexSettings)
    val robotoFlexSettings: StateFlow<String> = _robotoFlexSettings

    private val _googleSansFlexSettings = MutableStateFlow(prefManager.googleSansFlexSettings)
    val googleSansFlexSettings: StateFlow<String> = _googleSansFlexSettings

    private val _appMenuOrder = MutableStateFlow(prefManager.appMenuOrder)
    val appMenuOrder: StateFlow<List<String>> = _appMenuOrder

    private val _bubbleShortcutEnabled = MutableStateFlow(prefManager.bubbleShortcutEnabled)
    val bubbleShortcutEnabled: StateFlow<Boolean> = _bubbleShortcutEnabled

    private val _freeformShortcutEnabled = MutableStateFlow(prefManager.freeformShortcutEnabled)
    val freeformShortcutEnabled: StateFlow<Boolean> = _freeformShortcutEnabled

    private val _hasPrivilegedShell = MutableStateFlow(PrivilegedShell.isUsable())
    val hasPrivilegedShell: StateFlow<Boolean> = _hasPrivilegedShell

    private val _bubbleSupported = MutableStateFlow(false)
    val bubbleSupported: StateFlow<Boolean> = _bubbleSupported

    private fun refreshWindowCapabilities() {
        viewModelScope.launch {
            val usable = withContext(Dispatchers.IO) { PrivilegedShell.isUsable() }
            _hasPrivilegedShell.value = usable
            _bubbleSupported.value = withContext(Dispatchers.IO) {
                AppBubble.isDeviceSupported(privilegedUsable = usable)
            }
        }
    }

    fun setAppDrawerVisible(visible: Boolean) {
        _isAppDrawerVisible.value = visible
        if (visible) {
            AppBubble.invalidate()
            refreshWindowCapabilities()
        }
    }

    private val _blackedOutModeEnabled = MutableStateFlow(prefManager.blackedOutModeEnabled)
    val blackedOutModeEnabled: StateFlow<Boolean> = _blackedOutModeEnabled

    private val _isBooting = MutableStateFlow(false)
    val isBooting: StateFlow<Boolean> = _isBooting

    fun setBooting(booting: Boolean) {
        _isBooting.value = booting
        if (!booting) finishInitialization()
    }

    private val _coverThemeEnabled = MutableStateFlow(prefManager.coverThemeEnabled)
    val coverThemeEnabled: StateFlow<Boolean> = _coverThemeEnabled

    fun isCoverThemeApplied(size: IntSize): Boolean {
        return prefManager.isCoverThemeApplied(size)
    }

    enum class ShortcutType { TIME, DATE, WEATHER }

    fun setConfigShortcut(type: ShortcutType?) {
        _configShortcutType.value = type
    }

    fun handleShortcutClick(type: ShortcutType) {
        val shortcut = when (type) {
            ShortcutType.TIME -> prefManager.timeShortcut
            ShortcutType.DATE -> prefManager.dateShortcut
            ShortcutType.WEATHER -> prefManager.weatherShortcut
        }

        if (shortcut.isEmpty()) {
            _configShortcutType.value = type
        } else {
            executeShortcut(shortcut)
        }
    }

    private fun executeShortcut(shortcut: String) {
        val context = getApplication<Application>()
        if (shortcut.startsWith("link:")) {
            val url = shortcut.substring(5)
            try {
                val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {}
        } else if (shortcut.startsWith("app:")) {
            val pkg = shortcut.substring(4)
            launchApp(pkg)
        }
    }

    fun saveShortcut(type: ShortcutType, value: String) {
        when (type) {
            ShortcutType.TIME -> prefManager.timeShortcut = value
            ShortcutType.DATE -> prefManager.dateShortcut = value
            ShortcutType.WEATHER -> prefManager.weatherShortcut = value
        }
        _configShortcutType.value = null
    }

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults

    private var searchJob: Job? = null

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val pkg = intent?.data?.schemeSpecificPart
            val replacing = intent?.getBooleanExtra(Intent.EXTRA_REPLACING, false) == true

            if (intent?.action == Intent.ACTION_PACKAGE_REMOVED && !replacing && pkg != null) {
                removePackageNow(pkg)
            }

            if (_isForeground.value) loadApps(PACKAGE_EVENT_DEBOUNCE_MS) else appsDirty = true
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level != -1 && scale != -1) {
                _batteryLevel.value = level.toFloat() / scale.toFloat()
            }
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            _isCharging.value = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
        }
    }

    val mediaControllerManager = MediaControllerManager(application)
    val mediaState: MediaState get() = mediaControllerManager.mediaState

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(application)

    private var lastWeatherLocation: Location? = null

    val notificationCount = NotificationManager.notificationCount
    val notifications = NotificationManager.notifications

    fun dismissNotification(key: String) {
        NotificationManager.removeNotificationOptimistically(key)
        XenonNotificationService.dismissNotification(key)
    }

    fun dismissAllNotifications() {
        NotificationManager.removeAllNotificationsOptimistically()
        XenonNotificationService.dismissAllNotifications()
    }

    fun dismissNotificationsByPackage(packageName: String) {
        NotificationManager.removeNotificationsByPackageOptimistically(packageName)
        XenonNotificationService.dismissNotificationsByPackage(packageName)
    }

    fun dismissMutedNotifications() {
        NotificationManager.removeMutedOptimistically()
        XenonNotificationService.dismissMuted()
    }

    fun dismissPermanentNotifications() {
        XenonNotificationService.dismissPermanent()
    }

    private val _replyingNotificationKey = MutableStateFlow<String?>(null)
    val replyingNotificationKey: StateFlow<String?> = _replyingNotificationKey

    fun setReplyingNotification(key: String?) {
        _replyingNotificationKey.value = key
    }

    private val _currentTime = MutableStateFlow(nowToMinute())
    val currentTime: StateFlow<LocalDateTime> = _currentTime

    private val cachedWeather = cache.loadWeather()

    @Volatile
    private var lastWeatherFetch: Long = cachedWeather?.fetchedAt ?: 0L

    @Volatile
    private var lastWeatherKey: String? = cachedWeather?.unitKey

    private val _weatherState = MutableStateFlow(
        cachedWeather?.state ?: WeatherState(
            temperature = application.getString(R.string.no_weather_data),
            condition = ""
        )
    )
    val weatherState: StateFlow<WeatherState> = _weatherState

    private val _missingOvercastPermission = MutableStateFlow(false)
    val missingOvercastPermission: StateFlow<Boolean> = _missingOvercastPermission

    private val _batteryLevel = MutableStateFlow(1f)
    val batteryLevel: StateFlow<Float> = _batteryLevel

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging

    private val _isFlashlightOn = MutableStateFlow(false)

    private val cameraManager by lazy { application.getSystemService(Context.CAMERA_SERVICE) as CameraManager }
    private var cameraId: String? = null

    private val _calendarEvents = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val calendarEvents: StateFlow<List<CalendarEvent>> = _calendarEvents

    private val _availableCalendars = MutableStateFlow<List<CalendarInfo>>(emptyList())
    val availableCalendars: StateFlow<List<CalendarInfo>> = _availableCalendars

    private val _showCalendarSelectionDialog = MutableStateFlow(false)
    val showCalendarSelectionDialog: StateFlow<Boolean> = _showCalendarSelectionDialog

    private val _visibleCalendars = MutableStateFlow(prefManager.visibleCalendars)
    val visibleCalendars: StateFlow<List<String>> = _visibleCalendars

    private val _unsyncedSelectedCalendars = MutableStateFlow<List<CalendarInfo>>(emptyList())

    private val _showNotificationManagerDialog = MutableStateFlow(false)
    val showNotificationManagerDialog: StateFlow<Boolean> = _showNotificationManagerDialog

    private val _visibleNotificationApps = MutableStateFlow(prefManager.visibleNotificationApps)
    val visibleNotificationApps: StateFlow<List<String>> = _visibleNotificationApps

    private val _nextAlarm = MutableStateFlow<AlarmManager.AlarmClockInfo?>(null)
    val nextAlarm: StateFlow<AlarmManager.AlarmClockInfo?> = _nextAlarm

    private val _navigationEvents = MutableSharedFlow<Int>(replay = 1)
    val navigationEvents: SharedFlow<Int> = _navigationEvents

    fun onHomePressed(currentPage: Int) {
        viewModelScope.launch {
            _isAppDrawerVisible.value = false
            val home = _pageRegistry.value.homeIndex
            if (currentPage != home) {
                delay(100.milliseconds)
                _navigationEvents.emit(home)
            }
        }
    }

    fun updateNextAlarm() {
        val am = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        _nextAlarm.value = am.nextAlarmClock
    }

    val activeTimers = NotificationManager.notifications.map { list ->
        list.filter { it.isTimer }
    }

    val activeStopwatches = NotificationManager.notifications.map { list ->
        list.filter { it.isStopwatch }
    }

    private val alarmReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateNextAlarm()
        }
    }

    val timeFormatter: DateTimeFormatter? = DateTimeFormatter.ofPattern("HH:mm")
    val dateFormatter: DateTimeFormatter? = DateTimeFormatter.ofPattern("EEE, MMM d")

    private var calendarObserver: ContentObserver? = null
    private var overcastWeatherObserver: ContentObserver? = null

    private val timeTickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            _currentTime.value = nowToMinute()
            loadCalendarEvents()
        }
    }

    init {
        prefManager.registerListener(preferenceListener)

        NotificationManager.showMuteNotifications = prefManager.showMuteNotifications
        NotificationManager.showPermanentNotifications = prefManager.showPermanentNotifications
        NotificationManager.disableGrouping = prefManager.disableGrouping

        lastConfigKey = currentConfigKey()
        restoreCachedCalendarEvents()
        startTimeUpdates()

        viewModelScope.launch {
            appReloads.collect {
                if (!initialized.get()) return@collect
                if (_isForeground.value) loadApps(PACKAGE_EVENT_DEBOUNCE_MS) else appsDirty = true
            }
        }

        finishInitialization()
    }

    private fun finishInitialization() {
        if (!initialized.compareAndSet(false, true)) return

        loadApps()
        loadWidgets()
        loadInstalledWidgets()
        startMediaUpdates()
        startWeatherUpdates()
        loadAvailableCalendars()
        loadCalendarEvents()
        setupCalendarObserver()
        setupOvercastObserver()
        updateNextAlarm()

        val application = getApplication<Application>()
        try {
            cameraId = cameraManager.cameraIdList.firstOrNull()
            val callback = object : CameraManager.TorchCallback() {
                override fun onTorchModeChanged(id: String, enabled: Boolean) {
                    if (id == cameraId) _isFlashlightOn.value = enabled
                }
            }
            cameraManager.registerTorchCallback(callback, Handler(Looper.getMainLooper()))
            torchCallback = callback
        } catch (_: Exception) {}

        val packageFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        application.registerReceiver(packageReceiver, packageFilter)
        application.registerReceiver(alarmReceiver, IntentFilter(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED))
        application.registerComponentCallbacks(configCallbacks)

        if (_isForeground.value) registerForegroundReceivers()
    }

    // ---------------------------------------------------------------------------------
    // Foreground / background
    // ---------------------------------------------------------------------------------

    fun setForeground(foreground: Boolean) {
        if (_isForeground.value == foreground) return
        _isForeground.value = foreground

        if (foreground) {
            _currentTime.value = nowToMinute()
            onConfigMaybeChanged()
            registerForegroundReceivers()
            updateNextAlarm()
            loadAvailableCalendars()
            loadCalendarEvents()
            calendarDirty = false
            if (appsDirty || PinnedShortcutStore.wasRecentlyAccepted()) {
                appsDirty = false
                loadApps()
            }
            _audioPermissionGranted.value = hasAudioPermission()
            syncAudioAnalyzer()
            refreshSuggestions()
        } else {
            unregisterForegroundReceivers()
            viewModelScope.launch(Dispatchers.IO) {
                audioAnalyzer.stop()
            }
            calendarJob?.cancel()
            searchJob?.cancel()
        }
    }

    private fun registerForegroundReceivers() {
        if (foregroundReceiversRegistered || !initialized.get()) return
        val application = getApplication<Application>()

        application.registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        val timeFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        application.registerReceiver(timeTickReceiver, timeFilter)

        val providerFilter = IntentFilter(Intent.ACTION_PROVIDER_CHANGED).apply {
            addDataScheme("content")
            addDataAuthority("com.android.calendar", null)
        }
        ContextCompat.registerReceiver(
            application,
            timeTickReceiver,
            providerFilter,
            ContextCompat.RECEIVER_EXPORTED
        )
        foregroundReceiversRegistered = true
    }

    private fun unregisterForegroundReceivers() {
        if (!foregroundReceiversRegistered) return
        val application = getApplication<Application>()
        try { application.unregisterReceiver(batteryReceiver) } catch (_: Exception) {}
        try { application.unregisterReceiver(timeTickReceiver) } catch (_: Exception) {}
        foregroundReceiversRegistered = false
    }

    override fun onCleared() {
        prefManager.unregisterListener(preferenceListener)
        val application = getApplication<Application>()
        unregisterForegroundReceivers()
        audioAnalyzer.release()
        if (initialized.get()) {
            try { application.unregisterReceiver(packageReceiver) } catch (_: Exception) {}
            try { application.unregisterReceiver(alarmReceiver) } catch (_: Exception) {}
            try { application.unregisterComponentCallbacks(configCallbacks) } catch (_: Exception) {}
        }
        torchCallback?.let {
            try { cameraManager.unregisterTorchCallback(it) } catch (_: Exception) {}
        }
        calendarObserver?.let {
            try { application.contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
        }
        overcastWeatherObserver?.let {
            try { application.contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
        }
    }

    // ---------------------------------------------------------------------------------
    // Weather
    // ---------------------------------------------------------------------------------

    private fun isMetric(): Boolean = when (prefManager.tempUnit) {
        1 -> true
        2 -> false
        else -> Locale.getDefault().country != "US"
    }

    private fun currentWeatherKey(): String =
        "${if (isMetric()) "C" else "F"}|${Locale.getDefault().language}"

    private fun startWeatherUpdates() {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            var failures = 0
            while (true) {
                _isForeground.first { it }

                val context = getApplication<Application>()
                val overcast = OvercastContract.isInstalled(context)

                val age = System.currentTimeMillis() - lastWeatherFetch
                val fresh = !overcast && (age in 0 until WEATHER_TTL_MS && lastWeatherKey == currentWeatherKey())
                if (fresh) {
                    // Overcast tells us when it has new weather, so wait on that too rather than
                    // sleeping the whole TTL out.
                    val signaled = withTimeoutOrNull((WEATHER_TTL_MS - age).milliseconds) {
                        WeatherRefreshSignal.requests.first()
                        true
                    } ?: false
                    if (signaled) {
                        updateWeatherOnce()
                    }
                    continue
                }

                val gotReading = updateWeatherOnce()
                if (gotReading) {
                    failures = 0
                } else {
                    failures++
                    delay(minOf(15, 1 shl (failures - 1).coerceAtMost(4)).minutes)
                }
            }
        }
    }

    /**
     * Asks the configured [WeatherSource] for a reading and publishes it.
     *
     * The source layer is the ONLY place that knows where weather comes from, so swapping in an
     * Overcast-fed source later needs no change here.
     */
    private suspend fun updateWeatherOnce(): Boolean {
        val context = getApplication<Application>()
        val overcastInstalled = OvercastContract.isInstalled(context)
        val hasOvercastPerm = OvercastContract.hasPermission(context)

        val source = if (overcastInstalled) {
            if (hasOvercastPerm) {
                _missingOvercastPermission.value = false
                OvercastWeatherSource(context)
            } else {
                _missingOvercastPermission.value = true
                OpenMeteoWeatherSource()
            }
        } else {
            _missingOvercastPermission.value = false
            WeatherSourceRegistry.resolve(context, prefManager.weatherSourceId)
        }

        // Overcast does its own locating and refreshes on the user's schedule; the launcher
        // must not ask for location just to read it.
        val location = if (source.id == OvercastContract.ID) {
            WeatherLocation(0.0, 0.0)
        } else {
            getDeviceLocation()?.let { WeatherLocation(it.latitude, it.longitude) } ?: return false
        }

        return try {
            val snapshot = source.fetch(
                location = location,
                apiKey = prefManager.weatherApiKey.takeIf { it.isNotBlank() },
            )
            publishSnapshot(snapshot)
            true
        } catch (e: WeatherSourceException) {
            Log.w(TAG, "Weather source failed: ${e.reason} ${e.message}")
            if (source.id == OvercastContract.ID) {
                try {
                    val fallback = OpenMeteoWeatherSource()
                    val fallbackLoc = getDeviceLocation()?.let { WeatherLocation(it.latitude, it.longitude) }
                    if (fallbackLoc != null) {
                        val snapshot = fallback.fetch(fallbackLoc, null)
                        publishSnapshot(snapshot)
                        true
                    } else {
                        false
                    }
                } catch (_: Exception) {
                    false
                }
            } else {
                false
            }
        } catch (e: Exception) {
            Log.w(TAG, "Weather update failed: ${e.javaClass.simpleName}: ${e.message}")
            false
        }
    }

    /** Projects a snapshot into the UI contract and caches it. */
    private fun publishSnapshot(snapshot: WeatherSnapshot) {
        val state = WeatherPresentation.toWeatherState(
            snapshot = snapshot,
            metric = isMetric(),
            language = appLanguage(),
        )
        // A snapshot without an icon URI means the source is not Overcast, so drop any stale one.
        _weatherState.value = state

        val now = System.currentTimeMillis()
        val key = currentWeatherKey()
        lastWeatherFetch = now
        lastWeatherKey = key
        cache.saveWeather(state, now, key)
    }

    private fun appLanguage(): String =
        getApplication<Application>().resources.configuration.locales[0]
            .language
            .ifEmpty { Locale.getDefault().language }

    // Condition labels and the WMO code mapping now live in the weather source layer
    // (see weather/WeatherPresentation.kt and weather/source/OpenMeteoWeatherSource.kt).

    @SuppressLint("MissingPermission")
    private suspend fun getDeviceLocation(): Location? {
        val context = getApplication<Application>()
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) return null

        val last = withTimeoutOrNull(3_000L.milliseconds) {
            suspendCancellableCoroutine { cont ->
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
        }
        if (last != null && System.currentTimeMillis() - last.time < LOCATION_MAX_AGE_MS) {
            lastWeatherLocation = last
            return last
        }

        val fresh = withTimeoutOrNull(LOCATION_FIX_TIMEOUT_MS.milliseconds) {
            suspendCancellableCoroutine { cont ->
                val cts = CancellationTokenSource()
                fusedLocationClient
                    .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                cont.invokeOnCancellation { cts.cancel() }
            }
        }

        val result = fresh ?: last ?: lastWeatherLocation
        if (result != null) lastWeatherLocation = result
        return result
    }

    // ---------------------------------------------------------------------------------
    // Clock & media (foreground only)
    // ---------------------------------------------------------------------------------

    private fun nowToMinute(): LocalDateTime = LocalDateTime.now().withSecond(0).withNano(0)

    private fun startTimeUpdates() {
        viewModelScope.launch {
            while (true) {
                _isForeground.first { it }
                _currentTime.value = nowToMinute()
                val msToNextMinute = 60_000L - (System.currentTimeMillis() % 60_000L)
                delay((msToNextMinute + 20).milliseconds)
            }
        }
    }

    private fun startMediaUpdates() {
        viewModelScope.launch {
            while (true) {
                _isForeground.first { it }
                mediaControllerManager.updateActiveSession()
                syncAudioAnalyzer()
                delay(1000.milliseconds)
            }
        }
    }

    fun togglePlayPause() = mediaControllerManager.togglePlayPause()
    fun skipNext() = mediaControllerManager.skipNext()
    fun skipPrevious() = mediaControllerManager.skipPrevious()
    fun seekTo(position: Long) = mediaControllerManager.seekTo(position)

    val isMediaPermissionGranted: Boolean get() = mediaControllerManager.isPermissionGranted

    // ---------------------------------------------------------------------------------
    // Media visualizer (foreground + media page visible + playing only)
    // ---------------------------------------------------------------------------------

    private fun hasAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            getApplication(), Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    fun setMediaPageVisible(visible: Boolean) {
        if (_isMediaPageVisible.value == visible) return
        _isMediaPageVisible.value = visible
        syncAudioAnalyzer()
    }

    private fun syncAudioAnalyzer() {
        val shouldRun = _isForeground.value &&
                _audioPermissionGranted.value &&
                mediaState.isPlaying
        viewModelScope.launch(Dispatchers.IO) {
            if (shouldRun) {
                audioAnalyzer.start()
            } else if (audioAnalyzer.isRunning) {
                audioAnalyzer.stop()
            }
        }
    }

    fun toggleFlashlight() {
        try {
            cameraId?.let {
                cameraManager.setTorchMode(it, !_isFlashlightOn.value)
            }
        } catch (_: Exception) {}
    }

    fun executeFabAction(action: FabAction, value: String) {
        val context = getApplication<Application>()
        when (action) {
            FabAction.LOCK_DEVICE -> XenonAccessibilityService.lockScreenOrRequestAccess(context)
            FabAction.TRIGGER_ASSISTANT -> {
                try {
                    context.startActivity(Intent(Intent.ACTION_ASSIST).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VOICE_COMMAND).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {}
                }
            }
            FabAction.OPEN_APP -> launchApp(value)
            FabAction.OPEN_LINK -> {
                if (value.isNotEmpty()) {
                    try {
                        val uri = if (value.startsWith("http://") || value.startsWith("https://")) {
                            value.toUri()
                        } else {
                            "https://$value".toUri()
                        }
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {}
                }
            }
            FabAction.TOGGLE_FLASHLIGHT -> toggleFlashlight()
            FabAction.OPEN_APP_DRAWER -> {
                _isAppDrawerVisible.value = !_isAppDrawerVisible.value
            }
            FabAction.OPEN_SHORTCUT -> {
                if (value.isNotEmpty()) {
                    try {
                        val intentUri = value.substringAfter("|")
                        val intent = Intent.parseUri(intentUri, 0).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                }
            }
            FabAction.NONE -> {}
        }
    }

    fun openNotificationAccessSettings() {
        val intent = Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        getApplication<Application>().startActivity(intent)
    }

    // ---------------------------------------------------------------------------------
    // Apps (cached, incremental)
    // ---------------------------------------------------------------------------------

    fun loadApps(debounceMs: Long = 0L) {
        appsJob?.cancel()
        appsJob = viewModelScope.launch(Dispatchers.IO) {
            if (debounceMs > 0) delay(debounceMs.milliseconds)
            val context = getApplication<Application>()

            if (appMemCache.isEmpty()) {
                val restored = cache.loadApps()
                restored.forEach { appMemCache[it.key] = it }
                if (restored.isNotEmpty() && _allApps.value.isEmpty()) {
                    publishApps(restored.map { it.info }.sortedBy { it.label.lowercase() })
                }
            }

            val pm = context.packageManager
            val launcherPackage = context.packageName
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val overrides = prefManager.getAppOverrides()
            val currentShape = _drawerIconShape.value
            val globalPack = _globalIconPack.value
            val globalPackMap by lazy { globalPack?.let { getIconPackMap(context, it) } ?: emptyMap() }

            @Suppress("DEPRECATION")
            val versions: Map<String, Long> = try {
                pm.getInstalledPackages(0).associate { it.packageName to it.lastUpdateTime }
            } catch (_: Exception) {
                emptyMap()
            }

            val settingsStamp = listOf(
                "v6",
                currentShape.name,
                globalPack ?: "-",
                globalPack?.let { versions[it] } ?: 0L,
                currentConfigKey()
            ).joinToString("|")

            fun build(ri: ResolveInfo, pkgName: String, override: AppOverride?): AppInfo? = try {
                val originalLabel = ri.activityInfo.loadLabel(pm).toString()
                val originalIcon = ri.loadIcon(pm)

                var finalLabel = originalLabel
                val finalIcon: Drawable?
                var isCustomized = false

                if (override != null) {
                    isCustomized = true
                    val key = "$pkgName/${ri.activityInfo.name}"
                    val isSpecific = overrides.containsKey(key)
                    if (isSpecific || ri.activityInfo.name == pm.getLaunchIntentForPackage(pkgName)?.component?.className) {
                        override.customName?.let { finalLabel = it }
                    }

                    val baseIcon = if (override.iconPackPackage != null && override.iconResourceName != null) {
                        loadIconFromPack(context, override.iconPackPackage, override.iconResourceName) ?: originalIcon
                    } else {
                        originalIcon
                    }
                    finalIcon = generateCustomIcon(context, baseIcon, override, currentShape)
                } else {
                    val componentName = "ComponentInfo{${ri.activityInfo.packageName}/${ri.activityInfo.name}}"
                    val globalIconRes = if (globalPack != null) globalPackMap[componentName] else null

                    val baseIcon = if (globalPack != null && globalIconRes != null) {
                        loadIconFromPack(context, globalPack, globalIconRes) ?: originalIcon
                    } else {
                        originalIcon
                    }
                    finalIcon = normalizeIcon(context, baseIcon)
                }

                AppInfo(
                    name = originalLabel,
                    packageName = pkgName,
                    icon = finalIcon?.let { cache.rasterize(it) },
                    label = finalLabel,
                    isCustomized = isCustomized,
                    color = finalIcon?.let { computeAppColor(it) },
                    className = ri.activityInfo.name
                )
            } catch (_: Exception) {
                null
            }

            val seenKeys = HashSet<String>()
            val rebuilt = mutableListOf<LauncherCache.CachedApp>()

            val appList = pm.queryIntentActivities(intent, 0).mapNotNull { ri ->
                ensureActive()
                val pkgName = ri.activityInfo.packageName
                if (pkgName == launcherPackage) return@mapNotNull null

                val key = "$pkgName/${ri.activityInfo.name}"
                if (!seenKeys.add(key)) return@mapNotNull null

                val override = overrides[key] ?: overrides[pkgName]
                val stamp = "${versions[pkgName] ?: 0L}|$settingsStamp|${override?.toString().hashCode()}"

                val cached = appMemCache[key]
                if (cached != null && cached.stamp == stamp) return@mapNotNull cached.info

                val info = build(ri, pkgName, override) ?: return@mapNotNull null
                val entry = LauncherCache.CachedApp(key, stamp, info)
                appMemCache[key] = entry
                rebuilt += entry
                info
            }.sortedBy { it.label.lowercase() }

            ensureActive()

            val removed = appMemCache.keys.filter { it !in seenKeys }
            removed.forEach { appMemCache.remove(it) }

            publishApps(appList, loadPinnedShortcutApps(context, overrides, currentShape))

            if (rebuilt.isNotEmpty() || removed.isNotEmpty()) {
                rebuilt.forEach { cache.saveIcon(it.key, it.info.icon) }
                removed.forEach { cache.deleteIcon(it) }
                cache.saveApps(appMemCache.values)
            }
        }
    }

    private fun loadPinnedShortcutApps(
        context: Context,
        overrides: Map<String, AppOverride>,
        iconShape: IconShape,
    ): List<AppInfo> {
        val apps = PinnedShortcutStore.readPinnedShortcuts(context)
        if (apps.isEmpty()) return emptyList()

        val launcherApps = runCatching { context.getSystemService(LauncherApps::class.java) }.getOrNull()
        val density = context.resources.displayMetrics.densityDpi

        return apps.mapNotNull { info ->
            runCatching {
                val pkgName = info.getPackage()
                val label = info.shortLabel?.toString()?.takeIf { it.isNotBlank() }
                    ?: info.longLabel?.toString()?.takeIf { it.isNotBlank() }
                    ?: pkgName

                val baseIcon = launcherApps?.getShortcutIconDrawable(info, density)
                    ?: runCatching { context.packageManager.getApplicationIcon(pkgName) }.getOrNull()

                val entry = AppInfo(
                    name = label,
                    packageName = pkgName,
                    label = label,
                    className = "",
                    shortcutInfo = info,
                )

                val override = overrides[entry.key] ?: overrides[pkgName]
                if (baseIcon == null) {
                    entry
                } else if (override != null) {
                    val overrideIcon = if (override.iconPackPackage != null && override.iconResourceName != null) {
                        loadIconFromPack(context, override.iconPackPackage, override.iconResourceName) ?: baseIcon
                    } else {
                        baseIcon
                    }
                    val customIcon = generateCustomIcon(context, overrideIcon, override, iconShape)
                    entry.copy(
                        icon = customIcon?.let { cache.rasterize(it) },
                        label = override.customName ?: label,
                        isCustomized = true,
                        color = customIcon?.let { computeAppColor(it) },
                    )
                } else {
                    val normalized = normalizeIcon(context, baseIcon)
                    val shaped = generateCustomIcon(
                        context,
                        normalized,
                        AppOverride(),
                        iconShape,
                    )
                    val finalIcon = shaped ?: normalized
                    entry.copy(
                        icon = finalIcon?.let { cache.rasterize(it) },
                        color = finalIcon?.let { computeAppColor(it) },
                    )
                }
            }.getOrNull()
        }
    }

    private fun computeAppColor(icon: Drawable): Int? {
        val color = ColorUtils.getDominantColor(icon)
        return if (color == Color.Unspecified) null else color.toArgb()
    }

    private fun currentConfigKey(): String {
        val systemLocales = Resources.getSystem().configuration.locales.toLanguageTags()
        val appLocale = Locale.getDefault().toLanguageTag()
        val night = getApplication<Application>().resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK
        return "$systemLocales|$appLocale|$night"
    }

    private fun onConfigMaybeChanged() {
        val key = currentConfigKey()
        if (key == lastConfigKey) return
        val languageChanged = key.substringBeforeLast('|') != lastConfigKey.substringBeforeLast('|')
        lastConfigKey = key
        Log.d(TAG, "Configuration changed ($key); refreshing apps")

        if (!initialized.get()) return
        if (_isForeground.value) loadApps() else appsDirty = true

        if (languageChanged) {
            startWeatherUpdates()
            loadCalendarEvents()
        }
    }

    private fun removePackageNow(pkg: String) {
        val keys = appMemCache.keys.filter { it.startsWith("$pkg/") }
        keys.forEach { appMemCache.remove(it) }

        val current = _allApps.value
        if (current.any { it.packageName == pkg }) {
            publishApps(current.filter { it.packageName != pkg })
        }
        _searchResults.value = _searchResults.value.filterNot {
            it is SearchResult.App && it.appInfo.packageName == pkg
        }

        if (keys.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.IO) {
                keys.forEach { cache.deleteIcon(it) }
                cache.saveApps(appMemCache.values)
            }
        }
    }

    private fun publishApps(appList: List<AppInfo>, pinnedShortcuts: List<AppInfo> = emptyList()) {
        val combined = if (pinnedShortcuts.isEmpty()) {
            appList
        } else {
            val activityKeys = appList.mapTo(HashSet()) { it.key }
            (appList + pinnedShortcuts.filter { it.key !in activityKeys }).sortedBy { it.label.lowercase() }
        }

        _allApps.value = combined
        _apps.value = combined.filter { it.packageName !in _hiddenApps.value }
        sharedApps.value = _apps.value

        val savedPinnedPkgs = prefManager.pinnedApps
        if (savedPinnedPkgs.isEmpty()) {
            seedDockWithDefaultApps()
        } else {
            markDockDefaultsSeeded()
            _pinnedApps.value = resolvePinnedApps(savedPinnedPkgs, combined)
        }
        loadRecentlyOpened()
        refreshSuggestions()
    }

    private fun resolvePinnedApps(savedPinnedPkgs: List<String>, appList: List<AppInfo>): List<AppInfo> =
        savedPinnedPkgs.mapNotNull { key ->
            appList.find { it.key == key }
                ?: appList.find { it.packageName == key }
        }

    private fun appKeyOf(app: AppInfo): String = app.key

    private fun seedDockWithDefaultApps() {
        if (prefManager.dockDefaultsSeeded) return
        if (_apps.value.isEmpty()) return

        val visiblePackages = _apps.value.map { it.packageName }.toSet()
        val seeded = resolveDefaultDockPackages()
            .filter { it in visiblePackages }
            .mapNotNull { pkg ->
                _apps.value.find { it.packageName == pkg && it.className.isNotEmpty() }
            }

        markDockDefaultsSeeded()
        if (seeded.isEmpty()) return

        _pinnedApps.value = seeded
        prefManager.pinnedApps = seeded.map(::appKeyOf)
    }

    private fun markDockDefaultsSeeded() {
        if (!prefManager.dockDefaultsSeeded) prefManager.dockDefaultsSeeded = true
    }

    private fun resolveDefaultDockPackages(): List<String> {
        val context = getApplication<Application>()
        val pm = context.packageManager

        fun defaultFor(intent: Intent): String? = try {
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
                ?.activityInfo?.packageName
                ?.takeIf { it != context.packageName && it != RESOLVER_PACKAGE }
        } catch (_: Exception) {
            null
        }
        val browserProbeUrls = listOf("https://www.google.com", "http://www.google.com")

        fun browserCandidate(): String? {
            browserProbeUrls.forEach { url ->
                defaultFor(Intent(Intent.ACTION_VIEW, url.toUri()))?.let { return it }
            }
            return try {
                pm.queryIntentActivities(
                    Intent(Intent.ACTION_VIEW, browserProbeUrls.first().toUri()),
                    0,
                ).map { it.activityInfo.packageName }
                    .firstOrNull { it != context.packageName && it != RESOLVER_PACKAGE }
            } catch (_: Exception) {
                null
            }
        }

        val dialer = try {
            (context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager)
                ?.defaultDialerPackage
        } catch (_: Exception) {
            null
        }
        val sms = try {
            Telephony.Sms.getDefaultSmsPackage(context)
        } catch (_: Exception) {
            null
        }

        val browser = browserCandidate()

        val camera = defaultFor(Intent(MediaStore.ACTION_IMAGE_CAPTURE))

        Log.d(
            TAG,
            "Dock defaults: dialer=$dialer sms=$sms browser=$browser camera=$camera",
        )

        return orderedDefaultDockPackages(dialer, sms, browser, camera)
    }

    fun updateAppOverride(key: String, override: AppOverride) {
        prefManager.saveAppOverride(key, override)
        loadApps()
    }

    fun resetAppOverride(key: String) {
        prefManager.resetAppOverride(key)
        loadApps()
    }

    fun getAppOverride(key: String): AppOverride? {
        return prefManager.getAppOverrides()[key]
    }

    fun getInstalledIconPacks(): List<ResolveInfo> {
        val pm = getApplication<Application>().packageManager
        val intent = Intent("com.novalauncher.THEME")
        val adwIntent = Intent("org.adw.launcher.THEMES")
        val goIntent = Intent("com.gau.go.launcherex.theme")

        val list = mutableListOf<ResolveInfo>()
        list.addAll(pm.queryIntentActivities(intent, PackageManager.GET_META_DATA))
        list.addAll(pm.queryIntentActivities(adwIntent, PackageManager.GET_META_DATA))
        list.addAll(pm.queryIntentActivities(goIntent, PackageManager.GET_META_DATA))

        return list.distinctBy { it.activityInfo.packageName }
    }

    fun hideApp(packageName: String) {
        val current = _hiddenApps.value.toMutableSet()
        current.add(packageName)
        _hiddenApps.value = current
        prefManager.hiddenApps = current.toList()
        publishApps(_allApps.value)
    }

    fun unhideApp(packageName: String) {
        val current = _hiddenApps.value.toMutableSet()
        current.remove(packageName)
        _hiddenApps.value = current
        prefManager.hiddenApps = current.toList()
        publishApps(_allApps.value)
    }

    private fun recordLaunch(key: String) {
        val now = System.currentTimeMillis()
        val usageStr = prefManager.appUsage
        val entries = usageStr.split(",").filter { it.isNotEmpty() }.toMutableList()
        entries.add("$key|$now")

        val oneDayAgo = now - DAY_MILLIS
        val filteredEntries = entries.filter {
            val parts = it.split("|")
            parts.size == 2 && (parts[1].toLongOrNull() ?: 0L) > oneDayAgo
        }

        prefManager.appUsage = filteredEntries.joinToString(",")
        loadRecentlyOpened()
        refreshSuggestions(force = true)
    }

    private fun loadRecentlyOpened() {
        val now = System.currentTimeMillis()
        val oneDayAgo = now - DAY_MILLIS
        val usageStr = prefManager.appUsage
        val recentApps = usageStr.split(",")
            .filter { it.isNotEmpty() }
            .mapNotNull {
                val parts = it.split("|")
                if (parts.size == 2) parts[0] to (parts[1].toLongOrNull() ?: 0L) else null
            }
            .filter { it.second > oneDayAgo }
            .groupBy { it.first }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .map { it.first }

        val byKey = _apps.value.associateBy { it.key }
        _recentlyOpened.value = recentApps.mapNotNull { byKey[it] ?: _apps.value.find { app -> app.packageName == it } }
    }

    fun refreshSuggestions(
        force: Boolean = false,
        minIntervalMillis: Long = SUGGESTION_REFRESH_INTERVAL_MS,
    ) {
        if (!_appSuggestionsEnabled.value) {
            _suggestedApps.value = emptyList()
            return
        }
        suggestionsJob?.cancel()
        suggestionsJob = viewModelScope.launch(Dispatchers.IO) {
            usageAccessGranted = appUsageRepository.hasUsageAccess()
            val now = System.currentTimeMillis()
            val wanted = if (usageAccessGranted) {
                resolvePredictions(
                    predictionEngine.predict(
                        usage = appUsageRepository.loadUsage(force = force, minIntervalMillis = minIntervalMillis),
                        nowMillis = now,
                        limit = SUGGESTION_CANDIDATE_LIMIT,
                        dismissed = loadActiveDismissals(now),
                    )
                )
            } else {
                emptyList()
            }
            _suggestedApps.value = wanted.take(SUGGESTION_LIMIT)
        }
    }

    fun dismissSuggestion(packageName: String, duration: DismissDuration) {
        val now = System.currentTimeMillis()
        val expiresAt = when (duration) {
            DismissDuration.CURRENT_HOUR -> startOfNextHour(now)
            DismissDuration.TODAY -> startOfTomorrow(now)
            DismissDuration.ALWAYS -> Long.MAX_VALUE
        }

        val current = loadActiveDismissals(now)
            .filterNot { it.packageName == packageName }
            .toMutableList()
        current.add(DismissedPrediction(packageName, now, expiresAt))
        saveDismissals(current)

        _suggestedApps.value = _suggestedApps.value.filterNot { it.packageName == packageName }
        refreshSuggestions(force = true)
    }

    private fun loadActiveDismissals(nowMillis: Long): List<DismissedPrediction> {
        val raw = prefManager.dismissedPredictions
        if (raw.isBlank()) return emptyList()
        return try {
            suggestionsJson.decodeFromString<List<DismissedPrediction>>(raw)
                .filter { it.isActive(nowMillis) }
        } catch (e: Exception) {
            Log.w(TAG, "Discarding unreadable prediction dismissals", e)
            emptyList()
        }
    }

    private fun saveDismissals(dismissals: List<DismissedPrediction>) {
        try {
            prefManager.dismissedPredictions = suggestionsJson.encodeToString(dismissals)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to persist prediction dismissals", e)
        }
    }

    private fun startOfNextHour(nowMillis: Long): Long {
        val zoned = Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault())
        return zoned.truncatedTo(ChronoUnit.HOURS).plusHours(1).toInstant().toEpochMilli()
    }

    private fun startOfTomorrow(nowMillis: Long): Long {
        val zoned = Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault())
        return zoned.toLocalDate().plusDays(1).atStartOfDay(zoned.zone).toInstant().toEpochMilli()
    }

    private fun resolvePredictions(predictions: List<AppPrediction>): List<AppInfo> {
        val apps = _apps.value
        if (apps.isEmpty()) return emptyList()
        val excluded = suggestionExcludedPackages.value.toSet()
        val byPackage = apps.filterNot { it.shortcutInfo != null }.groupBy { it.packageName }
        return predictions
            .filterNot { it.packageName in excluded }
            .mapNotNull { prediction ->
                byPackage[prediction.packageName]?.minByOrNull { it.label.lowercase() }
            }
    }

    private fun savePinnedApps() {
        prefManager.pinnedApps = _pinnedApps.value.map(::appKeyOf)
    }

    fun launchApp(packageName: String, className: String = "") {
        pinnedShortcutTarget(packageName)?.let { info ->
            if (launchShortcut(info)) {
                recordLaunch(packageName)
            } else {
                Toast.makeText(
                    getApplication(),
                    getApplication<Application>().getString(R.string.shortcut_unavailable),
                    Toast.LENGTH_SHORT,
                ).show()
            }
            return
        }

        val pm = getApplication<Application>().packageManager
        val finalPkg = if (packageName.contains("/")) packageName.split("/")[0] else packageName
        val finalCls = if (packageName.contains("/")) packageName.split("/")[1] else className

        val launchIntent = if (finalCls.isNotEmpty()) {
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setClassName(finalPkg, finalCls)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            pm.getLaunchIntentForPackage(finalPkg)
        }

        if (launchIntent != null) {
            recordLaunch(if (finalCls.isNotEmpty()) "$finalPkg/$finalCls" else finalPkg)
            getApplication<Application>().startActivity(launchIntent)
        }
    }

    private fun pinnedShortcutTarget(key: String): ShortcutInfo? {
        val slash = key.indexOf('/')
        if (slash <= 0) return null
        val shortcutPart = key.substring(slash + 1)
        if (!shortcutPart.startsWith(ShortcutKeys.PREFIX)) return null

        val pkgName = key.substring(0, slash)
        val id = shortcutPart.removePrefix(ShortcutKeys.PREFIX)
        if (id.isEmpty()) return null

        return _allApps.value
            .firstOrNull { it.packageName == pkgName && it.shortcutInfo?.id == id }
            ?.shortcutInfo
    }

    private fun launchShortcut(info: ShortcutInfo): Boolean {
        val context = getApplication<Application>()
        val apps = runCatching { context.getSystemService(LauncherApps::class.java) }.getOrNull() ?: return false

        return runCatching {
            val user = info.userHandle ?: Process.myUserHandle()
            apps.startShortcut(info.getPackage(), info.id, null, null, user)
            true
        }.onFailure {
            Log.w(TAG, "Could not start shortcut ${info.id} of ${info.getPackage()}: ${it.message}")
        }.getOrDefault(false)
    }

    fun removeShortcut(app: AppInfo) {
        val info = app.shortcutInfo ?: return
        val context = getApplication<Application>()

        viewModelScope.launch(Dispatchers.IO) {
            val allPinned = PinnedShortcutStore.readPinnedShortcuts(context)
            val removed = PinnedShortcutStore.unpin(context, info, allPinned)
            if (!removed) return@launch

            cache.deleteIcon(app.key)
            withContext(Dispatchers.Main) {
                publishApps(_allApps.value.filterNot { it.key == app.key })
                Toast.makeText(context, R.string.shortcut_removed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchAppInSplitScreen(packageName: String) {
        val context = getApplication<Application>()
        recordLaunch(packageName)
        context.startActivity(SplitScreenPickerActivity.intent(context, firstPackage = packageName))
    }

    fun launchAppInBubble(packageName: String, onFallbackToLaunch: () -> Unit = {}) {
        val pkg = packageName.substringBefore("/")
        viewModelScope.launch {
            val opened = AppBubble.openAsync(pkg)
            if (!opened) {
                launchApp(packageName)
                onFallbackToLaunch()
            }
        }
    }

    fun launchAppInFreeform(packageName: String, onFallbackToLaunch: () -> Unit = {}) {
        if (packageName.isBlank()) return
        viewModelScope.launch {
            val opened = AppFreeform.openAsync(packageName)
            if (!opened) {
                launchApp(packageName)
                onFallbackToLaunch()
            }
        }
    }

    fun pinApp(packageName: String, atIndex: Int = -1) {
        val app = _apps.value.find { it.key == packageName } ?: return
        val currentPinned = _pinnedApps.value.toMutableList()

        val alreadyPinned = currentPinned.any { it.key == packageName }
        if (!alreadyPinned && currentPinned.size >= 6) return

        currentPinned.removeAll { it.key == packageName }

        if (atIndex == -1 || atIndex >= currentPinned.size) {
            currentPinned.add(app)
        } else {
            currentPinned.add(atIndex.coerceAtLeast(0), app)
        }
        _pinnedApps.value = currentPinned
        savePinnedApps()
    }

    fun unpinApp(packageName: String) {
        val currentList = _pinnedApps.value
        val index = currentList.indexOfFirst { it.key == packageName }
        if (index != -1) {
            val app = currentList[index]
            val key = app.key
            _pinnedApps.value = currentList.filterIndexed { i, _ -> i != index }
            savePinnedApps()
            _unpinEvent.tryEmit(UnpinnedAppEvent(key, app.label, index))
        }
    }

    fun reorderPinnedApp(fromIndex: Int, toIndex: Int) {
        val list = _pinnedApps.value.toMutableList()
        if (fromIndex in list.indices && toIndex in list.indices) {
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            _pinnedApps.value = list
            savePinnedApps()
        }
    }

    fun setGridLayout(isGrid: Boolean) {
        _isGridLayout.value = isGrid
        prefManager.isGridLayout = isGrid
    }

    fun setAppDrawerGridSize(size: AppDrawerGridSize) {
        _appDrawerGridSize.value = size
        prefManager.appDrawerGridSize = size.id
    }

    fun setOpenKeyboard(enabled: Boolean) {
        _openKeyboard.value = enabled
        prefManager.openKeyboard = enabled
    }

    fun setIsLandscape(landscape: Boolean) {
        if (_isLandscape.value != landscape) {
            _isLandscape.value = landscape
            _widgetColumns.value = if (landscape) prefManager.widgetColumnsLandscape else prefManager.widgetColumnsPortrait
            loadWidgets()
        }
    }

    fun setWidgetColumns(cols: Int) {
        _widgetColumns.value = cols
        if (_isLandscape.value) {
            prefManager.widgetColumnsLandscape = cols
        } else {
            prefManager.widgetColumnsPortrait = cols
        }
    }

    fun setWidgetPage(page: Int) {
        val safePage = page.coerceAtLeast(0)
        if (_widgetPage.value == safePage) return
        _widgetPage.value = safePage
        prefManager.widgetPage = safePage
    }

    fun setAdvancedSearchEnabled(enabled: Boolean) {
        _advancedSearchEnabled.value = enabled
        prefManager.advancedSearchEnabled = enabled
    }

    fun setExperimentalWidgetAdjustmentsEnabled(enabled: Boolean) {
        _experimentalWidgetAdjustmentsEnabled.value = enabled
        prefManager.experimentalWidgetAdjustmentsEnabled = enabled
    }

    // ---------------------------------------------------------------------------------
    // Search
    // ---------------------------------------------------------------------------------

    private fun loadSearchHistory(): List<SearchHistoryEntry> {
        val jsonStr = prefManager.searchHistory
        if (jsonStr.isEmpty()) return emptyList()
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<SearchHistoryEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    SearchHistoryEntry(
                        type = SearchHistoryType.valueOf(obj.getString("type")),
                        value = obj.getString("value"),
                        label = obj.getString("label"),
                        subLabel = if (obj.has("subLabel")) obj.getString("subLabel") else null,
                        iconUri = if (obj.has("iconUri")) obj.getString("iconUri") else null
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addToSearchHistory(result: SearchResult) {
        val entry = when (result) {
            is SearchResult.App -> {
                SearchHistoryEntry(
                SearchHistoryType.APP,
                result.appInfo.key,
                result.appInfo.label,
                result.appInfo.packageName,
            )
            }
            is SearchResult.Contact -> SearchHistoryEntry(SearchHistoryType.CONTACT, result.id, result.name, result.phoneNumber, result.photoUri?.toString())
            is SearchResult.File -> SearchHistoryEntry(SearchHistoryType.FILE, result.uri.toString(), result.name, result.path, result.mimeType)
            is SearchResult.Web -> SearchHistoryEntry(SearchHistoryType.WEB, result.query, result.query)
        }

        val current = _searchHistory.value.toMutableList()
        current.removeAll { it.value == entry.value && it.type == entry.type }
        current.add(0, entry)
        val limited = current.take(20)
        _searchHistory.value = limited

        val arr = JSONArray()
        limited.forEach {
            val obj = JSONObject()
            obj.put("type", it.type.name)
            obj.put("value", it.value)
            obj.put("label", it.label)
            it.subLabel?.let { s -> obj.put("subLabel", s) }
            it.iconUri?.let { i -> obj.put("iconUri", i) }
            arr.put(obj)
        }
        prefManager.searchHistory = arr.toString()
    }

    fun performSearch(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        searchJob = viewModelScope.launch(Dispatchers.IO) {
            val results = mutableListOf<SearchResult>()

            // 1. Search Apps
            val appResults = _allApps.value
                .filter { it.packageName !in _hiddenApps.value || _showHiddenAppsInSearch.value }
                .filter { it.matches(query) }
                .map { SearchResult.App(it) }
            results.addAll(appResults)

            if (_advancedSearchEnabled.value) {
                // 2. Search Contacts
                results.addAll(searchContacts(query))
                ensureActive()

                // 3. Search Files
                results.addAll(searchFiles(query))
                ensureActive()

                // 4. Web Search and Website suggestions
                results.add(SearchResult.Web(query, false))
                results.add(SearchResult.Web(query, true))
            } else if (_moveWebSearch.value) {
                results.add(SearchResult.Web(query, false))
                results.add(SearchResult.Web(query, true))
            }

            _searchResults.value = results
        }
    }

    private fun searchContacts(query: String): List<SearchResult.Contact> {
        val context = getApplication<Application>()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            return emptyList()
        }

        val results = mutableListOf<SearchResult.Contact>()
        val uri = Phone.CONTENT_URI
        val projection = arrayOf(
            Phone.CONTACT_ID,
            Phone.DISPLAY_NAME,
            Phone.NUMBER,
            Phone.PHOTO_THUMBNAIL_URI
        )

        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex(Phone.CONTACT_ID)
            val nameIdx = cursor.getColumnIndex(Phone.DISPLAY_NAME)
            val numberIdx = cursor.getColumnIndex(Phone.NUMBER)
            val photoIdx = cursor.getColumnIndex(Phone.PHOTO_THUMBNAIL_URI)

            while (cursor.moveToNext() && results.size < 20) {
                val id = cursor.getString(idIdx)
                val name = cursor.getString(nameIdx) ?: ""
                val number = cursor.getString(numberIdx)
                val photoUriStr = cursor.getString(photoIdx)

                if (name.matchesSearch(query)) {
                    results.add(SearchResult.Contact(id, name, number, photoUriStr?.toUri()))
                }
            }
        }
        return results
    }

    private fun searchFiles(query: String): List<SearchResult.File> {
        val context = getApplication<Application>()
        val results = mutableListOf<SearchResult.File>()

        val externalUri = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(
            FileColumns.DISPLAY_NAME,
            FileColumns.DATA,
            FileColumns.MIME_TYPE,
            FileColumns._ID
        )

        context.contentResolver.query(externalUri, projection, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(FileColumns.DISPLAY_NAME)
            val dataIdx = cursor.getColumnIndex(FileColumns.DATA)
            val mimeIdx = cursor.getColumnIndex(FileColumns.MIME_TYPE)
            val idIdx = cursor.getColumnIndex(FileColumns._ID)

            while (cursor.moveToNext() && results.size < 20) {
                val name = cursor.getString(nameIdx) ?: ""
                val path = cursor.getString(dataIdx)
                val mimeType = cursor.getString(mimeIdx) ?: "application/octet-stream"

                if (!name.matchesSearch(query)) continue

                if (path != null && File(path).isDirectory) continue

                val id = cursor.getLong(idIdx)
                val uri = Uri.withAppendedPath(externalUri, id.toString())

                var preview: Bitmap? = null
                try {
                    preview = context.contentResolver.loadThumbnail(uri, Size(128, 128), null)
                } catch (_: Exception) {}

                results.add(SearchResult.File(name, path, uri, mimeType, preview))
            }
        }
        return results
    }

    // ---------------------------------------------------------------------------------
    // Widgets
    // ---------------------------------------------------------------------------------

    private fun loadInstalledWidgets() {
        viewModelScope.launch(Dispatchers.IO) {
            val manager = AppWidgetManager.getInstance(getApplication())
            val pm = getApplication<Application>().packageManager

            val providers = manager.installedProviders
            val shortcutIntent = Intent(Intent.ACTION_CREATE_SHORTCUT)
            val shortcuts = pm.queryIntentActivities(shortcutIntent, 0)

            val allPackages = (providers.map { it.provider.packageName } + shortcuts.map { it.activityInfo.packageName }).toSet()

            val grouped = allPackages.map { pkg ->
                val appName = try {
                    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
                } catch (_: Exception) {
                    pkg
                }
                val icon = try {
                    pm.getApplicationIcon(pkg)
                } catch (_: Exception) {
                    null
                }

                val widgetItems = providers.filter { it.provider.packageName == pkg }.map {
                    val label = it.loadLabel(pm)
                    WidgetPickerItemData(
                        label = label,
                        isWidget = true,
                        widgetInfo = it,
                        id = "widget_${it.provider.flattenToString()}_$label"
                    )
                }
                val shortcutItems = shortcuts.filter { it.activityInfo.packageName == pkg }.map {
                    val label = it.loadLabel(pm).toString()
                    WidgetPickerItemData(
                        label = label,
                        isWidget = false,
                        shortcutInfo = it,
                        id = "shortcut_${it.activityInfo.packageName}_${it.activityInfo.name}_$label"
                    )
                }

                AppWidgetGroup(appName, icon) to (widgetItems + shortcutItems).sortedBy { it.label }
            }
                .filter { it.second.isNotEmpty() }
                .toMap()
                .toSortedMap()

            _installedWidgets.value = grouped
        }
    }

    private fun loadWidgets() {
        val layout = if (_isLandscape.value) prefManager.widgetLayoutLandscape else prefManager.widgetLayoutPortrait
        if (layout.isEmpty()) {
            publishWidgets(emptyList())
            return
        }
        var nextShortcutId = -100
        val items = layout.split(",").mapNotNull {
            val parts = it.split("|")
            if (parts.size >= 6) {
                var id = parts[0].toIntOrNull() ?: -1
                val page = parts[1].toIntOrNull() ?: 0
                val x = parts[2].toIntOrNull() ?: 0
                val y = parts[3].toIntOrNull() ?: 0
                val width = parts[4].toIntOrNull() ?: 1
                val height = parts[5].toIntOrNull() ?: 1
                val type = if (parts.size > 6) parts[6] else "widget"

                if (type == "shortcut" && id >= -2) {
                    id = nextShortcutId--
                }

                WidgetItem(
                    id = id,
                    page = page,
                    x = x,
                    y = y,
                    width = width,
                    height = height,
                    type = type,
                    shortcutIntent = if (parts.size > 7) parts[7].replace("~", "|").replace("^", ",") else null,
                    shortcutLabel = if (parts.size > 8) parts[8].replace("~", "|").replace("^", ",") else null,
                    shortcutIconRes = if (parts.size > 9) parts[9] else null
                )
            } else if (parts.size == 5) {
                WidgetItem(
                    parts[0].toIntOrNull() ?: -1,
                    0,
                    parts[1].toIntOrNull() ?: 0,
                    parts[2].toIntOrNull() ?: 0,
                    parts[3].toIntOrNull() ?: 1,
                    parts[4].toIntOrNull() ?: 1
                )
            } else null
        }.filter { it.id != -1 || it.type == "shortcut" }

        // Layouts saved by older versions may still contain pages whose widgets are all gone.
        val compacted = publishWidgets(items)
        if (compacted || layout.contains("|-1|shortcut") || layout.contains("|-2|shortcut")) {
            saveWidgets()
        }
    }

    fun addWidget(id: Int, page: Int, x: Int, y: Int, w: Int, h: Int) {
        val current = _widgets.value.toMutableList()
        current.add(WidgetItem(id, page, x, y, w, h))
        commitWidgets(current)
    }

    fun addShortcut(page: Int, x: Int, y: Int, w: Int, h: Int, label: String, intent: String, iconRes: String?, iconBitmap: Bitmap? = null) {
        val current = _widgets.value.toMutableList()
        val id = (current.minOfOrNull { it.id } ?: 0).coerceAtMost(0) - 100

        var finalIconRes = iconRes
        if (iconBitmap != null) {
            try {
                val context = getApplication<Application>()
                val fileName = "shortcut_icon_${System.currentTimeMillis()}.png"
                context.openFileOutput(fileName, Context.MODE_PRIVATE).use {
                    iconBitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
                finalIconRes = "file:$fileName"
            } catch (_: Exception) {
            }
        }

        current.add(
            WidgetItem(
                id = id,
                page = page,
                x = x,
                y = y,
                width = w,
                height = h,
                type = "shortcut",
                shortcutLabel = label,
                shortcutIntent = intent,
                shortcutIconRes = finalIconRes
            )
        )
        commitWidgets(current)
    }

    fun removeWidget(id: Int) {
        commitWidgets(_widgets.value.filter { it.id != id })
    }

    fun updateWidget(id: Int, page: Int, x: Int, y: Int, w: Int, h: Int) {
        val current = _widgets.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index != -1) {
            val old = current[index]
            current[index] = old.copy(page = page, x = x, y = y, width = w, height = h)
            commitWidgets(current)
        }
    }

    private fun commitWidgets(items: List<WidgetItem>) {
        publishWidgets(items)
        saveWidgets()
    }

    private fun publishWidgets(items: List<WidgetItem>): Boolean {
        val compacted = items.compactWidgetPages()
        _widgets.value = compacted
        clampWidgetPage(compacted)
        return compacted != items
    }

    private fun clampWidgetPage(items: List<WidgetItem>) {
        val lastPage = (items.widgetPageCount() - 1).coerceAtLeast(0)
        if (_widgetPage.value <= lastPage) return
        _widgetPage.value = lastPage
        prefManager.widgetPage = lastPage
    }

    // ---------------------------------------------------------------------------------
    // Calendar
    // ---------------------------------------------------------------------------------

    private fun setupCalendarObserver() {
        if (calendarObserver == null) {
            val context = getApplication<Application>()
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
                return
            }

            calendarObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    if (_isForeground.value) loadCalendarEvents() else calendarDirty = true
                }
            }
            try {

                context.contentResolver.registerContentObserver(
                    CalendarContract.CONTENT_URI,
                    true,
                    calendarObserver!!
                )
            } catch (e: Exception) {
                Log.e(TAG, "Could not register calendar observer", e)
            }
        }
    }

    private fun setupOvercastObserver() {
        if (overcastWeatherObserver == null) {
            val context = getApplication<Application>()
            overcastWeatherObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    WeatherRefreshSignal.requestRefresh()
                }
            }
            try {
                val overcastUri = Uri.parse("content://com.sameerasw.overcast.weather")
                context.contentResolver.registerContentObserver(
                    overcastUri,
                    true,
                    overcastWeatherObserver!!
                )
            } catch (e: Exception) {
                Log.e(TAG, "Could not register Overcast weather observer", e)
            }
        }
    }

    private fun restoreCachedCalendarEvents() {
        val cached = cache.loadCalendarEvents() ?: return
        val tz = TimeZone.getDefault()
        val bounds = computeDayBounds()
        _calendarEvents.value = cached
            .filter { it.isRelevant(bounds, tz) }
            .sortedWith(
                compareBy<CalendarEvent> { rankOf(it, bounds, tz) }
                    .thenBy { it.localStart(tz) }
                    .thenBy { it.localEnd(tz) }
            )
    }

    private fun publishCalendarEvents(events: List<CalendarEvent>) {
        if (events == _calendarEvents.value) return
        _calendarEvents.value = events
        cache.saveCalendarEvents(events)
    }

    private data class DayBounds(
        val now: Long,
        val startOfToday: Long,
        val endOfToday: Long,
        val endOfTomorrow: Long,
    )

    private fun computeDayBounds(): DayBounds {
        val now = System.currentTimeMillis()

        val startOfToday = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endOfToday = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        val endOfTomorrow = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        return DayBounds(now, startOfToday, endOfToday, endOfTomorrow)
    }

    private fun CalendarEvent.localStart(tz: TimeZone): Long =
        if (isAllDay) startTime - tz.getOffset(startTime) else startTime

    private fun CalendarEvent.localEnd(tz: TimeZone): Long =
        if (isAllDay) endTime - tz.getOffset(endTime) else endTime

    private fun CalendarEvent.isRelevant(bounds: DayBounds, tz: TimeZone): Boolean {
        val start = localStart(tz)
        val end = localEnd(tz)
        return start <= bounds.endOfTomorrow && if (isAllDay) {
            end > bounds.startOfToday
        } else {
            end > bounds.now
        }
    }

    private fun rankOf(event: CalendarEvent, bounds: DayBounds, tz: TimeZone): Int {
        val start = event.localStart(tz)
        val end = event.localEnd(tz)
        return when {
            !event.isAllDay && start <= bounds.now && bounds.now < end -> 1 // running now
            !event.isAllDay && start > bounds.now && start <= bounds.endOfToday -> 2 // later today
            event.isAllDay && start <= bounds.endOfToday && end > bounds.startOfToday -> 3 // all-day today
            !event.isAllDay && end <= bounds.now && end > bounds.startOfToday -> 4 // finished earlier today
            !event.isAllDay && start > bounds.endOfToday && start <= bounds.endOfTomorrow -> 5 // tomorrow
            event.isAllDay -> 6 // all-day tomorrow
            else -> 7
        }
    }

    private fun readEvents(
        context: Context,
        uri: Uri,
        projection: Array<String>,
        selection: String?,
        selectionArgs: Array<String>?,
        bounds: DayBounds,
        tz: TimeZone,
    ): List<CalendarEvent> {
        val sortOrder = "${CalendarContract.Instances.BEGIN} ASC"
        val events = mutableListOf<CalendarEvent>()
        try {
            context.contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_ID)
                val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                val startIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                val endIdx = cursor.getColumnIndex(CalendarContract.Instances.END)
                val locIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION)
                val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                val calIdIdx = cursor.getColumnIndex(CalendarContract.Instances.CALENDAR_ID)
                val colorIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_COLOR)

                if (listOf(idIdx, titleIdx, startIdx, endIdx, allDayIdx, calIdIdx).any { it < 0 }) {
                    Log.e(TAG, "Calendar cursor is missing expected columns; aborting read")
                    return emptyList()
                }

                while (cursor.moveToNext()) {
                    try {
                        val rawTitle = cursor.getString(titleIdx)
                        val start = cursor.getLong(startIdx)
                        val end = cursor.getLong(endIdx)

                        if (rawTitle.isNullOrBlank() && start == end) continue

                        val event = CalendarEvent(
                            id = cursor.getLong(idIdx),
                            title = rawTitle ?: context.getString(R.string.no_title),
                            startTime = start,
                            endTime = end,
                            location = if (locIdx >= 0) cursor.getString(locIdx) else null,
                            isAllDay = cursor.getInt(allDayIdx) != 0,
                            calendarId = cursor.getString(calIdIdx) ?: "",
                            color = if (colorIdx >= 0 && !cursor.isNull(colorIdx)) cursor.getInt(colorIdx) else null
                        )

                        if (event.isRelevant(bounds, tz)) events.add(event)
                    } catch (e: Exception) {
                        Log.e(TAG, "Skipping unreadable calendar row", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying calendar instances", e)
        }
        return events
    }

    private fun readNonRecurringEvents(
        context: Context,
        selection: String?,
        selectionArgs: Array<String>?,
        bounds: DayBounds,
        tz: TimeZone,
    ): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        val baseSelection = "${CalendarContract.Events.DELETED} = 0 AND ${CalendarContract.Events.RRULE} IS NULL" +
                // Let the provider skip everything that ended before yesterday
                " AND ${CalendarContract.Events.DTSTART} <= ${bounds.endOfTomorrow + DAY_MILLIS}" +
                " AND (${CalendarContract.Events.DTEND} IS NULL OR ${CalendarContract.Events.DTEND} >= ${bounds.startOfToday - DAY_MILLIS})"
        val fullSelection = if (selection != null) {
            "$baseSelection AND $selection"
        } else {
            baseSelection
        }
        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND,
            CalendarContract.Events.EVENT_LOCATION,
            CalendarContract.Events.ALL_DAY,
            CalendarContract.Events.CALENDAR_ID,
            CalendarContract.Events.EVENT_COLOR
        )
        try {
            context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                projection,
                fullSelection,
                selectionArgs,
                "${CalendarContract.Events.DTSTART} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CalendarContract.Events._ID)
                val titleIdx = cursor.getColumnIndex(CalendarContract.Events.TITLE)
                val startIdx = cursor.getColumnIndex(CalendarContract.Events.DTSTART)
                val endIdx = cursor.getColumnIndex(CalendarContract.Events.DTEND)
                val locIdx = cursor.getColumnIndex(CalendarContract.Events.EVENT_LOCATION)
                val allDayIdx = cursor.getColumnIndex(CalendarContract.Events.ALL_DAY)
                val calIdIdx = cursor.getColumnIndex(CalendarContract.Events.CALENDAR_ID)
                val colorIdx = cursor.getColumnIndex(CalendarContract.Events.EVENT_COLOR)

                if (listOf(idIdx, titleIdx, startIdx, allDayIdx, calIdIdx).any { it < 0 }) {
                    return emptyList()
                }

                while (cursor.moveToNext()) {
                    try {
                        val rawTitle = cursor.getString(titleIdx)
                        val startTime = cursor.getLong(startIdx)
                        val endTime = if (endIdx >= 0 && !cursor.isNull(endIdx)) cursor.getLong(endIdx) else startTime

                        if (rawTitle.isNullOrBlank() && startTime == endTime) continue

                        val event = CalendarEvent(
                            id = cursor.getLong(idIdx),
                            title = rawTitle ?: context.getString(R.string.no_title),
                            startTime = startTime,
                            endTime = endTime,
                            location = if (locIdx >= 0) cursor.getString(locIdx) else null,
                            isAllDay = cursor.getInt(allDayIdx) != 0,
                            calendarId = cursor.getString(calIdIdx) ?: "",
                            color = if (colorIdx >= 0 && !cursor.isNull(colorIdx)) cursor.getInt(colorIdx) else null
                        )
                        if (event.isRelevant(bounds, tz)) {
                            events.add(event)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Skipping unreadable event row", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying calendar events table", e)
        }
        return events
    }

    fun loadCalendarEvents() {
        if (!_isForeground.value) {
            calendarDirty = true
            return
        }
        calendarJob?.cancel()
        calendarJob = viewModelScope.launch(Dispatchers.IO) {
            delay(CALENDAR_DEBOUNCE_MS.milliseconds)

            val context = getApplication<Application>()
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "READ_CALENDAR not granted; skipping calendar load")
                return@launch
            }

            setupCalendarObserver()

            val tz = TimeZone.getDefault()
            val bounds = computeDayBounds()
            val searchStart = bounds.startOfToday - DAY_MILLIS

            val availableCalendars = fetchAvailableCalendars(context)
            val availableIds = availableCalendars.map { it.id }.toSet()

            var visibleCalendars = prefManager.visibleCalendars

            if (visibleCalendars.contains("__NONE__")) {
                publishCalendarEvents(emptyList())
                return@launch
            }

            if (visibleCalendars.isNotEmpty()) {
                val validVisible = visibleCalendars.filter { availableIds.contains(it) }
                if (validVisible.size != visibleCalendars.size) {
                    Log.w(TAG, "Dropping stale calendar ids: ${visibleCalendars - validVisible.toSet()}")
                    visibleCalendars = validVisible
                    prefManager.visibleCalendars = validVisible
                    _visibleCalendars.value = validVisible
                }
            }

            if (visibleCalendars.isNotEmpty() && availableIds.isNotEmpty() &&
                visibleCalendars.toSet().containsAll(availableIds)
            ) {
                visibleCalendars = emptyList()
                prefManager.visibleCalendars = emptyList()
                _visibleCalendars.value = emptyList()
            }

            _availableCalendars.value = availableCalendars

            val effectiveSelection = if (visibleCalendars.isEmpty()) availableIds else visibleCalendars.toSet()
            val unsynced = availableCalendars.filter { it.id in effectiveSelection && (!it.syncEvents || !it.visible) }
            _unsyncedSelectedCalendars.value = unsynced

            val toEnable = unsynced.filter { syncAttemptedCalendars.add(it.id) }
            if (toEnable.isNotEmpty()) {
                Log.w(
                    TAG,
                    "Selected but NOT synced to device — attempting automatic sync enable once: " +
                            toEnable.joinToString { "${it.id}:'${it.name}' (${it.accountName})" }
                )
                enableSyncForCalendars(context, toEnable)
            }

            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, searchStart)
            ContentUris.appendId(builder, bounds.endOfTomorrow + DAY_MILLIS)
            val uri = builder.build()

            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.EVENT_LOCATION,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.CALENDAR_ID,
                CalendarContract.Instances.EVENT_COLOR
            )

            var selection: String? = null
            var selectionArgs: Array<String>? = null

            if (visibleCalendars.isNotEmpty()) {
                val placeholders = visibleCalendars.joinToString(",") { "?" }
                selection = "${CalendarContract.Instances.CALENDAR_ID} IN ($placeholders)"
                selectionArgs = visibleCalendars.toTypedArray()
            }

            var events = readEvents(context, uri, projection, selection, selectionArgs, bounds, tz)
            ensureActive()

            // Also check Events table directly for any non-recurring events that Instances might have missed
            val directEvents = readNonRecurringEvents(context, selection, selectionArgs, bounds, tz)
            val existingIds = events.map { it.id }.toSet()
            val supplemental = directEvents.filter { it.id !in existingIds }
            if (supplemental.isNotEmpty()) {
                events = events + supplemental
            }

            if (selection != null && events.isEmpty()) {
                val unfiltered = readEvents(context, uri, projection, null, null, bounds, tz)
                // Safety net: if the filter matched nothing at all, show everything.
                if (unfiltered.isNotEmpty()) {
                    Log.w(TAG, "Filtered query returned 0 events; falling back to unfiltered results")
                    events = unfiltered
                }
            }

            ensureActive()

            val sortedEvents = events
                .sortedWith(
                    compareBy<CalendarEvent> { rankOf(it, bounds, tz) }
                        .thenBy { it.localStart(tz) }
                        .thenBy { it.localEnd(tz) }
                )
                .take(25)

            publishCalendarEvents(sortedEvents)
        }
    }

    private fun fetchAvailableCalendars(context: Context): List<CalendarInfo> {
        val calendars = mutableListOf<CalendarInfo>()
        val uri = CalendarContract.Calendars.CONTENT_URI
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.CALENDAR_COLOR,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.SYNC_EVENTS,
            CalendarContract.Calendars.VISIBLE,
            CalendarContract.Calendars.ACCOUNT_TYPE
        )

        try {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                val nameIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                val colorIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_COLOR)
                val accountIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
                val syncIdx = cursor.getColumnIndex(CalendarContract.Calendars.SYNC_EVENTS)
                val visibleIdx = cursor.getColumnIndex(CalendarContract.Calendars.VISIBLE)
                val typeIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)

                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx)
                    val name = cursor.getString(nameIdx) ?: context.getString(R.string.unknown)
                    val color = cursor.getInt(colorIdx)
                    val accountName = cursor.getString(accountIdx) ?: ""
                    val syncEvents = syncIdx < 0 || cursor.getInt(syncIdx) != 0
                    val visible = visibleIdx < 0 || cursor.getInt(visibleIdx) != 0
                    val accountType = if (typeIdx >= 0) cursor.getString(typeIdx) ?: "" else ""

                    calendars.add(
                        CalendarInfo(id, name, color, accountName, syncEvents, visible, accountType)
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching available calendars", e)
        }
        return calendars.sortedBy { it.name.lowercase() }
    }

    private fun enableSyncForCalendars(context: Context, calendars: List<CalendarInfo>) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        val syncedAccounts = mutableSetOf<Pair<String, String>>()
        for ((id, _, _, accName, _, _, accountType) in calendars) {
            try {
                val accType = accountType.ifEmpty { "com.google" }

                val uri = ContentUris.withAppendedId(CalendarContract.Calendars.CONTENT_URI, id.toLong())
                val syncAdapterUri = uri.buildUpon()
                    .appendQueryParameter(CalendarContract.CALLER_IS_SYNCADAPTER, "true")
                    .appendQueryParameter(CalendarContract.Calendars.ACCOUNT_NAME, accName)
                    .appendQueryParameter(CalendarContract.Calendars.ACCOUNT_TYPE, accType)
                    .build()

                val values = ContentValues().apply {
                    put(CalendarContract.Calendars.SYNC_EVENTS, 1)
                    put(CalendarContract.Calendars.VISIBLE, 1)
                }
                context.contentResolver.update(uri, values, null, null)
                context.contentResolver.update(syncAdapterUri, values, null, null)

                if (accName.isNotEmpty()) {
                    syncedAccounts.add(accName to accType)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Could not update sync flags for calendar $id", e)
            }
        }
        for ((accountName, accountType) in syncedAccounts) {
            try {
                val account = Account(accountName, accountType)
                ContentResolver.setIsSyncable(account, CalendarContract.AUTHORITY, 1)
                ContentResolver.setSyncAutomatically(account, CalendarContract.AUTHORITY, true)
                val bundle = Bundle().apply {
                    putBoolean(ContentResolver.SYNC_EXTRAS_MANUAL, true)
                    putBoolean(ContentResolver.SYNC_EXTRAS_EXPEDITED, true)
                }
                ContentResolver.requestSync(account, CalendarContract.AUTHORITY, bundle)
                Log.d(TAG, "Requested calendar sync for account: $accountName")
            } catch (e: Exception) {
                Log.e(TAG, "Could not request sync for $accountName", e)
            }
        }
        if (syncedAccounts.isNotEmpty()) {
            viewModelScope.launch {
                listOf(1500L, 3000L, 6000L, 10000L).forEach { delayMs ->
                    delay(delayMs.milliseconds)
                    if (!_isForeground.value) return@launch
                    loadCalendarEvents()
                }
            }
        }
    }

    fun loadAvailableCalendars() {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
                return@launch
            }
            _availableCalendars.value = fetchAvailableCalendars(context)
        }
    }

    fun setShowCalendarSelectionDialog(show: Boolean) {
        if (show) loadAvailableCalendars()
        _showCalendarSelectionDialog.value = show
    }

    fun setVisibleCalendars(calendars: List<String>) {
        prefManager.visibleCalendars = calendars
        _visibleCalendars.value = calendars
        loadCalendarEvents()
    }

    // ---------------------------------------------------------------------------------
    // Notification app filter
    // ---------------------------------------------------------------------------------

    fun setShowNotificationManagerDialog(show: Boolean) {
        _showNotificationManagerDialog.value = show
    }

    fun setVisibleNotificationApps(apps: List<String>) {
        prefManager.visibleNotificationApps = apps
        _visibleNotificationApps.value = apps
    }

    private fun saveWidgets() {
        val layout = _widgets.value.joinToString(",") {
            val base = "${it.id}|${it.page}|${it.x}|${it.y}|${it.width}|${it.height}"
            if (it.type == "shortcut") {
                // Escape separators in label/intent
                val escapedIntent = it.shortcutIntent?.replace(",", "^")?.replace("|", "~") ?: ""
                val escapedLabel = it.shortcutLabel?.replace(",", "^")?.replace("|", "~") ?: ""
                "$base|shortcut|$escapedIntent|$escapedLabel|${it.shortcutIconRes ?: ""}"
            } else {
                "$base|widget"
            }
        }
        if (_isLandscape.value) {
            prefManager.widgetLayoutLandscape = layout
        } else {
            prefManager.widgetLayoutPortrait = layout
        }
    }
}
