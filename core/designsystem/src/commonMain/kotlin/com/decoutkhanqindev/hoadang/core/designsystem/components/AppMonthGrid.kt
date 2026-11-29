package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.topDivider
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.month_grid_anniversary
import com.decoutkhanqindev.hoadang.core.designsystem.resources.month_grid_day_off
import com.decoutkhanqindev.hoadang.core.designsystem.resources.month_grid_full_moon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.month_grid_new_moon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.month_grid_occasion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_friday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_monday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_saturday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_sunday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_thursday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_tuesday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_wednesday
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelSmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelSmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number20
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number23
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape2dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun AppMonthGrid(
    cells: List<AppMonthGridCell>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val level = LocalMotionLevel.current
    val numberStyle = if (isCompact) Number20 else Number23
    val secondaryStyle = if (isCompact) LabelSmallMedium else LabelMediumMedium
    val accentStyle = if (isCompact) LabelSmallBold else LabelMediumBold
    val topPadding = if (isCompact) 5.dp else 6.dp
    val cellHeight = with(LocalDensity.current) {
        val content = (numberStyle.lineHeight.toDp() + secondaryStyle.lineHeight.toDp())
        maxOf(if (isCompact) 50.dp else 56.dp, content + topPadding + 10.dp)
    }
    val weekdays = listOf(
        stringResource(Res.string.weekday_short_monday),
        stringResource(Res.string.weekday_short_tuesday),
        stringResource(Res.string.weekday_short_wednesday),
        stringResource(Res.string.weekday_short_thursday),
        stringResource(Res.string.weekday_short_friday),
        stringResource(Res.string.weekday_short_saturday),
        stringResource(Res.string.weekday_short_sunday),
    )
    val pickSpec = motionSpec(
        level = level,
        full = tween<Float>(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Standard),
        reduced = tween(AppMotion.DurationMillis.Quick),
    )
    val hasPick = selectedIndex in cells.indices
    val pickColumn = remember { Animatable((selectedIndex.coerceAtLeast(0) % 7).toFloat()) }
    val pickRow = remember { Animatable((selectedIndex.coerceAtLeast(0) / 7).toFloat()) }
    var wasPickShown by remember { mutableStateOf(hasPick) }

    LaunchedEffect(selectedIndex, hasPick) {
        if (hasPick) {
            val column = (selectedIndex % 7).toFloat()
            val row = (selectedIndex / 7).toFloat()
            if (wasPickShown) {
                coroutineScope {
                    launch { pickColumn.animateTo(column, pickSpec) }
                    launch { pickRow.animateTo(row, pickSpec) }
                }
            } else {
                pickColumn.snapTo(column)
                pickRow.snapTo(row)
            }
        }
        wasPickShown = hasPick
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp)
                .clearAndSetSemantics {},
        ) {
            weekdays.forEachIndexed { index, label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    color = if (index == 6) c.accentRed else c.textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    style = Number14,
                )
            }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            if (hasPick) {
                Box(
                    modifier = Modifier
                        .layout { measurable, constraints ->
                            val width = 44.dp.roundToPx()
                            val height = cellHeight.roundToPx()
                            val placeable = measurable.measure(Constraints.fixed(width, height))
                            val column = constraints.maxWidth / 7f
                            val rowPitch = cellHeight.toPx() + 7.dp.toPx()
                            layout(0, 0) {
                                placeable.place(
                                    x = (pickColumn.value * column + (column - width) / 2f).roundToInt(),
                                    y = (pickRow.value * rowPitch + 4.dp.toPx()).roundToInt(),
                                )
                            }
                        }
                        .appGlassPick(RoundedCornerShape14dp, isTinted = true),
                )
            }

            Column {
                cells.chunked(7).forEachIndexed { rowIndex, week ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .topDivider()
                            .padding(top = 4.dp, bottom = 3.dp),
                    ) {
                        week.forEachIndexed { columnIndex, cell ->
                            val index = rowIndex * 7 + columnIndex
                            val isSelected = index == selectedIndex
                            AppMonthGridDay(
                                cell = cell,
                                isSelected = isSelected,
                                colors = c,
                                numberStyle = numberStyle,
                                secondaryStyle = if (cell.isSecondaryAccent && cell.isInMonth) accentStyle else secondaryStyle,
                                markSize = if (isCompact) 6.dp else 7.dp,
                                topPadding = topPadding,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cellHeight)
                                    .onClick {
                                        if (!isSelected) haptic(HapticToken.TOGGLE)
                                        onSelect(index)
                                    }
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = cell.contentDescription
                                        selected = isSelected
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppMonthGridLegend(
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .topDivider()
            .padding(start = 16.dp, top = 10.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AppMonthGridLegendItem(text = stringResource(Res.string.month_grid_full_moon)) {
            AppMoonMark(size = 8.dp, color = c.primaryMain, isFull = true)
        }
        AppMonthGridLegendItem(text = stringResource(Res.string.month_grid_new_moon)) {
            AppMoonMark(size = 8.dp, color = c.primaryMain, isFull = false)
        }
        AppMonthGridLegendItem(text = stringResource(Res.string.month_grid_occasion)) {
            Icon(
                painter = painterResource(Res.drawable.ic_hd_festival),
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = c.primaryMain,
            )
        }
        AppMonthGridLegendItem(text = stringResource(Res.string.month_grid_anniversary)) {
            AppPetalMark(width = 9.dp, height = 11.dp, color = c.accentRed)
        }
        AppMonthGridLegendItem(text = stringResource(Res.string.month_grid_day_off)) {
            Spacer(
                modifier = Modifier
                    .size(width = 12.dp, height = 3.dp)
                    .background(c.statusDanger, RoundedCornerShape2dp),
            )
        }
    }
}

@Composable
private fun AppMonthGridDay(
    cell: AppMonthGridCell,
    isSelected: Boolean,
    colors: AppColors,
    numberStyle: TextStyle,
    secondaryStyle: TextStyle,
    markSize: Dp,
    topPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val hasMarks = cell.isInMonth
    val numberColor = when {
        isSelected -> colors.primaryDeep
        !cell.isInMonth -> colors.textMuted
        cell.isSunday -> colors.accentRed
        else -> colors.textPrimary
    }
    val secondaryColor = when {
        isSelected -> colors.primaryDeep
        !cell.isInMonth -> colors.textMuted
        cell.isSecondaryAccent -> colors.primaryMain
        else -> colors.textMuted
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(44.dp)
                .clearAndSetSemantics {},
        ) {
            if (hasMarks && cell.hasOccasion) {
                Icon(
                    painter = painterResource(Res.drawable.ic_hd_festival),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 4.dp, top = 5.dp)
                        .size(10.dp),
                    tint = colors.primaryMain,
                )
            }
            if (hasMarks && cell.hasAnniversary) {
                AppPetalMark(
                    width = 10.dp,
                    height = 12.dp,
                    color = colors.accentRed,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 4.dp, top = 5.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(top = topPadding)
                .clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = cell.primary,
                color = numberColor,
                maxLines = 1,
                style = numberStyle,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (hasMarks && (cell.isFullMoon || cell.isNewMoon)) {
                    AppMoonMark(size = markSize, color = colors.primaryMain, isFull = cell.isFullMoon)
                }
                BasicText(
                    text = cell.secondary,
                    color = { secondaryColor },
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = secondaryStyle.fontSize),
                    style = secondaryStyle,
                )
            }
        }

        if (hasMarks && cell.isDayOff) {
            Spacer(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .size(width = 12.dp, height = 3.dp)
                    .background(colors.statusDanger, RoundedCornerShape2dp),
            )
        }
    }
}

@Composable
private fun AppMonthGridLegendItem(
    text: String,
    mark: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        mark()
        Text(text = text, color = LocalAppColors.current.textMuted, style = LabelLarge)
    }
}

