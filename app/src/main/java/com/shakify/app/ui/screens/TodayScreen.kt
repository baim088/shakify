package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import com.shakify.app.ui.components.StageCheckbox
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.components.formatRupiah
import com.shakify.app.ui.components.formatTimeIndo
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.BorderControl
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

@Composable
fun TodayScreen(
    state: UiState<TodayUiContent>,
    onRetry: () -> Unit,
    onOpenNewOrder: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUnpaid: () -> Unit,
    onOpenInventory: () -> Unit,
    onToggleStage: (TransactionWithDetails, ServingStage, Boolean) -> Unit,
    onMarkTakeAwayDone: (Long) -> Unit,
    onSettleTransaction: (Long, PaymentMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    var settleTarget by remember { mutableStateOf<TransactionWithDetails?>(null) }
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
                            imageVector = Icons.Rounded.Add,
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

                    if (content.activeQueue.isEmpty() && content.completedToday.isEmpty()) {
                        item(key = "empty") {
                            EmptyStateView(
                                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                                title = "Belum ada antrean aktif",
                                description = "Catat order minuman atau kaleng utuh untuk memantau tahapan seduh Aloe, Teh, dan Shake.",
                                actionLabel = "Order Baru",
                                actionIcon = Icons.Rounded.Add,
                                onAction = onOpenNewOrder
                            )
                        }
                    } else {
                        if (content.activeQueue.isNotEmpty()) {
                            item(key = "active_header") {
                                Text(
                                    text = "Antrean Saji (${content.activeQueue.size})",
                                    style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                                    color = TextCharcoal,
                                    modifier = Modifier.padding(top = ShakifyDimensions.spaceSm)
                                )
                            }
                            items(
                                items = content.activeQueue,
                                key = { "active_${it.transaction.id}" }
                            ) { order ->
                                TodayOrderCard(
                                    details = order,
                                    onToggleStage = { stage, checked ->
                                        onToggleStage(order, stage, checked)
                                    },
                                    onMarkTakeAwayDone = {
                                        onMarkTakeAwayDone(order.transaction.id)
                                    },
                                    onClickSettle = { settleTarget = order }
                                )
                            }
                        }

                        if (content.completedToday.isNotEmpty()) {
                            item(key = "done_header") {
                                Text(
                                    text = "Selesai Hari Ini (${content.completedToday.size})",
                                    style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                                    color = TextCharcoal,
                                    modifier = Modifier.padding(top = ShakifyDimensions.spaceSm)
                                )
                            }
                            items(
                                items = content.completedToday,
                                key = { "done_${it.transaction.id}" }
                            ) { order ->
                                TodayOrderCard(
                                    details = order,
                                    onToggleStage = { stage, checked ->
                                        onToggleStage(order, stage, checked)
                                    },
                                    onMarkTakeAwayDone = {
                                        onMarkTakeAwayDone(order.transaction.id)
                                    },
                                    onClickSettle = { settleTarget = order }
                                )
                            }
                        }
                    }
                }
            }
        }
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
        val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
        Surface(
            onClick = onOpenSettings,
            shape = shape,
            color = SurfaceWhite,
            border = BorderStroke(ShakifyDimensions.borderWidth, BorderControl),
            modifier = Modifier
                .heightIn(min = ShakifyDimensions.touchMin)
                .clip(shape)
                .semantics { role = Role.Button }
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = ShakifyDimensions.spaceMd,
                    vertical = ShakifyDimensions.spaceSm
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Pengaturan",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextCharcoal
                )
            }
        }
    }
}

@Composable
private fun BerandaDashboardGrid(
    metrics: TodaySummaryMetrics,
    onOpenUnpaid: () -> Unit
) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val singleColumn = maxWidth < 310.dp || fontScale >= 1.25f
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
        label = "Uang Masuk Hari Ini",
        subtext = if (metrics.kasbonToday > 0L) {
            "Omzet ${formatRupiah(metrics.totalOmzet)}"
        } else {
            "Tunai & transfer hari ini"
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
        label = "Order & Gelas",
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
        label = "Sedang Diseduh",
        subtext = if (metrics.activeQueueCount > 0) "Menunggu penyajian" else "Semua selesai",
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
        label = "Kasbon Beredar",
        subtext = if (metrics.unpaidCustomerCount > 0) {
            "${metrics.unpaidCustomerCount} pelanggan belum lunas"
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
    onToggleStage: (ServingStage, Boolean) -> Unit,
    onMarkTakeAwayDone: () -> Unit,
    onClickSettle: () -> Unit
) {
    val tx = details.transaction
    val timeLabel = remember(tx.date) { formatTimeIndo(tx.date) }
    val requiredStages = remember(details.items) { requiredStagesForItems(details.items) }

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
                            color = TextSecondary
                        )
                    }
                }
            }

            if (tx.orderType == OrderType.DINE_IN) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                ) {
                    if (requiredStages.contains(ServingStage.ALOE)) {
                        StageCheckbox(
                            label = "Aloe",
                            checked = tx.serveAloe,
                            onCheckedChange = { onToggleStage(ServingStage.ALOE, it) }
                        )
                    }
                    if (requiredStages.contains(ServingStage.TEA)) {
                        StageCheckbox(
                            label = "Teh",
                            checked = tx.serveTea,
                            onCheckedChange = { onToggleStage(ServingStage.TEA, it) }
                        )
                    }
                    if (requiredStages.contains(ServingStage.SHAKE)) {
                        StageCheckbox(
                            label = "Shake",
                            checked = tx.serveShake,
                            onCheckedChange = { onToggleStage(ServingStage.SHAKE, it) }
                        )
                    }
                }
            } else if (tx.orderType == OrderType.TAKE_AWAY && !tx.isServingDone) {
                ShakifyButton(
                    text = "Selesai",
                    onClick = onMarkTakeAwayDone,
                    leadingIcon = Icons.Rounded.Check,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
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
                if (tx.paymentStatus != PaymentStatus.PAID) {
                    ShakifyButton(
                        text = "Bayar",
                        onClick = onClickSettle,
                        leadingIcon = Icons.Outlined.Payments,
                        variant = ShakifyButtonVariant.SECONDARY
                    )
                }
            }
        }
    }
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
            leadingIcon = Icons.Outlined.Payments,
            variant = ShakifyButtonVariant.PRIMARY,
            modifier = Modifier.fillMaxWidth()
        )
        ShakifyButton(
            text = "Transfer",
            onClick = { onSelectMethod(PaymentMethod.TRANSFER) },
            leadingIcon = Icons.Rounded.Check,
            variant = ShakifyButtonVariant.SECONDARY,
            isCta = true,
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
        serveAloe = true,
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
            onToggleStage = { _, _, _ -> },
            onMarkTakeAwayDone = {},
            onSettleTransaction = { _, _ -> }
        )
    }
}
