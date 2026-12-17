package com.shakify.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "body_measurements",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["customer_id"]),
        Index(value = ["measured_at"])
    ]
)
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "customer_id")
    val customerId: Long,
    @ColumnInfo(name = "measured_at")
    val measuredAt: Long,
    @ColumnInfo(name = "weight_kg")
    val weightKg: Double,
    @ColumnInfo(name = "body_fat_pct")
    val bodyFatPct: Double? = null,
    @ColumnInfo(name = "visceral_fat")
    val visceralFat: Double? = null,
    @ColumnInfo(name = "water_pct")
    val waterPct: Double? = null,
    @ColumnInfo(name = "muscle_mass_kg")
    val muscleMassKg: Double? = null,
    @ColumnInfo(name = "metabolic_age")
    val metabolicAge: Int? = null,
    val note: String = ""
)
