package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class OccasionRuleContentDto(
    val type: String,
    val month: Int? = null,
    val day: Int? = null,
    val term: String? = null
)
