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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal

@Composable
fun StageCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (checked) PrimaryContainer else SurfaceWhite
    val borderColor = if (checked) PrimaryGreen else BorderSubtle
    val boxFillColor = if (checked) PrimaryGreen else SurfaceWhite
    val boxBorderColor = if (checked) PrimaryGreen else BorderControl
    val stateDescription = if (checked) "selesai" else "belum selesai"
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = ShakifyDimensions.touchMin, minHeight = ShakifyDimensions.touchMin)
            .heightIn(min = ShakifyDimensions.touchMin)
            .clip(shape)
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .semantics {
                contentDescription = "Tahap penyajian $label, $stateDescription"
            },
        shape = shape,
        color = containerColor,
        border = BorderStroke(ShakifyDimensions.borderWidth, borderColor)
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
                    .size(ShakifyDimensions.serveCheckboxVisual)
                    .clip(RoundedCornerShape(6.dp))
                    .background(boxFillColor)
                    .border(
                        width = ShakifyDimensions.focusBorderWidth,
                        color = boxBorderColor,
                        shape = RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = OnPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (checked) OnPrimaryContainer else TextCharcoal
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun StageCheckboxPreview() {
    ShakifyTheme {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StageCheckbox(label = "Aloe", checked = true, onCheckedChange = {})
            StageCheckbox(label = "Teh", checked = false, onCheckedChange = {})
        }
    }
}
