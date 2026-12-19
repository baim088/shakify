package com.shakify.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    @ColumnInfo(name = "sealed_qty")
    val sealedQty: Int = 0,
    @ColumnInfo(name = "low_stock_threshold")
    val lowStockThreshold: Int = 1,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true
)
