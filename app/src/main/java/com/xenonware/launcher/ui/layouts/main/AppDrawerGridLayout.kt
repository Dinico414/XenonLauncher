package com.xenonware.launcher.ui.layouts.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.xenon.mylibrary.values.ExtraBiggestBigSpacing
import com.xenon.mylibrary.values.ExtraLargerSpacing
import com.xenon.mylibrary.values.HugeSpacing
import com.xenon.mylibrary.values.HugestSpacing
import com.xenon.mylibrary.values.SmallElevation
import com.xenon.mylibrary.values.SmallSpacer
import com.xenon.mylibrary.values.SmallerSpacing
import com.xenonware.launcher.R
import com.xenonware.launcher.model.AppInfo
import com.xenonware.launcher.model.key
import com.xenonware.launcher.ui.res.IconShape
import com.xenonware.launcher.ui.res.ShortcutBadge
import com.xenonware.launcher.ui.res.notification.NotificationBadge
import com.xenonware.launcher.util.DragDropState
import com.xenonware.launcher.util.scaledByAppIcon

/** Thickness of the focus outline drawn around the highlighted icon. */
private val AppFocusRingWidth = 2.dp

/** Gap between the icon and its focus outline, on every side. */
private val AppFocusRingPadding = 2.dp

@Composable
fun AppDrawerGridLayout(
    modifier: Modifier = Modifier,
    app: AppInfo,
    notificationCount: Int,
    badgeType: Int,
    onAppClick: (String) -> Unit,
    onDismiss: () -> Unit,
    onPinApp: (String, Int) -> Unit,
    dragDropState: DragDropState,
    onLongPress: ((Offset) -> Unit)? = null,
    onLongPressCancelled: (() -> Unit)? = null,
    iconShape: IconShape = IconShape.Circle,
    showShadow: Boolean = false,
    showLabels: Boolean = true,
    isFocused: Boolean = false,
    focusRequester: FocusRequester? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onKeyEvent: ((KeyEvent) -> Boolean)? = null,
    iconSizeScale: Float = 1f,
) {
    val itemPosState = remember { mutableStateOf(Offset.Zero) }
    val pressOffsetState = remember { mutableStateOf(Offset.Zero) }
    val isActualDragState = remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    val launch: () -> Unit = {
        onAppClick(app.key)
        onDismiss()
    }

    val viewConfiguration = LocalViewConfiguration.current
    val customViewConfiguration = remember(viewConfiguration) {
        object : ViewConfiguration by viewConfiguration {
            override val touchSlop: Float
                get() = viewConfiguration.touchSlop * 3f
        }
    }

    val focusRingAlpha by animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = tween(150),
        label = "appFocusRing"
    )
    val focusDescription = stringResource(R.string.app_focused_description, app.label)
    CompositionLocalProvider(LocalViewConfiguration provides customViewConfiguration) {
        BoxWithConstraints(
            modifier = modifier
                .then(if (!showLabels) Modifier.aspectRatio(1f) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            val maxAvailableWidth = maxWidth
            val iconBaseSize = HugeSpacing
            val targetIconSize = iconBaseSize.scaledByAppIcon(iconSizeScale)

            val effectiveScale = if (maxAvailableWidth.isSpecified && maxAvailableWidth > 0.dp && targetIconSize > maxAvailableWidth) {
                (maxAvailableWidth / iconBaseSize).coerceAtMost(iconSizeScale)
            } else {
                iconSizeScale
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .onGloballyPositioned { itemPosState.value = it.positionInRoot() }
                    .then(
                        if (focusRequester != null) {
                            Modifier
                                .focusRequester(focusRequester)
                                .focusable()
                                .onFocusChanged { onFocusChanged?.invoke(it.isFocused) }
                                .onKeyEvent { event -> onKeyEvent?.invoke(event) ?: false }
                        } else Modifier
                    )
                    .semantics(mergeDescendants = true) {
                        if (isFocused) contentDescription = focusDescription
                        onClick(label = app.label) { launch(); true }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { launch() }
                        )
                    }
                    .pointerInput(Unit) {
                        var totalDragDistance = 0f
                        detectDragGesturesAfterLongPress(onDragStart = { offset ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isActualDragState.value = false
                            pressOffsetState.value = offset
                            totalDragDistance = 0f
                            onLongPress?.invoke(itemPosState.value + offset)
                        }, onDrag = { change, dragAmount ->
                            totalDragDistance += dragAmount.getDistance()
                            val threshold = with(density) { ExtraLargerSpacing.toPx() }

                            if (totalDragDistance > threshold && !isActualDragState.value) {
                                isActualDragState.value = true
                                dragDropState.startDrag(app, itemPosState.value + pressOffsetState.value)
                                onLongPressCancelled?.invoke()
                            }

                            if (isActualDragState.value) {
                                change.consume()
                                dragDropState.dragOffset += dragAmount

                                if (dragDropState.dockBounds.contains(dragDropState.dragOffset)) {
                                    val relativeX = dragDropState.dragOffset.x - dragDropState.dockBounds.left
                                    val itemWidth = with(density) { ExtraBiggestBigSpacing.toPx() }
                                    dragDropState.targetIndex = (relativeX / itemWidth).toInt().coerceIn(0, 100)
                                } else {
                                    dragDropState.targetIndex = -1
                                }
                            }
                        }, onDragEnd = {
                            if (isActualDragState.value) {
                                val finalPos = dragDropState.dragOffset
                                val verticalDist = if (finalPos.y < dragDropState.dockBounds.top) {
                                    dragDropState.dockBounds.top - finalPos.y
                                } else if (finalPos.y > dragDropState.dockBounds.bottom) {
                                    finalPos.y - dragDropState.dockBounds.bottom
                                } else 0f

                                val hitThreshold = with(density) { HugestSpacing.toPx() }

                                if (dragDropState.dockBounds.contains(finalPos) || verticalDist < hitThreshold) {
                                    onPinApp(app.key, dragDropState.targetIndex)
                                }
                            }
                            dragDropState.stopDrag()
                        }, onDragCancel = { dragDropState.stopDrag() })
                    }
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    app.icon?.let { icon ->
                        val shape = iconShape.getShape()
                        Box(
                            modifier = Modifier
                                .size((HugeSpacing + AppFocusRingPadding * 2).scaledByAppIcon(effectiveScale))
                                .then(
                                    if (focusRingAlpha > 0f) {
                                        Modifier.border(
                                            width = AppFocusRingWidth,
                                            color = colorScheme.primary.copy(alpha = focusRingAlpha),
                                            shape = shape
                                        )
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = icon.toBitmap().asImageBitmap(),
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(HugeSpacing.scaledByAppIcon(effectiveScale))
                                    .then(if (showShadow) Modifier.shadow(SmallElevation, shape) else Modifier)
                                    .clip(shape)
                            )
                        }
                    }
                    NotificationBadge(
                        count = notificationCount,
                        badgeType = badgeType,
                        appIcon = app.icon,
                        modifier = Modifier.offset(x = SmallerSpacing, y = SmallerSpacing * (-1))
                    )
                    ShortcutBadge(
                        app = app,
                        iconSize = HugeSpacing.scaledByAppIcon(effectiveScale),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = SmallerSpacing, y = SmallerSpacing)
                    )
                }
                if (showLabels) {
                    Spacer(Modifier.height(SmallSpacer))
                    Text(
                        app.label,
                        color = colorScheme.onSurface,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
