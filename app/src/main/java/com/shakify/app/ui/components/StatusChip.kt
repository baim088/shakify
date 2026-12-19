package com.shakify.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.DebtBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.LowStockBackground
import com.shakify.app.ui.theme.LowStockForeground
import com.shakify.app.ui.theme.NeutralBackground
import com.shakify.app.ui.theme.NeutralForeground
import com.shakify.app.ui.theme.PaidBackground
import com.shakify.app.ui.theme.PaidForeground
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.tabularNumbers

enum class StatusChipType(
    val defaultLabel: String,
    val containerColor: Color,
    val contentColor: Color,
    val icon: ImageVector
) {
    LUNAS(
        defaultLabel = "Lunas",
        containerColor = PaidBackground,
        contentColor = PaidForeground,
        icon = Icons.Outlined.CheckCircle
    ),
    KASBON(
        defaultLabel = "Kasbon",
        containerColor = DebtBackground,
        contentColor = DebtForeground,
        icon = Icons.Outlined.Schedule
    ),
    CICIL(
        defaultLabel = "Bayar Sebagian",
        containerColor = DebtBackground,
        contentColor = DebtForeground,
        icon = Icons.Outlined.Schedule
    ),
    STOK_MENIPIS(
        defaultLabel = "Stok Menipis",
        containerColor = LowStockBackground,
        contentColor = LowStockForeground,
        icon = Icons.Outlined.WarningAmber
    ),
    SEGEL_KOSONG(
        defaultLabel = "Segel 0",
        containerColor = DebtBackground,
        contentColor = DebtForeground,
        icon = Icons.Outlined.Inventory2
    ),
    BUNGKUS(
        defaultLabel = "Bungkus",
        containerColor = NeutralBackground,
        contentColor = NeutralForeground,
        icon = Icons.Outlined.ShoppingBag
    )
}

@Composable
fun StatusChip(
    type: StatusChipType,
    modifier: Modifier = Modifier,
    label: String = type.defaultLabel
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
            .background(type.containerColor)
            .padding(horizontal = ShakifyDimensions.spaceSm, vertical = ShakifyDimensions.spaceXs)
            .semantics(mergeDescendants = true) {
                contentDescription = "Status: $label"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
    ) {
        Icon(
            imageVector = type.icon,
            contentDescription = null,
            tint = type.contentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            color = type.contentColor,
            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
            maxLines = 1,
            softWrap = false
        )
    }
}
