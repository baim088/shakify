package com.shakify.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyTextStyles

enum class ShakifyTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HARI_INI(
        route = "hari_ini",
        label = "Hari Ini",
        selectedIcon = Icons.Rounded.LocalCafe,
        unselectedIcon = Icons.Outlined.LocalCafe
    ),
    BELUM_BAYAR(
        route = "belum_bayar",
        label = "Belum Bayar",
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    PELANGGAN(
        route = "pelanggan",
        label = "Pelanggan",
        selectedIcon = Icons.Rounded.Group,
        unselectedIcon = Icons.Outlined.Group
    ),
    REKAP(
        route = "rekap",
        label = "Rekap",
        selectedIcon = Icons.Rounded.Assessment,
        unselectedIcon = Icons.Outlined.Assessment
    )
}

@Composable
fun ShakifyBottomBar(
    currentRoute: String?,
    unpaidCustomerCount: Int,
    onSelectTab: (ShakifyTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        HorizontalDivider(thickness = 1.dp, color = ShakifyColors.Border)
        NavigationBar(
            containerColor = ShakifyColors.Surface,
            tonalElevation = 0.dp,
            modifier = Modifier.navigationBarsPadding()
        ) {
            ShakifyTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route ||
                    (tab == ShakifyTab.PELANGGAN && currentRoute?.startsWith("${tab.route}/") == true)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    alwaysShowLabel = true,
                    icon = {
                        val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
                        if (tab == ShakifyTab.BELUM_BAYAR && unpaidCustomerCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = ShakifyColors.Error,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = if (unpaidCustomerCount > 99) "99+" else unpaidCustomerCount.toString(),
                                            style = ShakifyTextStyles.navLabel.copy(fontFeatureSettings = "tnum")
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = null
                                )
                            }
                        } else {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = null
                            )
                        }
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = ShakifyTextStyles.navLabel,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ShakifyColors.PrimaryStrong,
                        selectedTextColor = ShakifyColors.PrimaryStrong,
                        indicatorColor = ShakifyColors.PrimarySoft,
                        unselectedIconColor = ShakifyColors.TextSecondary,
                        unselectedTextColor = ShakifyColors.TextSecondary
                    )
                )
            }
        }
    }
}
