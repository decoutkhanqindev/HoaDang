package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate

data class DeceasedFormArgs(
    val deceasedId: Long? = null,
    val prefill: LunarDate? = null,
)
