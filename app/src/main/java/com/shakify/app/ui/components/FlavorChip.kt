package com.shakify.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme

@Composable
fun FlavorChip(
    label: String,
    colorHex: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSealedZero: Boolean = false
) {
    val containerColor = if (selected) ShakifyColors.PrimarySoft else ShakifyColors.Surface
    val borderStroke = if (selected) {
        BorderStroke(1.5.dp, ShakifyColors.Primary)
    } else {
        BorderStroke(1.dp, ShakifyColors.Border)
    }
    val textColor = if (selected) ShakifyColors.PrimaryStrong else ShakifyColors.TextPrimary
    val dotColor = parseCatalogColor(colorHex)

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(ShakifyRadius.pill))
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = { onClick() }
            )
            .semantics {
                val stockNote = if (isSealedZero) ", segel 0" else ""
                contentDescription = "$label$stockNote"
            },
        shape = RoundedCornerShape(ShakifyRadius.pill),
        color = containerColor,
        border = borderStroke
    ) {
        Row(
            modifier = Modifier.padding(horizontal = ShakifySpacing.space4, vertical = ShakifySpacing.space2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.dp, ShakifyColors.Border, CircleShape)
            )
            Text(
                text = label,
                style = ShakifyTextStyles.button.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = textColor
            )
            if (isSealedZero) {
                Text(
                    text = "Segel 0",
                    style = ShakifyTextStyles.navLabel.copy(fontFeatureSettings = "tnum"),
                    color = ShakifyColors.Warning,
                    modifier = Modifier
                        .clip(RoundedCornerShape(ShakifyRadius.pill))
                        .background(ShakifyColors.WarningSoft)
                        .padding(horizontal = ShakifySpacing.space2, vertical = 2.dp)
                )
            }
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
    modifier: Modifier = Modifier
) {
    val selected = qty > 0
    val containerColor = if (selected) ShakifyColors.PrimarySoft else ShakifyColors.Surface
    val borderStroke = if (selected) {
        BorderStroke(1.5.dp, ShakifyColors.Primary)
    } else {
        BorderStroke(1.dp, ShakifyColors.Border)
    }
    val dotColor = parseCatalogColor(colorHex)

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(ShakifyRadius.pill)),
        shape = RoundedCornerShape(ShakifyRadius.pill),
        color = containerColor,
        border = borderStroke,
        onClick = { if (qty == 0) onIncrement() }
    ) {
        Row(
            modifier = Modifier.padding(start = ShakifySpacing.space4, end = ShakifySpacing.space2, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.dp, ShakifyColors.Border, CircleShape)
            )
            Text(
                text = if (unitPrice > 0L) "$label (${formatRupiah(unitPrice)})" else label,
                style = ShakifyTextStyles.button.copy(fontFeatureSettings = "tnum"),
                color = if (selected) ShakifyColors.PrimaryStrong else ShakifyColors.TextPrimary,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (selected) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onDecrement,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Kurangi $label",
                            tint = ShakifyColors.PrimaryStrong
                        )
                    }
                    Text(
                        text = qty.toString(),
                        style = ShakifyTextStyles.button.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.PrimaryStrong
                    )
                    IconButton(
                        onClick = onIncrement,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah $label",
                            tint = ShakifyColors.PrimaryStrong
                        )
                    }
                }
            }
        }
    }
}

fun parseCatalogColor(hex: String): Color = try {
    Color(hex.toColorInt())
} catch (_: IllegalArgumentException) {
    ShakifyColors.Primary
}

@Preview(showBackground = true, fontScale = 1.3f, widthDp = 360)
@Composable
private fun FlavorChipPreview() {
    ShakifyTheme {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlavorChip(
                label = "Dutch Chocolate",
                colorHex = "#5D4037",
                selected = true,
                isSealedZero = true,
                onClick = {}
            )
        }
    }
}
