package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_red
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import io.github.alexzhirkevich.compottie.LottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppLottie(
    composition: LottieComposition?,
    progress: () -> Float,
    fallback: DrawableResource,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    if (composition == null) {
        Image(
            painter = painterResource(fallback),
            contentDescription = contentDescription,
            modifier = modifier,
        )
    } else {
        val isFullMotion = LocalMotionLevel.current == MotionLevel.FULL
        Image(
            painter = rememberLottiePainter(
                composition = composition,
                progress = if (isFullMotion) progress else ({ 1f }),
            ),
            contentDescription = contentDescription,
            modifier = modifier,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppLottiePreview() {
    AppPreviewBox {
        AppLottie(composition = null, progress = { 1f }, fallback = Res.drawable.ill_lotus_red, modifier = Modifier.size(120.dp))
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppLottieDarkPreview() {
    AppPreviewBox(isDark = true) {
        AppLottie(composition = null, progress = { 1f }, fallback = Res.drawable.ill_lotus_red, modifier = Modifier.size(120.dp))
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppLottieLargeFontPreview() {
    AppPreviewBox {
        AppLottie(composition = null, progress = { 1f }, fallback = Res.drawable.ill_lotus_red, modifier = Modifier.size(120.dp))
    }
}
