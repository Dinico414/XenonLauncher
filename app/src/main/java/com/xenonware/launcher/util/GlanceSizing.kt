package com.xenonware.launcher.util

import androidx.compose.ui.unit.Dp

data class GlanceSizing(
    val clockRowHeight: Dp,
    val rowSpacing: Dp,
    val weatherBlockHeight: Dp,
    val eventListenerHeight: Dp,
)

fun glanceContentHeight(sizing: GlanceSizing, hasEvents: Boolean): Dp =
    if (hasEvents) {
        sizing.weatherBlockHeight + sizing.eventListenerHeight
    } else {
        sizing.weatherBlockHeight
    }

fun glanceMinimumHeight(sizing: GlanceSizing, hasEvents: Boolean): Dp =
    sizing.clockRowHeight + sizing.rowSpacing + glanceContentHeight(sizing, hasEvents)

fun glanceExpandedMinimumHeight(sizing: GlanceSizing, hasEvents: Boolean): Dp =
    glanceMinimumHeight(sizing, hasEvents)
