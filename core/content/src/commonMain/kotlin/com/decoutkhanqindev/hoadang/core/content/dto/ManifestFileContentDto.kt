package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class ManifestFileContentDto(
    val name: String,
    val sha256: String
)
