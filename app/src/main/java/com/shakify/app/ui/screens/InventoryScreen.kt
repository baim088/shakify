package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.StockLogEntity
import com.shakify.app.data.local.entity.StockLogType
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.ProductThumbnail
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyDialog
import com.shakify.app.ui.components.ShakifyTextField
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.components.formatDateTimeIndo
import com.shakify.app.ui.components.formatStockCount
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.LowStockBackground
import com.shakify.app.ui.theme.LowStockForeground
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PaidBackground
import com.shakify.app.ui.theme.PaidForeground
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers
import kotlinx.coroutines.launch

private enum class InventorySubTab {
    STOCK_LIST,
    LOGS
}

private enum class StockAdjustMode {
    ADD,
    REDUCE
}

@Composable
fun InventoryScreen(
    state: UiState<InventoryUiContent>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenCan: (InventoryItemEntity, (String) -> Unit, (String) -> Unit) -> Unit,
    onAddStock: (InventoryItemEntity, Int, String, (String) -> Unit, (String) -> Unit) -> Unit,
    onReduceStock: (InventoryItemEntity, Int, String, (String) -> Unit, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(InventorySubTab.STOCK_LIST) }
    var adjustTarget by remember { mutableStateOf<Pair<InventoryItemEntity, StockAdjustMode>?>(null) }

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
                    InventoryTopBar(onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    LoadingStateView(message = "Memuat stok kaleng...")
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
                    InventoryTopBar(onBack = onBack)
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
                        InventoryTopBar(onBack = onBack)
                    }

                    item(key = "subtabs") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                        ) {
                            InventoryTabPill(
                                label = "Stok Kaleng",
                                selected = activeTab == InventorySubTab.STOCK_LIST,
                                onClick = { activeTab = InventorySubTab.STOCK_LIST },
                                modifier = Modifier.weight(1f)
                            )
                            InventoryTabPill(
                                label = "Riwayat (${content.logs.size})",
                                selected = activeTab == InventorySubTab.LOGS,
                                onClick = { activeTab = InventorySubTab.LOGS },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (activeTab == InventorySubTab.STOCK_LIST) {
                        item(key = "search") {
                            ShakifyTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                label = "Cari item stok",
                                placeholder = "Ketik nama kaleng atau produk",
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

                        if (content.items.isEmpty()) {
                            item(key = "empty_stock") {
                                EmptyStateView(
                                    icon = Icons.Outlined.Inventory2,
                                    title = "Item stok tidak ditemukan",
                                    description = "Tidak ada item stok yang cocok dengan pencarian Anda.",
                                    actionLabel = if (searchQuery.isNotEmpty()) "Reset Pencarian" else null,
                                    onAction = if (searchQuery.isNotEmpty()) {
                                        { onSearchQueryChange("") }
                                    } else {
                                        null
                                    }
                                )
                            }
                        } else {
                            items(
                                items = content.items,
                                key = { "inv_${it.id}" }
                            ) { item ->
                                InventoryItemCard(
                                    item = item,
                                    onOpenCan = {
                                        onOpenCan(
                                            item,
                                            { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                            { err -> scope.launch { snackbarHostState.showSnackbar(err) } }
                                        )
                                    },
                                    onClickAdd = { adjustTarget = item to StockAdjustMode.ADD },
                                    onClickReduce = { adjustTarget = item to StockAdjustMode.REDUCE }
                                )
                            }
                        }
                    } else {
                        if (content.logs.isEmpty()) {
                            item(key = "empty_logs") {
                                EmptyStateView(
                                    icon = Icons.Outlined.History,
                                    title = "Belum ada riwayat perubahan stok",
                                    description = "Setiap stok masuk, buka kaleng baru, atau penjualan produk utuh akan tercatat otomatis di sini."
                                )
                            }
                        } else {
                            items(
                                items = content.logs,
                                key = { "log_${it.id}" }
                            ) { log ->
                                StockLogCard(
                                    log = log,
                                    itemName = content.itemNameById[log.inventoryItemId] ?: "Item #${log.inventoryItemId}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    adjustTarget?.let { (item, mode) ->
        StockAdjustDialog(
            item = item,
            mode = mode,
            onDismiss = { adjustTarget = null },
            onConfirm = { qty, note ->
                if (mode == StockAdjustMode.ADD) {
                    onAddStock(
                        item,
                        qty,
                        note,
                        { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        { err -> scope.launch { snackbarHostState.showSnackbar(err) } }
                    )
                } else {
                    onReduceStock(
                        item,
                        qty,
                        note,
                        { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        { err -> scope.launch { snackbarHostState.showSnackbar(err) } }
                    )
                }
                adjustTarget = null
            }
        )
    }
}

@Composable
private fun InventoryTopBar(onBack: () -> Unit) {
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
                contentDescription = "Kembali ke Pengaturan",
                tint = TextCharcoal
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Stok Kaleng Segel",
                style = MaterialTheme.typography.headlineMedium,
                color = TextCharcoal
            )
            Text(
                text = "Pelacakan kaleng utuh 1:1",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun InventoryTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
    Surface(
        shape = shape,
        color = if (selected) PrimaryContainer else SurfaceWhite,
        border = BorderStroke(
            width = if (selected) ShakifyDimensions.focusBorderWidth else ShakifyDimensions.borderWidth,
            color = if (selected) PrimaryGreen else BorderControl
        ),
        modifier = modifier
            .heightIn(min = ShakifyDimensions.touchMin)
            .clip(shape)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(
                horizontal = ShakifyDimensions.spaceMd,
                vertical = ShakifyDimensions.spaceSm
            )
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                color = if (selected) OnPrimaryContainer else TextCharcoal
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InventoryItemCard(
    item: InventoryItemEntity,
    onOpenCan: () -> Unit,
    onClickAdd: () -> Unit,
    onClickReduce: () -> Unit
) {
    ShakifyCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            ProductThumbnail(
                name = item.name,
                size = 52.dp
            )
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = ShakifyDimensions.spaceSm)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextCharcoal
                    )
                    Text(
                        text = "${formatStockCount(item.sealedQty)} (batas menipis: ${item.lowStockThreshold})",
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
                if (item.sealedQty <= 0) {
                    StatusChip(type = StatusChipType.SEGEL_KOSONG)
                } else if (item.sealedQty <= item.lowStockThreshold) {
                    StatusChip(type = StatusChipType.STOK_MENIPIS)
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = ShakifyDimensions.cardPadding,
                    end = ShakifyDimensions.cardPadding,
                    bottom = ShakifyDimensions.cardPadding
                )
        ) {

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                ShakifyButton(
                    text = "Buka Kaleng Baru",
                    onClick = onOpenCan,
                    enabled = item.sealedQty > 0,
                    leadingIcon = Icons.Outlined.LocalCafe,
                    variant = ShakifyButtonVariant.PRIMARY,
                    isCta = false
                )
                ShakifyButton(
                    text = "Stok Masuk",
                    onClick = onClickAdd,
                    leadingIcon = Icons.Rounded.Add,
                    variant = ShakifyButtonVariant.SECONDARY
                )
                ShakifyButton(
                    text = "Kurangi",
                    onClick = onClickReduce,
                    enabled = item.sealedQty > 0,
                    leadingIcon = Icons.Rounded.Remove,
                    variant = ShakifyButtonVariant.SECONDARY
                )
            }
        }
    }
}

@Composable
private fun StockLogCard(
    log: StockLogEntity,
    itemName: String
) {
    val dateLabel = remember(log.createdAt) { formatDateTimeIndo(log.createdAt) }
    val typeLabel = when (log.type) {
        StockLogType.RESTOCK -> "Stok Masuk"
        StockLogType.OPEN_CAN -> "Buka Kaleng Baru"
        StockLogType.RETAIL_SALE -> "Penjualan Retail"
        StockLogType.ADJUST -> "Penyesuaian"
    }
    val deltaText = if (log.qtyDelta > 0) "+${log.qtyDelta}" else log.qtyDelta.toString()
    val deltaColor = if (log.qtyDelta > 0) PaidForeground else LowStockForeground
    val deltaBg = if (log.qtyDelta > 0) PaidBackground else LowStockBackground

    ShakifyCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = ShakifyDimensions.spaceMd),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = itemName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextCharcoal
                )
                Text(
                    text = "$typeLabel | $dateLabel",
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = TextSecondary
                )
                if (log.note.isNotBlank()) {
                    Text(
                        text = log.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            Text(
                text = deltaText,
                style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                color = deltaColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                    .background(deltaBg)
                    .padding(horizontal = ShakifyDimensions.spaceMd, vertical = ShakifyDimensions.spaceXs)
            )
        }
    }
}

@Composable
private fun StockAdjustDialog(
    item: InventoryItemEntity,
    mode: StockAdjustMode,
    onDismiss: () -> Unit,
    onConfirm: (qty: Int, note: String) -> Unit
) {
    var qtyText by remember { mutableStateOf("1") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val title = if (mode == StockAdjustMode.ADD) "Tambah Stok Masuk" else "Kurangi Stok Manual"

    ShakifyDialog(
        title = title,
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
                onClick = {
                    val qty = qtyText.toIntOrNull() ?: 0
                    if (qty <= 0) {
                        errorMsg = "Jumlah harus lebih dari 0."
                    } else {
                        onConfirm(qty, note)
                    }
                },
                variant = ShakifyButtonVariant.PRIMARY,
                modifier = Modifier.weight(1f)
            )
        }
    ) {
        Text(
            text = "${item.name} (saat ini: ${formatStockCount(item.sealedQty)})",
            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
            color = TextSecondary
        )
        ShakifyTextField(
            value = qtyText,
            onValueChange = { input ->
                qtyText = input.filter { it.isDigit() }
                errorMsg = null
            },
            label = "Jumlah kaleng/botol",
            placeholder = "1",
            isNumeric = true,
            errorText = errorMsg,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        ShakifyTextField(
            value = note,
            onValueChange = { note = it },
            label = "Catatan (opsional)",
            placeholder = "Belanja stok baru"
        )
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun InventoryScreenPreview() {
    ShakifyTheme {
        InventoryScreen(
            state = UiState.Success(
                InventoryUiContent(
                    items = listOf(
                        InventoryItemEntity(
                            id = 1L,
                            name = "Formula 1 Shake Mix - Dutch Chocolate (550g)",
                            sealedQty = 3,
                            lowStockThreshold = 2
                        ),
                        InventoryItemEntity(
                            id = 2L,
                            name = "Herbal Aloe Concentrate - Original (473ml)",
                            sealedQty = 0,
                            lowStockThreshold = 2
                        )
                    ),
                    logs = emptyList(),
                    itemNameById = emptyMap(),
                    lowStockCount = 1
                )
            ),
            searchQuery = "",
            onSearchQueryChange = {},
            onBack = {},
            onRetry = {},
            onOpenCan = { _, _, _ -> },
            onAddStock = { _, _, _, _, _ -> },
            onReduceStock = { _, _, _, _, _ -> }
        )
    }
}
