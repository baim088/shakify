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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.Role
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
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyDialog
import com.shakify.app.ui.components.ShakifyTextField
import com.shakify.app.ui.components.parseCatalogColor
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DisabledBackground
import com.shakify.app.ui.theme.DisabledText
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PaidBackground
import com.shakify.app.ui.theme.PaidForeground
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceVariant
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers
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
        containerColor = AppBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when (state) {
            is UiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    CatalogTopBar(onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    LoadingStateView(message = "Memuat master menu...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    CatalogTopBar(onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    ErrorStateView(message = state.message, onRetry = onRetry)
                }
            }

            is UiState.Success -> {
                val content = state.data
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(ShakifyDimensions.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
                ) {
                    item(key = "topbar") {
                        CatalogTopBar(
                            subtitle = "${content.activeCount} dari ${content.totalCount} menu aktif di kasir",
                            onBack = onBack
                        )
                    }

                    item(key = "search") {
                        ShakifyTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            label = "Cari menu",
                            placeholder = "Ketik nama menu atau produk",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            },
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.size(ShakifyDimensions.touchMin)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Hapus pencarian",
                                            tint = TextSecondary
                                        )
                                    }
                                }
                            } else null
                        )
                    }

                    item(key = "filters") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                        ) {
                            CatalogCategoryFilter.entries.forEach { filter ->
                                val selected = selectedFilter == filter
                                val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
                                Surface(
                                    shape = shape,
                                    color = if (selected) PrimaryContainer else SurfaceWhite,
                                    border = BorderStroke(
                                        width = if (selected) ShakifyDimensions.focusBorderWidth else ShakifyDimensions.borderWidth,
                                        color = if (selected) PrimaryGreen else BorderControl
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = ShakifyDimensions.touchMin)
                                        .clip(shape)
                                        .selectable(
                                            selected = selected,
                                            role = Role.Tab,
                                            onClick = { onSelectFilter(filter) }
                                        )
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(
                                            horizontal = ShakifyDimensions.spaceLg,
                                            vertical = ShakifyDimensions.spaceSm
                                        )
                                    ) {
                                        Text(
                                            text = filter.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) OnPrimaryContainer else TextCharcoal
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (content.products.isEmpty()) {
                        item(key = "empty_catalog") {
                            EmptyStateView(
                                icon = Icons.Outlined.RestaurantMenu,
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
        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(ShakifyDimensions.touchMin)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali ke Rekap",
                tint = TextCharcoal
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Master Menu & Harga",
                style = MaterialTheme.typography.headlineMedium,
                color = TextCharcoal
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                color = TextSecondary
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
    ShakifyCard(
        containerColor = if (product.isActive) SurfaceWhite else SurfaceVariant,
        borderColor = BorderSubtle
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(parseCatalogColor(product.colorHex))
                        .border(1.dp, BorderControl, CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (product.isActive) TextCharcoal else TextSecondary
                    )
                    Text(
                        text = catalogCategoryLabel(product.category),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                StaticAvailabilityToggle(
                    checked = product.isActive,
                    productName = product.name,
                    onCheckedChange = onToggleActive
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (product.isActive) "Aktif di Kasir" else "Nonaktif",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (product.isActive) PaidForeground else TextSecondary
                    )
                    RupiahText(
                        amount = product.defaultPrice,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextCharcoal
                    )
                }
                ShakifyButton(
                    text = "Ubah Harga",
                    onClick = onClickEditPrice,
                    leadingIcon = Icons.Outlined.Edit,
                    variant = ShakifyButtonVariant.SECONDARY
                )
            }
        }
    }
}

// Static switch adhering to Motion 0/10 (no animated sliding thumb) with Role.Switch semantics.
@Composable
private fun StaticAvailabilityToggle(
    checked: Boolean,
    productName: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusChip)
    Surface(
        shape = shape,
        color = if (checked) PaidBackground else DisabledBackground,
        border = BorderStroke(
            ShakifyDimensions.borderWidth,
            if (checked) PrimaryGreen else BorderControl
        ),
        modifier = Modifier
            .heightIn(min = ShakifyDimensions.touchMin)
            .clip(shape)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .semantics {
                contentDescription = if (checked) {
                    "$productName aktif di kasir"
                } else {
                    "$productName nonaktif di kasir"
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = ShakifyDimensions.spaceMd,
                vertical = ShakifyDimensions.spaceSm
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = PaidForeground,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (checked) "Aktif" else "Mati",
                style = MaterialTheme.typography.labelMedium,
                color = if (checked) PaidForeground else DisabledText
            )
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

    ShakifyDialog(
        title = "Ubah Harga Menu",
        onDismiss = onDismiss,
        modifier = Modifier.imePadding(),
        actions = {
            ShakifyButton(
                text = "Batal",
                onClick = onDismiss,
                variant = ShakifyButtonVariant.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            ShakifyButton(
                text = "Simpan Harga",
                onClick = { onConfirm(priceText.toLongOrNull() ?: 0L) },
                variant = ShakifyButtonVariant.PRIMARY,
                modifier = Modifier.weight(1f)
            )
        }
    ) {
        Text(
            text = product.name,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        ShakifyTextField(
            value = priceText,
            onValueChange = { input -> priceText = input.filter { it.isDigit() } },
            label = "Harga jual standar (Rp)",
            placeholder = "25000",
            isNumeric = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Text(
            text = "Perubahan harga tidak mengubah nominal kasbon lama.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

private fun catalogCategoryLabel(category: ProductCategory): String = when (category) {
    ProductCategory.SERVING_MAIN -> "Menu Seduhan"
    ProductCategory.SERVING_ADDON -> "Tambahan (Booster)"
    ProductCategory.RETAIL_UNIT -> "Produk Kaleng Utuh"
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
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
