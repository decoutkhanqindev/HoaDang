package com.decoutkhanqindev.hoadang.core.domain.model

data class AnniversaryRules(
    val firstYear: Int,
    val finalYear: Int,
    val leapMonthRule: LeapMonthRule,
    val missingDay30Rule: MissingDay30Rule,
    val prayerIds: Map<AnniversaryKind, String>,
)

enum class LeapMonthRule { SAME_MONTH_REGULAR }

enum class MissingDay30Rule { USE_DAY_29 }
