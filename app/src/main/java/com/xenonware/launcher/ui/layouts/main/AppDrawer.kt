package com.xenonware.launcher.ui.layouts.main

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import androidx.core.net.toUri
import com.xenon.mylibrary.res.MenuItem
import com.xenon.mylibrary.res.TopContentBar
import com.xenon.mylibrary.res.XenonDialog
import com.xenon.mylibrary.res.XenonDropDown
import com.xenon.mylibrary.res.XenonSingleChoiceButtonGroup
import com.xenon.mylibrary.values.BiggerCornerRadius
import com.xenon.mylibrary.values.BiggestBiggerSpacing
import com.xenon.mylibrary.values.BiggestCornerRadius
import com.xenon.mylibrary.values.DefaultFABSize
import com.xenon.mylibrary.values.ExtraBiggerSpacing
import com.xenon.mylibrary.values.ExtraBiggestBigSpacing
import com.xenon.mylibrary.values.ExtraLargeCornerRadius
import com.xenon.mylibrary.values.ExtraLargePadding
import com.xenon.mylibrary.values.ExtraLargeSpacing
import com.xenon.mylibrary.values.ExtraLargerSpacer
import com.xenon.mylibrary.values.ExtraLargerSpacing
import com.xenon.mylibrary.values.HugeSpacing
import com.xenon.mylibrary.values.HugestSpacing
import com.xenon.mylibrary.values.LargestCornerRadius
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.LargestSpacer
import com.xenon.mylibrary.values.MediumPadding
import com.xenon.mylibrary.values.MediumSmallerCornerRadius
import com.xenon.mylibrary.values.MediumSpacer
import com.xenon.mylibrary.values.NoCornerRadius
import com.xenon.mylibrary.values.NoSpacing
import com.xenon.mylibrary.values.SmallElevation
import com.xenon.mylibrary.values.SmallSpacer
import com.xenon.mylibrary.values.SmallerSpacing
import com.xenonware.launcher.R
import com.xenonware.launcher.model.AppInfo
import com.xenonware.launcher.util.AppDrawerGridSize
import com.xenonware.launcher.model.AppMenuItem
import com.xenonware.launcher.model.SearchHistoryEntry
import com.xenonware.launcher.model.SearchHistoryType
import com.xenonware.launcher.model.SearchResult
import com.xenonware.launcher.ui.res.AllAppsDivider
import com.xenonware.launcher.ui.res.notification.NotificationBadge
import com.xenonware.launcher.ui.res.search.SearchHistoryItem
import com.xenonware.launcher.ui.res.search.SearchResultItem
import com.xenonware.launcher.util.LocalDragDropState
import com.xenonware.launcher.util.mainFontFamily
import com.xenonware.launcher.util.matches
import com.xenonware.launcher.util.subFontFamily
import com.xenonware.launcher.viewmodel.LauncherViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds


enum class SearchType {
    Apps, Contacts, Files, Web
}

/** Thickness of the focus outline drawn around the highlighted row in the list layout. */
private val AppListItemFocusRingWidth = 2.dp

