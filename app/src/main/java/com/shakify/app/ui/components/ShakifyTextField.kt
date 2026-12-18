package com.shakify.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers

@Composable
fun ShakifyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorText: String? = null,
    singleLine: Boolean = true,
    isNumeric: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = when {
        errorText != null -> ErrorForeground
        isFocused -> PrimaryGreen
        else -> BorderControl
    }
    val borderWidth = if (isFocused || errorText != null) {
        ShakifyDimensions.focusBorderWidth
    } else {
        ShakifyDimensions.borderWidth
    }
    val inputStyle = if (isNumeric) {
        MaterialTheme.typography.bodyLarge.tabularNumbers()
    } else {
        MaterialTheme.typography.bodyLarge
    }.copy(color = TextCharcoal)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = false) {}
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = TextCharcoal
        )
        Spacer(modifier = Modifier.height(ShakifyDimensions.spaceSm))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ShakifyDimensions.ctaMin)
                .clip(RoundedCornerShape(ShakifyDimensions.radiusControl))
                .background(SurfaceWhite)
                .border(borderWidth, borderColor, RoundedCornerShape(ShakifyDimensions.radiusControl))
                .padding(horizontal = ShakifyDimensions.spaceMd, vertical = ShakifyDimensions.spaceMd),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                }
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        textStyle = inputStyle,
                        cursorBrush = SolidColor(PrimaryGreen),
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                    )
                }
                if (trailingIcon != null) {
                    trailingIcon()
                }
            }
        }

        if (!errorText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(ShakifyDimensions.spaceXs))
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorForeground
            )
        }
    }
}
