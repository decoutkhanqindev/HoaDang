package com.decoutkhanqindev.hoadang.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.decoutkhanqindev.hoadang.core.database.entity.OfferingCheckEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OfferingCheckDao {
    @Query("SELECT item_index FROM offering_check WHERE occasion_id = :occasionId AND instance_date = :instanceDate ORDER BY item_index")
    fun observeCheckedIndices(occasionId: String, instanceDate: String): Flow<List<Int>>

    @Query("SELECT * FROM offering_check WHERE occasion_id = :occasionId AND instance_date = :instanceDate AND item_index = :itemIndex")
    suspend fun get(occasionId: String, instanceDate: String, itemIndex: Int): OfferingCheckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: OfferingCheckEntity)

    @Query("DELETE FROM offering_check WHERE occasion_id = :occasionId AND instance_date = :instanceDate AND item_index = :itemIndex")
    suspend fun delete(occasionId: String, instanceDate: String, itemIndex: Int)

    @Query("SELECT * FROM offering_check WHERE occasion_id = :occasionId")
    suspend fun getByOccasion(occasionId: String): List<OfferingCheckEntity>

    @Query("DELETE FROM offering_check WHERE occasion_id = :occasionId")
    suspend fun deleteByOccasion(occasionId: String)

    @Query("DELETE FROM offering_check WHERE occasion_id = :occasionId AND item_index = :itemIndex")
    suspend fun deleteByItemIndex(occasionId: String, itemIndex: Int)

    @Query("DELETE FROM offering_check WHERE instance_date < :beforeDate")
    suspend fun deleteBefore(beforeDate: String)

    @Query("SELECT * FROM offering_check")
    suspend fun getAll(): List<OfferingCheckEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<OfferingCheckEntity>)

    @Query("DELETE FROM offering_check")
    suspend fun deleteAll()
}
