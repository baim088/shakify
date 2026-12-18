package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.dao.TransactionWithDetails
import com.shakify.app.data.local.entity.BodyMeasurementEntity
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.OrderType
import com.shakify.app.data.local.entity.PaymentStatus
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
import com.shakify.app.ui.components.formatChartDateIndo
import com.shakify.app.ui.components.formatDateTimeIndo
import com.shakify.app.ui.components.formatDecimalId
import com.shakify.app.ui.components.formatWeightKg
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DebtBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.SecondaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceVariant
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers
import com.shakify.app.util.WhatsAppIntent
import kotlinx.coroutines.launch

private enum class CustomerDetailTab {
    ORDERS,
    PROGRESS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerDetailScreen(
    state: UiState<CustomerDetailContent>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onUpdateCustomer: (
        id: Long,
        name: String,
        phone: String,
        favoriteNote: String,
        heightCm: Double?,
        targetWeightKg: Double?,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onAddMeasurement: (
        customerId: Long,
        weightKg: Double,
        bodyFatPct: Double?,
        visceralFat: Double?,
        waterPct: Double?,
        muscleMassKg: Double?,
        metabolicAge: Int?,
        note: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onDeleteMeasurement: (BodyMeasurementEntity, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var activeSubTab by remember { mutableStateOf(CustomerDetailTab.PROGRESS) }
    var showEditCustomerDialog by remember { mutableStateOf(false) }
    var showAddMeasurementDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<BodyMeasurementEntity?>(null) }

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
                    DetailTopBar(title = "Detail Pelanggan", onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    LoadingStateView(message = "Memuat detail pelanggan...")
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
                    DetailTopBar(title = "Detail Pelanggan", onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    ErrorStateView(message = state.message, onRetry = onRetry)
                }
            }

            is UiState.Success -> {
                val content = state.data
                val customer = content.customer

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(ShakifyDimensions.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
                ) {
                    item(key = "topbar") {
                        DetailTopBar(
                            title = customer.name,
                            onBack = onBack,
                            trailingAction = {
                                ShakifyButton(
                                    text = "Edit",
                                    onClick = { showEditCustomerDialog = true },
                                    leadingIcon = Icons.Outlined.Edit,
                                    variant = ShakifyButtonVariant.SECONDARY
                                )
                            }
                        )
                    }

                    item(key = "profile_card") {
                        CustomerProfileSummaryCard(
                            customer = customer,
                            totalUnpaid = content.totalUnpaid
                        )
                    }

                    item(key = "subtabs") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                        ) {
                            DetailSubTabPill(
                                label = "Progres Timbang",
                                selected = activeSubTab == CustomerDetailTab.PROGRESS,
                                onClick = { activeSubTab = CustomerDetailTab.PROGRESS },
                                modifier = Modifier.weight(1f)
                            )
                            DetailSubTabPill(
                                label = "Riwayat Order (${content.transactions.size})",
                                selected = activeSubTab == CustomerDetailTab.ORDERS,
                                onClick = { activeSubTab = CustomerDetailTab.ORDERS },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (activeSubTab == CustomerDetailTab.PROGRESS) {
                        item(key = "progress_actions") {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                            ) {
                                ShakifyButton(
                                    text = "Timbang",
                                    onClick = { showAddMeasurementDialog = true },
                                    leadingIcon = Icons.Rounded.Add,
                                    variant = ShakifyButtonVariant.PRIMARY,
                                    modifier = Modifier.weight(1f)
                                )
                                ShakifyButton(
                                    text = "Bagikan WA",
                                    onClick = {
                                        val latest = content.latestMeasurement ?: return@ShakifyButton
                                        val msg = WhatsAppIntent.buildWeightProgressMessage(
                                            customerName = customer.name,
                                            latest = latest,
                                            previous = content.previousMeasurement,
                                            first = content.firstMeasurement,
                                            bmi = content.bmi
                                        )
                                        val res = WhatsAppIntent.openWhatsApp(
                                            context = context,
                                            rawPhone = customer.phone,
                                            message = msg
                                        )
                                        res.onFailure { err ->
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    err.localizedMessage ?: "Gagal membuka WhatsApp."
                                                )
                                            }
                                        }
                                    },
                                    enabled = content.latestMeasurement != null,
                                    leadingIcon = Icons.AutoMirrored.Outlined.Send,
                                    variant = ShakifyButtonVariant.SECONDARY,
                                    isCta = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (content.measurements.isEmpty()) {
                            item(key = "empty_measurements") {
                                EmptyStateView(
                                    icon = Icons.Outlined.MonitorWeight,
                                    title = "Belum ada catatan timbang",
                                    description = "Catat berat badan dan komposisi tubuh pelanggan untuk memantau grafik tren dan membagikan hasil ke WhatsApp.",
                                    actionLabel = "Timbang Pertama",
                                    actionIcon = Icons.Rounded.Add,
                                    onAction = { showAddMeasurementDialog = true }
                                )
                            }
                        } else {
                            item(key = "progress_summary") {
                                WeightProgressSummaryCards(content = content)
                            }
                            item(key = "progress_chart") {
                                WeightTrendChartCard(
                                    measurementsChronological = content.measurements.reversed(),
                                    targetWeightKg = customer.targetWeightKg
                                )
                            }
                            item(key = "history_header") {
                                Text(
                                    text = "Riwayat Timbang (${content.measurements.size})",
                                    style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                                    color = TextCharcoal
                                )
                            }
                            items(
                                items = content.measurements,
                                key = { "m_${it.id}" }
                            ) { measurement ->
                                MeasurementHistoryCard(
                                    measurement = measurement,
                                    onRequestDelete = { deleteTarget = measurement }
                                )
                            }
                        }
                    } else {
                        if (content.transactions.isEmpty()) {
                            item(key = "empty_orders") {
                                EmptyStateView(
                                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    title = "Belum ada riwayat order",
                                    description = "Order yang dicatat atas nama ${customer.name} di tab Hari Ini akan tampil di sini."
                                )
                            }
                        } else {
                            items(
                                items = content.transactions,
                                key = { "tx_${it.transaction.id}" }
                            ) { tx ->
                                CustomerOrderHistoryCard(details = tx)
                            }
                        }
                    }
                }

                if (showEditCustomerDialog) {
                    CustomerFormDialog(
                        existingCustomer = customer,
                        onDismiss = { showEditCustomerDialog = false },
                        onSave = { name, phone, fav, heightCm, targetWeightKg, onDone, onError ->
                            onUpdateCustomer(
                                customer.id,
                                name,
                                phone,
                                fav,
                                heightCm,
                                targetWeightKg,
                                {
                                    onDone()
                                    showEditCustomerDialog = false
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Profil pelanggan diperbarui.")
                                    }
                                },
                                onError
                            )
                        }
                    )
                }

                if (showAddMeasurementDialog) {
                    AddMeasurementDialog(
                        customerName = customer.name,
                        onDismiss = { showAddMeasurementDialog = false },
                        onSave = { weightKg, bodyFat, visceralFat, waterPct, muscleMass, metabolicAge, note, onDone, onError ->
                            onAddMeasurement(
                                customer.id,
                                weightKg,
                                bodyFat,
                                visceralFat,
                                waterPct,
                                muscleMass,
                                metabolicAge,
                                note,
                                {
                                    onDone()
                                    showAddMeasurementDialog = false
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Hasil timbang berhasil disimpan.")
                                    }
                                },
                                onError
                            )
                        }
                    )
                }
            }
        }
    }

