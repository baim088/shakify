package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.IndonesianLocale
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.ProductThumbnail
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyIcons
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.components.formatRupiah
import com.shakify.app.ui.components.resolveProductImageRes
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DebtBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.LowStockBackground
import com.shakify.app.ui.theme.LowStockForeground
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PaidForeground
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ScrimColor
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceVariant
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val rangeDisplayFmt = DateTimeFormatter.ofPattern("dd MMM yyyy", IndonesianLocale)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecapScreen(
    state: UiState<RecapUiContent>,
    selectedPeriod: RecapPeriod,
    onSelectPeriod: (RecapPeriod) -> Unit,
    onSelectCustomDateRange: (LocalDate, LocalDate) -> Unit,
    onRetry: () -> Unit,
    onOpenInventory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDateRangeDialog by remember { mutableStateOf(false) }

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
                    RecapHeader(subtitle = "Laporan tutup buku dan tren penjualan")
                    Spacer(modifier = Modifier.height(ShakifyDimensions.spaceLg))
                    LoadingStateView(message = "Memuat laporan rekap...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    RecapHeader(subtitle = "Laporan tutup buku dan tren penjualan")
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
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            maxItemsInEachRow = 2,
                            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm),
                            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                        ) {
                            RecapPeriod.entries.forEach { period ->
                                RecapPeriodPill(
                                    label = period.label,
                                    selected = selectedPeriod == period,
                                    onClick = {
                                        if (period == RecapPeriod.CUSTOM_RANGE) {
                                            onSelectPeriod(period)
                                            showDateRangeDialog = true
                                        } else {
                                            onSelectPeriod(period)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (selectedPeriod == RecapPeriod.CUSTOM_RANGE) {
                        item(key = "custom_range_strip") {
                            CustomDateRangeStrip(
                                startDate = content.customStartDate,
                                endDate = content.customEndDate,
                                onChangeRange = { showDateRangeDialog = true }
                            )
                        }
                    }

                    if (content.transactionCount == 0 && content.cashReceived == 0L && content.transferReceived == 0L) {
                        item(key = "empty_period") {
                            val emptyDesc = if (content.period == RecapPeriod.CUSTOM_RANGE) {
                                "Tidak ada transaksi pada rentang tanggal yang dipilih. Ubah rentang tanggal untuk melihat periode lain."
                            } else {
                                "Ringkasan uang tunai laci, transfer masuk, tren penjualan, dan menu terlaris akan tampil otomatis setelah ada transaksi."
                            }
                            EmptyStateView(
                                icon = Icons.Outlined.BarChart,
                                title = "Belum ada transaksi ${content.period.label.lowercase()}",
                                description = emptyDesc,
                                actionLabel = if (content.period == RecapPeriod.CUSTOM_RANGE) "Ubah Tanggal" else null,
                                actionIcon = if (content.period == RecapPeriod.CUSTOM_RANGE) ShakifyIcons.CalendarRange else null,
                                onAction = if (content.period == RecapPeriod.CUSTOM_RANGE) {
                                    { showDateRangeDialog = true }
                                } else {
                                    null
                                }
                            )
                        }
                    } else {
                        item(key = "cashbox_summary") {
                            CashboxSummaryCard(content = content)
                        }

                        item(key = "sales_breakdown") {
                            SalesBreakdownCard(content = content)
                        }

                        if (content.dailyTrend.any { it.revenue > 0L || it.transactionCount > 0 }) {
                            item(key = "sales_trend") {
                                val trendTitle = when (content.period) {
                                    RecapPeriod.LAST_7_DAYS -> "Tren Penjualan 7 Hari"
                                    RecapPeriod.THIS_MONTH -> "Tren Mingguan Bulan Ini"
                                    RecapPeriod.CUSTOM_RANGE -> "Tren Penjualan Rentang Tanggal"
                                    RecapPeriod.TODAY -> "Tren Penjualan"
                                }
                                SalesTrendCard(
                                    title = trendTitle,
                                    points = content.dailyTrend
                                )
                            }
                        }

                        if (content.topSellers.isNotEmpty()) {
                            item(key = "top_sellers") {
                                TopSellersCard(
                                    title = "Menu & Produk Terlaris",
                                    items = content.topSellers,
                                    unitLabel = "x"
                                )
                            }
                        }

                        if (content.topShakeFlavors.isNotEmpty()) {
                            item(key = "top_flavors") {
                                TopSellersCard(
                                    title = "Rasa Shake Terlaris",
                                    items = content.topShakeFlavors,
                                    unitLabel = " gelas"
                                )
                            }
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
                }

                if (showDateRangeDialog) {
                    ShakifyDateRangeDialog(
                        initialStartDate = content.customStartDate,
                        initialEndDate = content.customEndDate,
                        onDismiss = { showDateRangeDialog = false },
                        onConfirm = { start, end ->
                            showDateRangeDialog = false
                            onSelectCustomDateRange(start, end)
                        }
                    )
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
                horizontal = ShakifyDimensions.spaceSm,
                vertical = ShakifyDimensions.spaceSm
            )
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) OnPrimaryContainer else TextCharcoal,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CustomDateRangeStrip(
    startDate: LocalDate,
    endDate: LocalDate,
    onChangeRange: () -> Unit
) {
    val rangeLabel = if (startDate == endDate) {
        startDate.format(rangeDisplayFmt)
    } else {
        "${startDate.format(rangeDisplayFmt)} - ${endDate.format(rangeDisplayFmt)}"
    }
    ShakifyCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = ShakifyDimensions.spaceSm)
            ) {
                Text(
                    text = "Rentang Tanggal Dipilih",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = rangeLabel,
                    style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                    color = TextCharcoal
                )
            }
            ShakifyButton(
                text = "Ubah",
                onClick = onChangeRange,
                leadingIcon = ShakifyIcons.CalendarRange,
                variant = ShakifyButtonVariant.SECONDARY
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShakifyDateRangeDialog(
    initialStartDate: LocalDate,
    initialEndDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate) -> Unit
) {
    val initialStartMillis = remember(initialStartDate) {
        initialStartDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val initialEndMillis = remember(initialEndDate) {
        initialEndDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val pickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStartMillis,
        initialSelectedEndDateMillis = initialEndMillis
    )

    val selectedStartDate = pickerState.selectedStartDateMillis?.let {
        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
    }
    val selectedEndDate = pickerState.selectedEndDateMillis?.let {
        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
    }
    val previewRangeText = when {
        selectedStartDate != null && selectedEndDate != null -> {
            if (selectedStartDate == selectedEndDate) {
                selectedStartDate.format(rangeDisplayFmt)
            } else {
                "${selectedStartDate.format(rangeDisplayFmt)} - ${selectedEndDate.format(rangeDisplayFmt)}"
            }
        }
        selectedStartDate != null -> "${selectedStartDate.format(rangeDisplayFmt)} - Pilih tanggal akhir"
        else -> "Pilih tanggal mulai dan selesai"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ScrimColor.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(ShakifyDimensions.spaceLg),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(ShakifyDimensions.radiusDialog),
                color = SurfaceWhite,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = ShakifyDimensions.spaceLg),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = ShakifyDimensions.spaceLg),
                        verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
                    ) {
                        Text(
                            text = "Pilih Rentang Tanggal",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextCharcoal
                        )
                        Text(
                            text = previewRangeText,
                            style = MaterialTheme.typography.bodyLarge.tabularNumbers(),
                            color = PrimaryGreen
                        )
                    }

                    DateRangePicker(
                        state = pickerState,
                        title = null,
                        headline = null,
                        showModeToggle = false,
                        colors = DatePickerDefaults.colors(
                            containerColor = SurfaceWhite,
                            titleContentColor = TextCharcoal,
                            headlineContentColor = TextCharcoal,
                            weekdayContentColor = TextSecondary,
                            subheadContentColor = TextSecondary,
                            navigationContentColor = TextCharcoal,
                            yearContentColor = TextCharcoal,
                            currentYearContentColor = PrimaryGreen,
                            selectedYearContentColor = OnPrimary,
                            selectedYearContainerColor = PrimaryGreen,
                            dayContentColor = TextCharcoal,
                            selectedDayContentColor = OnPrimary,
                            selectedDayContainerColor = PrimaryGreen,
                            dayInSelectionRangeContentColor = OnPrimaryContainer,
                            dayInSelectionRangeContainerColor = PrimaryContainer,
                            todayContentColor = PrimaryGreen,
                            todayDateBorderColor = PrimaryGreen
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ShakifyDimensions.spaceLg),
                        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                    ) {
                        ShakifyButton(
                            text = "Batal",
                            onClick = onDismiss,
                            variant = ShakifyButtonVariant.SECONDARY,
                            modifier = Modifier.weight(1f)
                        )
                        ShakifyButton(
                            text = "Terapkan",
                            onClick = {
                                val start = selectedStartDate ?: initialStartDate
                                val end = selectedEndDate ?: start
                                onConfirm(start, end)
                            },
                            enabled = selectedStartDate != null,
                            leadingIcon = ShakifyIcons.Check,
                            variant = ShakifyButtonVariant.PRIMARY,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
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
private fun SalesTrendCard(
    title: String,
    points: List<DailySalesPoint>
) {
    val maxRevenue = points.maxOfOrNull { it.revenue }?.coerceAtLeast(1L) ?: 1L
    val peakPoint = points.maxByOrNull { it.revenue }
    val summaryDescription = points.joinToString(", ") {
        "${it.dateLabel}: ${formatRupiah(it.revenue)} (${it.transactionCount} transaksi)"
    }

    ShakifyCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding)
                .semantics(mergeDescendants = true) {
                    contentDescription = "$title. $summaryDescription"
                },
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextCharcoal,
                    modifier = Modifier.weight(1f)
                )
                peakPoint?.let {
                    RupiahText(
                        amount = it.revenue,
                        style = MaterialTheme.typography.titleSmall,
                        color = PrimaryGreen
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
            ) {
                val count = points.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.56f).coerceAtMost(36.dp.toPx())
                val baselineY = size.height
                val usableHeight = (size.height - 8.dp.toPx()).coerceAtLeast(1f)

                drawLine(
                    color = BorderSubtle,
                    start = Offset(0f, baselineY),
                    end = Offset(size.width, baselineY),
                    strokeWidth = 1.dp.toPx()
                )

                points.forEachIndexed { index, point ->
                    val left = index * slotWidth + (slotWidth - barWidth) / 2f
                    drawRoundRect(
                        color = SurfaceVariant,
                        topLeft = Offset(left, 4.dp.toPx()),
                        size = Size(barWidth, usableHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    if (point.revenue > 0L) {
                        val ratio = point.revenue.toFloat() / maxRevenue.toFloat()
                        val barHeight = (usableHeight * ratio).coerceAtLeast(6.dp.toPx())
                        drawRoundRect(
                            color = PrimaryGreen,
                            topLeft = Offset(left, baselineY - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                points.forEach { point ->
                    Text(
                        text = point.dateLabel,
                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TopSellersCard(
    title: String,
    items: List<TopSellerItem>,
    unitLabel: String
) {
    ShakifyCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextCharcoal
            )
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
                ) {
                    val hasPhoto = resolveProductImageRes(item.name) != null
                    if (hasPhoto) {
                        ProductThumbnail(name = item.name, size = 40.dp)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                                .background(PrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                                color = OnPrimaryContainer
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextCharcoal
                        )
                        Text(
                            text = "${item.qty}$unitLabel terjual",
                            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                            color = TextSecondary
                        )
                    }
                    if (item.revenue > 0L) {
                        RupiahText(
                            amount = item.revenue,
                            style = MaterialTheme.typography.titleSmall,
                            color = PrimaryGreen
                        )
                    }
                }
            }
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
                leadingIcon = ShakifyIcons.PackageOpen,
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

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun RecapScreenPreview() {
    ShakifyTheme {
        RecapScreen(
            state = UiState.Success(
                RecapUiContent(
                    period = RecapPeriod.CUSTOM_RANGE,
                    periodDateLabel = "Laporan 12 Des 2026 - 18 Des 2026",
                    cashReceived = 480000L,
                    transferReceived = 195000L,
                    oldDebtRepaid = 45000L,
                    newDebtInPeriod = 50000L,
                    totalOutstandingDebt = 120000L,
                    cupsSold = 16,
                    transactionCount = 17,
                    servingRevenue = 680000L,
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
                    totalInventoryCount = 15,
                    dailyTrend = listOf(
                        DailySalesPoint("12/12", 90000L, 2),
                        DailySalesPoint("13/12", 135000L, 3),
                        DailySalesPoint("14/12", 45000L, 1),
                        DailySalesPoint("15/12", 180000L, 4),
                        DailySalesPoint("16/12", 90000L, 2),
                        DailySalesPoint("17/12", 90000L, 2),
                        DailySalesPoint("18/12", 145000L, 3)
                    ),
                    topSellers = listOf(
                        TopSellerItem("Paket Harian Lengkap", 12, 540000L),
                        TopSellerItem("Shake Satuan", 4, 140000L)
                    ),
                    topShakeFlavors = listOf(
                        TopSellerItem("Dutch Chocolate", 8, 360000L),
                        TopSellerItem("Wild Berry", 5, 225000L)
                    )
                )
            ),
            selectedPeriod = RecapPeriod.CUSTOM_RANGE,
            onSelectPeriod = {},
            onSelectCustomDateRange = { _, _ -> },
            onRetry = {},
            onOpenInventory = {}
        )
    }
}
