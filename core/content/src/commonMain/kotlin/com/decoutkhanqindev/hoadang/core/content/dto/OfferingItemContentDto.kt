package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class OfferingItemContentDto(
    val text: String,
    val note: String? = null
)
