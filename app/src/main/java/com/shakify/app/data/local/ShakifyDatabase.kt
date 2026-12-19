package com.shakify.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.shakify.app.data.local.dao.BodyMeasurementDao
import com.shakify.app.data.local.dao.CustomerDao
import com.shakify.app.data.local.dao.InventoryDao
import com.shakify.app.data.local.dao.PaymentDao
import com.shakify.app.data.local.dao.ProductDao
import com.shakify.app.data.local.dao.StockLogDao
import com.shakify.app.data.local.dao.TransactionDao
import com.shakify.app.data.local.entity.BodyMeasurementEntity
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.PaymentEntity
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.local.entity.StockLogEntity
import com.shakify.app.data.local.entity.TransactionEntity
import com.shakify.app.data.local.entity.TransactionItemEntity

@Database(
    entities = [
        CustomerEntity::class,
        InventoryItemEntity::class,
        ProductEntity::class,
        TransactionEntity::class,
        TransactionItemEntity::class,
        PaymentEntity::class,
        StockLogEntity::class,
        BodyMeasurementEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ShakifyDatabase : RoomDatabase() {

    abstract fun customerDao(): CustomerDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun paymentDao(): PaymentDao
    abstract fun stockLogDao(): StockLogDao
    abstract fun bodyMeasurementDao(): BodyMeasurementDao

    companion object {
        const val DATABASE_NAME = "shakify.db"

        fun create(context: Context): ShakifyDatabase {
            val appContext = context.applicationContext
            return Room.databaseBuilder(
                appContext,
                ShakifyDatabase::class.java,
                DATABASE_NAME
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        DatabaseSeeder.seedIfEmpty(db, appContext)
                        DatabaseSeeder.ensureAddedCatalogDefaults(db)
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        DatabaseSeeder.seedIfEmpty(db, appContext)
                        DatabaseSeeder.ensureAddedCatalogDefaults(db)
                    }
                })
                .build()
        }
    }
}
