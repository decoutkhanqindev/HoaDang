package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.InProgressSutra
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveInProgressUseCase(
    private val readingStateRepository: ReadingStateRepository,
    private val sutraRepository: SutraRepository,
) {
    operator fun invoke(): Flow<InProgressSutra?> = readingStateRepository.observeInProgress().map { state ->
        if (state == null || state.contentType != ContentType.SUTRA) {
            null
        } else {
            sutraRepository.get(state.contentId)?.let { InProgressSutra(it, state) }
        }
    }
}
