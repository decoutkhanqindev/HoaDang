package com.decoutkhanqindev.hoadang.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity

@Entity(
    tableName = "offering_check",
    primaryKeys = ["occasion_id", "instance_date", "item_index"]
)
data class OfferingCheckEntity(
    @ColumnInfo(name = "occasion_id")
    val occasionId: String,
    @ColumnInfo(name = "instance_date")
    val instanceDate: String,
    @ColumnInfo(name = "item_index")
    val itemIndex: Int,
    @ColumnInfo(name = "checked_at")
    val checkedAtMillis: Long,
)
