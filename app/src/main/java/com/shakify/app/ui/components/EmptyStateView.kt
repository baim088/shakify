package com.shakify.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shakify.app.ui.theme.ErrorBackground
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ScrimColor
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null,
    accentBackground: Color = PrimaryContainer,
    accentTint: Color = PrimaryGreen
) {
    ShakifyCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.spaceXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(ShakifyDimensions.radiusControl))
                    .background(accentBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentTint,
                    modifier = Modifier.size(ShakifyDimensions.iconDefault)
                )
            }
            Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextCharcoal,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(ShakifyDimensions.spaceSm))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                ShakifyButton(
                    text = actionLabel,
                    onClick = onAction,
                    leadingIcon = actionIcon,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Static loading indicator complying with Motion 0/10 (no spinning progress bar or shimmer).
@Composable
fun LoadingStateView(
    message: String = "Memuat data...",
    modifier: Modifier = Modifier
) {
    ShakifyCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.spaceXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    EmptyStateView(
        icon = Icons.Outlined.ErrorOutline,
        title = "Terjadi Gangguan",
        description = message,
        modifier = modifier,
        actionLabel = "Coba Lagi",
        actionIcon = Icons.Outlined.Refresh,
        onAction = onRetry,
        accentBackground = ErrorBackground,
        accentTint = ErrorForeground
    )
}

// Static confirmation/input dialog without platform enter/exit transition animation.
@Composable
fun ShakifyDialog(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissOnClickOutside: Boolean = true,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = dismissOnClickOutside
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ScrimColor.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = dismissOnClickOutside,
                    onClick = onDismiss
                )
                .padding(ShakifyDimensions.spaceLg),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(ShakifyDimensions.radiusDialog),
                color = SurfaceWhite,
                shadowElevation = 0.dp,
                modifier = modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ShakifyDimensions.spaceXl),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextCharcoal
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                        content = content
                    )
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceXs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                    ) {
                        actions()
                    }
                }
            }
        }
    }
}
