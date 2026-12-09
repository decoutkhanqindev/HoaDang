package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFontLevelOption
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMiniLeaf
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineMedium
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.onboarding_nam_n
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.onboarding_tiep_tuc
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.text_size_aa
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.text_size_chon_co_chu
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.text_size_dang_theo_co_chu_cua_may
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.text_size_lon
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.text_size_rat_lon
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.text_size_vua
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TextSizeStep(
    preview: MiniLeafUiModel?,
    fontLevel: FontLevelValue,
    onSelect: (FontLevelValue) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StepScaffold(
        stepNumber = 1,
        onSkip = onSkip,
        spot = LotusSpot(redX = 260.dp, redY = 240.dp, redSize = 160.dp, blueX = (-120).dp, blueY = 360.dp, blueSize = 200.dp),
        bottom = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FontLevelValue.entries.forEach { level ->
                    AppFontLevelOption(
                        sample = stringResource(Res.string.text_size_aa),
                        sampleStyle = sampleStyle(level),
                        label = stringResource(title(level)),
                        isSelected = fontLevel == level,
                        onClick = { onSelect(level) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            AppPrimaryButton(
                text = stringResource(Res.string.onboarding_tiep_tuc),
                onClick = onContinue,
                modifier = Modifier
                    .padding(top = 62.dp)
                    .fillMaxWidth(),
            )
        },
        modifier = modifier,
        title = stringResource(Res.string.text_size_chon_co_chu),
        subtitle = stringResource(Res.string.text_size_dang_theo_co_chu_cua_may),
    ) {
        if (preview != null) {
            AppMiniLeaf(
                weekday = preview.weekday,
                monthYear = preview.monthYear,
                solarDay = preview.solarDay,
                lunarDate = preview.lunarDate,
                lunarYear = stringResource(Res.string.onboarding_nam_n, preview.lunarYear),
                modifier = Modifier
                    .padding(top = 20.dp)
                    .align(Alignment.CenterHorizontally),
            )
        }
    }
}

private fun title(level: FontLevelValue): StringResource = when (level) {
    FontLevelValue.NORMAL -> Res.string.text_size_vua
    FontLevelValue.LARGE -> Res.string.text_size_lon
    FontLevelValue.XLARGE -> Res.string.text_size_rat_lon
}

@Composable
private fun sampleStyle(level: FontLevelValue): TextStyle = when (level) {
    FontLevelValue.NORMAL -> HeadlineMedium
    FontLevelValue.LARGE -> DisplayMedium
    FontLevelValue.XLARGE -> DisplayLarge
}
