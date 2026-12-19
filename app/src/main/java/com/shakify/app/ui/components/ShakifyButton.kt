package com.shakify.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

/**
 * Lucide-inspired flat, clean button compliant with DESIGN.md:
 * - Zero elevation (flat) and crisp 1dp border on outlined secondary actions.
 * - Minimum 48.dp touch target (56.dp for CTA).
 * - Crisp 18.dp outline icons paired with legible 16.sp labelLarge text.
 */
@Composable
fun ShakifyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ShakifyButtonVariant = ShakifyButtonVariant.PRIMARY,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isCta: Boolean = variant == ShakifyButtonVariant.PRIMARY,
    contentDescription: String? = null
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
    val minHeight = if (isCta) ShakifyDimensions.ctaMin else ShakifyDimensions.touchMin
    val semanticsModifier = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }

    val flatElevation = ButtonDefaults.buttonElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
        disabledElevation = 0.dp
    )

    when (variant) {
        ShakifyButtonVariant.SECONDARY -> {
            OutlinedButton(
                onClick = onClick,
                enabled = enabled,
                shape = shape,
                elevation = flatElevation,
                border = BorderStroke(
                    ShakifyDimensions.borderWidth,
                    if (enabled) BorderControl else DisabledBackground
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceWhite,
                    contentColor = TextCharcoal,
                    disabledContainerColor = DisabledBackground,
                    disabledContentColor = DisabledText
                ),
                contentPadding = PaddingValues(
                    horizontal = ShakifyDimensions.spaceLg,
                    vertical = ShakifyDimensions.spaceMd
                ),
                modifier = semanticsModifier
                    .defaultMinSize(minWidth = ShakifyDimensions.touchMin, minHeight = minHeight)
                    .heightIn(min = minHeight)
            ) {
                ButtonLabelContent(text = text, leadingIcon = leadingIcon)
            }
        }

        ShakifyButtonVariant.WHATSAPP -> {
            OutlinedButton(
                onClick = onClick,
                enabled = enabled,
                shape = shape,
                elevation = flatElevation,
                border = BorderStroke(
                    ShakifyDimensions.borderWidth,
                    if (enabled) PrimaryGreen else DisabledBackground
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceWhite,
                    contentColor = PrimaryGreen,
                    disabledContainerColor = DisabledBackground,
                    disabledContentColor = DisabledText
                ),
                contentPadding = PaddingValues(
                    horizontal = ShakifyDimensions.spaceLg,
                    vertical = ShakifyDimensions.spaceMd
                ),
                modifier = semanticsModifier
                    .defaultMinSize(minWidth = ShakifyDimensions.touchMin, minHeight = minHeight)
                    .heightIn(min = minHeight)
            ) {
                ButtonLabelContent(text = text, leadingIcon = leadingIcon)
            }
        }

        ShakifyButtonVariant.GHOST -> {
            OutlinedButton(
                onClick = onClick,
                enabled = enabled,
                shape = shape,
                elevation = flatElevation,
                border = BorderStroke(
                    ShakifyDimensions.borderWidth,
                    BorderSubtle
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceVariant,
                    contentColor = TextCharcoal,
                    disabledContainerColor = DisabledBackground,
                    disabledContentColor = DisabledText
                ),
                contentPadding = PaddingValues(
                    horizontal = ShakifyDimensions.spaceMd,
                    vertical = ShakifyDimensions.spaceSm
                ),
                modifier = semanticsModifier
                    .defaultMinSize(minWidth = ShakifyDimensions.touchMin, minHeight = minHeight)
                    .heightIn(min = minHeight)
            ) {
                ButtonLabelContent(text = text, leadingIcon = leadingIcon)
            }
        }

        ShakifyButtonVariant.PRIMARY,
        ShakifyButtonVariant.DESTRUCTIVE -> {
            val containerColor = if (variant == ShakifyButtonVariant.DESTRUCTIVE) {
                ErrorForeground
            } else {
                PrimaryGreen
            }
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = shape,
                elevation = flatElevation,
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = OnPrimary,
                    disabledContainerColor = DisabledBackground,
                    disabledContentColor = DisabledText
                ),
                contentPadding = PaddingValues(
                    horizontal = ShakifyDimensions.spaceLg,
                    vertical = ShakifyDimensions.spaceMd
                ),
                modifier = semanticsModifier
                    .defaultMinSize(minWidth = ShakifyDimensions.touchMin, minHeight = minHeight)
                    .heightIn(min = minHeight)
            ) {
                ButtonLabelContent(text = text, leadingIcon = leadingIcon)
            }
        }
    }
}

@Composable
private fun ButtonLabelContent(
    text: String,
    leadingIcon: ImageVector?
) {
    if (leadingIcon != null) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(ShakifyDimensions.spaceSm))
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge
    )
}

@Preview(showBackground = true)
@Composable
private fun ShakifyButtonPreview() {
    ShakifyTheme {
        ShakifyButton(
            text = "Order Baru",
            onClick = {},
            leadingIcon = ShakifyIcons.Plus
        )
    }
}
