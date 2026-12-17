package com.shakify.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme

@Composable
fun HariIniScreen(
    state: UiState<List<TransactionWithDetails>>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4),
        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space4)
    ) {
        Column {
            Text(
                text = "Hari Ini",
                style = ShakifyTextStyles.pageTitle,
                color = ShakifyColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(ShakifySpacing.space1))
            Text(
                text = "Antrean penyajian Aloe, Teh, dan Shake",
                style = ShakifyTextStyles.supporting,
                color = ShakifyColors.TextSecondary
            )
        }

        when (state) {
            is UiState.Loading -> {
                LoadingStateView(message = "Memuat antrean hari ini...")
            }

            is UiState.Error -> {
                ErrorStateView(
                    message = state.message,
                    onRetry = onRetry
                )
            }

            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Rounded.LocalCafe,
                        title = "Belum ada order hari ini",
                        description = "Order minuman dan produk utuh yang dicatat akan tampil di sini untuk dipantau tahap penyajiannya."
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun HariIniScreenPreview() {
    ShakifyTheme {
        HariIniScreen(
            state = UiState.Success(emptyList()),
            onRetry = {}
        )
    }
}
