package com.shakify.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.OrderType
import com.shakify.app.data.local.entity.PaymentMethod
import com.shakify.app.data.local.entity.PaymentStatus
import com.shakify.app.data.local.entity.TransactionEntity
import com.shakify.app.data.local.entity.TransactionItemEntity
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.IndonesianLocale
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyDialog
import com.shakify.app.ui.components.ShakifyIcons
import com.shakify.app.ui.components.ShakifyTabItem
import com.shakify.app.ui.components.ShakifyTabLayout
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.components.formatRupiah
import com.shakify.app.ui.components.formatTimeIndo
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DebtBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.LowStockBackground
import com.shakify.app.ui.theme.LowStockForeground
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val todayDateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", IndonesianLocale)

private enum class TodayQueueTab {
    ACTIVE,
    COMPLETED
}

@Composable
fun TodayScreen(
    state: UiState<TodayUiContent>,
    onRetry: () -> Unit,
    onOpenNewOrder: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUnpaid: () -> Unit,
    onOpenInventory: () -> Unit,
    onMarkOrderDone: (Long) -> Unit,
    onReopenOrder: (Long) -> Unit,
    onSettleTransaction: (Long, PaymentMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(TodayQueueTab.ACTIVE) }
    var settleTarget by remember { mutableStateOf<TransactionWithDetails?>(null) }
    var detailTarget by remember { mutableStateOf<TransactionWithDetails?>(null) }
    val todayFormatted = remember { LocalDate.now().format(todayDateFormatter) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (state is UiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = onOpenNewOrder,
                    shape = RoundedCornerShape(ShakifyDimensions.radiusControl),
                    containerColor = PrimaryGreen,
                    contentColor = OnPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 2.dp,
                        focusedElevation = 2.dp,
                        hoveredElevation = 2.dp
                    ),
                    modifier = Modifier.heightIn(min = ShakifyDimensions.ctaMin),
                    icon = {
                        Icon(
                            imageVector = ShakifyIcons.Plus,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = "Order Baru",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }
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
                    BerandaHeader(dateLabel = todayFormatted, onOpenSettings = onOpenSettings)
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    LoadingStateView(message = "Memuat beranda hari ini...")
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
                    BerandaHeader(dateLabel = todayFormatted, onOpenSettings = onOpenSettings)
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    ErrorStateView(
                        message = state.message,
                        onRetry = onRetry
                    )
                }
            }

            is UiState.Success -> {
                val content = state.data
                val displayedOrders = if (activeTab == TodayQueueTab.ACTIVE) {
                    content.activeQueue
                } else {
                    content.completedToday
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(
                        start = ShakifyDimensions.screenPadding,
                        end = ShakifyDimensions.screenPadding,
                        top = ShakifyDimensions.spaceLg,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
                ) {
                    item(key = "header") {
                        BerandaHeader(
                            dateLabel = todayFormatted,
                            onOpenSettings = onOpenSettings
                        )
                    }

                    item(key = "dashboard_metrics") {
                        BerandaDashboardGrid(
                            metrics = content.metrics,
                            onOpenUnpaid = onOpenUnpaid
                        )
                    }

                    if (content.metrics.lowStockItems.isNotEmpty()) {
                        item(key = "low_stock_banner") {
                            BerandaLowStockBanner(
                                items = content.metrics.lowStockItems,
                                onClick = onOpenInventory
                            )
                        }
                    }

                    item(key = "queue_tabs") {
                        ShakifyTabLayout(
                            items = listOf(
                                ShakifyTabItem(TodayQueueTab.ACTIVE, "Antrean (${content.activeQueue.size})"),
                                ShakifyTabItem(TodayQueueTab.COMPLETED, "Selesai (${content.completedToday.size})")
                            ),
                            selectedValue = activeTab,
                            onSelect = { activeTab = it },
                            modifier = Modifier.padding(top = ShakifyDimensions.spaceXs)
                        )
                    }

                    if (content.activeQueue.isEmpty() && content.completedToday.isEmpty()) {
                        item(key = "empty_all") {
                            EmptyStateView(
                                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                                title = "Belum ada pesanan hari ini",
                                description = "Catat order minuman atau kaleng utuh untuk memantau antrean penyajian dan pembayaran hari ini.",
                                actionLabel = "Order Baru",
                                actionIcon = ShakifyIcons.Plus,
                                onAction = onOpenNewOrder
                            )
                        }
                    } else if (displayedOrders.isEmpty()) {
                        item(key = "empty_tab") {
                            if (activeTab == TodayQueueTab.ACTIVE) {
                                EmptyStateView(
                                    icon = ShakifyIcons.Check,
                                    title = "Semua pesanan sudah selesai",
                                    description = "Pesanan yang telah diselesaikan tersimpan di tab Selesai.",
                                    actionLabel = "Order Baru",
                                    actionIcon = ShakifyIcons.Plus,
                                    onAction = onOpenNewOrder
                                )
                            } else {
                                EmptyStateView(
                                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    title = "Belum ada pesanan selesai",
                                    description = "Pesanan yang ditandai Selesai atau pembelian produk utuh akan muncul di sini."
                                )
                            }
                        }
                    } else {
                        items(
                            items = displayedOrders,
                            key = { "${activeTab.name}_${it.transaction.id}" }
                        ) { order ->
                            TodayOrderCard(
                                details = order,
                                onOpenDetail = { detailTarget = order },
                                onMarkDone = { onMarkOrderDone(order.transaction.id) },
                                onClickSettle = { settleTarget = order }
                            )
                        }
                    }
                }
            }
        }
    }

    detailTarget?.let { target ->
        OrderDetailDialog(
            details = target,
            onDismiss = { detailTarget = null },
            onMarkDone = {
                onMarkOrderDone(target.transaction.id)
                detailTarget = null
            },
            onReopenOrder = {
                onReopenOrder(target.transaction.id)
                detailTarget = null
            },
            onClickSettle = {
                detailTarget = null
                settleTarget = target
            }
        )
    }

    settleTarget?.let { target ->
        QuickSettleDialog(
            details = target,
            onDismiss = { settleTarget = null },
            onSelectMethod = { method ->
                onSettleTransaction(target.transaction.id, method)
                settleTarget = null
            }
        )
    }
}

