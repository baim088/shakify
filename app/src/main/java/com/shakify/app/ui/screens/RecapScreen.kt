package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme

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
            .background(ShakifyColors.Background)
    ) {
        when (state) {
            is UiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    RecapHeader(subtitle = "Tutup buku harian, stok kaleng, dan menu")
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    LoadingStateView(message = "Memuat rekap keuangan...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    RecapHeader(subtitle = "Tutup buku harian, stok kaleng, dan menu")
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    ErrorStateView(message = state.message, onRetry = onRetry)
                }
            }

            is UiState.Success -> {
                val content = state.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = ShakifySpacing.space5,
                        vertical = ShakifySpacing.space4
                    ),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                ) {
                    item(key = "header") {
                        RecapHeader(subtitle = content.periodDateLabel)
                    }

                    item(key = "period_tabs") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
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
                                icon = Icons.Rounded.Assessment,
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
                            style = ShakifyTextStyles.sectionTitle,
                            color = ShakifyColors.TextPrimary,
                            modifier = Modifier.padding(top = ShakifySpacing.space2)
                        )
                    }

                    item(key = "menu_inventory") {
                        RecapActionRowCard(
                            icon = Icons.Rounded.Inventory2,
                            title = "Manajemen Stok Kaleng",
                            subtitle = if (content.lowStockItems.isNotEmpty()) {
                                "${content.lowStockItems.size} item stok menipis dari ${content.totalInventoryCount} kaleng"
                            } else {
                                "${content.totalInventoryCount} item kaleng segel terpantau 1:1"
                            },
                            iconTint = ShakifyColors.Warning,
                            iconBackground = ShakifyColors.WarningSoft,
                            onClick = onOpenInventory
                        )
                    }

                    item(key = "menu_catalog") {
                        RecapActionRowCard(
                            icon = Icons.Rounded.RestaurantMenu,
                            title = "Master Menu & Harga",
                            subtitle = "${content.activeProductCount} dari ${content.totalProductCount} varian aktif di kasir",
                            iconTint = ShakifyColors.PrimaryStrong,
                            iconBackground = ShakifyColors.PrimarySoft,
                            onClick = onOpenCatalog
                        )
                    }

                    item(key = "menu_backup") {
                        RecapActionRowCard(
                            icon = Icons.Rounded.Backup,
                            title = "Backup & Restore Data",
                            subtitle = "Ekspor atau pulihkan database lokal (.db)",
                            iconTint = ShakifyColors.Success,
                            iconBackground = ShakifyColors.SuccessSoft,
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
            style = ShakifyTextStyles.pageTitle,
            color = ShakifyColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(ShakifySpacing.space1))
        Text(
            text = subtitle,
            style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
            color = ShakifyColors.TextSecondary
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

@Composable
private fun CashboxSummaryCard(content: RecapUiContent) {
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
                text = "Uang Masuk (${content.period.label})",
                style = ShakifyTextStyles.cardTitle,
                color = ShakifyColors.TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
            ) {
                MetricTile(
                    label = "Tunai di Laci",
                    amount = content.cashReceived,
                    containerColor = ShakifyColors.PastelMint,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Transfer Masuk",
                    amount = content.transferReceived,
                    containerColor = ShakifyColors.PastelLavender,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = ShakifyColors.Border)

            RecapKeyValueRow(
                label = "Total Uang Masuk",
                amount = content.cashReceived + content.transferReceived,
                amountColor = ShakifyColors.Success
            )
            RecapKeyValueRow(
                label = "Termasuk Pelunasan Kasbon Lama",
                amount = content.oldDebtRepaid,
                amountColor = ShakifyColors.TextSecondary
            )
            RecapKeyValueRow(
                label = "Kasbon Baru (${content.period.label})",
                amount = content.newDebtInPeriod,
                amountColor = ShakifyColors.Error
            )
        }
    }
}

