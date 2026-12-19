package com.shakify.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.SurfaceWhite

@Composable
fun ShakifyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    borderColor: Color = BorderSubtle,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusCard)
    val cardModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }

    Card(
        modifier = cardModifier,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(ShakifyDimensions.borderWidth, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = ShakifyDimensions.cardElevation,
            pressedElevation = ShakifyDimensions.cardElevation,
            focusedElevation = ShakifyDimensions.cardElevation,
            hoveredElevation = ShakifyDimensions.cardElevation
        ),
        content = content
    )
}
