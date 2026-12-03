package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadableHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadablePartUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReportExcerptUiModel

data class ReaderState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val header: ReadableHeaderUiModel? = null,
    val parts: List<ReadablePartUiModel> = emptyList(),
    val position: ReadingPositionUiModel = ReadingPositionUiModel.START,
    val reader: ReaderChromeState = ReaderChromeState(),
    val toc: ReaderTocState = ReaderTocState(),
    val more: ReaderMoreState = ReaderMoreState(),
)

data class ReaderTocState(
    val showToc: Boolean = false,
)

data class ReaderMoreState(
    val showMoreSheet: Boolean = false,
    val showReportSheet: Boolean = false,
    val reportNote: String = "",
    val reportExcerpt: ReportExcerptUiModel? = null,
)
