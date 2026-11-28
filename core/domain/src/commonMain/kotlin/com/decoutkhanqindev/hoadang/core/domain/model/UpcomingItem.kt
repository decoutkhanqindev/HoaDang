package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class UpcomingItem(
    val kind: UpcomingKind,
    val date: LocalDate,
    val title: String,
    val subtitle: String,
    val targetId: String?,
)
