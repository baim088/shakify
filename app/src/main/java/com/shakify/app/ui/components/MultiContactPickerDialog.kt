package com.shakify.app.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.OnPrimary
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.SurfaceVariant
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers
import com.shakify.app.util.PhoneContactEntry
import com.shakify.app.util.PhoneContactLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MultiContactPickerDialog(
    registeredNormalizedPhones: Set<String>,
    onDismiss: () -> Unit,
    onConfirmImport: (
        contacts: List<Pair<String, String>>,
        onDone: (Int) -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(PhoneContactLoader.hasReadContactsPermission(context)) }
    var permissionDeniedOnce by remember { mutableStateOf(false) }
    var isLoadingContacts by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableIntStateOf(0) }
    var contacts by remember { mutableStateOf<List<PhoneContactEntry>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isImporting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (!granted) {
            permissionDeniedOnce = true
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    LaunchedEffect(hasPermission, reloadTick) {
        if (!hasPermission) return@LaunchedEffect
        isLoadingContacts = true
        loadError = null
        val result = runCatching {
            withContext(Dispatchers.IO) {
                PhoneContactLoader.loadPhoneContacts(context)
            }
        }
        isLoadingContacts = false
        result
            .onSuccess { contacts = it }
            .onFailure { loadError = it.localizedMessage ?: "Gagal membaca daftar kontak telepon." }
    }

    val filteredContacts = remember(contacts, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            contacts
        } else {
            contacts.filter {
                it.name.lowercase().contains(q) ||
                    it.phone.lowercase().contains(q) ||
                    it.normalizedDigits.contains(q)
            }
        }
    }

    val activity = context as? Activity
    val shouldShowRationale = activity != null &&
        ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.READ_CONTACTS)

    ShakifyDialog(
        title = "Pilih dari Kontak HP",
        onDismiss = { if (!isImporting) onDismiss() },
        dismissOnClickOutside = !isImporting,
        modifier = Modifier.imePadding(),
        actions = {
            ShakifyButton(
                text = "Batal",
                onClick = onDismiss,
                enabled = !isImporting,
                variant = ShakifyButtonVariant.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            ShakifyButton(
                text = if (isImporting) "Menyimpan..." else "Tambah (${selectedKeys.size})",
                onClick = {
                    val chosen = contacts
                        .filter { it.key in selectedKeys && it.normalizedDigits !in registeredNormalizedPhones }
                        .map { it.name to it.phone }
                    if (chosen.isEmpty()) {
                        submitError = "Pilih minimal 1 kontak baru."
                        return@ShakifyButton
                    }
                    isImporting = true
                    submitError = null
                    onConfirmImport(
                        chosen,
                        { isImporting = false },
                        { err ->
                            isImporting = false
                            submitError = err
                        }
                    )
                },
                enabled = selectedKeys.isNotEmpty() && !isImporting && hasPermission,
                leadingIcon = ShakifyIcons.Check,
                variant = ShakifyButtonVariant.PRIMARY,
                modifier = Modifier.weight(1f)
            )
        }
    ) {
        when {
            !hasPermission -> {
                EmptyStateView(
                    icon = Icons.Outlined.Contacts,
                    title = "Izin akses kontak diperlukan",
                    description = "Izinkan akses kontak agar Anda bisa mencentang lebih dari satu kontak sekaligus untuk dijadikan pelanggan."
                )
                Spacer(modifier = Modifier.height(ShakifyDimensions.spaceSm))
                ShakifyButton(
                    text = "Izinkan Kontak",
                    onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.fillMaxWidth()
                )
                if (permissionDeniedOnce && !shouldShowRationale) {
                    ShakifyButton(
                        text = "Buka Pengaturan Izin",
                        onClick = {
                            val settingsIntent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            context.startActivity(settingsIntent)
                        },
                        variant = ShakifyButtonVariant.SECONDARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            isLoadingContacts -> {
                LoadingStateView(message = "Membaca kontak telepon...")
            }

            loadError != null -> {
                ErrorStateView(
                    message = loadError.orEmpty(),
                    onRetry = { reloadTick += 1 }
                )
            }

            contacts.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Outlined.Contacts,
                    title = "Tidak ada kontak bernomor",
                    description = "Kontak telepon dengan nomor aktif tidak ditemukan di perangkat ini."
                )
            }

            else -> {
                ShakifyTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Cari kontak",
                    placeholder = "Ketik nama atau nomor HP",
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
                                onClick = { searchQuery = "" },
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedKeys.size} kontak dipilih",
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = if (selectedKeys.isNotEmpty()) PrimaryGreen else TextSecondary
                    )
                    if (selectedKeys.isNotEmpty()) {
                        ShakifyButton(
                            text = "Hapus Pilihan",
                            onClick = { selectedKeys = emptySet() },
                            variant = ShakifyButtonVariant.GHOST
                        )
                    }
                }

                if (filteredContacts.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Outlined.Search,
                        title = "Kontak tidak ditemukan",
                        description = "Tidak ada kontak yang cocok dengan \"$searchQuery\".",
                        actionLabel = "Reset Pencarian",
                        actionIcon = Icons.Rounded.Close,
                        onAction = { searchQuery = "" }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp, max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                    ) {
                        items(
                            items = filteredContacts,
                            key = { it.key }
                        ) { entry ->
                            val alreadyRegistered = entry.normalizedDigits in registeredNormalizedPhones
                            val checked = entry.key in selectedKeys
                            ContactPickRow(
                                entry = entry,
                                checked = checked,
                                alreadyRegistered = alreadyRegistered,
                                onToggle = { isChecked ->
                                    if (!alreadyRegistered) {
                                        selectedKeys = if (isChecked) {
                                            selectedKeys + entry.key
                                        } else {
                                            selectedKeys - entry.key
                                        }
                                        submitError = null
                                    }
                                }
                            )
                        }
                    }
                }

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
}

