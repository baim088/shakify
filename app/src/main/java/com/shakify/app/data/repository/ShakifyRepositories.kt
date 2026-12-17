package com.shakify.app.data.repository

import com.shakify.app.data.local.dao.BodyMeasurementDao
import com.shakify.app.data.local.dao.CustomerDao
import com.shakify.app.data.local.dao.InventoryDao
import com.shakify.app.data.local.dao.PaymentDao
import com.shakify.app.data.local.dao.ProductDao
import com.shakify.app.data.local.dao.StockLogDao
import com.shakify.app.data.local.dao.TransactionDao
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.BodyMeasurementEntity
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.local.entity.StockLogEntity
import kotlinx.coroutines.flow.Flow

class CatalogRepository(
    private val productDao: ProductDao
) {
    fun observeAllProducts(): Flow<List<ProductEntity>> = productDao.observeAll()
    fun observeActiveProducts(): Flow<List<ProductEntity>> = productDao.observeActive()
    fun observeActiveByCategory(category: ProductCategory): Flow<List<ProductEntity>> =
        productDao.observeActiveByCategory(category)

    suspend fun updateProduct(product: ProductEntity) = productDao.update(product)
}

class InventoryRepository(
    private val inventoryDao: InventoryDao,
    private val stockLogDao: StockLogDao
) {
    fun observeAllInventory(): Flow<List<InventoryItemEntity>> = inventoryDao.observeAll()
    fun observeRecentLogs(limit: Int = 50): Flow<List<StockLogEntity>> = stockLogDao.observeRecent(limit)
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

    fun observePaymentsByDateRange(startMillis: Long, endMillis: Long) =
        paymentDao.observeByDateRange(startMillis, endMillis)
}
