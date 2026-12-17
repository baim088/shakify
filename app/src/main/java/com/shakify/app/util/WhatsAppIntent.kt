package com.shakify.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.BodyMeasurementEntity
import com.shakify.app.ui.components.formatRupiah
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object WhatsAppIntent {

    private val indonesianLocale = Locale("in", "ID")
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", indonesianLocale)

    // Normalize local Indonesian phone format (e.g. 0812... -> 62812...) for wa.me links.
    fun normalizePhoneNumber(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.isEmpty() -> ""
            digits.startsWith("62") -> digits
            digits.startsWith("0") -> "62" + digits.drop(1)
            digits.startsWith("8") -> "62$digits"
            else -> digits
        }
    }

    fun buildDebtReminderMessage(
        customerName: String,
        unpaidTransactions: List<TransactionWithDetails>,
        totalRemaining: Long
    ): String {
        val lines = unpaidTransactions.joinToString("\n") { details ->
            val dateText = Instant.ofEpochMilli(details.transaction.date)
                .atZone(ZoneId.systemDefault())
                .format(dateFormatter)
            val remaining = (details.transaction.totalAmount - details.transaction.paidAmount).coerceAtLeast(0L)
            val itemNames = details.items.joinToString(", ") { "${it.qty}x ${it.productNameSnapshot}" }
            "- $dateText ($itemNames): ${formatRupiah(remaining)}"
        }
        return buildString {
            append("Halo Kak/Ibu $customerName,")
            append("\n\nBerikut rincian catatan kunjungan di Rumah Sehat yang masih belum lunas:\n")
            append(lines)
            append("\n\nTotal sisa tagihan: ${formatRupiah(totalRemaining)}")
            append("\n\nJika sudah melakukan pembayaran, silakan konfirmasi ya. Terima kasih, sehat selalu!")
        }
    }

    fun buildWeightProgressMessage(
        customerName: String,
        latest: BodyMeasurementEntity,
        previous: BodyMeasurementEntity?,
        first: BodyMeasurementEntity?,
        bmi: Double?
    ): String {
        val dateText = Instant.ofEpochMilli(latest.measuredAt)
            .atZone(ZoneId.systemDefault())
            .format(dateFormatter)
        return buildString {
            append("Halo Kak/Ibu $customerName, berikut hasil timbang tanggal $dateText:")
            append("\n- Berat badan: ${formatDecimal(latest.weightKg)} kg")
            if (previous != null) {
                val diff = latest.weightKg - previous.weightKg
                val sign = if (diff > 0) "+" else ""
                append("\n- Selisih dari timbang sebelumnya: $sign${formatDecimal(diff)} kg")
            }
            if (first != null && first.id != latest.id) {
                val totalDiff = latest.weightKg - first.weightKg
                val sign = if (totalDiff > 0) "+" else ""
                append("\n- Selisih sejak timbang pertama: $sign${formatDecimal(totalDiff)} kg")
            }
            bmi?.let { append("\n- BMI: ${formatDecimal(it)}") }
            latest.bodyFatPct?.let { append("\n- Lemak tubuh: ${formatDecimal(it)}%") }
            latest.visceralFat?.let { append("\n- Lemak visceral: ${formatDecimal(it)}") }
            latest.waterPct?.let { append("\n- Kadar air: ${formatDecimal(it)}%") }
            latest.muscleMassKg?.let { append("\n- Massa otot: ${formatDecimal(it)} kg") }
            latest.metabolicAge?.let { append("\n- Usia sel: $it tahun") }
            if (latest.note.isNotBlank()) {
                append("\n- Catatan: ${latest.note}")
            }
            append("\n\nTetap semangat jaga pola nutrisi ya!")
        }
    }

    fun openWhatsApp(
        context: Context,
        rawPhone: String,
        message: String
    ): Result<Unit> {
        val normalized = normalizePhoneNumber(rawPhone)
        if (normalized.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nomor WhatsApp pelanggan belum diisi."))
        }
        val uri = "https://wa.me/$normalized?text=${Uri.encode(message)}".toUri()
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            Result.failure(IllegalStateException("Tidak ditemukan aplikasi WhatsApp atau browser untuk membuka tautan."))
        }
    }

    private fun formatDecimal(value: Double): String = String.format(indonesianLocale, "%.1f", value)
}
