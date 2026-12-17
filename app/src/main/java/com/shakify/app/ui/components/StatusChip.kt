package com.shakify.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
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
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles

enum class StatusChipType(
    val defaultLabel: String,
    val containerColor: Color,
    val contentColor: Color,
    val icon: ImageVector
) {
    LUNAS(
        defaultLabel = "Lunas",
        containerColor = ShakifyColors.SuccessSoft,
        contentColor = ShakifyColors.Success,
        icon = Icons.Rounded.CheckCircle
    ),
    KASBON(
        defaultLabel = "Kasbon",
        containerColor = ShakifyColors.ErrorSoft,
        contentColor = ShakifyColors.Error,
        icon = Icons.Rounded.Schedule
    ),
    CICIL(
        defaultLabel = "Cicil",
        containerColor = ShakifyColors.ErrorSoft,
        contentColor = ShakifyColors.Error,
        icon = Icons.Rounded.Schedule
    ),
    STOK_MENIPIS(
        defaultLabel = "Stok Menipis",
        containerColor = ShakifyColors.WarningSoft,
        contentColor = ShakifyColors.Warning,
        icon = Icons.Rounded.WarningAmber
    ),
    SEGEL_KOSONG(
        defaultLabel = "Segel 0",
        containerColor = ShakifyColors.WarningSoft,
        contentColor = ShakifyColors.Warning,
        icon = Icons.Rounded.Inventory2
    ),
    BUNGKUS(
        defaultLabel = "Bungkus",
        containerColor = ShakifyColors.PrimarySoft,
        contentColor = ShakifyColors.PrimaryStrong,
        icon = Icons.Rounded.ShoppingBag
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
            .clip(RoundedCornerShape(ShakifyRadius.pill))
            .background(type.containerColor)
            .padding(horizontal = ShakifySpacing.space3, vertical = ShakifySpacing.space1 + 2.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Status: $label"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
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
            style = ShakifyTextStyles.supporting
        )
    }
}
