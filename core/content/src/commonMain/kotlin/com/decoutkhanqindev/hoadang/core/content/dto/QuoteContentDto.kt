package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class QuoteContentDto(
    val id: String,
    val text: String,
    val source: String,
    val kind: String
)
