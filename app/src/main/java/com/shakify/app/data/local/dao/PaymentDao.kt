package com.shakify.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.shakify.app.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Query("SELECT * FROM payments WHERE transaction_id = :transactionId ORDER BY paid_at DESC")
    fun observeByTransaction(transactionId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE paid_at >= :startMillis AND paid_at <= :endMillis ORDER BY paid_at DESC")
    fun observeByDateRange(startMillis: Long, endMillis: Long): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(payment: PaymentEntity): Long
}
