package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp

@Composable
fun AppChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    isRose: Boolean = false,
    isCompact: Boolean = false,
    horizontalPadding: Dp = 16.dp,
) {
    val haptic = LocalHaptic.current

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .onClick(shape = RoundedCornerShape14dp) {
                if (!isSelected) haptic(HapticToken.TOGGLE)
                onClick()
            }
            .semantics {
                role = Role.RadioButton
                selected = isSelected
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        AppChipFace(
            text = text,
            isSelected = isSelected,
            modifier = Modifier.padding(vertical = 4.dp),
            isCompact = isCompact,
            isRose = isRose,
            horizontalPadding = horizontalPadding,
        )
    }
}

@Composable
fun AppChipFace(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    isRose: Boolean = false,
    horizontalPadding: Dp = if (isCompact) 4.dp else 16.dp,
) {
    val c = LocalAppColors.current
    val level = LocalMotionLevel.current
    val pick = animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = motionSpec(
            level = level,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "ChipPick",
    )
    val textColor = animateColorAsState(
        targetValue = if (isSelected) c.primaryDeep else c.textBody,
        animationSpec = motionSpec(
            level = level,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "ChipText",
    )

    Box(
        modifier = modifier.heightIn(min = 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = 1f - pick.value }
                .appGlass(RoundedCornerShape14dp, blurRadius = 10.dp),
        )
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = pick.value }
                .appGlassPick(RoundedCornerShape14dp, isTinted = !isRose, isRose = isRose),
        )
        BasicText(
            text = text,
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = if (isCompact) 6.dp else 4.dp),
            color = { textColor.value },
            maxLines = 2,
            style = when {
                isCompact && isSelected -> BodySmallBold
                isCompact -> BodySmallMedium
                isSelected -> BodyMediumBold
                else -> BodyMediumMedium
            }.copy(textAlign = TextAlign.Center),
        )
    }
}

@Composable
fun AppLinkChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .onClick(shape = RoundedCornerShape14dp, action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 4.dp)
                .appGlass(RoundedCornerShape14dp, blurRadius = 10.dp)
                .padding(horizontal = 15.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(text = text, color = { c.textBody }, maxLines = 1, style = BodyMediumMedium)
        }
    }
}

@Composable
private fun AppChipSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppChip(text = "Trước 1 ngày", isSelected = true, onClick = {})
        AppChip(text = "Đúng ngày", isSelected = false, onClick = {})
        AppLinkChip(text = "Chú Đại Bi", onClick = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppChipPreview() {
    AppPreviewBox { AppChipSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppChipLargeFontPreview() {
    AppPreviewBox { AppChipSamples() }
}
