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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme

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
    contentDescription: String? = null
) {
    val shape = RoundedCornerShape(ShakifyRadius.pill)
    val minHeight = if (variant == ShakifyButtonVariant.PRIMARY) 52.dp else 48.dp
    val semanticsModifier = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }

    if (variant == ShakifyButtonVariant.SECONDARY) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            border = BorderStroke(1.5.dp, ShakifyColors.Border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = ShakifyColors.Surface,
                contentColor = ShakifyColors.TextPrimary,
                disabledContainerColor = ShakifyColors.Background,
                disabledContentColor = ShakifyColors.TextMuted
            ),
            contentPadding = PaddingValues(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space3),
            modifier = semanticsModifier
                .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
                .heightIn(min = minHeight)
        ) {
            ButtonLabelContent(text = text, leadingIcon = leadingIcon)
        }
    } else {
        val containerColor = when (variant) {
            ShakifyButtonVariant.PRIMARY -> ShakifyColors.PrimaryStrong
            ShakifyButtonVariant.WHATSAPP -> ShakifyColors.Success
            ShakifyButtonVariant.DESTRUCTIVE -> ShakifyColors.Error
            ShakifyButtonVariant.SECONDARY -> ShakifyColors.Surface
        }
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = Color.White,
                disabledContainerColor = ShakifyColors.Border,
                disabledContentColor = ShakifyColors.TextMuted
            ),
            contentPadding = PaddingValues(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space3),
            modifier = semanticsModifier
                .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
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
        Spacer(modifier = Modifier.width(ShakifySpacing.space2))
    }
    Text(
        text = text,
        style = ShakifyTextStyles.button
    )
}

@Preview(showBackground = true, fontScale = 1.3f)
@Composable
private fun ShakifyButtonPreview() {
    ShakifyTheme {
        ShakifyButton(
            text = "Simpan Order",
            onClick = {}
        )
    }
}
