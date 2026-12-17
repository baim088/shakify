package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.parseCatalogColor
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductCatalogScreen(
    state: UiState<CatalogUiContent>,
    searchQuery: String,
    selectedFilter: CatalogCategoryFilter,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (CatalogCategoryFilter) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onUpdatePrice: (Long, Long, (String) -> Unit) -> Unit,
    onToggleActive: (Long, Boolean, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editTarget by remember { mutableStateOf<ProductEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ShakifyColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when (state) {
            is UiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    CatalogTopBar(onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    LoadingStateView(message = "Memuat master menu...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    CatalogTopBar(onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    ErrorStateView(message = state.message, onRetry = onRetry)
                }
            }

            is UiState.Success -> {
                val content = state.data
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        horizontal = ShakifySpacing.space5,
                        vertical = ShakifySpacing.space4
                    ),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                ) {
                    item(key = "topbar") {
                        CatalogTopBar(
                            subtitle = "${content.activeCount} dari ${content.totalCount} menu aktif di kasir",
                            onBack = onBack
                        )
                    }

                    item(key = "search") {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            label = { Text("Cari nama menu atau produk") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = ShakifyColors.TextMuted
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Hapus pencarian",
                                            tint = ShakifyColors.TextSecondary
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(ShakifyRadius.small),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        )
                    }

                    item(key = "filters") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                        ) {
                            CatalogCategoryFilter.entries.forEach { filter ->
                                Surface(
                                    onClick = { onSelectFilter(filter) },
                                    shape = RoundedCornerShape(ShakifyRadius.pill),
                                    color = if (selectedFilter == filter) ShakifyColors.PrimarySoft else ShakifyColors.Surface,
                                    border = BorderStroke(
                                        width = if (selectedFilter == filter) 1.5.dp else 1.dp,
                                        color = if (selectedFilter == filter) ShakifyColors.Primary else ShakifyColors.Border
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(
                                            horizontal = ShakifySpacing.space4,
                                            vertical = ShakifySpacing.space2
                                        )
                                    ) {
                                        Text(
                                            text = filter.label,
                                            style = ShakifyTextStyles.button,
                                            color = if (selectedFilter == filter) {
                                                ShakifyColors.PrimaryStrong
                                            } else {
                                                ShakifyColors.TextPrimary
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (content.products.isEmpty()) {
                        item(key = "empty_catalog") {
                            EmptyStateView(
                                icon = Icons.Rounded.RestaurantMenu,
                                title = "Menu tidak ditemukan",
                                description = "Tidak ada produk yang cocok dengan filter atau kata kunci pencarian.",
                                actionLabel = "Reset Filter",
                                onAction = {
                                    onSearchQueryChange("")
                                    onSelectFilter(CatalogCategoryFilter.ALL)
                                }
                            )
                        }
                    } else {
                        items(
                            items = content.products,
                            key = { "prod_${it.id}" }
                        ) { product ->
                            ProductCatalogCard(
                                product = product,
                                onClickEditPrice = { editTarget = product },
                                onToggleActive = { checked ->
                                    onToggleActive(product.id, checked) { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err) }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    editTarget?.let { target ->
        EditCatalogPriceDialog(
            product = target,
            onDismiss = { editTarget = null },
            onConfirm = { newPrice ->
                onUpdatePrice(target.id, newPrice) { err ->
                    scope.launch { snackbarHostState.showSnackbar(err) }
                }
                editTarget = null
            }
        )
    }
}

@Composable
private fun CatalogTopBar(
    onBack: () -> Unit,
    subtitle: String = "Atur harga jual dan varian yang tampil di kasir"
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali ke Rekap",
                tint = ShakifyColors.TextPrimary
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Master Menu & Harga",
                style = ShakifyTextStyles.pageTitle,
                color = ShakifyColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                color = ShakifyColors.TextSecondary
            )
        }
    }
}

@Composable
private fun ProductCatalogCard(
    product: ProductEntity,
    onClickEditPrice: () -> Unit,
    onToggleActive: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShakifyRadius.card),
        colors = CardDefaults.cardColors(
            containerColor = if (product.isActive) ShakifyColors.Surface else ShakifyColors.Background
        ),
        border = BorderStroke(1.dp, ShakifyColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = if (product.isActive) 1.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifySpacing.space4),
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(parseCatalogColor(product.colorHex))
                        .border(1.dp, ShakifyColors.Border, CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = ShakifyTextStyles.cardTitle,
                        color = if (product.isActive) ShakifyColors.TextPrimary else ShakifyColors.TextSecondary
                    )
                    Text(
                        text = catalogCategoryLabel(product.category),
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
                    )
                }
                Switch(
                    checked = product.isActive,
                    onCheckedChange = onToggleActive,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ShakifyColors.Surface,
                        checkedTrackColor = ShakifyColors.Success,
                        uncheckedThumbColor = ShakifyColors.TextMuted,
                        uncheckedTrackColor = ShakifyColors.Surface,
                        uncheckedBorderColor = ShakifyColors.Border
                    ),
                    modifier = Modifier.semantics {
                        contentDescription = if (product.isActive) {
                            "${product.name} aktif di kasir"
                        } else {
                            "${product.name} disembunyikan dari kasir"
                        }
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (product.isActive) "Tampil di Kasir" else "Disembunyikan",
                        style = ShakifyTextStyles.supporting,
                        color = if (product.isActive) ShakifyColors.Success else ShakifyColors.TextMuted
                    )
                    RupiahText(
                        amount = product.defaultPrice,
                        style = ShakifyTextStyles.nominal,
                        color = ShakifyColors.TextPrimary
                    )
                }
                ShakifyButton(
                    text = "Ubah Harga",
                    onClick = onClickEditPrice,
                    leadingIcon = Icons.Rounded.Edit,
                    variant = ShakifyButtonVariant.SECONDARY
                )
            }
        }
    }
}

@Composable
private fun EditCatalogPriceDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var priceText by remember {
        mutableStateOf(if (product.defaultPrice > 0L) product.defaultPrice.toString() else "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShakifyColors.Surface,
        title = {
            Text(
                text = "Ubah Harga Menu",
                style = ShakifyTextStyles.sectionTitle,
                color = ShakifyColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)) {
                Text(
                    text = product.name,
                    style = ShakifyTextStyles.body,
                    color = ShakifyColors.TextSecondary
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input -> priceText = input.filter { it.isDigit() } },
                    label = { Text("Harga jual standar (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Perubahan harga tidak mengubah nominal kasbon lama.",
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.TextMuted
                )
            }
        },
        confirmButton = {
            ShakifyButton(
                text = "Simpan Harga",
                onClick = { onConfirm(priceText.toLongOrNull() ?: 0L) },
                variant = ShakifyButtonVariant.PRIMARY
            )
        },
        dismissButton = {
            ShakifyButton(
                text = "Batal",
                onClick = onDismiss,
                variant = ShakifyButtonVariant.SECONDARY
            )
        }
    )
}

private fun catalogCategoryLabel(category: ProductCategory): String = when (category) {
    ProductCategory.SERVING_MAIN -> "Menu Seduhan"
    ProductCategory.SERVING_ADDON -> "Tambahan (Booster)"
    ProductCategory.RETAIL_UNIT -> "Produk Kaleng Utuh"
}

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun ProductCatalogScreenPreview() {
    ShakifyTheme {
        ProductCatalogScreen(
            state = UiState.Success(
                CatalogUiContent(
                    products = listOf(
                        ProductEntity(
                            id = 1L,
                            name = "Paket Harian Lengkap",
                            category = ProductCategory.SERVING_MAIN,
                            defaultPrice = 50000L,
                            colorHex = "#2E7D32",
                            isActive = true
                        )
                    ),
                    activeCount = 1,
                    totalCount = 1
                )
            ),
            searchQuery = "",
            selectedFilter = CatalogCategoryFilter.ALL,
            onSearchQueryChange = {},
            onSelectFilter = {},
            onBack = {},
            onRetry = {},
            onUpdatePrice = { _, _, _ -> },
            onToggleActive = { _, _, _ -> }
        )
    }
}
