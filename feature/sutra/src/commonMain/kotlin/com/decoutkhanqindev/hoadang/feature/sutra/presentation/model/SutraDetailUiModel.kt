package com.decoutkhanqindev.hoadang.feature.sutra.presentation.model

import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import kotlinx.datetime.LocalDate

data class SutraDetailUiModel(
    val sutraId: String,
    val categoryName: String,
    val title: String,
    val minutes: Int,
    val intro: String,
    val translator: String,
    val reviewer: String,
    val contentVersion: String,
    val contentDate: LocalDate?,
    val parts: List<String>,
)

fun Sutra.toDetailUiModel(categoryName: String, contentInfo: ContentInfo?) = SutraDetailUiModel(
    sutraId = id,
    categoryName = categoryName,
    title = title,
    minutes = minutes,
    intro = intro.trim(),
    translator = translator.trim(),
    reviewer = reviewedBy.trim(),
    contentVersion = contentInfo?.contentVersion.orEmpty(),
    contentDate = contentInfo?.updatedAt,
    parts = parts.map { it.title },
)
