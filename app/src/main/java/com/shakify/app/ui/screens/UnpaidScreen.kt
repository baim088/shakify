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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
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
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyDialog
import com.shakify.app.ui.components.ShakifyTextField
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.components.formatDateIndo
import com.shakify.app.ui.components.formatRupiah
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DebtBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.ErrorBackground
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.OnPrimaryContainer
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
import com.shakify.app.util.WhatsAppIntent
import kotlinx.coroutines.launch

@Composable
fun UnpaidScreen(
    state: UiState<UnpaidUiContent>,
    onRetry: () -> Unit,
    onRecordPayment: (
        customerId: Long,
        amount: Long,
        method: PaymentMethod,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var paymentTarget by remember { mutableStateOf<CustomerDebtGroup?>(null) }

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
                    UnpaidHeader()
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    LoadingStateView(message = "Memuat daftar belum bayar...")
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
                    UnpaidHeader()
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
                    item(key = "header") {
                        UnpaidHeader()
                    }

                    if (content.debtGroups.isEmpty()) {
                        item(key = "empty") {
                            EmptyStateView(
                                icon = Icons.Outlined.AccountBalanceWallet,
                                title = "Tidak ada kasbon yang belum lunas",
                                description = "Semua transaksi sudah lunas. Pelanggan yang memiliki kasbon atau cicilan akan dikelompokkan per nama di sini."
                            )
                        }
                    } else {
                        item(key = "summary") {
                            UnpaidSummaryCard(
                                totalDebt = content.totalDebtAmount,
                                totalCustomers = content.totalCustomers
                            )
                        }

                        items(
                            items = content.debtGroups,
                            key = { it.customer.id }
                        ) { group ->
                            CustomerDebtCard(
                                group = group,
                                onClickRecordPayment = { paymentTarget = group },
                                onClickRemindWa = {
                                    val message = WhatsAppIntent.buildDebtReminderMessage(
                                        customerName = group.customer.name,
                                        unpaidTransactions = group.transactions,
                                        totalRemaining = group.totalRemaining
                                    )
                                    val result = WhatsAppIntent.openWhatsApp(
                                        context = context,
                                        rawPhone = group.customer.phone,
                                        message = message
                                    )
                                    result.onFailure { err ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                err.localizedMessage ?: "Gagal membuka WhatsApp."
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    paymentTarget?.let { target ->
        RecordDebtPaymentDialog(
            group = target,
            onDismiss = { paymentTarget = null },
            onSubmit = { amount, method, onDone, onErr ->
                onRecordPayment(
                    target.customer.id,
                    amount,
                    method,
                    {
                        onDone()
                        paymentTarget = null
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Pembayaran ${formatRupiah(amount)} untuk ${target.customer.name} dicatat."
                            )
                        }
                    },
                    onErr
                )
            }
        )
    }
}

@Composable
private fun UnpaidHeader() {
    Column {
        Text(
            text = "Belum Bayar",
            style = MaterialTheme.typography.headlineMedium,
            color = TextCharcoal
        )
        Spacer(modifier = Modifier.height(ShakifyDimensions.spaceXs))
        Text(
            text = "Daftar kasbon dan cicilan dikelompokkan per pelanggan",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun UnpaidSummaryCard(
    totalDebt: Long,
    totalCustomers: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ShakifyDimensions.radiusCard))
            .background(DebtBackground)
            .padding(ShakifyDimensions.cardPadding),
        verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
    ) {
        Text(
            text = "Total Belum Lunas ($totalCustomers pelanggan)",
            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
            color = DebtForeground
        )
        RupiahText(
            amount = totalDebt,
            style = MaterialTheme.typography.headlineLarge,
            color = DebtForeground
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomerDebtCard(
    group: CustomerDebtGroup,
    onClickRecordPayment: () -> Unit,
    onClickRemindWa: () -> Unit
) {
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
                        text = group.customer.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextCharcoal
                    )
                    Text(
                        text = if (group.customer.phone.isNotBlank()) {
                            "${group.customer.phone} (${group.transactions.size} kunjungan)"
                        } else {
                            "Nomor WA belum diisi (${group.transactions.size} kunjungan)"
                        },
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
                StatusChip(
                    type = if (group.hasPartialPayment) StatusChipType.CICIL else StatusChipType.KASBON
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                    .background(SurfaceVariant)
                    .padding(ShakifyDimensions.spaceMd),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                group.transactions.forEachIndexed { index, details ->
                    val tx = details.transaction
                    val dateLabel = remember(tx.date) { formatDateIndo(tx.date) }
                    val remaining = (tx.totalAmount - tx.paidAmount).coerceAtLeast(0L)
                    val summaryItems = details.items.joinToString(", ") {
                        "${it.qty}x ${it.productNameSnapshot}"
                    }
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
                                text = dateLabel,
                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                color = TextCharcoal
                            )
                            Text(
                                text = summaryItems,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            if (tx.paidAmount > 0L) {
                                Text(
                                    text = "Sudah dicicil ${formatRupiah(tx.paidAmount)} dari ${formatRupiah(tx.totalAmount)}",
                                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                    color = PaidForeground
                                )
                            }
                        }
                        RupiahText(
                            amount = remaining,
                            style = MaterialTheme.typography.titleSmall,
                            color = DebtForeground
                        )
                    }
                    if (index < group.transactions.lastIndex) {
                        HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Sisa Tagihan",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
                RupiahText(
                    amount = group.totalRemaining,
                    style = MaterialTheme.typography.titleLarge,
                    color = DebtForeground
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                ShakifyButton(
                    text = "Bayar / Cicil",
                    onClick = onClickRecordPayment,
                    leadingIcon = Icons.Outlined.Payments,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
                ShakifyButton(
                    text = "Tagih WA",
                    onClick = onClickRemindWa,
                    leadingIcon = Icons.AutoMirrored.Outlined.Send,
                    variant = ShakifyButtonVariant.SECONDARY,
                    isCta = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private enum class DebtPaymentMode {
    FULL,
    PARTIAL
}

@Composable
private fun RecordDebtPaymentDialog(
    group: CustomerDebtGroup,
    onDismiss: () -> Unit,
    onSubmit: (
        amount: Long,
        method: PaymentMethod,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    var mode by remember { mutableStateOf(DebtPaymentMode.FULL) }
    var partialAmountText by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(PaymentMethod.CASH) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val resolvedAmount = if (mode == DebtPaymentMode.FULL) {
        group.totalRemaining
    } else {
        partialAmountText.toLongOrNull() ?: 0L
    }

    ShakifyDialog(
        title = "Bayar / Cicil (${group.customer.name})",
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
                text = if (isSaving) "Menyimpan..." else "Simpan",
                onClick = {
                    when {
                        resolvedAmount <= 0L -> {
                            errorMsg = "Masukkan nominal pembayaran lebih dari Rp0."
                        }
                        resolvedAmount > group.totalRemaining -> {
                            errorMsg = "Nominal melebihi sisa tagihan (${formatRupiah(group.totalRemaining)})."
                        }
                        else -> {
                            isSaving = true
                            errorMsg = null
                            onSubmit(
                                resolvedAmount,
                                method,
                                { isSaving = false },
                                { err ->
                                    isSaving = false
                                    errorMsg = err
                                }
                            )
                        }
                    }
                },
                enabled = !isSaving,
                leadingIcon = Icons.Rounded.Check,
                variant = ShakifyButtonVariant.PRIMARY,
                modifier = Modifier.weight(1f)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                    .background(DebtBackground)
                    .padding(ShakifyDimensions.spaceMd),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                Text(
                    text = "Sisa Tagihan Saat Ini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DebtForeground
                )
                RupiahText(
                    amount = group.totalRemaining,
                    style = MaterialTheme.typography.titleLarge,
                    color = DebtForeground
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                PaymentChoicePill(
                    label = "Bayar Lunas",
                    selected = mode == DebtPaymentMode.FULL,
                    onClick = {
                        mode = DebtPaymentMode.FULL
                        errorMsg = null
                    },
                    modifier = Modifier.weight(1f)
                )
                PaymentChoicePill(
                    label = "Cicil Sebagian",
                    selected = mode == DebtPaymentMode.PARTIAL,
                    onClick = {
                        mode = DebtPaymentMode.PARTIAL
                        errorMsg = null
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            if (mode == DebtPaymentMode.PARTIAL) {
                ShakifyTextField(
                    value = partialAmountText,
                    onValueChange = { input ->
                        partialAmountText = input.filter { it.isDigit() }
                        errorMsg = null
                    },
                    label = "Nominal cicilan (Rp)",
                    placeholder = "20000",
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    errorText = errorMsg
                )
                Text(
                    text = "Pembayaran cicilan otomatis dialokasikan ke kunjungan terlama terlebih dahulu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Text(
                text = "Metode Pembayaran",
                style = MaterialTheme.typography.titleSmall,
                color = TextCharcoal
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                PaymentChoicePill(
                    label = "Uang Tunai",
                    selected = method == PaymentMethod.CASH,
                    onClick = { method = PaymentMethod.CASH },
                    modifier = Modifier.weight(1f)
                )
                PaymentChoicePill(
                    label = "Transfer",
                    selected = method == PaymentMethod.TRANSFER,
                    onClick = { method = PaymentMethod.TRANSFER },
                    modifier = Modifier.weight(1f)
                )
            }

            if (mode == DebtPaymentMode.FULL && errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ErrorForeground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                        .background(ErrorBackground)
                        .padding(ShakifyDimensions.spaceMd)
                )
            }
        }
    }
}

@Composable
private fun PaymentChoicePill(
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
                role = Role.RadioButton,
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

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun UnpaidScreenPreview() {
    val customer = CustomerEntity(id = 1L, name = "Ibu Rina", phone = "081234567890")
    val tx = TransactionEntity(
        id = 10L,
        customerId = 1L,
        orderType = OrderType.DINE_IN,
        date = System.currentTimeMillis() - 86_400_000L,
        totalAmount = 50000L,
        paidAmount = 20000L,
        paymentStatus = PaymentStatus.PARTIAL
    )
    val item = TransactionItemEntity(
        id = 1L,
        transactionId = 10L,
        productId = 1L,
        productNameSnapshot = "Paket Harian Lengkap",
        qty = 1,
        unitPrice = 50000L
    )
    ShakifyTheme {
        UnpaidScreen(
            state = UiState.Success(
                UnpaidUiContent(
                    debtGroups = listOf(
                        CustomerDebtGroup(
                            customer = customer,
                            transactions = listOf(TransactionWithDetails(tx, customer, listOf(item))),
                            totalRemaining = 30000L,
                            hasPartialPayment = true
                        )
                    ),
                    totalDebtAmount = 30000L,
                    totalCustomers = 1
                )
            ),
            onRetry = {},
            onRecordPayment = { _, _, _, _, _ -> }
        )
    }
}