    deleteTarget?.let { target ->
        ShakifyDialog(
            title = "Hapus Catatan Timbang?",
            onDismiss = { deleteTarget = null },
            actions = {
                ShakifyButton(
                    text = "Batal",
                    onClick = { deleteTarget = null },
                    variant = ShakifyButtonVariant.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                ShakifyButton(
                    text = "Hapus Catatan",
                    onClick = {
                        onDeleteMeasurement(target) { err ->
                            scope.launch { snackbarHostState.showSnackbar(err) }
                        }
                        deleteTarget = null
                    },
                    variant = ShakifyButtonVariant.DESTRUCTIVE,
                    modifier = Modifier.weight(1f)
                )
            }
        ) {
            Text(
                text = "Data berat badan ${formatWeightKg(target.weightKg)} akan dihapus dari riwayat pelanggan.",
                style = MaterialTheme.typography.bodyLarge.tabularNumbers(),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun DetailTopBar(
    title: String,
    onBack: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null
) {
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
                contentDescription = "Kembali ke daftar pelanggan",
                tint = TextCharcoal
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextCharcoal,
            modifier = Modifier.weight(1f)
        )
        trailingAction?.invoke()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomerProfileSummaryCard(
    customer: CustomerEntity,
    totalUnpaid: Long
) {
    ShakifyCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
        ) {
            Text(
                text = if (customer.phone.isNotBlank()) "WhatsApp: ${customer.phone}" else "Nomor WhatsApp belum diisi",
                style = MaterialTheme.typography.bodyLarge.tabularNumbers(),
                color = TextSecondary
            )
            if (customer.favoriteNote.isNotBlank()) {
                Text(
                    text = "Favorit: ${customer.favoriteNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnPrimaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                        .background(PrimaryContainer)
                        .padding(ShakifyDimensions.spaceMd)
                )
            }
            if (customer.heightCm != null || customer.targetWeightKg != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
                ) {
                    customer.heightCm?.let { h ->
                        Text(
                            text = "Tinggi: ${formatDecimalId(h)} cm",
                            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                            color = TextSecondary
                        )
                    }
                    customer.targetWeightKg?.let { t ->
                        Text(
                            text = "Target: ${formatWeightKg(t)}",
                            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                            color = TextSecondary
                        )
                    }
                }
            }
            if (totalUnpaid > 0L) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                        .background(DebtBackground)
                        .padding(ShakifyDimensions.spaceMd),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusChip(type = StatusChipType.KASBON)
                    RupiahText(
                        amount = totalUnpaid,
                        style = MaterialTheme.typography.titleMedium,
                        color = DebtForeground
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSubTabPill(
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

@Composable
private fun WeightProgressSummaryCards(content: CustomerDetailContent) {
    val latest = content.latestMeasurement ?: return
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
                    text = "Berat Terakhir",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = formatWeightKg(latest.weightKg),
                    style = MaterialTheme.typography.headlineSmall.tabularNumbers(),
                    color = TextCharcoal
                )
                content.deltaFromPrevious?.let { diff ->
                    val sign = if (diff > 0) "+" else ""
                    Text(
                        text = "$sign${formatWeightKg(diff)} dari sebelumnya",
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
            }
        }

        ShakifyCard(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier.padding(ShakifyDimensions.cardPadding),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                if (content.deltaFromFirst != null) {
                    val sign = if (content.deltaFromFirst > 0) "+" else ""
                    Text(
                        text = "Selisih Awal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "$sign${formatWeightKg(content.deltaFromFirst)}",
                        style = MaterialTheme.typography.headlineSmall.tabularNumbers(),
                        color = TextCharcoal
                    )
                } else {
                    Text(
                        text = "BMI",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = content.bmi?.let { formatDecimalId(it) } ?: "Belum dicatat",
                        style = if (content.bmi != null) {
                            MaterialTheme.typography.headlineSmall.tabularNumbers()
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = TextCharcoal
                    )
                }
                if (content.deltaFromFirst != null) {
                    Text(
                        text = content.bmi?.let { "BMI: ${formatDecimalId(it)}" } ?: "Tinggi belum diisi",
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightTrendChartCard(
    measurementsChronological: List<BodyMeasurementEntity>,
    targetWeightKg: Double?
) {
    val summaryDescription = if (measurementsChronological.size >= 2) {
        val firstW = formatWeightKg(measurementsChronological.first().weightKg)
        val lastW = formatWeightKg(measurementsChronological.last().weightKg)
        "Grafik tren berat badan dari $firstW hingga $lastW untuk ${measurementsChronological.size} kali timbang"
    } else {
        "Grafik tren berat badan membutuhkan minimal 2 data timbang"
    }

    ShakifyCard(
        modifier = Modifier.semantics(mergeDescendants = false) {
            contentDescription = summaryDescription
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Text(
                text = "Grafik Tren Berat Badan (kg)",
                style = MaterialTheme.typography.titleSmall,
                color = TextCharcoal
            )

            if (measurementsChronological.size < 2) {
                Text(
                    text = "Tambah minimal 2 kali timbang untuk menampilkan garis tren berat badan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            } else {
                val weights = measurementsChronological.map { it.weightKg }
                val allValues = if (targetWeightKg != null) weights + targetWeightKg else weights
                val rawMin = allValues.minOrNull() ?: 0.0
                val rawMax = allValues.maxOrNull() ?: 100.0
                val paddingRange = ((rawMax - rawMin) * 0.2).coerceAtLeast(1.0)
                val minY = rawMin - paddingRange
                val maxY = rawMax + paddingRange
                val rangeY = (maxY - minY).coerceAtLeast(1.0)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.height(140.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDecimalId(maxY),
                            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                            color = TextSecondary
                        )
                        Text(
                            text = formatDecimalId(minY),
                            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                            color = TextSecondary
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val horizontalPad = 14f
                        val usableWidth = (w - horizontalPad * 2).coerceAtLeast(1f)

                        drawLine(
                            color = BorderSubtle,
                            start = Offset(0f, 0f),
                            end = Offset(w, 0f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = BorderSubtle,
                            start = Offset(0f, h / 2f),
                            end = Offset(w, h / 2f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = BorderSubtle,
                            start = Offset(0f, h),
                            end = Offset(w, h),
                            strokeWidth = 2f
                        )

                        if (targetWeightKg != null) {
                            val targetY = (h - ((targetWeightKg - minY) / rangeY).toFloat() * h).coerceIn(0f, h)
                            drawLine(
                                color = SecondaryGreen,
                                start = Offset(0f, targetY),
                                end = Offset(w, targetY),
                                strokeWidth = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                            )
                        }

                        val points = measurementsChronological.mapIndexed { index, m ->
                            val x = horizontalPad + (index.toFloat() / (measurementsChronological.size - 1)) * usableWidth
                            val y = (h - ((m.weightKg - minY) / rangeY).toFloat() * h).coerceIn(8f, h - 8f)
                            Offset(x, y)
                        }

                        val linePath = Path().apply {
                            points.forEachIndexed { idx, pt ->
                                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                            }
                        }
                        drawPath(
                            path = linePath,
                            color = PrimaryGreen,
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )

                        points.forEach { pt ->
                            drawCircle(
                                color = SurfaceWhite,
                                radius = 10f,
                                center = pt
                            )
                            drawCircle(
                                color = PrimaryGreen,
                                radius = 7f,
                                center = pt
                            )
                        }
                    }
                }

                val firstDate = formatChartDateIndo(measurementsChronological.first().measuredAt)
                val lastDate = formatChartDateIndo(measurementsChronological.last().measuredAt)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = firstDate,
                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                        color = TextSecondary
                    )
                    if (targetWeightKg != null) {
                        Text(
                            text = "Target: ${formatWeightKg(targetWeightKg)}",
                            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = lastDate,
                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeasurementHistoryCard(
    measurement: BodyMeasurementEntity,
    onRequestDelete: () -> Unit
) {
    val dateText = remember(measurement.measuredAt) { formatDateTimeIndo(measurement.measuredAt) }

    ShakifyCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatWeightKg(measurement.weightKg),
                        style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                        color = TextCharcoal
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.size(ShakifyDimensions.touchMin)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus catatan timbang",
                        tint = ErrorForeground
                    )
                }
            }

            val extras = buildList {
                measurement.bodyFatPct?.let { add("Lemak: ${formatDecimalId(it)}%") }
                measurement.visceralFat?.let { add("Visceral: ${formatDecimalId(it)}") }
                measurement.waterPct?.let { add("Air: ${formatDecimalId(it)}%") }
                measurement.muscleMassKg?.let { add("Otot: ${formatWeightKg(it)}") }
                measurement.metabolicAge?.let { add("Usia Sel: $it th") }
            }
            if (extras.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
                ) {
                    extras.forEach { badge ->
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                            color = TextSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                                .background(SurfaceVariant)
                                .padding(horizontal = ShakifyDimensions.spaceSm, vertical = ShakifyDimensions.spaceXs)
                        )
                    }
                }
            }

            if (measurement.note.isNotBlank()) {
                Text(
                    text = measurement.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun CustomerOrderHistoryCard(details: TransactionWithDetails) {
    val tx = details.transaction
    val dateText = remember(tx.date) { formatDateTimeIndo(tx.date) }

    ShakifyCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                        color = TextCharcoal
                    )
                    Text(
                        text = when (tx.orderType) {
                            OrderType.DINE_IN -> "Minum di Tempat"
                            OrderType.TAKE_AWAY -> "Bungkus"
                            OrderType.RETAIL_ONLY -> "Produk Utuh"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                when (tx.paymentStatus) {
                    PaymentStatus.PAID -> StatusChip(type = StatusChipType.LUNAS)
                    PaymentStatus.PARTIAL -> StatusChip(type = StatusChipType.CICIL)
                    PaymentStatus.UNPAID -> StatusChip(type = StatusChipType.KASBON)
                }
            }

            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)

            details.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.qty}x ${item.productNameSnapshot}",
                        style = MaterialTheme.typography.bodyLarge.tabularNumbers(),
                        color = TextCharcoal,
                        modifier = Modifier.weight(1f)
                    )
                    RupiahText(
                        amount = item.unitPrice * item.qty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                RupiahText(
                    amount = tx.totalAmount,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun AddMeasurementDialog(
    customerName: String,
    onDismiss: () -> Unit,
    onSave: (
        weightKg: Double,
        bodyFatPct: Double?,
        visceralFat: Double?,
        waterPct: Double?,
        muscleMassKg: Double?,
        metabolicAge: Int?,
        note: String,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    var weightText by remember { mutableStateOf("") }
    var bodyFatText by remember { mutableStateOf("") }
    var visceralFatText by remember { mutableStateOf("") }
    var waterText by remember { mutableStateOf("") }
    var muscleText by remember { mutableStateOf("") }
    var metabolicAgeText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var weightError by remember { mutableStateOf<String?>(null) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    ShakifyDialog(
        title = "Timbang Badan ($customerName)",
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
                    val weight = parseOptionalDouble(weightText)
                    if (weight == null || weight <= 0.0) {
                        weightError = "Masukkan berat badan yang valid dalam kg."
                    } else {
                        isSaving = true
                        submitError = null
                        onSave(
                            weight,
                            parseOptionalDouble(bodyFatText),
                            parseOptionalDouble(visceralFatText),
                            parseOptionalDouble(waterText),
                            parseOptionalDouble(muscleText),
                            metabolicAgeText.toIntOrNull(),
                            note,
                            { isSaving = false },
                            { err ->
                                isSaving = false
                                submitError = err
                            }
                        )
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
            ShakifyTextField(
                value = weightText,
                onValueChange = {
                    weightText = sanitizeDecimalInput(it)
                    weightError = null
                },
                label = "Berat badan (kg) - wajib",
                placeholder = "60,5",
                isNumeric = true,
                errorText = weightError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                ShakifyTextField(
                    value = bodyFatText,
                    onValueChange = { bodyFatText = sanitizeDecimalInput(it) },
                    label = "Lemak tubuh (%)",
                    placeholder = "28,5",
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                ShakifyTextField(
                    value = visceralFatText,
                    onValueChange = { visceralFatText = sanitizeDecimalInput(it) },
                    label = "Lemak visceral",
                    placeholder = "7",
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                ShakifyTextField(
                    value = waterText,
                    onValueChange = { waterText = sanitizeDecimalInput(it) },
                    label = "Kadar air (%)",
                    placeholder = "52,0",
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                ShakifyTextField(
                    value = muscleText,
                    onValueChange = { muscleText = sanitizeDecimalInput(it) },
                    label = "Massa otot (kg)",
                    placeholder = "41,0",
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            ShakifyTextField(
                value = metabolicAgeText,
                onValueChange = { metabolicAgeText = it.filter { ch -> ch.isDigit() } },
                label = "Usia sel (opsional)",
                placeholder = "32",
                isNumeric = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            ShakifyTextField(
                value = note,
                onValueChange = { note = it },
                label = "Lingkar perut / catatan (opsional)",
                placeholder = "Lingkar perut 82 cm"
            )

            if (!submitError.isNullOrBlank()) {
                Text(
                    text = submitError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ErrorForeground
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun CustomerDetailScreenPreview() {
    val now = System.currentTimeMillis()
    val customer = CustomerEntity(
        id = 1L,
        name = "Ibu Maya",
        phone = "081234567890",
        favoriteNote = "Shake Cookies + PPP",
        heightCm = 158.0,
        targetWeightKg = 55.0
    )
    val measurements = listOf(
        BodyMeasurementEntity(id = 2L, customerId = 1L, measuredAt = now, weightKg = 60.2, bodyFatPct = 29.5),
        BodyMeasurementEntity(id = 1L, customerId = 1L, measuredAt = now - 604_800_000L, weightKg = 62.0, bodyFatPct = 31.0)
    )
    ShakifyTheme {
        CustomerDetailScreen(
            state = UiState.Success(
                CustomerDetailContent(
                    customer = customer,
                    transactions = emptyList(),
                    totalUnpaid = 0L,
                    measurements = measurements,
                    latestMeasurement = measurements.first(),
                    previousMeasurement = measurements[1],
                    firstMeasurement = measurements[1],
                    deltaFromPrevious = -1.8,
                    deltaFromFirst = -1.8,
                    bmi = 24.1
                )
            ),
            onBack = {},
            onRetry = {},
            onUpdateCustomer = { _, _, _, _, _, _, _, _ -> },
            onAddMeasurement = { _, _, _, _, _, _, _, _, _, _ -> },
            onDeleteMeasurement = { _, _ -> }
        )
    }
}
