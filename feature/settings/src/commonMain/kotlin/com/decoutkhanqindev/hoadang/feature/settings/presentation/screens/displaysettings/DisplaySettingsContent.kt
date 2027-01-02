package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFontLevelOption
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMiniLeaf
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.touchOutset
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.InterestValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ReaderBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state.DisplaySettingsIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state.DisplaySettingsState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_aa
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_ca_hai
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_co_chu
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_doi_thu_tu_the_sap_toi_va_loi_tat
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_hien_thi
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_lich_va_le
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_lon
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_man_hom_nay_uu_tien
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_nam_n
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_nen_man_doc
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_nga
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_rat_lon
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_rung
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_rung_khi_cham
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_sang
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_tat_thi_ca_app_khong_rung
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_theo_co_chu_cua_may_cong_them_muc
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_toi
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_tu_tap
import com.decoutkhanqindev.hoadang.feature.settings.resources.display_settings_vua
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DisplaySettingsContent(
    state: DisplaySettingsState,
    onIntent: (DisplaySettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            FontLevelSection(
                fontLevel = state.fontLevel,
                preview = state.preview,
                onSelect = { onIntent(DisplaySettingsIntent.SelectFontLevel(it)) },
            )
            Column {
                AppSectionLabel(text = stringResource(Res.string.display_settings_nen_man_doc), startPadding = 0.dp)
                Row(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .touchOutset(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReaderBackgroundValue.entries.forEach { background ->
                        AppChip(
                            text = stringResource(background.title),
                            isSelected = state.readerBackground == background,
                            onClick = { onIntent(DisplaySettingsIntent.SelectReaderBackground(background)) },
                            modifier = Modifier.width(100.dp),
                        )
                    }
                }
            }
            InterestSection(
                interest = state.interest,
                onSelect = { onIntent(DisplaySettingsIntent.SelectInterest(it)) },
            )
            HapticSection(
                isHapticEnabled = state.isHapticEnabled,
                onToggle = { onIntent(DisplaySettingsIntent.ToggleHaptic(it)) },
            )
        }
        AppTopBar(
            title = stringResource(Res.string.display_settings_hien_thi),
            onNavigateBack = { onIntent(DisplaySettingsIntent.NavigateBack) },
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
private fun FontLevelSection(
    fontLevel: FontLevelValue,
    preview: MiniLeafUiModel?,
    onSelect: (FontLevelValue) -> Unit,
) {
    val c = LocalAppColors.current

    Column {
        AppSectionLabel(text = stringResource(Res.string.display_settings_co_chu), startPadding = 0.dp)
        if (preview != null) {
            AppMiniLeaf(
                weekday = preview.weekday,
                monthYear = preview.monthYear,
                solarDay = preview.solarDay,
                lunarDate = preview.lunarDate,
                lunarYear = stringResource(Res.string.display_settings_nam_n, preview.lunarYear),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 3.dp, bottom = 15.dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FontLevelValue.entries.forEach { level ->
                AppFontLevelOption(
                    sample = stringResource(Res.string.display_settings_aa),
                    sampleStyle = level.sampleStyle,
                    label = stringResource(level.title),
                    isSelected = fontLevel == level,
                    onClick = { onSelect(level) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        BasicText(
            text = stringResource(Res.string.display_settings_theo_co_chu_cua_may_cong_them_muc),
            modifier = Modifier.padding(top = 9.dp),
            color = { c.textMuted },
            style = BodySmall,
        )
    }
}

@Composable
private fun InterestSection(
    interest: InterestValue,
    onSelect: (InterestValue) -> Unit,
) {
    val c = LocalAppColors.current

    Column {
        AppSectionLabel(text = stringResource(Res.string.display_settings_man_hom_nay_uu_tien), startPadding = 0.dp)
        FlowRow(
            modifier = Modifier
                .padding(top = 2.dp)
                .touchOutset(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InterestValue.entries.forEach { value ->
                AppChip(
                    text = stringResource(value.title),
                    isSelected = interest == value,
                    onClick = { onSelect(value) },
                )
            }
        }
        BasicText(
            text = stringResource(Res.string.display_settings_doi_thu_tu_the_sap_toi_va_loi_tat),
            modifier = Modifier.padding(top = 8.dp),
            color = { c.textMuted },
            style = BodySmall,
        )
    }
}

@Composable
private fun HapticSection(
    isHapticEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Column {
        AppSectionLabel(text = stringResource(Res.string.display_settings_rung), startPadding = 0.dp)
        AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
            AppSwitchRow(
                title = stringResource(Res.string.display_settings_rung_khi_cham),
                subtitle = stringResource(Res.string.display_settings_tat_thi_ca_app_khong_rung),
                isChecked = isHapticEnabled,
                onCheckedChange = onToggle,
                modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp),
                hasDivider = false,
            )
        }
    }
}

private val FontLevelValue.title: StringResource
    get() = when (this) {
        FontLevelValue.NORMAL -> Res.string.display_settings_vua
        FontLevelValue.LARGE -> Res.string.display_settings_lon
        FontLevelValue.XLARGE -> Res.string.display_settings_rat_lon
    }

private val FontLevelValue.sampleStyle: TextStyle
    @Composable get() = when (this) {
        FontLevelValue.NORMAL -> HeadlineMedium
        FontLevelValue.LARGE -> DisplayMedium
        FontLevelValue.XLARGE -> DisplayLarge
    }

private val ReaderBackgroundValue.title: StringResource
    get() = when (this) {
        ReaderBackgroundValue.LIGHT -> Res.string.display_settings_sang
        ReaderBackgroundValue.IVORY -> Res.string.display_settings_nga
        ReaderBackgroundValue.DARK -> Res.string.display_settings_toi
    }

private val InterestValue.title: StringResource
    get() = when (this) {
        InterestValue.CALENDAR -> Res.string.display_settings_lich_va_le
        InterestValue.PRACTICE -> Res.string.display_settings_tu_tap
        InterestValue.BOTH -> Res.string.display_settings_ca_hai
    }

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun DisplaySettingsContentPreview() {
    Theme { DisplaySettingsContent(state = previewDisplaySettingsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun DisplaySettingsContentLargeFontPreview() {
    Theme { DisplaySettingsContent(state = previewDisplaySettingsState(), onIntent = {}) }
}

private fun previewDisplaySettingsState() = DisplaySettingsState(
    fontLevel = FontLevelValue.LARGE,
    readerBackground = ReaderBackgroundValue.LIGHT,
    interest = InterestValue.BOTH,
    preview = MiniLeafUiModel(
        weekday = "THỨ BA",
        monthYear = "12 · 2026",
        solarDay = "8",
        lunarDate = "30 tháng 10",
        lunarYear = "Bính Ngọ",
    ),
)