@Composable
private fun ContactPickRow(
    entry: PhoneContactEntry,
    checked: Boolean,
    alreadyRegistered: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
    val containerColor = when {
        alreadyRegistered -> SurfaceVariant
        checked -> PrimaryContainer
        else -> SurfaceWhite
    }
    val borderColor = when {
        alreadyRegistered -> BorderSubtle
        checked -> PrimaryGreen
        else -> BorderSubtle
    }
    val borderWidth = if (checked && !alreadyRegistered) {
        ShakifyDimensions.focusBorderWidth
    } else {
        ShakifyDimensions.borderWidth
    }
    val stateLabel = when {
        alreadyRegistered -> "sudah terdaftar"
        checked -> "dipilih"
        else -> "belum dipilih"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ShakifyDimensions.ctaMin)
            .clip(shape)
            .toggleable(
                value = checked,
                enabled = !alreadyRegistered,
                role = Role.Checkbox,
                onValueChange = onToggle
            )
            .semantics {
                contentDescription = "${entry.name}, ${entry.phone}, $stateLabel"
            },
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ShakifyDimensions.spaceMd, vertical = ShakifyDimensions.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Box(
                modifier = Modifier
                    .size(ShakifyDimensions.serveCheckboxVisual)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (checked && !alreadyRegistered) PrimaryGreen else SurfaceWhite)
                    .border(
                        width = ShakifyDimensions.focusBorderWidth,
                        color = when {
                            alreadyRegistered -> BorderSubtle
                            checked -> PrimaryGreen
                            else -> BorderControl
                        },
                        shape = RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (checked && !alreadyRegistered) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = OnPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (checked && !alreadyRegistered) OnPrimaryContainer else TextCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.phone,
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (alreadyRegistered) {
                StatusChip(
                    type = StatusChipType.LUNAS,
                    label = "Terdaftar"
                )
            }
        }
    }
}
