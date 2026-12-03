package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader

import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadableHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadablePartUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReportExcerptUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ResumeUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderMoreState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderTocState

internal object ReaderPreviewData {
    private val parts = (0 until 7).map { part ->
        ReadablePartUiModel(
            index = part,
            title = "Phần mẫu ${part + 1}",
            paragraphs = (1..4).map { "Đoạn mẫu $it của phần ${part + 1}: chữ giữ chỗ để xem cỡ chữ, giãn dòng và màu nền của trang đọc." },
        )
    }

    fun reading(
        background: AppReaderBackground = AppReaderBackground.LIGHT,
        fontStep: Int = 2,
    ) = ReaderState(
        isLoading = false,
        header = ReadableHeaderUiModel(title = "Bài mẫu", code = "MAU-05", contentVersion = "0.1.0"),
        parts = parts,
        position = ReadingPositionUiModel.partStart(4),
    ).let { it.copy(reader = it.reader.copy(background = background, fontStep = fontStep)) }

    fun resume() = reading().let {
        it.copy(reader = it.reader.copy(resume = ResumeUiModel(ReadingPositionUiModel.partStart(4), "Phần mẫu 5")))
    }

    fun settings() = reading().let { it.copy(reader = it.reader.copy(showSettingsSheet = true)) }

    fun toc() = reading().copy(toc = ReaderTocState(showToc = true))

    fun report() = reading().copy(
        more = ReaderMoreState(
            showReportSheet = true,
            reportExcerpt = ReportExcerptUiModel.of("Phần mẫu 5", 0, parts[4].paragraphs[0]),
        ),
    )
}
