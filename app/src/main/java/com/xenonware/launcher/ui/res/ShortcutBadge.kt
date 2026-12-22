package com.xenonware.launcher.ui.res

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.xenonware.launcher.model.AppInfo
import com.xenonware.launcher.model.isPinnedShortcut

private const val ShortcutBadgeRatio = 0.40f
private val ShortcutBadgeMinSize = 14.dp
private val ShortcutBadgeRingWidth = 1.5.dp

@Composable
fun ShortcutBadge(
    app: AppInfo,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    if (!app.isPinnedShortcut) return

    val badgeSize = (iconSize * ShortcutBadgeRatio).coerceAtLeast(ShortcutBadgeMinSize)
    val context = LocalContext.current
    val sourceBitmap = remember(context, app.packageName) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName) }
            .getOrNull()
            ?.toBitmap(96, 96)
            ?.asImageBitmap()
    }
    val ringColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(ringColor)
            .padding(ShortcutBadgeRingWidth)
            .clip(CircleShape)
            .background(if (sourceBitmap == null) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent)
            .semantics { contentDescription = app.packageName },
        contentAlignment = Alignment.Center,
    ) {
        if (sourceBitmap != null) {
            Image(
                bitmap = sourceBitmap,
                contentDescription = null,
                modifier = Modifier
                    .size(badgeSize - ShortcutBadgeRingWidth * 2)
                    .clip(CircleShape),
            )
        }
    }
}
