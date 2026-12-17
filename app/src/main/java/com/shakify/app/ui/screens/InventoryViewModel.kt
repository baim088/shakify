package com.shakify.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.StockLogEntity
import com.shakify.app.data.local.entity.StockLogType
import com.shakify.app.data.repository.InventoryRepository
import com.shakify.app.di.AppContainer
import com.shakify.app.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InventoryUiContent(
    val items: List<InventoryItemEntity>,
    val logs: List<StockLogEntity>,
    val itemNameById: Map<Long, String>,
    val lowStockCount: Int
)

class InventoryViewModel(
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<UiState<InventoryUiContent>> = combine(
        inventoryRepository.observeAllInventory(),
        inventoryRepository.observeRecentLogs(50),
        _searchQuery,
        retryTrigger
    ) { allItems, logs, query, _ ->
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) {
            allItems
        } else {
            allItems.filter { it.name.lowercase().contains(trimmed) }
        }
        UiState.Success(
            InventoryUiContent(
                items = filtered,
                logs = logs,
                itemNameById = allItems.associate { it.id to it.name },
                lowStockCount = allItems.count { it.isActive && it.sealedQty <= it.lowStockThreshold }
            )
        ) as UiState<InventoryUiContent>
    }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat data stok kaleng.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun retry() {
        retryTrigger.value += 1
    }

    fun openCanForServing(
        item: InventoryItemEntity,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                inventoryRepository.recordStockChange(
                    inventoryItemId = item.id,
                    type = StockLogType.OPEN_CAN,
                    qtyDelta = -1,
                    note = "Buka kaleng baru untuk seduhan"
                )
                onSuccess("1 kaleng ${item.name} dibuka untuk seduh.")
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal membuka kaleng.")
            }
        }
    }

    fun addStock(
        item: InventoryItemEntity,
        qty: Int,
        note: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                inventoryRepository.recordStockChange(
                    inventoryItemId = item.id,
                    type = StockLogType.RESTOCK,
                    qtyDelta = qty,
                    note = note.ifBlank { "Stok masuk" }
                )
                onSuccess("Stok ${item.name} bertambah $qty.")
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal menambah stok.")
            }
        }
    }

    fun reduceStockManual(
        item: InventoryItemEntity,
        qty: Int,
        note: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                inventoryRepository.recordStockChange(
                    inventoryItemId = item.id,
                    type = StockLogType.ADJUST,
                    qtyDelta = -qty,
                    note = note.ifBlank { "Pengurangan stok manual" }
                )
                onSuccess("Stok ${item.name} berkurang $qty.")
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal mengurangi stok.")
            }
        }
    }

    fun updateThreshold(
        item: InventoryItemEntity,
        newThreshold: Int,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                inventoryRepository.updateLowStockThreshold(item, newThreshold)
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal mengubah batas stok menipis.")
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return InventoryViewModel(inventoryRepository = container.inventoryRepository) as T
        }
    }
}
