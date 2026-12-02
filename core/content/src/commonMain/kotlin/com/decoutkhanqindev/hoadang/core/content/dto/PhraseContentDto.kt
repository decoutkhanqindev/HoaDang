package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class PhraseContentDto(
    val id: String,
    val text: String,
    val note: String? = null,
)
