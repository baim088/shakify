package com.shakify.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.EmptyStateView
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.MultiContactPickerDialog
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyDialog
import com.shakify.app.ui.components.ShakifyIcons
import com.shakify.app.ui.components.ShakifyTextField
import com.shakify.app.ui.components.ShakifyTopAppBar
import com.shakify.app.ui.components.ShakifyTopBarAction
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers
import kotlinx.coroutines.launch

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
    onImportCustomers: (
        contacts: List<Pair<String, String>>,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showContactPickerDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            ShakifyTopAppBar(
                title = "Pelanggan",
                actions = {
                    if (state is UiState.Success) {
                        ShakifyTopBarAction(
                            text = "Kontak",
                            icon = Icons.Outlined.Contacts,
                            onClick = { showContactPickerDialog = true }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (state is UiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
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
                            imageVector = ShakifyIcons.UserPlus,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = "Pelanggan Baru",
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
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    LoadingStateView(message = "Memuat daftar pelanggan...")
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(ShakifyDimensions.screenPadding)
                ) {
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
                        start = ShakifyDimensions.screenPadding,
                        end = ShakifyDimensions.screenPadding,
                        top = ShakifyDimensions.screenPadding,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
                ) {
                    if (content.totalCustomerCount > 0) {
                        item(key = "search") {
                            ShakifyTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                label = "Cari pelanggan",
                                placeholder = "Ketik nama atau nomor WA",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                },
                                trailingIcon = if (searchQuery.isNotEmpty()) {
                                    {
                                        IconButton(
                                            onClick = { onSearchQueryChange("") },
                                            modifier = Modifier.size(ShakifyDimensions.touchMin)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Hapus pencarian",
                                                tint = TextSecondary
                                            )
                                        }
                                    }
                                } else null
                            )
                        }
                    }

                    if (content.totalCustomerCount == 0) {
                        item(key = "empty_all") {
                            EmptyStateView(
                                icon = Icons.Outlined.Group,
                                title = "Belum ada data pelanggan",
                                description = "Tambahkan profil pelanggan untuk menyimpan nomor WhatsApp, catatan rasa favorit, dan progres timbang badan.",
                                actionLabel = "Tambah Pelanggan",
                                actionIcon = ShakifyIcons.UserPlus,
                                onAction = { showAddDialog = true }
                            )
                        }
                    } else if (content.items.isEmpty()) {
                        item(key = "empty_search") {
                            EmptyStateView(
                                icon = Icons.Outlined.Search,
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

    if (showAddDialog) {
        CustomerFormDialog(
            existingCustomer = null,
            onDismiss = { showAddDialog = false },
            onOpenMultiContactImport = {
                showAddDialog = false
                showContactPickerDialog = true
            },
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
                        showAddDialog = false
                        onSelectCustomer(savedId)
                    },
                    onError
                )
            }
        )
    }

    if (showContactPickerDialog && state is UiState.Success) {
        MultiContactPickerDialog(
            registeredNormalizedPhones = state.data.registeredNormalizedPhones,
            onDismiss = { showContactPickerDialog = false },
            onConfirmImport = { contacts, onDone, onError ->
                onImportCustomers(
                    contacts,
                    { addedCount ->
                        onDone(addedCount)
                        showContactPickerDialog = false
                        scope.launch {
                            val msg = if (addedCount > 0) {
                                "$addedCount pelanggan ditambahkan dari kontak."
                            } else {
                                "Semua kontak yang dipilih sudah terdaftar."
                            }
                            snackbarHostState.showSnackbar(msg)
                        }
                    },
                    onError
                )
            }
        )
    }
}

@Composable
private fun CustomerRowCard(
    item: CustomerListItem,
    onClick: () -> Unit
) {
    val customer = item.customer
    ShakifyCard(
        onClick = onClick,
        modifier = Modifier.heightIn(min = ShakifyDimensions.touchMin)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                Text(
                    text = customer.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextCharcoal
                )
                if (customer.phone.isNotBlank()) {
                    Text(
                        text = customer.phone,
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = TextSecondary
                    )
                }
                if (customer.favoriteNote.isNotBlank()) {
                    Text(
                        text = "Favorit: ${customer.favoriteNote}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryGreen
                    )
                }
                if (item.unpaidAmount > 0L) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                    ) {
                        StatusChip(type = StatusChipType.KASBON)
                        RupiahText(
                            amount = item.unpaidAmount,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DebtForeground
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Buka detail ${customer.name}",
                tint = TextSecondary
            )
        }
    }
}

@Composable
fun CustomerFormDialog(
    existingCustomer: CustomerEntity?,
    onDismiss: () -> Unit,
    onOpenMultiContactImport: (() -> Unit)? = null,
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
    var name by remember { mutableStateOf(existingCustomer?.name.orEmpty()) }
    var phone by remember { mutableStateOf(existingCustomer?.phone.orEmpty()) }
    var favoriteNote by remember { mutableStateOf(existingCustomer?.favoriteNote.orEmpty()) }
    var heightText by remember {
        mutableStateOf(existingCustomer?.heightCm?.let { formatDecimalInput(it) }.orEmpty())
    }
    var targetWeightText by remember {
        mutableStateOf(existingCustomer?.targetWeightKg?.let { formatDecimalInput(it) }.orEmpty())
    }
    var nameError by remember { mutableStateOf<String?>(null) }
    var heightError by remember { mutableStateOf<String?>(null) }
    var targetError by remember { mutableStateOf<String?>(null) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    ShakifyDialog(
        title = if (existingCustomer == null) "Tambah Pelanggan" else "Edit Profil Pelanggan",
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
                    val trimmedName = name.trim()
                    val parsedHeight = parseOptionalDouble(heightText)
                    val parsedTarget = parseOptionalDouble(targetWeightText)
                    nameError = if (trimmedName.isEmpty()) "Masukkan nama pelanggan." else null
                    heightError = if (heightText.isNotBlank() && (parsedHeight == null || parsedHeight <= 0.0)) {
                        "Tinggi badan tidak valid."
                    } else null
                    targetError = if (targetWeightText.isNotBlank() && (parsedTarget == null || parsedTarget <= 0.0)) {
                        "Target berat badan tidak valid."
                    } else null

                    if (nameError == null && heightError == null && targetError == null) {
                        isSaving = true
                        submitError = null
                        onSave(
                            trimmedName,
                            phone.trim(),
                            favoriteNote.trim(),
                            parsedHeight,
                            parsedTarget,
                            { isSaving = false },
                            { err ->
                                isSaving = false
                                submitError = err
                            }
                        )
                    }
                },
                enabled = !isSaving,
                leadingIcon = ShakifyIcons.Check,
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
            if (existingCustomer == null && onOpenMultiContactImport != null) {
                ShakifyButton(
                    text = "Pilih Banyak dari Kontak HP",
                    onClick = onOpenMultiContactImport,
                    leadingIcon = Icons.Outlined.Contacts,
                    variant = ShakifyButtonVariant.SECONDARY,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            ShakifyTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = "Nama pelanggan",
                placeholder = "Contoh: Ibu Maya",
                errorText = nameError
            )
            ShakifyTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Nomor WhatsApp (opsional)",
                placeholder = "08123456789",
                isNumeric = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            ShakifyTextField(
                value = favoriteNote,
                onValueChange = { favoriteNote = it },
                label = "Catatan menu favorit (opsional)",
                placeholder = "Shake Cookies + PPP 1 scoop"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                ShakifyTextField(
                    value = heightText,
                    onValueChange = {
                        heightText = sanitizeDecimalInput(it)
                        heightError = null
                    },
                    label = "Tinggi (cm)",
                    placeholder = "158",
                    isNumeric = true,
                    errorText = heightError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                ShakifyTextField(
                    value = targetWeightText,
                    onValueChange = {
                        targetWeightText = sanitizeDecimalInput(it)
                        targetError = null
                    },
                    label = "Target (kg)",
                    placeholder = "55",
                    isNumeric = true,
                    errorText = targetError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            if (!submitError.isNullOrBlank()) {
                Text(
                    text = submitError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = com.shakify.app.ui.theme.ErrorForeground
                )
            }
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

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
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
