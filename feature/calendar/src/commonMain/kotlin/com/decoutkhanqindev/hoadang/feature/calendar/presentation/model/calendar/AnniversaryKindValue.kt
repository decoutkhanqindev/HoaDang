package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind

enum class AnniversaryKindValue { FIRST, FINAL, REGULAR }

fun AnniversaryKind.toAnniversaryKindValue(): AnniversaryKindValue = when (this) {
    AnniversaryKind.FIRST -> AnniversaryKindValue.FIRST
    AnniversaryKind.FINAL -> AnniversaryKindValue.FINAL
    AnniversaryKind.REGULAR -> AnniversaryKindValue.REGULAR
}
