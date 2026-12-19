package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppOptionRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSliderRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetHowTo
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetCellRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetCountdownRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetDayRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetMonthRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRenderStyle
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.CountdownTargetUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.CountdownTargetValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextColorValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextSizeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetWideModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.components.WidgetPreview
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state.WidgetSettingsIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state.WidgetSettingsState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_android_buoc_1
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_android_buoc_2
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_android_buoc_3
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_cach_them_widget
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_cau_moi_ngay
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_chon_widget_de_chinh
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_co_chu
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_dem_nguoc
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_do_mo
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_dong_thu_hai
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_gio_dip_le_mung_1_sap_toi
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_gio_hoang_dao_option
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_gio_n
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_hien_dong_su_kien
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_iphone_buoc_1
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_iphone_buoc_2
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_iphone_buoc_3
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_kinh_mo
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_lon
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_mau_chu
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_moc_dem_nguoc
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_mung_1_hoac_ram
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_nen
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_ngay_ngang
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_ngay_nho
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_rat_lon
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_sang
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_thang
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_theo_may
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_toi
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_trang
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_trong_suot
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_viec_gan_nhat
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_vua
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_widget
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_xong
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun WidgetSettingsContent(
    state: WidgetSettingsState,
    onIntent: (WidgetSettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(redX = 260.dp, redY = 700.dp, redSize = 150.dp, blueX = (-120).dp, blueY = 860.dp, blueSize = 200.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(scrollState)
                .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp),
        ) {
            AppSectionLabel(text = stringResource(Res.string.widget_settings_chon_widget_de_chinh))
            WidgetTypeValue.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { type ->
                        AppChip(
                            text = stringResource(typeTitle(type)),
                            isSelected = state.type == type,
                            onClick = { onIntent(WidgetSettingsIntent.SelectWidgetType(type)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            WidgetPreview(
                type = state.type,
                render = state.preview,
                background = state.background,
                opacityPercent = state.opacityPercent,
                textColor = state.textColor,
                isIos = state.isIos,
                modifier = Modifier.padding(top = 12.dp),
            )
            if (!state.isIos) {
                SettingsSection(title = stringResource(Res.string.widget_settings_nen)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetBackgroundValue.entries.forEach { background ->
                            AppChip(
                                text = stringResource(backgroundTitle(background)),
                                isSelected = state.background == background,
                                onClick = { onIntent(WidgetSettingsIntent.SelectBackground(background)) },
                            )
                        }
                    }
                    AppSliderRow(
                        title = stringResource(Res.string.widget_settings_do_mo),
                        value = state.opacityPercent,
                        valueRange = 0..100,
                        onValueChange = { onIntent(WidgetSettingsIntent.ChangeOpacity(it)) },
                        modifier = Modifier.padding(top = 8.dp),
                        step = 5,
                    )
                }
            }
            if (!state.isIos) {
                SettingsSection(title = stringResource(Res.string.widget_settings_mau_chu)) {
                    AppSegmentedTabs(
                        options = WidgetTextColorValue.entries.map { stringResource(textColorTitle(it)) },
                        selectedIndex = state.textColor.ordinal,
                        onSelect = { onIntent(WidgetSettingsIntent.SelectTextColor(WidgetTextColorValue.entries[it])) },
                    )
                }
            }
            SettingsSection(title = stringResource(Res.string.widget_settings_co_chu)) {
                AppSegmentedTabs(
                    options = WidgetTextSizeValue.entries.map { stringResource(textSizeTitle(it)) },
                    selectedIndex = state.textSize.ordinal,
                    onSelect = { onIntent(WidgetSettingsIntent.SelectTextSize(WidgetTextSizeValue.entries[it])) },
                )
            }
            if (state.type == WidgetTypeValue.DAY_WIDE) {
                SettingsSection(title = stringResource(Res.string.widget_settings_dong_thu_hai)) {
                    AppSegmentedTabs(
                        options = listOf(
                            stringResource(Res.string.widget_settings_gio_hoang_dao_option),
                            stringResource(Res.string.widget_settings_cau_moi_ngay),
                        ),
                        selectedIndex = state.wideMode.ordinal,
                        onSelect = { onIntent(WidgetSettingsIntent.SelectWideMode(WidgetWideModeValue.entries[it])) },
                    )
                }
            }
            if (state.type == WidgetTypeValue.COUNTDOWN) {
                SettingsSection(title = stringResource(Res.string.widget_settings_moc_dem_nguoc)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.countdownTargets.forEach { target ->
                            AppOptionRow(
                                label = targetTitle(target),
                                isSelected = state.countdownTargetId == target.id,
                                onClick = { onIntent(WidgetSettingsIntent.SelectCountdownTarget(target.id)) },
                            )
                        }
                    }
                }
            } else {
                AppGlass(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    shape = RoundedCornerShape20dp,
                ) {
                    AppSwitchRow(
                        title = stringResource(Res.string.widget_settings_hien_dong_su_kien),
                        isChecked = state.isEventLineVisible,
                        onCheckedChange = { onIntent(WidgetSettingsIntent.ToggleEventLine(it)) },
                        modifier = Modifier.padding(horizontal = 17.dp, vertical = 2.dp),
                        subtitle = stringResource(Res.string.widget_settings_gio_dip_le_mung_1_sap_toi),
                        icon = DesignRes.drawable.ic_calendar_check,
                        hasDivider = false,
                    )
                }
            }
            AppTextButton(
                text = stringResource(Res.string.widget_settings_cach_them_widget),
                onClick = { onIntent(WidgetSettingsIntent.ShowHowTo) },
                modifier = Modifier
                    .padding(top = 12.dp)
                    .align(Alignment.CenterHorizontally),
                leadingIcon = DesignRes.drawable.ic_info,
            )
        }
        AppTopBar(
            title = stringResource(Res.string.widget_settings_widget),
            onNavigateBack = { onIntent(WidgetSettingsIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
        AppSheet(isVisible = state.showHowTo, onDismissRequest = { onIntent(WidgetSettingsIntent.DismissHowTo) }) {
            AppSheetHeader(
                title = stringResource(Res.string.widget_settings_cach_them_widget),
                actionLabel = stringResource(Res.string.widget_settings_xong),
                onAction = { onIntent(WidgetSettingsIntent.DismissHowTo) },
            )
            AppWidgetHowTo(
                steps = howToSteps(state.isIos),
                modifier = Modifier.padding(top = 8.dp),
            )
        }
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
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        AppSectionLabel(text = title)
        content()
    }
}

@Composable
private fun targetTitle(target: CountdownTargetUiModel): String = when (target.kind) {
    CountdownTargetValue.AUTO -> stringResource(Res.string.widget_settings_viec_gan_nhat)
    CountdownTargetValue.DECEASED -> stringResource(Res.string.widget_settings_gio_n, target.title.orEmpty())
    CountdownTargetValue.OCCASION -> target.title.orEmpty()
    CountdownTargetValue.MOON_DAY -> stringResource(Res.string.widget_settings_mung_1_hoac_ram)
}

@Composable
private fun howToSteps(isIos: Boolean): List<String> = if (isIos) {
    listOf(
        stringResource(Res.string.widget_settings_iphone_buoc_1),
        stringResource(Res.string.widget_settings_iphone_buoc_2),
        stringResource(Res.string.widget_settings_iphone_buoc_3),
    )
} else {
    listOf(
        stringResource(Res.string.widget_settings_android_buoc_1),
        stringResource(Res.string.widget_settings_android_buoc_2),
        stringResource(Res.string.widget_settings_android_buoc_3),
    )
}

private fun typeTitle(type: WidgetTypeValue): StringResource = when (type) {
    WidgetTypeValue.DAY_SMALL -> Res.string.widget_settings_ngay_nho
    WidgetTypeValue.DAY_WIDE -> Res.string.widget_settings_ngay_ngang
    WidgetTypeValue.MONTH -> Res.string.widget_settings_thang
    WidgetTypeValue.COUNTDOWN -> Res.string.widget_settings_dem_nguoc
}

private fun backgroundTitle(background: WidgetBackgroundValue): StringResource = when (background) {
    WidgetBackgroundValue.TRANSPARENT -> Res.string.widget_settings_trong_suot
    WidgetBackgroundValue.GLASS -> Res.string.widget_settings_kinh_mo
    WidgetBackgroundValue.WHITE -> Res.string.widget_settings_trang
    WidgetBackgroundValue.DARK -> Res.string.widget_settings_toi
}

private fun textColorTitle(value: WidgetTextColorValue): StringResource = when (value) {
    WidgetTextColorValue.LIGHT -> Res.string.widget_settings_sang
    WidgetTextColorValue.DARK -> Res.string.widget_settings_toi
    WidgetTextColorValue.SYSTEM -> Res.string.widget_settings_theo_may
}

private fun textSizeTitle(value: WidgetTextSizeValue): StringResource = when (value) {
    WidgetTextSizeValue.NORMAL -> Res.string.widget_settings_vua
    WidgetTextSizeValue.LARGE -> Res.string.widget_settings_lon
    WidgetTextSizeValue.XLARGE -> Res.string.widget_settings_rat_lon
}

@Preview(widthDp = 360, heightDp = 1060)
@Composable
private fun WidgetSettingsContentPreview() {
    Theme(isDark = false) { WidgetSettingsContent(state = WidgetSettingsState(preview = previewRender()), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1060)
@Composable
private fun WidgetSettingsContentIosPreview() {
    Theme(isDark = false) { WidgetSettingsContent(state = WidgetSettingsState(preview = previewRender(), isIos = true), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1060)
@Composable
private fun WidgetSettingsContentIosDarkPreview() {
    Theme(isDark = true) { WidgetSettingsContent(state = WidgetSettingsState(preview = previewRender(), isIos = true), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1060)
@Composable
private fun WidgetSettingsContentCountdownDarkPreview() {
    Theme(isDark = true) {
        WidgetSettingsContent(
            state = WidgetSettingsState(
                type = WidgetTypeValue.COUNTDOWN,
                preview = previewRender(),
                countdownTargetId = "auto",
                countdownTargets = listOf(
                    CountdownTargetUiModel("auto", CountdownTargetValue.AUTO, null),
                    CountdownTargetUiModel("deceased:1", CountdownTargetValue.DECEASED, "Bà nội"),
                    CountdownTargetUiModel("moon_day", CountdownTargetValue.MOON_DAY, null),
                ),
            ),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 1800, fontScale = 2f)
@Composable
private fun WidgetSettingsContentLargeFontPreview() {
    Theme(isDark = false) { WidgetSettingsContent(state = WidgetSettingsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1060)
@Composable
private fun WidgetSettingsContentMonthPreview() {
    Theme(isDark = false) {
        WidgetSettingsContent(state = WidgetSettingsState(type = WidgetTypeValue.MONTH, preview = previewRender()), onIntent = {})
    }
}

private fun previewRender() = WidgetRender(
    style = WidgetRenderStyle(
        background = "glass",
        opacity = 0.6f,
        textColor = "system",
        textScale = 1.15f,
        isEventLineVisible = true,
        isQuoteLine = false,
    ),
    day = WidgetDayRender(
        weekday = "Thứ Ba",
        solarDay = "8",
        month = 12,
        year = 2026,
        lunarDate = "30 tháng 10",
        lunarDayMonth = "30/10",
        yearCanChi = "Bính Ngọ",
        dayCanChi = "Bính Thìn",
        goodHours = listOf("Dần", "Thìn", "Tỵ", "Thân", "Dậu", "Hợi"),
        quote = null,
        eventLine = "Ngày mai · Mùng 1",
    ),
    month = WidgetMonthRender(
        month = 12,
        year = 2026,
        lunarMonths = "10–11",
        yearCanChi = "Bính Ngọ",
        weeks = 5,
        cells = (0 until 35).map { index ->
            val day = index - 0
            WidgetCellRender(
                solarDay = if (day in 1..31) day.toString() else "",
                lunarDay = ((day + 22) % 30 + 1).toString(),
                isInMonth = day in 1..31,
                isToday = day == 8,
                isMoonDay = day == 9 || day == 23,
                hasMark = day == 16,
                hasAnniversary = day == 16,
            )
        },
    ),
    countdown = WidgetCountdownRender(kind = WidgetRender.COUNTDOWN_MEMORIAL, title = "Giỗ bà nội", daysLeft = 8, lunarDate = "8/11", solarDate = "Thứ Tư 16/12"),
)

