package com.decoutkhanqindev.hoadang.feature.today.presentation.model.today

import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote

data class QuoteUiModel(
    val text: String,
    val source: String,
)

fun DailyQuote.toUiModel(): QuoteUiModel = QuoteUiModel(text = text, source = source)
