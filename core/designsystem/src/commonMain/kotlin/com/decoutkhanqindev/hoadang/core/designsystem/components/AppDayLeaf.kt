package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.scaleToFit
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.topDivider
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.day_leaf_day
import com.decoutkhanqindev.hoadang.core.designsystem.resources.day_leaf_good_hours
import com.decoutkhanqindev.hoadang.core.designsystem.resources.day_leaf_month
import com.decoutkhanqindev.hoadang.core.designsystem.resources.day_leaf_pick_date
import com.decoutkhanqindev.hoadang.core.designsystem.resources.day_leaf_solar_term
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlackAlpha30
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldFFF0BEAlpha35
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldFFF1B0
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelSmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number150
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number44
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha85
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppDayLeaf(
    weekday: String,
    monthYear: String,
    solarDay: String,
    sealLabel: String,
    lunarDay: String,
    lunarMonth: String,
    lunarYear: String,
    dayCanChi: String,
    monthCanChi: String,
    solarTerm: String,
    hourLabels: List<String>,
    goodHourIndexes: Set<Int>?,
    currentHourIndex: Int?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onSolarDayClick: (() -> Unit)? = null,
    actions: (@Composable FlowRowScope.() -> Unit)? = null,
) {
    val c = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .appGlass(RoundedCornerShape18dp, isFramed = true)
            .padding(1.5.dp)
            .clip(RoundedCornerShape16dp)
            .padding(bottom = if (actions == null) 14.dp else 0.dp),
    ) {
        AppDayLeafStrip(
            weekday = weekday,
            monthYear = monthYear,
            modifier = Modifier.clearAndSetSemantics { this.contentDescription = contentDescription },
        )
        AppDayLeafPerforation()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 2.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppDayLeafSolarDay(solarDay = solarDay, onClick = onSolarDayClick)
            Column(
                modifier = Modifier.clearAndSetSemantics {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AppSeal(size = 96.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = sealLabel, color = c.accentRedDeep, maxLines = 1, style = LabelSmallBold)
                        Text(text = lunarDay, color = c.accentRedDeep, maxLines = 1, style = Number44)
                        Text(text = lunarMonth, color = c.accentRedDeep, maxLines = 1, style = LabelLargeBold)
                    }
                }
                Text(text = lunarYear, color = c.textMuted, style = BodySmallSemiBold)
            }
        }

        AppDayLeafFactsRow(
            dayCanChi = dayCanChi,
            monthCanChi = monthCanChi,
            solarTerm = solarTerm,
            hourLabels = hourLabels,
            goodHourIndexes = goodHourIndexes,
            currentHourIndex = currentHourIndex,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 14.dp),
        )

        if (actions != null) {
            FlowRow(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .topDivider()
                    .padding(start = 4.dp, top = 2.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

@Composable
private fun AppDayLeafStrip(
    weekday: String,
    monthYear: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val style = BodySmallBold.merge(letterSpacing = 0.14.em)
    val autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = style.fontSize)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .drawWithCache {
                val strip = Brush.verticalGradient(0f to c.leafStripTop, 0.52f to c.primaryMain, 1f to c.leafStripBottom)
                val sheenWidth = 1.dp.toPx()
                val lineWidth = 1.5.dp.toPx()
                val sheenY = sheenWidth / 2
                val lineY = size.height - lineWidth / 2
                onDrawBehind {
                    drawRect(strip)
                    drawLine(GoldFFF0BEAlpha35, Offset(0f, sheenY), Offset(size.width, sheenY), sheenWidth)
                    drawLine(c.goldMain, Offset(0f, lineY), Offset(size.width, lineY), lineWidth)
                }
            }
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = weekday.uppercase(),
            modifier = Modifier.weight(1f, fill = false),
            color = { c.inkOnPrimary },
            softWrap = false,
            maxLines = 1,
            autoSize = autoSize,
            style = style,
        )
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            AppDayLeafStud()
            AppDayLeafStud()
        }
        BasicText(
            text = monthYear.uppercase(),
            modifier = Modifier.weight(1.6f, fill = false),
            color = { c.inkOnPrimary },
            softWrap = false,
            maxLines = 1,
            autoSize = autoSize,
            style = style,
        )
    }
}

@Composable
private fun AppDayLeafStud() {
    val c = LocalAppColors.current

    Spacer(
        modifier = Modifier
            .size(11.dp)
            .dropShadow(CircleShape, Shadow(radius = 1.dp, color = BlackAlpha30, offset = DpOffset(0.dp, 1.dp)))
            .drawWithCache {
                val metal = Brush.radialGradient(
                    0f to GoldFFF1B0,
                    0.45f to c.goldMain,
                    1f to c.goldDeep,
                    center = Offset(size.width * 0.35f, size.height * 0.3f),
                    radius = size.minDimension * 0.955f,
                )
                onDrawBehind { drawCircle(metal) }
            },
    )
}

