package com.shakify.app.di

import android.content.Context
import com.shakify.app.data.local.ShakifyDatabase
import com.shakify.app.data.repository.BackupRepository
import com.shakify.app.data.repository.BodyProgressRepository
import com.shakify.app.data.repository.CatalogRepository
import com.shakify.app.data.repository.CustomerRepository
import com.shakify.app.data.repository.InventoryRepository
import com.shakify.app.data.repository.OrderRepository
import com.shakify.app.data.repository.TransactionRepository

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: ShakifyDatabase = ShakifyDatabase.create(appContext)

    val catalogRepository: CatalogRepository by lazy {
        CatalogRepository(database.productDao())
    }

    val inventoryRepository: InventoryRepository by lazy {
        InventoryRepository(database)
    }

    val customerRepository: CustomerRepository by lazy {
        CustomerRepository(
            customerDao = database.customerDao(),
            bodyMeasurementDao = database.bodyMeasurementDao()
        )
    }

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(
            transactionDao = database.transactionDao(),
            paymentDao = database.paymentDao()
        )
    }

    val orderRepository: OrderRepository by lazy {
        OrderRepository(database)
    }

    val bodyProgressRepository: BodyProgressRepository by lazy {
        BodyProgressRepository(
            customerDao = database.customerDao(),
            transactionDao = database.transactionDao(),
            bodyMeasurementDao = database.bodyMeasurementDao()
        )
    }

    val backupRepository: BackupRepository by lazy {
        BackupRepository(
            context = appContext,
            database = database
        )
    }
}
