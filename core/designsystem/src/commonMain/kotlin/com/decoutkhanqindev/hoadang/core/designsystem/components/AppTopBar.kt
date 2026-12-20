package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_back
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF6EEDAAlpha92
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    isLarge: Boolean = false,
    isScrolled: Boolean = false,
    contentColor: Color = LocalAppColors.current.textPrimary,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalAppColors.current
    val titleStyle = (if (isLarge) HeadlineLarge else HeadlineSmall).withHalo()
    val motionLevel = LocalMotionLevel.current
    val glassAlpha = animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = motionSpec(
            level = motionLevel,
            full = tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Standard),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "TopBarGlassAlpha",
    )
    val showGlass by remember {
        derivedStateOf { glassAlpha.value > 0f }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        if (showGlass) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = glassAlpha.value }
                    .appGlass(
                        shape = RectangleShape,
                        fill = PaperF6EEDAAlpha92,
                        isBlurred = true,
                        blurRadius = 18.dp,
                        hasShadow = false,
                        borderColor = Color.Transparent,
                    )
                    .drawBehind {
                        val y = size.height - 0.5.dp.toPx()
                        drawLine(c.navBorder, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                    },
            )
        }

        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = if (onNavigateBack != null) 4.dp else 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onNavigateBack != null) {
                AppIconButton(
                    icon = Res.drawable.ic_caret_left,
                    contentDescription = stringResource(Res.string.action_back),
                    onClick = onNavigateBack,
                    tint = contentColor,
                )
            }

            BasicText(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .semantics { heading() },
                color = { contentColor },
                softWrap = false,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSize = TextAutoSize.StepBased(minFontSize = titleStyle.fontSize * 0.7f, maxFontSize = titleStyle.fontSize),
                style = titleStyle,
            )

            actions()
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppTopBarPreview() {
    AppPreviewBox {
        AppTopBar(
            title = "Cài đặt",
            onNavigateBack = {},
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppTopBarLargeFontPreview() {
    AppPreviewBox {
        AppTopBar(
            title = "Cài đặt",
            onNavigateBack = null,
            isLarge = true,
        )
    }
}
