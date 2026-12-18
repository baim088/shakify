package com.shakify.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.CustomerEntity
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
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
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
                    TodayHeader(dateLabel = todayFormatted)
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    LoadingStateView(message = "Memuat antrean hari ini...")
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
                    TodayHeader(dateLabel = todayFormatted)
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
                        TodayHeader(dateLabel = todayFormatted)
                    }

                    item(key = "summary") {
                        TodaySummaryRow(metrics = content.metrics)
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
private fun TodayHeader(dateLabel: String) {
    Column {
        Text(
            text = "Hari Ini",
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
}

@Composable
private fun TodaySummaryRow(metrics: TodaySummaryMetrics) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
    ) {
        ShakifyCard(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier.padding(ShakifyDimensions.cardPadding),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                Text(
                    text = "Pesanan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = metrics.totalOrders.toString(),
                    style = MaterialTheme.typography.headlineLarge.tabularNumbers(),
                    color = TextCharcoal
                )
                Text(
                    text = if (metrics.activeQueueCount > 0) "${metrics.activeQueueCount} antrean aktif" else "Semua selesai",
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = TextSecondary
                )
            }
        }
        ShakifyCard(modifier = Modifier.weight(1.3f)) {
            Column(
                modifier = Modifier.padding(ShakifyDimensions.cardPadding),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                Text(
                    text = "Omzet Hari Ini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                RupiahText(
                    amount = metrics.totalOmzet,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = if (metrics.kasbonToday > 0L) {
                        "Masuk ${formatRupiah(metrics.paidReceivedToday)}"
                    } else {
                        "Uang masuk hari ini"
                    },
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = TextSecondary
                )
            }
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
            variantNote = "Shake: Dingin (Pakai Es Batu), Rasa: Dutch Chocolate"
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
                        totalOrders = 1,
                        activeQueueCount = 1,
                        totalOmzet = 45000L,
                        paidReceivedToday = 0L,
                        kasbonToday = 45000L
                    ),
                    customers = listOf(sampleCustomer),
                    activeProducts = emptyList(),
                    inventoryById = emptyMap()
                )
            ),
            onRetry = {},
            onOpenNewOrder = {},
            onToggleStage = { _, _, _ -> },
            onMarkTakeAwayDone = {},
            onSettleTransaction = { _, _ -> }
        )
    }
}
