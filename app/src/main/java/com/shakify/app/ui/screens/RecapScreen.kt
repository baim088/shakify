package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DebtBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.LowStockBackground
import com.shakify.app.ui.theme.LowStockForeground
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

@Composable
fun RecapScreen(
    state: UiState<RecapUiContent>,
    selectedPeriod: RecapPeriod,
    onSelectPeriod: (RecapPeriod) -> Unit,
    onRetry: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        when (state) {
            is UiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    RecapHeader(subtitle = "Tutup buku harian, stok kaleng, dan menu")
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    LoadingStateView(message = "Memuat rekap keuangan...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    RecapHeader(subtitle = "Tutup buku harian, stok kaleng, dan menu")
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    ErrorStateView(message = state.message, onRetry = onRetry)
                }
            }

            is UiState.Success -> {
                val content = state.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(ShakifyDimensions.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
                ) {
                    item(key = "header") {
                        RecapHeader(subtitle = content.periodDateLabel)
                    }

                    item(key = "period_tabs") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                        ) {
                            RecapPeriod.entries.forEach { period ->
                                RecapPeriodPill(
                                    label = period.label,
                                    selected = selectedPeriod == period,
                                    onClick = { onSelectPeriod(period) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (content.transactionCount == 0 && content.cashReceived == 0L && content.transferReceived == 0L) {
                        item(key = "empty_period") {
                            EmptyStateView(
                                icon = Icons.Outlined.BarChart,
                                title = "Belum ada transaksi ${content.period.label.lowercase()}",
                                description = "Ringkasan uang tunai laci, transfer masuk, pelunasan kasbon, dan porsi terjual akan tampil otomatis setelah ada transaksi."
                            )
                        }
                    } else {
                        item(key = "cashbox_summary") {
                            CashboxSummaryCard(content = content)
                        }

                        item(key = "sales_breakdown") {
                            SalesBreakdownCard(content = content)
                        }
                    }

                    if (content.totalOutstandingDebt > 0L) {
                        item(key = "outstanding_debt") {
                            OutstandingDebtBanner(totalDebt = content.totalOutstandingDebt)
                        }
                    }

                    if (content.lowStockItems.isNotEmpty()) {
                        item(key = "low_stock_alert") {
                            LowStockWarningCard(
                                lowStockItems = content.lowStockItems,
                                onOpenInventory = onOpenInventory
                            )
                        }
                    }

                    item(key = "menu_header") {
                        Text(
                            text = "Pengaturan & Operasional",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextCharcoal,
                            modifier = Modifier.padding(top = ShakifyDimensions.spaceSm)
                        )
                    }

                    item(key = "menu_inventory") {
                        RecapActionRowCard(
                            icon = Icons.Outlined.Inventory2,
                            title = "Manajemen Stok Kaleng",
                            subtitle = if (content.lowStockItems.isNotEmpty()) {
                                "${content.lowStockItems.size} item stok menipis dari ${content.totalInventoryCount} kaleng"
                            } else {
                                "${content.totalInventoryCount} item kaleng segel terpantau 1:1"
                            },
                            iconTint = LowStockForeground,
                            iconBackground = LowStockBackground,
                            onClick = onOpenInventory
                        )
                    }

                    item(key = "menu_catalog") {
                        RecapActionRowCard(
                            icon = Icons.Outlined.RestaurantMenu,
                            title = "Master Menu & Harga",
                            subtitle = "${content.activeProductCount} dari ${content.totalProductCount} varian aktif di kasir",
                            iconTint = PrimaryGreen,
                            iconBackground = PrimaryContainer,
                            onClick = onOpenCatalog
                        )
                    }

                    item(key = "menu_backup") {
                        RecapActionRowCard(
                            icon = Icons.Outlined.Backup,
                            title = "Backup & Restore",
                            subtitle = "Ekspor atau pulihkan database lokal (.db)",
                            iconTint = PaidForeground,
                            iconBackground = PaidBackground,
                            onClick = onOpenBackup
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecapHeader(subtitle: String) {
    Column {
        Text(
            text = "Rekap",
            style = MaterialTheme.typography.headlineMedium,
            color = TextCharcoal
        )
        Spacer(modifier = Modifier.height(ShakifyDimensions.spaceXs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
            color = TextSecondary
        )
    }
}

@Composable
private fun RecapPeriodPill(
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
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) OnPrimaryContainer else TextCharcoal
            )
        }
    }
}

@Composable
private fun CashboxSummaryCard(content: RecapUiContent) {
    ShakifyCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Text(
                text = "Uang Masuk (${content.period.label})",
                style = MaterialTheme.typography.titleMedium,
                color = TextCharcoal
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
            ) {
                MetricTile(
                    label = "Uang Tunai di Laci",
                    amount = content.cashReceived,
                    containerColor = PrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Transfer Masuk",
                    amount = content.transferReceived,
                    containerColor = SurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)

            RecapKeyValueRow(
                label = "Total Uang Masuk",
                amount = content.cashReceived + content.transferReceived,
                amountColor = PaidForeground
            )
            RecapKeyValueRow(
                label = "Pelunasan Kasbon Lama",
                amount = content.oldDebtRepaid,
                amountColor = TextSecondary
            )
            RecapKeyValueRow(
                label = "Kasbon Baru (${content.period.label})",
                amount = content.newDebtInPeriod,
                amountColor = DebtForeground
            )
        }
    }
}

@Composable
private fun SalesBreakdownCard(content: RecapUiContent) {
    ShakifyCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ringkasan Penjualan",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextCharcoal
                )
                Text(
                    text = "${content.transactionCount} transaksi",
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = TextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                        .background(SurfaceVariant)
                        .padding(ShakifyDimensions.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
                ) {
                    Text(
                        text = "Total Porsi Keluar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "${content.cupsSold} porsi",
                        style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                        color = TextCharcoal
                    )
                }
                MetricTile(
                    label = "Total Omzet",
                    amount = content.servingRevenue + content.retailRevenue,
                    containerColor = PrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            RecapKeyValueRow(
                label = "Omzet Seduhan & Booster",
                amount = content.servingRevenue,
                amountColor = TextCharcoal
            )
            RecapKeyValueRow(
                label = "Omzet Produk Utuh",
                amount = content.retailRevenue,
                amountColor = TextCharcoal
            )
        }
    }
}

@Composable
private fun OutstandingDebtBanner(totalDebt: Long) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ShakifyDimensions.radiusCard))
            .background(DebtBackground)
            .padding(ShakifyDimensions.cardPadding),
        verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
    ) {
        Text(
            text = "Total Kasbon Beredar (Semua Waktu)",
            style = MaterialTheme.typography.titleSmall,
            color = DebtForeground
        )
        RupiahText(
            amount = totalDebt,
            style = MaterialTheme.typography.headlineSmall,
            color = DebtForeground
        )
    }
}

