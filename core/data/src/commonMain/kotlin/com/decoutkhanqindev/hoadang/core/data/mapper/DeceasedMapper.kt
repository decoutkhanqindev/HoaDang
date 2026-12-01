package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.database.entity.DeceasedEntity
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Relation

internal fun DeceasedEntity.toDomain(): Deceased = Deceased(
    id = id,
    fullName = fullName,
    relation = relation.toEnumOrNull<Relation>() ?: Relation.OTHER,
    customRelation = customRelation,
    deathDate = LunarDate(day = deathDay, month = deathMonth, year = deathYear, isLeapMonth = isDeathLeap),
    photoPath = photoPath,
    note = note,
    reminder = AnniversaryReminder(
        daysBefore = remindDaysBefore,
        time = remindMinuteOfDay.toLocalTime(),
        isEveningBeforeEnabled = isEveningBeforeEnabled,
        eveningTime = eveningMinuteOfDay.toLocalTime(),
    ),
)

internal fun Deceased.toEntity(createdAtMillis: Long, updatedAtMillis: Long): DeceasedEntity = DeceasedEntity(
    id = id,
    fullName = fullName,
    relation = relation.toStoredId(),
    customRelation = customRelation,
    deathDay = deathDate.day,
    deathMonth = deathDate.month,
    deathYear = deathDate.year,
    isDeathLeap = deathDate.isLeapMonth,
    photoPath = photoPath,
    note = note,
    remindDaysBefore = reminder.daysBefore,
    remindMinuteOfDay = reminder.time.toMinuteOfDay(),
    isEveningBeforeEnabled = reminder.isEveningBeforeEnabled,
    eveningMinuteOfDay = reminder.eveningTime.toMinuteOfDay(),
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
)
