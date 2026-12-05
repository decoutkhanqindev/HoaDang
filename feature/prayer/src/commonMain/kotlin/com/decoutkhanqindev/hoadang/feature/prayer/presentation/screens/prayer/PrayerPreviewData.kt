package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer

import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerBlockUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerDateUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerOfferingUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerParagraphUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ResumeUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerFillState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerState

internal object PrayerPreviewData {
    private val header = PrayerHeaderUiModel(
        prayerId = "mau",
        title = "Bài khấn mẫu",
        code = "MAU-01",
        categoryName = "Nhóm mẫu",
        whenToUse = "Chữ giữ chỗ cho mục dùng khi nào.",
        offerings = listOf(
            PrayerOfferingUiModel("Lễ vật mẫu 1", null),
            PrayerOfferingUiModel("Lễ vật mẫu 2", "Ghi chú mẫu"),
        ),
        contentVersion = "0.1.0",
    )

    private fun paragraphs(name: PrayerBlockUiModel) = listOf(
        PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Text("Đoạn mẫu 1: chữ giữ chỗ để xem cỡ chữ và giãn dòng."))),
        PrayerParagraphUiModel(
            listOf(
                PrayerBlockUiModel.Text("Đoạn mẫu 2, ngày "),
                PrayerBlockUiModel.Fill("rằm tháng Mười Một"),
                PrayerBlockUiModel.Text(", người khấn "),
                name,
                PrayerBlockUiModel.Text("."),
            ),
        ),
        PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Text("Đoạn mẫu 3: chữ giữ chỗ cho phần cuối của lời khấn."))),
    )

    fun filled(
        background: AppReaderBackground = AppReaderBackground.LIGHT,
        fontStep: Int = 2,
    ) = PrayerState(
        isLoading = false,
        header = header,
        fill = PrayerFillState(
            dateText = PrayerDateUiModel(solar = "23/12/2026", lunarDay = "rằm tháng Mười Một", lunarYear = "Bính Ngọ"),
            paragraphs = paragraphs(PrayerBlockUiModel.Fill("Nguyễn Văn A")),
        ),
    ).let { it.copy(reader = it.reader.copy(background = background, fontStep = fontStep)) }

    fun noDevotee() = filled().let {
        it.copy(fill = it.fill.copy(paragraphs = paragraphs(PrayerBlockUiModel.Missing), showDevoteeCard = true))
    }

    fun resume() = filled().let {
        it.copy(reader = it.reader.copy(resume = ResumeUiModel(ReadingPositionUiModel(0, 1, 0), header.title)))
    }
}
