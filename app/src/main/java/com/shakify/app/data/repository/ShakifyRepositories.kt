package com.shakify.app.data.repository

import androidx.room.withTransaction
import com.shakify.app.data.local.ShakifyDatabase
import com.shakify.app.data.local.dao.CustomerDao
import com.shakify.app.data.local.dao.PaymentDao
import com.shakify.app.data.local.dao.PaymentWithTransaction
import com.shakify.app.data.local.dao.ProductDao
import com.shakify.app.data.local.dao.TransactionDao
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.local.entity.StockLogEntity
import com.shakify.app.data.local.entity.StockLogType
import kotlinx.coroutines.flow.Flow

class CatalogRepository(
    private val productDao: ProductDao
) {
    fun observeAllProducts(): Flow<List<ProductEntity>> = productDao.observeAll()
    fun observeActiveProducts(): Flow<List<ProductEntity>> = productDao.observeActive()

    suspend fun updateProductPrice(productId: Long, newPrice: Long) {
        productDao.updateDefaultPrice(productId, newPrice.coerceAtLeast(0L))
    }

    suspend fun updateProductActive(productId: Long, isActive: Boolean) {
        productDao.updateActiveStatus(productId, isActive)
    }
}

class InventoryRepository(
    private val database: ShakifyDatabase
) {
    private val inventoryDao = database.inventoryDao()
    private val stockLogDao = database.stockLogDao()

    fun observeAllInventory(): Flow<List<InventoryItemEntity>> = inventoryDao.observeAll()
    fun observeRecentLogs(limit: Int = 50): Flow<List<StockLogEntity>> = stockLogDao.observeRecent(limit)

    suspend fun recordStockChange(
        inventoryItemId: Long,
        type: StockLogType,
        qtyDelta: Int,
        note: String
    ) {
        require(qtyDelta != 0) { "Jumlah perubahan stok tidak boleh 0." }
        val now = System.currentTimeMillis()
        database.withTransaction {
            val current = inventoryDao.getById(inventoryItemId)
                ?: throw IllegalStateException("Item stok tidak ditemukan.")
            if (qtyDelta < 0 && current.sealedQty <= 0) {
                throw IllegalStateException("Stok segel ${current.name} sudah 0.")
            }
            inventoryDao.adjustSealedQty(inventoryItemId, qtyDelta)
            stockLogDao.insert(
                StockLogEntity(
                    inventoryItemId = inventoryItemId,
                    type = type,
                    qtyDelta = qtyDelta,
                    createdAt = now,
                    note = note.trim()
                )
            )
        }
    }
}

class CustomerRepository(
    private val customerDao: CustomerDao
) {
    fun observeAllCustomers(): Flow<List<CustomerEntity>> = customerDao.observeAll()
}

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val paymentDao: PaymentDao
) {
    fun observeActiveServingQueue(): Flow<List<TransactionWithDetails>> =
        transactionDao.observeActiveServingQueue()

    fun observeByDateRange(startMillis: Long, endMillis: Long): Flow<List<TransactionWithDetails>> =
        transactionDao.observeByDateRange(startMillis, endMillis)

    fun observeUnpaidOrPartial(): Flow<List<TransactionWithDetails>> =
        transactionDao.observeUnpaidOrPartial()

    fun observeUnpaidCustomerCount(): Flow<Int> =
        transactionDao.observeUnpaidCustomerCount()

    fun observePaymentsWithTransactionByDateRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<PaymentWithTransaction>> =
        paymentDao.observeWithTransactionByDateRange(startMillis, endMillis)
}
