package com.decoutkhanqindev.hoadang.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperEFE6D2Alpha90
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF7F1E2Alpha90

@Composable
fun ReaderBackdrop(background: AppReaderBackground) {
    val c = LocalAppColors.current

    LotusBackdrop(
        spot = LotusSpot(
            redX = 250.dp,
            redY = 200.dp,
            redSize = 200.dp,
            blueX = (-120).dp,
            blueY = 560.dp,
            blueSize = 180.dp,
        ),
    )
    when (background) {
        AppReaderBackground.LIGHT -> Unit
        AppReaderBackground.IVORY -> Spacer(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 0.5f)
                .background(Brush.verticalGradient(0f to PaperEFE6D2Alpha90, 1f to PaperF7F1E2Alpha90)),
        )
        AppReaderBackground.DARK -> Spacer(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 0.5f)
                .background(Brush.radialGradient(0f to c.nightGlow, 1f to c.nightGround, radius = 900f)),
        )
    }
}
