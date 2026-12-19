package com.shakify.app.ui.navigation

import android.app.Activity
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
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
import com.shakify.app.ui.components.ShakifyBackground
import com.shakify.app.ui.components.ShakifyBottomBar
import com.shakify.app.ui.components.ShakifyTab
import com.shakify.app.ui.screens.BackupScreen
import com.shakify.app.ui.screens.BackupViewModel
import com.shakify.app.ui.screens.CustomerDetailScreen
import com.shakify.app.ui.screens.CustomerListScreen
import com.shakify.app.ui.screens.CustomerViewModel
import com.shakify.app.ui.screens.InventoryScreen
import com.shakify.app.ui.screens.InventoryViewModel
import com.shakify.app.ui.screens.NewOrderScreen
import com.shakify.app.ui.screens.ProductCatalogScreen
import com.shakify.app.ui.screens.ProductCatalogViewModel
import com.shakify.app.ui.screens.RecapScreen
import com.shakify.app.ui.screens.RecapViewModel
import com.shakify.app.ui.screens.SettingsScreen
import com.shakify.app.ui.screens.SplashScreen
import com.shakify.app.ui.screens.TodayScreen
import com.shakify.app.ui.screens.TodayViewModel
import com.shakify.app.ui.screens.UnpaidScreen
import com.shakify.app.ui.screens.UnpaidViewModel
import kotlinx.coroutines.delay

