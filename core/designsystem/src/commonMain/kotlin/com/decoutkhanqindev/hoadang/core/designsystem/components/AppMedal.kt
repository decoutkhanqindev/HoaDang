package com.decoutkhanqindev.hoadang.core.designsystem.components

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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_clock
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_gear_six
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_user
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown5C4A1EAlpha22
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldFFF0BEAlpha35
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade3B6142
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade4A7550
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade79A070
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppMedal(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    val c = LocalAppColors.current

    Box(
        modifier = modifier
            .size(size)
            .dropShadow(CircleShape, Shadow(radius = 4.dp, color = Brown5C4A1EAlpha22, offset = DpOffset(0.dp, 2.dp)))
            .clip(CircleShape)
            .drawWithCache {
                val brush = Brush.radialGradient(
                    0f to Jade79A070,
                    0.62f to Jade4A7550,
                    1f to Jade3B6142,
                    center = Offset(this.size.width * 0.4f, this.size.height * 0.32f),
                    radius = this.size.maxDimension * 0.91f,
                )
                onDrawBehind { drawRect(brush) }
            }
            .innerShadow(CircleShape, Shadow(radius = 0.dp, color = GoldFFF0BEAlpha35, offset = DpOffset(0.dp, 1.dp)))
            .appGoldRim(CircleShape, 1.5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(size * 0.53f),
            tint = c.goldLight,
        )
    }
}

@Composable
private fun AppMedalSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AppMedal(icon = Res.drawable.ic_bell)
        AppMedal(icon = Res.drawable.ic_clock)
        AppMedal(icon = Res.drawable.ic_gear_six)
        AppMedal(icon = Res.drawable.ic_info)
        AppMedal(icon = Res.drawable.ic_user)
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppMedalPreview() {
    AppPreviewBox { AppMedalSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppMedalLargeFontPreview() {
    AppPreviewBox { AppMedalSamples() }
}
