package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp

@Composable
fun AppFontLevelOption(
    sample: String,
    sampleStyle: TextStyle,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val level = LocalMotionLevel.current
    val pick = animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = motionSpec(
            level = level,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "FontLevelPick",
    )
    val sampleColor = animateColorAsState(
        targetValue = if (isSelected) c.primaryDeep else c.textPrimary,
        animationSpec = motionSpec(
            level = level,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "FontLevelSample",
    )
    val labelColor = animateColorAsState(
        targetValue = if (isSelected) c.primaryDeep else c.textBody,
        animationSpec = motionSpec(
            level = level,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "FontLevelLabel",
    )

    Box(
        modifier = modifier
            .heightIn(min = 112.dp)
            .onClick(shape = RoundedCornerShape18dp) {
                if (!isSelected) haptic(HapticToken.TOGGLE)
                onClick()
            }
            .semantics {
                role = Role.RadioButton
                selected = isSelected
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = 1f - pick.value }
                .appGlass(RoundedCornerShape18dp, blurRadius = 10.dp),
        )
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = pick.value }
                .appGlassPick(RoundedCornerShape18dp, isTinted = true),
        )
        Column(
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BasicText(text = sample, color = { sampleColor.value }, maxLines = 1, style = sampleStyle)
            BasicText(
                text = label,
                color = { labelColor.value },
                maxLines = 1,
                style = if (isSelected) BodyMediumBold else BodyMediumMedium,
            )
        }
    }
}

@Composable
private fun AppFontLevelOptionSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AppFontLevelOption(
            sample = "Aa",
            sampleStyle = HeadlineMedium,
            label = "Vừa",
            isSelected = false,
            onClick = {},
            modifier = Modifier.weight(1f),
        )
        AppFontLevelOption(
            sample = "Aa",
            sampleStyle = DisplayMedium,
            label = "Lớn",
            isSelected = true,
            onClick = {},
            modifier = Modifier.weight(1f),
        )
        AppFontLevelOption(
            sample = "Aa",
            sampleStyle = DisplayLarge,
            label = "Rất lớn",
            isSelected = false,
            onClick = {},
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppFontLevelOptionPreview() {
    AppPreviewBox { AppFontLevelOptionSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppFontLevelOptionDarkPreview() {
    AppPreviewBox(isDark = true) { AppFontLevelOptionSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppFontLevelOptionLargeFontPreview() {
    AppPreviewBox { AppFontLevelOptionSamples() }
}
