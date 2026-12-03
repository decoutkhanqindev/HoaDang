package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader

import com.decoutkhanqindev.hoadang.core.domain.model.SutraPart

data class ReadablePartUiModel(
    val index: Int,
    val title: String,
    val paragraphs: List<String>,
)

fun SutraPart.toUiModel(index: Int) = ReadablePartUiModel(
    index = index,
    title = title,
    paragraphs = text.lines().map { it.trim() }.filter { it.isNotEmpty() },
)
