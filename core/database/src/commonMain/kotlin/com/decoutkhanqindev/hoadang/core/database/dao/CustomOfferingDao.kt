package com.decoutkhanqindev.hoadang.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.decoutkhanqindev.hoadang.core.database.entity.CustomOfferingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomOfferingDao {
    @Query("SELECT * FROM custom_offering WHERE occasion_key = :occasionKey ORDER BY id")
    fun observe(occasionKey: String): Flow<List<CustomOfferingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CustomOfferingEntity): Long

    @Query("DELETE FROM custom_offering WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM custom_offering WHERE occasion_key = :occasionKey ORDER BY id")
    suspend fun getByKey(occasionKey: String): List<CustomOfferingEntity>

    @Query("DELETE FROM custom_offering WHERE occasion_key = :occasionKey")
    suspend fun deleteByKey(occasionKey: String)

    @Query("SELECT * FROM custom_offering")
    suspend fun getAll(): List<CustomOfferingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CustomOfferingEntity>)

    @Query("DELETE FROM custom_offering")
    suspend fun deleteAll()
}
