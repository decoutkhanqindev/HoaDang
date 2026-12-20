package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.dimmed
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_lantern
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ArchPortraitShape
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF1E8D0
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFBF7EC
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerBottomShape4dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape3dp
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppPortraitFrame(
    size: Dp,
    photo: ImageBitmap?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    isFaded: Boolean = false,
) {
    val c = LocalAppColors.current
    val bar = maxOf(4.dp, size * 0.07f)
    val padding = maxOf(3.dp, size * 0.06f)
    val overhang = size * 0.06f
    val frameHeight = size * 1.25f

    Column(
        modifier = modifier
            .width(size)
            .dimmed(isFaded, alpha = 0.6f)
            .then(
                if (onClick != null) {
                    Modifier
                        .onClick(action = onClick)
                        .semantics {
                            role = Role.Button
                            if (contentDescription != null) this.contentDescription = contentDescription
                        }
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bar)
                .layout { measurable, constraints ->
                    val extra = overhang.roundToPx()
                    val width = constraints.maxWidth + extra * 2
                    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                    layout(constraints.maxWidth, placeable.height) { placeable.placeRelative(-extra, 0) }
                }
                .clip(RoundedCornerShape3dp)
                .drawWithCache {
                    val metal = c.goldRimBrush(this.size)
                    onDrawBehind { drawRect(metal) }
                },
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(frameHeight)
                .appGlass(RoundedCornerBottomShape4dp, blurRadius = 10.dp)
                .padding(padding),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(ArchPortraitShape)
                    .border(1.dp, c.portraitRing, ArchPortraitShape),
            ) {
                if (photo != null) {
                    Image(
                        bitmap = photo,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(0f to PaperF1E8D0, 1f to PaperFBF7EC)),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.hd_lantern),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(bottom = frameHeight * 0.06f)
                                .fillMaxWidth(0.86f)
                                .aspectRatio(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPortraitFrameSamples() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        AppPortraitFrame(size = 56.dp, photo = null)
        AppPortraitFrame(size = 120.dp, photo = null, onClick = {}, contentDescription = "Chọn ảnh")
        AppPortraitFrame(size = 56.dp, photo = null, isFaded = true)
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppPortraitFramePreview() {
    AppPreviewBox { AppPortraitFrameSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppPortraitFrameLargeFontPreview() {
    AppPreviewBox { AppPortraitFrameSamples() }
}
