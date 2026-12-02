package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import androidx.compose.runtime.Composable
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_final
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_first
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_regular
import org.jetbrains.compose.resources.stringResource

enum class AnniversaryKindValue { FIRST, FINAL, REGULAR }

fun AnniversaryKind.toAnniversaryKindValue(): AnniversaryKindValue = when (this) {
    AnniversaryKind.FIRST -> AnniversaryKindValue.FIRST
    AnniversaryKind.FINAL -> AnniversaryKindValue.FINAL
    AnniversaryKind.REGULAR -> AnniversaryKindValue.REGULAR
}

@Composable
fun anniversaryKindLine(kind: AnniversaryKindValue, yearNumber: Int): String = when (kind) {
    AnniversaryKindValue.FIRST -> stringResource(Res.string.calendar_memorial_first)
    AnniversaryKindValue.FINAL -> stringResource(Res.string.calendar_memorial_final)
    AnniversaryKindValue.REGULAR -> stringResource(Res.string.calendar_memorial_regular, yearNumber)
}
