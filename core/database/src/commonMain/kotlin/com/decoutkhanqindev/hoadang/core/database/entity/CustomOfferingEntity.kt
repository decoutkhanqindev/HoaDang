package com.decoutkhanqindev.hoadang.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "custom_offering",
    indices = [Index(value = ["occasion_key"])]
)
data class CustomOfferingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    @ColumnInfo(name = "occasion_key")
    val occasionKey: String,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "created_at")
    val createdAtMillis: Long,
)
