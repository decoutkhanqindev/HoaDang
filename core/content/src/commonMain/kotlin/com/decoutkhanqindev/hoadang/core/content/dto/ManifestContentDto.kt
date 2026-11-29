package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class ManifestContentDto(
    val schemaVersion: Int,
    val packVersion: Int,
    val contentVersion: String,
    val publishedAt: LocalDate,
    val minAppVersion: String,
    val files: List<ManifestFileContentDto>
)
