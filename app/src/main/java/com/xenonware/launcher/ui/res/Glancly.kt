package com.xenonware.launcher.ui.res

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import com.xenon.mylibrary.values.ExtraLargerSpacing
import com.xenon.mylibrary.values.ExtraLargestSpacing
import com.xenon.mylibrary.values.MassiveCornerRadius
import com.xenon.mylibrary.values.MediumLargePadding
import com.xenon.mylibrary.values.MediumSmallPadding
import com.xenon.mylibrary.values.MediumSpacer
import com.xenon.mylibrary.values.SmallPadding
import com.xenon.mylibrary.values.SmallSpacer
import com.xenon.mylibrary.values.SmallerPadding
import com.xenonware.launcher.ui.res.dock.StatusCounters
import com.xenonware.launcher.util.fitScale
import com.xenonware.launcher.util.mainFontFamily
import com.xenonware.launcher.weather.WeatherIcon
import com.xenonware.launcher.weather.stockWeatherIconRes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.time.Duration.Companion.milliseconds

private val TimeFontSize = 16.sp
private val DateFontSize = 10.sp
private val TemperatureFontSize = 14.sp

private val TimeLineHeight = 20.sp
private val DateLineHeight = 13.sp

@Composable
fun Glancly(
    modifier: Modifier = Modifier,
    time: String,
    date: String,
    temperature: String,
    condition: String,
    weatherIconUri: String? = null,
    weatherIconTintable: Boolean = false,
    notificationCount: Int,
    calendarEventCount: Int = 0,
    onTimeClick: () -> Unit,
    onDateClick: () -> Unit,
    onWeatherClick: () -> Unit,
    pillInteractionSource: MutableInteractionSource,
) {
    val contentColor = LocalContentColor.current
    val scope = rememberCoroutineScope()

    fun triggerPillRipple() {
        scope.launch {
            val press = PressInteraction.Press(Offset.Zero)
            pillInteractionSource.emit(press)
            delay(80.milliseconds)
            pillInteractionSource.emit(PressInteraction.Release(press))
        }
    }

    val isDay = remember(time) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        hour in 6..18
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(MediumSpacer),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxHeight()
            .padding(MediumLargePadding)
    ) {
        // Left half: clock and date
        ClockColumn(
            time = time,
            date = date,
            contentColor = contentColor,
            onTimeClick = {
                triggerPillRipple()
                onTimeClick()
            },
            onDateClick = {
                triggerPillRipple()
                onDateClick()
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )

        // Right half: counters and weather, laid out from the end
        Row(
            horizontalArrangement = Arrangement.spacedBy(MediumSpacer, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            if (notificationCount > 0 || calendarEventCount > 0) {
                StatusCounters(
                    notificationCount = notificationCount,
                    calendarEventCount = calendarEventCount
                )
            }

            WeatherRow(
                temperature = temperature.replace("+", ""),
                condition = condition,
                isDay = isDay,
                weatherIconUri = weatherIconUri,
                weatherIconTintable = weatherIconTintable,
                contentColor = contentColor,
                onClick = {
                    triggerPillRipple()
                    onWeatherClick()
                },
                // fill = false so the weather keeps its natural width until space runs out
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}

/**
 * The clock and the date, shrunk by a single shared factor so the two lines stay visually
 * matched. Whichever line is wider decides the factor; while both fit, nothing changes.
 */
@Composable
private fun ClockColumn(
    time: String,
    date: String,
    contentColor: Color,
    onTimeClick: () -> Unit,
    onDateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val measurer = rememberTextMeasurer()
    // A fixed line height plus centred alignment keeps each line's box the same height at every
    // font size, so shrinking the text never moves the two lines closer together.
    val lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
    val timeStyle = TextStyle(
        fontSize = TimeFontSize,
        lineHeight = TimeLineHeight,
        fontWeight = FontWeight.Bold,
        fontFamily = mainFontFamily,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = lineHeightStyle
    )
    val dateStyle = TextStyle(
        fontSize = DateFontSize,
        lineHeight = DateLineHeight,
        fontFamily = mainFontFamily,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = lineHeightStyle
    )

    BoxWithConstraints(modifier) {
        // Both lines carry the same horizontal padding, so it comes off the budget once
        val availablePx = with(LocalDensity.current) {
            (maxWidth - MediumSmallPadding * 2).coerceAtLeast(0.dp).toPx()
        }
        val scale = remember(time, date, availablePx, timeStyle, dateStyle) {
            val widest = maxOf(
                measurer.measure(time, timeStyle, maxLines = 1, softWrap = false).size.width,
                measurer.measure(date, dateStyle, maxLines = 1, softWrap = false).size.width
            )
            // Text width scales with the font size, so one ratio is enough
            fitScale(widest.toFloat(), availablePx)
        }

        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy((-1 * SmallPadding), Alignment.CenterVertically)
        ) {
            Text(
                time,
                style = timeStyle,
                fontSize = TimeFontSize * scale,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .clip(RoundedCornerShape(MassiveCornerRadius))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onTimeClick
                    )
                    .padding(horizontal = MediumSmallPadding, vertical = SmallerPadding)
            )
            Text(
                date,
                style = dateStyle,
                fontSize = DateFontSize * scale,
                color = contentColor.copy(alpha = 0.7f),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .clip(RoundedCornerShape(MassiveCornerRadius))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDateClick
                    )
                    .padding(horizontal = MediumSmallPadding, vertical = SmallerPadding)
            )
        }
    }
}

@Composable
private fun WeatherRow(
    temperature: String,
    condition: String,
    isDay: Boolean,
    weatherIconUri: String?,
    weatherIconTintable: Boolean,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val measurer = rememberTextMeasurer()
    val temperatureStyle = TextStyle(
        fontSize = TemperatureFontSize,
        fontFamily = mainFontFamily
    )

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(MassiveCornerRadius))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = MediumSmallPadding, vertical = SmallerPadding)
    ) {
        // The padding above is already off these constraints
        val availablePx = constraints.maxWidth.toFloat()
        // The shadow is the larger of the two images, so it sets the icon's width
        val iconAndGapPx = with(LocalDensity.current) { (ExtraLargestSpacing + SmallSpacer).toPx() }
        val scale = remember(temperature, temperatureStyle, iconAndGapPx, availablePx) {
            val textPx = measurer
                .measure(temperature, temperatureStyle, maxLines = 1, softWrap = false)
                .size.width
            fitScale(iconAndGapPx + textPx, availablePx)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                if (weatherIconUri == null) {
                    // The stock set is flat silhouettes, so a soft shadow helps them sit on the pill.
                    // Overcast's icons carry their own shading, so they skip it.
                    Image(
                        painter = painterResource(id = stockWeatherIconRes(condition, isDay)),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.1f)),
                        modifier = Modifier.size(ExtraLargestSpacing * scale)
                    )
                }
                WeatherIcon(
                    condition = condition,
                    isDay = isDay,
                    iconUri = weatherIconUri,
                    iconTintable = weatherIconTintable,
                    tintColor = contentColor,
                    modifier = Modifier.size(ExtraLargerSpacing * scale),
                )
            }
            Spacer(Modifier.width(SmallSpacer * scale))
            Text(
                temperature,
                style = temperatureStyle,
                fontSize = TemperatureFontSize * scale,
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}