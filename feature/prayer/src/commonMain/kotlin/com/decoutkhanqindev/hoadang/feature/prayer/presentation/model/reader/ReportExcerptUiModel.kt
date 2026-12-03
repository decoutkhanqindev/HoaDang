package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader

data class ReportExcerptUiModel(
    val partTitle: String,
    val paragraphNumber: Int,
    val excerpt: String,
) {
    companion object {
        const val MAX_LENGTH = 160
        private const val ELLIPSIS = "…"

        fun of(partTitle: String, paragraphIndex: Int, paragraph: String) = ReportExcerptUiModel(
            partTitle = partTitle,
            paragraphNumber = paragraphIndex + 1,
            excerpt = if (paragraph.length <= MAX_LENGTH) {
                paragraph
            } else {
                ELLIPSIS + paragraph.takeLast(MAX_LENGTH - ELLIPSIS.length).trimStart()
            },
        )
    }
}
