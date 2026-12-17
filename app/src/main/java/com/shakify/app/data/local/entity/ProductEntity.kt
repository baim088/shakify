package com.shakify.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["inventory_item_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["inventory_item_id"]),
        Index(value = ["category"])
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: ProductCategory,
    @ColumnInfo(name = "sub_group")
    val subGroup: String = "",
    @ColumnInfo(name = "sku_code")
    val skuCode: String = "",
    @ColumnInfo(name = "default_price")
    val defaultPrice: Long = 0L,
    @ColumnInfo(name = "color_hex")
    val colorHex: String = "#2E7D32",
    @ColumnInfo(name = "inventory_item_id")
    val inventoryItemId: Long? = null,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true
)
