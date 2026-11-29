package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class CategoryContentDto(
    val id: String,
    val name: String,
    val iconKey: String
)
