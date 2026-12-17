package com.shakify.app.data.repository

import androidx.room.withTransaction
import com.shakify.app.data.local.ShakifyDatabase
import com.shakify.app.data.local.dao.BodyMeasurementDao
import com.shakify.app.data.local.dao.CustomerDao
import com.shakify.app.data.local.dao.PaymentDao
import com.shakify.app.data.local.dao.PaymentWithTransaction
import com.shakify.app.data.local.dao.ProductDao
import com.shakify.app.data.local.dao.TransactionDao
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.BodyMeasurementEntity
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.local.entity.StockLogEntity
import com.shakify.app.data.local.entity.StockLogType
import kotlinx.coroutines.flow.Flow

class CatalogRepository(
    private val productDao: ProductDao
) {
    fun observeAllProducts(): Flow<List<ProductEntity>> = productDao.observeAll()
    fun observeActiveProducts(): Flow<List<ProductEntity>> = productDao.observeActive()
    fun observeActiveByCategory(category: ProductCategory): Flow<List<ProductEntity>> =
        productDao.observeActiveByCategory(category)

    suspend fun updateProduct(product: ProductEntity) = productDao.update(product)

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

    suspend fun updateLowStockThreshold(item: InventoryItemEntity, newThreshold: Int) {
        inventoryDao.update(item.copy(lowStockThreshold = newThreshold.coerceAtLeast(0)))
    }
}

class CustomerRepository(
    private val customerDao: CustomerDao,
    private val bodyMeasurementDao: BodyMeasurementDao
) {
    fun observeAllCustomers(): Flow<List<CustomerEntity>> = customerDao.observeAll()
    fun searchCustomers(query: String): Flow<List<CustomerEntity>> = customerDao.searchByName(query)
    fun observeCustomer(id: Long): Flow<CustomerEntity?> = customerDao.observeById(id)
    fun observeMeasurements(customerId: Long): Flow<List<BodyMeasurementEntity>> =
        bodyMeasurementDao.observeByCustomer(customerId)

    suspend fun insertCustomer(customer: CustomerEntity): Long = customerDao.insert(customer)
    suspend fun updateCustomer(customer: CustomerEntity) = customerDao.update(customer)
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
