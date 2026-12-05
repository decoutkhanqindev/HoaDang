package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.datepicker.DatePickerUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerDateUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerParagraphUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReportExcerptUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderChromeState
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource

data class PrayerState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val header: PrayerHeaderUiModel? = null,
    val isFavorite: Boolean = false,
    val fill: PrayerFillState = PrayerFillState(),
    val position: ReadingPositionUiModel = ReadingPositionUiModel.START,
    val reader: ReaderChromeState = ReaderChromeState(),
    val more: PrayerMoreState = PrayerMoreState(),
)

data class PrayerFillState(
    val date: LocalDate? = null,
    val dateText: PrayerDateUiModel? = null,
    val paragraphs: List<PrayerParagraphUiModel> = emptyList(),
    val relationLabel: StringResource? = null,
    val showDevoteeCard: Boolean = false,
    val showDatePicker: Boolean = false,
    val picker: DatePickerUiModel = DatePickerUiModel(),
)

data class PrayerMoreState(
    val showMoreSheet: Boolean = false,
    val showReportSheet: Boolean = false,
    val reportNote: String = "",
    val reportExcerpt: ReportExcerptUiModel? = null,
)
