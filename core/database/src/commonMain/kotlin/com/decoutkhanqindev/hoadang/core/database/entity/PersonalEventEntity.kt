package com.decoutkhanqindev.hoadang.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "personal_event")
data class PersonalEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    @ColumnInfo(name = "calendar_type")
    val calendarType: String,
    val day: Int,
    val month: Int,
    val year: Int,
    @ColumnInfo(name = "is_leap")
    val isLeap: Boolean,
    @ColumnInfo(name = "is_yearly")
    val isYearly: Boolean,
    @ColumnInfo(name = "remind_days_before")
    val remindDaysBefore: Int,
    @ColumnInfo(name = "remind_minute_of_day")
    val remindMinuteOfDay: Int,
    @ColumnInfo(name = "created_at")
    val createdAtMillis: Long,
)
