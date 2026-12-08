package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetHowTo
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_gear_six
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number26
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number44
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number12
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape12dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape26dp
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.PlatformValue
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_android_buoc_1
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_android_buoc_2
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_android_buoc_3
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
    preview: MiniLeafUiModel?,
    platform: PlatformValue,
    onSelectPlatform: (PlatformValue) -> Unit,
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
            modifier = Modifier.padding(top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PhonePreview(preview = preview)
            AppWidgetHowTo(
                selectedIndex = platform.ordinal,
                onSelect = { onSelectPlatform(PlatformValue.entries[it]) },
                steps = steps,
                modifier = Modifier.weight(1f),
            )
        }
        AppGlass(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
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
                    text = stringResource(Res.string.widget_intro_doi_nen_mau_chu),
                    color = { c.textBody },
                    style = BodySmall,
                )
            }
        }
    }
}

@Composable
private fun PhonePreview(
    preview: MiniLeafUiModel?,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(
        modifier = modifier
            .width(160.dp)
            .height(320.dp)
            .clip(RoundedCornerShape26dp)
            .background(Brush.verticalGradient(listOf(c.nightGlow, c.nightGround)))
            .border(6.dp, c.nightGround, RoundedCornerShape26dp)
            .clearAndSetSemantics {}
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (preview != null) {
            MiniWidget(modifier = Modifier.fillMaxWidth()) {
                BasicText(text = preview.weekday, color = { c.textMuted }, style = Number12)
                BasicText(text = preview.solarDay, color = { c.primaryDeep }, style = Number44)
                BasicText(text = preview.lunarDate, color = { c.accentRedDeep }, style = BodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniWidget(modifier = Modifier.weight(1f)) {
                    BasicText(text = preview.solarDay, color = { c.primaryDeep }, style = Number26)
                    BasicText(text = preview.monthYear, color = { c.textMuted }, style = Number12)
                }
                MiniWidget(modifier = Modifier.weight(1f)) {
                    BasicText(text = preview.lunarYear, color = { c.textMuted }, style = Number12)
                    BasicText(text = preview.lunarDate, color = { c.accentRedDeep }, style = BodySmall)
                }
            }
        }
    }
}

@Composable
private fun MiniWidget(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppGlass(modifier = modifier, shape = RoundedCornerShape12dp) {
        Column(modifier = Modifier.padding(8.dp), content = content)
    }
}