@Composable
private fun BerandaHeader(
    dateLabel: String,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = ShakifyDimensions.spaceSm)
        ) {
            Text(
                text = "Beranda",
                style = MaterialTheme.typography.headlineMedium,
                color = TextCharcoal
            )
            Spacer(modifier = Modifier.height(ShakifyDimensions.spaceXs))
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                color = TextSecondary
            )
        }
        ShakifyButton(
            text = "Pengaturan",
            onClick = onOpenSettings,
            leadingIcon = ShakifyIcons.Settings,
            variant = ShakifyButtonVariant.SECONDARY
        )
    }
}

@Composable
private fun BerandaDashboardGrid(
    metrics: TodaySummaryMetrics,
    onOpenUnpaid: () -> Unit
) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val singleColumn = maxWidth < 330.dp || fontScale >= 1.2f
        if (singleColumn) {
            Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)) {
                IncomeMetricCard(metrics = metrics)
                OrdersMetricCard(metrics = metrics)
                QueueMetricCard(metrics = metrics)
                OutstandingDebtMetricCard(metrics = metrics, onClick = onOpenUnpaid)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
                ) {
                    IncomeMetricCard(metrics = metrics, modifier = Modifier.weight(1f))
                    OrdersMetricCard(metrics = metrics, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
                ) {
                    QueueMetricCard(metrics = metrics, modifier = Modifier.weight(1f))
                    OutstandingDebtMetricCard(
                        metrics = metrics,
                        onClick = onOpenUnpaid,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun IncomeMetricCard(
    metrics: TodaySummaryMetrics,
    modifier: Modifier = Modifier
) {
    DashboardStatCard(
        label = "Uang Masuk",
        subtext = if (metrics.kasbonToday > 0L) {
            "Omzet ${formatRupiah(metrics.totalOmzet)}"
        } else {
            "Tunai & transfer"
        },
        modifier = modifier
    ) {
        RupiahText(
            amount = metrics.paidReceivedToday,
            style = MaterialTheme.typography.titleLarge,
            color = PrimaryGreen
        )
    }
}

@Composable
private fun OrdersMetricCard(
    metrics: TodaySummaryMetrics,
    modifier: Modifier = Modifier
) {
    DashboardStatCard(
        label = "Order Hari Ini",
        subtext = "${metrics.cupsSoldToday} gelas terjual",
        modifier = modifier
    ) {
        Text(
            text = "${metrics.totalOrders} order",
            style = MaterialTheme.typography.titleLarge.tabularNumbers(),
            color = TextCharcoal
        )
    }
}

@Composable
private fun QueueMetricCard(
    metrics: TodaySummaryMetrics,
    modifier: Modifier = Modifier
) {
    DashboardStatCard(
        label = "Antrean Saji",
        subtext = if (metrics.activeQueueCount > 0) "Menunggu saji" else "Semua selesai",
        modifier = modifier
    ) {
        Text(
            text = "${metrics.activeQueueCount} antrean",
            style = MaterialTheme.typography.titleLarge.tabularNumbers(),
            color = TextCharcoal
        )
    }
}

@Composable
private fun OutstandingDebtMetricCard(
    metrics: TodaySummaryMetrics,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasDebt = metrics.totalOutstandingDebt > 0L
    DashboardStatCard(
        label = "Total Kasbon",
        subtext = if (metrics.unpaidCustomerCount > 0) {
            "${metrics.unpaidCustomerCount} pelanggan"
        } else {
            "Tidak ada kasbon"
        },
        containerColor = if (hasDebt) DebtBackground else SurfaceWhite,
        borderColor = if (hasDebt) DebtForeground else BorderSubtle,
        onClick = onClick,
        modifier = modifier
    ) {
        RupiahText(
            amount = metrics.totalOutstandingDebt,
            style = MaterialTheme.typography.titleLarge,
            color = if (hasDebt) DebtForeground else TextCharcoal
        )
    }
}

@Composable
private fun DashboardStatCard(
    label: String,
    subtext: String,
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    borderColor: Color = BorderSubtle,
    onClick: (() -> Unit)? = null,
    valueContent: @Composable () -> Unit
) {
    ShakifyCard(
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            valueContent()
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun BerandaLowStockBanner(
    items: List<InventoryItemEntity>,
    onClick: () -> Unit
) {
    val previewNames = items.take(2).joinToString(", ") { it.name }
    val suffix = if (items.size > 2) ", +${items.size - 2} lainnya" else ""
    ShakifyCard(
        containerColor = LowStockBackground,
        borderColor = LowStockForeground,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = LowStockForeground
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${items.size} kaleng segel menipis",
                    style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                    color = LowStockForeground
                )
                Text(
                    text = "$previewNames$suffix",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextCharcoal
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Buka stok kaleng",
                tint = LowStockForeground
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayOrderCard(
    details: TransactionWithDetails,
    onOpenDetail: () -> Unit,
    onMarkDone: () -> Unit,
    onClickSettle: () -> Unit
) {
    val tx = details.transaction
    val timeLabel = remember(tx.date) { formatTimeIndo(tx.date) }
    val primaryItem = details.items.firstOrNull()
    val extraItemCount = (details.items.size - 1).coerceAtLeast(0)
    val summarySubtext = remember(details.items) { buildOrderCardSubtext(details.items) }

    ShakifyCard(onClick = onOpenDetail) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = details.customer.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextCharcoal
                    )
                    Text(
                        text = "Pukul $timeLabel",
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
                ) {
                    if (tx.orderType == OrderType.TAKE_AWAY) {
                        StatusChip(type = StatusChipType.BUNGKUS)
                    }
                    when (tx.paymentStatus) {
                        PaymentStatus.PAID -> StatusChip(type = StatusChipType.LUNAS)
                        PaymentStatus.PARTIAL -> StatusChip(type = StatusChipType.CICIL)
                        PaymentStatus.UNPAID -> StatusChip(type = StatusChipType.KASBON)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)) {
                Text(
                    text = if (primaryItem != null) {
                        "${primaryItem.qty}x ${primaryItem.productNameSnapshot}"
                    } else {
                        "Pesanan"
                    },
                    style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                    color = TextCharcoal
                )
                val highlightSummary = buildString {
                    if (summarySubtext.isNotBlank()) append(summarySubtext)
                    if (extraItemCount > 0) {
                        if (isNotEmpty()) append(" • ")
                        append("+$extraItemCount item lainnya")
                    }
                }
                if (highlightSummary.isNotBlank()) {
                    Text(
                        text = highlightSummary,
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
                Text(
                    text = "Lihat detail pesanan",
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryGreen
                )
            }

            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.padding(end = ShakifyDimensions.spaceSm)) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    RupiahText(
                        amount = tx.totalAmount,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
                ) {
                    if (tx.paymentStatus != PaymentStatus.PAID) {
                        ShakifyButton(
                            text = "Bayar",
                            onClick = onClickSettle,
                            leadingIcon = ShakifyIcons.Wallet,
                            variant = ShakifyButtonVariant.SECONDARY
                        )
                    }
                    if (!tx.isServingDone) {
                        ShakifyButton(
                            text = "Selesai",
                            onClick = onMarkDone,
                            leadingIcon = ShakifyIcons.Check,
                            variant = ShakifyButtonVariant.PRIMARY
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderDetailDialog(
    details: TransactionWithDetails,
    onDismiss: () -> Unit,
    onMarkDone: () -> Unit,
    onReopenOrder: () -> Unit,
    onClickSettle: () -> Unit
) {
    val tx = details.transaction
    val timeLabel = remember(tx.date) { formatTimeIndo(tx.date) }

    ShakifyDialog(
        title = "Detail Pesanan",
        onDismiss = onDismiss,
        actions = {
            ShakifyButton(
                text = "Tutup",
                onClick = onDismiss,
                variant = ShakifyButtonVariant.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            if (tx.paymentStatus != PaymentStatus.PAID) {
                ShakifyButton(
                    text = "Bayar",
                    onClick = onClickSettle,
                    leadingIcon = ShakifyIcons.Wallet,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
            } else if (!tx.isServingDone) {
                ShakifyButton(
                    text = "Selesai",
                    onClick = onMarkDone,
                    leadingIcon = ShakifyIcons.Check,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = details.customer.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextCharcoal
                    )
                    Text(
                        text = "Pukul $timeLabel",
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
                ) {
                    if (tx.orderType == OrderType.TAKE_AWAY) {
                        StatusChip(type = StatusChipType.BUNGKUS)
                    }
                    when (tx.paymentStatus) {
                        PaymentStatus.PAID -> StatusChip(type = StatusChipType.LUNAS)
                        PaymentStatus.PARTIAL -> StatusChip(type = StatusChipType.CICIL)
                        PaymentStatus.UNPAID -> StatusChip(type = StatusChipType.KASBON)
                    }
                }
            }

            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)

            Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
                details.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = ShakifyDimensions.spaceSm)
                        ) {
                            Text(
                                text = "${item.qty}x ${item.productNameSnapshot}",
                                style = MaterialTheme.typography.bodyLarge.tabularNumbers(),
                                color = TextCharcoal
                            )
                            if (item.variantNote.isNotBlank()) {
                                Text(
                                    text = item.variantNote,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        RupiahText(
                            amount = item.unitPrice * item.qty,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextCharcoal
                        )
                    }
                }
            }

            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Tagihan",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary
                )
                RupiahText(
                    amount = tx.totalAmount,
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryGreen
                )
            }

            if (tx.isServingDone && tx.orderType != OrderType.RETAIL_ONLY) {
                ShakifyButton(
                    text = "Kembalikan ke Antrean",
                    onClick = onReopenOrder,
                    leadingIcon = ShakifyIcons.RefreshCw,
                    variant = ShakifyButtonVariant.GHOST,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun buildOrderCardSubtext(items: List<TransactionItemEntity>): String {
    val firstNote = items.firstOrNull()?.variantNote.orEmpty().trim()
    if (firstNote.isBlank()) return ""
    // Keep only concise flavor/ice highlights on the card surface.
    val parts = firstNote.split(",")
        .map { it.trim() }
        .filter { part ->
            part.startsWith("Rasa:", ignoreCase = true) ||
                part.startsWith("Shake:", ignoreCase = true) ||
                part.startsWith("Varian", ignoreCase = true)
        }
    return (if (parts.isNotEmpty()) parts.take(2).joinToString(" • ") else firstNote)
}

@Composable
private fun QuickSettleDialog(
    details: TransactionWithDetails,
    onDismiss: () -> Unit,
    onSelectMethod: (PaymentMethod) -> Unit
) {
    val remaining = (details.transaction.totalAmount - details.transaction.paidAmount).coerceAtLeast(0L)
    ShakifyDialog(
        title = "Lunasi Tagihan ${details.customer.name}",
        onDismiss = onDismiss,
        actions = {
            ShakifyButton(
                text = "Batal",
                onClick = onDismiss,
                variant = ShakifyButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Text(
            text = "Pilih metode pembayaran untuk pelunasan sebesar:",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        RupiahText(
            amount = remaining,
            style = MaterialTheme.typography.headlineSmall,
            color = PrimaryGreen
        )
        Spacer(modifier = Modifier.height(ShakifyDimensions.spaceSm))
        ShakifyButton(
            text = "Uang Tunai",
            onClick = { onSelectMethod(PaymentMethod.CASH) },
            leadingIcon = ShakifyIcons.Wallet,
            variant = ShakifyButtonVariant.PRIMARY,
            modifier = Modifier.fillMaxWidth()
        )
        ShakifyButton(
            text = "Transfer",
            onClick = { onSelectMethod(PaymentMethod.TRANSFER) },
            leadingIcon = ShakifyIcons.Check,
            variant = ShakifyButtonVariant.SECONDARY,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun TodayScreenPreview() {
    val sampleCustomer = CustomerEntity(id = 1L, name = "Ibu Sari")
    val sampleTx = TransactionEntity(
        id = 1L,
        customerId = 1L,
        orderType = OrderType.DINE_IN,
        date = System.currentTimeMillis(),
        totalAmount = 45000L,
        paidAmount = 0L,
        paymentStatus = PaymentStatus.UNPAID,
        serveAloe = false,
        serveTea = false,
        serveShake = false,
        isServingDone = false
    )
    val sampleItems = listOf(
        TransactionItemEntity(
            id = 1L,
            transactionId = 1L,
            productId = 1L,
            productNameSnapshot = "Paket Harian Lengkap",
            qty = 1,
            unitPrice = 45000L,
            variantNote = "Shake: Pakai Es Batu, Rasa: Dutch Chocolate"
        )
    )
    val sampleQueue = listOf(TransactionWithDetails(sampleTx, sampleCustomer, sampleItems))
    ShakifyTheme {
        TodayScreen(
            state = UiState.Success(
                TodayUiContent(
                    activeQueue = sampleQueue,
                    completedToday = emptyList(),
                    metrics = TodaySummaryMetrics(
                        totalOrders = 3,
                        activeQueueCount = 1,
                        totalOmzet = 135000L,
                        paidReceivedToday = 90000L,
                        kasbonToday = 45000L,
                        cupsSoldToday = 3,
                        totalOutstandingDebt = 45000L,
                        unpaidCustomerCount = 1
                    ),
                    customers = listOf(sampleCustomer),
                    activeProducts = emptyList(),
                    inventoryById = emptyMap()
                )
            ),
            onRetry = {},
            onOpenNewOrder = {},
            onOpenSettings = {},
            onOpenUnpaid = {},
            onOpenInventory = {},
            onMarkOrderDone = {},
            onReopenOrder = {},
            onSettleTransaction = { _, _ -> }
        )
    }
}
