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
import com.shakify.app.ui.theme.DisabledBackground
import com.shakify.app.ui.theme.DisabledText
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceWhite

enum class ShakifyButtonVariant {
    PRIMARY,
    SECONDARY,
    WHATSAPP,
    DESTRUCTIVE
}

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

    if (variant == ShakifyButtonVariant.SECONDARY || variant == ShakifyButtonVariant.WHATSAPP) {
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
    } else {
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

@Composable
private fun ButtonLabelContent(
    text: String,
    leadingIcon: ImageVector?
) {
    if (leadingIcon != null) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(ShakifyDimensions.spaceSm))
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge
    )
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun ShakifyButtonPreview() {
    ShakifyTheme {
        ShakifyButton(
            text = "Simpan Order",
            onClick = {}
        )
    }
}