@Composable
private fun AppMoonMark(
    size: Dp,
    color: Color,
    isFull: Boolean,
) {
    Spacer(
        modifier = Modifier
            .size(size)
            .then(
                if (isFull) {
                    Modifier.background(color, CircleShape)
                } else {
                    Modifier.border(1.5.dp, color, CircleShape)
                },
            ),
    )
}

@Composable
private fun AppPetalMark(
    width: Dp,
    height: Dp,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(width = width, height = height)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.5f, 0f)
                    cubicTo(w * 0.9f, h * 0.25f, w * 0.9f, h * 0.667f, w * 0.5f, h)
                    cubicTo(w * 0.1f, h * 0.667f, w * 0.1f, h * 0.25f, w * 0.5f, 0f)
                    close()
                }
                onDrawBehind { drawPath(path = path, color = color) }
            },
    )
}

private fun sampleMonthCells(): List<AppMonthGridCell> {
    val lunar = listOf(22, 23, 24, 25, 26, 27, 28) + (29..30) + (1..29) + (1..4)
    return (0 until 35).map { index ->
        val day = if (index == 0) 30 else if (index <= 31) index else index - 31
        val isInMonth = index in 1..31
        val lunarDay = lunar[index]
        val isNewMoon = isInMonth && lunarDay == 1
        AppMonthGridCell(
            primary = day.toString(),
            secondary = if (isNewMoon) "1/11" else lunarDay.toString(),
            isSecondaryAccent = isNewMoon || (isInMonth && lunarDay == 15),
            isInMonth = isInMonth,
            isSunday = index % 7 == 6,
            isFullMoon = isInMonth && lunarDay == 15,
            isNewMoon = isNewMoon,
            hasOccasion = index == 24,
            hasAnniversary = index == 16,
            isDayOff = index == 1,
            contentDescription = "Ngày $day",
        )
    }
}

@Composable
private fun AppMonthGridSamples() {
    AppMonthGrid(cells = sampleMonthCells(), selectedIndex = 8, onSelect = {})
    AppMonthGridLegend()
    AppMonthGrid(cells = sampleMonthCells(), selectedIndex = 23, onSelect = {}, isCompact = true)
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun AppMonthGridPreview() {
    AppPreviewBox { AppMonthGridSamples() }
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun AppMonthGridDarkPreview() {
    AppPreviewBox(isDark = true) { AppMonthGridSamples() }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun AppMonthGridLargeFontPreview() {
    AppPreviewBox { AppMonthGridSamples() }
}
