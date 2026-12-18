package com.shakify.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.shakify.app.R

val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

private fun type(size: Int, line: Int, weight: FontWeight) = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight
)

fun TextStyle.tabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")

val ShakifyTypography = Typography(
    displayLarge = type(32, 40, FontWeight.SemiBold),
    displayMedium = type(30, 38, FontWeight.SemiBold),
    displaySmall = type(28, 36, FontWeight.SemiBold),
    headlineLarge = type(28, 36, FontWeight.SemiBold),
    headlineMedium = type(24, 32, FontWeight.SemiBold),
    headlineSmall = type(22, 30, FontWeight.SemiBold),
    titleLarge = type(20, 28, FontWeight.SemiBold),
    titleMedium = type(18, 26, FontWeight.SemiBold),
    titleSmall = type(16, 24, FontWeight.Medium),
    bodyLarge = type(16, 24, FontWeight.Normal),
    bodyMedium = type(14, 22, FontWeight.Normal),
    bodySmall = type(12, 18, FontWeight.Normal),
    labelLarge = type(16, 24, FontWeight.SemiBold),
    labelMedium = type(14, 20, FontWeight.Medium),
    labelSmall = type(12, 18, FontWeight.Medium)
)
