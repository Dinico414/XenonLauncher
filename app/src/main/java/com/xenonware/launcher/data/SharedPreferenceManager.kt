package com.xenonware.launcher.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.xenonware.launcher.model.AppOverride
import com.xenonware.launcher.pages.PagePreferences
import com.xenonware.launcher.util.AppDrawerGridSize
import com.xenonware.launcher.util.ClockFont
import com.xenonware.launcher.util.DEFAULT_APP_ICON_SIZE_SCALE
import com.xenonware.launcher.util.DEFAULT_DOCK_MAX_WIDTH
import com.xenonware.launcher.util.DEFAULT_DOCK_SIZE_SCALE
import com.xenonware.launcher.util.DEFAULT_GLASS_OPACITY
import com.xenonware.launcher.util.quantizeAppIconSizeScale
import com.xenonware.launcher.util.quantizeClockSizeScale
import com.xenonware.launcher.util.quantizeDockMaxWidth
import com.xenonware.launcher.util.quantizeDockSizeScale
import com.xenonware.launcher.util.quantizeGlassOpacity
import org.json.JSONObject

class SharedPreferenceManager(context: Context) : PagePreferences {
    private val prefs: SharedPreferences = context.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)

    var theme: Int
        get() = prefs.getInt("theme", 2)
        set(value) = prefs.edit { putInt("theme", value) }

    var isFirstLaunch: Boolean
        get() = prefs.getBoolean("is_first_launch", true)
        set(value) = prefs.edit { putBoolean("is_first_launch", value) }

    var blurEnabled: Boolean
        get() = prefs.getBoolean("blur_enabled", true)
        set(value) = prefs.edit { putBoolean("blur_enabled", value) }

    var glassOpacity: Float
        get() = quantizeGlassOpacity(prefs.getFloat("glass_opacity", DEFAULT_GLASS_OPACITY))
        set(value) = prefs.edit { putFloat("glass_opacity", quantizeGlassOpacity(value)) }

    var pinnedApps: List<String>
        get() = prefs.getString("pinned_apps", "")?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
        set(value) = prefs.edit { putString("pinned_apps", value.joinToString(",")) }

    var dockDefaultsSeeded: Boolean
        get() = prefs.getBoolean("dock_defaults_seeded", false)
        set(value) = prefs.edit { putBoolean("dock_defaults_seeded", value) }

    var isGridLayout: Boolean
        get() = prefs.getBoolean("is_grid_layout", true)
        set(value) = prefs.edit { putBoolean("is_grid_layout", value) }
    var appIconSizeScale: Float
        get() = quantizeAppIconSizeScale(prefs.getFloat("app_icon_size_scale", DEFAULT_APP_ICON_SIZE_SCALE))
        set(value) = prefs.edit { putFloat("app_icon_size_scale", quantizeAppIconSizeScale(value)) }

    var appDrawerGridSize: Int
        get() = prefs.getInt("app_drawer_grid_size", AppDrawerGridSize.DEFAULT.id)
        set(value) = prefs.edit { putInt("app_drawer_grid_size", value) }

    var openKeyboard: Boolean
        get() = prefs.getBoolean("open_keyboard", false)
        set(value) = prefs.edit { putBoolean("open_keyboard", value) }

    var openKeyboardPortraitOnly: Boolean
        get() = prefs.getBoolean("open_keyboard_portrait_only", false)
        set(value) = prefs.edit { putBoolean("open_keyboard_portrait_only", value) }

    var appUsage: String
        get() = prefs.getString("app_usage", "") ?: ""
        set(value) = prefs.edit { putString("app_usage", value) }

    /** Aggregated, serialized [com.xenonware.launcher.data.AppUsageSnapshot] backing app suggestions. */
    var appUsageSnapshot: String
        get() = prefs.getString("app_usage_snapshot", "") ?: ""
        set(value) = prefs.edit { putString("app_usage_snapshot", value) }

    var appSuggestionsEnabled: Boolean
        get() = prefs.getBoolean("app_suggestions_enabled", true)
        set(value) = prefs.edit { putBoolean("app_suggestions_enabled", value) }

    /** Serialized list of [com.xenonware.launcher.data.DismissedPrediction] entries. */
    var dismissedPredictions: String
        get() = prefs.getString("dismissed_predictions", "") ?: ""
        set(value) = prefs.edit { putString("dismissed_predictions", value) }

    var widgetColumnsPortrait: Int
        get() = prefs.getInt("widget_columns_portrait", 4)
        set(value) = prefs.edit { putInt("widget_columns_portrait", value) }

    var widgetColumnsLandscape: Int
        get() = prefs.getInt("widget_columns_landscape", 6)
        set(value) = prefs.edit { putInt("widget_columns_landscape", value) }

    var widgetLayoutPortrait: String
        get() = prefs.getString("widget_layout_portrait", "") ?: ""
        set(value) = prefs.edit { putString("widget_layout_portrait", value) }

    var widgetLayoutLandscape: String
        get() = prefs.getString("widget_layout_landscape", "") ?: ""
        set(value) = prefs.edit { putString("widget_layout_landscape", value) }
    
    var widgetPage: Int
        get() = prefs.getInt("widget_page", 0)
        set(value) = prefs.edit { putInt("widget_page", value) }


    override var pageOrder: List<String>
        get() = prefs.getString("page_order", "")?.split("|")?.filter { it.isNotEmpty() }
            ?: emptyList()
        set(value) = prefs.edit { putString("page_order", value.joinToString("|")) }

    override var disabledPageIds: Set<String>
        get() = prefs.getString("page_disabled", "")?.split("|")?.filter { it.isNotEmpty() }
            ?.toSet() ?: emptySet()
        set(value) = prefs.edit { putString("page_disabled", value.joinToString("|")) }

    override var homePageId: String?
        get() = prefs.getString("page_home", null)?.takeIf { it.isNotEmpty() }
        set(value) = prefs.edit { putString("page_home", value.orEmpty()) }
    var advancedSearchEnabled: Boolean
        get() = prefs.getBoolean("advanced_search_enabled", true)
        set(value) = prefs.edit { putBoolean("advanced_search_enabled", value) }

    var notificationBadgeType: Int
        get() = prefs.getInt("notification_badge_type", 1)
        set(value) = prefs.edit { putInt("notification_badge_type", value) }

    var searchHistory: String
        get() = prefs.getString("search_history", "") ?: ""
        set(value) = prefs.edit { putString("search_history", value) }

    var dockSafeDrawIme: Boolean
        get() = prefs.getBoolean("dock_safedraw_ime", false)
        set(value) = prefs.edit { putBoolean("dock_safedraw_ime", value) }

    var dockSafeDrawImePortraitOnly: Boolean
        get() = prefs.getBoolean("dock_safedraw_ime_portrait_only", false)
        set(value) = prefs.edit { putBoolean("dock_safedraw_ime_portrait_only", value) }

    var dockSafeDrawImeHardwareKeyboardOnly: Boolean
        get() = prefs.getBoolean("dock_safedraw_ime_hardware_keyboard_only", false)
        set(value) = prefs.edit { putBoolean("dock_safedraw_ime_hardware_keyboard_only", value) }

    var timeShortcut: String
        get() = prefs.getString("time_shortcut", "") ?: ""
        set(value) = prefs.edit { putString("time_shortcut", value) }

    var dateShortcut: String
        get() = prefs.getString("date_shortcut", "") ?: ""
        set(value) = prefs.edit { putString("date_shortcut", value) }

    var weatherShortcut: String
        get() = prefs.getString("weather_shortcut", "") ?: ""
        set(value) = prefs.edit { putString("weather_shortcut", value) }

    var hiddenApps: List<String>
        get() = prefs.getString("hidden_apps", "")?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
        set(value) = prefs.edit { putString("hidden_apps", value.joinToString(",")) }

    var suggestionExcludedPackages: List<String>
        get() = prefs.getString("suggestion_excluded_packages", "")
            ?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
        set(value) = prefs.edit { putString("suggestion_excluded_packages", value.joinToString(",")) }

    var visibleCalendars: List<String>
        get() = prefs.getString("visible_calendars", "")?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
        set(value) = prefs.edit { putString("visible_calendars", value.joinToString(",")) }

    var visibleNotificationApps: List<String>
        get() = prefs.getString("visible_notification_apps", "")?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
        set(value) = prefs.edit { putString("visible_notification_apps", value.joinToString(",")) }

    var showHiddenAppsInSearch: Boolean
        get() = prefs.getBoolean("show_hidden_apps_in_search", false)
        set(value) = prefs.edit { putBoolean("show_hidden_apps_in_search", value) }

    var drawerIconShape: String
        get() = prefs.getString("drawer_icon_shape", "Circle") ?: "Circle"
        set(value) = prefs.edit { putString("drawer_icon_shape", value) }

    var drawerIconShadow: Boolean
        get() = prefs.getBoolean("drawer_icon_shadow", false)
        set(value) = prefs.edit { putBoolean("drawer_icon_shadow", value) }

    var globalIconPack: String?
        get() = prefs.getString("global_icon_pack", null)
        set(value) = prefs.edit { putString("global_icon_pack", value) }

    var blackedOutModeEnabled: Boolean
        get() = prefs.getBoolean("blacked_out_mode_enabled", false)
        set(value) = prefs.edit { putBoolean("blacked_out_mode_enabled", value) }

    var developerModeEnabled: Boolean
        get() = prefs.getBoolean("developer_mode_enabled", false)
        set(value) = prefs.edit { putBoolean("developer_mode_enabled", value) }

    var experimentalOptionsEnabled: Boolean
        get() = prefs.getBoolean("experimental_options_enabled", false)
        set(value) = prefs.edit { putBoolean("experimental_options_enabled", value) }

    var experimentalWidgetAdjustmentsEnabled: Boolean
        get() = prefs.getBoolean("experimental_widget_adjustments_enabled", false)
        set(value) = prefs.edit { putBoolean("experimental_widget_adjustments_enabled", value) }

    var fabSingleTapAction: String
        get() = prefs.getString("fab_single_tap_action", "OPEN_APP_DRAWER") ?: "OPEN_APP_DRAWER"
        set(value) = prefs.edit { putString("fab_single_tap_action", value) }

    var fabDoubleTapAction: String
        get() = prefs.getString("fab_double_tap_action", "LOCK_DEVICE") ?: "LOCK_DEVICE"
        set(value) = prefs.edit { putString("fab_double_tap_action", value) }

    var fabLongPressAction: String
        get() = prefs.getString("fab_long_press_action", "NONE") ?: "NONE"
        set(value) = prefs.edit { putString("fab_long_press_action", value) }

    var fabSingleTapValue: String
        get() = prefs.getString("fab_single_tap_value", "") ?: ""
        set(value) = prefs.edit { putString("fab_single_tap_value", value) }

    var fabDoubleTapValue: String
        get() = prefs.getString("fab_double_tap_value", "") ?: ""
        set(value) = prefs.edit { putString("fab_double_tap_value", value) }

    var fabLongPressValue: String
        get() = prefs.getString("fab_long_press_value", "") ?: ""
        set(value) = prefs.edit { putString("fab_long_press_value", value) }

    var fabSwipeUpAction: String
        get() = prefs.getString("fab_swipe_up_action", "NONE") ?: "NONE"
        set(value) = prefs.edit { putString("fab_swipe_up_action", value) }

    var fabSwipeUpValue: String
        get() = prefs.getString("fab_swipe_up_value", "") ?: ""
        set(value) = prefs.edit { putString("fab_swipe_up_value", value) }

    var appMenuOrder: List<String>
        get() {
            val default = com.xenonware.launcher.model.AppMenuItem.entries.map { it.id }
            val saved = prefs.getString("app_menu_order", null)
                ?.split(",")
                ?.filter { it.isNotEmpty() }
                ?: return default
            return saved + default.filter { it !in saved }
        }
        set(value) = prefs.edit { putString("app_menu_order", value.joinToString(",")) }

    var appLabelsEnabled: Boolean
        get() = prefs.getBoolean("app_labels_enabled", true)
        set(value) = prefs.edit { putBoolean("app_labels_enabled", value) }

    var showClockAtAGlance: Boolean
        get() = prefs.getBoolean("show_clock_at_a_glance", false)
        set(value) = prefs.edit { putBoolean("show_clock_at_a_glance", value) }

    var clockSizeScale: Float
        get() = quantizeClockSizeScale(prefs.getFloat("clock_size_scale", 1f))
        set(value) = prefs.edit { putFloat("clock_size_scale", quantizeClockSizeScale(value)) }

    var clockFont: ClockFont
        get() = ClockFont.fromId(prefs.getInt("clock_font", ClockFont.MAIN.id))
        set(value) = prefs.edit { putInt("clock_font", value.id) }

    var hideAtAGlance: Boolean
        get() = prefs.getBoolean("hide_at_a_glance", false)
        set(value) = prefs.edit { putBoolean("hide_at_a_glance", value) }

    var pinEventList: Boolean
        get() = prefs.getBoolean("pin_event_list", false)
        set(value) = prefs.edit { putBoolean("pin_event_list", value) }

    var infiniteScroll: Boolean
        get() = prefs.getBoolean("infinite_scroll", false)
        set(value) = prefs.edit { putBoolean("infinite_scroll", value) }

    var dockSizeScale: Float
        get() = quantizeDockSizeScale(prefs.getFloat("dock_size_scale", DEFAULT_DOCK_SIZE_SCALE))
        set(value) = prefs.edit { putFloat("dock_size_scale", quantizeDockSizeScale(value)) }

    var dockMaxWidth: Int
        get() = quantizeDockMaxWidth(prefs.getInt("dock_max_width", DEFAULT_DOCK_MAX_WIDTH))
        set(value) = prefs.edit { putInt("dock_max_width", quantizeDockMaxWidth(value)) }

    var hideDockScrolling: Boolean
        get() = prefs.getBoolean("hide_dock_scrolling", false)
        set(value) = prefs.edit { putBoolean("hide_dock_scrolling", value) }

    var hideDockScrollingOnlySmall: Boolean
        get() = prefs.getBoolean("hide_dock_scrolling_only_small", false)
        set(value) = prefs.edit { putBoolean("hide_dock_scrolling_only_small", value) }

    var hideDockWidgets: Boolean
        get() = prefs.getBoolean("hide_dock_widgets", false)
        set(value) = prefs.edit { putBoolean("hide_dock_widgets", value) }

    var hideDockWidgetsLandscapeOnly: Boolean
        get() = prefs.getBoolean("hide_dock_widgets_landscape_only", false)
        set(value) = prefs.edit { putBoolean("hide_dock_widgets_landscape_only", value) }

    var hideDockMedia: Boolean
        get() = prefs.getBoolean("hide_dock_media", false)
        set(value) = prefs.edit { putBoolean("hide_dock_media", value) }

    var hideDockMediaLandscapeOnly: Boolean
        get() = prefs.getBoolean("hide_dock_media_landscape_only", false)
        set(value) = prefs.edit { putBoolean("hide_dock_media_landscape_only", value) }

    var hideDockInAppDrawer: Boolean
        get() = prefs.getBoolean("hide_dock_app_drawer", false)
        set(value) = prefs.edit { putBoolean("hide_dock_app_drawer", value) }

    var hideActionButton: Boolean
        get() = prefs.getBoolean("hide_action_button", false)
        set(value) = prefs.edit { putBoolean("hide_action_button", value) }

    var moveWebSearch: Boolean
        get() = prefs.getBoolean("move_web_search", false)
        set(value) = prefs.edit { putBoolean("move_web_search", value) }

    var showMuteNotifications: Boolean
        get() = prefs.getBoolean("show_mute_notifications", false)
        set(value) = prefs.edit { putBoolean("show_mute_notifications", value) }

    var showPermanentNotifications: Boolean
        get() = prefs.getBoolean("show_permanent_notifications", false)
        set(value) = prefs.edit { putBoolean("show_permanent_notifications", value) }

    var disableGrouping: Boolean
        get() = prefs.getBoolean("disable_grouping", false)
        set(value) = prefs.edit { putBoolean("disable_grouping", value) }

    var notificationDeleteSinglePress: Boolean
        get() = prefs.getBoolean("notification_delete_single_press", false)
        set(value) = prefs.edit { putBoolean("notification_delete_single_press", value) }

    var bubbleShortcutEnabled: Boolean
        get() = prefs.getBoolean("bubble_shortcut_enabled", false)
        set(value) = prefs.edit { putBoolean("bubble_shortcut_enabled", value) }

    var freeformShortcutEnabled: Boolean
        get() = prefs.getBoolean("freeform_shortcut_enabled", false)
        set(value) = prefs.edit { putBoolean("freeform_shortcut_enabled", value) }

    var notificationImageSizeFactor: Float
        get() {
            val value = prefs.all["notification_image_size_factor"]
            return when (value) {
                is Float -> value
                is Int -> value.toFloat()
                else -> 1f
            }.coerceIn(0.25f, 1f)
        }
        set(value) = prefs.edit { putFloat("notification_image_size_factor", value.coerceIn(0.25f, 1f)) }

    var notificationIndicatorType: Int
        get() = prefs.getInt("notification_indicator_type", 2)
        set(value) = prefs.edit { putInt("notification_indicator_type", value) }

    var notificationMessageType: Int
        get() = prefs.getInt("notification_message_type", 2)
        set(value) = prefs.edit { putInt("notification_message_type", value) }

    var tempUnit: Int
        get() = prefs.getInt("temp_unit", 0)
        set(value) = prefs.edit { putInt("temp_unit", value) }

    /**
     * Which [com.xenonware.launcher.weather.source.WeatherSource] feeds the weather block.
     * Empty means "whatever the registry's default is", so existing installs keep Open-Meteo.
     */
    var weatherSourceId: String
        get() = prefs.getString("weather_source_id", "") ?: ""
        set(value) = prefs.edit { putString("weather_source_id", value) }

    /** API key for sources that need one (currently unused by Open-Meteo). */
    var weatherApiKey: String
        get() = prefs.getString("weather_api_key", "") ?: ""
        set(value) = prefs.edit { putString("weather_api_key", value) }

    /**
     * Opt-in switch for the Overcast icon rebuild. When false (the default) the launcher draws
     * exactly the weather icons it always has.
     */
    var weatherOvercastIconsEnabled: Boolean
        get() = prefs.getBoolean("weather_overcast_icons_enabled", false)
        set(value) = prefs.edit { putBoolean("weather_overcast_icons_enabled", value) }

    /**
     * Which [com.xenonware.launcher.weather.icons.OvercastIconStyle] is active once the rebuild is
     * enabled. Empty means the style's own default.
     */
    var weatherOvercastIconStyle: String
        get() = prefs.getString("weather_overcast_icon_style", "") ?: ""
        set(value) = prefs.edit { putString("weather_overcast_icon_style", value) }

    /** Whether the icons are tinted in the accent colour (tintable styles only). */
    var weatherOvercastIconsTinted: Boolean
        get() = prefs.getBoolean("weather_overcast_icons_tinted", false)
        set(value) = prefs.edit { putBoolean("weather_overcast_icons_tinted", value) }

    var fontType: Int
        get() = prefs.getInt("font_type", 0)
        set(value) = prefs.edit { putInt("font_type", value) }

    var mainFontType: Int
        get() = prefs.getInt("main_font_type", 3)
        set(value) = prefs.edit { putInt("main_font_type", value) }

    var robotoFlexSettings: String
        get() = prefs.getString("roboto_flex_settings", "{}") ?: "{}"
        set(value) = prefs.edit { putString("roboto_flex_settings", value) }

    var googleSansFlexSettings: String
        get() = prefs.getString("google_sans_flex_settings", "{}") ?: "{}"
        set(value) = prefs.edit { putString("google_sans_flex_settings", value) }

    var isUserLoggedIn: Boolean
        get() = prefs.getBoolean("is_user_logged_in", false)
        set(value) = prefs.edit { putBoolean("is_user_logged_in", value) }

    var coverThemeEnabled: Boolean
        get() = prefs.getBoolean("cover_theme_enabled", false)
        set(value) = prefs.edit { putBoolean("cover_theme_enabled", value) }

    var coverDisplaySize: androidx.compose.ui.unit.IntSize
        get() {
            val dim1 = prefs.getInt("cover_display_dimension_1", 0)
            val dim2 = prefs.getInt("cover_display_dimension_2", 0)
            return androidx.compose.ui.unit.IntSize(dim1, dim2)
        }
        set(value) {
            prefs.edit {
                putInt("cover_display_dimension_1", kotlin.math.min(value.width, value.height))
                putInt("cover_display_dimension_2", kotlin.math.max(value.width, value.height))
            }
        }

    fun isCoverThemeApplied(currentDisplaySize: androidx.compose.ui.unit.IntSize): Boolean {
        if (!coverThemeEnabled) return false
        val storedDimension1 = prefs.getInt("cover_display_dimension_1", 0)
        val storedDimension2 = prefs.getInt("cover_display_dimension_2", 0)
        if (storedDimension1 == 0 || storedDimension2 == 0) return false
        val currentMatchesStoredOrder =
            (currentDisplaySize.width == storedDimension1 && currentDisplaySize.height == storedDimension2)
        val currentMatchesSwappedOrder =
            (currentDisplaySize.width == storedDimension2 && currentDisplaySize.height == storedDimension1)

        return currentMatchesStoredOrder || currentMatchesSwappedOrder
    }

    fun foregroundBrightnessMode(
        target: com.xenonware.launcher.util.BrightnessTarget,
        orientation: com.xenonware.launcher.util.BrightnessOrientation,
    ): com.xenonware.launcher.util.BrightnessMode =
        com.xenonware.launcher.util.BrightnessMode.fromName(
            prefs.getString("foreground_mode_${target.name}_${orientation.name}", null)
        )

    fun setForegroundBrightnessMode(
        target: com.xenonware.launcher.util.BrightnessTarget,
        orientation: com.xenonware.launcher.util.BrightnessOrientation,
        mode: com.xenonware.launcher.util.BrightnessMode,
    ) {
        prefs.edit { putString("foreground_mode_${target.name}_${orientation.name}", mode.name) }
    }

    fun getAppOverrides(): Map<String, AppOverride> {
        val jsonStr = prefs.getString("app_overrides", "{}") ?: "{}"
        val json = JSONObject(jsonStr)
        val map = mutableMapOf<String, AppOverride>()
        json.keys().forEach { pkg ->
            val obj = json.getJSONObject(pkg)
            map[pkg] = AppOverride(
                customName = if (obj.has("name")) obj.getString("name") else null,
                iconPackPackage = if (obj.has("iconPack")) obj.getString("iconPack") else null,
                iconResourceName = if (obj.has("iconRes")) obj.getString("iconRes") else null,
                zoom = if (obj.has("zoom")) obj.getDouble("zoom").toFloat() else 1.0f,
                backgroundColor = if (obj.has("bgColor")) obj.getInt("bgColor") else null,
                borderColor = if (obj.has("borderColor")) obj.getInt("borderColor") else null,
                borderWidth = if (obj.has("borderWidth")) obj.getDouble("borderWidth").toFloat() else 0f
            )
        }
        return map
    }

    fun saveAppOverride(packageName: String, override: AppOverride) {
        val overrides = getAppOverrides().toMutableMap()
        overrides[packageName] = override
        saveAllOverrides(overrides)
    }

    fun resetAppOverride(packageName: String) {
        val overrides = getAppOverrides().toMutableMap()
        overrides.remove(packageName)
        saveAllOverrides(overrides)
    }

    private fun saveAllOverrides(overrides: Map<String, AppOverride>) {
        val json = JSONObject()
        overrides.forEach { (pkg, override) ->
            val obj = JSONObject()
            override.customName?.let { obj.put("name", it) }
            override.iconPackPackage?.let { obj.put("iconPack", it) }
            override.iconResourceName?.let { obj.put("iconRes", it) }
            obj.put("zoom", override.zoom.toDouble())
            override.backgroundColor?.let { obj.put("bgColor", it) }
            override.borderColor?.let { obj.put("borderColor", it) }
            obj.put("borderWidth", override.borderWidth.toDouble())
            json.put(pkg, obj)
        }
        prefs.edit { putString("app_overrides", json.toString()) }
    }

    fun clearSettings() {
        prefs.edit {
            remove("theme")
            remove("blacked_out_mode_enabled")
            remove("blur_enabled")
            remove("glass_opacity")
            remove("is_grid_layout")
            remove("app_drawer_grid_size")
            remove("app_icon_size_scale")
            remove("open_keyboard")
            remove("advanced_search_enabled")
            remove("notification_badge_type")
            remove("dock_safedraw_ime")
            remove("dock_safedraw_ime_portrait_only")
            remove("drawer_icon_shape")
            remove("drawer_icon_shadow")
            remove("time_shortcut")
            remove("date_shortcut")
            remove("weather_shortcut")
            remove("hidden_apps")
            remove("show_hidden_apps_in_search")
            remove("cover_theme_enabled")
            remove("developer_mode_enabled")
            remove("experimental_options_enabled")
            remove("experimental_widget_adjustments_enabled")
            remove("app_labels_enabled")
            remove("cover_display_dimension_1")
            remove("cover_display_dimension_2")
        }
    }

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    /** Raw accessors for observers that watch arbitrary keys, e.g. composable preference readers. */
    fun readBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)

    fun readString(key: String, default: String): String = prefs.getString(key, default) ?: default

    fun getAllPreferences(): Map<String, *> = prefs.all

    fun importPreferences(data: Map<String, *>) {
        prefs.edit {
            data.forEach { (key, value) ->
                when (value) {
                    is Boolean -> putBoolean(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Float -> putFloat(key, value)
                    is String -> putString(key, value)
                    is Set<*> -> @Suppress("UNCHECKED_CAST") putStringSet(key, value as Set<String>)
                }
            }
        }
    }
}