@Composable
fun AppDrawer(
    viewModel: LauncherViewModel,
    apps: List<AppInfo>,
    recentlyOpened: List<AppInfo>,
    keyDispatcher: DrawerKeyDispatcher,
    containerColor: Color,
    onAppClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onDismiss: () -> Unit,
    isVisible: Boolean = true,
    onPinApp: (String, Int) -> Unit = { _, _ -> },
    isGridLayout: Boolean = true,
    onToggleLayout: () -> Unit = {},
    appDrawerGridSize: AppDrawerGridSize = AppDrawerGridSize.DEFAULT,
    onGridSizeChange: (AppDrawerGridSize) -> Unit = {},
    onProgress: (Float) -> Unit = {},
    blurEnabled: Boolean = true,
    onSearchActiveChange: (Boolean) -> Unit = {},
    closeSearchTrigger: Int = 0,
    // When this increments the drawer drops any in-progress search on the next composition, so a
    // dismissed drawer never comes back with the query the user typed last time.
    resetSearchOnCompose: Int = 0,
    showLabels: Boolean = true,
    hideDockScrolling: Boolean = false,
    onDockVisibilityChange: (Boolean) -> Unit = {},
    moveWebSearch: Boolean = false,
    hideDockInAppDrawer: Boolean = false,
    onEditApp: (AppInfo) -> Unit
) {
    val dragDropState = LocalDragDropState.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val isDockHiddenInDrawer = hideDockInAppDrawer && !dragDropState.isDragging
    val drawerBottomPadding = if (isDockHiddenInDrawer) navBottom + 24.dp else 120.dp
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val windowWidthDp = with(density) { windowInfo.containerSize.width.toDp() }
    val isWideScreen = windowWidthDp >= 640.dp
    // The column preset only covers the portrait phone/tablet case. Landscape and desktop-sized
    // windows keep their width-derived counts, where a fixed count would waste space or crowd the
    // icons.
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    val gridColumns = if (isPortrait) {
        appDrawerGridSize.portraitColumns(isTablet = isWideScreen)
    } else if (isWideScreen) {
        6
    } else {
        4
    }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val haptic = LocalHapticFeedback.current

    val hazeState = remember { HazeState() }
    val focusRequester = remember { FocusRequester() }
    val searchInteractionSource = remember { MutableInteractionSource() }
    val isSearchPressed by searchInteractionSource.collectIsPressedAsState()

    val gridState = rememberLazyGridState()
    val listState = rememberLazyGridState()

    // ---- Non-touch navigation (keyboard / D-pad / TV remote / gamepad / accessibility) ----
    // Navigation rides on Android's own focus system: each app cell is a focus target, so arrows,
    // D-pad, TV remotes, a controller and MindControl's arrow actions all move the highlight using
    // the single mechanism the platform already provides. We only track which cell is focused.
    var focusedAppIndex by remember { mutableIntStateOf(-1) }

    // One stable requester per app so a cell can be focused programmatically (first item on open)
    // and so accessibility focus search can land on it.
    val itemFocusRequesters = remember { mutableStateMapOf<String, FocusRequester>() }

    fun appKey(app: AppInfo): String =
        if (app.className.isNotEmpty()) "${app.packageName}/${app.className}" else app.packageName

    fun requesterFor(app: AppInfo): FocusRequester =
        itemFocusRequesters.getOrPut(appKey(app)) { FocusRequester() }

    // Keyed on resetSearchOnCompose so a fresh drawer is built with an empty query rather than
    // restoring the one typed into a previous incarnation of the drawer.
    var searchQuery by remember(resetSearchOnCompose) { mutableStateOf("") }
    val searchResults by viewModel.searchResults.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()

    val notifications by viewModel.notifications.collectAsState()
    val badgeType by viewModel.notificationBadgeType.collectAsState()
    val openKeyboard by viewModel.openKeyboard.collectAsState()
    val openKeyboardPortraitOnly by viewModel.openKeyboardPortraitOnly.collectAsState()

    val groupedNotifications = remember(notifications) {
        notifications.groupBy { it.packageName }
    }

    val advancedSearchEnabled by viewModel.advancedSearchEnabled.collectAsState()
    val showHiddenAppsInSearch by viewModel.showHiddenAppsInSearch.collectAsState()
    val hiddenApps by viewModel.hiddenApps.collectAsState()
    val allApps by viewModel.allApps.collectAsState()
    val iconShape by viewModel.drawerIconShape.collectAsState()
    val showShadow by viewModel.drawerIconShadow.collectAsState()

    LaunchedEffect(advancedSearchEnabled) {
        if (advancedSearchEnabled) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                        data = "package:${context.packageName}".toUri()
                    }
                    context.startActivity(intent)
                } catch (_: Exception) {
                    val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    context.startActivity(intent)
                }
            }
        }
    }

    var selectedSearchType by remember(resetSearchOnCompose) { mutableStateOf(SearchType.Apps) }

    LaunchedEffect(advancedSearchEnabled, moveWebSearch) {
        if (!advancedSearchEnabled || (moveWebSearch && selectedSearchType == SearchType.Web)) {
            selectedSearchType = SearchType.Apps
        }
    }

    var isSearchFocused by remember { mutableStateOf(false) }
    var searchResultPressOffset by remember { mutableStateOf(Offset.Zero) }
    var isSearchActiveInternal by remember(resetSearchOnCompose) { mutableStateOf(false) }
    // Set when the user taps the bar; focus is requested on the next frame once the
    // layout has settled. Requesting focus inline (same frame as the search-UI
    // recomposition) was a no-op because the field's focus node moved mid-layout.
    var pendingSearchFocus by remember { mutableStateOf(false) }

    val isSearchUIActive = isSearchFocused || searchQuery.isNotEmpty() || isSearchActiveInternal

    LaunchedEffect(isSearchUIActive) {
        onSearchActiveChange(isSearchUIActive)
    }

    LaunchedEffect(isSearchFocused, searchQuery, selectedSearchType, isSearchPressed) {
        if (selectedSearchType != SearchType.Apps ||
            searchQuery.isNotEmpty() ||
            isSearchPressed ||
            isSearchFocused
        ) {
            isSearchActiveInternal = true
        } else if (searchQuery.isEmpty()) {
            isSearchActiveInternal = false
        }
    }

    var showMenu by remember { mutableStateOf(false) }
    var showGridSizeDialog by remember { mutableStateOf(false) }
    var searchResultMenuApp by remember { mutableStateOf<AppInfo?>(null) }
    var appMenuInfo by remember { mutableStateOf<Pair<AppInfo, Offset>?>(null) }

    // Where the open context menu's card was laid out, in this drawer's coordinates, keyed by
    // the app it belongs to so a late measurement from a closing menu can never position the
    // disc for the next one. XenonDropDown is a Popup sized to its card, so the popup's root
    // coordinates are the card's final bounds: untouched by the scale-in animation (that lives
    // on the Column inside) and re-reported by Compose whenever the popup window moves.
    var drawerOrigin by remember { mutableStateOf(Offset.Zero) }
    var drawerInWindow by remember { mutableStateOf(Offset.Zero) }
    var menuCard by remember { mutableStateOf<Pair<AppInfo, Rect>?>(null) }
    val menuApp = appMenuInfo?.first ?: searchResultMenuApp
    LaunchedEffect(menuApp) {
        if (menuApp == null) menuCard = null
    }
    fun menuCardReporter(app: AppInfo): Modifier = Modifier.onGloballyPositioned { slot ->
        val root = slot.findRootCoordinates()
        menuCard = app to Rect(root.positionOnScreen() - drawerOrigin, root.size.toSize())
    }

    val safeDrawing = WindowInsets.safeDrawing.asPaddingValues()
    val layoutDirection = LocalLayoutDirection.current
    val windowView = LocalView.current
    val discSafeArea = with(density) {
        Rect(
            left = safeDrawing.calculateLeftPadding(layoutDirection).toPx() - drawerInWindow.x,
            top = safeDrawing.calculateTopPadding().toPx() - drawerInWindow.y,
            right = windowView.width - safeDrawing.calculateRightPadding(layoutDirection).toPx() -
                    drawerInWindow.x,
            bottom = windowView.height - safeDrawing.calculateBottomPadding().toPx() -
                    drawerInWindow.y
        )
    }
    var barHeightPx by remember { mutableIntStateOf(0) }
    var searchBarHeightPx by remember { mutableIntStateOf(0) }
    var searchBarAnchor by remember { mutableStateOf(Offset.Zero) }

    val recentCount = if (isWideScreen) 6 else 4
    // Deduplicated so each app can serve as a stable composition key
    val recentApps = remember(recentlyOpened) {
        recentlyOpened.distinctBy { it.packageName }.take(recentCount)
    }

    val isAtTop by remember(isGridLayout) {
        derivedStateOf {
            if (isGridLayout) {
                gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
            } else {
                listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
            }
        }
    }

    // Autofocus search when scrolled to top
    val shouldOpenKeyboard = remember(openKeyboard, openKeyboardPortraitOnly, configuration.orientation) {
        if (openKeyboardPortraitOnly) {
            openKeyboard && configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
        } else {
            openKeyboard
        }
    }

    LaunchedEffect(isAtTop, shouldOpenKeyboard) {
        if (shouldOpenKeyboard && isAtTop) {
            focusRequester.requestFocus()
            delay(100.milliseconds)
            keyboardController?.show()
        }
    }

    // Focus the search field after the search UI has settled. Covers both a plain
    // tap on the bar and the auto-open-keyboard path. Waiting one frame (or a couple)
    // lets the field's focus target exist before we request focus on it.
    LaunchedEffect(pendingSearchFocus, isSearchActiveInternal) {
        if (pendingSearchFocus) {
            // Let the triggering recomposition + layout land first.
            withFrameNanos { }
            withFrameNanos { }
            focusRequester.requestFocus()
            keyboardController?.show()
            pendingSearchFocus = false
        }
    }

    // Unfocus and hide keyboard when scrolling down if search is empty
    LaunchedEffect(isAtTop) {
        if (!isAtTop && searchQuery.isEmpty()) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    LaunchedEffect(searchQuery) {
        viewModel.performSearch(searchQuery)
    }

    val filteredResults = remember(searchResults, selectedSearchType, searchQuery, moveWebSearch) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val baseFilter = searchResults.filter { result ->
                when (selectedSearchType) {
                    SearchType.Apps -> result is SearchResult.App
                    SearchType.Contacts -> result is SearchResult.Contact
                    SearchType.Files -> result is SearchResult.File
                    SearchType.Web -> result is SearchResult.Web
                }
            }

            if (selectedSearchType == SearchType.Apps && moveWebSearch) {
                val webResults = searchResults.filterIsInstance<SearchResult.Web>()
                baseFilter + webResults
            } else {
                baseFilter
            }
        }
    }

    // Unique by package and class name so each activity gets its own launcher item.
    val filteredApps = remember(apps, allApps, searchQuery, showHiddenAppsInSearch) {
        if (searchQuery.isBlank()) apps
        else {
            val source = if (showHiddenAppsInSearch) allApps else apps
            source.filter { it.matches(searchQuery) }
        }
    }

    // Hardware keys reach the drawer through a handler installed in a DisposableEffect, which keeps
    // the lambda from the composition that created it. Reading the live list through a State (rather
    // than capturing this recomposition's value) keeps Enter and the highlight in sync with what is
    // actually on screen.
    val currentFilteredApps by rememberUpdatedState(filteredApps)
    // Same reason as above, for the contact / file / web tabs, whose rows come from [filteredResults].
    val currentFilteredResults by rememberUpdatedState(filteredResults)

    // Number of columns the app grid currently lays out with, so arrow-key movement matches what
    // the user sees. Each cell in the list layout effectively spans the whole row (1 column).
    val navColumns = if (isGridLayout && selectedSearchType == SearchType.Apps) {
        gridColumns
    } else {
        if (isWideScreen) 2 else 1
    }

    val activeGridState = if (isGridLayout) gridState else listState

    val openFileLabel = stringResource(R.string.open_file)
    fun handleSearchResultClick(result: SearchResult) {
        viewModel.addToSearchHistory(result)
        when (result) {
            is SearchResult.App -> {
                onAppClick(if (result.appInfo.className.isNotEmpty()) "${result.appInfo.packageName}/${result.appInfo.className}" else result.appInfo.packageName)
                onDismiss()
            }
            is SearchResult.Contact -> {
                val intent = Intent(Intent.ACTION_DIAL, "tel:${result.phoneNumber}".toUri())
                context.startActivity(intent)
                onDismiss()
            }
            is SearchResult.File -> {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(result.uri, result.mimeType)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, openFileLabel))
                onDismiss()
            }
            is SearchResult.Web -> {
                // A free-text query can contain spaces, '&', '#', '+' ... which would truncate or
                // corrupt the URL, so it is percent-encoded before being put in the query string.
                val url = if (result.isUrl) withDefaultScheme(result.query)
                else "https://www.google.com/search?q=${Uri.encode(result.query)}"
                context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                onDismiss()
            }
        }
    }

    /**
     * Acts on the query itself when the user presses Enter. The decision lives in
     * [resolveSearchSubmit]; this only carries it out. Returns true when Enter was consumed, false
     * when the caller should fall back to its usual "open the highlighted app" behaviour.
     *
     * Works in every search category, so Enter means the same thing wherever the user is: open the
     * one thing the query points at, or search the web when it points at nothing.
     */
    fun submitSearch(): Boolean {
        // The rows the user can actually see in this category. The app grid also lists query-derived
        // web rows appended after the apps, so the visible app list has to be taken before that
        // tail - counting a web row as an app would make "exactly one app matched" never true.
        val visibleResults: List<SearchResult> = when (selectedSearchType) {
            SearchType.Apps -> currentFilteredApps.map { SearchResult.App(it) }
            else -> currentFilteredResults
        }

        return when (val action = resolveSearchSubmit(searchQuery, selectedSearchType, visibleResults)) {
            is SearchSubmitAction.Open -> {
                handleSearchResultClick(action.result)
                true
            }

            is SearchSubmitAction.OpenUrl -> {
                handleSearchResultClick(SearchResult.Web(action.url, true))
                true
            }

            is SearchSubmitAction.WebSearch -> {
                handleSearchResultClick(SearchResult.Web(action.query, false))
                true
            }

            SearchSubmitAction.None -> false
        }
    }

    fun closeSearchOrDismiss() {
        if (isSearchUIActive) {
            searchQuery = ""
            selectedSearchType = SearchType.Apps
            isSearchActiveInternal = false
            focusManager.clearFocus()
            keyboardController?.hide()
        } else {
            onDismiss()
        }
    }

    // ---- Non-touch navigation handlers (need `scope` and `closeSearchOrDismiss`, so they live
    // after those declarations). ----
    val scope = rememberCoroutineScope()

    // The apps the highlight moves through: the grid list only. The recent row is a shortcut strip
    // whose apps also appear in the grid, so including it here would highlight the same app twice.
    fun navItems(): List<AppInfo> = filteredApps

    // True when the grid cell at [navIndex] (position in [navItems]) carries the highlight.
    fun isNavIndexFocused(navIndex: Int): Boolean = focusedAppIndex == navIndex

    // Grid index of the app at [navIndex] in [navItems]: the grid reserves its first spanned slot
    // for the recent/web header, so the apps start at list index 1.
    fun gridIndexOf(navIndex: Int): Int {
        val headerOffset = if (isGridLayout && selectedSearchType == SearchType.Apps) 1 else 0
        return (navIndex + headerOffset).coerceAtLeast(0)
    }

    // Scrolls just enough to bring the grid item at [targetIndex] fully into view - one small step
    // at a time. It never calls animateScrollToItem, which snaps the target to the very top of the
    // viewport and looked like a full-page jump (and could leave the row behind the dock).
    fun ensureScrolledIntoView(targetIndex: Int) {
        val info = activeGridState.layoutInfo

        // While a layout pass has not happened yet, nothing to compute.
        if (info.visibleItemsInfo.isEmpty()) return

        // The search bar floats over the top of the grid, so keep the highlighted row clear of it.
        val searchBarOverlayPx = barHeightPx + with(density) { LargestPadding.toPx() }.toInt()
        val topEdge = info.viewportStartOffset + searchBarOverlayPx
        // The dock floats over the bottom of the grid, so keep the highlighted row clear of it.
        val dockOverlayPx = if (isDockHiddenInDrawer) 0 else with(density) { drawerBottomPadding.toPx() }.toInt()
        val bottomEdge = info.viewportEndOffset - dockOverlayPx

        val item = info.visibleItemsInfo.firstOrNull { it.index == targetIndex }
        val delta: Float = if (item != null) {
            val itemTop = item.offset.y
            val itemBottom = item.offset.y + item.size.height
            when {
                itemTop < topEdge -> (itemTop - topEdge).toFloat()
                itemBottom > bottomEdge -> (itemBottom - bottomEdge).toFloat()
                else -> 0f
            }
        } else {
            // Off screen: step by exactly the distance to the nearest visible item of the same
            // column, so we move by whole rows rather than jumping the target to the top.
            val first = info.visibleItemsInfo.first()
            val last = info.visibleItemsInfo.last()
            val targetAbove = targetIndex < first.index
            val rowHeight = (info.visibleItemsInfo.firstOrNull { it.index == first.index + navColumns }
                ?.offset?.y?.minus(first.offset.y)) ?: first.size.height
            if (targetAbove) {
                (-(first.offset.y - topEdge)).toFloat() -
                    rowHeight.toFloat() * ((first.index - targetIndex) / navColumns)
            } else {
                (last.size.height + (last.offset.y + last.size.height - bottomEdge)).toFloat() +
                    rowHeight.toFloat() * ((targetIndex - last.index) / navColumns)
            }
        }

        if (delta != 0f) {
            runCatching { scope.launch { activeGridState.animateScrollBy(delta) } }
        }
    }

    // Moves the highlight to the app at [index] in [navItems], focuses that cell (so the Android
    // focus system agrees with the highlight) and scrolls it into view with a minimal step.
    fun moveFocusTo(index: Int) {
        val items = navItems()
        if (items.isEmpty()) return
        val clamped = index.coerceIn(0, items.lastIndex)
        focusedAppIndex = clamped
        runCatching { requesterFor(items[clamped]).requestFocus() }
        ensureScrolledIntoView(gridIndexOf(clamped))
    }

    // Explicit index-based navigation. We drive the highlight ourselves rather than relying on
    // Compose's arrow traversal (a lazy grid eats arrow keys for scrolling, so it never moved the
    // highlight). This reacts to every key that reaches the app: a controller's D-pad, MindControl's
    // forwarded arrows and injected keys. Each cell still reports focus so accessibility focus search
    // stays in sync.
    fun handleDrawerNavKey(event: KeyEvent): Boolean {
        val action = keyEventToNavAction(event) ?: return false
        return when (action) {
            DrawerNavAction.Select -> {
                // Space also maps to Select, but while a query is being typed it is a literal
                // character for the text field, not a confirmation - let it through.
                if (isSearchFocused && !event.isConfirmKey()) return false

                // Enter first acts on the query itself, in every search category. submitSearch()
                // only declines for an ambiguous app query, where we fall through to opening the
                // highlighted app.
                if (event.isConfirmKey() && submitSearch()) return true

                val app = navItems().getOrNull(focusedAppIndex) ?: return false
                onAppClick(appKey(app))
                onDismiss()
                true
            }

            DrawerNavAction.ContextMenu -> {
                val app = navItems().getOrNull(focusedAppIndex) ?: return false
                appMenuInfo = app to (menuCard?.takeIf { it.first == app }?.second?.topLeft ?: Offset.Zero)
                true
            }

            DrawerNavAction.Back -> {
                closeSearchOrDismiss()
                true
            }

            DrawerNavAction.Up -> {
                // Up climbs out of the app list in stages:
                //  1. while there is a row above, keep moving the highlight up;
                //  2. at the top row, move focus into the search bar;
                //  3. pressing Up again (with the search bar focused) closes the drawer.
                //
                // Escalation (steps 2 and 3) only happens on the initial press, never on key
                // auto-repeat: holding Up would otherwise blow straight through the search bar and
                // close the drawer in one gesture.
                val isRepeat = event.nativeKeyEvent.repeatCount > 0
                when {
                    isSearchFocused -> {
                        if (!isRepeat) onDismiss()
                    }

                    focusedAppIndex < navColumns -> {
                        // First row (or nothing focused): hand focus to the search bar so typing
                        // searches instead of moving the highlight.
                        if (!isRepeat) {
                            focusRequester.requestFocus()
                            isSearchActiveInternal = true
                        }
                    }

                    else -> {
                        val next = focusIndexAfterMove(
                            current = focusedAppIndex,
                            columns = navColumns,
                            itemCount = navItems().size,
                            action = action,
                            pageSize = navColumns * 4
                        )
                        moveFocusTo(next)
                    }
                }
                true
            }

            DrawerNavAction.Down -> {
                // Coming back down from the search bar should return to the app highlight rather
                // than scroll the (empty) results list.
                if (isSearchFocused) {
                    if (filteredApps.isEmpty()) {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    } else {
                        moveFocusTo(0)
                    }
                } else {
                    val next = focusIndexAfterMove(
                        current = focusedAppIndex,
                        columns = navColumns,
                        itemCount = navItems().size,
                        action = action,
                        pageSize = navColumns * 4
                    )
                    moveFocusTo(if (focusedAppIndex < 0) 0 else next)
                }
                true
            }

            DrawerNavAction.Left,
            DrawerNavAction.Right,
            DrawerNavAction.PageUp,
            DrawerNavAction.PageDown -> {
                val next = focusIndexAfterMove(
                    current = focusedAppIndex,
                    columns = navColumns,
                    itemCount = navItems().size,
                    action = action,
                    pageSize = navColumns * 4
                )
                moveFocusTo(if (focusedAppIndex < 0) 0 else next)
                true
            }

            DrawerNavAction.TypeChar -> false
        }
    }

    // Route hardware keys from the Activity to this drawer while it is visible, so arrows, D-pad
    // and MindControl's forwarded keys all reach the same handler no matter what holds focus.
    DisposableEffect(keyDispatcher) {
        keyDispatcher.handler = { event -> handleDrawerNavKey(event) }
        onDispose { keyDispatcher.handler = null }
    }

    // Focus the first app when the drawer opens (unless the search field should take the keyboard),
    // so a D-pad / controller / arrow key works straight away. Android's focus system then moves
    // the highlight between cells on its own.
    //
    // Only do this when the user is actually navigating with a hardware / HID device: a purely
    // touch user should never see a focus highlight on the first app they never asked for. If the
    // user later picks up a D-pad while the drawer is open, handleDrawerNavKey focuses on the next
    // key press anyway.
    LaunchedEffect(isVisible, shouldOpenKeyboard, isSearchUIActive) {
        if (!isVisible) return@LaunchedEffect
        if (!HardwareInputState.isHardwareNavigationActive) return@LaunchedEffect
        withFrameNanos { }
        withFrameNanos { }
        if (!shouldOpenKeyboard && !isSearchUIActive) {
            if (focusedAppIndex < 0) focusedAppIndex = 0
            navItems().firstOrNull()?.let { app ->
                runCatching { requesterFor(app).requestFocus() }
            }
        }
    }

    // Keep the highlight valid when the app list shrinks (e.g. filtering as the user types).
    LaunchedEffect(filteredApps.size, searchQuery) {
        if (focusedAppIndex > navItems().lastIndex) {
            focusedAppIndex = navItems().lastIndex.coerceAtLeast(0)
        }
    }

    val onUninstallApp: (String) -> Unit = { packageName ->
        val intent = Intent(Intent.ACTION_DELETE, "package:$packageName".toUri())
        context.startActivity(intent)
    }

    val onAppInfo: (String) -> Unit = { packageName ->
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
        context.startActivity(intent)
    }

    val onHideApp: (String) -> Unit = { packageName ->
        viewModel.hideApp(packageName)
    }

    val onUnhideApp: (String) -> Unit = { packageName ->
        viewModel.unhideApp(packageName)
    }

    // Launch-mode entries shared by both app context menus: split screen on every version,
    // bubble only on Android 17 (API 37) and only once the launcher is able to request one.
    val splitScreenLabel = stringResource(R.string.split_screen)
    val uninstallLabel = stringResource(R.string.uninstall)
    val appInfoLabel = stringResource(R.string.app_info)
    val editLabel = stringResource(R.string.edit)
    val unhideLabel = stringResource(R.string.unhide)
    val hideLabel = stringResource(R.string.hide)

    val appMenuOrder by viewModel.appMenuOrder.collectAsState()

    @Composable
    fun buildAppMenuItems(app: AppInfo, isSearch: Boolean, closeMenu: () -> Unit): List<MenuItem> {
        val errorColor = colorScheme.error
        val errorContainerColor = errorColor.copy(alpha = if (isSearch) 0.15f else 0.25f)
        
        return remember(app, isSearch, appMenuOrder, hiddenApps) {
            val list = mutableListOf<MenuItem>()
            appMenuOrder.forEach { itemId ->
                when (AppMenuItem.fromId(itemId)) {
                    AppMenuItem.UNINSTALL -> {
                        list.add(
                            MenuItem(
                                text = uninstallLabel,
                                onClick = {
                                    onUninstallApp(app.packageName)
                                    closeMenu()
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        null,
                                        menuCardReporter(app)
                                    )
                                },
                                textColor = errorColor,
                                containerColor = errorContainerColor
                            )
                        )
                    }

                    AppMenuItem.APP_INFO -> {
                        list.add(
                            MenuItem(
                                text = appInfoLabel,
                                onClick = {
                                    onAppInfo(app.packageName)
                                    closeMenu()
                                },
                                leadingIcon = { Icon(Icons.Rounded.Info, null) }
                            )
                        )
                    }

                    AppMenuItem.EDIT -> {
                        list.add(
                            MenuItem(
                                text = editLabel,
                                onClick = {
                                    onEditApp(app)
                                    closeMenu()
                                },
                                leadingIcon = { Icon(Icons.Rounded.Edit, null) }
                            )
                        )
                    }

                    AppMenuItem.HIDE -> {
                        val isHidden = app.packageName in hiddenApps
                        list.add(
                            MenuItem(
                                text = if (isHidden) unhideLabel else hideLabel,
                                onClick = {
                                    if (isHidden) onUnhideApp(app.packageName)
                                    else onHideApp(app.packageName)
                                    closeMenu()
                                },
                                leadingIcon = {
                                    Icon(
                                        if (isHidden) Icons.Rounded.Visibility
                                        else Icons.Rounded.VisibilityOff, null
                                    )
                                }
                            )
                        )
                    }

                    AppMenuItem.SPLIT_SCREEN -> {
                        list.add(
                            MenuItem(
                                text = splitScreenLabel,
                                onClick = {
                                    closeMenu()
                                    viewModel.launchAppInSplitScreen(if (app.className.isNotEmpty()) "${app.packageName}/${app.className}" else app.packageName)
                                    onDismiss()
                                },
                                leadingIcon = { Icon(Icons.Rounded.VerticalSplit, null) }
                            )
                        )
                    }

                    null -> {}
                }
            }
            list
        }
    }

    val backProgress = remember { Animatable(0f) }
    val searchBackProgress = remember { Animatable(0f) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(closeSearchTrigger) {
        if (closeSearchTrigger > 0) {
            closeSearchOrDismiss()
        }
    }

    val searchActiveProgress by animateFloatAsState(
        targetValue = if (isSearchUIActive) 0f else 1f,
        animationSpec = tween(300),
        label = "SearchActiveProgress"
    )
    val iconMorphProgress = max(searchActiveProgress, searchBackProgress.value)

    // 1. Search Back Handler: Handles dismissing search/categories
    PredictiveBackHandler(enabled = isVisible && isSearchUIActive) { progress ->
        try {
            progress.collect { backEvent ->
                val eased = FastOutSlowInEasing.transform(backEvent.progress)
                searchBackProgress.snapTo(eased)
            }
            // Committed: Close search
            scope.launch {
                // Simultaneously start the layout shrink and finish the fade
                isSearchActiveInternal = false
                searchQuery = ""
                selectedSearchType = SearchType.Apps
                focusManager.clearFocus()
                keyboardController?.hide()

                // Animate to 1.0 (fully dismissed) to sync with the current gesture progress
                searchBackProgress.animateTo(1f, tween(300))
                // Reset for next time
                searchBackProgress.snapTo(0f)
            }
        } catch (_: CancellationException) {
            scope.launch { searchBackProgress.animateTo(0f, tween(220)) }
        }
    }

    // 2. Drawer Back Handler: Handles dismissing the whole drawer
    PredictiveBackHandler(enabled = isVisible && !isSearchUIActive) { progress ->
        try {
            progress.collect { backEvent ->
                val eased = FastOutSlowInEasing.transform(backEvent.progress)
                backProgress.snapTo(eased)
            }
            // Committed: Close drawer
            currentOnDismiss()
        } catch (_: CancellationException) {
            scope.launch { backProgress.animateTo(0f, tween(220)) }
        }
    }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var sheetHeightPx by remember { mutableIntStateOf(0) }

    val currentProgress = remember(offsetY, sheetHeightPx, backProgress.value) {
        val dragProgress =
            if (sheetHeightPx > 0) (1f - (offsetY / sheetHeightPx)).coerceIn(0f, 1f) else 1f
        dragProgress * (1f - backProgress.value)
    }

    LaunchedEffect(currentProgress) {
        onProgress(currentProgress)
    }

    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    val flingDismissVelocity = 1200f

    var lastScrollTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Observer scroll for dock hiding
    val activeState = if (isGridLayout) gridState else listState

    val isScrolledToEnd by remember {
        derivedStateOf {
            val layoutInfo = activeState.layoutInfo
            val totalItemsNumber = layoutInfo.totalItemsCount
            if (totalItemsNumber == 0) return@derivedStateOf false
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull() ?: return@derivedStateOf false
            lastVisibleItem.index >= totalItemsNumber - 1
        }
    }

    LaunchedEffect(activeState.isScrollInProgress, isScrolledToEnd) {
        if (hideDockScrolling) {
            if (activeState.isScrollInProgress) {
                lastScrollTime = System.currentTimeMillis()
            }
            if (isScrolledToEnd) {
                onDockVisibilityChange(true)
            }
        } else {
            onDockVisibilityChange(true)
        }
    }

    LaunchedEffect(hideDockScrolling, lastScrollTime) {
        if (hideDockScrolling) {
            delay(2.seconds)
            if (System.currentTimeMillis() - lastScrollTime >= 2000) {
                onDockVisibilityChange(true)
            }
        }
    }

    val dockScrollConnection = remember(hideDockScrolling) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (hideDockScrolling && source == NestedScrollSource.UserInput) {
                    if (available.y < -5f) { // Scrolling down
                        if (!isScrolledToEnd) {
                            onDockVisibilityChange(false)
                        }
                    } else if (available.y > 5f) { // Scrolling up
                        onDockVisibilityChange(true)
                    }
                }
                return Offset.Zero
            }
        }
    }

    val sheetDragConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && offsetY > 0f) {
                    val consume = available.y.coerceAtLeast(-offsetY)
                    offsetY += consume
                    return Offset(0f, consume)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    offsetY += available.y
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (offsetY > 0f) {
                    val target = if (sheetHeightPx > 0) sheetHeightPx.toFloat() else offsetY + 1000f
                    if (offsetY > dismissThresholdPx || available.y > flingDismissVelocity) {
                        animate(offsetY, target, animationSpec = tween(220)) { v, _ -> offsetY = v }
                        currentOnDismiss()
                    } else {
                        animate(offsetY, 0f) { v, _ -> offsetY = v }
                    }
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned {
                drawerOrigin = it.positionOnScreen()
                drawerInWindow = it.positionInWindow()
            }
            .pointerInput(Unit) {
                // Dismiss only when the tap lands on the scrim *outside* the sheet.
                // Waiting for UP (not the initial DOWN) means a tap that starts on the
                // sheet - e.g. the search field - is never stolen from the child that
                // claims it, so the text field reliably receives focus.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val up = waitForUpOrCancellation() ?: return@awaitEachGesture
                    if (up.changedToUpIgnoreConsumed() &&
                        (down.isConsumed || up.isConsumed).not()
                    ) {
                        onDismiss()
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    val p = backProgress.value
                    val s = 1f - 0.08f * p
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    translationY = offsetY + ExtraLargerSpacer.toPx() * p
                }
                .onSizeChanged { sheetHeightPx = it.height }
                .statusBarsPadding()
                .then(
                    if (isWideScreen) {
                        Modifier.padding(horizontal = DefaultFABSize).widthIn(max = 640.dp).fillMaxHeight()
                    } else {
                        Modifier.fillMaxSize()
                    }
                )
                .graphicsLayer(clip = false)
                .background(
                    containerColor,
                    run {
                        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                        RoundedCornerShape(
                            topStart = if (statusBarHeight > NoSpacing) BiggestCornerRadius else NoCornerRadius,
                            topEnd = if (statusBarHeight > NoSpacing) BiggestCornerRadius else NoCornerRadius
                        )
                    }
                )
                // Consume every touch that lands on the sheet so it can never fall
                // through to the scrim's dismiss handler. Transparent indication keeps
                // the sheet visually unchanged.
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .animateContentSize(animationSpec = tween(300))
                    .graphicsLayer(clip = false)
                    // Catch navigation keys wherever they land in the drawer. onPreviewKeyEvent runs
                    // before descendants, so a key is handled even if focus sits on the sheet rather
                    // than a cell.
                    .onPreviewKeyEvent { event -> handleDrawerNavKey(event) }
            ) {
                Spacer(Modifier.height(LargestSpacer))

                // Drag handle: grab and pull down to dismiss the drawer, snap back otherwise.
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(
                            colorScheme.onSurfaceVariant.copy(alpha = 0.6f), CircleShape
                        )
                        .align(Alignment.CenterHorizontally)
                        .pointerInput(Unit) {
                            var dragVelocity = 0f
                            detectVerticalDragGestures(
                                onDragStart = { dragVelocity = 0f },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    // Pull down freely; never let the sheet rise above rest.
                                    offsetY = (offsetY + dragAmount).coerceAtLeast(0f)
                                    // Exponential moving average of the deltas, for fling detection.
                                    dragVelocity = dragVelocity * 0.5f + dragAmount * 0.5f
                                },
                                onDragEnd = {
                                    if (offsetY > dismissThresholdPx || dragVelocity > flingDismissVelocity) {
                                        val target =
                                            if (sheetHeightPx > 0) sheetHeightPx.toFloat() else offsetY + 1000f
                                        scope.launch {
                                            animate(offsetY, target, animationSpec = tween(220)) { v, _ -> offsetY = v }
                                            currentOnDismiss()
                                        }
                                    } else if (offsetY > 0f) {
                                        scope.launch {
                                            animate(offsetY, 0f, animationSpec = tween(220)) { v, _ -> offsetY = v }
                                        }
                                    }
                                },
                                onDragCancel = {
                                    if (offsetY > 0f) {
                                        scope.launch {
                                            animate(offsetY, 0f, animationSpec = tween(220)) { v, _ -> offsetY = v }
                                        }
                                    }
                                }
                            )
                        }
                )

                Spacer(Modifier.height(LargestSpacer))

                // Bar floats over the scrolling list; the list is hazed where it passes behind it.
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = LargestPadding)
                        .graphicsLayer(clip = false)
                ) {
                    val animatedBarHeight by animateFloatAsState(
                        targetValue = barHeightPx.toFloat(),
                        animationSpec = tween(500),
                        label = "barHeight"
                    )
                    val contentTopPadding = with(density) { animatedBarHeight.toDp() } + LargestPadding

                    val filteredHistory = remember(searchHistory, selectedSearchType, moveWebSearch) {
                        searchHistory.filter { entry ->
                            when (selectedSearchType) {
                                SearchType.Apps -> entry.type == SearchHistoryType.APP || (moveWebSearch && entry.type == SearchHistoryType.WEB)
                                SearchType.Contacts -> entry.type == SearchHistoryType.CONTACT
                                SearchType.Files -> entry.type == SearchHistoryType.FILE
                                SearchType.Web -> entry.type == SearchHistoryType.WEB
                            }
                        }
                    }

                    if (isGridLayout && selectedSearchType == SearchType.Apps) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(gridColumns),
                            state = gridState,
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(dockScrollConnection)
                                .nestedScroll(sheetDragConnection)
                                .then(if (blurEnabled) Modifier.hazeSource(hazeState) else Modifier)
                                .clip(RoundedCornerShape(topStart = BiggerCornerRadius, topEnd = BiggerCornerRadius)),
                            contentPadding = PaddingValues(
                                top = contentTopPadding, bottom = drawerBottomPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(if (showLabels) ExtraLargerSpacer else LargestSpacer),
                            horizontalArrangement = Arrangement.spacedBy(LargestSpacer)
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box {
                                    this@Column.AnimatedVisibility(
                                        visible = searchQuery.isEmpty(),
                                        enter = fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { -it } + expandVertically(animationSpec = tween(300), clip = false),
                                        exit = fadeOut(animationSpec = tween(300)) + slideOutVertically(animationSpec = tween(600)) { -it } + shrinkVertically(animationSpec = tween(600), clip = false),
                                        modifier = Modifier.graphicsLayer(clip = false)
                                    ) {
                                        if (recentApps.isNotEmpty()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(SmallSpacer)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(
                                                        LargestSpacer
                                                    )
                                                ) {
                                                    recentApps.forEach { app ->
                                                        // Keyed by package and class so a removed app's slot is never reused for the next one
                                                        key("${app.packageName}/${app.className}") {
                                                            Box(
                                                                modifier = Modifier.weight(1f),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                AppDrawerGridLayout(
                                                                    app = app,
                                                                    notificationCount = groupedNotifications[app.packageName]?.size ?: 0,
                                                                    badgeType = badgeType,
                                                                    onAppClick = onAppClick,
                                                                    onDismiss = onDismiss,
                                                                    onPinApp = onPinApp,
                                                                    dragDropState = dragDropState,
                                                                    onLongPress = { appMenuInfo = app to it },
// The menu opens on the haptic, so a drag starting right after has to close it again.
onLongPressCancelled = { appMenuInfo = null },
                                                                    iconShape = iconShape,
                                                                    showShadow = showShadow,
                                                                    showLabels = showLabels,
                                                                    // The recent row is a non-navigable shortcut strip: its apps are also
                                                                    // in the grid below, so only that copy carries the highlight.
                                                                    isFocused = false
                                                                )
                                                            }
                                                        }
                                                    }
                                                    repeat(recentCount - recentApps.size) {
                                                        Spacer(Modifier.weight(1f))
                                                    }
                                                }

                                                AllAppsDivider()
                                            }
                                        }
                                    }
                                }
                            }

                            if (moveWebSearch && searchQuery.isNotBlank()) {
                                val webResults = searchResults.filterIsInstance<SearchResult.Web>()
                                if (webResults.isNotEmpty()) {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        WebResultsGroup(
                                            results = webResults,
                                            onClick = { handleSearchResultClick(it) },
                                            modifier = Modifier.padding(bottom = MediumPadding)
                                        )
                                    }
                                }
                            }

                            // Keyed by package and class so each item's state and gesture handlers follow
                            // their app instead of staying at a list position
                            itemsIndexed(filteredApps, key = { _, app -> "${app.packageName}/${app.className}" }) { index, app ->
                                AppDrawerGridLayout(
                                    app = app,
                                    notificationCount = groupedNotifications[app.packageName]?.size ?: 0,
                                    badgeType = badgeType,
                                    onAppClick = { _ -> onAppClick(if (app.className.isNotEmpty()) "${app.packageName}/${app.className}" else app.packageName) },
                                    onDismiss = onDismiss,
                                    onPinApp = onPinApp,
                                    dragDropState = dragDropState,
                                    onLongPress = { appMenuInfo = app to it },
// The menu opens on the haptic, so a drag starting right after has to close it again.
onLongPressCancelled = { appMenuInfo = null },
                                    iconShape = iconShape,
                                    showShadow = showShadow,
                                    showLabels = showLabels,
                                    isFocused = isNavIndexFocused(index),
                                    focusRequester = requesterFor(app),
                                    onFocusChanged = { focused ->
                                        if (focused) {
                                            focusedAppIndex = index
                                            ensureScrolledIntoView(gridIndexOf(index))
                                        }
                                    },
                                    onKeyEvent = { event -> handleDrawerNavKey(event) }
                                )
                            }

                            if (moveWebSearch && searchQuery.isNotBlank()) {
                                if (filteredHistory.isNotEmpty()) {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        SearchHistoryBlock(
                                            history = filteredHistory,
                                            context = context,
                                            onSearchWeb = {
                                                searchQuery = it
                                                viewModel.performSearch(it)
                                            },
                                            onAppClick = {
                                                onAppClick(it)
                                                onDismiss()
                                            },
                                            onDismiss = onDismiss
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(if (isWideScreen) 2 else 1),
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(dockScrollConnection)
                                .nestedScroll(sheetDragConnection)
                                .then(if (blurEnabled) Modifier.hazeSource(hazeState) else Modifier)
                                .clip(RoundedCornerShape(topStart = BiggerCornerRadius, topEnd = BiggerCornerRadius)),
                            contentPadding = PaddingValues(
                                top = contentTopPadding, bottom = drawerBottomPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(MediumSpacer),
                            horizontalArrangement = Arrangement.spacedBy(LargestSpacer)
                        ) {
                            if (selectedSearchType == SearchType.Apps) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Box {
                                        this@Column.AnimatedVisibility(
                                            visible = searchQuery.isEmpty(),
                                            enter = fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { -it } + expandVertically(animationSpec = tween(300), clip = false),
                                            exit = fadeOut(animationSpec = tween(300)) + slideOutVertically(animationSpec = tween(300)) { -it } + shrinkVertically(animationSpec = tween(300), clip = false),
                                            modifier = Modifier.graphicsLayer(clip = false)
                                        ) {
                                            if (recentApps.isNotEmpty()) {
                                                Column(verticalArrangement = Arrangement.spacedBy(SmallSpacer)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(
                                                            LargestSpacer
                                                        )
                                                    ) {
                                                        recentApps.forEach { app ->
                                                            // Keyed by package and class so a removed app's slot is never reused for the next one
                                                            key("${app.packageName}/${app.className}") {
                                                                Box(
                                                                    modifier = Modifier.weight(1f),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    AppDrawerGridLayout(
                                                                        app = app,
                                                                        notificationCount = groupedNotifications[app.packageName]?.size ?: 0,
                                                                        badgeType = badgeType,
                                                                        onAppClick = onAppClick,
                                                                        onDismiss = onDismiss,
                                                                        onPinApp = onPinApp,
                                                                        dragDropState = dragDropState,
                                                                        onLongPress = { appMenuInfo = app to it },
// The menu opens on the haptic, so a drag starting right after has to close it again.
onLongPressCancelled = { appMenuInfo = null },
                                                                        iconShape = iconShape,
                                                                        showShadow = showShadow,
                                                                        showLabels = showLabels
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        repeat(recentCount - recentApps.size) {
                                                            Spacer(Modifier.weight(1f))
                                                        }
                                                    }

                                                    AllAppsDivider(
                                                        modifier = Modifier.padding(
                                                            bottom = ExtraLargePadding
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (moveWebSearch && searchQuery.isNotBlank()) {
                                    val webResults = searchResults.filterIsInstance<SearchResult.Web>()
                                    if (webResults.isNotEmpty()) {
                                        item(span = { GridItemSpan(maxLineSpan) }) {
                                            WebResultsGroup(
                                                results = webResults,
                                                onClick = { handleSearchResultClick(it) },
                                                modifier = Modifier.padding(bottom = MediumPadding)
                                            )
                                        }
                                    }
                                }

                                // Keyed by package and class so itemPos/pressOffset and the gesture
                                // handlers below always belong to the app shown in the row
                                itemsIndexed(filteredApps, key = { _, app -> "${app.packageName}/${app.className}" }) { index, app ->
                                    // Plain MutableState objects (instead of `by remember`) so the
                                    // gesture handlers below capture the state, not a one-shot value.
                                    val itemPosState = remember { mutableStateOf(Offset.Zero) }
                                    val pressOffsetState = remember { mutableStateOf(Offset.Zero) }
                                    val isActualDragState = remember { mutableStateOf(false) }

                                    val viewConfiguration = LocalViewConfiguration.current
                                    val customViewConfiguration = remember(viewConfiguration) {
                                        object : ViewConfiguration by viewConfiguration {
                                            override val touchSlop: Float
                                                get() = viewConfiguration.touchSlop * 3f
                                        }
                                    }

                                    CompositionLocalProvider(LocalViewConfiguration provides customViewConfiguration) {
                                        val listItemFocused = isNavIndexFocused(index)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = if (showLabels) Arrangement.Start else Arrangement.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(LargestCornerRadius))
                                                .onGloballyPositioned { itemPosState.value = it.positionInRoot() }
                                                .focusRequester(requesterFor(app))
                                                .focusable()
                                                .onFocusChanged { state ->
                                                    if (state.isFocused) {
                                                        focusedAppIndex = index
                                                        ensureScrolledIntoView(gridIndexOf(index))
                                                    }
                                                }
                                                .onKeyEvent { event -> handleDrawerNavKey(event) }
                                                .then(
                                                    if (listItemFocused) {
                                                        Modifier.border(
                                                            width = AppListItemFocusRingWidth,
                                                            color = colorScheme.primary,
                                                            shape = RoundedCornerShape(LargestCornerRadius)
                                                        )
                                                    } else Modifier
                                                )
                                                .pointerInput("${app.packageName}/${app.className}") {
                                                    detectTapGestures(
                                                        onTap = {
                                                            onAppClick(if (app.className.isNotEmpty()) "${app.packageName}/${app.className}" else app.packageName)
                                                            onDismiss()
                                                        })
                                                }
                                                .pointerInput("${app.packageName}/${app.className}") {
                                                    var totalDragDistance = 0f
                                                    detectDragGesturesAfterLongPress(onDragStart = { offset ->
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        isActualDragState.value = false
                                                        pressOffsetState.value = offset
                                                        totalDragDistance = 0f
                                                        // Show the menu the instant the long press
                                                        // fires instead of waiting for the release.
                                                        appMenuInfo = app to (itemPosState.value + offset)
                                                    }, onDrag = { change, dragAmount ->
                                                        totalDragDistance += dragAmount.getDistance()
                                                        val threshold = with(density) { ExtraLargerSpacing.toPx() }

                                                        if (totalDragDistance > threshold && !isActualDragState.value) {
                                                            isActualDragState.value = true
                                                            dragDropState.startDrag(
                                                                app, itemPosState.value + pressOffsetState.value
                                                            )
                                                            // It turned into a drag after all, so
                                                            // drop the menu the long press opened.
                                                            appMenuInfo = null
                                                        }

                                                        if (isActualDragState.value) {
                                                            change.consume()
                                                            dragDropState.dragOffset += dragAmount

                                                            if (dragDropState.dockBounds.contains(
                                                                    dragDropState.dragOffset
                                                                )
                                                            ) {
                                                                val relativeX =
                                                                    dragDropState.dragOffset.x - dragDropState.dockBounds.left
                                                                val itemWidth =
                                                                    with(density) { ExtraBiggestBigSpacing.toPx() }
                                                                dragDropState.targetIndex =
                                                                    (relativeX / itemWidth).toInt()
                                                                        .coerceIn(0, 100)
                                                            } else {
                                                                dragDropState.targetIndex = -1
                                                            }
                                                        }
                                                    }, onDragEnd = {
                                                        if (isActualDragState.value) {
                                                            val finalPos = dragDropState.dragOffset
                                                            val verticalDist =
                                                                if (finalPos.y < dragDropState.dockBounds.top) {
                                                                    dragDropState.dockBounds.top - finalPos.y
                                                                } else if (finalPos.y > dragDropState.dockBounds.bottom) {
                                                                    finalPos.y - dragDropState.dockBounds.bottom
                                                                } else 0f

                                                            val hitThreshold =
                                                                with(density) { HugestSpacing.toPx() }

                                                            if (dragDropState.dockBounds.contains(
                                                                    finalPos
                                                                ) || verticalDist < hitThreshold
                                                            ) {
                                                                onPinApp(
                                                                    app.packageName,
                                                                    dragDropState.targetIndex
                                                                )
                                                            }
                                                        }
                                                        // The menu was already shown when the long
                                                        // press fired; a plain release needs no
                                                        // action here.
                                                        dragDropState.stopDrag()
                                                    }, onDragCancel = { dragDropState.stopDrag() })
                                                }
                                                .padding(horizontal = MediumPadding, vertical = MediumPadding)) {
                                            Box(contentAlignment = Alignment.TopEnd) {
                                                app.icon?.let { icon ->
                                                    val shape = iconShape.getShape()
                                                    Image(
                                                        bitmap = icon.toBitmap().asImageBitmap(),
                                                        contentDescription = app.label,
                                                        modifier = Modifier
                                                            .size(ExtraBiggerSpacing)
                                                            .then(if (showShadow) Modifier.shadow(SmallElevation, shape) else Modifier)
                                                            .clip(shape)
                                                    )
                                                }
                                                NotificationBadge(
                                                    count = groupedNotifications[app.packageName]?.size ?: 0,
                                                    badgeType = badgeType,
                                                    appIcon = app.icon,
                                                    modifier = Modifier.offset(x = SmallerSpacing, y = SmallerSpacing * (-1))
                                                )
                                            }
                                            if (showLabels) {
                                                Spacer(Modifier.width(LargestSpacer))
                                                Text(
                                                    app.label,
                                                    color = colorScheme.onSurface,
                                                    fontSize = 16.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                if (moveWebSearch && searchQuery.isNotBlank()) {
                                    if (filteredHistory.isNotEmpty()) {
                                        item(span = { GridItemSpan(maxLineSpan) }) {
                                            SearchHistoryBlock(
                                                history = filteredHistory,
                                                context = context,
                                                onSearchWeb = {
                                                    searchQuery = it
                                                    viewModel.performSearch(it)
                                                },
                                                onAppClick = {
                                                    onAppClick(it)
                                                    onDismiss()
                                                },
                                                onDismiss = onDismiss
                                            )
                                        }
                                    }
                                }
                            } else {
                                if (searchQuery.isNotEmpty()) {
                                    if (selectedSearchType == SearchType.Web) {
                                        item(span = { GridItemSpan(maxLineSpan) }) {
                                            WebResultsGroup(
                                                results = filteredResults.filterIsInstance<SearchResult.Web>(),
                                                onClick = { handleSearchResultClick(it) }
                                            )
                                        }
                                    } else {
                                        items(filteredResults) { result ->
                                            SearchResultItem(
                                                result = result,
                                                onClick = { handleSearchResultClick(it) },
                                                onLongClick = { it, offset ->
                                                    if (it is SearchResult.App) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        searchResultPressOffset = offset
                                                        searchResultMenuApp = it.appInfo
                                                    }
                                                },
                                                iconShape = iconShape,
                                                showShadow = showShadow
                                            )
                                        }
                                    }
                                }

                                if (filteredHistory.isNotEmpty()) {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        SearchHistoryBlock(
                                            history = filteredHistory,
                                            context = context,
                                            onSearchWeb = {
                                                searchQuery = it
                                                viewModel.performSearch(it)
                                            },
                                            onAppClick = {
                                                onAppClick(it)
                                                onDismiss()
                                            },
                                            onDismiss = onDismiss
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val webResults = searchResults.filterIsInstance<SearchResult.Web>()
                    if (filteredApps.isEmpty() && searchQuery.isNotBlank() && selectedSearchType == SearchType.Apps && (!moveWebSearch || webResults.isEmpty())) {
                        Text(
                            stringResource(R.string.no_apps_found),
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    searchResultMenuApp?.let { app ->
                        XenonDropDown(
                            expanded = true,
                            onDismissRequest = { searchResultMenuApp = null },
                            items = buildAppMenuItems(app, isSearch = true) { searchResultMenuApp = null },
                            hazeState = if (blurEnabled) hazeState else null,
                            offsetX = with(density) { searchResultPressOffset.x.toDp() },
                            offsetY = with(density) { searchResultPressOffset.y.toDp() },
                            anchorPos = Offset.Zero,
                            alignment = Alignment.Center,
                            mainContextFont = mainFontFamily,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .onSizeChanged { barHeightPx = it.height }
                            .graphicsLayer(clip = false)
                    ) {
                        this@Column.AnimatedVisibility(
                            visible = isSearchUIActive && advancedSearchEnabled,
                            enter = slideInVertically(animationSpec = tween(300, 500)) { -it } + expandVertically(
                                expandFrom = Alignment.Top,
                                animationSpec = tween(200),
                                clip = false
                            ) + fadeIn(animationSpec = tween(300, 500)),
                            exit = slideOutVertically(animationSpec = tween(300)) { -it } + shrinkVertically(
                                shrinkTowards = Alignment.Top,
                                animationSpec = tween(300),
                                clip = false
                            ) + fadeOut(animationSpec = tween(300)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = with(density) { searchBarHeightPx.toDp() })
                                .zIndex(0f)
                                .graphicsLayer {
                                    // Progressive back gesture support for search categories
                                    translationY = -searchBackProgress.value * ExtraLargeSpacing.toPx()
                                    alpha = 1f - searchBackProgress.value
                                }
                                .graphicsLayer(clip = false)
                        ) {
                            CompositionLocalProvider(
                                LocalTextStyle provides typography.labelMedium.copy(fontFamily = mainFontFamily)
                            ) {
                                val searchOptions = remember(moveWebSearch) {
                                    if (moveWebSearch) listOf(SearchType.Apps, SearchType.Contacts, SearchType.Files)
                                    else SearchType.entries
                                }
                                XenonSingleChoiceButtonGroup(
                                    options = searchOptions,
                                    selectedOption = if (moveWebSearch && selectedSearchType == SearchType.Web) SearchType.Apps else selectedSearchType,
                                    onOptionSelect = { selectedSearchType = it },
                                    label = {
                                        when(it) {
                                            SearchType.Apps -> stringResource(R.string.search_type_apps)
                                            SearchType.Contacts -> stringResource(R.string.search_type_contacts)
                                            SearchType.Files -> stringResource(R.string.search_type_files)
                                            SearchType.Web -> stringResource(R.string.search_type_web)
                                        }
                                    },
                                    icon = { _, _ -> },
                                    buttonHeight = BiggestBiggerSpacing,
                                    mainContextFont = mainFontFamily,
                                    subContextFont = subFontFamily,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = MediumPadding)
                                )
                            }
                        }

                        TopContentBar(
                            modifier = Modifier
                                .graphicsLayer(clip = false)
                                .zIndex(1f),
                            outsidePadding = PaddingValues(0.dp),
                            value = searchQuery,
                            onValueChange = { newValue ->
                                // A soft-keyboard "Enter" reaches us as a committed newline rather
                                // than as a key event, so it is turned into a submit here and kept
                                // out of the query. Hardware Enter is handled in
                                // handleDrawerNavKey instead.
                                if (newValue.contains('\n')) {
                                    searchQuery = newValue.replace("\n", "").trim()
                                    submitSearch()
                                } else {
                                    searchQuery = newValue
                                }
                            },
                            // Without this the field keeps its default ImeAction.Done +
                            // NoEnterAction, which renders as a checkmark that only dismisses the
                            // keyboard: the search could never be submitted from the touch
                            // keyboard. ImeAction.Search renders a search key and routes it to
                            // onSearch below.
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                            placeholder = stringResource(R.string.search),
                            hazeState = hazeState,
                            blurEnabled = blurEnabled,
                            navigationProgress = iconMorphProgress,
                            onNavigationClick = { closeSearchOrDismiss() },
                            fontFamily = mainFontFamily,
                            focusRequester = focusRequester,
                            onFocusChanged = { isSearchFocused = it.isFocused },
                            interactionSource = searchInteractionSource,
                            onBarClick = {
                                isSearchActiveInternal = true
                                pendingSearchFocus = true
                            },
                            onBarSizeChanged = { searchBarHeightPx = it.height },
                            onBarAnchorChanged = { searchBarAnchor = it },
                            menuExpanded = showMenu,
                            onMenuExpandedChange = { showMenu = it },
                            menuItems = listOf(
                                MenuItem(
                                    text = if (isGridLayout) stringResource(R.string.list_view) else stringResource(R.string.grid_view),
                                    onClick = onToggleLayout,
                                    dismissOnClick = true,
                                    leadingIcon = {
                                        Icon(
                                            if (isGridLayout) Icons.AutoMirrored.Rounded.ViewList
                                            else Icons.Rounded.GridView,
                                            contentDescription = stringResource(R.string.toggle_layout)
                                        )
                                    }),
                                MenuItem(
                                    text = stringResource(R.string.grid_columns),
                                    onClick = { showGridSizeDialog = true },
                                    dismissOnClick = true,
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.GridView,
                                            contentDescription = stringResource(R.string.grid_columns)
                                        )
                                    }),
                                MenuItem(
                                    text = stringResource(R.string.show_keyboard),
                                    onClick = { viewModel.setOpenKeyboard(!openKeyboard) },
                                    dismissOnClick = false,
                                    leadingIcon = {
                                        Icon(
                                            if (openKeyboard) Icons.Rounded.Visibility
                                            else Icons.Rounded.VisibilityOff,
                                            contentDescription = null
                                        )
                                    }),
                                MenuItem(
                                    text = stringResource(R.string.advanced_search),
                                    onClick = { viewModel.setAdvancedSearchEnabled(!advancedSearchEnabled) },
                                    dismissOnClick = false,
                                    leadingIcon = { Icon(if (advancedSearchEnabled) Icons.Rounded.Search else Icons.Rounded.SearchOff, null) }
                                ),
                                MenuItem(
                                    text = stringResource(R.string.settings),
                                    onClick = { onSettingsClick() },
                                    dismissOnClick = true,
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Settings,
                                            contentDescription = stringResource(R.string.settings)
                                        )
                                    })
                            ),
                            menuMainContextFont = mainFontFamily,
                            menuSubContextFont = subFontFamily
                        )
                    }
                }
            }
        }

        appMenuInfo?.let { (app, offset) ->
            XenonDropDown(
                expanded = true,
                onDismissRequest = { appMenuInfo = null },
                items = buildAppMenuItems(app, isSearch = false) { appMenuInfo = null },
                hazeState = if (blurEnabled) hazeState else null,
                offsetX = with(density) { offset.x.toDp() },
                offsetY = with(density) { offset.y.toDp() },
                anchorPos = Offset.Zero,
                alignment = Alignment.Center,
                mainContextFont = mainFontFamily,
            )
        }

        // The pressed app's icon, floated over whichever context menu is open
        MenuAppBadge(
            app = menuApp,
            card = menuCard?.takeIf { it.first == menuApp }?.second,
            safeArea = discSafeArea,
            hazeState = if (blurEnabled) hazeState else null
        )

        if (showGridSizeDialog) {
            AppDrawerGridSizeDialog(
                selected = appDrawerGridSize,
                isTablet = isWideScreen,
                onSelect = {
                    onGridSizeChange(it)
                    showGridSizeDialog = false
                },
                onDismiss = { showGridSizeDialog = false }
            )
        }
    }
}

/**
 * Lets the user pick how many icons a drawer row holds. The choices are named by density rather
 * than by number, because a phone and a tablet resolve the same choice to different counts; the
 * current counts are shown underneath so the effect is never a guess.
 */
@Composable
private fun AppDrawerGridSizeDialog(
    selected: AppDrawerGridSize,
    isTablet: Boolean,
    onSelect: (AppDrawerGridSize) -> Unit,
    onDismiss: () -> Unit
) {
    XenonDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true),
        title = stringResource(R.string.grid_columns),
        mainContextFont = mainFontFamily,
        subContextFont = subFontFamily,
        actionButton1Text = stringResource(R.string.cancel),
        onActionButton1Click = onDismiss,
        contentManagesScrolling = true
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.grid_columns_portrait_only),
                style = typography.labelMedium.copy(fontFamily = subFontFamily),
                color = colorScheme.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = MediumPadding)
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MediumSpacer)
            ) {
                AppDrawerGridSize.entries.forEach { size ->
                    val isSelected = size == selected
                    val columns = size.portraitColumns(isTablet)
                    val countLabel = pluralStringResource(R.plurals.grid_columns_count, columns, columns)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(LargestCornerRadius))
                            .background(
                                if (isSelected) colorScheme.primaryContainer
                                else colorScheme.surfaceBright
                            )
                            .clickable { onSelect(size) }
                            .padding(MediumPadding)
                    ) {
                        RadioButton(selected = isSelected, onClick = { onSelect(size) })
                        Spacer(Modifier.width(MediumSpacer))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(size.labelRes),
                                style = typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontFamily = mainFontFamily,
                                color = if (isSelected) colorScheme.onPrimaryContainer
                                else colorScheme.onSurface
                            )
                            Text(
                                text = countLabel,
                                style = typography.labelMedium,
                                fontFamily = subFontFamily,
                                color = if (isSelected) colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                else colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * The web results — "search the web" first, "open website" below it — as one stacked group:
 * big outer corners at the top of the first and the bottom of the last row, small corners
 * where the rows meet, and only a small gap between them.
 */
@Composable
private fun WebResultsGroup(
    results: List<SearchResult.Web>,
    onClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SmallSpacer)
    ) {
        results.forEachIndexed { index, result ->
            val top = if (index == 0) LargestCornerRadius else MediumSmallerCornerRadius
            val bottom = if (index == results.lastIndex) LargestCornerRadius else MediumSmallerCornerRadius
            SearchResultItem(
                result = result,
                onClick = onClick,
                shape = RoundedCornerShape(
                    topStart = top,
                    topEnd = top,
                    bottomStart = bottom,
                    bottomEnd = bottom
                )
            )
        }
    }
}

@Composable
private fun SearchHistoryBlock(
    history: List<SearchHistoryEntry>,
    context: Context,
    onSearchWeb: (String) -> Unit,
    onAppClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val openFileLabel = stringResource(R.string.open_file)
    Column {
        Text(
            stringResource(R.string.search_history),
            style = typography.labelMedium.copy(
                fontFamily = mainFontFamily
            ),
            color = colorScheme.onSurface.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = LargestSpacer, bottom = MediumSpacer)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(ExtraLargeCornerRadius))
                .background(colorScheme.surfaceContainer.copy(alpha = 0.8f))
        ) {
            history.forEachIndexed { index, entry ->
                SearchHistoryItem(entry) { historyEntry ->
                    when (historyEntry.type) {
                        SearchHistoryType.WEB -> {
                            onSearchWeb(historyEntry.value)
                        }
                        SearchHistoryType.CONTACT -> {
                            val intent = Intent(Intent.ACTION_DIAL, "tel:${historyEntry.subLabel}".toUri())
                            context.startActivity(intent)
                            onDismiss()
                        }
                        SearchHistoryType.FILE -> {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(historyEntry.value.toUri(), historyEntry.iconUri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, openFileLabel))
                            onDismiss()
                        }
                        SearchHistoryType.APP -> {
                            onAppClick(historyEntry.value)
                            onDismiss()
                        }
                    }
                }
                if (index < history.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = LargestPadding),
                        color = colorScheme.onSurface.copy(alpha = 0.05f)
                    )
                }
            }
        }
    }
}

