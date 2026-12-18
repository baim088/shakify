package com.shakify.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DebtBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers

enum class ShakifyTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HARI_INI(
        route = "hari_ini",
        label = "Hari Ini",
        icon = Icons.AutoMirrored.Outlined.ReceiptLong
    ),
    BELUM_BAYAR(
        route = "belum_bayar",
        label = "Belum Bayar",
        icon = Icons.Outlined.AccountBalanceWallet
    ),
    PELANGGAN(
        route = "pelanggan",
        label = "Pelanggan",
        icon = Icons.Outlined.Group
    ),
    REKAP(
        route = "rekap",
        label = "Rekap",
        icon = Icons.Outlined.BarChart
    )
}

@Composable
fun ShakifyBottomBar(
    currentRoute: String?,
    unpaidCustomerCount: Int,
    onSelectTab: (ShakifyTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = ShakifyDimensions.spaceXs, vertical = ShakifyDimensions.spaceXs)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShakifyTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route ||
                        currentRoute?.startsWith("${tab.route}/") == true
                    val badgeCount = if (tab == ShakifyTab.BELUM_BAYAR) unpaidCustomerCount else 0
                    val tabDescription = if (badgeCount > 0) {
                        "${tab.label}, $badgeCount pelanggan belum bayar"
                    } else {
                        tab.label
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = ShakifyDimensions.touchMin)
                            .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                            .background(if (selected) PrimaryContainer else SurfaceWhite)
                            .selectable(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                role = Role.Tab
                            )
                            .semantics(mergeDescendants = true) {
                                contentDescription = tabDescription
                            }
                            .padding(
                                horizontal = ShakifyDimensions.spaceXs,
                                vertical = ShakifyDimensions.spaceSm
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (selected) PrimaryGreen else TextSecondary,
                                    modifier = Modifier
                                        .padding(horizontal = ShakifyDimensions.spaceSm)
                                        .size(ShakifyDimensions.iconDefault)
                                )
                                if (badgeCount > 0) {
                                    Text(
                                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers().copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = DebtForeground,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                                            .background(DebtBackground)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (selected) PrimaryGreen else TextSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun ShakifyBottomBarPreview() {
    ShakifyTheme {
        ShakifyBottomBar(
            currentRoute = ShakifyTab.HARI_INI.route,
            unpaidCustomerCount = 3,
            onSelectTab = {}
        )
    }
}
