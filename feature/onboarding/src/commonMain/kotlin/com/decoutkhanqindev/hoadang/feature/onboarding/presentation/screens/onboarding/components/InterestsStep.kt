package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppOptionRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_practice
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_sun_horizon
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.InterestValue
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.interests_ban_mo_app_de_lam_gi
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.interests_ca_hai
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.interests_de_xep_the
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.interests_go_mo_tung_kinh_thien
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.interests_lich_va_le
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.interests_lich_va_le_o_tren
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.interests_ngay_am_ngay_gio
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.interests_tu_tap
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.onboarding_tiep_tuc
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun InterestsStep(
    interest: InterestValue,
    onSelect: (InterestValue) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StepScaffold(
        stepNumber = 2,
        onSkip = onSkip,
        spot = LotusSpot(redX = 270.dp, redY = 150.dp, redSize = 150.dp, blueX = (-120).dp, blueY = 150.dp, blueSize = 180.dp),
        bottom = {
            AppPrimaryButton(
                text = stringResource(Res.string.onboarding_tiep_tuc),
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        modifier = modifier,
        title = stringResource(Res.string.interests_ban_mo_app_de_lam_gi),
        subtitle = stringResource(Res.string.interests_de_xep_the),
    ) {
        Column(
            modifier = Modifier.padding(top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppOptionRow(
                label = stringResource(Res.string.interests_lich_va_le),
                isSelected = interest == InterestValue.CALENDAR,
                onClick = { onSelect(InterestValue.CALENDAR) },
                subtitle = stringResource(Res.string.interests_ngay_am_ngay_gio),
                leadingIcon = DesignRes.drawable.ic_hd_calendar,
            )
            AppOptionRow(
                label = stringResource(Res.string.interests_tu_tap),
                isSelected = interest == InterestValue.PRACTICE,
                onClick = { onSelect(InterestValue.PRACTICE) },
                subtitle = stringResource(Res.string.interests_go_mo_tung_kinh_thien),
                leadingIcon = DesignRes.drawable.ic_hd_practice,
            )
            AppOptionRow(
                label = stringResource(Res.string.interests_ca_hai),
                isSelected = interest == InterestValue.BOTH,
                onClick = { onSelect(InterestValue.BOTH) },
                subtitle = stringResource(Res.string.interests_lich_va_le_o_tren),
                leadingIcon = DesignRes.drawable.ic_sun_horizon,
            )
        }
    }
}
