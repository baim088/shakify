package com.shakify.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.OrderType
import com.shakify.app.data.local.entity.PaymentEntity
import com.shakify.app.data.local.entity.PaymentMethod
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.local.entity.TransactionItemEntity
import com.shakify.app.data.repository.CatalogRepository
import com.shakify.app.data.repository.CustomerRepository
import com.shakify.app.data.repository.InventoryRepository
import com.shakify.app.data.repository.OrderDraftLine
import com.shakify.app.data.repository.OrderPaymentOption
import com.shakify.app.data.repository.OrderRepository
import com.shakify.app.di.AppContainer
import com.shakify.app.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

enum class ServingStage {
    ALOE,
    TEA,
    SHAKE
}

data class TodaySummaryMetrics(
    val totalOrders: Int,
    val activeQueueCount: Int,
    val totalOmzet: Long,
    val paidReceivedToday: Long,
    val kasbonToday: Long,
    val cupsSoldToday: Int = 0,
    val totalOutstandingDebt: Long = 0L,
    val unpaidCustomerCount: Int = 0,
    val lowStockItems: List<InventoryItemEntity> = emptyList()
)

data class TodayUiContent(
    val activeQueue: List<TransactionWithDetails>,
    val completedToday: List<TransactionWithDetails>,
    val metrics: TodaySummaryMetrics,
    val customers: List<CustomerEntity>,
    val activeProducts: List<ProductEntity>,
    val inventoryById: Map<Long, InventoryItemEntity>
)

