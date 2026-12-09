package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.data.backup.CustomOfferingBackupDto
import com.decoutkhanqindev.hoadang.core.data.backup.DeceasedBackupDto
import com.decoutkhanqindev.hoadang.core.data.backup.OfferingCheckBackupDto
import com.decoutkhanqindev.hoadang.core.data.backup.PersonalEventBackupDto
import com.decoutkhanqindev.hoadang.core.data.backup.PracticeSessionBackupDto
import com.decoutkhanqindev.hoadang.core.data.backup.ReadingStateBackupDto
import com.decoutkhanqindev.hoadang.core.database.entity.CustomOfferingEntity
import com.decoutkhanqindev.hoadang.core.database.entity.DeceasedEntity
import com.decoutkhanqindev.hoadang.core.database.entity.OfferingCheckEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PersonalEventEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PracticeSessionEntity
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity

internal fun DeceasedEntity.toBackupDto(): DeceasedBackupDto = DeceasedBackupDto(
    id = id,
    fullName = fullName,
    relation = relation,
    customRelation = customRelation,
    deathDay = deathDay,
    deathMonth = deathMonth,
    deathYear = deathYear,
    isDeathLeap = isDeathLeap,
    photoPath = photoPath,
    note = note,
    remindDaysBefore = remindDaysBefore,
    remindMinuteOfDay = remindMinuteOfDay,
    isEveningBeforeEnabled = isEveningBeforeEnabled,
    eveningMinuteOfDay = eveningMinuteOfDay,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
)

internal fun DeceasedBackupDto.toEntity(): DeceasedEntity = DeceasedEntity(
    id = id,
    fullName = fullName,
    relation = relation,
    customRelation = customRelation,
    deathDay = deathDay,
    deathMonth = deathMonth,
    deathYear = deathYear,
    isDeathLeap = isDeathLeap,
    photoPath = photoPath,
    note = note,
    remindDaysBefore = remindDaysBefore,
    remindMinuteOfDay = remindMinuteOfDay,
    isEveningBeforeEnabled = isEveningBeforeEnabled,
    eveningMinuteOfDay = eveningMinuteOfDay,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
)

internal fun PersonalEventEntity.toBackupDto(): PersonalEventBackupDto = PersonalEventBackupDto(
    id = id,
    title = title,
    calendarType = calendarType,
    day = day,
    month = month,
    year = year,
    isLeap = isLeap,
    isYearly = isYearly,
    remindDaysBefore = remindDaysBefore,
    remindMinuteOfDay = remindMinuteOfDay,
    createdAtMillis = createdAtMillis,
)

internal fun PersonalEventBackupDto.toEntity(): PersonalEventEntity = PersonalEventEntity(
    id = id,
    title = title,
    calendarType = calendarType,
    day = day,
    month = month,
    year = year,
    isLeap = isLeap,
    isYearly = isYearly,
    remindDaysBefore = remindDaysBefore,
    remindMinuteOfDay = remindMinuteOfDay,
    createdAtMillis = createdAtMillis,
)

internal fun OfferingCheckEntity.toBackupDto(): OfferingCheckBackupDto =
    OfferingCheckBackupDto(occasionId, instanceDate, itemIndex, checkedAtMillis)

internal fun OfferingCheckBackupDto.toEntity(): OfferingCheckEntity =
    OfferingCheckEntity(occasionId, instanceDate, itemIndex, checkedAtMillis)

internal fun ReadingStateEntity.toBackupDto(): ReadingStateBackupDto =
    ReadingStateBackupDto(contentType, contentId, partIndex, charOffset, isFavorite, lastOpenedAtMillis)

internal fun ReadingStateBackupDto.toEntity(): ReadingStateEntity =
    ReadingStateEntity(contentType, contentId, partIndex, charOffset, isFavorite, lastOpenedAtMillis)

internal fun PracticeSessionEntity.toBackupDto(): PracticeSessionBackupDto =
    PracticeSessionBackupDto(id, type, startedAtMillis, durationSeconds, count)

internal fun PracticeSessionBackupDto.toEntity(): PracticeSessionEntity =
    PracticeSessionEntity(id, type, startedAtMillis, durationSeconds, count)

internal fun CustomOfferingEntity.toBackupDto(): CustomOfferingBackupDto =
    CustomOfferingBackupDto(id, occasionKey, text, createdAtMillis)

internal fun CustomOfferingBackupDto.toEntity(): CustomOfferingEntity =
    CustomOfferingEntity(id, occasionKey, text, createdAtMillis)
