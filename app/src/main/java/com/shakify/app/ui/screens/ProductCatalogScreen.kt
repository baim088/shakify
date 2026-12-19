package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.ProductThumbnail
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyDialog
import com.shakify.app.ui.components.ShakifyIcons
import com.shakify.app.ui.components.ShakifyTextField
import com.shakify.app.ui.components.ShakifyTopAppBar
import com.shakify.app.ui.components.parseCatalogColor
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
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShakifyTopAppBar(
                title = "Master Menu & Harga",
                onBack = onBack,
                backContentDescription = "Kembali ke Pengaturan"
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when (state) {
            is UiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    LoadingStateView(message = "Memuat master menu...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    ErrorStateView(message = state.message, onRetry = onRetry)
                }
            }

            is UiState.Success -> {
                val content = state.data
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(ShakifyDimensions.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
                ) {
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
private fun ProductCatalogCard(
    product: ProductEntity,
    onClickEditPrice: () -> Unit,
    onToggleActive: (Boolean) -> Unit
) {
    val (displayName, unitSize) = remember(product.name) {
        splitProductTitleAndSize(product.name)
    }
    val subtitleText = remember(product.category, unitSize) {
        listOfNotNull(catalogCategoryLabel(product.category), unitSize).joinToString(" • ")
    }
    val fontScale = LocalDensity.current.fontScale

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
                ProductThumbnail(
                    name = product.name,
                    colorHex = product.colorHex,
                    size = 48.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (product.isActive) TextCharcoal else TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackActions = maxWidth < 310.dp || fontScale >= 1.2f
                if (stackActions) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                    ) {
                        RupiahText(
                            amount = product.defaultPrice,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextCharcoal
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StaticAvailabilityToggle(
                                checked = product.isActive,
                                productName = product.name,
                                onCheckedChange = onToggleActive
                            )
                            ShakifyButton(
                                text = "Ubah Harga",
                                onClick = onClickEditPrice,
                                leadingIcon = ShakifyIcons.Pencil,
                                variant = ShakifyButtonVariant.SECONDARY,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RupiahText(
                            amount = product.defaultPrice,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextCharcoal,
                            modifier = Modifier.padding(end = ShakifyDimensions.spaceSm)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StaticAvailabilityToggle(
                                checked = product.isActive,
                                productName = product.name,
                                onCheckedChange = onToggleActive
                            )
                            ShakifyButton(
                                text = "Ubah Harga",
                                onClick = onClickEditPrice,
                                leadingIcon = ShakifyIcons.Pencil,
                                variant = ShakifyButtonVariant.SECONDARY
                            )
                        }
                    }
                }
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
                text = "Simpan",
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

private val trailingSizeRegex = Regex("""\s*\((\d+\s*(?:g|gr|gram|kg|ml|l))\)\s*$""", RegexOption.IGNORE_CASE)

private fun splitProductTitleAndSize(rawName: String): Pair<String, String?> {
    val match = trailingSizeRegex.find(rawName) ?: return rawName.trim() to null
    val titleWithoutSize = rawName.removeRange(match.range).trim()
    val unitSize = match.groupValues[1].replace(" ", "")
    return titleWithoutSize to unitSize
}

private fun catalogCategoryLabel(category: ProductCategory): String = when (category) {
    ProductCategory.SERVING_MAIN -> "Menu Seduhan"
    ProductCategory.SERVING_ADDON -> "Tambahan"
    ProductCategory.RETAIL_UNIT -> "Produk Utuh"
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
