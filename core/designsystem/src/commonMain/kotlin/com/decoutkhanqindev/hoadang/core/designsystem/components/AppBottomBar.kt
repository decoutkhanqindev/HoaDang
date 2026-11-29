package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_practice
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_rites
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_today
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape19dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape22dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim0F141EAlpha18
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

@Composable
fun AppBottomBar(
    items: List<AppBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return

    val c = LocalAppColors.current
    val motionLevel = LocalMotionLevel.current
    val indicator = animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = motionSpec(
            level = motionLevel,
            full = AppMotion.Spring.sheet(),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "BottomBarIndicator",
    )

    Box(
        modifier = modifier
            .drawBehind {
                val fadeTop = 20.dp.toPx() + 34.dp.toPx()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to c.groundFade,
                        startY = fadeTop,
                        endY = size.height,
                    ),
                )
            }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 14.dp, end = 14.dp, bottom = 20.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .dropShadow(
                    shape = RoundedCornerShape22dp,
                    shadow = Shadow(
                        radius = 30.dp,
                        color = Scrim0F141EAlpha18,
                        offset = DpOffset(0.dp, 12.dp),
                    ),
                )
                .dropShadow(
                    shape = RoundedCornerShape22dp,
                    shadow = Shadow(
                        radius = 0.dp,
                        spread = 1.dp,
                        color = c.navRing,
                    ),
                )
                .appGlass(
                    shape = RoundedCornerShape22dp,
                    fill = c.glass86,
                    isBlurred = true,
                    blurRadius = 20.dp,
                    hasShadow = false,
                    borderColor = c.navBorder,
                )
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(1f / items.size)
                    .height(58.dp)
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val offsetX = (indicator.value * placeable.width).roundToInt()
                        layout(placeable.width, placeable.height) {
                            placeable.placeRelative(offsetX, 0)
                        }
                    }
                    .padding(horizontal = 2.dp)
                    .appGlassPick(RoundedCornerShape19dp),
            )
            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { index, item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onClick(shape = RoundedCornerShape19dp) { onSelect(index) }
                            .semantics(mergeDescendants = true) {
                                role = Role.Tab
                                selected = index == selectedIndex
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        AppBottomBarItemContent(
                            item = item,
                            isSelected = index == selectedIndex,
                            motionLevel = motionLevel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppBottomBarItemContent(
    item: AppBottomBarItem,
    isSelected: Boolean,
    motionLevel: MotionLevel,
) {
    val c = LocalAppColors.current
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) c.primaryMain else c.textMuted,
        animationSpec = motionSpec(
            level = motionLevel,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "IconColor",
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) c.primaryDeep else c.textMuted,
        animationSpec = motionSpec(
            level = motionLevel,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "TextColor",
    )

    Column(
        modifier = Modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            painter = painterResource(item.icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = iconColor,
        )
        BasicText(
            text = item.label,
            style = if (isSelected) LabelLargeBold else LabelLarge,
            maxLines = 1,
            color = { textColor },
            autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 13.sp),
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppBottomBarPreview() {
    AppPreviewBox {
        AppBottomBar(
            items = listOf(
                AppBottomBarItem(
                    label = "Hôm nay",
                    icon = Res.drawable.ic_hd_today,
                ),
                AppBottomBarItem(
                    label = "Lịch",
                    icon = Res.drawable.ic_hd_calendar,
                ),
                AppBottomBarItem(
                    label = "Lễ Việt",
                    icon = Res.drawable.ic_hd_rites,
                ),
                AppBottomBarItem(
                    label = "Tu tập",
                    icon = Res.drawable.ic_hd_practice,
                ),
            ),
            selectedIndex = 2,
            onSelect = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppBottomBarDarkPreview() {
    AppPreviewBox(isDark = true) {
        AppBottomBar(
            items = listOf(
                AppBottomBarItem(
                    label = "Hôm nay",
                    icon = Res.drawable.ic_hd_today,
                ),
                AppBottomBarItem(
                    label = "Lịch",
                    icon = Res.drawable.ic_hd_calendar,
                ),
                AppBottomBarItem(
                    label = "Lễ Việt",
                    icon = Res.drawable.ic_hd_rites,
                ),
                AppBottomBarItem(
                    label = "Tu tập",
                    icon = Res.drawable.ic_hd_practice,
                ),
            ),
            selectedIndex = 2,
            onSelect = {},
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppBottomBarLargeFontPreview() {
    AppPreviewBox {
        AppBottomBar(
            items = listOf(
                AppBottomBarItem(
                    label = "Hôm nay",
                    icon = Res.drawable.ic_hd_today,
                ),
                AppBottomBarItem(
                    label = "Lịch",
                    icon = Res.drawable.ic_hd_calendar,
                ),
                AppBottomBarItem(
                    label = "Lễ Việt",
                    icon = Res.drawable.ic_hd_rites,
                ),
                AppBottomBarItem(
                    label = "Tu tập",
                    icon = Res.drawable.ic_hd_practice,
                ),
            ),
            selectedIndex = 2,
            onSelect = {},
        )
    }
}
