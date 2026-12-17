package com.shakify.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object ShakifySpacing {
    val space1 = 4.dp
    val space2 = 8.dp
    val space3 = 12.dp
    val space4 = 16.dp
    val space5 = 20.dp
    val space6 = 24.dp
}

object ShakifyRadius {
    val small = 12.dp
    val card = 20.dp
    val modal = 24.dp
    val pill = 999.dp
}

val ShakifyShapes = Shapes(
    small = RoundedCornerShape(ShakifyRadius.small),
    medium = RoundedCornerShape(ShakifyRadius.card),
    large = RoundedCornerShape(ShakifyRadius.modal)
)
