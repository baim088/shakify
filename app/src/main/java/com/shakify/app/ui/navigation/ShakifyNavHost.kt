package com.shakify.app.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shakify.app.ShakifyApp
import com.shakify.app.ui.MainViewModel
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.ShakifyBottomBar
import com.shakify.app.ui.components.ShakifyTab
import com.shakify.app.ui.screens.CustomerDetailScreen
import com.shakify.app.ui.screens.CustomerListScreen
import com.shakify.app.ui.screens.CustomerViewModel
import com.shakify.app.ui.screens.RekapScreen
import com.shakify.app.ui.screens.TodayScreen
import com.shakify.app.ui.screens.TodayViewModel
import com.shakify.app.ui.screens.UnpaidScreen
import com.shakify.app.ui.screens.UnpaidViewModel
import com.shakify.app.ui.theme.ShakifyColors

private const val CUSTOMER_DETAIL_ROUTE = "pelanggan/{customerId}"

@Composable
fun ShakifyRoot(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val appContainer = (LocalContext.current.applicationContext as ShakifyApp).container
    val todayViewModel: TodayViewModel = viewModel(
        factory = TodayViewModel.Factory(appContainer)
    )
    val unpaidViewModel: UnpaidViewModel = viewModel(
        factory = UnpaidViewModel.Factory(appContainer)
    )
    val customerViewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModel.Factory(appContainer)
    )

    val unpaidCount by viewModel.unpaidCustomerCount.collectAsStateWithLifecycle()
    val todayState by todayViewModel.uiState.collectAsStateWithLifecycle()
    val unpaidState by unpaidViewModel.uiState.collectAsStateWithLifecycle()
    val customerListState by customerViewModel.listState.collectAsStateWithLifecycle()
    val customerSearchQuery by customerViewModel.searchQuery.collectAsStateWithLifecycle()
    val rekapState by viewModel.rekapState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ShakifyColors.Background,
        bottomBar = {
            ShakifyBottomBar(
                currentRoute = currentRoute,
                unpaidCustomerCount = unpaidCount,
                onSelectTab = { tab ->
                    if (tab == ShakifyTab.PELANGGAN && currentRoute == CUSTOMER_DETAIL_ROUTE) {
                        navController.popBackStack(ShakifyTab.PELANGGAN.route, inclusive = false)
                    } else {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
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
                TodayScreen(
                    state = todayState,
                    onRetry = todayViewModel::retry,
                    onToggleStage = todayViewModel::toggleServingStage,
                    onMarkTakeAwayDone = todayViewModel::markTakeAwayDone,
                    onSettleTransaction = todayViewModel::settleTransactionToday,
                    onCreateQuickCustomer = todayViewModel::createQuickCustomer,
                    onUpdateProductDefaultPrice = todayViewModel::updateProductDefaultPrice,
                    onSubmitOrder = todayViewModel::submitNewOrder
                )
            }
            composable(ShakifyTab.BELUM_BAYAR.route) {
                UnpaidScreen(
                    state = unpaidState,
                    onRetry = unpaidViewModel::retry,
                    onRecordPayment = unpaidViewModel::recordPayment
                )
            }
            composable(ShakifyTab.PELANGGAN.route) {
                CustomerListScreen(
                    state = customerListState,
                    searchQuery = customerSearchQuery,
                    onSearchQueryChange = customerViewModel::updateSearchQuery,
                    onRetry = customerViewModel::retry,
                    onSelectCustomer = { customerId ->
                        navController.navigate("pelanggan/$customerId")
                    },
                    onSaveCustomer = customerViewModel::saveCustomer
                )
            }
            composable(
                route = CUSTOMER_DETAIL_ROUTE,
                arguments = listOf(navArgument("customerId") { type = NavType.LongType })
            ) { entry ->
                val customerId = entry.arguments?.getLong("customerId") ?: 0L
                val detailFlow = remember(customerId) {
                    customerViewModel.observeCustomerDetail(customerId)
                }
                val detailState by detailFlow.collectAsStateWithLifecycle(initialValue = UiState.Loading)

                CustomerDetailScreen(
                    state = detailState,
                    onBack = { navController.popBackStack() },
                    onRetry = customerViewModel::retry,
                    onUpdateCustomer = { id, name, phone, fav, heightCm, targetKg, onSuccess, onError ->
                        customerViewModel.saveCustomer(
                            id = id,
                            name = name,
                            phone = phone,
                            favoriteNote = fav,
                            heightCm = heightCm,
                            targetWeightKg = targetKg,
                            onSuccess = onSuccess,
                            onError = onError
                        )
                    },
                    onAddMeasurement = customerViewModel::addMeasurement,
                    onDeleteMeasurement = customerViewModel::deleteMeasurement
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
