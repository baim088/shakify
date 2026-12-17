package com.shakify.app.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.TransactionEntity
import com.shakify.app.data.local.entity.TransactionItemEntity
import kotlinx.coroutines.flow.Flow

data class TransactionWithDetails(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "customer_id",
        entityColumn = "id"
    )
    val customer: CustomerEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "transaction_id"
    )
    val items: List<TransactionItemEntity>
)

@Dao
interface TransactionDao {

    @Transaction
    @Query("SELECT * FROM transactions WHERE date >= :startMillis AND date <= :endMillis ORDER BY date DESC")
    fun observeByDateRange(startMillis: Long, endMillis: Long): Flow<List<TransactionWithDetails>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE is_serving_done = 0 AND order_type != 'RETAIL_ONLY' ORDER BY date ASC")
    fun observeActiveServingQueue(): Flow<List<TransactionWithDetails>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE payment_status IN ('UNPAID', 'PARTIAL') ORDER BY date ASC")
    fun observeUnpaidOrPartial(): Flow<List<TransactionWithDetails>>

    @Query("SELECT COUNT(DISTINCT customer_id) FROM transactions WHERE payment_status IN ('UNPAID', 'PARTIAL')")
    fun observeUnpaidCustomerCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM transactions WHERE customer_id = :customerId ORDER BY date DESC")
    fun observeByCustomer(customerId: Long): Flow<List<TransactionWithDetails>>

    @Query(
        "SELECT * FROM transactions WHERE customer_id = :customerId " +
            "AND payment_status IN ('UNPAID', 'PARTIAL') ORDER BY date ASC"
    )
    suspend fun getUnpaidByCustomerFifo(customerId: Long): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItems(items: List<TransactionItemEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query(
        "UPDATE transactions SET serve_aloe = :serveAloe, serve_tea = :serveTea, " +
            "serve_shake = :serveShake, is_serving_done = :isServingDone WHERE id = :id"
    )
    suspend fun updateServingStages(
        id: Long,
        serveAloe: Boolean,
        serveTea: Boolean,
        serveShake: Boolean,
        isServingDone: Boolean
    )

    @Query(
        "UPDATE transactions SET paid_amount = :paidAmount, payment_status = :paymentStatus WHERE id = :id"
    )
    suspend fun updatePaymentStatus(
        id: Long,
        paidAmount: Long,
        paymentStatus: com.shakify.app.data.local.entity.PaymentStatus
    )

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
