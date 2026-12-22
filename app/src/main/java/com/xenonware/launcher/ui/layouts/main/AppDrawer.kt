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
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInFull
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
import com.xenonware.launcher.data.DismissDuration
import com.xenonware.launcher.model.AppInfo
import com.xenonware.launcher.model.AppMenuItem
import com.xenonware.launcher.model.SearchHistoryEntry
import com.xenonware.launcher.model.SearchHistoryType
import com.xenonware.launcher.model.SearchResult
import com.xenonware.launcher.ui.res.AllAppsDivider
import com.xenonware.launcher.ui.res.SurfaceBorderHairline
import com.xenonware.launcher.ui.res.notification.NotificationBadge
import com.xenonware.launcher.ui.res.search.SearchHistoryItem
import com.xenonware.launcher.ui.res.search.SearchResultItem
import com.xenonware.launcher.util.AppDrawerGridSize
import com.xenonware.launcher.util.LocalDragDropState
import com.xenonware.launcher.util.mainFontFamily
import com.xenonware.launcher.util.matches
import com.xenonware.launcher.util.subFontFamily
import com.xenonware.launcher.viewmodel.LauncherViewModel
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.hazeSource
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

private val AppListItemFocusRingWidth = 2.dp

/**
 * The app whose long-press menu is open, where the press landed, and where it came from.
 *
 * [isSuggestion] is recorded at the press site rather than recovered later from the press
 * coordinates. The suggestion row sits above the grid in the same scrolling list, so comparing
 * the press point against the row's bounds also matched apps in the grid that happened to be
 * drawn underneath it, and it silently stopped matching whenever the row scrolled.
 */
private data class AppMenuRequest(
    val app: AppInfo,
    val offset: Offset,
    val isSuggestion: Boolean = false,
)

