package com.shakify.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.repository.CatalogRepository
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

enum class CatalogCategoryFilter(val label: String) {
    ALL("Semua"),
    SERVING_MAIN("Seduhan"),
    SERVING_ADDON("Tambahan"),
    RETAIL_UNIT("Produk Utuh")
}

data class CatalogUiContent(
    val products: List<ProductEntity>,
    val activeCount: Int,
    val totalCount: Int
)

class ProductCatalogViewModel(
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(CatalogCategoryFilter.ALL)
    val selectedFilter: StateFlow<CatalogCategoryFilter> = _selectedFilter.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<UiState<CatalogUiContent>> = combine(
        catalogRepository.observeAllProducts(),
        _searchQuery,
        _selectedFilter,
        retryTrigger
    ) { allProducts, query, filter, _ ->
        val byCategory = when (filter) {
            CatalogCategoryFilter.ALL -> allProducts
            CatalogCategoryFilter.SERVING_MAIN -> allProducts.filter { it.category == ProductCategory.SERVING_MAIN }
            CatalogCategoryFilter.SERVING_ADDON -> allProducts.filter { it.category == ProductCategory.SERVING_ADDON }
            CatalogCategoryFilter.RETAIL_UNIT -> allProducts.filter { it.category == ProductCategory.RETAIL_UNIT }
        }
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) {
            byCategory
        } else {
            byCategory.filter { it.name.lowercase().contains(trimmed) }
        }

        UiState.Success(
            CatalogUiContent(
                products = filtered,
                activeCount = allProducts.count { it.isActive },
                totalCount = allProducts.size
            )
        ) as UiState<CatalogUiContent>
    }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat katalog produk.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectFilter(filter: CatalogCategoryFilter) {
        _selectedFilter.value = filter
    }

    fun retry() {
        retryTrigger.value += 1
    }

    fun updatePrice(productId: Long, newPrice: Long, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                catalogRepository.updateProductPrice(productId, newPrice)
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal menyimpan harga.")
            }
        }
    }

    fun toggleActive(productId: Long, isActive: Boolean, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                catalogRepository.updateProductActive(productId, isActive)
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal mengubah status menu.")
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductCatalogViewModel(catalogRepository = container.catalogRepository) as T
        }
    }
}
