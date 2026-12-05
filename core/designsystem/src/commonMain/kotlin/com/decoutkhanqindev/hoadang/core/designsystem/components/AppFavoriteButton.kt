package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_heart
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppFavoriteButton(
    isFavorite: Boolean,
    contentDescription: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalAppColors.current.textFaint,
    iconSize: Dp = 20.dp,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val isBouncing = LocalMotionLevel.current != MotionLevel.MINIMAL
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    Box(
        modifier = modifier
            .size(48.dp)
            .onClick(shape = CircleShape) {
                haptic(HapticToken.TOGGLE)
                if (isBouncing) {
                    scope.launch {
                        scale.snapTo(1.2f)
                        scale.animateTo(1f, tween(200))
                    }
                }
                onToggle()
            }
            .semantics {
                role = Role.Button
                selected = isFavorite
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .drawIcon(painterResource(Res.drawable.ic_heart)) { if (isFavorite) c.accentRed else tint },
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppFavoriteButtonPreview() {
    AppPreviewBox {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppFavoriteButton(isFavorite = false, contentDescription = "Thêm vào Yêu thích", onToggle = {})
            AppFavoriteButton(isFavorite = true, contentDescription = "Bỏ khỏi Yêu thích", onToggle = {})
            AppFavoriteButton(isFavorite = false, contentDescription = "Yêu thích", onToggle = {}, tint = LocalAppColors.current.textPrimary, iconSize = 24.dp)
        }
    }
}
