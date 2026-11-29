package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_portrait_lantern
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel

@Composable
fun AppEmptyState(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    art: @Composable () -> Unit = {},
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    val c = LocalAppColors.current
    val level = LocalMotionLevel.current
    val enter = remember { Animatable(if (level == MotionLevel.MINIMAL) 1f else 0f) }

    LaunchedEffect(Unit) {
        enter.animateTo(
            targetValue = 1f,
            animationSpec = if (level == MotionLevel.FULL) {
                tween(AppMotion.DurationMillis.Enter, easing = AppMotion.Easing.Enter)
            } else {
                tween(AppMotion.DurationMillis.Quick)
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val progress = enter.value
                alpha = progress
                translationY = if (level == MotionLevel.FULL) (1f - progress) * 12.dp.toPx() else 0f
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        art()
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            color = c.textPrimary,
            textAlign = TextAlign.Center,
            style = HeadlineMedium,
        )
        Text(text = text, color = c.textMuted, textAlign = TextAlign.Center, style = BodyMedium)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = actions,
        )
    }
}

@Composable
private fun AppEmptyStateSamples() {
    AppEmptyState(
        title = "Chưa có ngày giỗ",
        text = "Thêm người thân để app nhắc trước ngày giỗ.",
        art = { AppIllustration(image = Res.drawable.ill_portrait_lantern) },
    ) {
        AppPrimaryButton(text = "Thêm ngày giỗ", onClick = {}, modifier = Modifier.fillMaxWidth())
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppEmptyStatePreview() {
    AppPreviewBox { AppEmptyStateSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppEmptyStateDarkPreview() {
    AppPreviewBox(isDark = true) { AppEmptyStateSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppEmptyStateLargeFontPreview() {
    AppPreviewBox { AppEmptyStateSamples() }
}
