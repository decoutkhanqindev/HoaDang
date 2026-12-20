package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.scaleToFit
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.wheel_invalid
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyXLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@Composable
fun AppDateWheel(
    columns: List<AppWheelColumn>,
    onSelect: (columnIndex: Int, itemIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .appGlassPick(RoundedCornerShape14dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
            columns.forEachIndexed { columnIndex, column ->
                key(columnIndex) {
                    AppWheelLane(column = column, onSelect = { onSelect(columnIndex, it) })
                }
            }
        }
    }
}

@Composable
private fun AppWheelLane(
    column: AppWheelColumn,
    onSelect: (Int) -> Unit,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val scope = rememberCoroutineScope()
    val currentOnSelect by rememberUpdatedState(onSelect)
    val count = column.items.size.coerceAtLeast(1)
    val total = if (column.isLooping) count * 400 else count
    val state = rememberLazyListState(
        initialFirstVisibleItemIndex = if (column.isLooping) count * 200 + column.selectedIndex else column.selectedIndex,
    )
    val centered by remember(state) { derivedStateOf { state.centeredIndex() } }
    val centerStyle = BodyXLargeBold.merge(lineHeight = BodyXLargeBold.fontSize * 1.15f)
    val nearStyle = BodyLargeMedium.merge(lineHeight = BodyLargeMedium.fontSize * 1.15f)
    val farStyle = BodySmallMedium.merge(lineHeight = BodySmallMedium.fontSize * 1.15f)
    val centerColor = if (column.isInvalid) c.statusDanger else c.textPrimary
    val sideColor = c.textMuted
    val invalidText = stringResource(Res.string.wheel_invalid)
    val selectedText = column.items.getOrElse(column.selectedIndex) { "" }

    val currentSelectedIndex by rememberUpdatedState(column.selectedIndex)
    LaunchedEffect(state, count) {
        launch {
            var lastValue = column.selectedIndex
            var lastTick: TimeMark? = null
            snapshotFlow { centered % count }.collectCatching(
                block = { value ->
                    if (value != lastValue) {
                        lastValue = value
                        if (lastTick?.let { it.elapsedNow() < 40.milliseconds } != true) {
                            lastTick = TimeSource.Monotonic.markNow()
                            haptic(HapticToken.TICK)
                        }
                        currentOnSelect(value)
                    }
                },
                catch = { log("AppDateWheel").w(it) { "Wheel selection failed" } },
            )
        }
        launch {
            snapshotFlow { state.isScrollInProgress to currentSelectedIndex }.collectCatching(
                block = { (isScrolling, selected) ->
                    if (!isScrolling && centered % count != selected) {
                        state.scrollToItem(state.indexFor(selected, count, column.isLooping))
                    }
                },
                catch = { log("AppDateWheel").w(it) { "Wheel sync failed" } },
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .width(column.width)
            .height(220.dp)
            .semantics {
                contentDescription = column.label
                stateDescription = if (column.isInvalid) "$selectedText, $invalidText" else selectedText
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = column.selectedIndex.toFloat(),
                    range = 0f..(count - 1).toFloat(),
                    steps = (count - 2).coerceAtLeast(0),
                )
                setProgress { target ->
                    val index = target.roundToInt().coerceIn(0, count - 1)
                    scope.launch { state.scrollToItem(state.indexFor(index, count, column.isLooping)) }
                    true
                }
            },
        state = state,
        contentPadding = PaddingValues(vertical = 88.dp),
        flingBehavior = rememberSnapFlingBehavior(lazyListState = state, snapPosition = SnapPosition.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(count = total, key = { it }, contentType = { 0 }) { index ->
            val distance = abs(index - centered)
            val style = when (distance) {
                0 -> centerStyle
                1 -> nearStyle
                else -> farStyle
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clearAndSetSemantics {}
                    .onClick { scope.launch { state.animateScrollToItem(index) } },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = column.items[index % count],
                    modifier = Modifier
                        .graphicsLayer {
                            scaleY = when (distance) {
                                0 -> 1f
                                1 -> 0.92f
                                else -> 0.8f
                            }
                        }
                        .scaleToFit(),
                    color = { if (distance == 0) centerColor else sideColor },
                    maxLines = 1,
                    style = style,
                )
            }
        }
    }
}

private fun LazyListState.centeredIndex(): Int {
    val info = layoutInfo
    val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - center) }?.index ?: firstVisibleItemIndex
}

private fun LazyListState.indexFor(value: Int, count: Int, isLooping: Boolean): Int {
    if (!isLooping) return value
    val base = firstVisibleItemIndex - firstVisibleItemIndex % count
    return base + value
}

@Composable
private fun AppDateWheelSamples() {
    AppDateWheel(
        columns = listOf(
            AppWheelColumn(
                items = (1..30).map { it.toString() },
                selectedIndex = 29,
                label = "Ngày",
                width = 72.dp,
                isInvalid = true,
            ),
            AppWheelColumn(
                items = listOf("Giêng", "Hai", "Ba", "Tư", "Năm", "Sáu", "Bảy", "Tám", "Chín", "Mười", "Một", "Chạp"),
                selectedIndex = 1,
                label = "Tháng",
                width = 96.dp,
            ),
            AppWheelColumn(
                items = (2020..2030).map { it.toString() },
                selectedIndex = 6,
                label = "Năm",
                width = 88.dp,
            ),
        ),
        onSelect = { _, _ -> },
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppDateWheelPreview() {
    AppPreviewBox { AppDateWheelSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppDateWheelLargeFontPreview() {
    AppPreviewBox { AppDateWheelSamples() }
}
