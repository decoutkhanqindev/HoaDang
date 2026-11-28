package com.decoutkhanqindev.hoadang.core.domain.usecase.sutra

import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import kotlinx.coroutines.flow.Flow

class ObserveSutraFavoritesUseCase(private val sutraRepository: SutraRepository) {
    operator fun invoke(): Flow<List<Sutra>> = sutraRepository.observeFavorites()
}
