package com.shakify.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.theme.AppBackground
import com.shakify.app.ui.theme.LowStockBackground
import com.shakify.app.ui.theme.LowStockForeground
import com.shakify.app.ui.theme.PaidBackground
import com.shakify.app.ui.theme.PaidForeground
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceVariant
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers

@Composable
fun SettingsScreen(
    lowStockCount: Int,
    totalInventoryCount: Int,
    activeProductCount: Int,
    totalProductCount: Int,
    onBack: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(ShakifyDimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.listGap)
        ) {
            item(key = "topbar") {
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
                            contentDescription = "Kembali ke Beranda",
                            tint = TextCharcoal
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pengaturan",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextCharcoal
                        )
                        Text(
                            text = "Kelola stok kaleng, master menu, dan backup",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            item(key = "inventory") {
                val inventorySubtitle = when {
                    totalInventoryCount == 0 -> "Pantau dan kelola stok kaleng segel 1:1"
                    lowStockCount > 0 -> "$lowStockCount item stok menipis dari $totalInventoryCount kaleng"
                    else -> "$totalInventoryCount item kaleng segel terpantau 1:1"
                }
                SettingsMenuCard(
                    icon = Icons.Outlined.Inventory2,
                    title = "Manajemen Stok Kaleng",
                    subtitle = inventorySubtitle,
                    iconTint = LowStockForeground,
                    iconBackground = LowStockBackground,
                    onClick = onOpenInventory
                )
            }

            item(key = "catalog") {
                val catalogSubtitle = if (totalProductCount > 0) {
                    "$activeProductCount dari $totalProductCount varian aktif di kasir"
                } else {
                    "Ubah harga jual dan aktifkan menu di kasir"
                }
                SettingsMenuCard(
                    icon = Icons.Outlined.RestaurantMenu,
                    title = "Master Menu & Harga",
                    subtitle = catalogSubtitle,
                    iconTint = PrimaryGreen,
                    iconBackground = PrimaryContainer,
                    onClick = onOpenCatalog
                )
            }

            item(key = "backup") {
                SettingsMenuCard(
                    icon = Icons.Outlined.Backup,
                    title = "Backup & Restore",
                    subtitle = "Ekspor atau pulihkan database lokal (.db)",
                    iconTint = PaidForeground,
                    iconBackground = PaidBackground,
                    onClick = onOpenBackup
                )
            }

            item(key = "offline_info") {
                Spacer(modifier = Modifier.height(ShakifyDimensions.spaceSm))
                ShakifyCard(containerColor = SurfaceVariant) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(ShakifyDimensions.cardPadding),
                        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Mode Offline-First Aktif",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextCharcoal
                            )
                            Text(
                                text = "Seluruh transaksi, stok, dan data timbang tersimpan langsung di perangkat tanpa internet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    iconBackground: Color,
    onClick: () -> Unit
) {
    ShakifyCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShakifyDimensions.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(ShakifyDimensions.iconDefault)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextCharcoal
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun SettingsScreenPreview() {
    ShakifyTheme {
        SettingsScreen(
            lowStockCount = 2,
            totalInventoryCount = 15,
            activeProductCount = 30,
            totalProductCount = 34,
            onBack = {},
            onOpenInventory = {},
            onOpenCatalog = {},
            onOpenBackup = {}
        )
    }
}