private const val NEW_ORDER_ROUTE = "beranda/order_baru"
private const val CUSTOMER_DETAIL_ROUTE = "pelanggan/{customerId}"
private const val SETTINGS_ROUTE = "pengaturan"
private const val SETTINGS_INVENTORY_ROUTE = "pengaturan/stok"
private const val SETTINGS_CATALOG_ROUTE = "pengaturan/katalog"
private const val SETTINGS_BACKUP_ROUTE = "pengaturan/backup"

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
    val recapViewModel: RecapViewModel = viewModel(
        factory = RecapViewModel.Factory(appContainer)
    )
    val inventoryViewModel: InventoryViewModel = viewModel(
        factory = InventoryViewModel.Factory(appContainer)
    )
    val catalogViewModel: ProductCatalogViewModel = viewModel(
        factory = ProductCatalogViewModel.Factory(appContainer)
    )
    val backupViewModel: BackupViewModel = viewModel(
        factory = BackupViewModel.Factory(appContainer)
    )

    val unpaidCount by viewModel.unpaidCustomerCount.collectAsStateWithLifecycle()
    val todayState by todayViewModel.uiState.collectAsStateWithLifecycle()
    val unpaidState by unpaidViewModel.uiState.collectAsStateWithLifecycle()
    val customerListState by customerViewModel.listState.collectAsStateWithLifecycle()
    val customerSearchQuery by customerViewModel.searchQuery.collectAsStateWithLifecycle()
    val recapState by recapViewModel.uiState.collectAsStateWithLifecycle()
    val recapPeriod by recapViewModel.selectedPeriod.collectAsStateWithLifecycle()
    val inventoryState by inventoryViewModel.uiState.collectAsStateWithLifecycle()
    val inventorySearchQuery by inventoryViewModel.searchQuery.collectAsStateWithLifecycle()
    val catalogState by catalogViewModel.uiState.collectAsStateWithLifecycle()
    val catalogSearchQuery by catalogViewModel.searchQuery.collectAsStateWithLifecycle()
    val catalogFilter by catalogViewModel.selectedFilter.collectAsStateWithLifecycle()
    val backupState by backupViewModel.operationState.collectAsStateWithLifecycle()

    fun navigateToTab(tab: ShakifyTab) {
        if (currentRoute?.startsWith("${tab.route}/") == true) {
            navController.popBackStack(tab.route, inclusive = false)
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

    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(showSplash) {
        if (showSplash) {
            delay(900L)
            showSplash = false
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = showSplash
            insetsController.isAppearanceLightNavigationBars = true
        }
    }

    val hideBottomBar = currentRoute == NEW_ORDER_ROUTE ||
        currentRoute == SETTINGS_ROUTE ||
        currentRoute?.startsWith("$SETTINGS_ROUTE/") == true

    Box(modifier = modifier.fillMaxSize()) {
        ShakifyBackground {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!hideBottomBar) {
                        ShakifyBottomBar(
                            currentRoute = currentRoute,
                            unpaidCustomerCount = unpaidCount,
                            onSelectTab = ::navigateToTab
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = ShakifyTab.BERANDA.route,
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { ExitTransition.None },
                    modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
                composable(ShakifyTab.BERANDA.route) {
                    TodayScreen(
                        state = todayState,
                        onRetry = todayViewModel::retry,
                        onOpenNewOrder = { navController.navigate(NEW_ORDER_ROUTE) },
                        onOpenSettings = { navController.navigate(SETTINGS_ROUTE) },
                        onOpenUnpaid = { navigateToTab(ShakifyTab.BELUM_BAYAR) },
                        onOpenInventory = { navController.navigate(SETTINGS_INVENTORY_ROUTE) },
                        onMarkOrderDone = todayViewModel::markTakeAwayDone,
                        onReopenOrder = todayViewModel::reopenOrderServing,
                        onSettleTransaction = todayViewModel::settleTransactionToday
                    )
                }
                composable(NEW_ORDER_ROUTE) {
                    NewOrderScreen(
                        state = todayState,
                        onBack = { navController.popBackStack() },
                        onRetry = todayViewModel::retry,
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
                        onSaveCustomer = customerViewModel::saveCustomer,
                        onImportCustomers = customerViewModel::importCustomers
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
                    RecapScreen(
                        state = recapState,
                        selectedPeriod = recapPeriod,
                        onSelectPeriod = recapViewModel::selectPeriod,
                        onSelectCustomDateRange = recapViewModel::selectCustomDateRange,
                        onRetry = recapViewModel::retry,
                        onOpenInventory = { navController.navigate(SETTINGS_INVENTORY_ROUTE) }
                    )
                }
                composable(SETTINGS_ROUTE) {
                    val recapContent = (recapState as? UiState.Success)?.data
                    SettingsScreen(
                        lowStockCount = recapContent?.lowStockItems?.size ?: 0,
                        totalInventoryCount = recapContent?.totalInventoryCount ?: 0,
                        activeProductCount = recapContent?.activeProductCount ?: 0,
                        totalProductCount = recapContent?.totalProductCount ?: 0,
                        onBack = { navController.popBackStack() },
                        onOpenInventory = { navController.navigate(SETTINGS_INVENTORY_ROUTE) },
                        onOpenCatalog = { navController.navigate(SETTINGS_CATALOG_ROUTE) },
                        onOpenBackup = {
                            backupViewModel.clearMessage()
                            navController.navigate(SETTINGS_BACKUP_ROUTE)
                        }
                    )
                }
                composable(SETTINGS_INVENTORY_ROUTE) {
                    InventoryScreen(
                        state = inventoryState,
                        searchQuery = inventorySearchQuery,
                        onSearchQueryChange = inventoryViewModel::updateSearchQuery,
                        onBack = { navController.popBackStack() },
                        onRetry = inventoryViewModel::retry,
                        onOpenCan = inventoryViewModel::openCanForServing,
                        onAddStock = inventoryViewModel::addStock,
                        onReduceStock = inventoryViewModel::reduceStockManual
                    )
                }
                composable(SETTINGS_CATALOG_ROUTE) {
                    ProductCatalogScreen(
                        state = catalogState,
                        searchQuery = catalogSearchQuery,
                        selectedFilter = catalogFilter,
                        onSearchQueryChange = catalogViewModel::updateSearchQuery,
                        onSelectFilter = catalogViewModel::selectFilter,
                        onBack = { navController.popBackStack() },
                        onRetry = catalogViewModel::retry,
                        onUpdatePrice = catalogViewModel::updatePrice,
                        onToggleActive = catalogViewModel::toggleActive
                    )
                }
                composable(SETTINGS_BACKUP_ROUTE) {
                    BackupScreen(
                        operationState = backupState,
                        onExportBackup = backupViewModel::exportBackup,
                        onRestoreBackup = backupViewModel::restoreBackup,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
        }

        if (showSplash) {
            SplashScreen()
        }
    }
}
