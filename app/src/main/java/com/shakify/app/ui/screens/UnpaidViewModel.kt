package com.shakify.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.PaymentMethod
import com.shakify.app.data.local.entity.PaymentStatus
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

data class CustomerDebtGroup(
    val customer: CustomerEntity,
    val transactions: List<TransactionWithDetails>,
    val totalRemaining: Long,
    val hasPartialPayment: Boolean
)

data class UnpaidUiContent(
    val debtGroups: List<CustomerDebtGroup>,
    val totalDebtAmount: Long,
    val totalCustomers: Int
)

class UnpaidViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<UiState<UnpaidUiContent>> = combine(
        orderRepository.observeUnpaidOrPartial(),
        retryTrigger
    ) { unpaidTransactions, _ ->
        val grouped = unpaidTransactions
            .groupBy { it.customer.id }
            .values
            .map { txList ->
                val sortedOldestFirst = txList.sortedBy { it.transaction.date }
                val totalRemaining = sortedOldestFirst.sumOf {
                    (it.transaction.totalAmount - it.transaction.paidAmount).coerceAtLeast(0L)
                }
                val hasPartial = sortedOldestFirst.any {
                    it.transaction.paymentStatus == PaymentStatus.PARTIAL || it.transaction.paidAmount > 0L
                }
                CustomerDebtGroup(
                    customer = sortedOldestFirst.first().customer,
                    transactions = sortedOldestFirst,
                    totalRemaining = totalRemaining,
                    hasPartialPayment = hasPartial
                )
            }
            .filter { it.totalRemaining > 0L }
            .sortedByDescending { it.totalRemaining }

        UiState.Success(
            UnpaidUiContent(
                debtGroups = grouped,
                totalDebtAmount = grouped.sumOf { it.totalRemaining },
                totalCustomers = grouped.size
            )
        ) as UiState<UnpaidUiContent>
    }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat daftar kasbon.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun retry() {
        retryTrigger.value += 1
    }

    fun recordPayment(
        customerId: Long,
        amount: Long,
        method: PaymentMethod,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                orderRepository.recordCustomerPaymentFifo(
                    customerId = customerId,
                    amount = amount,
                    method = method
                )
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal menyimpan pembayaran.")
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UnpaidViewModel(orderRepository = container.orderRepository) as T
        }
    }
}
