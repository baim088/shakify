package com.shakify.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.tabularNumbers
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

val IndonesianLocale: Locale = Locale("in", "ID")

private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", IndonesianLocale)
private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", IndonesianLocale)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", IndonesianLocale)
private val chartDateFormatter = DateTimeFormatter.ofPattern("dd/MM", IndonesianLocale)

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getIntegerInstance(IndonesianLocale)
    val prefix = if (amount < 0L) "-Rp" else "Rp"
    return "$prefix${formatter.format(abs(amount))}"
}

fun formatDecimalId(value: Double): String = String.format(IndonesianLocale, "%.1f", value)

fun formatWeightKg(value: Double): String = "${formatDecimalId(value)} kg"

fun formatStockCount(qty: Int): String = "$qty kaleng"

fun formatDateIndo(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(dateFormatter)

fun formatDateTimeIndo(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(dateTimeFormatter)

fun formatTimeIndo(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(timeFormatter)

fun formatChartDateIndo(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(chartDateFormatter)

@Composable
fun RupiahText(
    amount: Long,
    modifier: Modifier = Modifier,
    color: Color = TextCharcoal,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    textAlign: TextAlign? = null
) {
    Text(
        text = formatRupiah(amount),
        modifier = modifier,
        color = color,
        style = style.tabularNumbers(),
        textAlign = textAlign
    )
}
