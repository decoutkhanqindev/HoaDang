package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.time24
import com.decoutkhanqindev.hoadang.core.common.timeShort
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTimeSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppValueRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_clock
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_moon_full
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_sun_horizon
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.notification.NotificationSheetValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.NotificationSettingsViewModel.Companion.TIME_STEP_MINUTES
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.components.WindowRangeSheet
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_bat_lai_de_nhan_nhac
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_chinh_o_tab_tu_tap
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_chuong_chanh_niem
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_chuong_chanh_niem_nhom
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_dang_tat
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_dang_tat_trong_cai_dat_may
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_dip_dang_bat
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_dip_le
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_dip_le_trong_nam
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_ghep_va
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_gio
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_gio_nhac_hom_truoc
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_khoang_gio
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_khung_gio
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_mo_cai_dat
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_moi_n_phut
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_mung_1_va_ram
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_n_dip_dang_bat
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_n_ngay
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_nhac_mung_1_va_ram
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_nhac_ngay_gio
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_tab_tu_tap
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_them_6_gio_sang
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_thong_bao
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_tung_ngay_gio_co_gio_nhac_rieng
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_xong
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun NotificationSettingsContent(
    state: NotificationSettingsState,
    onIntent: (NotificationSettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val moonRowsAlpha = animateFloatAsState(
        targetValue = if (state.isMoonDaysEnabled) 1f else 0.6f,
        animationSpec = motionSpec(
            level = LocalMotionLevel.current,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "MoonRowsAlpha",
    )

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 120.dp,
                redSize = 160.dp,
                blueX = (-120).dp,
                blueY = 790.dp,
                blueSize = 200.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(scrollState)
                .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (state.isNotificationOff) {
                PermissionCard(onClick = { onIntent(NotificationSettingsIntent.EnableNotifications) })
            }
            NotificationGroup(label = stringResource(Res.string.notification_settings_mung_1_va_ram)) {
                AppSwitchRow(
                    title = stringResource(Res.string.notification_settings_nhac_mung_1_va_ram),
                    icon = DesignRes.drawable.ic_hd_moon_full,
                    isChecked = state.isMoonDaysEnabled,
                    onCheckedChange = { onIntent(NotificationSettingsIntent.ToggleMoonDays(it)) },
                )
                AppValueRow(
                    title = stringResource(Res.string.notification_settings_gio_nhac_hom_truoc),
                    icon = DesignRes.drawable.ic_clock,
                    value = time24(state.moonDayTime),
                    onClick = { onIntent(NotificationSettingsIntent.ShowTimeSheet(NotificationSheetValue.MOON_DAY_TIME)) },
                    modifier = Modifier.graphicsLayer {
                        alpha = moonRowsAlpha.value
                    },
                )
                AppSwitchRow(
                    title = stringResource(Res.string.notification_settings_them_6_gio_sang),
                    icon = DesignRes.drawable.ic_sun_horizon,
                    isChecked = state.isMoonDayMorningEnabled,
                    onCheckedChange = { onIntent(NotificationSettingsIntent.ToggleMoonDayMorning(it)) },
                    isEnabled = state.isMoonDaysEnabled,
                    hasDivider = false,
                )
            }
            NotificationGroup(label = stringResource(Res.string.notification_settings_dip_le)) {
                AppValueRow(
                    title = stringResource(Res.string.notification_settings_dip_le_trong_nam),
                    subtitle = occasionSummary(state),
                    icon = DesignRes.drawable.ic_hd_festival,
                    onClick = { onIntent(NotificationSettingsIntent.NavigateToFestivalReminders) },
                    hasDivider = false,
                )
            }
            NotificationGroup(label = stringResource(Res.string.notification_settings_gio)) {
                AppSwitchRow(
                    title = stringResource(Res.string.notification_settings_nhac_ngay_gio),
                    subtitle = stringResource(Res.string.notification_settings_tung_ngay_gio_co_gio_nhac_rieng),
                    icon = DesignRes.drawable.ic_hd_portrait,
                    isChecked = state.isAnniversariesEnabled,
                    onCheckedChange = { onIntent(NotificationSettingsIntent.ToggleAnniversaries(it)) },
                    hasDivider = false,
                )
            }
            NotificationGroup(label = stringResource(Res.string.notification_settings_chuong_chanh_niem_nhom)) {
                AppSwitchRow(
                    title = stringResource(Res.string.notification_settings_chuong_chanh_niem),
                    subtitle = stringResource(Res.string.notification_settings_moi_n_phut, state.bellIntervalMinutes),
                    icon = DesignRes.drawable.ic_hd_bell,
                    isChecked = state.isBellEnabled,
                    onCheckedChange = { onIntent(NotificationSettingsIntent.ToggleMindfulness(it)) },
                )
                AppValueRow(
                    title = stringResource(Res.string.notification_settings_khung_gio),
                    icon = DesignRes.drawable.ic_clock,
                    value = stringResource(
                        Res.string.notification_settings_khoang_gio,
                        timeShort(state.windowStart),
                        timeShort(state.windowEnd),
                    ),
                    onClick = { onIntent(NotificationSettingsIntent.ShowTimeSheet(NotificationSheetValue.WINDOW)) },
                    hasDivider = false,
                )
            }
            BellFooter(onOpen = { onIntent(NotificationSettingsIntent.NavigateToMindfulnessBell) })
        }
        AppTopBar(
            title = stringResource(Res.string.notification_settings_thong_bao),
            onNavigateBack = { onIntent(NotificationSettingsIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
        AppTimeSheet(
            isVisible = state.sheet == NotificationSheetValue.MOON_DAY_TIME,
            title = stringResource(Res.string.notification_settings_gio_nhac_hom_truoc),
            actionLabel = stringResource(Res.string.notification_settings_xong),
            minuteOfDay = state.draftStartMinuteOfDay,
            onChange = { onIntent(NotificationSettingsIntent.ChangeDraftStartTime(it)) },
            onConfirm = { onIntent(NotificationSettingsIntent.ConfirmTimeSheet) },
            onDismiss = { onIntent(NotificationSettingsIntent.DismissTimeSheet) },
            minuteStep = TIME_STEP_MINUTES,
        )
        WindowRangeSheet(
            isVisible = state.sheet == NotificationSheetValue.WINDOW,
            startMinuteOfDay = state.draftStartMinuteOfDay,
            endMinuteOfDay = state.draftEndMinuteOfDay,
            onStartChange = { onIntent(NotificationSettingsIntent.ChangeDraftStartTime(it)) },
            onEndChange = { onIntent(NotificationSettingsIntent.ChangeDraftEndTime(it)) },
            onConfirm = { onIntent(NotificationSettingsIntent.ConfirmTimeSheet) },
            onDismiss = { onIntent(NotificationSettingsIntent.DismissTimeSheet) },
        )
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
        )
    }
}

@Composable
private fun NotificationGroup(
    label: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column {
        AppSectionLabel(text = label)
        AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp), content = content)
        }
    }
}

