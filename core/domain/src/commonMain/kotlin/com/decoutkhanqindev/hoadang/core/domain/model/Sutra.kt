package com.decoutkhanqindev.hoadang.core.domain.model

data class Sutra(
    val id: String,
    val code: String,
    val title: String,
    val categoryId: String,
    val minutes: Int,
    val intro: String,
    val parts: List<SutraPart>,
    val translator: String,
    val source: String,
    val reviewedBy: String,
)
