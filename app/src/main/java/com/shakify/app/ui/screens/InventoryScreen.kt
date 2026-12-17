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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.text.font.FontWeight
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
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class InventorySubTab {
    STOCK_LIST,
    LOGS
}

private enum class StockAdjustMode {
    ADD,
    REDUCE
}

private val stockLogDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("in", "ID"))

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
                    InventoryTopBar(onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    LoadingStateView(message = "Memuat stok kaleng...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    InventoryTopBar(onBack = onBack)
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
                        InventoryTopBar(onBack = onBack)
                    }

                    item(key = "subtabs") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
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
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                label = { Text("Cari nama kaleng atau produk") },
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

                        if (content.items.isEmpty()) {
                            item(key = "empty_stock") {
                                EmptyStateView(
                                    icon = Icons.Rounded.Inventory2,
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
                                    icon = Icons.Rounded.History,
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
                text = "Stok Kaleng Segel",
                style = ShakifyTextStyles.pageTitle,
                color = ShakifyColors.TextPrimary
            )
            Text(
                text = "Pelacakan kaleng utuh 1:1 tanpa hitung scoop",
                style = ShakifyTextStyles.supporting,
                color = ShakifyColors.TextSecondary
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
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(ShakifyRadius.pill),
        color = if (selected) ShakifyColors.PrimarySoft else ShakifyColors.Surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ShakifyColors.Primary else ShakifyColors.Border
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = ShakifySpacing.space3, vertical = ShakifySpacing.space2)
        ) {
            Text(
                text = label,
                style = ShakifyTextStyles.button,
                color = if (selected) ShakifyColors.PrimaryStrong else ShakifyColors.TextPrimary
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = ShakifySpacing.space2)
                ) {
                    Text(
                        text = item.name,
                        style = ShakifyTextStyles.cardTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = "${item.sealedQty} kaleng/botol segel (batas menipis: ${item.lowStockThreshold})",
                        style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextSecondary
                    )
                }
                if (item.sealedQty <= 0) {
                    StatusChip(type = StatusChipType.SEGEL_KOSONG)
                } else if (item.sealedQty <= item.lowStockThreshold) {
                    StatusChip(type = StatusChipType.STOK_MENIPIS)
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
            ) {
                ShakifyButton(
                    text = "Stok Masuk",
                    onClick = onClickAdd,
                    leadingIcon = Icons.Rounded.Add,
                    variant = ShakifyButtonVariant.PRIMARY
                )
                ShakifyButton(
                    text = "Buka Kaleng",
                    onClick = onOpenCan,
                    enabled = item.sealedQty > 0,
                    leadingIcon = Icons.Rounded.LocalCafe,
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
    val dateLabel = remember(log.createdAt) {
        Instant.ofEpochMilli(log.createdAt)
            .atZone(ZoneId.systemDefault())
            .format(stockLogDateFormatter)
    }
    val typeLabel = when (log.type) {
        StockLogType.RESTOCK -> "Stok Masuk"
        StockLogType.OPEN_CAN -> "Buka Kaleng Seduh"
        StockLogType.RETAIL_SALE -> "Penjualan Retail"
        StockLogType.ADJUST -> "Penyesuaian"
    }
    val deltaText = if (log.qtyDelta > 0) "+${log.qtyDelta}" else log.qtyDelta.toString()
    val deltaColor = if (log.qtyDelta > 0) ShakifyColors.Success else ShakifyColors.Warning

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShakifyRadius.card),
        colors = CardDefaults.cardColors(containerColor = ShakifyColors.Surface),
        border = BorderStroke(1.dp, ShakifyColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifySpacing.space4),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = ShakifySpacing.space3),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = itemName,
                    style = ShakifyTextStyles.cardTitle,
                    color = ShakifyColors.TextPrimary
                )
                Text(
                    text = "$typeLabel - $dateLabel",
                    style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                    color = ShakifyColors.TextSecondary
                )
                if (log.note.isNotBlank()) {
                    Text(
                        text = log.note,
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextMuted
                    )
                }
            }
            Text(
                text = deltaText,
                style = ShakifyTextStyles.nominal.copy(fontWeight = FontWeight.Bold),
                color = deltaColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(ShakifyRadius.small))
                    .background(if (log.qtyDelta > 0) ShakifyColors.SuccessSoft else ShakifyColors.WarningSoft)
                    .padding(horizontal = ShakifySpacing.space3, vertical = ShakifySpacing.space1)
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShakifyColors.Surface,
        title = {
            Text(
                text = title,
                style = ShakifyTextStyles.sectionTitle,
                color = ShakifyColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)) {
                Text(
                    text = "${item.name} (saat ini: ${item.sealedQty})",
                    style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                    color = ShakifyColors.TextSecondary
                )
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { input ->
                        qtyText = input.filter { it.isDigit() }
                        errorMsg = null
                    },
                    label = { Text("Jumlah kaleng/botol") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan (opsional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let { msg ->
                    Text(
                        text = msg,
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.Error
                    )
                }
            }
        },
        confirmButton = {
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

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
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
