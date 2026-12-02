package com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument

import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType

enum class InstrumentValue(val id: String, val soundIds: List<String>, val practiceType: PracticeType) {
    MO("mo", listOf("mo_small", "mo_large", "mo_bamboo"), PracticeType.MO),
    BELL("bell", listOf("bell_small", "bell_family", "bell_temple"), PracticeType.BELL),
    KHANH("khanh", listOf("khanh"), PracticeType.KHANH),
    ;

    companion object {
        fun of(id: String): InstrumentValue = entries.firstOrNull { it.id == id } ?: MO
    }
}
