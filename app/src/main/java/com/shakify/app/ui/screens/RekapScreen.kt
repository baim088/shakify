package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.ui.RekapSummary
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RekapScreen(
    state: UiState<RekapSummary>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCatalogSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4),
        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space4)
    ) {
        Column {
            Text(
                text = "Rekap",
                style = ShakifyTextStyles.pageTitle,
                color = ShakifyColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(ShakifySpacing.space1))
            Text(
                text = "Tutup buku harian, stok kaleng, dan katalog menu",
                style = ShakifyTextStyles.supporting,
                color = ShakifyColors.TextSecondary
            )
        }

        when (state) {
            is UiState.Loading -> {
                LoadingStateView(message = "Memuat data rekap...")
            }

            is UiState.Error -> {
                ErrorStateView(
                    message = state.message,
                    onRetry = onRetry
                )
            }

            is UiState.Success -> {
                val summary = state.data
                EmptyStateView(
                    icon = Icons.Rounded.Assessment,
                    title = "Belum ada rekap transaksi",
                    description = "Ringkasan kas tunai di laci, transfer masuk, dan pelunasan kasbon akan tampil otomatis setelah ada transaksi."
                )

                // Real database readiness card from seeded Room tables (zero dummy stats).
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(ShakifyRadius.card),
                    colors = CardDefaults.cardColors(containerColor = ShakifyColors.Surface),
                    border = BorderStroke(1.dp, ShakifyColors.Border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(ShakifySpacing.space4),
                        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                    ) {
                        Text(
                            text = "Katalog Produk Tersimpan",
                            style = ShakifyTextStyles.cardTitle,
                            color = ShakifyColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                        ) {
                            DatabaseCountBox(
                                label = "Menu & Produk",
                                count = summary.products.size,
                                containerColor = ShakifyColors.PastelPeach,
                                modifier = Modifier.weight(1f)
                            )
                            DatabaseCountBox(
                                label = "Item Stok Kaleng",
                                count = summary.inventoryItems.size,
                                containerColor = ShakifyColors.PastelMint,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        ShakifyButton(
                            text = "Lihat Katalog Awal",
                            onClick = { showCatalogSheet = true },
                            variant = ShakifyButtonVariant.SECONDARY,
                            leadingIcon = Icons.Rounded.Inventory2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (showCatalogSheet) {
                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { showCatalogSheet = false },
                        sheetState = sheetState,
                        containerColor = ShakifyColors.Surface,
                        shape = RoundedCornerShape(topStart = ShakifyRadius.modal, topEnd = ShakifyRadius.modal)
                    ) {
                        CatalogPreviewSheetContent(
                            products = summary.products,
                            onClose = { showCatalogSheet = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DatabaseCountBox(
    label: String,
    count: Int,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(ShakifyRadius.small))
            .background(containerColor)
            .padding(ShakifySpacing.space3),
        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
    ) {
        Text(
            text = count.toString(),
            style = ShakifyTextStyles.nominal,
            color = ShakifyColors.TextPrimary
        )
        Text(
            text = label,
            style = ShakifyTextStyles.supporting,
            color = ShakifyColors.TextSecondary
        )
    }
}

@Composable
private fun CatalogPreviewSheetContent(
    products: List<ProductEntity>,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = ShakifySpacing.space5)
            .padding(bottom = ShakifySpacing.space5)
    ) {
        Text(
            text = "Katalog Awal Herbalife",
            style = ShakifyTextStyles.sectionTitle,
            color = ShakifyColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(ShakifySpacing.space1))
        Text(
            text = "Harga dasar masih Rp 0 dan dapat disesuaikan di menu Pengaturan Menu.",
            style = ShakifyTextStyles.supporting,
            color = ShakifyColors.TextSecondary
        )
        Spacer(modifier = Modifier.height(ShakifySpacing.space3))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
        ) {
            items(products, key = { it.id }) { product ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(vertical = ShakifySpacing.space2),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(parseHexColorOrFallback(product.colorHex))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            style = ShakifyTextStyles.cardTitle,
                            color = ShakifyColors.TextPrimary
                        )
                        Text(
                            text = categoryLabel(product.category),
                            style = ShakifyTextStyles.supporting,
                            color = ShakifyColors.TextSecondary
                        )
                    }
                    RupiahText(
                        amount = product.defaultPrice,
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = ShakifyColors.Border)
            }
        }
        Spacer(modifier = Modifier.height(ShakifySpacing.space4))
        ShakifyButton(
            text = "Tutup",
            onClick = onClose,
            variant = ShakifyButtonVariant.PRIMARY,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun categoryLabel(category: ProductCategory): String = when (category) {
    ProductCategory.SERVING_MAIN -> "Menu Seduhan"
    ProductCategory.SERVING_ADDON -> "Tambahan (Booster)"
    ProductCategory.RETAIL_UNIT -> "Produk Utuh"
}

private fun parseHexColorOrFallback(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: IllegalArgumentException) {
    ShakifyColors.Primary
}

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun RekapScreenPreview() {
    ShakifyTheme {
        RekapScreen(
            state = UiState.Success(RekapSummary(emptyList(), emptyList())),
            onRetry = {}
        )
    }
}
