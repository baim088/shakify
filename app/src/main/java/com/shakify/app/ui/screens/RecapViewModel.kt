package com.shakify.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.PaymentMethod
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.repository.CatalogRepository
import com.shakify.app.data.repository.InventoryRepository
import com.shakify.app.data.repository.TransactionRepository
import com.shakify.app.di.AppContainer
import com.shakify.app.ui.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId

enum class RecapPeriod(val label: String) {
    TODAY("Hari Ini"),
    THIS_MONTH("Bulan Ini")
}

data class RecapUiContent(
    val period: RecapPeriod,
    val periodDateLabel: String,
    val cashReceived: Long,
    val transferReceived: Long,
    val oldDebtRepaid: Long,
    val newDebtInPeriod: Long,
    val totalOutstandingDebt: Long,
    val cupsSold: Int,
    val transactionCount: Int,
    val servingRevenue: Long,
    val retailRevenue: Long,
    val lowStockItems: List<InventoryItemEntity>,
    val activeProductCount: Int,
    val totalProductCount: Int,
    val totalInventoryCount: Int
)

class RecapViewModel(
    private val transactionRepository: TransactionRepository,
    catalogRepository: CatalogRepository,
    inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(RecapPeriod.TODAY)
    val selectedPeriod: StateFlow<RecapPeriod> = _selectedPeriod.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    private fun periodBounds(period: RecapPeriod): Pair<Long, Long> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        return when (period) {
            RecapPeriod.TODAY -> {
                val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
                val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
                start to end
            }
            RecapPeriod.THIS_MONTH -> {
                val firstDay = today.withDayOfMonth(1)
                val start = firstDay.atStartOfDay(zone).toInstant().toEpochMilli()
                val end = firstDay.plusMonths(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
                start to end
            }
        }
    }

    private fun periodLabel(period: RecapPeriod): String {
        val today = LocalDate.now(ZoneId.systemDefault())
        return when (period) {
            RecapPeriod.TODAY -> "Tutup buku hari ini (${today.dayOfMonth}/${today.monthValue}/${today.year})"
            RecapPeriod.THIS_MONTH -> "Rekap bulan ${today.monthValue}/${today.year}"
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val periodTransactionsAndPayments = combine(_selectedPeriod, retryTrigger) { period, _ ->
        period
    }.flatMapLatest { period ->
        val (start, end) = periodBounds(period)
        combine(
            transactionRepository.observeByDateRange(start, end),
            transactionRepository.observePaymentsWithTransactionByDateRange(start, end)
        ) { transactions, payments ->
            Triple(period, start, transactions to payments)
        }
    }

    val uiState: StateFlow<UiState<RecapUiContent>> = combine(
        periodTransactionsAndPayments,
        transactionRepository.observeUnpaidOrPartial(),
        catalogRepository.observeAllProducts(),
        inventoryRepository.observeAllInventory()
    ) { (period, periodStart, txAndPayments), allUnpaid, products, inventory ->
        val (transactions, payments) = txAndPayments
        val productCategoryById: Map<Long, ProductCategory> = products.associate { it.id to it.category }

        val cashReceived = payments
            .filter { it.payment.method == PaymentMethod.CASH }
            .sumOf { it.payment.amount }
        val transferReceived = payments
            .filter { it.payment.method == PaymentMethod.TRANSFER }
            .sumOf { it.payment.amount }
        val oldDebtRepaid = payments
            .filter { it.transaction.date < periodStart }
            .sumOf { it.payment.amount }

        val newDebtInPeriod = transactions.sumOf {
            (it.transaction.totalAmount - it.transaction.paidAmount).coerceAtLeast(0L)
        }
        val totalOutstandingDebt = allUnpaid.sumOf {
            (it.transaction.totalAmount - it.transaction.paidAmount).coerceAtLeast(0L)
        }

        var cupsSold = 0
        var servingRevenue = 0L
        var retailRevenue = 0L
        for (details in transactions) {
            for (item in details.items) {
                val category = item.productId?.let { productCategoryById[it] }
                val lineTotal = item.unitPrice * item.qty
                when (category) {
                    ProductCategory.SERVING_MAIN -> {
                        cupsSold += item.qty
                        servingRevenue += lineTotal
                    }
                    ProductCategory.SERVING_ADDON -> {
                        servingRevenue += lineTotal
                    }
                    ProductCategory.RETAIL_UNIT -> {
                        retailRevenue += lineTotal
                    }
                    null -> {
                        servingRevenue += lineTotal
                    }
                }
            }
        }

        val lowStockItems = inventory.filter { it.isActive && it.sealedQty <= it.lowStockThreshold }

        UiState.Success(
            RecapUiContent(
                period = period,
                periodDateLabel = periodLabel(period),
                cashReceived = cashReceived,
                transferReceived = transferReceived,
                oldDebtRepaid = oldDebtRepaid,
                newDebtInPeriod = newDebtInPeriod,
                totalOutstandingDebt = totalOutstandingDebt,
                cupsSold = cupsSold,
                transactionCount = transactions.size,
                servingRevenue = servingRevenue,
                retailRevenue = retailRevenue,
                lowStockItems = lowStockItems,
                activeProductCount = products.count { it.isActive },
                totalProductCount = products.size,
                totalInventoryCount = inventory.size
            )
        ) as UiState<RecapUiContent>
    }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat rekap keuangan.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun selectPeriod(period: RecapPeriod) {
        _selectedPeriod.value = period
    }

    fun retry() {
        retryTrigger.value += 1
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecapViewModel(
                transactionRepository = container.transactionRepository,
                catalogRepository = container.catalogRepository,
                inventoryRepository = container.inventoryRepository
            ) as T
        }
    }
}
