package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class AlmanacDeityContentDto(val name: String, val isAuspicious: Boolean)

@Serializable
data class AlmanacOfficerContentDto(val name: String, val goodFor: List<String>, val avoidFor: List<String>)

@Serializable
data class AlmanacMansionContentDto(val name: String, val isGood: Boolean)

@Serializable
data class AlmanacContentDto(
    val version: Int,
    val goodHoursByDayChi: Map<String, List<String>>,
    val firstDeityDayChiByMonthChi: Map<String, String> = emptyMap(),
    val deities: List<AlmanacDeityContentDto> = emptyList(),
    val officers: List<AlmanacOfficerContentDto> = emptyList(),
    val mansionStartDate: String? = null,
    val mansions: List<AlmanacMansionContentDto> = emptyList(),
    val clashingCansByDayCan: Map<String, List<String>> = emptyMap(),
)
