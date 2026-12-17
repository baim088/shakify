package com.shakify.app.data.repository

import androidx.room.withTransaction
import com.shakify.app.data.local.ShakifyDatabase
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.OrderType
import com.shakify.app.data.local.entity.PaymentEntity
import com.shakify.app.data.local.entity.PaymentMethod
import com.shakify.app.data.local.entity.PaymentStatus
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.local.entity.StockLogEntity
import com.shakify.app.data.local.entity.StockLogType
import com.shakify.app.data.local.entity.TransactionEntity
import com.shakify.app.data.local.entity.TransactionItemEntity
import kotlinx.coroutines.flow.Flow

data class OrderDraftLine(
    val product: ProductEntity,
    val qty: Int,
    val unitPrice: Long,
    val variantNote: String = ""
)

enum class OrderPaymentOption {
    CASH,
    TRANSFER,
    KASBON
}

class OrderRepository(
    private val database: ShakifyDatabase
) {
    private val transactionDao = database.transactionDao()
    private val paymentDao = database.paymentDao()
    private val inventoryDao = database.inventoryDao()
    private val stockLogDao = database.stockLogDao()
    private val customerDao = database.customerDao()
    private val productDao = database.productDao()

    fun observeTodayTransactions(startMillis: Long, endMillis: Long): Flow<List<TransactionWithDetails>> =
        transactionDao.observeByDateRange(startMillis, endMillis)

    fun observeTodayPayments(startMillis: Long, endMillis: Long): Flow<List<PaymentEntity>> =
        paymentDao.observeByDateRange(startMillis, endMillis)

    suspend fun createQuickCustomer(
        name: String,
        phone: String,
        favoriteNote: String
    ): Long {
        val trimmedName = name.trim()
        require(trimmedName.isNotEmpty()) { "Nama pelanggan tidak boleh kosong." }
        return customerDao.insert(
            CustomerEntity(
                name = trimmedName,
                phone = phone.trim(),
                favoriteNote = favoriteNote.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateProductDefaultPrice(productId: Long, newPrice: Long) {
        productDao.updateDefaultPrice(productId, newPrice.coerceAtLeast(0L))
    }

    suspend fun createOrder(
        customerId: Long,
        orderType: OrderType,
        lines: List<OrderDraftLine>,
        paymentOption: OrderPaymentOption
    ): Long {
        require(lines.isNotEmpty()) { "Order harus memiliki minimal 1 item." }
        val now = System.currentTimeMillis()
        val totalAmount = lines.sumOf { it.unitPrice * it.qty }
        val isPaidNow = paymentOption != OrderPaymentOption.KASBON
        val paidAmount = if (isPaidNow) totalAmount else 0L
        val paymentStatus = if (isPaidNow) PaymentStatus.PAID else PaymentStatus.UNPAID
        val isServingDone = orderType == OrderType.RETAIL_ONLY

        return database.withTransaction {
            val transactionId = transactionDao.insertTransaction(
                TransactionEntity(
                    customerId = customerId,
                    orderType = orderType,
                    date = now,
                    totalAmount = totalAmount,
                    paidAmount = paidAmount,
                    paymentStatus = paymentStatus,
                    serveAloe = false,
                    serveTea = false,
                    serveShake = false,
                    isServingDone = isServingDone
                )
            )

            // Snapshot unit_price at checkout so future catalog edits never alter past orders/kasbon.
            val itemEntities = lines.map { line ->
                TransactionItemEntity(
                    transactionId = transactionId,
                    productId = line.product.id,
                    productNameSnapshot = line.product.name,
                    qty = line.qty,
                    unitPrice = line.unitPrice,
                    variantNote = line.variantNote
                )
            }
            transactionDao.insertItems(itemEntities)

            if (isPaidNow) {
                val method = if (paymentOption == OrderPaymentOption.CASH) {
                    PaymentMethod.CASH
                } else {
                    PaymentMethod.TRANSFER
                }
                paymentDao.insert(
                    PaymentEntity(
                        transactionId = transactionId,
                        paidAt = now,
                        amount = totalAmount,
                        method = method
                    )
                )
            }

            // Deduct sealed stock 1:1 only for whole retail cans/bottles, clamped at 0.
            lines.filter { it.product.category == ProductCategory.RETAIL_UNIT }.forEach { retailLine ->
                val inventoryId = retailLine.product.inventoryItemId ?: return@forEach
                inventoryDao.adjustSealedQty(inventoryId, -retailLine.qty)
                stockLogDao.insert(
                    StockLogEntity(
                        inventoryItemId = inventoryId,
                        type = StockLogType.RETAIL_SALE,
                        qtyDelta = -retailLine.qty,
                        createdAt = now,
                        note = "Penjualan retail: ${retailLine.product.name}"
                    )
                )
            }

            transactionId
        }
    }

    suspend fun updateServingStages(
        transactionId: Long,
        serveAloe: Boolean,
        serveTea: Boolean,
        serveShake: Boolean,
        isServingDone: Boolean
    ) {
        transactionDao.updateServingStages(
            id = transactionId,
            serveAloe = serveAloe,
            serveTea = serveTea,
            serveShake = serveShake,
            isServingDone = isServingDone
        )
    }

    suspend fun markTakeAwayDone(transactionId: Long) {
        val current = transactionDao.getById(transactionId) ?: return
        transactionDao.updateServingStages(
            id = transactionId,
            serveAloe = current.serveAloe,
            serveTea = current.serveTea,
            serveShake = current.serveShake,
            isServingDone = true
        )
    }

    suspend fun settleTransactionToday(
        transactionId: Long,
        method: PaymentMethod
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val current = transactionDao.getById(transactionId) ?: return@withTransaction
            val remaining = (current.totalAmount - current.paidAmount).coerceAtLeast(0L)
            if (remaining > 0L) {
                paymentDao.insert(
                    PaymentEntity(
                        transactionId = transactionId,
                        paidAt = now,
                        amount = remaining,
                        method = method
                    )
                )
            }
            transactionDao.updatePaymentStatus(
                id = transactionId,
                paidAmount = current.totalAmount,
                paymentStatus = PaymentStatus.PAID
            )
        }
    }
}
