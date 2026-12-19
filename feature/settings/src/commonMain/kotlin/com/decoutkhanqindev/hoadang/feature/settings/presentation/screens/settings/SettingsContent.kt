package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppValueRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_book_open_text
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_blank
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_download_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_shield_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_text_aa
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_user
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ThemeModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_lon
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_rat_lon
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_vua
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_ban_noi_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_cai_dat
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_chua_nhap
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_chua_them_widget
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_chua_xuat_file
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_dien_san_vao_van_khan
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_du_lieu
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_gioi_thieu_gop_y
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_giao_dien_sang
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_giao_dien_theo_may
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_giao_dien_toi
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_gui_du_lieu_su_dung_an_danh
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_hien_thi
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_hien_thi_tom_tat
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_ho_tro
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_hoa_dang_phien_ban_n
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_khong_co_ten_so_dien_thoai_hay_vi
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_noi_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_quyen_rieng_tu
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_sao_luu_va_khoi_phuc
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_thong_bao
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_thong_bao_chuong
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_thong_bao_dang_tat
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_thong_bao_dang_tat_trong_cai_dat_may
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_thong_bao_dip_le
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_thong_bao_gio
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_thong_bao_mung_1_ram
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_thong_tin_tin_chu
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_ung_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_widget
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_widget_dang_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_widget_dem_nguoc
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_widget_ngay_ngang
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_widget_ngay_nho
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_widget_thang
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_xuat_file_lan_cuoi
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun SettingsContent(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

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
            SettingsGroup(label = stringResource(Res.string.settings_ung_dung)) {
                AppValueRow(
                    title = stringResource(Res.string.settings_hien_thi),
                    subtitle = displaySummary(state.fontLevel, state.themeMode),
                    icon = DesignRes.drawable.ic_text_aa,
                    onClick = { onIntent(SettingsIntent.NavigateToDisplaySettings) },
                )
                AppValueRow(
                    title = stringResource(Res.string.settings_thong_bao),
                    subtitle = notificationSummary(state),
                    icon = DesignRes.drawable.ic_bell_ringing,
                    onClick = { onIntent(SettingsIntent.NavigateToNotificationSettings) },
                )
                AppValueRow(
                    title = stringResource(Res.string.settings_widget),
                    subtitle = widgetSummary(state.widgetTypes),
                    icon = DesignRes.drawable.ic_calendar_blank,
                    onClick = { onIntent(SettingsIntent.NavigateToWidgetSettings) },
                    hasDivider = false,
                )
            }
            SettingsGroup(label = stringResource(Res.string.settings_dien_san_vao_van_khan)) {
                AppValueRow(
                    title = stringResource(Res.string.settings_thong_tin_tin_chu),
                    subtitle = state.devoteeName ?: stringResource(Res.string.settings_chua_nhap),
                    icon = DesignRes.drawable.ic_user,
                    onClick = { onIntent(SettingsIntent.NavigateToDevoteeInfo) },
                    hasDivider = false,
                )
            }
            SettingsGroup(label = stringResource(Res.string.settings_du_lieu)) {
                AppValueRow(
                    title = stringResource(Res.string.settings_sao_luu_va_khoi_phuc),
                    subtitle = state.lastExportedAt?.let { stringResource(Res.string.settings_xuat_file_lan_cuoi, solarDate(it)) }
                        ?: stringResource(Res.string.settings_chua_xuat_file),
                    icon = DesignRes.drawable.ic_download_simple,
                    onClick = { onIntent(SettingsIntent.NavigateToBackup) },
                )
                AppValueRow(
                    title = stringResource(Res.string.settings_noi_dung),
                    subtitle = contentSummary(state.contentVersion, state.contentDate),
                    icon = DesignRes.drawable.ic_book_open_text,
                    onClick = { onIntent(SettingsIntent.NavigateToContentInfo) },
                    hasDivider = false,
                )
            }
            SettingsGroup(label = stringResource(Res.string.settings_ho_tro)) {
                AppValueRow(
                    title = stringResource(Res.string.settings_gioi_thieu_gop_y),
                    icon = DesignRes.drawable.ic_info,
                    onClick = { onIntent(SettingsIntent.NavigateToAbout) },
                    hasDivider = false,
                )
            }
            SettingsGroup(label = stringResource(Res.string.settings_quyen_rieng_tu)) {
                AppSwitchRow(
                    title = stringResource(Res.string.settings_gui_du_lieu_su_dung_an_danh),
                    subtitle = stringResource(Res.string.settings_khong_co_ten_so_dien_thoai_hay_vi),
                    icon = DesignRes.drawable.ic_shield_check,
                    isChecked = state.isAnalyticsEnabled,
                    onCheckedChange = { onIntent(SettingsIntent.ToggleAnalytics(it)) },
                    hasDivider = false,
                )
            }
            BasicText(
                text = stringResource(Res.string.settings_hoa_dang_phien_ban_n, state.appVersion),
                modifier = Modifier.fillMaxWidth(),
                color = { c.textMuted },
                style = LabelLarge.copy(textAlign = TextAlign.Center),
            )
        }
        AppTopBar(
            title = stringResource(Res.string.settings_cai_dat),
            onNavigateBack = { onIntent(SettingsIntent.NavigateBack) },
            isScrolled = isScrolled,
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
private fun SettingsGroup(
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
private fun displaySummary(fontLevel: FontLevelValue, themeMode: ThemeModeValue): String {
    val font = when (fontLevel) {
        FontLevelValue.NORMAL -> Res.string.display_settings_vua
        FontLevelValue.LARGE -> Res.string.display_settings_lon
        FontLevelValue.XLARGE -> Res.string.display_settings_rat_lon
    }
    val theme = when (themeMode) {
        ThemeModeValue.LIGHT -> Res.string.settings_giao_dien_sang
        ThemeModeValue.DARK -> Res.string.settings_giao_dien_toi
        ThemeModeValue.SYSTEM -> Res.string.settings_giao_dien_theo_may
    }
    return stringResource(Res.string.settings_hien_thi_tom_tat, stringResource(font), stringResource(theme))
}

@Composable
private fun notificationSummary(state: SettingsState): String {
    if (state.isNotificationBlocked) return stringResource(Res.string.settings_thong_bao_dang_tat_trong_cai_dat_may)
    val parts = buildList<StringResource> {
        if (state.isMoonDaysEnabled) add(Res.string.settings_thong_bao_mung_1_ram)
        if (state.isOccasionsEnabled) add(Res.string.settings_thong_bao_dip_le)
        if (state.isAnniversariesEnabled) add(Res.string.settings_thong_bao_gio)
        if (state.isBellEnabled) add(Res.string.settings_thong_bao_chuong)
    }.map { stringResource(it) }
    if (parts.isEmpty()) return stringResource(Res.string.settings_thong_bao_dang_tat)
    return parts.joinToString(", ").replaceFirstChar { it.uppercase() }
}

@Composable
private fun widgetSummary(types: List<WidgetTypeValue>): String {
    if (types.isEmpty()) return stringResource(Res.string.settings_chua_them_widget)
    val names = types.map { type ->
        stringResource(
            when (type) {
                WidgetTypeValue.DAY_SMALL -> Res.string.settings_widget_ngay_nho
                WidgetTypeValue.DAY_WIDE -> Res.string.settings_widget_ngay_ngang
                WidgetTypeValue.MONTH -> Res.string.settings_widget_thang
                WidgetTypeValue.COUNTDOWN -> Res.string.settings_widget_dem_nguoc
            },
        )
    }
    return stringResource(Res.string.settings_widget_dang_dung, names.joinToString(", "))
}

@Composable
private fun contentSummary(version: String?, date: LocalDate?): String? =
    if (version != null && date != null) stringResource(Res.string.settings_ban_noi_dung, version, solarDate(date)) else null

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun SettingsContentPreview() {
    Theme(isDark = false) { SettingsContent(state = previewSettingsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun SettingsContentDarkPreview() {
    Theme(isDark = true) { SettingsContent(state = previewSettingsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 900, fontScale = 2f)
@Composable
private fun SettingsContentLargeFontPreview() {
    Theme(isDark = false) { SettingsContent(state = previewSettingsState(), onIntent = {}) }
}

private fun previewSettingsState() = SettingsState(
    fontLevel = FontLevelValue.LARGE,
    themeMode = ThemeModeValue.SYSTEM,
    isMoonDaysEnabled = true,
    isOccasionsEnabled = true,
    isAnniversariesEnabled = true,
    isBellEnabled = true,
    widgetTypes = listOf(WidgetTypeValue.DAY_WIDE),
    devoteeName = "Nguyễn Văn An",
    lastExportedAt = LocalDate(2026, 12, 1),
    contentVersion = "1.0.3",
    contentDate = LocalDate(2026, 12, 1),
    isAnalyticsEnabled = true,
    appVersion = "1.0.0",
)
