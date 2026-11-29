package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.time_wheel_hour
import com.decoutkhanqindev.hoadang.core.designsystem.resources.time_wheel_minute
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppTimeWheel(
    minuteOfDay: Int,
    onMinuteOfDayChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minuteStep: Int = 1,
) {
    val step = minuteStep.coerceIn(1, 30)
    val hour = (minuteOfDay / 60).coerceIn(0, 23)
    val minute = (minuteOfDay % 60).coerceIn(0, 59) / step * step
    val hours = remember { List(24) { it.toString().padStart(2, '0') } }
    val minutes = remember(step) { List(60 / step) { (it * step).toString().padStart(2, '0') } }

    AppDateWheel(
        columns = listOf(
            AppWheelColumn(
                items = hours,
                selectedIndex = hour,
                label = stringResource(Res.string.time_wheel_hour),
                width = 72.dp,
                isLooping = true,
            ),
            AppWheelColumn(
                items = minutes,
                selectedIndex = minute / step,
                label = stringResource(Res.string.time_wheel_minute),
                width = 72.dp,
                isLooping = true,
            ),
        ),
        onSelect = { columnIndex, itemIndex ->
            onMinuteOfDayChange(if (columnIndex == 0) itemIndex * 60 + minute else hour * 60 + itemIndex * step)
        },
        modifier = modifier,
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppTimeWheelPreview() {
    AppPreviewBox { AppTimeWheel(minuteOfDay = 18 * 60, onMinuteOfDayChange = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun AppTimeWheelDarkPreview() {
    AppPreviewBox(isDark = true) { AppTimeWheel(minuteOfDay = 18 * 60, onMinuteOfDayChange = {}) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppTimeWheelLargeFontPreview() {
    AppPreviewBox { AppTimeWheel(minuteOfDay = 18 * 60, onMinuteOfDayChange = {}) }
}
