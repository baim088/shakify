package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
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

private enum class CustomerDetailTab {
    ORDERS,
    PROGRESS
}

private val detailLocale = Locale("in", "ID")
private val detailDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", detailLocale)
private val chartDateFormatter = DateTimeFormatter.ofPattern("dd/MM", detailLocale)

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
    var showEditCustomerSheet by remember { mutableStateOf(false) }
    var showAddMeasurementSheet by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<BodyMeasurementEntity?>(null) }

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
                    DetailTopBar(title = "Detail Pelanggan", onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    LoadingStateView(message = "Memuat detail pelanggan...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    DetailTopBar(title = "Detail Pelanggan", onBack = onBack)
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    ErrorStateView(message = state.message, onRetry = onRetry)
                }
            }

            is UiState.Success -> {
                val content = state.data
                val customer = content.customer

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
                        DetailTopBar(
                            title = customer.name,
                            onBack = onBack,
                            trailingAction = {
                                ShakifyButton(
                                    text = "Edit",
                                    onClick = { showEditCustomerSheet = true },
                                    leadingIcon = Icons.Rounded.Edit,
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
                            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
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
                                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                            ) {
                                ShakifyButton(
                                    text = "Timbang Baru",
                                    onClick = { showAddMeasurementSheet = true },
                                    leadingIcon = Icons.Rounded.Add,
                                    variant = ShakifyButtonVariant.PRIMARY,
                                    modifier = Modifier.weight(1f)
                                )
                                ShakifyButton(
                                    text = "Share WA",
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
                                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                                    variant = ShakifyButtonVariant.WHATSAPP,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (content.measurements.isEmpty()) {
                            item(key = "empty_measurements") {
                                EmptyStateView(
                                    icon = Icons.Rounded.MonitorWeight,
                                    title = "Belum ada catatan timbang",
                                    description = "Catat berat badan dan komposisi tubuh pelanggan untuk memantau grafik perkembangan dan membagikan hasil ke WhatsApp.",
                                    actionLabel = "Input Timbang Pertama",
                                    actionIcon = Icons.Rounded.Add,
                                    onAction = { showAddMeasurementSheet = true }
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
                                    style = ShakifyTextStyles.sectionTitle,
                                    color = ShakifyColors.TextPrimary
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
                                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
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

                if (showEditCustomerSheet) {
                    CustomerFormSheet(
                        existingCustomer = customer,
                        onDismiss = { showEditCustomerSheet = false },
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
                                    showEditCustomerSheet = false
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Profil pelanggan diperbarui.")
                                    }
                                },
                                onError
                            )
                        }
                    )
                }

                if (showAddMeasurementSheet) {
                    AddMeasurementSheet(
                        customerName = customer.name,
                        onDismiss = { showAddMeasurementSheet = false },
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
                                    showAddMeasurementSheet = false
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
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = ShakifyColors.Surface,
            title = {
                Text(
                    text = "Hapus Catatan Timbang?",
                    style = ShakifyTextStyles.sectionTitle,
                    color = ShakifyColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Data berat badan ${formatKg(target.weightKg)} kg akan dihapus dari riwayat pelanggan.",
                    style = ShakifyTextStyles.body,
                    color = ShakifyColors.TextSecondary
                )
            },
            confirmButton = {
                ShakifyButton(
                    text = "Hapus",
                    onClick = {
                        onDeleteMeasurement(target) { err ->
                            scope.launch { snackbarHostState.showSnackbar(err) }
                        }
                        deleteTarget = null
                    },
                    variant = ShakifyButtonVariant.DESTRUCTIVE
                )
            },
            dismissButton = {
                ShakifyButton(
                    text = "Batal",
                    onClick = { deleteTarget = null },
                    variant = ShakifyButtonVariant.SECONDARY
                )
            }
        )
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
        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali ke daftar pelanggan",
                tint = ShakifyColors.TextPrimary
            )
        }
        Text(
            text = title,
            style = ShakifyTextStyles.pageTitle,
            color = ShakifyColors.TextPrimary,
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
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
        ) {
            Text(
                text = if (customer.phone.isNotBlank()) "WhatsApp: ${customer.phone}" else "Nomor WhatsApp belum diisi",
                style = ShakifyTextStyles.body.copy(fontFeatureSettings = "tnum"),
                color = ShakifyColors.TextSecondary
            )
            if (customer.favoriteNote.isNotBlank()) {
                Text(
                    text = "Favorit: ${customer.favoriteNote}",
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.PrimaryStrong,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ShakifyRadius.small))
                        .background(ShakifyColors.PrimarySoft)
                        .padding(ShakifySpacing.space3)
                )
            }
            if (customer.heightCm != null || customer.targetWeightKg != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
                ) {
                    customer.heightCm?.let { h ->
                        Text(
                            text = "Tinggi: ${formatKg(h)} cm",
                            style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                            color = ShakifyColors.TextSecondary
                        )
                    }
                    customer.targetWeightKg?.let { t ->
                        Text(
                            text = "Target: ${formatKg(t)} kg",
                            style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                            color = ShakifyColors.TextSecondary
                        )
                    }
                }
            }
            if (totalUnpaid > 0L) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ShakifyRadius.small))
                        .background(ShakifyColors.ErrorSoft)
                        .padding(ShakifySpacing.space3),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusChip(type = StatusChipType.KASBON)
                    RupiahText(
                        amount = totalUnpaid,
                        style = ShakifyTextStyles.cardTitle,
                        color = ShakifyColors.Error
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
private fun WeightProgressSummaryCards(content: CustomerDetailContent) {
    val latest = content.latestMeasurement ?: return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(ShakifyRadius.card))
                .background(ShakifyColors.PastelPeach)
                .border(1.dp, ShakifyColors.Border, RoundedCornerShape(ShakifyRadius.card))
                .padding(ShakifySpacing.space4),
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
        ) {
            Text(
                text = "Berat Terakhir",
                style = ShakifyTextStyles.supporting,
                color = ShakifyColors.TextSecondary
            )
            Text(
                text = "${formatKg(latest.weightKg)} kg",
                style = ShakifyTextStyles.nominal,
                color = ShakifyColors.TextPrimary
            )
            content.deltaFromPrevious?.let { diff ->
                val sign = if (diff > 0) "+" else ""
                Text(
                    text = "$sign${formatKg(diff)} kg dari sebelumnya",
                    style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                    color = if (diff <= 0.0) ShakifyColors.Success else ShakifyColors.Warning
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(ShakifyRadius.card))
                .background(ShakifyColors.PastelMint)
                .border(1.dp, ShakifyColors.Border, RoundedCornerShape(ShakifyRadius.card))
                .padding(ShakifySpacing.space4),
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
        ) {
            if (content.deltaFromFirst != null) {
                val sign = if (content.deltaFromFirst > 0) "+" else ""
                Text(
                    text = "Total Progres",
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.TextSecondary
                )
                Text(
                    text = "$sign${formatKg(content.deltaFromFirst)} kg",
                    style = ShakifyTextStyles.nominal,
                    color = if (content.deltaFromFirst <= 0.0) ShakifyColors.Success else ShakifyColors.Warning
                )
            } else {
                Text(
                    text = "BMI",
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.TextSecondary
                )
                Text(
                    text = content.bmi?.let { formatKg(it) } ?: "Belum ada tinggi",
                    style = if (content.bmi != null) ShakifyTextStyles.nominal else ShakifyTextStyles.supporting,
                    color = ShakifyColors.TextPrimary
                )
            }
            if (content.deltaFromFirst != null && content.bmi != null) {
                Text(
                    text = "BMI: ${formatKg(content.bmi)}",
                    style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                    color = ShakifyColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun WeightTrendChartCard(
    measurementsChronological: List<BodyMeasurementEntity>,
    targetWeightKg: Double?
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
            Text(
                text = "Grafik Tren Berat Badan (kg)",
                style = ShakifyTextStyles.cardTitle,
                color = ShakifyColors.TextPrimary
            )

            if (measurementsChronological.size < 2) {
                Text(
                    text = "Tambah minimal 2 kali timbang untuk menampilkan garis tren berat badan.",
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.TextSecondary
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

                val lineColor = ShakifyColors.PrimaryStrong
                val dotFill = ShakifyColors.Primary
                val targetLineColor = ShakifyColors.Success
                val gridColor = ShakifyColors.Border

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.height(140.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatKg(maxY),
                            style = ShakifyTextStyles.navLabel.copy(fontFeatureSettings = "tnum"),
                            color = ShakifyColors.TextMuted
                        )
                        Text(
                            text = formatKg(minY),
                            style = ShakifyTextStyles.navLabel.copy(fontFeatureSettings = "tnum"),
                            color = ShakifyColors.TextMuted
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

                        // Baseline grid lines
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, 0f),
                            end = Offset(w, 0f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, h / 2f),
                            end = Offset(w, h / 2f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, h),
                            end = Offset(w, h),
                            strokeWidth = 2f
                        )

                        if (targetWeightKg != null) {
                            val targetY = (h - ((targetWeightKg - minY) / rangeY).toFloat() * h).coerceIn(0f, h)
                            drawLine(
                                color = targetLineColor,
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
                            color = lineColor,
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )

                        points.forEach { pt ->
                            drawCircle(
                                color = Color.White,
                                radius = 10f,
                                center = pt
                            )
                            drawCircle(
                                color = dotFill,
                                radius = 7f,
                                center = pt
                            )
                        }
                    }
                }

                val firstDate = Instant.ofEpochMilli(measurementsChronological.first().measuredAt)
                    .atZone(ZoneId.systemDefault())
                    .format(chartDateFormatter)
                val lastDate = Instant.ofEpochMilli(measurementsChronological.last().measuredAt)
                    .atZone(ZoneId.systemDefault())
                    .format(chartDateFormatter)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = firstDate,
                        style = ShakifyTextStyles.navLabel.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextSecondary
                    )
                    if (targetWeightKg != null) {
                        Text(
                            text = "Garis putus: Target ${formatKg(targetWeightKg)} kg",
                            style = ShakifyTextStyles.navLabel.copy(fontFeatureSettings = "tnum"),
                            color = ShakifyColors.Success
                        )
                    }
                    Text(
                        text = lastDate,
                        style = ShakifyTextStyles.navLabel.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextSecondary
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
    val dateText = remember(measurement.measuredAt) {
        Instant.ofEpochMilli(measurement.measuredAt)
            .atZone(ZoneId.systemDefault())
            .format(detailDateFormatter)
    }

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
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${formatKg(measurement.weightKg)} kg",
                        style = ShakifyTextStyles.nominal,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = dateText,
                        style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextSecondary
                    )
                }
                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus catatan timbang",
                        tint = ShakifyColors.Error
                    )
                }
            }

            val extras = buildList {
                measurement.bodyFatPct?.let { add("Lemak: ${formatKg(it)}%") }
                measurement.visceralFat?.let { add("Visceral: ${formatKg(it)}") }
                measurement.waterPct?.let { add("Air: ${formatKg(it)}%") }
                measurement.muscleMassKg?.let { add("Otot: ${formatKg(it)} kg") }
                measurement.metabolicAge?.let { add("Usia Sel: $it th") }
            }
            if (extras.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
                ) {
                    extras.forEach { badge ->
                        Text(
                            text = badge,
                            style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                            color = ShakifyColors.TextSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(ShakifyRadius.small))
                                .background(ShakifyColors.Background)
                                .padding(horizontal = ShakifySpacing.space2, vertical = 4.dp)
                        )
                    }
                }
            }

            if (measurement.note.isNotBlank()) {
                Text(
                    text = measurement.note,
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun CustomerOrderHistoryCard(details: TransactionWithDetails) {
    val tx = details.transaction
    val dateText = remember(tx.date) {
        Instant.ofEpochMilli(tx.date).atZone(ZoneId.systemDefault()).format(detailDateFormatter)
    }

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
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dateText,
                        style = ShakifyTextStyles.supporting.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = when (tx.orderType) {
                            OrderType.DINE_IN -> "Minum di Tempat"
                            OrderType.TAKE_AWAY -> "Bungkus"
                            OrderType.RETAIL_ONLY -> "Produk Utuh"
                        },
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
                    )
                }
                when (tx.paymentStatus) {
                    PaymentStatus.PAID -> StatusChip(type = StatusChipType.LUNAS)
                    PaymentStatus.PARTIAL -> StatusChip(type = StatusChipType.CICIL)
                    PaymentStatus.UNPAID -> StatusChip(type = StatusChipType.KASBON)
                }
            }

            HorizontalDivider(color = ShakifyColors.Border)

            details.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.qty}x ${item.productNameSnapshot}",
                        style = ShakifyTextStyles.body.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    RupiahText(
                        amount = item.unitPrice * item.qty,
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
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
                    style = ShakifyTextStyles.supporting,
                    color = ShakifyColors.TextSecondary
                )
                RupiahText(
                    amount = tx.totalAmount,
                    style = ShakifyTextStyles.cardTitle,
                    color = ShakifyColors.TextPrimary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMeasurementSheet(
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var weightText by remember { mutableStateOf("") }
    var bodyFatText by remember { mutableStateOf("") }
    var visceralFatText by remember { mutableStateOf("") }
    var waterText by remember { mutableStateOf("") }
    var muscleText by remember { mutableStateOf("") }
    var metabolicAgeText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ShakifySpacing.space5)
                .padding(bottom = ShakifySpacing.space5),
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Input Timbang Badan",
                        style = ShakifyTextStyles.sectionTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = customerName,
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
                        contentDescription = "Tutup form timbang",
                        tint = ShakifyColors.TextSecondary
                    )
                }
            }

            OutlinedTextField(
                value = weightText,
                onValueChange = {
                    weightText = sanitizeDecimalInput(it)
                    errorMsg = null
                },
                label = { Text("Berat badan (kg) - wajib") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(ShakifyRadius.small),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
            ) {
                OutlinedTextField(
                    value = bodyFatText,
                    onValueChange = { bodyFatText = sanitizeDecimalInput(it) },
                    label = { Text("Lemak tubuh (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = visceralFatText,
                    onValueChange = { visceralFatText = sanitizeDecimalInput(it) },
                    label = { Text("Lemak visceral") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
            ) {
                OutlinedTextField(
                    value = waterText,
                    onValueChange = { waterText = sanitizeDecimalInput(it) },
                    label = { Text("Kadar air (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = muscleText,
                    onValueChange = { muscleText = sanitizeDecimalInput(it) },
                    label = { Text("Massa otot (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = metabolicAgeText,
                onValueChange = { metabolicAgeText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Usia sel (opsional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(ShakifyRadius.small),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan / lingkar perut (opsional)") },
                singleLine = true,
                shape = RoundedCornerShape(ShakifyRadius.small),
                modifier = Modifier.fillMaxWidth()
            )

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
                text = if (isSaving) "Menyimpan..." else "Simpan Hasil Timbang",
                onClick = {
                    val weight = parseOptionalDouble(weightText)
                    if (weight == null || weight <= 0.0) {
                        errorMsg = "Masukkan berat badan yang valid dalam kg."
                    } else {
                        isSaving = true
                        errorMsg = null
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
                                errorMsg = err
                            }
                        )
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

private fun formatKg(value: Double): String = String.format(detailLocale, "%.1f", value)

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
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
