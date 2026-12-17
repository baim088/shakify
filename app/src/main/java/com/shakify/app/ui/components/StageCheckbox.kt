package com.shakify.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme

@Composable
fun StageCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (checked) ShakifyColors.SuccessSoft else ShakifyColors.Surface,
        animationSpec = tween(durationMillis = 180),
        label = "stageContainer"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) ShakifyColors.Success else ShakifyColors.Border,
        animationSpec = tween(durationMillis = 180),
        label = "stageBorder"
    )
    val boxFillColor by animateColorAsState(
        targetValue = if (checked) ShakifyColors.Success else ShakifyColors.Surface,
        animationSpec = tween(durationMillis = 180),
        label = "stageBoxFill"
    )
    val boxBorderColor by animateColorAsState(
        targetValue = if (checked) ShakifyColors.Success else ShakifyColors.TextMuted,
        animationSpec = tween(durationMillis = 180),
        label = "stageBoxBorder"
    )
    val stateDescription = if (checked) "selesai" else "belum selesai"

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(ShakifyRadius.small))
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .semantics {
                contentDescription = "Tahap penyajian $label, $stateDescription"
            },
        shape = RoundedCornerShape(ShakifyRadius.small),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = ShakifySpacing.space3, vertical = ShakifySpacing.space2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(boxFillColor)
                    .border(width = 2.dp, color = boxBorderColor, shape = RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = label,
                style = ShakifyTextStyles.button.copy(
                    fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (checked) ShakifyColors.Success else ShakifyColors.TextPrimary
            )
        }
    }
}

@Preview(showBackground = true, fontScale = 1.3f)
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
