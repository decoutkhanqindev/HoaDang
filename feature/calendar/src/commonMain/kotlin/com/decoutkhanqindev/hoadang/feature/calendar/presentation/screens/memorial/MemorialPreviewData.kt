package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.MemorialHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.ReminderSheetUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialPageState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialState
import kotlinx.datetime.LocalDate

object MemorialPreviewData {
    val reminderSheet = ReminderSheetUiModel(
        isVisible = true,
        daysBefore = 7,
        minuteOfDay = 540,
        isEveningEnabled = true,
        eveningMinuteOfDay = 1080,
        nextDate = LocalDate(2026, 12, 16),
    )

    fun pageState(daysLeft: Int = 8): MemorialState = MemorialState(
        isLoading = false,
        page = MemorialPageState(
            header = MemorialHeaderUiModel(
                deceasedId = 1,
                relation = RelationValue.PATERNAL_GRANDMOTHER,
                customRelation = null,
                fullName = "Nguyễn Thị Lan",
                photo = null,
                deathLunarFull = "8 tháng 11 năm Mậu Dần",
                deathSolarYear = 1998,
                kind = AnniversaryKindValue.REGULAR,
                yearNumber = 28,
                nextLunarText = "8 tháng 11",
                nextDateText = "Thứ Tư, 16/12/2026",
                daysLeft = daysLeft,
                reminderDays = 7,
                reminderTime = "9:00",
                isEveningEnabled = true,
                eveningTime = "18:00",
            ),
            prayerId = "van_khan_gio_thuong",
            offerings = listOf(
                OfferingItemUiModel(index = 0, text = "Hương, hoa, đèn nến", isChecked = true),
                OfferingItemUiModel(index = 1, text = "Mâm cơm cúng", isChecked = false),
                OfferingItemUiModel(index = 2, text = "Trầu cau, rượu, nước", isChecked = false),
                OfferingItemUiModel(index = 3, text = "Vàng mã (tuỳ gia đình)", isChecked = false),
                OfferingItemUiModel(index = -1, text = "Xôi gấc", isChecked = false, customId = 1L),
            ),
        ),
    )
}
