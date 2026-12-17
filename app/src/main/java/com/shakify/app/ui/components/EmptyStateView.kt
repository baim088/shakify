package com.shakify.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null,
    accentBackground: Color = ShakifyColors.PrimarySoft,
    accentTint: Color = ShakifyColors.PrimaryStrong
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShakifyRadius.card),
        colors = CardDefaults.cardColors(containerColor = ShakifyColors.Surface),
        border = BorderStroke(1.dp, ShakifyColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifySpacing.space6),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(accentBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentTint,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(ShakifySpacing.space4))
            Text(
                text = title,
                style = ShakifyTextStyles.sectionTitle,
                color = ShakifyColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(ShakifySpacing.space2))
            Text(
                text = description,
                style = ShakifyTextStyles.body,
                color = ShakifyColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(ShakifySpacing.space5))
                ShakifyButton(
                    text = actionLabel,
                    onClick = onAction,
                    leadingIcon = actionIcon,
                    variant = ShakifyButtonVariant.PRIMARY
                )
            }
        }
    }
}

@Composable
fun LoadingStateView(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(ShakifySpacing.space6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = ShakifyColors.PrimaryStrong,
            strokeWidth = 3.dp
        )
        Spacer(modifier = Modifier.height(ShakifySpacing.space3))
        Text(
            text = message,
            style = ShakifyTextStyles.supporting,
            color = ShakifyColors.TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    EmptyStateView(
        icon = Icons.Rounded.ErrorOutline,
        title = "Terjadi Gangguan",
        description = message,
        modifier = modifier,
        actionLabel = "Coba Lagi",
        actionIcon = Icons.Rounded.Refresh,
        onAction = onRetry,
        accentBackground = ShakifyColors.ErrorSoft,
        accentTint = ShakifyColors.Error
    )
}
