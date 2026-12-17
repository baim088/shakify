package com.shakify.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import org.json.JSONObject

object DatabaseSeeder {

    private const val SEED_ASSET_NAME = "seed_catalog.json"

    // Seed synchronously inside Room's callback transaction so the first query already sees the catalog.
    fun seedIfEmpty(db: SupportSQLiteDatabase, context: Context) {
        val countCursor = db.query("SELECT COUNT(*) FROM products")
        val existingCount = countCursor.use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
        if (existingCount > 0) return

        val jsonText = context.assets.open(SEED_ASSET_NAME).bufferedReader().use { it.readText() }
        val root = JSONObject(jsonText)
        val inventoryArray = root.getJSONArray("inventoryItems")
        val productArray = root.getJSONArray("products")

        db.beginTransaction()
        try {
            val inventoryKeyToId = mutableMapOf<String, Long>()
            for (i in 0 until inventoryArray.length()) {
                val item = inventoryArray.getJSONObject(i)
                val key = item.getString("key")
                val values = ContentValues().apply {
                    put("name", item.getString("name"))
                    put("sealed_qty", item.getInt("sealedQty"))
                    put("low_stock_threshold", item.getInt("lowStockThreshold"))
                    put("is_active", if (item.getBoolean("isActive")) 1 else 0)
                }
                val insertedId = db.insert("inventory_items", SQLiteDatabase.CONFLICT_REPLACE, values)
                inventoryKeyToId[key] = insertedId
            }

            for (i in 0 until productArray.length()) {
                val prod = productArray.getJSONObject(i)
                val invKey = if (prod.isNull("inventoryKey")) null else prod.getString("inventoryKey")
                val invId = invKey?.let { inventoryKeyToId[it] }
                val values = ContentValues().apply {
                    put("name", prod.getString("name"))
                    put("category", prod.getString("category"))
                    put("sub_group", prod.optString("subGroup", ""))
                    put("sku_code", prod.optString("skuCode", ""))
                    put("default_price", prod.getLong("defaultPrice"))
                    put("color_hex", prod.getString("colorHex"))
                    if (invId != null) {
                        put("inventory_item_id", invId)
                    } else {
                        putNull("inventory_item_id")
                    }
                    put("is_active", if (prod.getBoolean("isActive")) 1 else 0)
                }
                db.insert("products", SQLiteDatabase.CONFLICT_REPLACE, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
