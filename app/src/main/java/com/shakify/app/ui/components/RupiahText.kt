package com.shakify.app.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyTextStyles
import java.text.NumberFormat
import java.util.Locale

private val indonesianLocale = Locale("in", "ID")

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getIntegerInstance(indonesianLocale)
    val prefix = if (amount < 0) "-Rp " else "Rp "
    return "$prefix${formatter.format(kotlin.math.abs(amount))}"
}

@Composable
fun RupiahText(
    amount: Long,
    modifier: Modifier = Modifier,
    color: Color = ShakifyColors.TextPrimary,
    style: TextStyle = ShakifyTextStyles.nominal
) {
    Text(
        text = formatRupiah(amount),
        modifier = modifier,
        color = color,
        style = style.copy(fontFeatureSettings = "tnum")
    )
}
