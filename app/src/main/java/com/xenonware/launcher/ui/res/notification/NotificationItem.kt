package com.xenonware.launcher.ui.res.notification

import android.app.ActivityOptions
import android.app.RemoteInput
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.util.LruCache
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.xenon.mylibrary.values.BiggestSpacing
import com.xenon.mylibrary.values.ExtraBigSpacing
import com.xenon.mylibrary.values.ExtraLargerCornerRadius
import com.xenon.mylibrary.values.ExtraLargerSpacing
import com.xenon.mylibrary.values.ExtraLargestSpacing
import com.xenon.mylibrary.values.IconSizeSmallest
import com.xenon.mylibrary.values.LargeMediumCornerRadius
import com.xenon.mylibrary.values.LargeMediumPadding
import com.xenon.mylibrary.values.LargeMediumSpacer
import com.xenon.mylibrary.values.LargestCornerRadius
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.LargestSpacing
import com.xenon.mylibrary.values.MediumCornerRadius
import com.xenon.mylibrary.values.MediumIconSize
import com.xenon.mylibrary.values.MediumLargeSpacing
import com.xenon.mylibrary.values.MediumPadding
import com.xenon.mylibrary.values.MediumSmallerCornerRadius
import com.xenon.mylibrary.values.MediumSpacer
import com.xenon.mylibrary.values.MediumSpacing
import com.xenon.mylibrary.values.SmallPadding
import com.xenon.mylibrary.values.SmallSpacing
import com.xenon.mylibrary.values.SmallerCornerRadius
import com.xenonware.launcher.R
import com.xenonware.launcher.data.SharedPreferenceManager
import com.xenonware.launcher.notification.LauncherNotification
import com.xenonware.launcher.notification.LauncherNotificationAction
import com.xenonware.launcher.util.ColorUtils
import com.xenonware.launcher.util.PerfLog
import com.xenonware.launcher.util.blockHorizontalPagerSwipe
import com.xenonware.launcher.util.blur.BlurBackdrop
import com.xenonware.launcher.util.blur.BlurCorners
import com.xenonware.launcher.util.blur.blurItem
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sign

internal enum class BitmapFit {
    Exact,
    Inside,
    Cover
}


internal object NotificationBitmapCache {
    private val cache = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            (value.width * value.height * 4).coerceAtLeast(1)
    }

    fun get(
        ownerKey: String,
        drawable: Drawable?,
        sizePx: Int,
        fit: BitmapFit,
        tag: String,
    ): ImageBitmap? {
        if (drawable == null || sizePx <= 0) return null
        val key = "$ownerKey|$tag|$fit|$sizePx"
        cache.get(key)?.let { return it }
        val bitmap = try {
            PerfLog.measure("bitmap $tag ${sizePx}px", thresholdMs = 8) {
                drawable.toBoundedBitmap(sizePx, fit).asImageBitmap()
            }
        } catch (_: Exception) {
            null
        } ?: return null
        cache.put(key, bitmap)
        return bitmap
    }

    private fun Drawable.toBoundedBitmap(sizePx: Int, fit: BitmapFit): Bitmap {
        val w = intrinsicWidth
        val h = intrinsicHeight
        if (fit == BitmapFit.Exact || w <= 0 || h <= 0) return toBitmap(sizePx, sizePx)
        val scale = when (fit) {
            BitmapFit.Inside -> sizePx.toFloat() / maxOf(w, h)
            else -> sizePx.toFloat() / minOf(w, h)
        }.coerceAtMost(1f) // never upscale
        return toBitmap(
            (w * scale).roundToInt().coerceAtLeast(1),
            (h * scale).roundToInt().coerceAtLeast(1)
        )
    }
}

