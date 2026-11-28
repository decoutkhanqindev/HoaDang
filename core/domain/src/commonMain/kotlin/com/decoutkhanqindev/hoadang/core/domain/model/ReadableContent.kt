package com.decoutkhanqindev.hoadang.core.domain.model

data class ReadableContent(
    val type: ContentType,
    val id: String,
    val title: String,
    val code: String,
    val contentVersion: String,
    val parts: List<SutraPart>,
)
