package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader

import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderBackground
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderLineSpacing

fun ReaderBackground.toAppBackground(): AppReaderBackground = when (this) {
    ReaderBackground.LIGHT -> AppReaderBackground.LIGHT
    ReaderBackground.IVORY -> AppReaderBackground.IVORY
    ReaderBackground.DARK -> AppReaderBackground.DARK
}

fun AppReaderBackground.toDomain(): ReaderBackground = when (this) {
    AppReaderBackground.LIGHT -> ReaderBackground.LIGHT
    AppReaderBackground.IVORY -> ReaderBackground.IVORY
    AppReaderBackground.DARK -> ReaderBackground.DARK
}

fun ReaderLineSpacing.toAppLineSpacing(): AppReaderLineSpacing = when (this) {
    ReaderLineSpacing.NORMAL -> AppReaderLineSpacing.NORMAL
    ReaderLineSpacing.WIDE -> AppReaderLineSpacing.WIDE
    ReaderLineSpacing.EXTRA_WIDE -> AppReaderLineSpacing.EXTRA_WIDE
}

fun AppReaderLineSpacing.toDomain(): ReaderLineSpacing = when (this) {
    AppReaderLineSpacing.NORMAL -> ReaderLineSpacing.NORMAL
    AppReaderLineSpacing.WIDE -> ReaderLineSpacing.WIDE
    AppReaderLineSpacing.EXTRA_WIDE -> ReaderLineSpacing.EXTRA_WIDE
}
