package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository

class GetChantPhrasesUseCase(private val contentRepository: ContentRepository) {
    suspend operator fun invoke(): Result<List<ChantPhrase>> = suspendRunCatching { contentRepository.phrases() }
}
