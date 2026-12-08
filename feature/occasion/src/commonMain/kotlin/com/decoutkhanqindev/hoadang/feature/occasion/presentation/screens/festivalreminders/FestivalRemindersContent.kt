package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.timeShort
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.reminder.OccasionToggleUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state.FestivalRemindersIntent
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state.FestivalRemindersState
import com.decoutkhanqindev.hoadang.feature.occasion.resources.Res
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_duong_lich
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_ghep_va
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_n_n_dip_dang_bat
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_ngay_am
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_nhac_dip_le
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_nhac_luc
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_nhac_tat_ca_dip_le
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_tiet
import com.decoutkhanqindev.hoadang.feature.occasion.resources.festival_reminders_truoc_n_ngay
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun FestivalRemindersContent(
    state: FestivalRemindersState,
    onIntent: (FestivalRemindersIntent) -> Unit,
    modifier: Modifier = Modifier,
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
        ) {
            AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
                AppSwitchRow(
                    title = stringResource(Res.string.festival_reminders_nhac_tat_ca_dip_le),
                    subtitle = stringResource(Res.string.festival_reminders_n_n_dip_dang_bat, state.enabledCount, state.totalCount),
                    icon = DesignRes.drawable.ic_hd_festival,
                    isChecked = state.isAllEnabled,
                    onCheckedChange = { onIntent(FestivalRemindersIntent.ToggleAll(it)) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                    hasDivider = false,
                )
            }
            BasicText(
                text = scheduleSummary(state.daysBefore, state.time),
                modifier = Modifier.padding(start = 4.dp, top = 10.dp, end = 4.dp),
                color = { c.textMuted },
                style = BodySmall,
            )
            if (state.items.isNotEmpty()) {
                AppGlass(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    shape = RoundedCornerShape20dp,
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
                        state.items.forEachIndexed { index, item ->
                            AppSwitchRow(
                                title = item.name,
                                subtitle = dateText(item),
                                isChecked = item.isEnabled,
                                onCheckedChange = { onIntent(FestivalRemindersIntent.ToggleOccasion(item.occasionId, it)) },
                                isEnabled = state.isAllEnabled,
                                hasDivider = index < state.items.lastIndex,
                            )
                        }
                    }
                }
            }
        }
        AppTopBar(
            title = stringResource(Res.string.festival_reminders_nhac_dip_le),
            onNavigateBack = { onIntent(FestivalRemindersIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
    }
}

@Composable
private fun dateText(item: OccasionToggleUiModel): String? = when {
    item.lunarDate != null ->
        stringResource(Res.string.festival_reminders_ngay_am, item.lunarDate).replaceFirstChar { it.uppercase() }
    item.solarTermName != null -> stringResource(Res.string.festival_reminders_tiet, item.solarTermName)
    item.solarDayMonth != null -> stringResource(Res.string.festival_reminders_duong_lich, item.solarDayMonth)
    else -> null
}

@Composable
private fun scheduleSummary(daysBefore: List<Int>, time: LocalTime): String {
    val days = daysBefore
        .map { stringResource(Res.string.festival_reminders_truoc_n_ngay, it) }
        .reduceOrNull { acc, day -> stringResource(Res.string.festival_reminders_ghep_va, acc, day) }
        .orEmpty()
    return stringResource(Res.string.festival_reminders_nhac_luc, days, timeShort(time))
}

@Preview(widthDp = 360, heightDp = 920)
@Composable
private fun FestivalRemindersContentPreview() {
    Theme(isDark = false) { FestivalRemindersContent(state = previewFestivalRemindersState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 920)
@Composable
private fun FestivalRemindersContentDarkPreview() {
    Theme(isDark = true) {
        FestivalRemindersContent(state = previewFestivalRemindersState().copy(isAllEnabled = false), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1600, fontScale = 2f)
@Composable
private fun FestivalRemindersContentLargeFontPreview() {
    Theme(isDark = false) { FestivalRemindersContent(state = previewFestivalRemindersState(), onIntent = {}) }
}

private fun previewFestivalRemindersState() = FestivalRemindersState(
    isAllEnabled = true,
    enabledCount = 5,
    totalCount = 7,
    items = listOf(
        OccasionToggleUiModel("tet", "Tết Nguyên Đán", "mùng 1 tháng Giêng", null, null, true),
        OccasionToggleUiModel("nguyen_tieu", "Tết Nguyên Tiêu", "15 tháng Giêng", null, null, true),
        OccasionToggleUiModel("thanh_minh", "Tết Thanh Minh", null, "Thanh minh", null, false),
        OccasionToggleUiModel("doan_ngo", "Tết Đoan Ngọ", "5 tháng 5", null, null, false),
        OccasionToggleUiModel("vu_lan", "Lễ Vu Lan", "15 tháng 7", null, null, true),
        OccasionToggleUiModel("ong_tao", "Tết ông Công ông Táo", "23 tháng Chạp", null, null, true),
        OccasionToggleUiModel("giao_thua", "Giao thừa", "30 tháng Chạp", null, null, true),
    ),
    daysBefore = listOf(7, 1),
    time = LocalTime(9, 0),
)
