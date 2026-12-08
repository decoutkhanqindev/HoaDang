package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.time24
import com.decoutkhanqindev.hoadang.core.common.timeShort
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLogo
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_moon_full
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number44
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape26dp
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingReminderState
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_bat_nhac
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_cham_de_mo_van_khan
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_cham_vao_thong_bao
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_chieu_hom_truoc_luc
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_de_sau
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_dip_le_trong_nam
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_ghep_va
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_hoa_dang_luc
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_mai_la
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_may_se_hoi_quyen
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_mung_1
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_mung_1_va_ram
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_ngay_gio_ban_them
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_nhac_mung_1_ram_dip_le
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_ram
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_truoc_n_ngay
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_truoc_n_ngay_luc
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.reminders_intro_tung_kinh
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun RemindersStep(
    reminder: OnboardingReminderState,
    onEnable: () -> Unit,
    onPostpone: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    StepScaffold(
        stepNumber = 3,
        onSkip = onSkip,
        spot = LotusSpot(redX = 270.dp, redY = 470.dp, redSize = 150.dp, blueX = (-120).dp, blueY = 430.dp, blueSize = 180.dp),
        bottom = {
            AppPrimaryButton(
                text = stringResource(Res.string.reminders_intro_bat_nhac),
                onClick = onEnable,
                modifier = Modifier.fillMaxWidth(),
                icon = DesignRes.drawable.ic_bell_ringing,
                isLoading = reminder.isRequesting,
            )
            AppTextButton(
                text = stringResource(Res.string.reminders_intro_de_sau),
                onClick = onPostpone,
                modifier = Modifier.padding(top = 6.dp),
                color = c.textMuted,
            )
            BasicText(
                text = stringResource(Res.string.reminders_intro_may_se_hoi_quyen),
                color = { c.textMuted },
                style = LabelLarge.merge(textAlign = TextAlign.Center),
            )
        },
        modifier = modifier,
        title = stringResource(Res.string.reminders_intro_nhac_mung_1_ram_dip_le),
        subtitle = stringResource(Res.string.reminders_intro_cham_vao_thong_bao),
    ) {
        LockScreenPreview(reminder = reminder, modifier = Modifier.padding(top = 16.dp))
        AppGlass(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            shape = RoundedCornerShape20dp,
        ) {
            Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 2.dp)) {
                AppRow(
                    title = stringResource(Res.string.reminders_intro_mung_1_va_ram),
                    subtitle = stringResource(Res.string.reminders_intro_chieu_hom_truoc_luc, time24(reminder.moonDayTime)),
                    icon = DesignRes.drawable.ic_hd_moon_full,
                )
                AppRow(
                    title = stringResource(Res.string.reminders_intro_dip_le_trong_nam),
                    subtitle = daysBeforeText(reminder.occasionDaysBefore),
                    icon = DesignRes.drawable.ic_hd_festival,
                )
                AppRow(
                    title = stringResource(Res.string.reminders_intro_ngay_gio_ban_them),
                    subtitle = stringResource(
                        Res.string.reminders_intro_truoc_n_ngay_luc,
                        reminder.anniversaryDaysBefore,
                        timeShort(reminder.anniversaryTime),
                    ),
                    icon = DesignRes.drawable.ic_hd_portrait,
                    hasDivider = false,
                )
            }
        }
    }
}

@Composable
private fun LockScreenPreview(
    reminder: OnboardingReminderState,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val sample = reminder.sample
    val time = time24(reminder.moonDayTime)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape26dp)
            .background(Brush.verticalGradient(listOf(c.nightGlow, c.nightGround)))
            .clearAndSetSemantics {}
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(text = time, color = { c.nightText }, style = Number44)
        if (sample != null) {
            BasicText(
                text = sample.eveningDate,
                modifier = Modifier.padding(top = 2.dp),
                color = { c.nightText },
                style = BodySmallMedium,
            )
        }
        Box(modifier = Modifier.padding(top = 12.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape24dp)
                    .background(c.glassOpaque)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppLogo(size = 20.dp)
                    BasicText(
                        text = stringResource(Res.string.reminders_intro_hoa_dang_luc, time),
                        color = { c.textMuted },
                        style = BodySmall,
                    )
                }
                if (sample != null) {
                    val moonName = stringResource(if (sample.isFullMoon) Res.string.reminders_intro_ram else Res.string.reminders_intro_mung_1)
                    BasicText(
                        text = stringResource(Res.string.reminders_intro_mai_la, sample.moonDay, sample.moonWeekday),
                        modifier = Modifier.padding(top = 8.dp),
                        color = { c.textPrimary },
                        style = BodyMediumBold,
                    )
                    BasicText(
                        text = stringResource(Res.string.reminders_intro_cham_de_mo_van_khan, moonName),
                        modifier = Modifier.padding(top = 2.dp),
                        color = { c.textBody },
                        style = BodySmall,
                    )
                }
                BasicText(
                    text = stringResource(Res.string.reminders_intro_tung_kinh),
                    modifier = Modifier.padding(top = 10.dp),
                    color = { c.primaryMain },
                    style = BodyMediumMedium,
                )
            }
            if (reminder.isGranted == true) {
                AppSeal(
                    size = 48.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 10.dp),
                    isStamped = true,
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(22.dp)
                            .drawIcon(painterResource(DesignRes.drawable.ic_check)) { c.accentRed },
                    )
                }
            }
        }
    }
}

@Composable
private fun daysBeforeText(daysBefore: List<Int>): String {
    val parts = daysBefore.map { stringResource(Res.string.reminders_intro_truoc_n_ngay, it) }
    val joined = parts.reduceOrNull { acc, day -> stringResource(Res.string.reminders_intro_ghep_va, acc, day) }.orEmpty()
    return joined.replaceFirstChar { it.uppercase() }
}
