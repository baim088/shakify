package com.shakify.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["customer_id"]),
        Index(value = ["date"]),
        Index(value = ["payment_status"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "customer_id")
    val customerId: Long,
    @ColumnInfo(name = "order_type")
    val orderType: OrderType,
    val date: Long,
    @ColumnInfo(name = "total_amount")
    val totalAmount: Long,
    @ColumnInfo(name = "paid_amount")
    val paidAmount: Long = 0L,
    @ColumnInfo(name = "payment_status")
    val paymentStatus: PaymentStatus = PaymentStatus.UNPAID,
    @ColumnInfo(name = "serve_aloe")
    val serveAloe: Boolean = false,
    @ColumnInfo(name = "serve_tea")
    val serveTea: Boolean = false,
    @ColumnInfo(name = "serve_shake")
    val serveShake: Boolean = false,
    @ColumnInfo(name = "is_serving_done")
    val isServingDone: Boolean = false
)
