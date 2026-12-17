package com.shakify.app.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import com.shakify.app.data.local.entity.PaymentEntity
import com.shakify.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

data class PaymentWithTransaction(
    @Embedded val payment: PaymentEntity,
    @Relation(
        parentColumn = "transaction_id",
        entityColumn = "id"
    )
    val transaction: TransactionEntity
)

@Dao
interface PaymentDao {

    @Query("SELECT * FROM payments WHERE transaction_id = :transactionId ORDER BY paid_at DESC")
    fun observeByTransaction(transactionId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE paid_at >= :startMillis AND paid_at <= :endMillis ORDER BY paid_at DESC")
    fun observeByDateRange(startMillis: Long, endMillis: Long): Flow<List<PaymentEntity>>

    @Transaction
    @Query("SELECT * FROM payments WHERE paid_at >= :startMillis AND paid_at <= :endMillis ORDER BY paid_at DESC")
    fun observeWithTransactionByDateRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<PaymentWithTransaction>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(payment: PaymentEntity): Long
}
