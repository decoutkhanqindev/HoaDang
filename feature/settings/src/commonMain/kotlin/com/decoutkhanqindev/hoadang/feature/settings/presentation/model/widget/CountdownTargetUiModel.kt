package com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget

import com.decoutkhanqindev.hoadang.core.domain.model.CountdownTarget
import com.decoutkhanqindev.hoadang.core.domain.model.CountdownTargetKind

data class CountdownTargetUiModel(
    val id: String,
    val kind: CountdownTargetValue,
    val title: String?,
)

fun CountdownTarget.toUiModel() = CountdownTargetUiModel(
    id = id,
    kind = when (kind) {
        CountdownTargetKind.AUTO -> CountdownTargetValue.AUTO
        CountdownTargetKind.DECEASED -> CountdownTargetValue.DECEASED
        CountdownTargetKind.OCCASION -> CountdownTargetValue.OCCASION
        CountdownTargetKind.MOON_DAY -> CountdownTargetValue.MOON_DAY
    },
    title = title,
)
