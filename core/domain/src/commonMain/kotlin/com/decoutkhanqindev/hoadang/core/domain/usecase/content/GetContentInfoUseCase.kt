package com.decoutkhanqindev.hoadang.core.domain.usecase.content

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository

class GetContentInfoUseCase(private val contentRepository: ContentRepository) {
    suspend operator fun invoke(): Result<ContentInfo> = suspendRunCatching { contentRepository.info() }
}
