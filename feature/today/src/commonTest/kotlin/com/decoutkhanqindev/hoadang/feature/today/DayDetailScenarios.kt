package com.decoutkhanqindev.hoadang.feature.today

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.DayDetailHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.HourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.PrayerShortcutUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.DayDetailContent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailState
import kotlinx.datetime.LocalDate

private fun detailState(isFull: Boolean) = DayDetailState(
    isLoading = false,
    date = LocalDate(2026, 12, 23),
    header = DayDetailHeaderUiModel(
        weekday = "Thứ Tư",
        isToday = false,
        day = 23,
        month = 12,
        year = 2026,
        lunarFull = "15 tháng 11 năm Bính Ngọ",
        dayCanChi = "Tân Mùi",
        monthCanChi = "Canh Tý",
        yearCanChi = "Bính Ngọ",
        solarTerm = "Đông chí",
        deityName = if (isFull) "Tư Mệnh" else null,
        isAuspiciousDay = true,
        officerName = if (isFull) "Định" else null,
    ),
    goodHours = listOf(HourUiModel(2, "Dần", "3–5 giờ")),
    goodFor = if (isFull) listOf("Cầu an, lễ chùa") else emptyList(),
    avoidFor = if (isFull) listOf("Đi xa") else emptyList(),
    goodStars = if (isFull) listOf("Thiên hỷ") else emptyList(),
    badStars = if (isFull) listOf("Hoang vu") else emptyList(),
    clashingAges = if (isFull) listOf("Nhâm Tuất") else emptyList(),
    prayerShortcut = PrayerShortcutUiModel("p_ram", isFullMoon = true),
)

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.detailShowsOnlyKnownBlocksScenario() {
    var isFull by mutableStateOf(true)
    setContent {
        Theme(motionLevel = MotionLevel.MINIMAL) {
            DayDetailContent(state = detailState(isFull), onIntent = {})
        }
    }

    onNodeWithText("Ngày hoàng đạo · Tư Mệnh").assertExists()
    onNodeWithText("Nên làm").assertExists()
    onNodeWithText("Nên tránh").assertExists()
    onNodeWithText("Sao tốt, sao xấu").assertExists()
    onNodeWithText("Tuổi xung với ngày").assertExists()
    onNodeWithText("Văn khấn rằm").performScrollTo().assertExists()

    isFull = false
    waitForIdle()

    onNodeWithText("Ngày hoàng đạo · Tư Mệnh").assertDoesNotExist()
    onNodeWithText("Nên làm").assertDoesNotExist()
    onNodeWithText("Sao tốt, sao xấu").assertDoesNotExist()
    onNodeWithText("Tuổi xung với ngày").assertDoesNotExist()
    onNodeWithText("Giờ hoàng đạo").assertExists()
    onNodeWithText("Tân Mùi").assertExists()
    onNodeWithText("Văn khấn rằm").performScrollTo().assertExists()
}
