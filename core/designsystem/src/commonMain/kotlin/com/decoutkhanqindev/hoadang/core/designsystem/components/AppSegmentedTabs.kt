package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.lineToFit
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import kotlin.math.roundToInt

@Composable
fun AppSegmentedTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return

    val c = LocalAppColors.current
    val indicator = animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = motionSpec(
            level = LocalMotionLevel.current,
            full = tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Standard),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "SegmentedTabsIndicator",
    )
    val count = options.size
    val isLabelFitted = count > 2

    Box(
        modifier = modifier
            .fillMaxWidth()
            .appGlass(RoundedCornerShape20dp, blurRadius = 14.dp)
            .padding(horizontal = 5.dp)
            .semantics { selectableGroup() },
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .layout { measurable, constraints ->
                    val gap = 4.dp.roundToPx()
                    val inset = 5.dp.roundToPx()
                    val width = (constraints.maxWidth - gap * (count - 1)) / count
                    val height = (constraints.maxHeight - inset * 2).coerceAtLeast(0)
                    val placeable = measurable.measure(Constraints.fixed(width, height))
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.placeRelative((indicator.value * (width + gap)).roundToInt(), inset)
                    }
                }
                .appGlassPick(RoundedCornerShape16dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = index == selectedIndex
                val labelStyle = if (isSelected) BodyLargeBold else BodyLargeMedium
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 50.dp)
                        .onClick(shape = RoundedCornerShape16dp) { onSelect(index) }
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option,
                        modifier = Modifier
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                            .then(
                                if (isLabelFitted) {
                                    Modifier.lineToFit(lineHeight = labelStyle.lineHeight, maxHeight = 33.dp)
                                } else {
                                    Modifier
                                },
                            ),
                        color = if (isSelected) c.primaryDeep else c.textMuted,
                        textAlign = TextAlign.Center,
                        style = labelStyle,
                    )
                }
            }
        }
    }
}

@Composable
private fun AppSegmentedTabsSamples() {
    AppSegmentedTabs(options = listOf("Ngày giỗ", "Sự kiện"), selectedIndex = 0, onSelect = {})
    AppSegmentedTabs(options = listOf("Sáng", "Ngà", "Tối"), selectedIndex = 2, onSelect = {})
}

@Preview(widthDp = 360)
@Composable
private fun AppSegmentedTabsPreview() {
    AppPreviewBox { AppSegmentedTabsSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSegmentedTabsLargeFontPreview() {
    AppPreviewBox { AppSegmentedTabsSamples() }
}
