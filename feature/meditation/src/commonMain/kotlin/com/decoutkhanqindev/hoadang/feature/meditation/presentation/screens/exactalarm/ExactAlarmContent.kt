package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.timeShort
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppBadge
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_gear_six
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number26
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state.ExactAlarmIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state.ExactAlarmState
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_android_only
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_body
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_body_no_time
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_later
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_open_settings
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_step_allow
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_step_open
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_step_return
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_title
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun ExactAlarmContent(
    state: ExactAlarmState,
    onIntent: (ExactAlarmIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val nextAt = state.nextAt?.let { timeShort(it) }

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 400.dp,
                redSize = 150.dp,
                blueX = (-120).dp,
                blueY = 520.dp,
                blueSize = 210.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .windowInsetsPadding(WindowInsets.systemBars),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 68.dp, end = 16.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BellArt(nextAt = nextAt)
                AppBadge(
                    text = stringResource(Res.string.exact_alarm_android_only),
                    modifier = Modifier.padding(top = 10.dp),
                    tint = AppGlassTint.PRIMARY,
                )
                BasicText(
                    text = stringResource(Res.string.exact_alarm_title),
                    modifier = Modifier.padding(top = 12.dp),
                    color = { c.textPrimary },
                    style = HeadlineLarge.merge(textAlign = TextAlign.Center),
                )
                BasicText(
                    text = if (nextAt != null) {
                        stringResource(Res.string.exact_alarm_body, nextAt)
                    } else {
                        stringResource(Res.string.exact_alarm_body_no_time)
                    },
                    modifier = Modifier.padding(top = 8.dp),
                    color = { c.textBody },
                    style = BodyLarge.merge(textAlign = TextAlign.Center),
                )
                StepsCard(modifier = Modifier.padding(top = 18.dp))
            }
            AppPrimaryButton(
                text = stringResource(Res.string.exact_alarm_open_settings),
                onClick = { onIntent(ExactAlarmIntent.OpenExactAlarmSettings) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                icon = DesignRes.drawable.ic_gear_six,
            )
            AppTextButton(
                text = stringResource(Res.string.exact_alarm_later),
                onClick = { onIntent(ExactAlarmIntent.NavigateBack) },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 8.dp, bottom = 16.dp),
                color = c.textMuted,
            )
        }
        AppTopBar(
            title = "",
            onNavigateBack = { onIntent(ExactAlarmIntent.NavigateBack) },
        )
    }
}

@Composable
private fun BellArt(nextAt: String?) {
    val c = LocalAppColors.current

    Box(modifier = Modifier.size(150.dp, 120.dp)) {
        AppSeal(
            size = 96.dp,
            modifier = Modifier.offset(x = 10.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .size(44.dp)
                    .drawIcon(painterResource(DesignRes.drawable.ic_bell_ringing)) { c.accentRedDeep },
            )
        }
        if (nextAt != null) {
            AppGlass(
                modifier = Modifier.offset(x = 78.dp, y = 52.dp),
                shape = RoundedCornerShape14dp,
            ) {
                BasicText(
                    text = nextAt,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    color = { c.primaryDeep },
                    style = Number26,
                )
            }
        }
    }
}

@Composable
private fun StepsCard(modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    val steps = listOf(
        stringResource(Res.string.exact_alarm_step_open),
        stringResource(Res.string.exact_alarm_step_allow),
        stringResource(Res.string.exact_alarm_step_return),
    )

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape18dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            steps.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BasicText(
                        text = (index + 1).toString(),
                        color = { c.primaryMain },
                        style = Number26,
                    )
                    BasicText(
                        text = step,
                        modifier = Modifier.padding(top = 4.dp),
                        color = { c.textPrimary },
                        style = BodyMediumMedium,
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ExactAlarmContentPreview() {
    Theme(isDark = false) {
        ExactAlarmContent(state = ExactAlarmState(nextAt = LocalTime(10, 30)), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ExactAlarmContentDarkPreview() {
    Theme(isDark = true) {
        ExactAlarmContent(state = ExactAlarmState(nextAt = LocalTime(10, 30)), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun ExactAlarmContentLargeFontPreview() {
    Theme(isDark = false) {
        ExactAlarmContent(state = ExactAlarmState(nextAt = LocalTime(10, 30)), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ExactAlarmContentNoTimePreview() {
    Theme(isDark = false) {
        ExactAlarmContent(state = ExactAlarmState(), onIntent = {})
    }
}
