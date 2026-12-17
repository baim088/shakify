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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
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
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.components.formatRupiah
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.util.WhatsAppIntent
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val unpaidDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("in", "ID"))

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
                    UnpaidHeader()
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    LoadingStateView(message = "Memuat daftar belum bayar...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    UnpaidHeader()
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
                    item(key = "header") {
                        UnpaidHeader()
                    }

                    if (content.debtGroups.isEmpty()) {
                        item(key = "empty") {
                            EmptyStateView(
                                icon = Icons.Rounded.AccountBalanceWallet,
                                title = "Tidak ada tagihan kasbon",
                                description = "Semua transaksi sudah lunas. Pelanggan yang memiliki kasbon atau cicilan akan dikelompokkan per nama di sini.",
                                accentBackground = ShakifyColors.SuccessSoft,
                                accentTint = ShakifyColors.Success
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
        RecordDebtPaymentSheet(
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
            style = ShakifyTextStyles.pageTitle,
            color = ShakifyColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(ShakifySpacing.space1))
        Text(
            text = "Daftar kasbon dan cicilan dikelompokkan per pelanggan",
            style = ShakifyTextStyles.supporting,
            color = ShakifyColors.TextSecondary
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
            .clip(RoundedCornerShape(ShakifyRadius.card))
            .background(ShakifyColors.ErrorSoft)
            .padding(ShakifySpacing.space4),
        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
    ) {
        Text(
            text = "Total Belum Lunas ($totalCustomers pelanggan)",
            style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
            color = ShakifyColors.Error
        )
        RupiahText(
            amount = totalDebt,
            style = ShakifyTextStyles.nominal,
            color = ShakifyColors.Error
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
                        text = group.customer.name,
                        style = ShakifyTextStyles.sectionTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = if (group.customer.phone.isNotBlank()) {
                            "${group.customer.phone} (${group.transactions.size} kunjungan)"
                        } else {
                            "Nomor WA belum diisi (${group.transactions.size} kunjungan)"
                        },
                        style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextSecondary
                    )
                }
                StatusChip(
                    type = if (group.hasPartialPayment) StatusChipType.CICIL else StatusChipType.KASBON
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(ShakifyRadius.small))
                    .background(ShakifyColors.Background)
                    .padding(ShakifySpacing.space3),
                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
            ) {
                group.transactions.forEachIndexed { index, details ->
                    val tx = details.transaction
                    val dateLabel = remember(tx.date) {
                        Instant.ofEpochMilli(tx.date).atZone(ZoneId.systemDefault()).format(unpaidDateFormatter)
                    }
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
                                .padding(end = ShakifySpacing.space2)
                        ) {
                            Text(
                                text = dateLabel,
                                style = ShakifyTextStyles.supporting.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ShakifyColors.TextPrimary
                            )
                            Text(
                                text = summaryItems,
                                style = ShakifyTextStyles.supporting,
                                color = ShakifyColors.TextSecondary
                            )
                            if (tx.paidAmount > 0L) {
                                Text(
                                    text = "Sudah dicicil ${formatRupiah(tx.paidAmount)} dari ${formatRupiah(tx.totalAmount)}",
                                    style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                                    color = ShakifyColors.Success
                                )
                            }
                        }
                        RupiahText(
                            amount = remaining,
                            style = ShakifyTextStyles.cardTitle,
                            color = ShakifyColors.Error
                        )
                    }
                    if (index < group.transactions.lastIndex) {
                        HorizontalDivider(color = ShakifyColors.Border)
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
                    style = ShakifyTextStyles.body,
                    color = ShakifyColors.TextSecondary
                )
                RupiahText(
                    amount = group.totalRemaining,
                    style = ShakifyTextStyles.nominal,
                    color = ShakifyColors.Error
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
            ) {
                ShakifyButton(
                    text = "Catat Bayar",
                    onClick = onClickRecordPayment,
                    leadingIcon = Icons.Rounded.Payments,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
                ShakifyButton(
                    text = "Tagih WA",
                    onClick = onClickRemindWa,
                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                    variant = ShakifyButtonVariant.WHATSAPP,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordDebtPaymentSheet(
    group: CustomerDebtGroup,
    onDismiss: () -> Unit,
    onSubmit: (
        amount: Long,
        method: PaymentMethod,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ShakifyColors.Surface,
        shape = RoundedCornerShape(topStart = ShakifyRadius.modal, topEnd = ShakifyRadius.modal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = ShakifySpacing.space5)
                .padding(bottom = ShakifySpacing.space5),
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space4)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Catat Pembayaran",
                        style = ShakifyTextStyles.sectionTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = group.customer.name,
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup pembayaran",
                        tint = ShakifyColors.TextSecondary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(ShakifyRadius.small))
                    .background(ShakifyColors.ErrorSoft)
                    .padding(ShakifySpacing.space3),
                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
            ) {
                Text(
                    text = "Sisa Tagihan Saat Ini",
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.Error
                )
                RupiahText(
                    amount = group.totalRemaining,
                    style = ShakifyTextStyles.nominal,
                    color = ShakifyColors.Error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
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
                OutlinedTextField(
                    value = partialAmountText,
                    onValueChange = { input ->
                        partialAmountText = input.filter { it.isDigit() }
                        errorMsg = null
                    },
                    label = { Text("Nominal cicilan (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Pembayaran cicilan otomatis dialokasikan ke kunjungan terlama terlebih dahulu.",
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.TextSecondary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
                Text(
                    text = "Metode Pembayaran",
                    style = ShakifyTextStyles.cardTitle,
                    color = ShakifyColors.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                ) {
                    PaymentChoicePill(
                        label = "Tunai",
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
            }

            errorMsg?.let { msg ->
                Text(
                    text = msg,
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.Error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ShakifyRadius.small))
                        .background(ShakifyColors.ErrorSoft)
                        .padding(ShakifySpacing.space3)
                )
            }

            ShakifyButton(
                text = if (isSaving) "Menyimpan..." else "Simpan ${formatRupiah(resolvedAmount)}",
                onClick = {
                    when {
                        resolvedAmount <= 0L -> {
                            errorMsg = "Masukkan nominal pembayaran lebih dari Rp 0."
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
                modifier = Modifier.fillMaxWidth()
            )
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

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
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