@Composable
private fun SalesBreakdownCard(content: RecapUiContent) {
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ringkasan Penjualan",
                    style = ShakifyTextStyles.cardTitle,
                    color = ShakifyColors.TextPrimary
                )
                Text(
                    text = "${content.transactionCount} transaksi",
                    style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                    color = ShakifyColors.TextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(ShakifyRadius.small))
                        .background(ShakifyColors.PastelYellow)
                        .padding(ShakifySpacing.space3),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
                ) {
                    Text(
                        text = "Gelas / Porsi Terjual",
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
                    )
                    Text(
                        text = "${content.cupsSold} porsi",
                        style = ShakifyTextStyles.nominal,
                        color = ShakifyColors.TextPrimary
                    )
                }
                MetricTile(
                    label = "Total Omzet",
                    amount = content.servingRevenue + content.retailRevenue,
                    containerColor = ShakifyColors.PastelPeach,
                    modifier = Modifier.weight(1f)
                )
            }

            RecapKeyValueRow(
                label = "Omzet Seduhan & Booster",
                amount = content.servingRevenue,
                amountColor = ShakifyColors.TextPrimary
            )
            RecapKeyValueRow(
                label = "Omzet Produk Kaleng Utuh",
                amount = content.retailRevenue,
                amountColor = ShakifyColors.TextPrimary
            )
        }
    }
}

@Composable
private fun OutstandingDebtBanner(totalDebt: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ShakifyRadius.card))
            .background(ShakifyColors.ErrorSoft)
            .border(1.dp, ShakifyColors.Border, RoundedCornerShape(ShakifyRadius.card))
            .padding(ShakifySpacing.space4),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Total Kasbon Beredar (Semua Waktu)",
                style = ShakifyTextStyles.supporting.copy(fontWeight = FontWeight.SemiBold),
                color = ShakifyColors.Error
            )
            RupiahText(
                amount = totalDebt,
                style = ShakifyTextStyles.nominal,
                color = ShakifyColors.Error
            )
        }
    }
}

@Composable
private fun LowStockWarningCard(
    lowStockItems: List<InventoryItemEntity>,
    onOpenInventory: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShakifyRadius.card),
        colors = CardDefaults.cardColors(containerColor = ShakifyColors.WarningSoft),
        border = BorderStroke(1.dp, ShakifyColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifySpacing.space4),
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
        ) {
            Text(
                text = "Peringatan Stok Kaleng Menipis (${lowStockItems.size})",
                style = ShakifyTextStyles.cardTitle.copy(fontFeatureSettings = "tnum"),
                color = ShakifyColors.Warning
            )
            lowStockItems.take(4).forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.name,
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = ShakifySpacing.space2)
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
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.Warning
                )
            }
            Spacer(modifier = Modifier.height(ShakifySpacing.space1))
            ShakifyButton(
                text = "Kelola Stok Kaleng",
                onClick = onOpenInventory,
                leadingIcon = Icons.Rounded.Inventory2,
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
            .clip(RoundedCornerShape(ShakifyRadius.small))
            .background(containerColor)
            .padding(ShakifySpacing.space3),
        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
    ) {
        Text(
            text = label,
            style = ShakifyTextStyles.supporting,
            color = ShakifyColors.TextSecondary
        )
        RupiahText(
            amount = amount,
            style = ShakifyTextStyles.nominal,
            color = ShakifyColors.TextPrimary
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
            style = ShakifyTextStyles.supporting,
            color = ShakifyColors.TextSecondary,
            modifier = Modifier
                .weight(1f)
                .padding(end = ShakifySpacing.space2)
        )
        RupiahText(
            amount = amount,
            style = ShakifyTextStyles.cardTitle,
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
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp),
        shape = RoundedCornerShape(ShakifyRadius.card),
        colors = CardDefaults.cardColors(containerColor = ShakifyColors.Surface),
        border = BorderStroke(1.dp, ShakifyColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifySpacing.space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(ShakifyRadius.small))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = ShakifyTextStyles.cardTitle,
                    color = ShakifyColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                    color = ShakifyColors.TextSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Buka $title",
                tint = ShakifyColors.TextMuted
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun RecapScreenPreview() {
    ShakifyTheme {
        RecapScreen(
            state = UiState.Success(
                RecapUiContent(
                    period = RecapPeriod.TODAY,
                    periodDateLabel = "Tutup buku hari ini (17/12/2026)",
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
