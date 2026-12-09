package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetHowTo
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_gear_six
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.PlatformValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.WidgetSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_android_buoc_1
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_android_buoc_2
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_android_buoc_3
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_doi_co_chu
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_doi_nen_mau_chu
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_iphone_buoc_1
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_iphone_buoc_2
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_iphone_buoc_3
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_thay_ngay_am
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_them_widget_lich
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_xong
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun WidgetStep(
    widgetSample: WidgetSampleUiModel?,
    platform: PlatformValue,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val steps = if (platform == PlatformValue.ANDROID) {
        listOf(
            stringResource(Res.string.widget_intro_android_buoc_1),
            stringResource(Res.string.widget_intro_android_buoc_2),
            stringResource(Res.string.widget_intro_android_buoc_3),
        )
    } else {
        listOf(
            stringResource(Res.string.widget_intro_iphone_buoc_1),
            stringResource(Res.string.widget_intro_iphone_buoc_2),
            stringResource(Res.string.widget_intro_iphone_buoc_3),
        )
    }

    StepScaffold(
        stepNumber = 4,
        onSkip = onSkip,
        spot = LotusSpot(redX = 270.dp, redY = 360.dp, redSize = 150.dp, blueX = (-120).dp, blueY = 520.dp, blueSize = 180.dp),
        bottom = {
            AppPrimaryButton(
                text = stringResource(Res.string.widget_intro_xong),
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        modifier = modifier,
        title = stringResource(Res.string.widget_intro_them_widget_lich),
        subtitle = stringResource(Res.string.widget_intro_thay_ngay_am),
    ) {
        Row(
            modifier = Modifier.padding(start = 3.dp, top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            PhoneMock(sample = widgetSample)
            AppWidgetHowTo(
                steps = steps,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 5.dp),
            )
        }
        AppGlass(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 29.dp),
            shape = RoundedCornerShape18dp,
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(
                    modifier = Modifier
                        .size(24.dp)
                        .drawIcon(painterResource(DesignRes.drawable.ic_gear_six)) { c.primaryMain },
                )
                BasicText(
                    text = stringResource(if (platform == PlatformValue.ANDROID) Res.string.widget_intro_doi_nen_mau_chu else Res.string.widget_intro_doi_co_chu),
                    color = { c.textBody },
                    style = BodySmall,
                )
            }
        }
    }
}
