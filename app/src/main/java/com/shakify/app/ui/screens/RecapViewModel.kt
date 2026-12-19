package com.shakify.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.PaymentMethod
import com.shakify.app.data.local.entity.ProductCategory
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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class RecapPeriod(val label: String) {
    TODAY("Hari Ini"),
    LAST_7_DAYS("7 Hari"),
    THIS_MONTH("Bulan Ini"),
    CUSTOM_RANGE("Pilih Tanggal")
}

data class DailySalesPoint(
    val dateLabel: String,
    val revenue: Long,
    val transactionCount: Int
)

data class TopSellerItem(
    val name: String,
    val qty: Int,
    val revenue: Long
)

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
    val totalInventoryCount: Int,
    val dailyTrend: List<DailySalesPoint> = emptyList(),
    val topSellers: List<TopSellerItem> = emptyList(),
    val topShakeFlavors: List<TopSellerItem> = emptyList(),
    val customStartDate: LocalDate = LocalDate.now().minusDays(6),
    val customEndDate: LocalDate = LocalDate.now()
)

class RecapViewModel(
    private val transactionRepository: TransactionRepository,
    catalogRepository: CatalogRepository,
    inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(RecapPeriod.TODAY)
    val selectedPeriod: StateFlow<RecapPeriod> = _selectedPeriod.asStateFlow()

    private val _customDateRange = MutableStateFlow(
        LocalDate.now().minusDays(6) to LocalDate.now()
    )
    val customDateRange: StateFlow<Pair<LocalDate, LocalDate>> = _customDateRange.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    private fun periodBounds(
        period: RecapPeriod,
        customRange: Pair<LocalDate, LocalDate>
    ): Pair<Long, Long> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        return when (period) {
            RecapPeriod.TODAY -> {
                val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
                val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
                start to end
            }
            RecapPeriod.LAST_7_DAYS -> {
                val start = today.minusDays(6).atStartOfDay(zone).toInstant().toEpochMilli()
                val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
                start to end
            }
            RecapPeriod.THIS_MONTH -> {
                val firstDay = today.withDayOfMonth(1)
                val start = firstDay.atStartOfDay(zone).toInstant().toEpochMilli()
                val end = firstDay.plusMonths(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
                start to end
            }
            RecapPeriod.CUSTOM_RANGE -> {
                val startDate = minOf(customRange.first, customRange.second)
                val endDate = maxOf(customRange.first, customRange.second)
                val start = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
                val end = endDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
                start to end
            }
        }
    }

    private fun periodLabel(
        period: RecapPeriod,
        customRange: Pair<LocalDate, LocalDate>
    ): String {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val fmt = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID"))
        return when (period) {
            RecapPeriod.TODAY -> "Tutup buku hari ini (${today.format(fmt)})"
            RecapPeriod.LAST_7_DAYS -> "Laporan 7 hari terakhir (${today.minusDays(6).format(fmt)} - ${today.format(fmt)})"
            RecapPeriod.THIS_MONTH -> "Laporan bulan ${today.monthValue}/${today.year}"
            RecapPeriod.CUSTOM_RANGE -> {
                val startDate = minOf(customRange.first, customRange.second)
                val endDate = maxOf(customRange.first, customRange.second)
                if (startDate == endDate) {
                    "Laporan tanggal ${startDate.format(fmt)}"
                } else {
                    "Laporan ${startDate.format(fmt)} - ${endDate.format(fmt)}"
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val periodTransactionsAndPayments = combine(
        _selectedPeriod,
        _customDateRange,
        retryTrigger
    ) { period, customRange, _ ->
        period to customRange
    }.flatMapLatest { (period, customRange) ->
        val (start, end) = periodBounds(period, customRange)
        combine(
            transactionRepository.observeByDateRange(start, end),
            transactionRepository.observePaymentsWithTransactionByDateRange(start, end)
        ) { transactions, payments ->
            Triple(period to customRange, start, transactions to payments)
        }
    }

    val uiState: StateFlow<UiState<RecapUiContent>> = combine(
        periodTransactionsAndPayments,
        transactionRepository.observeUnpaidOrPartial(),
        catalogRepository.observeAllProducts(),
        inventoryRepository.observeAllInventory()
    ) { (periodWithRange, periodStart, txAndPayments), allUnpaid, products, inventory ->
        val (period, customRange) = periodWithRange
        val (transactions, payments) = txAndPayments
        val productCategoryById: Map<Long, ProductCategory> = products.associate { it.id to it.category }
        val deliveryProductIds: Set<Long> = products
            .filter { it.subGroup == "DELIVERY_FEE" }
            .map { it.id }
            .toSet()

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
        val sellerAccumulator = linkedMapOf<String, Pair<Int, Long>>()
        val flavorAccumulator = linkedMapOf<String, Pair<Int, Long>>()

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

                if (item.qty > 0) {
                    if (item.productId !in deliveryProductIds) {
                        val prev = sellerAccumulator[item.productNameSnapshot] ?: (0 to 0L)
                        sellerAccumulator[item.productNameSnapshot] = (prev.first + item.qty) to (prev.second + lineTotal)
                    }

                    extractShakeFlavorName(item.variantNote)?.let { flavor ->
                        val prevFlavor = flavorAccumulator[flavor] ?: (0 to 0L)
                        flavorAccumulator[flavor] = (prevFlavor.first + item.qty) to (prevFlavor.second + lineTotal)
                    }
                }
            }
        }

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val dayFmt = DateTimeFormatter.ofPattern("dd/MM", Locale("id", "ID"))

        val dailyTrend: List<DailySalesPoint> = when (period) {
            RecapPeriod.TODAY -> emptyList()
            RecapPeriod.LAST_7_DAYS -> {
                val byDate = transactions.groupBy {
                    Instant.ofEpochMilli(it.transaction.date).atZone(zone).toLocalDate()
                }
                (6L downTo 0L).map { daysAgo ->
                    val d = today.minusDays(daysAgo)
                    val list = byDate[d].orEmpty()
                    DailySalesPoint(
                        dateLabel = d.format(dayFmt),
                        revenue = list.sumOf { it.transaction.totalAmount },
                        transactionCount = list.size
                    )
                }
            }
            RecapPeriod.THIS_MONTH -> {
                val byWeek = transactions.groupBy {
                    val d = Instant.ofEpochMilli(it.transaction.date).atZone(zone).toLocalDate()
                    ((d.dayOfMonth - 1) / 7) + 1
                }
                val currentWeekCount = ((today.dayOfMonth - 1) / 7) + 1
                (1..currentWeekCount).map { weekIdx ->
                    val list = byWeek[weekIdx].orEmpty()
                    DailySalesPoint(
                        dateLabel = "Mg $weekIdx",
                        revenue = list.sumOf { it.transaction.totalAmount },
                        transactionCount = list.size
                    )
                }
            }
            RecapPeriod.CUSTOM_RANGE -> {
                val startDate = minOf(customRange.first, customRange.second)
                val endDate = maxOf(customRange.first, customRange.second)
                val totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1L
                val byDate = transactions.groupBy {
                    Instant.ofEpochMilli(it.transaction.date).atZone(zone).toLocalDate()
                }
                when {
                    totalDays <= 1L -> emptyList()
                    totalDays <= 7L -> {
                        (0L until totalDays).map { offset ->
                            val d = startDate.plusDays(offset)
                            val list = byDate[d].orEmpty()
                            DailySalesPoint(
                                dateLabel = d.format(dayFmt),
                                revenue = list.sumOf { it.transaction.totalAmount },
                                transactionCount = list.size
                            )
                        }
                    }
                    else -> {
                        // Bucket custom ranges > 7 days into up to 6 equal intervals so bars fit 320dp.
                        val bucketCount = 6L
                        val bucketSize = ((totalDays + bucketCount - 1L) / bucketCount).coerceAtLeast(2L)
                        var cursor = 0L
                        buildList {
                            while (cursor < totalDays) {
                                val bStart = startDate.plusDays(cursor)
                                val bEndOffset = (cursor + bucketSize - 1L).coerceAtMost(totalDays - 1L)
                                val bEnd = startDate.plusDays(bEndOffset)
                                val bucketTx = (cursor..bEndOffset).flatMap { off ->
                                    byDate[startDate.plusDays(off)].orEmpty()
                                }
                                val label = if (bStart == bEnd) {
                                    bStart.format(dayFmt)
                                } else {
                                    "${bStart.dayOfMonth}-${bEnd.format(dayFmt)}"
                                }
                                add(
                                    DailySalesPoint(
                                        dateLabel = label,
                                        revenue = bucketTx.sumOf { it.transaction.totalAmount },
                                        transactionCount = bucketTx.size
                                    )
                                )
                                cursor += bucketSize
                            }
                        }
                    }
                }
            }
        }

        val topSellers = sellerAccumulator.entries
            .map { (name, totals) ->
                TopSellerItem(name = name, qty = totals.first, revenue = totals.second)
            }
            .sortedWith(compareByDescending<TopSellerItem> { it.qty }.thenByDescending { it.revenue })
            .take(5)

        val topShakeFlavors = flavorAccumulator.entries
            .map { (name, totals) ->
                TopSellerItem(name = name, qty = totals.first, revenue = totals.second)
            }
            .sortedWith(compareByDescending<TopSellerItem> { it.qty }.thenByDescending { it.revenue })
            .take(5)

        val lowStockItems = inventory.filter { it.isActive && it.sealedQty <= it.lowStockThreshold }
        val normStart = minOf(customRange.first, customRange.second)
        val normEnd = maxOf(customRange.first, customRange.second)

        UiState.Success(
            RecapUiContent(
                period = period,
                periodDateLabel = periodLabel(period, customRange),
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
                totalInventoryCount = inventory.size,
                dailyTrend = dailyTrend,
                topSellers = topSellers,
                topShakeFlavors = topShakeFlavors,
                customStartDate = normStart,
                customEndDate = normEnd
            )
        ) as UiState<RecapUiContent>
    }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat rekap keuangan.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun selectPeriod(period: RecapPeriod) {
        _selectedPeriod.value = period
    }

    fun selectCustomDateRange(startDate: LocalDate, endDate: LocalDate) {
        val s = minOf(startDate, endDate)
        val e = maxOf(startDate, endDate)
        _customDateRange.value = s to e
        _selectedPeriod.value = RecapPeriod.CUSTOM_RANGE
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

private fun extractShakeFlavorName(variantNote: String): String? {
    if (variantNote.isBlank()) return null
    val marker = "Rasa:"
    val idx = variantNote.indexOf(marker)
    if (idx < 0) return null
    val after = variantNote.substring(idx + marker.length)
    val endIdx = after.indexOf(',')
    val flavor = (if (endIdx >= 0) after.substring(0, endIdx) else after).trim()
    return flavor.ifEmpty { null }
}