@Composable
private fun LowStockWarningCard(
    lowStockItems: List<InventoryItemEntity>,
    onOpenInventory: () -> Unit
) {
    ShakifyCard(
        containerColor = LowStockBackground,
        borderColor = BorderSubtle
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
        ) {
            Text(
                text = "Peringatan Stok Kaleng Menipis (${lowStockItems.size})",
                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                color = LowStockForeground
            )
            lowStockItems.take(4).forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextCharcoal,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = ShakifyDimensions.spaceSm)
                    )
                    StatusChip(
                        type = if (item.sealedQty <= 0) StatusChipType.SEGEL_KOSONG else StatusChipType.STOK_MENIPIS,
                        label = if (item.sealedQty <= 0) "Segel 0" else "Sisa ${item.sealedQty}"
                    )
                }
            }
            if (lowStockItems.size > 4) {
                Text(
                    text = "Dan ${lowStockItems.size - 4} item lainnya",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LowStockForeground
                )
            }
            Spacer(modifier = Modifier.height(ShakifyDimensions.spaceXs))
            ShakifyButton(
                text = "Kelola Stok Kaleng",
                onClick = onOpenInventory,
                leadingIcon = Icons.Outlined.Inventory2,
                variant = ShakifyButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    amount: Long,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
            .background(containerColor)
            .padding(ShakifyDimensions.spaceMd),
        verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        RupiahText(
            amount = amount,
            style = MaterialTheme.typography.titleLarge,
            color = TextCharcoal
        )
    }
}

@Composable
private fun RecapKeyValueRow(
    label: String,
    amount: Long,
    amountColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier
                .weight(1f)
                .padding(end = ShakifyDimensions.spaceSm)
        )
        RupiahText(
            amount = amount,
            style = MaterialTheme.typography.titleSmall,
            color = amountColor
        )
    }
}

@Composable
private fun RecapActionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    iconBackground: Color,
    onClick: () -> Unit
) {
    ShakifyCard(
        onClick = onClick,
        modifier = Modifier.heightIn(min = ShakifyDimensions.touchMin)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(ShakifyDimensions.iconDefault)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextCharcoal
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Buka $title",
                tint = TextSecondary
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun RecapScreenPreview() {
    ShakifyTheme {
        RecapScreen(
            state = UiState.Success(
                RecapUiContent(
                    period = RecapPeriod.TODAY,
                    periodDateLabel = "Tutup buku hari ini (18/12/2026)",
                    cashReceived = 180000L,
                    transferReceived = 95000L,
                    oldDebtRepaid = 45000L,
                    newDebtInPeriod = 50000L,
                    totalOutstandingDebt = 120000L,
                    cupsSold = 6,
                    transactionCount = 7,
                    servingRevenue = 280000L,
                    retailRevenue = 0L,
                    lowStockItems = listOf(
                        InventoryItemEntity(
                            id = 1L,
                            name = "Formula 1 Shake Mix - Dutch Chocolate (550g)",
                            sealedQty = 0,
                            lowStockThreshold = 2
                        )
                    ),
                    activeProductCount = 34,
                    totalProductCount = 34,
                    totalInventoryCount = 15
                )
            ),
            selectedPeriod = RecapPeriod.TODAY,
            onSelectPeriod = {},
            onRetry = {},
            onOpenInventory = {},
            onOpenCatalog = {},
            onOpenBackup = {}
        )
    }
}
