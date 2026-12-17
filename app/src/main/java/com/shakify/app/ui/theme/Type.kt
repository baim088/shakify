package com.shakify.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Offline-first fallback to system SansSerif until Poppins/Inter .ttf files are added to res/font.
val ShakifyHeadingFont = FontFamily.SansSerif
val ShakifyBodyFont = FontFamily.SansSerif

object ShakifyTextStyles {
    val pageTitle = TextStyle(
        fontFamily = ShakifyHeadingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 31.sp
    )
    val sectionTitle = TextStyle(
        fontFamily = ShakifyHeadingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 25.sp
    )
    val cardTitle = TextStyle(
        fontFamily = ShakifyBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
    val nominal = TextStyle(
        fontFamily = ShakifyBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontFeatureSettings = "tnum"
    )
    val body = TextStyle(
        fontFamily = ShakifyBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
    val supporting = TextStyle(
        fontFamily = ShakifyBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    val button = TextStyle(
        fontFamily = ShakifyBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    )
    val navLabel = TextStyle(
        fontFamily = ShakifyBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp
    )
}

val ShakifyTypography = Typography(
    headlineMedium = ShakifyTextStyles.pageTitle,
    titleLarge = ShakifyTextStyles.sectionTitle,
    titleMedium = ShakifyTextStyles.cardTitle,
    bodyLarge = ShakifyTextStyles.body,
    bodyMedium = ShakifyTextStyles.supporting,
    labelLarge = ShakifyTextStyles.button,
    labelMedium = ShakifyTextStyles.navLabel
)
