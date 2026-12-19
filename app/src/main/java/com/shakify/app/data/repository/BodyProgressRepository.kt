package com.shakify.app.data.repository

import com.shakify.app.data.local.dao.BodyMeasurementDao
import com.shakify.app.data.local.dao.CustomerDao
import com.shakify.app.data.local.dao.TransactionDao
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.BodyMeasurementEntity
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.util.WhatsAppIntent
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

    suspend fun importCustomers(contacts: List<Pair<String, String>>): Int {
        if (contacts.isEmpty()) return 0
        val existing = customerDao.getAllOnce()
        val knownPhones = existing
            .map { WhatsAppIntent.normalizePhoneNumber(it.phone) }
            .filter { it.isNotEmpty() }
            .toHashSet()
        val knownNamesWithoutPhone = existing
            .filter { it.phone.isBlank() }
            .map { it.name.trim().lowercase() }
            .toHashSet()

        val now = System.currentTimeMillis()
        val toInsert = ArrayList<CustomerEntity>(contacts.size)
        for ((rawName, rawPhone) in contacts) {
            val trimmedName = rawName.trim()
            val trimmedPhone = rawPhone.trim()
            if (trimmedName.isEmpty()) continue
            val normalizedPhone = WhatsAppIntent.normalizePhoneNumber(trimmedPhone)
            val isNew = if (normalizedPhone.isNotEmpty()) {
                knownPhones.add(normalizedPhone)
            } else {
                knownNamesWithoutPhone.add(trimmedName.lowercase())
            }
            if (isNew) {
                toInsert.add(
                    CustomerEntity(
                        name = trimmedName,
                        phone = trimmedPhone,
                        createdAt = now
                    )
                )
            }
        }
        if (toInsert.isEmpty()) return 0
        customerDao.insertAll(toInsert)
        return toInsert.size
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
