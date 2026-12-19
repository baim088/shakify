package com.shakify.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme

/**
 * Solid Primary Green top app bar that merges seamlessly with the system status bar
 * and renders crisp white title text and actions without subtitles or extra shadows.
 */
@Composable
fun ShakifyTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Kembali",
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PrimaryGreen,
        contentColor = OnPrimary,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = ShakifyDimensions.ctaMin)
                .padding(
                    start = if (onBack != null) ShakifyDimensions.spaceXs else ShakifyDimensions.screenPadding,
                    end = ShakifyDimensions.screenPadding,
                    top = ShakifyDimensions.spaceSm,
                    bottom = ShakifyDimensions.spaceSm
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(ShakifyDimensions.touchMin)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = backContentDescription,
                        tint = OnPrimary
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = OnPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs),
                content = actions
            )
        }
    }
}

private val TopBarActionVisualHeight = 40.dp

/**
 * Compact flat outline action pill for [ShakifyTopAppBar] with a 48.dp hit target.
 */
@Composable
fun ShakifyTopBarAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentDescription: String? = null
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
    val interactionSource = remember { MutableInteractionSource() }
    val hitMinSize = ShakifyDimensions.touchMin

    Layout(
        modifier = modifier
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
                role = Role.Button,
                onClick = onClick
            ),
        content = {
            Surface(
                shape = shape,
                color = Color.Transparent,
                contentColor = OnPrimary,
                border = BorderStroke(
                    width = ShakifyDimensions.borderWidth,
                    color = OnPrimary.copy(alpha = 0.45f)
                ),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .heightIn(min = TopBarActionVisualHeight)
                    .clip(shape)
                    .indication(interactionSource = interactionSource, indication = ripple(color = OnPrimary))
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = ShakifyDimensions.spaceMd,
                        vertical = ShakifyDimensions.spaceSm
                    ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = OnPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelMedium,
                        color = OnPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    ) { measurables, constraints ->
        val minSizePx = hitMinSize.roundToPx()
        val placeable = measurables.first().measure(constraints)
        val width = maxOf(placeable.width, minSizePx)
        val height = maxOf(placeable.height, minSizePx)
        layout(width, height) {
            placeable.placeRelative(
                x = (width - placeable.width) / 2,
                y = (height - placeable.height) / 2
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, fontScale = 1.3f, widthDp = 320)
@Composable
private fun ShakifyTopAppBarPreview() {
    ShakifyTheme {
        ShakifyTopAppBar(
            title = "Beranda",
            actions = {
                ShakifyTopBarAction(
                    text = "Pengaturan",
                    icon = ShakifyIcons.Settings,
                    onClick = {}
                )
            }
        )
    }
}
