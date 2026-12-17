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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.OrderType
import com.shakify.app.data.local.entity.PaymentMethod
import com.shakify.app.data.local.entity.PaymentStatus
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.local.entity.TransactionEntity
import com.shakify.app.data.local.entity.TransactionItemEntity
import com.shakify.app.data.repository.OrderDraftLine
import com.shakify.app.data.repository.OrderPaymentOption
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.StageCheckbox
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val indonesianLocale = Locale("in", "ID")
private val todayDateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", indonesianLocale)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", indonesianLocale)

@Composable
fun TodayScreen(
    state: UiState<TodayUiContent>,
    onRetry: () -> Unit,
    onToggleStage: (TransactionWithDetails, ServingStage, Boolean) -> Unit,
    onMarkTakeAwayDone: (Long) -> Unit,
    onSettleTransaction: (Long, PaymentMethod) -> Unit,
    onCreateQuickCustomer: (String, String, String, (Long) -> Unit, (String) -> Unit) -> Unit,
    onUpdateProductDefaultPrice: (Long, Long) -> Unit,
    onSubmitOrder: (Long, OrderType, List<OrderDraftLine>, OrderPaymentOption, () -> Unit, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNewOrderSheet by remember { mutableStateOf(false) }
    var settleTarget by remember { mutableStateOf<TransactionWithDetails?>(null) }

    val todayFormatted = remember { LocalDate.now().format(todayDateFormatter) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ShakifyColors.Background,
        floatingActionButton = {
            if (state is UiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = { showNewOrderSheet = true },
                    shape = RoundedCornerShape(ShakifyRadius.pill),
                    containerColor = ShakifyColors.PrimaryStrong,
                    contentColor = Color.White,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = "Order Baru",
                            style = ShakifyTextStyles.button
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
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    TodayHeader(dateLabel = todayFormatted)
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    LoadingStateView(message = "Memuat antrean hari ini...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    TodayHeader(dateLabel = todayFormatted)
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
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
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = ShakifySpacing.space5,
                        end = ShakifySpacing.space5,
                        top = ShakifySpacing.space4,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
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
                                icon = Icons.Rounded.LocalCafe,
                                title = "Belum ada order hari ini",
                                description = "Catat order minuman atau kaleng utuh untuk mulai memantau antrean penyajian Aloe, Teh, dan Shake.",
                                actionLabel = "Catat Order Baru",
                                actionIcon = Icons.Rounded.Add,
                                onAction = { showNewOrderSheet = true }
                            )
                        }
                    } else {
                        if (content.activeQueue.isNotEmpty()) {
                            item(key = "active_header") {
                                Text(
                                    text = "Antrean Saji (${content.activeQueue.size})",
                                    style = ShakifyTextStyles.sectionTitle,
                                    color = ShakifyColors.TextPrimary,
                                    modifier = Modifier.padding(top = ShakifySpacing.space2)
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
                                    style = ShakifyTextStyles.sectionTitle,
                                    color = ShakifyColors.TextPrimary,
                                    modifier = Modifier.padding(top = ShakifySpacing.space2)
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

                if (showNewOrderSheet) {
                    NewOrderSheet(
                        customers = content.customers,
                        activeProducts = content.activeProducts,
                        inventoryById = content.inventoryById,
                        onCreateQuickCustomer = onCreateQuickCustomer,
                        onUpdateProductDefaultPrice = onUpdateProductDefaultPrice,
                        onSubmitOrder = onSubmitOrder,
                        onDismiss = { showNewOrderSheet = false }
                    )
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
            style = ShakifyTextStyles.pageTitle,
            color = ShakifyColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(ShakifySpacing.space1))
        Text(
            text = dateLabel,
            style = ShakifyTextStyles.supporting,
            color = ShakifyColors.TextSecondary
        )
    }
}

@Composable
private fun TodaySummaryRow(metrics: TodaySummaryMetrics) {
    Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
        ) {
            SummaryMetricCard(
                label = "Pesanan",
                valueText = metrics.totalOrders.toString(),
                subtitle = if (metrics.activeQueueCount > 0) "${metrics.activeQueueCount} antrean aktif" else "Semua selesai",
                containerColor = ShakifyColors.PastelPeach,
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                label = "Omzet Hari Ini",
                valueContent = {
                    RupiahText(
                        amount = metrics.totalOmzet,
                        style = ShakifyTextStyles.nominal,
                        color = ShakifyColors.TextPrimary
                    )
                },
                subtitle = if (metrics.kasbonToday > 0L) {
                    "Masuk ${com.shakify.app.ui.components.formatRupiah(metrics.paidReceivedToday)}"
                } else {
                    "Uang masuk hari ini"
                },
                containerColor = ShakifyColors.PastelMint,
                modifier = Modifier.weight(1.3f)
            )
        }
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    subtitle: String,
    containerColor: Color,
    modifier: Modifier = Modifier,
    valueText: String? = null,
    valueContent: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(ShakifyRadius.card))
            .background(containerColor)
            .border(1.dp, ShakifyColors.Border, RoundedCornerShape(ShakifyRadius.card))
            .padding(ShakifySpacing.space4),
        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
    ) {
        Text(
            text = label,
            style = ShakifyTextStyles.supporting,
            color = ShakifyColors.TextSecondary
        )
        if (valueContent != null) {
            valueContent()
        } else if (valueText != null) {
            Text(
                text = valueText,
                style = ShakifyTextStyles.nominal,
                color = ShakifyColors.TextPrimary
            )
        }
        Text(
            text = subtitle,
            style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
            color = ShakifyColors.TextSecondary
        )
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
    val timeLabel = remember(tx.date) {
        Instant.ofEpochMilli(tx.date).atZone(ZoneId.systemDefault()).format(timeFormatter)
    }
    val requiredStages = remember(details.items) { requiredStagesForItems(details.items) }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = details.customer.name,
                        style = ShakifyTextStyles.cardTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = "Pukul $timeLabel",
                        style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextSecondary
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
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

            Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)) {
                details.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.qty}x ${item.productNameSnapshot}",
                                style = ShakifyTextStyles.body.copy(fontFeatureSettings = "tnum"),
                                color = ShakifyColors.TextPrimary
                            )
                            if (item.variantNote.isNotBlank()) {
                                Text(
                                    text = item.variantNote,
                                    style = ShakifyTextStyles.supporting,
                                    color = ShakifyColors.TextSecondary
                                )
                            }
                        }
                        RupiahText(
                            amount = item.unitPrice * item.qty,
                            style = ShakifyTextStyles.supporting.copy(fontWeight = FontWeight.SemiBold),
                            color = ShakifyColors.TextSecondary
                        )
                    }
                }
            }

            // Serving progress section
            if (tx.orderType == OrderType.DINE_IN) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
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
                    text = "Selesai Disiapkan",
                    onClick = onMarkTakeAwayDone,
                    leadingIcon = Icons.Rounded.Check,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HorizontalDivider(color = ShakifyColors.Border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total",
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
                    )
                    RupiahText(
                        amount = tx.totalAmount,
                        style = ShakifyTextStyles.nominal,
                        color = ShakifyColors.TextPrimary
                    )
                }
                if (tx.paymentStatus != PaymentStatus.PAID) {
                    ShakifyButton(
                        text = "Catat Bayar",
                        onClick = onClickSettle,
                        leadingIcon = Icons.Rounded.Payments,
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
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShakifyColors.Surface,
        title = {
            Text(
                text = "Lunasi Tagihan ${details.customer.name}",
                style = ShakifyTextStyles.sectionTitle,
                color = ShakifyColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
                Text(
                    text = "Pilih metode pembayaran untuk pelunasan sebesar:",
                    style = ShakifyTextStyles.body,
                    color = ShakifyColors.TextSecondary
                )
                RupiahText(
                    amount = remaining,
                    style = ShakifyTextStyles.nominal,
                    color = ShakifyColors.PrimaryStrong
                )
                Spacer(modifier = Modifier.height(ShakifySpacing.space2))
                ShakifyButton(
                    text = "Bayar Tunai",
                    onClick = { onSelectMethod(PaymentMethod.CASH) },
                    leadingIcon = Icons.Rounded.Payments,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.fillMaxWidth()
                )
                ShakifyButton(
                    text = "Bayar Transfer",
                    onClick = { onSelectMethod(PaymentMethod.TRANSFER) },
                    leadingIcon = Icons.Rounded.Check,
                    variant = ShakifyButtonVariant.SECONDARY,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {},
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
            variantNote = "Es, Rasa: Dutch Chocolate"
        )
    )
    val sampleQueue = listOf(
        TransactionWithDetails(sampleTx, sampleCustomer, sampleItems)
    )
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
            onToggleStage = { _, _, _ -> },
            onMarkTakeAwayDone = {},
            onSettleTransaction = { _, _ -> },
            onCreateQuickCustomer = { _, _, _, _, _ -> },
            onUpdateProductDefaultPrice = { _, _ -> },
            onSubmitOrder = { _, _, _, _, _, _ -> }
        )
    }
}
