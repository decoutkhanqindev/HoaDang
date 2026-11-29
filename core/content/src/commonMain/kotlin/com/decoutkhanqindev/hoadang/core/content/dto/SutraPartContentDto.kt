package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class SutraPartContentDto(
    val title: String,
    val text: String,
    val role: String? = null
)
