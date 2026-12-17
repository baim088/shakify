package com.shakify.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.ShakifyApp
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles
import com.shakify.app.ui.theme.ShakifyTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BackupScreen(
    operationState: BackupOperationState,
    onExportBackup: (Uri) -> Unit,
    onRestoreBackup: (Uri, () -> Unit) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            onExportBackup(uri)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
        }
    }

    val isProcessing = operationState is BackupOperationState.Processing

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ShakifyColors.Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space4),
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space4)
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
                        contentDescription = "Kembali ke Rekap",
                        tint = ShakifyColors.TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Backup & Restore Data",
                        style = ShakifyTextStyles.pageTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = "Simpan dan pulihkan file database SQLite lokal",
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
                    )
                }
            }

            when (operationState) {
                is BackupOperationState.Processing -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ShakifyRadius.card))
                            .background(ShakifyColors.PrimarySoft)
                            .padding(ShakifySpacing.space4),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                    ) {
                        CircularProgressIndicator(
                            color = ShakifyColors.PrimaryStrong,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "Memproses file database...",
                            style = ShakifyTextStyles.body,
                            color = ShakifyColors.PrimaryStrong
                        )
                    }
                }

                is BackupOperationState.Success -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ShakifyRadius.card))
                            .background(ShakifyColors.SuccessSoft)
                            .padding(ShakifySpacing.space4),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ShakifyColors.Success
                        )
                        Text(
                            text = operationState.message,
                            style = ShakifyTextStyles.body,
                            color = ShakifyColors.Success
                        )
                    }
                }

                is BackupOperationState.Error -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ShakifyRadius.card))
                            .background(ShakifyColors.ErrorSoft)
                            .padding(ShakifySpacing.space4),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ShakifyColors.Error
                        )
                        Text(
                            text = operationState.message,
                            style = ShakifyTextStyles.body,
                            color = ShakifyColors.Error
                        )
                    }
                }

                BackupOperationState.Idle -> Unit
            }

            // Export card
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
                        text = "Ekspor Backup Database",
                        style = ShakifyTextStyles.sectionTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = "Simpan salinan file database (.db) berisi seluruh pelanggan, order, kasbon, stok kaleng, dan catatan timbang ke folder ponsel atau Google Drive.",
                        style = ShakifyTextStyles.body,
                        color = ShakifyColors.TextSecondary
                    )
                    ShakifyButton(
                        text = "Simpan Backup (.db)",
                        onClick = {
                            val dateStamp = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                            exportLauncher.launch("shakify_backup_$dateStamp.db")
                        },
                        enabled = !isProcessing,
                        leadingIcon = Icons.Rounded.Backup,
                        variant = ShakifyButtonVariant.PRIMARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Restore card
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
                        text = "Pulihkan dari File Backup",
                        style = ShakifyTextStyles.sectionTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    Text(
                        text = "Pilih file backup (.db) yang pernah disimpan untuk mengembalikan data. Data yang ada sekarang akan digantikan setelah konfirmasi.",
                        style = ShakifyTextStyles.body,
                        color = ShakifyColors.TextSecondary
                    )
                    ShakifyButton(
                        text = "Pilih File Backup (.db)",
                        onClick = {
                            importLauncher.launch(arrayOf("*/*"))
                        },
                        enabled = !isProcessing,
                        leadingIcon = Icons.Rounded.Restore,
                        variant = ShakifyButtonVariant.SECONDARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    pendingRestoreUri?.let { chosenUri ->
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            containerColor = ShakifyColors.Surface,
            title = {
                Text(
                    text = "Timpa Data Saat Ini?",
                    style = ShakifyTextStyles.sectionTitle,
                    color = ShakifyColors.TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
                    Text(
                        text = "Seluruh transaksi, kasbon, pelanggan, stok, dan riwayat timbang yang tersimpan sekarang akan diganti dengan data dari file backup yang dipilih.",
                        style = ShakifyTextStyles.body,
                        color = ShakifyColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(ShakifySpacing.space1))
                    Text(
                        text = "Aplikasi akan dimuat ulang otomatis setelah pemulihan selesai.",
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.Warning
                    )
                }
            },
            confirmButton = {
                ShakifyButton(
                    text = "Ya, Pulihkan Data",
                    onClick = {
                        pendingRestoreUri = null
                        onRestoreBackup(chosenUri) {
                            val app = context.applicationContext as ShakifyApp
                            app.reloadContainer()
                            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                            if (launchIntent != null) {
                                val restartIntent = Intent.makeRestartActivityTask(launchIntent.component)
                                context.startActivity(restartIntent)
                                (context as? Activity)?.finish()
                            }
                        }
                    },
                    variant = ShakifyButtonVariant.DESTRUCTIVE
                )
            },
            dismissButton = {
                ShakifyButton(
                    text = "Batal",
                    onClick = { pendingRestoreUri = null },
                    variant = ShakifyButtonVariant.SECONDARY
                )
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun BackupScreenPreview() {
    ShakifyTheme {
        BackupScreen(
            operationState = BackupOperationState.Idle,
            onExportBackup = {},
            onRestoreBackup = { _, _ -> },
            onBack = {}
        )
    }
}
