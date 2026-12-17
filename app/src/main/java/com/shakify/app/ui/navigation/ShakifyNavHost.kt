package com.shakify.app.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shakify.app.ui.MainViewModel
import com.shakify.app.ui.components.ShakifyBottomBar
import com.shakify.app.ui.components.ShakifyTab
import com.shakify.app.ui.screens.BelumBayarScreen
import com.shakify.app.ui.screens.HariIniScreen
import com.shakify.app.ui.screens.PelangganScreen
import com.shakify.app.ui.screens.RekapScreen
import com.shakify.app.ui.theme.ShakifyColors

@Composable
fun ShakifyRoot(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val unpaidCount by viewModel.unpaidCustomerCount.collectAsStateWithLifecycle()
    val servingQueueState by viewModel.servingQueueState.collectAsStateWithLifecycle()
    val unpaidState by viewModel.unpaidState.collectAsStateWithLifecycle()
    val customersState by viewModel.customersState.collectAsStateWithLifecycle()
    val rekapState by viewModel.rekapState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ShakifyColors.Background,
        bottomBar = {
            ShakifyBottomBar(
                currentRoute = currentRoute,
                unpaidCustomerCount = unpaidCount,
                onSelectTab = { tab ->
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ShakifyTab.HARI_INI.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ShakifyTab.HARI_INI.route) {
                HariIniScreen(
                    state = servingQueueState,
                    onRetry = viewModel::retry
                )
            }
            composable(ShakifyTab.BELUM_BAYAR.route) {
                BelumBayarScreen(
                    state = unpaidState,
                    onRetry = viewModel::retry
                )
            }
            composable(ShakifyTab.PELANGGAN.route) {
                PelangganScreen(
                    state = customersState,
                    onRetry = viewModel::retry
                )
            }
            composable(ShakifyTab.REKAP.route) {
                RekapScreen(
                    state = rekapState,
                    onRetry = viewModel::retry
                )
            }
        }
    }
}