@Composable
fun AppDrawer(
    viewModel: LauncherViewModel,
    apps: List<AppInfo>,
    recentlyOpened: List<AppInfo>,
    suggestedApps: List<AppInfo> = emptyList(),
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
    iconSizeScale: Float = 1f,
    onProgress: (Float) -> Unit = {},
    blurEnabled: Boolean = true,
    onSearchActiveChange: (Boolean) -> Unit = {},
    closeSearchTrigger: Int = 0,
    resetSearchOnCompose: Int = 0,
    showLabels: Boolean = true,
    hideDockScrolling: Boolean = false,
    onDockVisibilityChange: (Boolean) -> Unit = {},
    moveWebSearch: Boolean = false,
    hideDockInAppDrawer: Boolean = false,
    onOpenGridSizeDialog: () -> Unit = {},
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

    var focusedAppIndex by remember { mutableIntStateOf(-1) }

    val itemFocusRequesters = remember { mutableStateMapOf<String, FocusRequester>() }

    fun appKey(app: AppInfo): String =
        if (app.className.isNotEmpty()) "${app.packageName}/${app.className}" else app.packageName

    fun requesterFor(app: AppInfo): FocusRequester =
        itemFocusRequesters.getOrPut(appKey(app)) { FocusRequester() }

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
    val bubbleShortcutEnabled by viewModel.bubbleShortcutEnabled.collectAsState()
    val freeformShortcutEnabled by viewModel.freeformShortcutEnabled.collectAsState()
    val bubbleSupported by viewModel.bubbleSupported.collectAsState()
    val hasPrivilegedShell by viewModel.hasPrivilegedShell.collectAsState()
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
    var searchResultMenuApp by remember { mutableStateOf<AppInfo?>(null) }
    var appMenuInfo by remember { mutableStateOf<AppMenuRequest?>(null) }
    var drawerOrigin by remember { mutableStateOf(Offset.Zero) }
    var drawerInWindow by remember { mutableStateOf(Offset.Zero) }
    var menuCard by remember { mutableStateOf<Pair<AppInfo, Rect>?>(null) }
    val menuApp = appMenuInfo?.app ?: searchResultMenuApp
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
    val appSuggestionsEnabled by viewModel.appSuggestionsEnabled.collectAsState()
    val recentApps = remember(suggestedApps, recentlyOpened, recentCount, appSuggestionsEnabled) {
        if (!appSuggestionsEnabled) {
            emptyList()
        } else {
            suggestedApps.ifEmpty { recentlyOpened }
                .distinctBy { it.packageName }
                .take(recentCount)
        }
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

    LaunchedEffect(pendingSearchFocus, isSearchActiveInternal) {
        if (pendingSearchFocus) {
            withFrameNanos { }
            withFrameNanos { }
            focusRequester.requestFocus()
            keyboardController?.show()
            pendingSearchFocus = false
        }
    }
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

    val filteredApps = remember(apps, allApps, searchQuery, showHiddenAppsInSearch) {
        if (searchQuery.isBlank()) apps
        else {
            val source = if (showHiddenAppsInSearch) allApps else apps
            source.filter { it.matches(searchQuery) }
        }
    }

    val currentFilteredApps by rememberUpdatedState(filteredApps)
    val currentFilteredResults by rememberUpdatedState(filteredResults)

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
                val url = if (result.isUrl) withDefaultScheme(result.query)
                else "https://www.google.com/search?q=${Uri.encode(result.query)}"
                context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                onDismiss()
            }
        }
    }

    fun submitSearch(): Boolean {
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

    val scope = rememberCoroutineScope()

    fun navItems(): List<AppInfo> = filteredApps

    fun isNavIndexFocused(navIndex: Int): Boolean = focusedAppIndex == navIndex

    fun gridIndexOf(navIndex: Int): Int {
        val headerOffset = if (isGridLayout && selectedSearchType == SearchType.Apps) 1 else 0
        return (navIndex + headerOffset).coerceAtLeast(0)
    }

    fun ensureScrolledIntoView(targetIndex: Int) {
        val info = activeGridState.layoutInfo

        if (info.visibleItemsInfo.isEmpty()) return

        val searchBarOverlayPx = barHeightPx + with(density) { LargestPadding.toPx() }.toInt()
        val topEdge = info.viewportStartOffset + searchBarOverlayPx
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

    fun moveFocusTo(index: Int) {
        val items = navItems()
        if (items.isEmpty()) return
        val clamped = index.coerceIn(0, items.lastIndex)
        focusedAppIndex = clamped
        runCatching { requesterFor(items[clamped]).requestFocus() }
        ensureScrolledIntoView(gridIndexOf(clamped))
    }

    fun handleDrawerNavKey(event: KeyEvent): Boolean {
        val action = keyEventToNavAction(event) ?: return false
        return when (action) {
            DrawerNavAction.Select -> {
                if (isSearchFocused && !event.isConfirmKey()) return false

                if (event.isConfirmKey() && submitSearch()) return true

                val app = navItems().getOrNull(focusedAppIndex) ?: return false
                onAppClick(appKey(app))
                onDismiss()
                true
            }

            DrawerNavAction.ContextMenu -> {
                val app = navItems().getOrNull(focusedAppIndex) ?: return false
                appMenuInfo = AppMenuRequest(
                    app = app,
                    offset = menuCard?.takeIf { it.first == app }?.second?.topLeft ?: Offset.Zero,
                )
                true
            }

            DrawerNavAction.Back -> {
                closeSearchOrDismiss()
                true
            }

            DrawerNavAction.Up -> {
                val isRepeat = event.nativeKeyEvent.repeatCount > 0
                when {
                    isSearchFocused -> {
                        if (!isRepeat) onDismiss()
                    }

                    focusedAppIndex < navColumns -> {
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

    DisposableEffect(keyDispatcher) {
        keyDispatcher.handler = { event -> handleDrawerNavKey(event) }
        onDispose { keyDispatcher.handler = null }
    }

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

    val splitScreenLabel = stringResource(R.string.split_screen)
    val bubbleLabel = stringResource(R.string.bubble)
    val freeformLabel = stringResource(R.string.freeform)
    val uninstallLabel = stringResource(R.string.uninstall)
    val appInfoLabel = stringResource(R.string.app_info)
    val editLabel = stringResource(R.string.edit)
    val unhideLabel = stringResource(R.string.unhide)
    val hideLabel = stringResource(R.string.hide)
    val dismissSuggestionLabel = stringResource(R.string.dismiss_suggestion)

    val appMenuOrder by viewModel.appMenuOrder.collectAsState()

    @Composable
    fun buildAppMenuItems(
        app: AppInfo,
        isSearch: Boolean,
        isSuggestion: Boolean = false,
        closeMenu: () -> Unit,
    ): List<MenuItem> {
        val errorColor = colorScheme.error
        val errorContainerColor = errorColor.copy(alpha = if (isSearch) 0.15f else 0.25f)
        
        // The shortcut capabilities and the hidden-app set are read inside this block, so they
        // must be keys too. Leaving them out froze the menu on the first build: toggling the
        // freeform shortcut in settings never produced the menu entry, because the cached list
        // was reused for the same app and `appMenuOrder` had not changed.
        return remember(
            app,
            isSearch,
            isSuggestion,
            appMenuOrder,
            hiddenApps,
            bubbleShortcutEnabled,
            freeformShortcutEnabled,
            bubbleSupported,
            hasPrivilegedShell,
        ) {
            val list = mutableListOf<MenuItem>()
            appMenuOrder.forEach { itemId ->
                when (AppMenuItem.fromId(itemId)) {
                    AppMenuItem.DISMISS_SUGGESTION -> {
                        if (isSuggestion) {
                            list.add(
                                MenuItem(
                                    text = dismissSuggestionLabel,
                                    onClick = {
                                        viewModel.dismissSuggestion(
                                            app.packageName,
                                            DismissDuration.CURRENT_HOUR,
                                        )
                                        closeMenu()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.VisibilityOff, null)
                                    }
                                )
                            )
                        }
                    }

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
                                    // Only dismiss the context menu. The drawer stays open behind the
                                    // dialog so the edit sheet appears over the app grid it belongs
                                    // to, which is also what keeps the haze backdrop visible.
                                    closeMenu()
                                    onEditApp(app)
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

                    AppMenuItem.FREEFORM -> {
                        if (freeformShortcutEnabled && hasPrivilegedShell) {
                            list.add(
                                MenuItem(
                                    text = freeformLabel,
                                    onClick = {
                                        closeMenu()
                                        viewModel.launchAppInFreeform(appKey(app)) { onDismiss() }
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.OpenInFull, null) }
                                )
                            )
                        }
                    }

                    AppMenuItem.BUBBLE -> {
                        // Also gated on real device support: the WMShell bubbles command does not
                        // exist on Android 12, where offering the action would just fail.
                        if (bubbleShortcutEnabled && hasPrivilegedShell && bubbleSupported) {
                            list.add(
                                MenuItem(
                                    text = bubbleLabel,
                                    onClick = {
                                        closeMenu()
                                        viewModel.launchAppInBubble(app.packageName) { onDismiss() }
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.ChatBubbleOutline, null) }
                                )
                            )
                        }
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
            scope.launch {
                isSearchActiveInternal = false
                searchQuery = ""
                selectedSearchType = SearchType.Apps
                focusManager.clearFocus()
                keyboardController?.hide()
                searchBackProgress.animateTo(1f, tween(300))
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

    // A drag dismissal leaves offsetY at the full sheet height. AnimatedVisibility keeps this
    // content composed for the length of its exit animation, so re-opening the drawer inside
    // that window reused the dragged-down offset: the scrim and its blur faded back in while
    // the sheet itself stayed off screen. Reset both on every open so a re-open always starts
    // from the resting position.
    LaunchedEffect(isVisible) {
        if (isVisible) {
            offsetY = 0f
            backProgress.snapTo(0f)
        }
    }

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
                            horizontalArrangement = Arrangement.spacedBy(MediumSpacer)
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
                                                    modifier = Modifier
                                                        .fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(
                                                        LargestSpacer
                                                    )
                                                ) {
                                                    recentApps.forEach { app ->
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
                                                                    onLongPress = {
                                                                        appMenuInfo = AppMenuRequest(
                                                                            app = app,
                                                                            offset = it,
                                                                            isSuggestion = true,
                                                                        )
                                                                    },
                                                                    onLongPressCancelled = { appMenuInfo = null },
                                                                    iconShape = iconShape,
                                                                    showShadow = showShadow,
                                                                    showLabels = showLabels,
                                                                    isFocused = false,
                                                                    iconSizeScale = iconSizeScale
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

                            itemsIndexed(filteredApps, key = { _, app -> "${app.packageName}/${app.className}" }) { index, app ->
                                AppDrawerGridLayout(
                                    app = app,
                                    notificationCount = groupedNotifications[app.packageName]?.size ?: 0,
                                    badgeType = badgeType,
                                    onAppClick = { _ -> onAppClick(if (app.className.isNotEmpty()) "${app.packageName}/${app.className}" else app.packageName) },
                                    onDismiss = onDismiss,
                                    onPinApp = onPinApp,
                                    dragDropState = dragDropState,
                                    onLongPress = { appMenuInfo = AppMenuRequest(app, it) },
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
                                    onKeyEvent = { event -> handleDrawerNavKey(event) },
                                    iconSizeScale = iconSizeScale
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
                                                                        onLongPress = {
                                                                            appMenuInfo = AppMenuRequest(
                                                                                app = app,
                                                                                offset = it,
                                                                                isSuggestion = true,
                                                                            )
                                                                        },
                                                                        onLongPressCancelled = { appMenuInfo = null },
                                                                        iconShape = iconShape,
                                                                        showShadow = showShadow,
                                                                        showLabels = showLabels,
                                                                        iconSizeScale = iconSizeScale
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

                                itemsIndexed(filteredApps, key = { _, app -> "${app.packageName}/${app.className}" }) { index, app ->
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
                                                        appMenuInfo = AppMenuRequest(
                                                            app = app,
                                                            offset = itemPosState.value + offset,
                                                        )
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
                            hazeMaterial = { HazeMaterials.regular() },
                            border = SurfaceBorderHairline,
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
                                if (newValue.contains('\n')) {
                                    searchQuery = newValue.replace("\n", "").trim()
                                    submitSearch()
                                } else {
                                    searchQuery = newValue
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                            placeholder = stringResource(R.string.search),
                            hazeState = hazeState,
                            hazeMaterial = { HazeMaterials.regular() },
                            border = SurfaceBorderHairline,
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
                                    onClick = onOpenGridSizeDialog,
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
                            menuSubContextFont = subFontFamily,
                            menuHazeMaterial = { HazeMaterials.regular() },
                            menuBorder = SurfaceBorderHairline
                        )
                    }
                }
            }
        }

        appMenuInfo?.let { request ->
            XenonDropDown(
                expanded = true,
                onDismissRequest = { appMenuInfo = null },
                items = buildAppMenuItems(
                    request.app,
                    isSearch = false,
                    isSuggestion = request.isSuggestion,
                ) { appMenuInfo = null },
                hazeState = if (blurEnabled) hazeState else null,
                hazeMaterial = { HazeMaterials.regular() },
                border = SurfaceBorderHairline,
                offsetX = with(density) { request.offset.x.toDp() },
                offsetY = with(density) { request.offset.y.toDp() },
                anchorPos = Offset.Zero,
                alignment = Alignment.Center,
                mainContextFont = mainFontFamily,
            )
        }

        MenuAppBadge(
            app = menuApp,
            card = menuCard?.takeIf { it.first == menuApp }?.second,
            safeArea = discSafeArea,
            hazeState = if (blurEnabled) hazeState else null
        )
    }
}

@Composable
internal fun AppDrawerGridSizeDialog(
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

private val MenuBadgeSize = HugeSpacing

private val MenuBadgeRing = 4.dp
private val MenuAppDiscSize = MenuBadgeSize + MenuBadgeRing * 2

private val MenuBadgeGap = MediumSpacer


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
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = HazeMaterials.ultraThin()
                    )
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