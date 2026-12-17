package com.shakify.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.shakify.app.data.local.entity.StockLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockLogDao {

    @Query("SELECT * FROM stock_logs WHERE inventory_item_id = :inventoryItemId ORDER BY created_at DESC")
    fun observeByInventoryItem(inventoryItemId: Long): Flow<List<StockLogEntity>>

    @Query("SELECT * FROM stock_logs ORDER BY created_at DESC LIMIT :limit")
    fun observeRecent(limit: Int = 50): Flow<List<StockLogEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(log: StockLogEntity): Long
}
