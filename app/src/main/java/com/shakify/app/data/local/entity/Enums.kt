package com.shakify.app.data.local.entity

enum class ProductCategory {
    SERVING_MAIN,
    SERVING_ADDON,
    RETAIL_UNIT
}

enum class OrderType {
    DINE_IN,
    TAKE_AWAY,
    RETAIL_ONLY
}

enum class PaymentStatus {
    PAID,
    PARTIAL,
    UNPAID
}

enum class PaymentMethod {
    CASH,
    TRANSFER
}

enum class StockLogType {
    RESTOCK,
    OPEN_CAN,
    RETAIL_SALE,
    ADJUST
}
