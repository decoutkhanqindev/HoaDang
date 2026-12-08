package com.decoutkhanqindev.hoadang.core.domain.model

data class CountdownTarget(val id: String, val kind: CountdownTargetKind, val title: String?)

enum class CountdownTargetKind { AUTO, MOON_DAY, DECEASED, OCCASION }
