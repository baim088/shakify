package com.shakify.app.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.PaleGreenBackground
import com.shakify.app.ui.theme.SoftGreenBackground
import com.shakify.app.ui.theme.TextCharcoal

private object ShakifyGrainCache {
    private const val TILE_SIZE = 128

    val grainBrush: ShaderBrush by lazy {
        val pixels = IntArray(TILE_SIZE * TILE_SIZE)
        val darkArgb = TextCharcoal.toArgb()
        val lightArgb = OnPrimary.toArgb()
        val darkR = AndroidColor.red(darkArgb)
        val darkG = AndroidColor.green(darkArgb)
        val darkB = AndroidColor.blue(darkArgb)
        val lightR = AndroidColor.red(lightArgb)
        val lightG = AndroidColor.green(lightArgb)
        val lightB = AndroidColor.blue(lightArgb)

        var seed = 0x5A3E9127
        for (i in pixels.indices) {
            seed = seed * 1664525 + 1013904223
            val level = (seed ushr 24) and 0xFF
            pixels[i] = if (level < 128) {
                val alpha = 255 - level * 2
                AndroidColor.argb(alpha, darkR, darkG, darkB)
            } else {
                val alpha = (level - 128) * 2
                AndroidColor.argb(alpha, lightR, lightG, lightB)
            }
        }

        val bitmap = Bitmap.createBitmap(TILE_SIZE, TILE_SIZE, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, TILE_SIZE, 0, 0, TILE_SIZE, TILE_SIZE)
        ShaderBrush(
            ImageShader(
                image = bitmap.asImageBitmap(),
                tileModeX = TileMode.Repeated,
                tileModeY = TileMode.Repeated
            )
        )
    }
}

private const val GRAIN_ALPHA = 0.02f

/**
 * Single root page backdrop combining a soft top-right radial green gradient
 * with a cached fine-grain texture at 2% opacity.
 */
@Composable
fun ShakifyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val grainBrush = ShakifyGrainCache.grainBrush
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val gradientRadius = maxOf(size.width, size.height).coerceAtLeast(1f) * 0.95f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SoftGreenBackground,
                            PaleGreenBackground,
                            AppBackground
                        ),
                        center = Offset(x = size.width, y = 0f),
                        radius = gradientRadius
                    )
                )
                drawRect(
                    brush = grainBrush,
                    alpha = GRAIN_ALPHA
                )
            },
        content = content
    )
}
