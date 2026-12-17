package com.shakify.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.repository.CatalogRepository
import com.shakify.app.data.repository.InventoryRepository
import com.shakify.app.data.repository.TransactionRepository
import com.shakify.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class RekapSummary(
    val products: List<ProductEntity>,
    val inventoryItems: List<InventoryItemEntity>
)

class MainViewModel(
    catalogRepository: CatalogRepository,
    inventoryRepository: InventoryRepository,
    transactionRepository: TransactionRepository
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    val unpaidCustomerCount: StateFlow<Int> = transactionRepository
        .observeUnpaidCustomerCount()
        .catch { emit(0) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val rekapState: StateFlow<UiState<RekapSummary>> = combine(
        catalogRepository.observeAllProducts(),
        inventoryRepository.observeAllInventory(),
        refreshTrigger
    ) { products, inventory, _ ->
        UiState.Success(RekapSummary(products = products, inventoryItems = inventory)) as UiState<RekapSummary>
    }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat ringkasan rekap.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun retry() {
        refreshTrigger.value += 1
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                catalogRepository = container.catalogRepository,
                inventoryRepository = container.inventoryRepository,
                transactionRepository = container.transactionRepository
            ) as T
        }
    }
}
