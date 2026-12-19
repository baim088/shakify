package com.shakify.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DisabledBackground
import com.shakify.app.ui.theme.DisabledText
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceVariant
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal

enum class ShakifyButtonVariant {
    PRIMARY,
    SECONDARY,
    WHATSAPP,
    GHOST,
    DESTRUCTIVE
}

private val CompactButtonVisualHeight = 40.dp

/**
 * Lucide-style flat button:
 * - Standard buttons render with a sleek 40.dp visual container centered inside a 48.dp touch target.
 * - Main screen CTAs (isCta = true) render at 56.dp height.
 */
@Composable
fun ShakifyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ShakifyButtonVariant = ShakifyButtonVariant.PRIMARY,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isCta: Boolean = false,
    contentDescription: String? = null
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
    val visualMinHeight = if (isCta) ShakifyDimensions.ctaMin else CompactButtonVisualHeight
    val hitMinSize = if (isCta) ShakifyDimensions.ctaMin else ShakifyDimensions.touchMin
    val interactionSource = remember { MutableInteractionSource() }

    val containerColor: Color
    val contentColor: Color
    val borderStroke: BorderStroke?

    when (variant) {
        ShakifyButtonVariant.PRIMARY -> {
            containerColor = if (enabled) PrimaryGreen else DisabledBackground
            contentColor = if (enabled) OnPrimary else DisabledText
            borderStroke = null
        }
        ShakifyButtonVariant.DESTRUCTIVE -> {
            containerColor = if (enabled) ErrorForeground else DisabledBackground
            contentColor = if (enabled) OnPrimary else DisabledText
            borderStroke = null
        }
        ShakifyButtonVariant.SECONDARY -> {
            containerColor = if (enabled) SurfaceWhite else DisabledBackground
            contentColor = if (enabled) TextCharcoal else DisabledText
            borderStroke = BorderStroke(
                ShakifyDimensions.borderWidth,
                if (enabled) BorderControl else DisabledBackground
            )
        }
        ShakifyButtonVariant.WHATSAPP -> {
            containerColor = if (enabled) SurfaceWhite else DisabledBackground
            contentColor = if (enabled) PrimaryGreen else DisabledText
            borderStroke = BorderStroke(
                ShakifyDimensions.borderWidth,
                if (enabled) PrimaryGreen else DisabledBackground
            )
        }
        ShakifyButtonVariant.GHOST -> {
            containerColor = if (enabled) SurfaceVariant else DisabledBackground
            contentColor = if (enabled) TextCharcoal else DisabledText
            borderStroke = BorderStroke(ShakifyDimensions.borderWidth, BorderSubtle)
        }
    }

    val outerModifier = modifier
        .let { base ->
            if (contentDescription != null) {
                base.semantics { this.contentDescription = contentDescription }
            } else {
                base
            }
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick
        )

    Layout(
        modifier = outerModifier,
        content = {
            Surface(
                shape = shape,
                color = containerColor,
                contentColor = contentColor,
                border = borderStroke,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .heightIn(min = visualMinHeight)
                    .clip(shape)
                    .indication(interactionSource = interactionSource, indication = ripple())
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (isCta) ShakifyDimensions.spaceLg else ShakifyDimensions.spaceMd,
                        vertical = if (isCta) ShakifyDimensions.spaceMd else ShakifyDimensions.spaceSm
                    ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(if (isCta) 18.dp else 16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = text,
                        style = if (isCta) {
                            MaterialTheme.typography.labelLarge
                        } else {
                            MaterialTheme.typography.labelMedium
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    ) { measurables, constraints ->
        val minWidthPx = ShakifyDimensions.touchMin.roundToPx()
        val minHitHeightPx = hitMinSize.roundToPx()
        val childConstraints = constraints.copy(minHeight = 0)
        val placeable = measurables.first().measure(childConstraints)
        val totalWidth = maxOf(minWidthPx, placeable.width)
        val totalHeight = maxOf(minHitHeightPx, placeable.height)
        layout(totalWidth, totalHeight) {
            val x = (totalWidth - placeable.width) / 2
            val y = (totalHeight - placeable.height) / 2
            placeable.placeRelative(x, y)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShakifyButtonPreview() {
    ShakifyTheme {
        ShakifyButton(
            text = "Order Baru",
            onClick = {},
            leadingIcon = ShakifyIcons.Plus,
            isCta = true
        )
    }
}
