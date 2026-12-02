package com.decoutkhanqindev.hoadang.feature.practice.presentation.model.mala

import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase

data class PhraseOptionUiModel(
    val id: String,
    val text: String,
    val note: String?,
)

fun ChantPhrase.toPhraseOptionUiModel(): PhraseOptionUiModel = PhraseOptionUiModel(id = id, text = text, note = note)