/** Size of the icon in [MenuAppDisc]. */
private val MenuBadgeSize = HugeSpacing

/** How far the glass disc extends past the icon on each side. */
private val MenuBadgeRing = 4.dp
private val MenuAppDiscSize = MenuBadgeSize + MenuBadgeRing * 2

/** Gap between the disc and the menu card. */
private val MenuBadgeGap = MediumSpacer

/**
 * The long-pressed app's icon on a circular glass disc, floated over its context menu so it's
 * obvious which app the menu belongs to. Always a circle, whatever the drawer icon shape is.
 * The disc is [MenuBadgeRing] wider than the icon on every side and wears the same material as
 * the menu card: [HazeMaterials.ultraThin] over surfaceContainer at 0.4 alpha while a
 * [hazeState] is given, opaque surfaceContainer otherwise, same shadow as the card.
 * Placement and animation are [MenuAppBadge]'s job.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun MenuAppDisc(app: AppInfo, hazeState: HazeState?) {
    val icon = remember(app) { app.icon?.toBitmap()?.asImageBitmap() }

    Box(
        modifier = Modifier
            .size(MenuBadgeSize + MenuBadgeRing * 2)
            .shadow(SmallElevation, CircleShape)
            .clip(CircleShape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeEffect(state = hazeState, style = HazeMaterials.ultraThin())
                } else Modifier
            )
            .background(colorScheme.surfaceContainer.copy(alpha = if (hazeState != null) 0.4f else 1f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(MenuBadgeSize)
                .clip(CircleShape)
                .background(colorScheme.surfaceContainerHigh)
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

private fun discTopLeft(card: Rect, safeArea: Rect, size: Float, gap: Float): Offset {
    val above = card.top - gap - size
    val below = card.bottom + gap
    val top = when {
        above >= safeArea.top -> above
        below + size <= safeArea.bottom -> below
        // No clean spot either side (tiny window): at least stay inside the safe area
        else -> above.coerceAtMost(safeArea.bottom - size).coerceAtLeast(safeArea.top)
    }
    val left = (card.center.x - size / 2f)
        .coerceAtMost(safeArea.right - size)
        .coerceAtLeast(safeArea.left)
    return Offset(left, top)
}

@Composable
private fun MenuAppBadge(app: AppInfo?, card: Rect?, safeArea: Rect, hazeState: HazeState?) {
    var settledCard by remember { mutableStateOf<Rect?>(null) }
    LaunchedEffect(card) {
        if (card == null) {
            settledCard = null
        } else {
            withFrameNanos { }
            settledCard = card
        }
    }

    val density = LocalDensity.current
    val settled = settledCard
    val current = if (app != null && settled != null) {
        app to with(density) {
            discTopLeft(settled, safeArea, MenuAppDiscSize.toPx(), MenuBadgeGap.toPx())
        }
    } else null
    val lastShown = remember { mutableStateOf(current) }
    SideEffect { if (current != null) lastShown.value = current }
    val (shownApp, position) = current ?: lastShown.value ?: return

    AnimatedVisibility(
        visible = current != null,
        enter = fadeIn(tween(30, easing = LinearOutSlowInEasing)) +
                scaleIn(tween(120, easing = LinearOutSlowInEasing), initialScale = 0.8f),
        exit = fadeOut(tween(75, easing = FastOutLinearInEasing)) +
                scaleOut(tween(75, easing = FastOutLinearInEasing), targetScale = 0.8f),
        modifier = Modifier.offset {
            IntOffset(position.x.roundToInt(), position.y.roundToInt())
        }
    ) {
        MenuAppDisc(app = shownApp, hazeState = hazeState)
    }
}