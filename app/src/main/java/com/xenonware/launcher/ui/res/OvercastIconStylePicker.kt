package com.xenonware.launcher.ui.res

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.xenon.mylibrary.res.XenonDialog
import com.xenon.mylibrary.values.MediumSpacing
import com.xenon.mylibrary.values.SmallSpacing
import com.xenonware.launcher.R
import com.xenonware.launcher.viewmodel.SettingsViewModel
import com.xenonware.launcher.weather.icons.OvercastIconStyle
import com.xenonware.launcher.weather.icons.WeatherIconSlot

/**
 * Picker for the Overcast icon rebuild's style.
 *
 * Shows the same artwork the launcher will draw, so the choice is unambiguous. Mirrors Overcast's
 * own style list, which it presents as a carousel in its weather settings.
 */
@Composable
fun OvercastIconStylePicker(
    viewModel: SettingsViewModel,
    mainFont: FontFamily,
    onDismiss: () -> Unit,
) {
    val currentStyle by viewModel.overcastIconStyle.collectAsState()
    val tinted by viewModel.overcastIconsTinted.collectAsState()

    var selected by remember(currentStyle) {
        mutableStateOf(currentStyle.ifEmpty { OvercastIconStyle.Default.id })
    }

    XenonDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true),
        title = stringResource(R.string.overcast_icon_style),
        confirmButtonText = stringResource(R.string.ok),
        onConfirmButtonClick = {
            viewModel.setOvercastIconStyle(selected)
            onDismiss()
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(SmallSpacing),
        ) {
            OvercastIconStyle.entries.forEach { style ->
                val isSelected = style.id == selected
                val accent = MaterialTheme.colorScheme.primary
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 2.dp,
                            color = if (isSelected) accent else Color.Transparent,
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable { selected = style.id }
                        .padding(MediumSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MediumSpacing),
                ) {
                    // Preview the style on a few representative slots, in its own colours unless
                    // it is a tintable style and the user has tinting switched on.
                    val previewSlots = listOf(
                        WeatherIconSlot.CLEAR_DAY,
                        WeatherIconSlot.RAIN,
                        WeatherIconSlot.SNOW,
                        WeatherIconSlot.THUNDERSTORM,
                    )
                    previewSlots.forEach { slot ->
                        Icon(
                            painter = painterResource(style.icon(slot)),
                            contentDescription = null,
                            tint = if (style.tintable && tinted) accent.copy(alpha = 0.9f) else Color.Unspecified,
                            modifier = Modifier.size(28.dp),
                        )
                    }

                    Text(
                        text = style.label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = mainFont,
                        modifier = Modifier.weight(1f),
                    )

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
