package com.shakify.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.BodyMeasurementEntity
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.PaymentStatus
import com.shakify.app.data.repository.BodyProgressRepository
import com.shakify.app.data.repository.OrderRepository
import com.shakify.app.di.AppContainer
import com.shakify.app.ui.UiState
import com.shakify.app.util.WhatsAppIntent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CustomerListItem(
    val customer: CustomerEntity,
    val unpaidAmount: Long
)

data class CustomerListUiContent(
    val items: List<CustomerListItem>,
    val totalCustomerCount: Int,
    val registeredNormalizedPhones: Set<String> = emptySet()
)

data class CustomerDetailContent(
    val customer: CustomerEntity,
    val transactions: List<TransactionWithDetails>,
    val totalUnpaid: Long,
    val measurements: List<BodyMeasurementEntity>,
    val latestMeasurement: BodyMeasurementEntity?,
    val previousMeasurement: BodyMeasurementEntity?,
    val firstMeasurement: BodyMeasurementEntity?,
    val deltaFromPrevious: Double?,
    val deltaFromFirst: Double?,
    val bmi: Double?
)

class CustomerViewModel(
    private val bodyProgressRepository: BodyProgressRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    val listState: StateFlow<UiState<CustomerListUiContent>> = combine(
        bodyProgressRepository.observeAllCustomers(),
        orderRepository.observeUnpaidOrPartial(),
        _searchQuery,
        retryTrigger
    ) { customers, unpaidTx, query, _ ->
        val debtByCustomer = unpaidTx
            .groupBy { it.customer.id }
            .mapValues { (_, list) ->
                list.sumOf { (it.transaction.totalAmount - it.transaction.paidAmount).coerceAtLeast(0L) }
            }

        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) {
            customers
        } else {
            customers.filter {
                it.name.lowercase().contains(trimmed) || it.phone.lowercase().contains(trimmed)
            }
        }

        UiState.Success(
            CustomerListUiContent(
                items = filtered.map { c ->
                    CustomerListItem(
                        customer = c,
                        unpaidAmount = debtByCustomer[c.id] ?: 0L
                    )
                },
                totalCustomerCount = customers.size,
                registeredNormalizedPhones = customers
                    .map { WhatsAppIntent.normalizePhoneNumber(it.phone) }
                    .filter { it.isNotEmpty() }
                    .toSet()
            )
        ) as UiState<CustomerListUiContent>
    }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat data pelanggan.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun observeCustomerDetail(customerId: Long): Flow<UiState<CustomerDetailContent>> = combine(
        bodyProgressRepository.observeCustomer(customerId),
        bodyProgressRepository.observeCustomerTransactions(customerId),
        bodyProgressRepository.observeMeasurements(customerId),
        retryTrigger
    ) { customer, transactions, measurements, _ ->
        if (customer == null) {
            UiState.Error("Data pelanggan tidak ditemukan.")
        } else {
            val totalUnpaid = transactions
                .filter { it.transaction.paymentStatus != PaymentStatus.PAID }
                .sumOf { (it.transaction.totalAmount - it.transaction.paidAmount).coerceAtLeast(0L) }

            val latest = measurements.firstOrNull()
            val previous = measurements.getOrNull(1)
            val first = measurements.lastOrNull()

            val deltaFromPrevious = if (latest != null && previous != null) {
                latest.weightKg - previous.weightKg
            } else {
                null
            }
            val deltaFromFirst = if (latest != null && first != null && latest.id != first.id) {
                latest.weightKg - first.weightKg
            } else {
                null
            }
            val bmi = if (latest != null && customer.heightCm != null && customer.heightCm > 0.0) {
                val heightMeters = customer.heightCm / 100.0
                latest.weightKg / (heightMeters * heightMeters)
            } else {
                null
            }

            UiState.Success(
                CustomerDetailContent(
                    customer = customer,
                    transactions = transactions,
                    totalUnpaid = totalUnpaid,
                    measurements = measurements,
                    latestMeasurement = latest,
                    previousMeasurement = previous,
                    firstMeasurement = first,
                    deltaFromPrevious = deltaFromPrevious,
                    deltaFromFirst = deltaFromFirst,
                    bmi = bmi
                )
            )
        }
    }.catch { emit(UiState.Error(it.localizedMessage ?: "Gagal memuat detail pelanggan.")) }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun retry() {
        retryTrigger.value += 1
    }

    fun saveCustomer(
        id: Long?,
        name: String,
        phone: String,
        favoriteNote: String,
        heightCm: Double?,
        targetWeightKg: Double?,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val savedId = bodyProgressRepository.saveCustomer(
                    id = id,
                    name = name,
                    phone = phone,
                    favoriteNote = favoriteNote,
                    heightCm = heightCm,
                    targetWeightKg = targetWeightKg
                )
                onSuccess(savedId)
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal menyimpan data pelanggan.")
            }
        }
    }

    fun importCustomers(
        contacts: List<Pair<String, String>>,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val addedCount = bodyProgressRepository.importCustomers(contacts)
                onSuccess(addedCount)
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal mengimpor kontak pelanggan.")
            }
        }
    }

    fun addMeasurement(
        customerId: Long,
        weightKg: Double,
        bodyFatPct: Double?,
        visceralFat: Double?,
        waterPct: Double?,
        muscleMassKg: Double?,
        metabolicAge: Int?,
        note: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                bodyProgressRepository.addMeasurement(
                    customerId = customerId,
                    weightKg = weightKg,
                    bodyFatPct = bodyFatPct,
                    visceralFat = visceralFat,
                    waterPct = waterPct,
                    muscleMassKg = muscleMassKg,
                    metabolicAge = metabolicAge,
                    note = note
                )
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal menyimpan data timbang.")
            }
        }
    }

    fun deleteMeasurement(
        measurement: BodyMeasurementEntity,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                bodyProgressRepository.deleteMeasurement(measurement)
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal menghapus catatan timbang.")
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CustomerViewModel(
                bodyProgressRepository = container.bodyProgressRepository,
                orderRepository = container.orderRepository
            ) as T
        }
    }
}