@Composable
fun NotificationItem(
    modifier: Modifier = Modifier,
    notification: LauncherNotification,
    appColor: Color,
    isFirst: Boolean,
    isLast: Boolean,
    offsetAbove: Float = 0f,
    offsetBelow: Float = 0f,
    replyingNotificationKey: String? = null,
    onReplyOpen: (String?) -> Unit = {},
    onReplyBoundsChanged: (Rect) -> Unit = {},
    onOffsetChanged: (Float) -> Unit = {},
    onSwipeActiveChange: (Boolean) -> Unit = {},
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    forceRounded: Boolean = false,
    blurBackdrop: BlurBackdrop? = null,
) {
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val view = LocalView.current
    val context = LocalContext.current
    val windowWidthPx = LocalWindowInfo.current.containerSize.width

    val appIconSizePx = remember(density) { (40 * density.density).toInt().coerceAtLeast(1) }
    val thumbSizePx = with(density) { ExtraBigSpacing.roundToPx() }
    val mediaSizePx = maxOf(windowWidthPx, with(density) { 300.dp.roundToPx() })

    val offsetX = remember { Animatable(0f) }
    var rawDragOffset by remember { mutableFloatStateOf(0f) }
    var isStuck by remember { mutableStateOf(true) }
    var isDismissing by remember { mutableStateOf(false) }

    val dismissThreshold = remember(density) {
        val threshold = with(density) { 100.dp.toPx() }
        if (threshold <= 0f) 1f else threshold
    }
    val stretchLimit = with(density) { 120.dp.toPx() }

    val finalAppColor = if (appColor == Color.Unspecified) colorScheme.primary else appColor
    val finalContrastColor = remember(finalAppColor) { ColorUtils.getContrastColor(finalAppColor) }
    var expanded by remember { mutableStateOf(false) }

    var titleTruncated by remember(notification.key) { mutableStateOf(false) }
    var bodyTruncated by remember(notification.key) { mutableStateOf(false) }

    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentOnOffsetChanged by rememberUpdatedState(onOffsetChanged)
    val currentOnSwipeActiveChange by rememberUpdatedState(onSwipeActiveChange)
    val currentOnReplyBoundsChanged by rememberUpdatedState(onReplyBoundsChanged)

    val isReplyTarget = replyingNotificationKey == notification.key
    val focusRequester = remember { FocusRequester() }

    BackHandler(enabled = expanded || isReplyTarget) {
        if (isReplyTarget) {
            onReplyOpen(null)
        } else {
            expanded = false
        }
    }

    val swipeProgress by remember {
        derivedStateOf { (abs(offsetX.value) / dismissThreshold).coerceIn(0f, 1f) }
    }

    val largeRadius = ExtraLargerCornerRadius
    val smallRadius = MediumSmallerCornerRadius

    var cardSize by remember { mutableStateOf(Size.Zero) }
    var cardBoundsInRoot by remember { mutableStateOf(Rect.Zero) }

    val currentOffsetAbove by rememberUpdatedState(offsetAbove)
    val currentOffsetBelow by rememberUpdatedState(offsetBelow)

    var selectedActionForReply by remember { mutableStateOf<LauncherNotificationAction?>(null) }
    val replyState = rememberTextFieldState()

    LaunchedEffect(replyingNotificationKey) {
        if (replyingNotificationKey != notification.key) {
            selectedActionForReply = null
            replyState.setTextAndPlaceCursorAtEnd("")
        }
    }
    @Suppress("DEPRECATION")
    fun sendReply() {
        val action = selectedActionForReply ?: return
        val remoteInput = action.remoteInput ?: return
        val text = replyState.text.toString()
        if (text.isBlank()) return

        val results = Bundle().apply {
            putString(remoteInput.resultKey, text)
        }
        val fillInIntent = Intent().apply {
            RemoteInput.addResultsToIntent(arrayOf(remoteInput), this, results)
        }
        try {
            val options = if (Build.VERSION.SDK_INT >= 34) {
                ActivityOptions.makeBasic().apply {
                    pendingIntentBackgroundActivityStartMode =
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                }
            } else {
                null
            }

            action.actionIntent?.send(context, 0, fillInIntent, null, null, null, options?.toBundle())
        } catch (_: Exception) {
        }
        selectedActionForReply = null
        replyState.clearText()
        onReplyOpen(null)
    }

    LaunchedEffect(selectedActionForReply) {
        if (selectedActionForReply != null) {
            repeat(3) { withFrameNanos { } }
            runCatching { focusRequester.requestFocus() }
        }
    }

    val topStartRadius by animateDpAsState(
        targetValue = if (forceRounded || isFirst) largeRadius else lerp(smallRadius, largeRadius, max(swipeProgress, (currentOffsetAbove / dismissThreshold).coerceIn(0f, 1f))),
        label = "topStartRadius"
    )
    val topEndRadius by animateDpAsState(
        targetValue = if (forceRounded || isFirst) largeRadius else lerp(smallRadius, largeRadius, max(swipeProgress, (-currentOffsetAbove / dismissThreshold).coerceIn(0f, 1f))),
        label = "topEndRadius"
    )
    val bottomStartRadius by animateDpAsState(
        targetValue = if (forceRounded || isLast) largeRadius else lerp(smallRadius, largeRadius, max(swipeProgress, (currentOffsetBelow / dismissThreshold).coerceIn(0f, 1f))),
        label = "bottomStartRadius"
    )
    val bottomEndRadius by animateDpAsState(
        targetValue = if (forceRounded || isLast) largeRadius else lerp(smallRadius, largeRadius, max(swipeProgress, (-currentOffsetBelow / dismissThreshold).coerceIn(0f, 1f))),
        label = "bottomEndRadius"
    )
    val mainShape = RoundedCornerShape(
        topStart = topStartRadius, topEnd = topEndRadius,
        bottomStart = bottomStartRadius, bottomEnd = bottomEndRadius
    )


    DisposableEffect(notification.key) {
        onDispose {
            currentOnOffsetChanged(0f)
            currentOnSwipeActiveChange(false)
        }
    }

    fun handleDragStart() {
        rawDragOffset = offsetX.value
        isStuck = abs(rawDragOffset) < dismissThreshold
        currentOnSwipeActiveChange(true)
    }

    fun handleDelta(delta: Float) {
        coroutineScope.launch {
            val restickDist = dismissThreshold * 0.8f

            val newRawDrag = rawDragOffset + delta
            val newStuck = if (isStuck) {
                abs(newRawDrag) < dismissThreshold
            } else {
                abs(newRawDrag) < restickDist
            }

            if (newStuck != isStuck) {
                haptic.performHapticFeedback(
                    if (newStuck) HapticFeedbackType.GestureThresholdActivate
                    else HapticFeedbackType.Confirm
                )
                isStuck = newStuck
            }

            rawDragOffset = newRawDrag
            val friction = 1.8f
            val intendedOffset = rawDragOffset / if (isStuck) friction else 1f

            val targetDrag = 1f.applyStretch(intendedOffset, dismissThreshold)
                .coerceIn(-stretchLimit, stretchLimit)

            offsetX.animateTo(
                targetValue = targetDrag,
                animationSpec = spring(
                    dampingRatio = 0.65f,
                    stiffness = 1500f
                )
            ) {
                currentOnOffsetChanged(value)
            }
        }
    }

    fun handleDragStop(velocity: Float) {
        currentOnSwipeActiveChange(false)
        coroutineScope.launch {
            val isDismiss = !isStuck || abs(velocity) > 4000f
            if (isDismiss) {
                isDismissing = true
                val target = if (offsetX.value > 0) stretchLimit * 4 else -stretchLimit * 4

                // Sequential: Wait for flight (200ms) then dismiss
                offsetX.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = 200,
                        easing = CubicBezierEasing(0.3f, 0f, 0.1f, 1f)
                    )
                ) {
                    currentOnOffsetChanged(value)
                }

                currentOnDismiss()
            } else {
                offsetX.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ) {
                    currentOnOffsetChanged(value)
                }
                currentOnOffsetChanged(0f)
            }
            isStuck = true
        }
    }

    val cardAlpha = {
        val fadeThreshold = if (isDismissing) dismissThreshold * 12f else dismissThreshold * 4f
        (1f - (abs(offsetX.value) / fadeThreshold)).coerceIn(0f, 1f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned {
                val bounds = it.boundsInRoot()
                cardBoundsInRoot = bounds
                if (isReplyTarget) currentOnReplyBoundsChanged(bounds)
            }
            .graphicsLayer { alpha = cardAlpha() }
    ) {
        Surface(
            onClick = onOpen,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LargestPadding)
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .then(
                    if (blurBackdrop != null) {
                        Modifier.blurItem(
                            corners = {
                                BlurCorners(topStartRadius, topEndRadius, bottomStartRadius, bottomEndRadius)
                            },
                            alpha = cardAlpha
                        )
                    } else {
                        Modifier
                    }
                )
                .onSizeChanged { cardSize = Size(it.width.toFloat(), it.height.toFloat()) }
                .blockHorizontalPagerSwipe()
                .pointerInput(notification.key) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var overSlop = 0f
                        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                            change.consume()
                            overSlop = over
                        } ?: return@awaitEachGesture

                        handleDragStart()

                        val tracker = VelocityTracker()
                        tracker.addPointerInputChange(drag)
                        handleDelta(overSlop)

                        val completed = horizontalDrag(drag.id) { change ->
                            tracker.addPointerInputChange(change)
                            handleDelta(change.positionChange().x)
                            change.consume()
                        }

                        handleDragStop(
                            if (completed) tracker.calculateVelocity().x else 0f
                        )
                    }
                },
            shape = mainShape,
            color = Color.Transparent,
        ) {

            Box(modifier = Modifier.clip(mainShape)) {

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            if (blurBackdrop != null) {
                                colorScheme.surfaceBright.copy(alpha = 0.6f)
                            } else {
                                lerp(colorScheme.surfaceBright, colorScheme.primary, 0.2f).copy(alpha = 0.9f)
                            }
                        )
                )
                Column(modifier = Modifier.padding(LargestPadding)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(LargeMediumSpacer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val iconToDraw = notification.icon
                        val stableKey = remember(notification.iconKey, notification.key, iconToDraw) {
                            notification.iconKey ?: notification.key
                        }

                        Crossfade(targetState = stableKey to iconToDraw, label = "notification_icon_fade") { (targetKey, targetIcon) ->
                            if (targetIcon != null) {
                                val iconBitmap = remember(targetKey, targetIcon, appIconSizePx) {
                                    NotificationBitmapCache.get(
                                        ownerKey = notification.iconKey ?: "$targetKey|${notification.postTime}",
                                        drawable = targetIcon,
                                        sizePx = appIconSizePx,
                                        fit = BitmapFit.Exact,
                                        tag = "icon"
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(ExtraBigSpacing)
                                        .background(finalAppColor, RoundedCornerShape(LargeMediumCornerRadius)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (iconBitmap != null) {
                                        Image(
                                            bitmap = iconBitmap,
                                            contentDescription = null,
                                            modifier = Modifier.size(ExtraLargerSpacing),
                                            colorFilter = ColorFilter.tint(finalContrastColor)
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = ExtraBigSpacing),
                            verticalArrangement = Arrangement.Center
                        ) {
                            val hasTitle = !notification.title.isNullOrBlank()
                            val displayTitle = if (hasTitle) notification.title else notification.text

                            displayTitle?.let {
                                Text(
                                    text = it,
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = if (expanded) 3 else 1,
                                    overflow = TextOverflow.Ellipsis,
                                    onTextLayout = { layout ->
                                        if (!expanded) {
                                            titleTruncated = layout.lineCount > 1 || layout.isLineEllipsized(0)
                                        }
                                    }
                                )
                            }
                        }

                        val showSenderIcon = if (expanded) {
                            notification.senderIcon != null
                        } else {
                            notification.senderIcon != null && notification.mediaImage == null
                        }

                        if (showSenderIcon) {
                            val senderBitmap = remember(notification.key, notification.senderIcon, thumbSizePx) {
                                NotificationBitmapCache.get(
                                    ownerKey = "${notification.key}|${notification.postTime}",
                                    drawable = notification.senderIcon,
                                    sizePx = thumbSizePx,
                                    fit = BitmapFit.Cover,
                                    tag = "sender"
                                )
                            }
                            if (senderBitmap != null) {
                                Image(
                                    bitmap = senderBitmap,
                                    contentDescription = null,
                                    modifier = Modifier.size(ExtraBigSpacing),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        if (!expanded && notification.mediaImage != null) {
                            val thumbnailBitmap = remember(notification.key, notification.mediaImage, thumbSizePx) {
                                NotificationBitmapCache.get(
                                    ownerKey = "${notification.key}|${notification.postTime}",
                                    drawable = notification.mediaImage,
                                    sizePx = thumbSizePx,
                                    fit = BitmapFit.Cover,
                                    tag = "thumb"
                                )
                            }
                            if (thumbnailBitmap != null) {
                                Image(
                                    bitmap = thumbnailBitmap,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(ExtraBigSpacing)
                                        .clip(RoundedCornerShape(MediumCornerRadius))
                                        .background(colorScheme.surfaceContainer),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        val canExpand = canExpandNotification(
                            hasActions = notification.actions.isNotEmpty(),
                            titleTruncated = titleTruncated,
                            bodyTruncated = bodyTruncated,
                            hasExpandablePicture = notification.hasExpandablePicture
                        )

                        LaunchedEffect(canExpand) {
                            if (!canExpand) expanded = false
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.height(ExtraBigSpacing)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .height(ExtraLargestSpacing)
                                    .then(
                                        if (canExpand) {
                                            Modifier
                                                .clip(RoundedCornerShape(MediumCornerRadius))
                                                .background(colorScheme.surfaceContainerHighest)
                                                .clickable { expanded = !expanded }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(horizontal = MediumPadding)
                            ) {
                                Text(
                                    text = formatNotificationTime(notification.postTime, context),
                                    color = colorScheme.onSurface.copy(alpha = if (canExpand) 0.6f else 0.5f),
                                    fontSize = if (canExpand) 11.sp else 12.sp,
                                    fontWeight = if (canExpand) FontWeight.Bold else FontWeight.Medium
                                )
                                if (canExpand) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(IconSizeSmallest)
                                    ) {
                                        Icon(
                                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = if (expanded) stringResource(R.string.collapse) else stringResource(R.string.expand),
                                            tint = colorScheme.onSurface.copy(alpha = 0.6f),
                                            modifier = Modifier.size(IconSizeSmallest)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val hasTitle = !notification.title.isNullOrBlank()
                    val bodyText = if (hasTitle) notification.text else null

                    if (!bodyText.isNullOrBlank()) {
                        Text(
                            text = bodyText,
                            color = colorScheme.onSurface.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            maxLines = if (expanded) 10 else 2,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { layout ->
                                if (!expanded) {
                                    bodyTruncated = layout.lineCount > 2 ||
                                            layout.isLineEllipsized(layout.lineCount - 1)
                                }
                            },
                            modifier = Modifier.padding(top = SmallPadding)
                        )
                    }
                    if (expanded && notification.hasExpandablePicture && notification.mediaImage != null) {
                        val mediaBitmap = remember(notification.key, notification.mediaImage, mediaSizePx) {
                            NotificationBitmapCache.get(
                                ownerKey = "${notification.key}|${notification.postTime}",
                                drawable = notification.mediaImage,
                                sizePx = mediaSizePx,
                                fit = BitmapFit.Inside,
                                tag = "media"
                            )
                        }
                        val aspectRatio = mediaBitmap
                            ?.let { (it.width.toFloat() / it.height.toFloat()).coerceIn(0.2f, 2.5f) }
                            ?: (16f / 9f)
                        if (mediaBitmap != null) {
                            Box(
                                modifier = Modifier
                                    .padding(top = LargeMediumPadding)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                val factor = remember(context) { SharedPreferenceManager(context).notificationImageSizeFactor }
                                Image(
                                    bitmap = mediaBitmap,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(LargeMediumCornerRadius))
                                        .background(colorScheme.surfaceContainer)
                                        .then(
                                            if (aspectRatio < 1f) {
                                                Modifier.height(300.dp * factor).aspectRatio(aspectRatio)
                                            } else {
                                                Modifier.fillMaxWidth(factor).aspectRatio(aspectRatio)
                                            }
                                        ),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = expanded && notification.actions.isNotEmpty(),
                        enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = 800f)),
                        exit = fadeOut() + shrinkVertically(animationSpec = spring(stiffness = 800f))
                    ) {
                        Column(modifier = Modifier.padding(top = LargestPadding)) {

                            AnimatedVisibility(
                                visible = selectedActionForReply != null,
                                enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = 800f)),
                                exit = fadeOut() + shrinkVertically(animationSpec = spring(stiffness = 800f))
                            ) {
                                val keyboardScrollBlocker = remember {
                                    object : NestedScrollConnection {
                                        override fun onPostScroll(
                                            consumed: Offset,
                                            available: Offset,
                                            source: NestedScrollSource
                                        ): Offset {
                                            return if (source == NestedScrollSource.UserInput) available else Offset.Zero
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = LargeMediumPadding)
                                        .nestedScroll(keyboardScrollBlocker),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(MediumSpacer)
                                ) {
                                    val replyScrollState = rememberScrollState()
                                    val replyInteractionSource = remember { MutableInteractionSource() }
                                    val lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 5)
                                    val fieldColors = TextFieldDefaults.colors(
                                        focusedContainerColor = colorScheme.surfaceContainerLowest.copy(alpha = 0.2f),
                                        unfocusedContainerColor = colorScheme.surfaceContainerLowest.copy(alpha = 0.2f),
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    )

                                    BasicTextField(
                                        state = replyState,
                                        modifier = Modifier
                                            .weight(1f)
                                            .focusRequester(focusRequester)
                                            .padding(vertical = SmallPadding)
                                            .clip(RoundedCornerShape(LargestCornerRadius))
                                            .drawTextFieldScrollbar(replyScrollState, colorScheme.primary),
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colorScheme.onSurface),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        onKeyboardAction = { sendReply() },
                                        cursorBrush = SolidColor(colorScheme.primary),
                                        lineLimits = lineLimits,
                                        scrollState = replyScrollState,
                                        interactionSource = replyInteractionSource,
                                        decorator = TextFieldDefaults.decorator(
                                            state = replyState,
                                            enabled = true,
                                            lineLimits = lineLimits,
                                            outputTransformation = null,
                                            interactionSource = replyInteractionSource,
                                            placeholder = { Text(stringResource(R.string.type_message), fontSize = 13.sp) },
                                            colors = fieldColors,
                                            contentPadding = PaddingValues(horizontal = LargeMediumPadding, vertical = MediumPadding),
                                            container = {
                                                TextFieldDefaults.Container(
                                                    enabled = true,
                                                    isError = false,
                                                    interactionSource = replyInteractionSource,
                                                    colors = fieldColors,
                                                    shape = RoundedCornerShape(LargestCornerRadius)
                                                )
                                            }
                                        )
                                    )

                                    Surface(
                                        onClick = { sendReply() },
                                        shape = CircleShape,
                                        color = finalAppColor,
                                        modifier = Modifier.size(ExtraBigSpacing),
                                        enabled = replyState.text.isNotEmpty()
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                                contentDescription = stringResource(R.string.send),
                                                tint = finalContrastColor,
                                                modifier = Modifier.size(MediumIconSize).padding(start = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            val blockPagerScrollActions = remember {
                                object : NestedScrollConnection {
                                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                                        if (source == NestedScrollSource.UserInput && abs(available.x) > abs(available.y)) {
                                            view.parent?.requestDisallowInterceptTouchEvent(true)
                                        }
                                        return Offset.Zero
                                    }

                                    override fun onPostScroll(
                                        consumed: Offset,
                                        available: Offset,
                                        source: NestedScrollSource
                                    ): Offset {
                                        return if (source == NestedScrollSource.UserInput) {
                                            Offset(x = available.x, y = 0f)
                                        } else {
                                            Offset.Zero
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .nestedScroll(blockPagerScrollActions)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(MediumSpacer)
                            ) {
                                notification.actions.forEach { action ->
                                    @Suppress("DEPRECATION")
                                    Surface(
                                        onClick = {
                                            if (action.remoteInput != null) {
                                                if (selectedActionForReply == action) {
                                                    selectedActionForReply = null
                                                    onReplyOpen(null)
                                                } else {
                                                    selectedActionForReply = action
                                                    replyState.setTextAndPlaceCursorAtEnd("")
                                                    onReplyOpen(notification.key)
                                                }
                                            } else {
                                                try {
                                                    val options = if (Build.VERSION.SDK_INT >= 34) {
                                                        ActivityOptions.makeBasic().apply {
                                                            pendingIntentBackgroundActivityStartMode =
                                                                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                                                        }
                                                    } else {
                                                        null
                                                    }

                                                    action.actionIntent?.send(context, 0, null, null, null, null, options?.toBundle())
                                                } catch (_: Exception) {
                                                    try {
                                                        action.actionIntent?.send()
                                                    } catch (_: Exception) {
                                                    }
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(LargeMediumCornerRadius),
                                        color = if (selectedActionForReply == action) finalAppColor else Color.Transparent,
                                        modifier = Modifier.height(BiggestSpacing)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = LargeMediumPadding),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = action.title,
                                                color = if (selectedActionForReply == action) finalContrastColor else colorScheme.onSurface,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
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
    }
}

fun Modifier.drawTextFieldScrollbar(
    state: androidx.compose.foundation.ScrollState,
    color: Color
): Modifier = drawWithContent {
    drawContent()
    if (state.maxValue > 0) {
        val viewportHeight = size.height
        val totalHeight = state.maxValue + viewportHeight
        val scrollbarHeight = (viewportHeight / totalHeight) * viewportHeight
        val scrollbarOffset = (state.value.toFloat() / totalHeight) * viewportHeight

        drawRoundRect(
            color = color.copy(alpha = 0.5f),
            topLeft = Offset(size.width - MediumLargeSpacing.toPx(), scrollbarOffset + SmallSpacing.toPx()),
            size = Size(SmallSpacing.toPx(), (scrollbarHeight - MediumSpacing.toPx()).coerceAtLeast(LargestSpacing.toPx())),
            cornerRadius = CornerRadius(SmallerCornerRadius.toPx())
        )
    }
}

internal fun canExpandNotification(
    hasActions: Boolean,
    titleTruncated: Boolean,
    bodyTruncated: Boolean,
    hasExpandablePicture: Boolean
): Boolean = hasActions || titleTruncated || bodyTruncated || hasExpandablePicture

private fun formatNotificationTime(postTime: Long, context: android.content.Context): String {
    val diffMinutes = (System.currentTimeMillis() - postTime) / 60000
    return when {
        diffMinutes < 1 -> context.getString(R.string.now)
        diffMinutes < 60 -> context.getString(R.string.minutes_short, diffMinutes)
        else -> context.getString(R.string.hours_short, diffMinutes / 60)
    }
}

private fun Float.applyStretch(offset: Float, threshold: Float): Float {
    val s = sign(offset)
    val a = abs(offset)

    if (a <= threshold) {
        return offset
    }

    val overscroll = a - threshold
    val stretchedOverscroll = overscroll.pow(1f - this)
    return s * (threshold + stretchedOverscroll)
}