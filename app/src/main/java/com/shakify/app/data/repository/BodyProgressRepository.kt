package com.shakify.app.data.repository

import com.shakify.app.data.local.dao.BodyMeasurementDao
import com.shakify.app.data.local.dao.CustomerDao
import com.shakify.app.data.local.dao.TransactionDao
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.BodyMeasurementEntity
import com.shakify.app.data.local.entity.CustomerEntity
import kotlinx.coroutines.flow.Flow

class BodyProgressRepository(
    private val customerDao: CustomerDao,
    private val transactionDao: TransactionDao,
    private val bodyMeasurementDao: BodyMeasurementDao
) {
    fun observeAllCustomers(): Flow<List<CustomerEntity>> =
        customerDao.observeAll()

    fun observeCustomer(customerId: Long): Flow<CustomerEntity?> =
        customerDao.observeById(customerId)

    fun observeCustomerTransactions(customerId: Long): Flow<List<TransactionWithDetails>> =
        transactionDao.observeByCustomer(customerId)

    fun observeMeasurements(customerId: Long): Flow<List<BodyMeasurementEntity>> =
        bodyMeasurementDao.observeByCustomer(customerId)

    suspend fun saveCustomer(
        id: Long?,
        name: String,
        phone: String,
        favoriteNote: String,
        heightCm: Double?,
        targetWeightKg: Double?
    ): Long {
        val trimmedName = name.trim()
        require(trimmedName.isNotEmpty()) { "Nama pelanggan tidak boleh kosong." }
        if (id == null) {
            return customerDao.insert(
                CustomerEntity(
                    name = trimmedName,
                    phone = phone.trim(),
                    favoriteNote = favoriteNote.trim(),
                    heightCm = heightCm,
                    targetWeightKg = targetWeightKg,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
        val existing = customerDao.getById(id)
            ?: throw IllegalStateException("Data pelanggan tidak ditemukan.")
        customerDao.update(
            existing.copy(
                name = trimmedName,
                phone = phone.trim(),
                favoriteNote = favoriteNote.trim(),
                heightCm = heightCm,
                targetWeightKg = targetWeightKg
            )
        )
        return id
    }

    suspend fun addMeasurement(
        customerId: Long,
        weightKg: Double,
        bodyFatPct: Double?,
        visceralFat: Double?,
        waterPct: Double?,
        muscleMassKg: Double?,
        metabolicAge: Int?,
        note: String,
        measuredAt: Long = System.currentTimeMillis()
    ): Long {
        require(weightKg > 0.0) { "Berat badan harus lebih dari 0 kg." }
        return bodyMeasurementDao.insert(
            BodyMeasurementEntity(
                customerId = customerId,
                measuredAt = measuredAt,
                weightKg = weightKg,
                bodyFatPct = bodyFatPct,
                visceralFat = visceralFat,
                waterPct = waterPct,
                muscleMassKg = muscleMassKg,
                metabolicAge = metabolicAge,
                note = note.trim()
            )
        )
    }

    suspend fun deleteMeasurement(measurement: BodyMeasurementEntity) {
        bodyMeasurementDao.delete(measurement)
    }
}
