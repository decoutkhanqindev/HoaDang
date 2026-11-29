package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class AlmanacContentDto(
    val version: Int,
    val goodHoursByDayChi: Map<String, List<String>>
)
