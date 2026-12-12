package com.xenonware.launcher.util

import android.appwidget.AppWidgetProviderInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object WidgetConfig {
    const val REQUEST_CONFIGURE = 0x0C01
    const val REQUEST_RECONFIGURE = 0x0C02

    data class Result(val requestCode: Int, val resultCode: Int)

    private val _results = MutableStateFlow<Result?>(null)
    val results: StateFlow<Result?> = _results

    fun deliver(requestCode: Int, resultCode: Int) {
        _results.value = Result(requestCode, resultCode)
    }

    fun consume() {
        _results.value = null
    }
}

fun AppWidgetProviderInfo.needsConfigOnAdd(): Boolean =
    configure != null &&
            (widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL) == 0

fun AppWidgetProviderInfo.isReconfigurable(): Boolean =
    configure != null &&
            (widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE) != 0