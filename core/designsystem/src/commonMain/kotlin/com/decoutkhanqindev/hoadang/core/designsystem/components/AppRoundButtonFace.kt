package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_arrow_clockwise
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_pause
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade2F5537Alpha30
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppRoundButtonFace(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
) {
    val c = LocalAppColors.current

    Box(
        modifier = modifier
            .size(size)
            .dropShadow(CircleShape, Shadow(radius = 24.dp, color = Jade2F5537Alpha30, offset = DpOffset(0.dp, 10.dp)))
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    0f to c.primaryGradientTop,
                    0.52f to c.primaryMain,
                    1f to c.primaryGradientBottom,
                ),
            )
            .appGoldRim(CircleShape, 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(size * 0.42f),
            tint = c.inkOnPrimary,
        )
    }
}

@Composable
private fun AppRoundButtonFaceSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
        AppRoundButtonFace(icon = Res.drawable.ic_pause)
        AppRoundButtonFace(icon = Res.drawable.ic_arrow_clockwise, size = 52.dp)
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRoundButtonFacePreview() {
    AppPreviewBox { AppRoundButtonFaceSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppRoundButtonFaceLargeFontPreview() {
    AppPreviewBox { AppRoundButtonFaceSamples() }
}
