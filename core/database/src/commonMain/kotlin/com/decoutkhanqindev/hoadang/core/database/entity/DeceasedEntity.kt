package com.decoutkhanqindev.hoadang.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "deceased", indices = [Index("death_month")])
data class DeceasedEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "full_name")
    val fullName: String,
    val relation: String,
    @ColumnInfo(name = "custom_relation")
    val customRelation: String?,
    @ColumnInfo(name = "death_day")
    val deathDay: Int,
    @ColumnInfo(name = "death_month")
    val deathMonth: Int,
    @ColumnInfo(name = "death_year")
    val deathYear: Int,
    @ColumnInfo(name = "death_is_leap")
    val isDeathLeap: Boolean,
    @ColumnInfo(name = "photo_path")
    val photoPath: String?,
    val note: String?,
    @ColumnInfo(name = "remind_days_before")
    val remindDaysBefore: Int,
    @ColumnInfo(name = "remind_minute_of_day")
    val remindMinuteOfDay: Int,
    @ColumnInfo(name = "evening_before_enabled")
    val isEveningBeforeEnabled: Boolean,
    @ColumnInfo(name = "evening_minute_of_day")
    val eveningMinuteOfDay: Int,
    @ColumnInfo(name = "created_at")
    val createdAtMillis: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAtMillis: Long,
)
