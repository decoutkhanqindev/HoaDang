package com.decoutkhanqindev.hoadang.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "practice_session", indices = [Index("started_at")])
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String,
    @ColumnInfo(name = "started_at")
    val startedAtMillis: Long,
    @ColumnInfo(name = "duration_seconds")
    val durationSeconds: Int,
    val count: Int,
)
