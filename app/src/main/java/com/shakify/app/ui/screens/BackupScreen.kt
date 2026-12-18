package com.shakify.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.shakify.app.ShakifyApp
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyDialog
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.ErrorBackground
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PaidBackground
import com.shakify.app.ui.theme.PaidForeground
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers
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
        containerColor = AppBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(ShakifyDimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceLg)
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
                        contentDescription = "Kembali ke Pengaturan",
                        tint = TextCharcoal
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Backup & Restore",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextCharcoal
                    )
                    Text(
                        text = "Simpan dan pulihkan database lokal (.db)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            when (operationState) {
                is BackupOperationState.Processing -> {
                    Text(
                        text = "Memproses file database...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnPrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ShakifyDimensions.radiusCard))
                            .background(PrimaryContainer)
                            .padding(ShakifyDimensions.cardPadding)
                    )
                }

                is BackupOperationState.Success -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ShakifyDimensions.radiusCard))
                            .background(PaidBackground)
                            .padding(ShakifyDimensions.cardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = PaidForeground
                        )
                        Text(
                            text = operationState.message,
                            style = MaterialTheme.typography.bodyLarge.tabularNumbers(),
                            color = PaidForeground
                        )
                    }
                }

                is BackupOperationState.Error -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ShakifyDimensions.radiusCard))
                            .background(ErrorBackground)
                            .padding(ShakifyDimensions.cardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = ErrorForeground
                        )
                        Text(
                            text = operationState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ErrorForeground
                        )
                    }
                }

                BackupOperationState.Idle -> Unit
            }

            ShakifyCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ShakifyDimensions.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
                ) {
                    Text(
                        text = "Ekspor Backup Database",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextCharcoal
                    )
                    Text(
                        text = "Simpan salinan file database (.db) berisi seluruh pelanggan, order, kasbon, stok kaleng, dan catatan timbang ke folder ponsel atau Google Drive.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                    ShakifyButton(
                        text = if (isProcessing) "Memproses..." else "Simpan Backup (.db)",
                        onClick = {
                            val dateStamp = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                            exportLauncher.launch("shakify_backup_$dateStamp.db")
                        },
                        enabled = !isProcessing,
                        leadingIcon = Icons.Outlined.Backup,
                        variant = ShakifyButtonVariant.PRIMARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            ShakifyCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ShakifyDimensions.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
                ) {
                    Text(
                        text = "Pulihkan dari File Backup",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextCharcoal
                    )
                    Text(
                        text = "Pilih file backup (.db) yang pernah disimpan untuk mengembalikan data. Data yang ada sekarang akan digantikan setelah konfirmasi.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                    ShakifyButton(
                        text = "Pilih File Backup (.db)",
                        onClick = { importLauncher.launch(arrayOf("*/*")) },
                        enabled = !isProcessing,
                        leadingIcon = Icons.Outlined.Restore,
                        variant = ShakifyButtonVariant.SECONDARY,
                        isCta = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    pendingRestoreUri?.let { chosenUri ->
        ShakifyDialog(
            title = "Timpa Data Saat Ini?",
            onDismiss = { pendingRestoreUri = null },
            actions = {
                ShakifyButton(
                    text = "Batal",
                    onClick = { pendingRestoreUri = null },
                    variant = ShakifyButtonVariant.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                ShakifyButton(
                    text = "Timpa & Pulihkan",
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
                    variant = ShakifyButtonVariant.DESTRUCTIVE,
                    modifier = Modifier.weight(1f)
                )
            }
        ) {
            Text(
                text = "Seluruh transaksi, kasbon, pelanggan, stok, dan riwayat timbang yang tersimpan sekarang akan diganti dengan data dari file backup yang dipilih.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(ShakifyDimensions.spaceXs))
            Text(
                text = "Aplikasi akan dimuat ulang otomatis setelah pemulihan selesai.",
                style = MaterialTheme.typography.bodyMedium,
                color = DebtForeground
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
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
