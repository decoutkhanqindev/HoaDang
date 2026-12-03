package com.decoutkhanqindev.hoadang.core.domain.model

data class ReaderSettings(
    val fontStep: Int = DEFAULT_FONT_STEP,
    val background: ReaderBackground = ReaderBackground.LIGHT,
    val lineSpacing: ReaderLineSpacing = ReaderLineSpacing.WIDE,
    val isKeepScreenOn: Boolean = true,
) {
    companion object {
        const val DEFAULT_FONT_STEP = 2
        const val MAX_FONT_STEP = 4
    }
}
