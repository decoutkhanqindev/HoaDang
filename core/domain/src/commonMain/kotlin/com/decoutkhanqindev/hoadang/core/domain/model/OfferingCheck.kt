package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class OfferingCheck(val key: String, val instanceDate: LocalDate, val itemIndex: Int, val checkedAt: Instant)
