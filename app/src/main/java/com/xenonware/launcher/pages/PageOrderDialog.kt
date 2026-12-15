package com.xenonware.launcher.pages

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.xenon.mylibrary.res.XenonDialog
import com.xenon.mylibrary.values.LargeMediumPadding
import com.xenon.mylibrary.values.LargestCornerRadius
import com.xenon.mylibrary.values.MediumSpacer
import com.xenon.mylibrary.values.SmallPadding
import com.xenonware.launcher.R
import com.xenonware.launcher.util.LocalMainFontFamily
import com.xenonware.launcher.util.LocalSubFontFamily

@Composable
fun PageOrderDialog(
    registry: PageRegistry,
    onDismiss: () -> Unit,
    onSave: (order: List<String>, enabled: Set<String>, homeId: String?) -> Unit,
) {
    val disabledIds = remember(registry) { registry.disabledIds() }
    val order = remember(registry) {
        mutableStateListOf<String>().apply { addAll(registry.dialogOrder()) }
    }
    val disabled = remember(registry) {
        mutableStateListOf<String>().apply { addAll(disabledIds) }
    }
    val homeId = remember(registry) {
        androidx.compose.runtime.mutableStateOf(registry.pages.getOrNull(registry.homeIndex)?.id)
    }

    val mainFont = LocalMainFontFamily.current
    val subFont = LocalSubFontFamily.current

    XenonDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true),
        mainContextFont = mainFont,
        subContextFont = subFont,
        title = stringResource(R.string.home_pages),
        confirmButtonText = stringResource(R.string.save),
        onConfirmButtonClick = {
            val enabledIds = order.filter { it !in disabled }.toSet()
            onSave(order.toList(), enabledIds, homeId.value)
        },
        contentManagesScrolling = true,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.home_pages_description),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = LargeMediumPadding),
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(order, key = { _, id -> id }) { index, id ->
                    val page = BuiltInPages.firstOrNull { it.id == id } ?: return@itemsIndexed
                    val enabled = id !in disabled
                    val isHome = enabled && homeId.value == id

                    PageOrderRow(
                        page = page,
                        enabled = enabled,
                        isHome = isHome,
                        onMoveUp = if (enabled && index > 0) {
                            { order.move(index, index - 1) }
                        } else {
                            null
                        },
                        onMoveDown = if (enabled && index < order.lastIndex) {
                            { order.move(index, index + 1) }
                        } else {
                            null
                        },
                        onToggle = {
                            if (enabled) {
                                if (!isHome && order.count { it !in disabled } > 1) {
                                    disabled.add(id)
                                    order.move(index, order.lastIndex)
                                }
                            } else {
                                disabled.remove(id)
                                val firstDisabled = order.indexOfFirst { it in disabled }
                                val target = if (firstDisabled < 0) order.lastIndex else firstDisabled
                                if (index != target) order.move(index, target)
                            }
                        },
                        onSetHome = { homeId.value = id },
                    )
                }
            }
        }
    }
}

@Composable
private fun PageOrderRow(
    page: HomePage,
    enabled: Boolean,
    isHome: Boolean,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
    onToggle: () -> Unit,
    onSetHome: () -> Unit,
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LargestCornerRadius))
            .background(colorScheme.surfaceBright)
            .padding(LargeMediumPadding),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = pageIcon(page),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = if (enabled) {
                    colorScheme.primary
                } else {
                    colorScheme.onSurfaceVariant
                },
            )
            Spacer(Modifier.width(MediumSpacer))

            Text(text = page.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))

            Switch(
                checked = enabled,
                onCheckedChange = { onToggle() },
                enabled = !isHome,
                thumbContent = {
                if (enabled) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Checked",
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                        tint = colorScheme.onPrimaryContainer
                    )
                } else {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Not Checked",
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                        tint = colorScheme.surfaceDim
                    )
                }
            })
        }

        AnimatedVisibility(
            visible = enabled,
            enter = expandVertically(
                animationSpec = tween(ExpansionDurationMs, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(FadeDurationMs)),
            exit = shrinkVertically(
                animationSpec = tween(ExpansionDurationMs, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(tween(FadeDurationMs)),
        ) {
            Column {
                Spacer(Modifier.height(SmallPadding))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MoveIcon(Icons.Rounded.ArrowUpward, "Move up", onMoveUp)
                    Spacer(Modifier.width(8.dp))
                    MoveIcon(Icons.Rounded.ArrowDownward, "Move down", onMoveDown)

                    Spacer(Modifier.weight(1f))

                    LandingPageButton(isHome = isHome, onSetHome = onSetHome)
                }
            }
        }
    }
}

@Composable
private fun LandingPageButton(
    isHome: Boolean,
    onSetHome: () -> Unit,
) {
    val shape = RoundedCornerShape(LargestCornerRadius)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(
                if (isHome) {
                    colorScheme.primaryContainer
                } else {
                    colorScheme.surfaceContainerHighest
                }
            )
            .clickable(onClick = onSetHome)
            .padding(horizontal = SmallPadding, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = if (isHome) Icons.Filled.Home else Icons.Outlined.Home,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = if (isHome) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.landing_page),
            style = MaterialTheme.typography.labelLarge,
            color = if (isHome) {
                colorScheme.onPrimaryContainer
            } else {
                colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun MoveIcon(
    icon: ImageVector,
    description: String,
    onClick: (() -> Unit)?,
) {
    if (onClick == null) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .size(32.dp)
                .padding(4.dp),
            tint = colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        )
    } else {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier
                .size(32.dp)
                .clickable(onClick = onClick)
                .padding(4.dp),
        )
    }
}

private const val ExpansionDurationMs = 220
private const val FadeDurationMs = 140

private fun pageIcon(page: HomePage): ImageVector = when (page) {
    HomePage.Media -> Icons.Rounded.MusicNote
    HomePage.Notifications -> Icons.Rounded.Notifications
    HomePage.Widgets -> Icons.Rounded.Widgets
}

private fun <T> MutableList<T>.move(from: Int, to: Int) {
    if (from == to) return
    add(to, removeAt(from))
}
