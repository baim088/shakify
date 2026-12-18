package com.shakify.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shakify.app.R
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.SurfaceVariant
import com.shakify.app.ui.theme.TextSecondary

@DrawableRes
fun resolveProductImageRes(name: String): Int? {
    val n = name.lowercase()
    return when {
        "dutch chocolate" in n -> R.drawable.prod_f1_dutch_chocolate
        "french vanilla" in n -> R.drawable.prod_f1_french_vanilla
        "wild berry" in n -> R.drawable.prod_f1_wild_berry
        "cookies" in n && "cream" in n -> R.drawable.prod_f1_cookies_cream
        "mint chocolate" in n -> R.drawable.prod_f1_mint_chocolate
        "cafe latte" in n -> R.drawable.prod_f1_cafe_latte
        "aloe" in n && "original" in n -> R.drawable.prod_aloe_original
        "aloe" in n && "mandarin" in n -> R.drawable.prod_aloe_mandarin
        "aloe" in n && "mango" in n -> R.drawable.prod_aloe_mango
        "honey ginger" in n -> R.drawable.prod_tea_honey_ginger
        "guarana" in n || "n.r.g" in n || "nrg" in n -> R.drawable.prod_tea_nrg_guarana
        "pomegranate" in n || "green tea" in n -> R.drawable.prod_tea_green_pomegranate
        "protein" in n || "ppp" in n -> R.drawable.prod_booster_ppp
        "mixed fiber" in n -> R.drawable.prod_booster_mixed_fiber
        "collagen" in n -> R.drawable.prod_booster_collagen
        else -> null
    }
}

@Composable
fun ProductThumbnail(
    name: String,
    colorHex: String? = null,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val imageRes = resolveProductImageRes(name)
    val shape = RoundedCornerShape(ShakifyDimensions.radiusChip)
    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = SurfaceVariant,
        border = BorderStroke(ShakifyDimensions.borderWidth, BorderSubtle),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (imageRes != null) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                )
            } else if (!colorHex.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(parseCatalogColor(colorHex))
                        .border(1.dp, BorderControl, CircleShape)
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Inventory2,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(ShakifyDimensions.iconDefault)
                )
            }
        }
    }
}
