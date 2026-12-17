package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.CustomerEntity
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
fun CustomerListScreen(
    state: UiState<CustomerListUiContent>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onSelectCustomer: (Long) -> Unit,
    onSaveCustomer: (
        id: Long?,
        name: String,
        phone: String,
        favoriteNote: String,
        heightCm: Double?,
        targetWeightKg: Double?,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ShakifyColors.Background,
        floatingActionButton = {
            if (state is UiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = { showAddSheet = true },
                    shape = RoundedCornerShape(ShakifyRadius.pill),
                    containerColor = ShakifyColors.PrimaryStrong,
                    contentColor = Color.White,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = "Pelanggan Baru",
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
                    CustomerListHeader()
                    Spacer(modifier = Modifier.height(ShakifySpacing.space4))
                    LoadingStateView(message = "Memuat daftar pelanggan...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4)
                ) {
                    CustomerListHeader()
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
                        start = ShakifySpacing.space5,
                        end = ShakifySpacing.space5,
                        top = ShakifySpacing.space4,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                ) {
                    item(key = "header") {
                        CustomerListHeader(totalCount = content.totalCustomerCount)
                    }

                    if (content.totalCustomerCount > 0) {
                        item(key = "search") {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                label = { Text("Cari nama atau nomor WA") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = ShakifyColors.TextMuted
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { onSearchQueryChange("") },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Hapus pencarian",
                                                tint = ShakifyColors.TextSecondary
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(ShakifyRadius.small),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ShakifyColors.Primary,
                                    unfocusedBorderColor = ShakifyColors.Border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                            )
                        }
                    }

                    if (content.totalCustomerCount == 0) {
                        item(key = "empty_all") {
                            EmptyStateView(
                                icon = Icons.Rounded.Group,
                                title = "Belum ada data pelanggan",
                                description = "Tambahkan profil pelanggan untuk menyimpan nomor WhatsApp, catatan rasa favorit, dan progres timbang badan.",
                                actionLabel = "Tambah Pelanggan",
                                actionIcon = Icons.Rounded.PersonAdd,
                                onAction = { showAddSheet = true }
                            )
                        }
                    } else if (content.items.isEmpty()) {
                        item(key = "empty_search") {
                            EmptyStateView(
                                icon = Icons.Rounded.Search,
                                title = "Pelanggan tidak ditemukan",
                                description = "Tidak ada pelanggan yang cocok dengan kata kunci \"$searchQuery\".",
                                actionLabel = "Reset Pencarian",
                                actionIcon = Icons.Rounded.Close,
                                onAction = { onSearchQueryChange("") }
                            )
                        }
                    } else {
                        items(
                            items = content.items,
                            key = { it.customer.id }
                        ) { item ->
                            CustomerRowCard(
                                item = item,
                                onClick = { onSelectCustomer(item.customer.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        CustomerFormSheet(
            existingCustomer = null,
            onDismiss = { showAddSheet = false },
            onSave = { name, phone, fav, heightCm, targetWeightKg, onDone, onError ->
                onSaveCustomer(
                    null,
                    name,
                    phone,
                    fav,
                    heightCm,
                    targetWeightKg,
                    { savedId ->
                        onDone()
                        showAddSheet = false
                        onSelectCustomer(savedId)
                    },
                    onError
                )
            }
        )
    }
}

@Composable
private fun CustomerListHeader(totalCount: Int? = null) {
    Column {
        Text(
            text = "Pelanggan",
            style = ShakifyTextStyles.pageTitle,
            color = ShakifyColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(ShakifySpacing.space1))
        val subtitle = if (totalCount != null && totalCount > 0) {
            "$totalCount pelanggan terdaftar, ketuk nama untuk detail & timbang"
        } else {
            "Profil pelanggan, riwayat order, dan timbang badan"
        }
        Text(
            text = subtitle,
            style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
            color = ShakifyColors.TextSecondary
        )
    }
}

@Composable
private fun CustomerRowCard(
    item: CustomerListItem,
    onClick: () -> Unit
) {
    val customer = item.customer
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
                .padding(horizontal = ShakifySpacing.space4, vertical = ShakifySpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
            ) {
                Text(
                    text = customer.name,
                    style = ShakifyTextStyles.cardTitle,
                    color = ShakifyColors.TextPrimary
                )
                if (customer.phone.isNotBlank()) {
                    Text(
                        text = customer.phone,
                        style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextSecondary
                    )
                }
                if (customer.favoriteNote.isNotBlank()) {
                    Text(
                        text = "Favorit: ${customer.favoriteNote}",
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.PrimaryStrong
                    )
                }
                if (item.unpaidAmount > 0L) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                    ) {
                        StatusChip(type = StatusChipType.KASBON)
                        RupiahText(
                            amount = item.unpaidAmount,
                            style = ShakifyTextStyles.supporting,
                            color = ShakifyColors.Error
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Buka detail ${customer.name}",
                tint = ShakifyColors.TextMuted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormSheet(
    existingCustomer: CustomerEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        phone: String,
        favoriteNote: String,
        heightCm: Double?,
        targetWeightKg: Double?,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existingCustomer?.name.orEmpty()) }
    var phone by remember { mutableStateOf(existingCustomer?.phone.orEmpty()) }
    var favoriteNote by remember { mutableStateOf(existingCustomer?.favoriteNote.orEmpty()) }
    var heightText by remember {
        mutableStateOf(existingCustomer?.heightCm?.let { formatDecimalInput(it) }.orEmpty())
    }
    var targetWeightText by remember {
        mutableStateOf(existingCustomer?.targetWeightKg?.let { formatDecimalInput(it) }.orEmpty())
    }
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
                Text(
                    text = if (existingCustomer == null) "Tambah Pelanggan" else "Edit Profil Pelanggan",
                    style = ShakifyTextStyles.sectionTitle,
                    color = ShakifyColors.TextPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup form pelanggan",
                        tint = ShakifyColors.TextSecondary
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMsg = null
                },
                label = { Text("Nama pelanggan (wajib)") },
                singleLine = true,
                shape = RoundedCornerShape(ShakifyRadius.small),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Nomor WhatsApp (misal 0812...)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(ShakifyRadius.small),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = favoriteNote,
                onValueChange = { favoriteNote = it },
                label = { Text("Catatan rasa favorit (opsional)") },
                singleLine = true,
                shape = RoundedCornerShape(ShakifyRadius.small),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
            ) {
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = sanitizeDecimalInput(it) },
                    label = { Text("Tinggi (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = targetWeightText,
                    onValueChange = { targetWeightText = sanitizeDecimalInput(it) },
                    label = { Text("Target (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.weight(1f)
                )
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
                text = if (isSaving) "Menyimpan..." else "Simpan Pelanggan",
                onClick = {
                    val trimmedName = name.trim()
                    val parsedHeight = parseOptionalDouble(heightText)
                    val parsedTarget = parseOptionalDouble(targetWeightText)
                    when {
                        trimmedName.isEmpty() -> {
                            errorMsg = "Nama pelanggan wajib diisi."
                        }
                        heightText.isNotBlank() && (parsedHeight == null || parsedHeight <= 0.0) -> {
                            errorMsg = "Tinggi badan tidak valid."
                        }
                        targetWeightText.isNotBlank() && (parsedTarget == null || parsedTarget <= 0.0) -> {
                            errorMsg = "Target berat badan tidak valid."
                        }
                        else -> {
                            isSaving = true
                            errorMsg = null
                            onSave(
                                trimmedName,
                                phone.trim(),
                                favoriteNote.trim(),
                                parsedHeight,
                                parsedTarget,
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

fun sanitizeDecimalInput(raw: String): String {
    val normalized = raw.replace(',', '.')
    val sb = StringBuilder()
    var hasDot = false
    for (ch in normalized) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !hasDot) {
            hasDot = true
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun parseOptionalDouble(text: String): Double? {
    val clean = text.trim().replace(',', '.')
    if (clean.isEmpty()) return null
    return clean.toDoubleOrNull()
}

private fun formatDecimalInput(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun CustomerListScreenPreview() {
    ShakifyTheme {
        CustomerListScreen(
            state = UiState.Success(
                CustomerListUiContent(
                    items = listOf(
                        CustomerListItem(
                            customer = CustomerEntity(
                                id = 1L,
                                name = "Ibu Maya",
                                phone = "081234567890",
                                favoriteNote = "Shake Cookies + PPP 1x"
                            ),
                            unpaidAmount = 45000L
                        )
                    ),
                    totalCustomerCount = 1
                )
            ),
            searchQuery = "",
            onSearchQueryChange = {},
            onRetry = {},
            onSelectCustomer = {},
            onSaveCustomer = { _, _, _, _, _, _, _, _ -> }
        )
    }
}