@Composable
private fun AppDayLeafPerforation() {
    val border = LocalAppColors.current.perforationBorder

    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, top = 6.dp, end = 12.dp)
            .height(4.dp)
            .drawWithCache {
                val radius = size.height / 2
                val step = (size.width - size.height) / 25
                val ring = Stroke(1.dp.toPx())
                onDrawBehind {
                    repeat(26) { index ->
                        val center = Offset(radius + step * index, radius)
                        drawCircle(WhiteAlpha85, radius, center)
                        drawCircle(border, radius - ring.width / 2, center, style = ring)
                    }
                }
            },
    )
}

@Composable
private fun AppDayLeafSolarDay(
    solarDay: String,
    onClick: (() -> Unit)?,
) {
    val pickLabel = stringResource(Res.string.day_leaf_pick_date)

    Box(
        modifier = Modifier
            .size(width = 150.dp, height = 132.dp)
            .then(
                if (onClick != null) {
                    Modifier
                        .onClick(action = onClick)
                        .semantics {
                            role = Role.Button
                            contentDescription = pickLabel
                        }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = solarDay,
            modifier = Modifier
                .scaleToFit()
                .clearAndSetSemantics {},
            color = LocalAppColors.current.primaryDeep,
            maxLines = 1,
            style = Number150,
        )
    }
}

@Composable
private fun AppDayLeafFactsRow(
    dayCanChi: String,
    monthCanChi: String,
    solarTerm: String,
    hourLabels: List<String>,
    goodHourIndexes: Set<Int>?,
    currentHourIndex: Int?,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            Column(modifier = Modifier.clearAndSetSemantics {}) {
                AppDayLeafFact(label = stringResource(Res.string.day_leaf_day), value = dayCanChi)
                AppDayLeafFact(label = stringResource(Res.string.day_leaf_month), value = monthCanChi)
                AppDayLeafFact(label = stringResource(Res.string.day_leaf_solar_term), value = solarTerm)
            }
            if (goodHourIndexes != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    AppHourDial(
                        labels = hourLabels,
                        goodHourIndexes = goodHourIndexes,
                        currentHourIndex = currentHourIndex,
                        size = 160.dp,
                    )
                    Text(
                        text = stringResource(Res.string.day_leaf_good_hours),
                        modifier = Modifier.clearAndSetSemantics {},
                        color = c.primaryMain,
                        style = LabelLargeBold,
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val gap = 12.dp.roundToPx()
        val facts = measurables[0]
        val dial = measurables.getOrNull(1)?.measure(Constraints(maxWidth = width))
        if (dial == null) {
            val placeable = facts.measure(Constraints.fixedWidth(width))
            return@Layout layout(width, placeable.height) { placeable.place(0, 0) }
        }
        val available = width - dial.width - gap
        if (facts.maxIntrinsicWidth(constraints.maxHeight) <= available) {
            val placeable = facts.measure(Constraints.fixedWidth(available))
            val height = maxOf(placeable.height, dial.height)
            layout(width, height) {
                placeable.place(0, (height - placeable.height) / 2)
                dial.place(available + gap, (height - dial.height) / 2)
            }
        } else {
            val placeable = facts.measure(Constraints.fixedWidth(width))
            layout(width, placeable.height + gap + dial.height) {
                placeable.place(0, 0)
                dial.place((width - dial.width) / 2, placeable.height + gap)
            }
        }
    }
}

@Composable
private fun AppDayLeafFact(
    label: String,
    value: String,
) {
    val c = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bottomDivider()
            .padding(vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(text = label, color = c.goldText, style = Eyebrow)
        Text(text = value, color = c.textPrimary, style = BodyLargeSemiBold)
    }
}

@Composable
private fun AppDayLeafSample(hasActions: Boolean) {
    AppDayLeaf(
        weekday = "Thứ Ba",
        monthYear = "Tháng 12 · 2026",
        solarDay = "8",
        sealLabel = "ÂM LỊCH",
        lunarDay = "30",
        lunarMonth = "tháng 10",
        lunarYear = "năm Bính Ngọ",
        dayCanChi = "Bính Thìn",
        monthCanChi = "Kỷ Hợi",
        solarTerm = "Đại tuyết",
        hourLabels = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"),
        goodHourIndexes = setOf(2, 4, 5, 8, 9, 11),
        currentHourIndex = 3,
        contentDescription = "Thứ Ba, 8 tháng 12 năm 2026. Âm lịch 30 tháng 10 năm Bính Ngọ.",
        onSolarDayClick = {},
        actions = if (hasActions) {
            {
                AppTextButton(
                    text = "Hôm qua",
                    onClick = {},
                    color = LocalAppColors.current.textMuted,
                    leadingIcon = Res.drawable.ic_caret_left,
                )
                AppTextButton(text = "Chi tiết ngày", onClick = {})
                AppTextButton(
                    text = "Ngày mai",
                    onClick = {},
                    color = LocalAppColors.current.textMuted,
                    trailingIcon = Res.drawable.ic_caret_right,
                )
            }
        } else {
            null
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppDayLeafPreview() {
    AppPreviewBox { AppDayLeafSample(hasActions = true) }
}

@Preview(widthDp = 360, heightDp = 1100, fontScale = 2f)
@Composable
private fun AppDayLeafLargeFontPreview() {
    AppPreviewBox { AppDayLeafSample(hasActions = true) }
}