@Composable
private fun PermissionCard(onClick: () -> Unit) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape18dp,
        tint = AppGlassTint.RED,
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 6.dp, end = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(
                modifier = Modifier
                    .size(24.dp)
                    .drawIcon(painterResource(DesignRes.drawable.ic_bell_ringing)) { c.accentRed },
            )
            Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                BasicText(
                    text = stringResource(Res.string.notification_settings_dang_tat_trong_cai_dat_may),
                    color = { c.textPrimary },
                    style = BodyMediumBold,
                )
                BasicText(
                    text = stringResource(Res.string.notification_settings_bat_lai_de_nhan_nhac),
                    color = { c.textBody },
                    style = BodySmall,
                )
            }
            AppTextButton(text = stringResource(Res.string.notification_settings_mo_cai_dat), onClick = onClick)
        }
    }
}

@Composable
private fun BellFooter(onOpen: () -> Unit) {
    val c = LocalAppColors.current
    val link = stringResource(Res.string.notification_settings_tab_tu_tap)
    val full = stringResource(Res.string.notification_settings_chinh_o_tab_tu_tap, link)
    val start = full.indexOf(link)
    val text = buildAnnotatedString {
        if (start < 0) {
            append(full)
        } else {
            append(full.substring(0, start))
            withLink(
                LinkAnnotation.Clickable(
                    tag = "mindfulness_bell",
                    styles = TextLinkStyles(SpanStyle(color = c.primaryMain, fontWeight = FontWeight.SemiBold)),
                    linkInteractionListener = { onOpen() },
                ),
            ) { append(link) }
            append(full.substring(start + link.length))
        }
    }

    BasicText(
        text = text,
        modifier = Modifier.padding(horizontal = 2.dp),
        color = { c.textMuted },
        style = BodySmall,
    )
}

@Composable
private fun occasionSummary(state: NotificationSettingsState): String {
    if (!state.isOccasionsEnabled) return stringResource(Res.string.notification_settings_dang_tat)
    val days = state.occasionDaysBefore.map { stringResource(Res.string.notification_settings_n_ngay, it) }
    val joined = days.reduceOrNull { acc, day -> stringResource(Res.string.notification_settings_ghep_va, acc, day) }
        ?: return stringResource(Res.string.notification_settings_n_dip_dang_bat, state.enabledOccasionCount)
    return stringResource(Res.string.notification_settings_dip_dang_bat, state.enabledOccasionCount, joined)
}

@Preview(widthDp = 360, heightDp = 960)
@Composable
private fun NotificationSettingsContentPreview() {
    Theme(isDark = false) { NotificationSettingsContent(state = previewNotificationState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 960)
@Composable
private fun NotificationSettingsContentDarkPreview() {
    Theme(isDark = true) {
        NotificationSettingsContent(state = previewNotificationState().copy(isNotificationOff = false), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun NotificationSettingsContentLargeFontPreview() {
    Theme(isDark = false) { NotificationSettingsContent(state = previewNotificationState(), onIntent = {}) }
}

private fun previewNotificationState() = NotificationSettingsState(
    isNotificationOff = true,
    isMoonDaysEnabled = true,
    moonDayTime = LocalTime(18, 0),
    isMoonDayMorningEnabled = false,
    isOccasionsEnabled = true,
    enabledOccasionCount = 8,
    occasionDaysBefore = listOf(7, 1),
    isAnniversariesEnabled = true,
    isBellEnabled = true,
    bellIntervalMinutes = 30,
    windowStart = LocalTime(7, 0),
    windowEnd = LocalTime(21, 0),
)
