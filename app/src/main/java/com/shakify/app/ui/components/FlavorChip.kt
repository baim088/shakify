package com.shakify.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DisabledBackground
import com.shakify.app.ui.theme.DisabledText
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.tabularNumbers

@Composable
fun FlavorChip(
    label: String,
    colorHex: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSealedZero: Boolean = false
) {
    val containerColor = if (selected) PrimaryContainer else SurfaceWhite
    val borderStroke = if (selected) {
        BorderStroke(ShakifyDimensions.focusBorderWidth, PrimaryGreen)
    } else {
        BorderStroke(ShakifyDimensions.borderWidth, BorderControl)
    }
    val textColor = if (selected) OnPrimaryContainer else TextCharcoal
    val dotColor = parseCatalogColor(colorHex)
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = ShakifyDimensions.touchMin, minHeight = ShakifyDimensions.touchMin)
            .heightIn(min = ShakifyDimensions.touchMin)
            .clip(shape)
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = { onClick() }
            )
            .semantics {
                val stockNote = if (isSealedZero) ", segel 0" else ""
                val selectedNote = if (selected) ", dipilih" else ""
                contentDescription = "$label$stockNote$selectedNote"
            },
        shape = shape,
        color = containerColor,
        border = borderStroke
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = ShakifyDimensions.spaceMd,
                vertical = ShakifyDimensions.spaceSm
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.dp, BorderControl, CircleShape)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                    color = textColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (isSealedZero) {
                    StatusChip(type = StatusChipType.SEGEL_KOSONG)
                }
            }
        }
    }
}

@Composable
fun QuantityStepper(
    qty: Int,
    itemName: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    minQty: Int = 0,
    maxQty: Int? = null
) {
    val canDecrement = qty > minQty
    val canIncrement = maxQty == null || qty < maxQty

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
    ) {
        IconButton(
            onClick = onDecrement,
            enabled = canDecrement,
            modifier = Modifier
                .size(ShakifyDimensions.touchMin)
                .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                .background(if (canDecrement) SurfaceWhite else DisabledBackground)
                .border(
                    ShakifyDimensions.borderWidth,
                    if (canDecrement) BorderControl else BorderSubtle,
                    RoundedCornerShape(ShakifyDimensions.radiusChip)
                )
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Kurangi $itemName",
                tint = if (canDecrement) PrimaryGreen else DisabledText
            )
        }
        Text(
            text = qty.toString(),
            style = MaterialTheme.typography.titleSmall.tabularNumbers(),
            color = TextCharcoal,
            modifier = Modifier
                .padding(horizontal = ShakifyDimensions.spaceSm)
                .semantics { contentDescription = "Jumlah $itemName: $qty" }
        )
        IconButton(
            onClick = onIncrement,
            enabled = canIncrement,
            modifier = Modifier
                .size(ShakifyDimensions.touchMin)
                .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                .background(if (canIncrement) PrimaryContainer else DisabledBackground)
                .border(
                    ShakifyDimensions.borderWidth,
                    if (canIncrement) PrimaryGreen else BorderSubtle,
                    RoundedCornerShape(ShakifyDimensions.radiusChip)
                )
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Tambah $itemName",
                tint = if (canIncrement) PrimaryGreen else DisabledText
            )
        }
    }
}

@Composable
fun AddonQuantityChip(
    label: String,
    colorHex: String,
    qty: Int,
    unitPrice: Long,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    priceNote: String? = null
) {
    val selected = qty > 0
    val containerColor = if (selected) PrimaryContainer else SurfaceWhite
    val borderStroke = if (selected) {
        BorderStroke(ShakifyDimensions.focusBorderWidth, PrimaryGreen)
    } else {
        BorderStroke(ShakifyDimensions.borderWidth, BorderSubtle)
    }
    val dotColor = parseCatalogColor(colorHex)
    val shape = RoundedCornerShape(ShakifyDimensions.radiusCard)

    Surface(
        modifier = modifier
            .fillMaxWidthMinTouch()
            .clip(shape),
        shape = shape,
        color = containerColor,
        border = borderStroke
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = ShakifyDimensions.spaceMd,
                vertical = ShakifyDimensions.spaceSm
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.dp, BorderControl, CircleShape)
            )
            androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) OnPrimaryContainer else TextCharcoal
                )
                Text(
                    text = priceNote ?: formatRupiah(unitPrice),
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = if (selected) OnPrimaryContainer else com.shakify.app.ui.theme.TextSecondary
                )
            }
            QuantityStepper(
                qty = qty,
                itemName = label,
                onIncrement = onIncrement,
                onDecrement = onDecrement
            )
        }
    }
}

private fun Modifier.fillMaxWidthMinTouch(): Modifier = this.heightIn(min = ShakifyDimensions.touchMin)

fun parseCatalogColor(hex: String): Color = try {
    Color(hex.toColorInt())
} catch (_: IllegalArgumentException) {
    PrimaryGreen
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun FlavorChipPreview() {
    ShakifyTheme {
        FlavorChip(
            label = "Dutch Chocolate",
            colorHex = "#5D4037",
            selected = true,
            isSealedZero = true,
            onClick = {}
        )
    }
}