class TodayViewModel(
    private val orderRepository: OrderRepository,
    catalogRepository: CatalogRepository,
    inventoryRepository: InventoryRepository,
    customerRepository: CustomerRepository
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    private val todayBounds: Pair<Long, Long>
        get() {
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
            val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
            return start to end
        }

    private val todayOrdersAndPayments: StateFlow<Pair<List<TransactionWithDetails>, List<PaymentEntity>>> =
        combine(
            orderRepository.observeTodayTransactions(todayBounds.first, todayBounds.second),
            orderRepository.observeTodayPayments(todayBounds.first, todayBounds.second),
            retryTrigger
        ) { orders, payments, _ ->
            orders to payments
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<TransactionWithDetails>() to emptyList())

    val uiState: StateFlow<UiState<TodayUiContent>> = combine(
        todayOrdersAndPayments,
        orderRepository.observeUnpaidOrPartial(),
        customerRepository.observeAllCustomers(),
        catalogRepository.observeActiveProducts(),
        inventoryRepository.observeAllInventory()
    ) { (orders, payments), unpaidOrders, customers, products, inventoryList ->
        val activeQueue = orders
            .filter { !it.transaction.isServingDone && it.transaction.orderType != OrderType.RETAIL_ONLY }
            .sortedBy { it.transaction.date }
        val completedToday = orders
            .filter { it.transaction.isServingDone || it.transaction.orderType == OrderType.RETAIL_ONLY }
            .sortedByDescending { it.transaction.date }

        val productCategoryById = products.associate { it.id to it.category }
        val cupsSoldToday = orders.sumOf { tx ->
            tx.items.sumOf { item ->
                val cat = item.productId?.let { productCategoryById[it] }
                if (cat == ProductCategory.SERVING_MAIN || (cat == null && tx.transaction.orderType != OrderType.RETAIL_ONLY)) {
                    item.qty
                } else {
                    0
                }
            }
        }
        val totalOutstandingDebt = unpaidOrders.sumOf {
            (it.transaction.totalAmount - it.transaction.paidAmount).coerceAtLeast(0L)
        }
        val unpaidCustomerCount = unpaidOrders.map { it.customer.id }.distinct().size
        val lowStockItems = inventoryList.filter { it.isActive && it.sealedQty <= it.lowStockThreshold }

        val metrics = TodaySummaryMetrics(
            totalOrders = orders.size,
            activeQueueCount = activeQueue.size,
            totalOmzet = orders.sumOf { it.transaction.totalAmount },
            paidReceivedToday = payments.sumOf { it.amount },
            kasbonToday = orders.sumOf {
                (it.transaction.totalAmount - it.transaction.paidAmount).coerceAtLeast(0L)
            },
            cupsSoldToday = cupsSoldToday,
            totalOutstandingDebt = totalOutstandingDebt,
            unpaidCustomerCount = unpaidCustomerCount,
            lowStockItems = lowStockItems
        )

        UiState.Success(
            TodayUiContent(
                activeQueue = activeQueue,
                completedToday = completedToday,
                metrics = metrics,
                customers = customers,
                activeProducts = products,
                inventoryById = inventoryList.associateBy { it.id }
            )
        ) as UiState<TodayUiContent>
    }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat data hari ini.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun retry() {
        retryTrigger.value += 1
    }

    fun toggleServingStage(
        details: TransactionWithDetails,
        stage: ServingStage,
        checked: Boolean
    ) {
        viewModelScope.launch {
            val tx = details.transaction
            val newAloe = if (stage == ServingStage.ALOE) checked else tx.serveAloe
            val newTea = if (stage == ServingStage.TEA) checked else tx.serveTea
            val newShake = if (stage == ServingStage.SHAKE) checked else tx.serveShake

            val required = requiredStagesForItems(details.items)
            val isDone = (!required.contains(ServingStage.ALOE) || newAloe) &&
                (!required.contains(ServingStage.TEA) || newTea) &&
                (!required.contains(ServingStage.SHAKE) || newShake)

            orderRepository.updateServingStages(
                transactionId = tx.id,
                serveAloe = newAloe,
                serveTea = newTea,
                serveShake = newShake,
                isServingDone = isDone
            )
        }
    }

    fun markTakeAwayDone(transactionId: Long) {
        viewModelScope.launch {
            orderRepository.markTakeAwayDone(transactionId)
        }
    }

    fun reopenOrderServing(transactionId: Long) {
        viewModelScope.launch {
            orderRepository.reopenOrderServing(transactionId)
        }
    }

    fun settleTransactionToday(transactionId: Long, method: PaymentMethod) {
        viewModelScope.launch {
            orderRepository.settleTransactionToday(transactionId, method)
        }
    }

    fun createQuickCustomer(
        name: String,
        phone: String,
        favoriteNote: String,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val id = orderRepository.createQuickCustomer(name, phone, favoriteNote)
                onSuccess(id)
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal menambahkan pelanggan.")
            }
        }
    }

    fun updateProductDefaultPrice(productId: Long, newPrice: Long) {
        viewModelScope.launch {
            orderRepository.updateProductDefaultPrice(productId, newPrice)
        }
    }

    fun submitNewOrder(
        customerId: Long,
        orderType: OrderType,
        lines: List<OrderDraftLine>,
        paymentOption: OrderPaymentOption,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                orderRepository.createOrder(
                    customerId = customerId,
                    orderType = orderType,
                    lines = lines,
                    paymentOption = paymentOption
                )
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal menyimpan order.")
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodayViewModel(
                orderRepository = container.orderRepository,
                catalogRepository = container.catalogRepository,
                inventoryRepository = container.inventoryRepository,
                customerRepository = container.customerRepository
            ) as T
        }
    }
}

fun requiredStagesForItems(items: List<TransactionItemEntity>): Set<ServingStage> {
    val stages = mutableSetOf<ServingStage>()
    for (item in items) {
        val name = item.productNameSnapshot.lowercase()
        val note = item.variantNote.lowercase()
        when {
            "paket harian lengkap" in name -> {
                stages.add(ServingStage.ALOE)
                stages.add(ServingStage.TEA)
                stages.add(ServingStage.SHAKE)
            }
            "aloe" in name || "aloe:" in note -> stages.add(ServingStage.ALOE)
            "teh" in name || "tea" in name || "guarana" in name || "teh:" in note -> stages.add(ServingStage.TEA)
            "shake" in name || "rasa:" in note -> stages.add(ServingStage.SHAKE)
        }
    }
    if (stages.isEmpty()) {
        stages.addAll(ServingStage.entries)
    }
    return stages
}
