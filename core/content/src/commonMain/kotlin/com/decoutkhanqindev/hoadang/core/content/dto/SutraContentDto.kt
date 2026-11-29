package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class SutraContentDto(
    val id: String,
    val code: String,
    val title: String,
    val categoryId: String,
    val minutes: Int,
    val intro: String,
    val parts: List<SutraPartContentDto>,
    val translator: String,
    val source: String,
    val reviewedBy: String
)
