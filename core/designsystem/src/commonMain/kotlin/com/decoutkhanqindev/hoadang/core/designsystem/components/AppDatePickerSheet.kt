package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.date_picker_confirm
import com.decoutkhanqindev.hoadang.core.designsystem.resources.date_picker_lunar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.date_picker_next_month
import com.decoutkhanqindev.hoadang.core.designsystem.resources.date_picker_previous_month
import com.decoutkhanqindev.hoadang.core.designsystem.resources.date_picker_solar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.date_picker_title
import com.decoutkhanqindev.hoadang.core.designsystem.resources.date_picker_today
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppDatePickerSheet(
    isVisible: Boolean,
    isLunar: Boolean,
    onModeChange: (isLunar: Boolean) -> Unit,
    monthTitle: String,
    monthSubtitle: String,
    cells: List<AppMonthGridCell>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    selectedLine: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isPreviousEnabled: Boolean = true,
    isNextEnabled: Boolean = true,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppDatePickerSheetContent(
            isLunar = isLunar,
            onModeChange = onModeChange,
            monthTitle = monthTitle,
            monthSubtitle = monthSubtitle,
            cells = cells,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            selectedLine = selectedLine,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
            onToday = onToday,
            onConfirm = onConfirm,
            isPreviousEnabled = isPreviousEnabled,
            isNextEnabled = isNextEnabled,
        )
    }
}

@Composable
private fun AppDatePickerSheetContent(
    isLunar: Boolean,
    onModeChange: (isLunar: Boolean) -> Unit,
    monthTitle: String,
    monthSubtitle: String,
    cells: List<AppMonthGridCell>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    selectedLine: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    onConfirm: () -> Unit,
    isPreviousEnabled: Boolean,
    isNextEnabled: Boolean,
) {
    val c = LocalAppColors.current
    val isSliding = LocalMotionLevel.current == MotionLevel.FULL
    val swipe = remember { AppMonthSwipe() }
    val offset = remember { mutableFloatStateOf(0f) }
    val currentOnPrevious by rememberUpdatedState(onPreviousMonth)
    val currentOnNext by rememberUpdatedState(onNextMonth)

    LaunchedEffect(cells.firstOrNull()?.contentDescription) {
        val direction = swipe.pendingDirection
        swipe.pendingDirection = 0
        if (direction == 0 || !isSliding || swipe.widthPx == 0) {
            offset.floatValue = 0f
            return@LaunchedEffect
        }
        animate(
            initialValue = direction * swipe.widthPx.toFloat(),
            targetValue = 0f,
            animationSpec = tween(AppMotion.DurationMillis.Enter, easing = AppMotion.Easing.Enter),
        ) { value, _ -> offset.floatValue = value }
    }

    AppSheetHeader(
        title = stringResource(Res.string.date_picker_title),
        actionLabel = stringResource(Res.string.date_picker_today),
        onAction = onToday,
    )
    AppSegmentedTabs(
        options = listOf(stringResource(Res.string.date_picker_solar), stringResource(Res.string.date_picker_lunar)),
        selectedIndex = if (isLunar) 1 else 0,
        onSelect = { onModeChange(it == 1) },
        modifier = Modifier.padding(top = 6.dp),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = monthTitle,
                modifier = Modifier.semantics { heading() },
                color = c.textPrimary,
                style = TitleLarge,
            )
            Text(text = monthSubtitle, color = c.textMuted, style = LabelLarge)
        }
        AppIconButton(
            icon = Res.drawable.ic_caret_left,
            contentDescription = stringResource(Res.string.date_picker_previous_month),
            onClick = {
                swipe.pendingDirection = -1
                onPreviousMonth()
            },
            iconSize = 22.dp,
            isEnabled = isPreviousEnabled,
        )
        AppIconButton(
            icon = Res.drawable.ic_caret_right,
            contentDescription = stringResource(Res.string.date_picker_next_month),
            onClick = {
                swipe.pendingDirection = 1
                onNextMonth()
            },
            iconSize = 22.dp,
            isEnabled = isNextEnabled,
        )
    }
    AppMonthGrid(
        cells = cells,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        modifier = Modifier
            .clipToBounds()
            .onSizeChanged { swipe.widthPx = it.width }
            .draggable(
                state = rememberDraggableState { delta ->
                    val next = offset.floatValue + delta
                    offset.floatValue = when {
                        next < 0f && !isNextEnabled -> 0f
                        next > 0f && !isPreviousEnabled -> 0f
                        else -> next
                    }
                },
                orientation = Orientation.Horizontal,
                onDragStopped = {
                    val width = swipe.widthPx.toFloat()
                    val start = offset.floatValue
                    val direction = when {
                        width > 0f && start < -width * AppMonthSwipe.CHANGE_FRACTION -> 1
                        width > 0f && start > width * AppMonthSwipe.CHANGE_FRACTION -> -1
                        else -> 0
                    }
                    val target = if (direction == 0 || !isSliding) 0f else -direction * width
                    animate(
                        initialValue = start,
                        targetValue = target,
                        animationSpec = tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Exit),
                    ) { value, _ -> offset.floatValue = value }
                    if (direction != 0) {
                        swipe.pendingDirection = direction
                        if (direction > 0) currentOnNext() else currentOnPrevious()
                    }
                },
            )
            .graphicsLayer { translationX = offset.floatValue },
        isCompact = true,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_calendar_check),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = c.primaryMain,
        )
        Text(text = selectedLine, color = c.textPrimary, style = BodyMediumSemiBold)
    }
    AppPrimaryButton(
        text = stringResource(Res.string.date_picker_confirm),
        onClick = onConfirm,
        modifier = Modifier.fillMaxWidth(),
    )
}

private class AppMonthSwipe {
    var widthPx: Int = 0
    var pendingDirection: Int = 0

    companion object {
        const val CHANGE_FRACTION = 0.3f
    }
}

private fun sampleDatePickerCells(): List<AppMonthGridCell> = (0 until 35).map { index ->
    val day = if (index == 0) 30 else if (index <= 31) index else index - 31
    AppMonthGridCell(
        primary = day.toString(),
        secondary = ((index + 21) % 30 + 1).toString(),
        isSecondaryAccent = index == 23,
        isInMonth = index in 1..31,
        isSunday = index % 7 == 6,
        isFullMoon = index == 23,
        isNewMoon = false,
        hasOccasion = false,
        hasAnniversary = index == 16,
        isDayOff = false,
        contentDescription = "Ngày $day",
    )
}

@Composable
private fun AppDatePickerSheetSample() {
    AppDatePickerSheetContent(
        isLunar = false,
        onModeChange = {},
        monthTitle = "Tháng 12, 2026",
        monthSubtitle = "Tháng 10 và 11 âm lịch, năm Bính Ngọ",
        cells = sampleDatePickerCells(),
        selectedIndex = 23,
        onSelect = {},
        selectedLine = "Thứ Tư, 23/12/2026 · rằm tháng 11, Bính Ngọ",
        onPreviousMonth = {},
        onNextMonth = {},
        onToday = {},
        onConfirm = {},
        isPreviousEnabled = true,
        isNextEnabled = false,
    )
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun AppDatePickerSheetPreview() {
    AppSheetPreviewBox { AppDatePickerSheetSample() }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun AppDatePickerSheetDarkPreview() {
    AppSheetPreviewBox(isDark = true) { AppDatePickerSheetSample() }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun AppDatePickerSheetLargeFontPreview() {
    AppSheetPreviewBox { AppDatePickerSheetSample() }
}
