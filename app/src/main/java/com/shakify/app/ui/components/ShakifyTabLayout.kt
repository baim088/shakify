package com.shakify.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers

data class ShakifyTabItem<T>(
    val value: T,
    val label: String
)

/**
 * Static Material-style TabLayout with bottom underline indicator.
 * Complies with Motion 0/10 (instant indicator switch, standard ripple only)
 * and maintains >= 48.dp touch height and 2-line wrapping for fontScale 1.3f.
 */
@Composable
fun <T> ShakifyTabLayout(
    items: List<ShakifyTabItem<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerShape = RoundedCornerShape(
        topStart = ShakifyDimensions.radiusControl,
        topEnd = ShakifyDimensions.radiusControl
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape),
        color = SurfaceWhite,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                verticalAlignment = Alignment.Bottom
            ) {
                items.forEach { item ->
                    val selected = item.value == selectedValue
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = ShakifyDimensions.touchMin)
                            .background(if (selected) PrimaryContainer else SurfaceWhite)
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { onSelect(item.value) }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 45.dp)
                                .padding(
                                    horizontal = ShakifyDimensions.spaceSm,
                                    vertical = ShakifyDimensions.spaceSm
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge.tabularNumbers().copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (selected) PrimaryGreen else TextSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(if (selected) PrimaryGreen else SurfaceWhite)
                        )
                    }
                }
            }
            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun ShakifyTabLayoutPreview() {
    ShakifyTheme {
        ShakifyTabLayout(
            items = listOf(
                ShakifyTabItem("minuman", "Minuman"),
                ShakifyTabItem("produk", "Produk Utuh (2)")
            ),
            selectedValue = "minuman",
            onSelect = {}
        )
    }
}
