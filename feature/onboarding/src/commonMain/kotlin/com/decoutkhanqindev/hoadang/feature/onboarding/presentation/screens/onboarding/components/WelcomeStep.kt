package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMiniLeaf
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyXLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.onboarding_nam_n
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.welcome_bat_dau
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.welcome_hoa_dang
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.welcome_khong_can_tai_khoan
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.welcome_xem_ngay_am
import org.jetbrains.compose.resources.stringResource

@Composable
fun WelcomeStep(
    preview: MiniLeafUiModel?,
    onStart: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    StepScaffold(
        stepNumber = null,
        onSkip = onSkip,
        spot = LotusSpot(redX = 230.dp, redY = 90.dp, redSize = 200.dp, blueX = (-110).dp, blueY = 260.dp, blueSize = 200.dp),
        bottom = {
            AppPrimaryButton(
                text = stringResource(Res.string.welcome_bat_dau),
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
            )
            BasicText(
                text = stringResource(Res.string.welcome_khong_can_tai_khoan),
                modifier = Modifier.padding(top = 14.dp),
                color = { c.textMuted },
                style = BodySmall.merge(textAlign = TextAlign.Center),
            )
        },
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(top = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AppGlass(
                modifier = Modifier
                    .size(width = 190.dp, height = 200.dp)
                    .rotate(8f),
                shape = RoundedCornerShape20dp,
            ) {}
            AppGlass(
                modifier = Modifier
                    .size(width = 190.dp, height = 200.dp)
                    .rotate(-7f),
                shape = RoundedCornerShape20dp,
            ) {}
            if (preview != null) {
                AppMiniLeaf(
                    weekday = preview.weekday,
                    monthYear = preview.monthYear,
                    solarDay = preview.solarDay,
                    lunarDate = preview.lunarDate,
                    lunarYear = stringResource(Res.string.onboarding_nam_n, preview.lunarYear),
                    modifier = Modifier.rotate(-1.5f),
                )
            }
        }
        BasicText(
            text = stringResource(Res.string.welcome_hoa_dang),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            color = { c.textPrimary },
            style = DisplayMedium.merge(textAlign = TextAlign.Center),
        )
        BasicText(
            text = stringResource(Res.string.welcome_xem_ngay_am),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, top = 12.dp, end = 8.dp),
            color = { c.textBody },
            style = BodyXLarge.merge(textAlign = TextAlign.Center),
        )
    }
}
