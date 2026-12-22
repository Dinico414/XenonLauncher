package com.xenonware.launcher.ui.res

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.xenon.mylibrary.res.XenonDialog
import com.xenon.mylibrary.values.BiggestPadding
import com.xenon.mylibrary.values.LargeMediumCornerRadius
import com.xenon.mylibrary.values.LargeMediumSpacer
import com.xenon.mylibrary.values.LargestCornerRadius
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.LargestSpacing
import com.xenon.mylibrary.values.MediumPadding
import com.xenon.mylibrary.values.SmallPadding
import com.xenonware.launcher.R
import com.xenonware.launcher.util.LocalMainFontFamily
import com.xenonware.launcher.util.LocalSubFontFamily
import com.xenonware.launcher.viewmodel.CalendarInfo

@Composable
fun CalendarSelectionDialog(
    availableCalendars: List<CalendarInfo>,
    selectedCalendars: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val allCalendarIds = remember(availableCalendars) { availableCalendars.map { it.id }.toSet() }
    var currentSelection by remember(selectedCalendars, allCalendarIds) {
        mutableStateOf(
            if (selectedCalendars.isEmpty()) {
                allCalendarIds
            } else if (selectedCalendars.contains("__NONE__")) {
                emptySet()
            } else {
                selectedCalendars.toSet()
            }
        )
    }

    val listState = rememberLazyListState()
    val showTopDivider by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 }
    }
    val showBottomDivider by remember {
        derivedStateOf { listState.canScrollForward }
    }
    val mainFont = LocalMainFontFamily.current
    val subFont = LocalSubFontFamily.current

    XenonDialog(
        modifier = Modifier.surfaceBorder(RoundedCornerShape(LargestCornerRadius)),
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true),
        mainContextFont = mainFont,
        subContextFont = subFont,
        title = stringResource(R.string.select_calendars),
        confirmButtonText = stringResource(R.string.done),
        onConfirmButtonClick = {
            val result = if (currentSelection.size >= allCalendarIds.size) {
                emptyList()
            } else if (currentSelection.isEmpty()) {
                listOf("__NONE__")
            } else {
                currentSelection.toList()
            }
            onSave(result)
            onDismiss()
        },
        actionButton1Text = stringResource(R.string.select_all),
        onActionButton1Click = { currentSelection = allCalendarIds },
        actionButton2Text = stringResource(R.string.clear_all),
        onActionButton2Click = { currentSelection = emptySet() },
        contentManagesScrolling = true,
        externalShowTopDivider = showTopDivider,
        externalShowBottomDivider = showBottomDivider
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .heightIn(max = 400.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.calendar_selection_description),
                    fontSize = 14.sp,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = LargestPadding)
                )
            }

            if (availableCalendars.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = BiggestPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.no_calendars_found),
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            } else {
                items(availableCalendars) { calendar ->
                    val isSelected = calendar.id in currentSelection

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(LargeMediumCornerRadius))
                            .clickable {
                                currentSelection = if (isSelected) {
                                    currentSelection - calendar.id
                                } else {
                                    currentSelection + calendar.id
                                }
                            }
                            .padding(vertical = MediumPadding, horizontal = SmallPadding),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(LargestSpacing)
                                .clip(CircleShape)
                                .background(Color(calendar.color))
                        )
                        Spacer(Modifier.width(LargeMediumSpacer))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                calendar.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface
                            )
                            Text(
                                calendar.accountName,
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                            if (!calendar.syncEvents) {
                                Text(
                                    stringResource(R.string.sync_disabled),
                                    fontSize = 11.sp,
                                    color = colorScheme.error
                                )
                            }
                        }
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                currentSelection = if (checked) {
                                    currentSelection + calendar.id
                                } else {
                                    currentSelection - calendar.id
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
