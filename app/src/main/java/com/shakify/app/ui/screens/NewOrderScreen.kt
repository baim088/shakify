package com.shakify.app.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiFoodBeverage
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.OrderType
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.repository.OrderDraftLine
import com.shakify.app.data.repository.OrderPaymentOption
import com.shakify.app.ui.UiState
import com.shakify.app.ui.components.AddonQuantityChip
import com.shakify.app.ui.components.ErrorStateView
import com.shakify.app.ui.components.FlavorChip
import com.shakify.app.ui.components.LoadingStateView
import com.shakify.app.ui.components.ProductThumbnail
import com.shakify.app.ui.components.QuantityStepper
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.ShakifyCard
import com.shakify.app.ui.components.ShakifyDialog
import com.shakify.app.ui.components.ShakifyIcons
import com.shakify.app.ui.components.ShakifyTabItem
import com.shakify.app.ui.components.ShakifyTabLayout
import com.shakify.app.ui.components.ShakifyTextField
import com.shakify.app.ui.components.ShakifyTopAppBar
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.components.formatRupiah
import com.shakify.app.ui.components.formatStockCount
import com.shakify.app.util.PhoneContactLoader
import com.shakify.app.ui.theme.BorderControl
import com.shakify.app.ui.theme.BorderSubtle
import com.shakify.app.ui.theme.DebtBackground
import com.shakify.app.ui.theme.DebtForeground
import com.shakify.app.ui.theme.ErrorBackground
import com.shakify.app.ui.theme.ErrorForeground
import com.shakify.app.ui.theme.OnPrimaryContainer
import com.shakify.app.ui.theme.PaidBackground
import com.shakify.app.ui.theme.PaidForeground
import com.shakify.app.ui.theme.PrimaryContainer
import com.shakify.app.ui.theme.PrimaryGreen
import com.shakify.app.ui.theme.SecondaryContainer
import com.shakify.app.ui.theme.ShakifyDimensions
import com.shakify.app.ui.theme.ShakifyTheme
import com.shakify.app.ui.theme.SurfaceWhite
import com.shakify.app.ui.theme.TextCharcoal
import com.shakify.app.ui.theme.TextSecondary
import com.shakify.app.ui.theme.tabularNumbers

private enum class CatalogTab {
    DRINK,
    RETAIL
}

private enum class ShakeIceOption(val label: String, val noteValue: String) {
    WITH_ICE("Pakai Es", "Pakai Es Batu"),
    NO_ICE("Tanpa Es", "Tanpa Es Batu")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewOrderScreen(
    state: UiState<TodayUiContent>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onCreateQuickCustomer: (
        name: String,
        phone: String,
        favoriteNote: String,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onUpdateProductDefaultPrice: (productId: Long, newPrice: Long) -> Unit,
    onSubmitOrder: (
        customerId: Long,
        orderType: OrderType,
        lines: List<OrderDraftLine>,
        paymentOption: OrderPaymentOption,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        is UiState.Loading -> {
            Scaffold(
                modifier = modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    ShakifyTopAppBar(
                        title = "Order Baru",
                        onBack = onBack,
                        backContentDescription = "Kembali ke Beranda"
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    LoadingStateView(message = "Memuat katalog menu...")
                }
            }
        }

        is UiState.Error -> {
            Scaffold(
                modifier = modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    ShakifyTopAppBar(
                        title = "Order Baru",
                        onBack = onBack,
                        backContentDescription = "Kembali ke Beranda"
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(ShakifyDimensions.screenPadding)
                ) {
                    ErrorStateView(message = state.message, onRetry = onRetry)
                }
            }
        }

        is UiState.Success -> {
            NewOrderFormContent(
                content = state.data,
                onBack = onBack,
                onCreateQuickCustomer = onCreateQuickCustomer,
                onUpdateProductDefaultPrice = onUpdateProductDefaultPrice,
                onSubmitOrder = onSubmitOrder,
                modifier = modifier
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewOrderFormContent(
    content: TodayUiContent,
    onBack: () -> Unit,
    onCreateQuickCustomer: (String, String, String, (Long) -> Unit, (String) -> Unit) -> Unit,
    onUpdateProductDefaultPrice: (Long, Long) -> Unit,
    onSubmitOrder: (Long, OrderType, List<OrderDraftLine>, OrderPaymentOption, () -> Unit, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val customers = content.customers
    val activeProducts = content.activeProducts
    val inventoryById = content.inventoryById

    val baseMenus = remember(activeProducts) {
        activeProducts.filter {
            it.category == ProductCategory.SERVING_MAIN &&
                (it.subGroup == "BASE_PACKAGE" || it.subGroup == "BASE_SINGLE")
        }
    }
    val paketLengkapProduct = remember(baseMenus) {
        baseMenus.firstOrNull { "lengkap" in it.name.lowercase() || "harian" in it.name.lowercase() }
    }
    val paketAntarProduct = remember(baseMenus) {
        baseMenus.firstOrNull { "antar" in it.name.lowercase() }
    }
    val shakeSatuanProduct = remember(baseMenus) {
        baseMenus.firstOrNull { "shake" in it.name.lowercase() }
    }
    val shakeFlavors = remember(activeProducts) {
        activeProducts.filter { it.category == ProductCategory.SERVING_MAIN && it.subGroup == "SHAKE_FLAVOR" }
    }
    val aloeFlavors = remember(activeProducts) {
        activeProducts.filter { it.category == ProductCategory.SERVING_MAIN && it.subGroup == "ALOE_FLAVOR" }
    }
    val teaFlavors = remember(activeProducts) {
        activeProducts.filter { it.category == ProductCategory.SERVING_MAIN && it.subGroup == "TEA_FLAVOR" }
    }
    val addonProducts = remember(activeProducts) {
        activeProducts.filter {
            it.category == ProductCategory.SERVING_ADDON && it.subGroup != "DELIVERY_FEE"
        }
    }
    val deliveryFeeProduct = remember(activeProducts) {
        activeProducts.firstOrNull {
            it.category == ProductCategory.SERVING_ADDON && it.subGroup == "DELIVERY_FEE"
        }
    }
    val retailProducts = remember(activeProducts) {
        activeProducts.filter { it.category == ProductCategory.RETAIL_UNIT }
    }

    var selectedCustomerId by remember { mutableStateOf<Long?>(null) }
    var showCustomerPickerDialog by remember { mutableStateOf(false) }
    var openAddCustomerInDialog by remember { mutableStateOf(false) }

    var activeTab by remember { mutableStateOf(CatalogTab.DRINK) }
    var drinkOrderType by remember { mutableStateOf(OrderType.DINE_IN) }
    var includeDeliveryFee by remember { mutableStateOf(false) }
    var selectedBaseProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var autoPromotedToPaket by remember { mutableStateOf(false) }
    var selectedShakeIce by remember { mutableStateOf(ShakeIceOption.WITH_ICE) }
    var selectedAloeFlavor by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedTeaFlavor by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedShakeFlavor by remember { mutableStateOf<ProductEntity?>(null) }
    var expandAloeTeaCustomizer by remember { mutableStateOf(false) }

    val addonQuantities = remember { mutableStateMapOf<Long, Int>() }
    val retailQuantities = remember { mutableStateMapOf<Long, Int>() }
    val customPrices = remember { mutableStateMapOf<Long, Long>() }

    var paymentOption by remember { mutableStateOf(OrderPaymentOption.CASH) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    var priceEditTarget by remember { mutableStateOf<ProductEntity?>(null) }
    var lowStockWarnings by remember { mutableStateOf<List<Pair<ProductEntity, Int>>>(emptyList()) }

    val selectedCustomer = remember(customers, selectedCustomerId) {
        customers.firstOrNull { it.id == selectedCustomerId }
    }

    // Smart defaults for Aloe & Tea when Paket Harian Lengkap is chosen so Coach skips extra taps.
    LaunchedEffect(selectedBaseProduct?.id, aloeFlavors, teaFlavors) {
        val base = selectedBaseProduct
        if (base != null && "paket" in base.name.lowercase()) {
            if (selectedAloeFlavor == null && aloeFlavors.isNotEmpty()) {
                selectedAloeFlavor = aloeFlavors.first()
            }
            if (selectedTeaFlavor == null && teaFlavors.isNotEmpty()) {
                selectedTeaFlavor = teaFlavors.first()
            }
        }
    }

    fun effectivePrice(product: ProductEntity): Long =
        customPrices[product.id] ?: product.defaultPrice

    fun syncShakeWithAllAddonsRule() {
        val allAddonsSelected = addonProducts.isNotEmpty() &&
            addonProducts.all { (addonQuantities[it.id] ?: 0) > 0 }
        if (allAddonsSelected &&
            selectedBaseProduct?.id == shakeSatuanProduct?.id &&
            paketLengkapProduct != null
        ) {
            selectedBaseProduct = paketLengkapProduct
            autoPromotedToPaket = true
        } else if (!allAddonsSelected && autoPromotedToPaket && shakeSatuanProduct != null) {
            selectedBaseProduct = shakeSatuanProduct
            autoPromotedToPaket = false
        }
    }

    val draftLines = remember(
        selectedBaseProduct,
        autoPromotedToPaket,
        selectedAloeFlavor,
        selectedTeaFlavor,
        selectedShakeFlavor,
        selectedShakeIce,
        drinkOrderType,
        includeDeliveryFee,
        addonQuantities.toMap(),
        retailQuantities.toMap(),
        customPrices.toMap(),
        activeProducts
    ) {
        buildList {
            selectedBaseProduct?.let { base ->
                val baseNameLower = base.name.lowercase()
                val hasShake = "paket" in baseNameLower || "shake" in baseNameLower
                val noteParts = buildList {
                    if (hasShake) {
                        add("Shake: ${selectedShakeIce.noteValue}")
                    }
                    selectedAloeFlavor?.let { add("Varian Aloe: ${formatFlavorDisplayName(it)}") }
                    selectedTeaFlavor?.let { add("Varian Teh: ${formatFlavorDisplayName(it)}") }
                    selectedShakeFlavor?.let { add("Rasa: ${it.name}") }
                    if (autoPromotedToPaket) {
                        add("Termasuk semua add-on: ${addonProducts.joinToString(", ") { it.name }}")
                    }
                }
                add(
                    OrderDraftLine(
                        product = base,
                        qty = 1,
                        unitPrice = effectivePrice(base),
                        variantNote = noteParts.joinToString(", ")
                    )
                )
            }
            addonProducts.forEach { addon ->
                val qty = addonQuantities[addon.id] ?: 0
                val billableQty = if (autoPromotedToPaket) (qty - 1).coerceAtLeast(0) else qty
                if (billableQty > 0) {
                    add(
                        OrderDraftLine(
                            product = addon,
                            qty = billableQty,
                            unitPrice = effectivePrice(addon),
                            variantNote = if (autoPromotedToPaket) "Ekstra di luar paket" else ""
                        )
                    )
                }
            }
            val hasBaseOrAddon = selectedBaseProduct != null || addonQuantities.values.any { it > 0 }
            if (hasBaseOrAddon &&
                drinkOrderType == OrderType.TAKE_AWAY &&
                includeDeliveryFee &&
                deliveryFeeProduct != null
            ) {
                add(
                    OrderDraftLine(
                        product = deliveryFeeProduct,
                        qty = 1,
                        unitPrice = effectivePrice(deliveryFeeProduct),
                        variantNote = "Ongkos kirim"
                    )
                )
            }
            retailProducts.forEach { retail ->
                val qty = retailQuantities[retail.id] ?: 0
                if (qty > 0) {
                    add(
                        OrderDraftLine(
                            product = retail,
                            qty = qty,
                            unitPrice = effectivePrice(retail)
                        )
                    )
                }
            }
        }
    }

    val hasDrinks = selectedBaseProduct != null || addonQuantities.values.any { it > 0 }
    val resolvedOrderType = if (hasDrinks) drinkOrderType else OrderType.RETAIL_ONLY
    val totalAmount = draftLines.sumOf { it.unitPrice * it.qty }
    val retailSelectedCount = retailQuantities.values.sum()

    fun executeSubmit() {
        val custId = selectedCustomerId ?: return
        isSaving = true
        errorMessage = null
        onSubmitOrder(
            custId,
            resolvedOrderType,
            draftLines,
            paymentOption,
            {
                isSaving = false
                onBack()
            },
            { msg ->
                isSaving = false
                errorMessage = msg
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShakifyTopAppBar(
                title = "Order Baru",
                onBack = onBack,
                backContentDescription = "Kembali ke Beranda"
            )
        },
        bottomBar = {
            NewOrderStickyFooter(
                totalAmount = totalAmount,
                paymentOption = paymentOption,
                isSaving = isSaving,
                onSelectPayment = { paymentOption = it },
                onSubmit = {
                    when {
                        selectedCustomerId == null -> {
                            errorMessage = "Pilih atau tambah pelanggan terlebih dahulu."
                        }
                        draftLines.isEmpty() -> {
                            errorMessage = "Pilih minimal 1 menu minuman atau produk utuh."
                        }
                        else -> {
                            val shortages = draftLines
                                .filter { it.product.category == ProductCategory.RETAIL_UNIT }
                                .mapNotNull { line ->
                                    val stock = line.product.inventoryItemId?.let { inventoryById[it]?.sealedQty } ?: 0
                                    if (stock < line.qty) line.product to stock else null
                                }
                            if (shortages.isNotEmpty()) {
                                lowStockWarnings = shortages
                            } else {
                                executeSubmit()
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ShakifyDimensions.screenPadding, vertical = ShakifyDimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceLg)
        ) {
            // 1. Compact customer strip
            Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pelanggan",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextCharcoal
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
                        ShakifyButton(
                            text = "Cari",
                            onClick = {
                                openAddCustomerInDialog = false
                                showCustomerPickerDialog = true
                            },
                            leadingIcon = ShakifyIcons.Search,
                            variant = ShakifyButtonVariant.SECONDARY
                        )
                        ShakifyButton(
                            text = "Baru",
                            onClick = {
                                openAddCustomerInDialog = true
                                showCustomerPickerDialog = true
                            },
                            leadingIcon = ShakifyIcons.UserPlus,
                            variant = ShakifyButtonVariant.SECONDARY
                        )
                    }
                }

                if (customers.isEmpty()) {
                    ShakifyCard(
                        onClick = {
                            openAddCustomerInDialog = true
                            showCustomerPickerDialog = true
                        }
                    ) {
                        Text(
                            text = "Belum ada pelanggan. Ketuk di sini untuk menambahkan.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            modifier = Modifier.padding(ShakifyDimensions.cardPadding)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                    ) {
                        val ordered = if (selectedCustomer != null) {
                            listOf(selectedCustomer) + customers.filter { it.id != selectedCustomer.id }.take(7)
                        } else {
                            customers.take(8)
                        }
                        items(ordered, key = { it.id }) { cust ->
                            val selected = cust.id == selectedCustomerId
                            OrderOptionChip(
                                label = cust.name,
                                selected = selected,
                                onClick = {
                                    selectedCustomerId = cust.id
                                    errorMessage = null
                                }
                            )
                        }
                    }
                }

                if (selectedCustomer != null && selectedCustomer.favoriteNote.isNotBlank()) {
                    Text(
                        text = "Favorit ${selectedCustomer.name}: ${selectedCustomer.favoriteNote}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnPrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                            .background(PrimaryContainer)
                            .padding(ShakifyDimensions.spaceMd)
                    )
                }
            }

            // 2. Drink vs Retail tab switch
            Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)) {
                ShakifyTabLayout(
                    items = listOf(
                        ShakifyTabItem(CatalogTab.DRINK, "Minuman"),
                        ShakifyTabItem(
                            CatalogTab.RETAIL,
                            if (retailSelectedCount > 0) "Produk Utuh ($retailSelectedCount)" else "Produk Utuh"
                        )
                    ),
                    selectedValue = activeTab,
                    onSelect = { activeTab = it }
                )

                if (activeTab == CatalogTab.DRINK) {
                    // Dine-in vs Take Away
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                    ) {
                        OrderOptionChip(
                            label = "Di Tempat",
                            selected = drinkOrderType == OrderType.DINE_IN,
                            onClick = {
                                drinkOrderType = OrderType.DINE_IN
                                includeDeliveryFee = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OrderOptionChip(
                            label = "Bungkus",
                            selected = drinkOrderType == OrderType.TAKE_AWAY,
                            onClick = { drinkOrderType = OrderType.TAKE_AWAY },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (drinkOrderType == OrderType.TAKE_AWAY && deliveryFeeProduct != null) {
                        DeliveryFeeToggleCard(
                            product = deliveryFeeProduct,
                            price = effectivePrice(deliveryFeeProduct),
                            selected = includeDeliveryFee,
                            onToggle = { includeDeliveryFee = it },
                            onEditPrice = { priceEditTarget = deliveryFeeProduct }
                        )
                    }

                    // 2x2 Visual Menu Grid (collapses to 1 column at large fontScale or narrow screens)
                    Text(
                        text = "Menu Seduhan",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextCharcoal
                    )
                    BaseMenuVisualGrid(
                        baseMenus = baseMenus,
                        selectedId = selectedBaseProduct?.id,
                        effectivePrice = ::effectivePrice,
                        onSelectBase = { base ->
                            if (selectedBaseProduct?.id == base.id) {
                                selectedBaseProduct = null
                                autoPromotedToPaket = false
                                selectedAloeFlavor = null
                                selectedTeaFlavor = null
                                selectedShakeFlavor = null
                                includeDeliveryFee = false
                            } else {
                                val allAddonsSelected = addonProducts.isNotEmpty() &&
                                    addonProducts.all { (addonQuantities[it.id] ?: 0) > 0 }
                                if (base.id == shakeSatuanProduct?.id &&
                                    allAddonsSelected &&
                                    paketLengkapProduct != null
                                ) {
                                    selectedBaseProduct = paketLengkapProduct
                                    autoPromotedToPaket = true
                                } else {
                                    selectedBaseProduct = base
                                    autoPromotedToPaket = false
                                }
                                if (base.id == paketAntarProduct?.id) {
                                    drinkOrderType = OrderType.TAKE_AWAY
                                    includeDeliveryFee = deliveryFeeProduct != null
                                } else if (selectedBaseProduct?.id != paketAntarProduct?.id) {
                                    includeDeliveryFee = false
                                }
                                errorMessage = null
                            }
                        }
                    )

                    if (autoPromotedToPaket) {
                        Text(
                            text = "Shake dengan semua add-on otomatis menjadi Paket Harian Lengkap.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PaidForeground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                                .background(PaidBackground)
                                .padding(ShakifyDimensions.spaceMd)
                        )
                    }

                    selectedBaseProduct?.let { base ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${base.name}: ${formatRupiah(effectivePrice(base))}",
                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                color = TextCharcoal,
                                modifier = Modifier.weight(1f)
                            )
                            ShakifyButton(
                                text = "Ubah Harga",
                                onClick = { priceEditTarget = base },
                                leadingIcon = ShakifyIcons.Pencil,
                                variant = ShakifyButtonVariant.SECONDARY
                            )
                        }

                        val baseNameLower = base.name.lowercase()
                        val isPaket = "paket" in baseNameLower
                        val showAloe = isPaket || "aloe" in baseNameLower
                        val showTea = isPaket || "teh" in baseNameLower
                        val showShake = isPaket || "shake" in baseNameLower

                        if (showShake && shakeFlavors.isNotEmpty()) {
                            FlavorSwatchGrid(
                                title = "Pilih Rasa Shake",
                                flavors = shakeFlavors,
                                selectedFlavor = selectedShakeFlavor,
                                inventoryById = inventoryById,
                                onSelect = { selectedShakeFlavor = if (selectedShakeFlavor?.id == it.id) null else it }
                            )
                            Text(
                                text = "Penyajian Shake",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextCharcoal
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                            ) {
                                ShakeIceOption.entries.forEach { iceOption ->
                                    OrderOptionChip(
                                        label = iceOption.label,
                                        selected = selectedShakeIce == iceOption,
                                        onClick = { selectedShakeIce = iceOption },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (isPaket) {
                            // Compact smart-default Aloe & Tea strip
                            ShakifyCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(ShakifyDimensions.cardPadding),
                                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = ShakifyDimensions.spaceSm)
                                        ) {
                                            Text(
                                                text = "Aloe & Teh Paket",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextCharcoal
                                            )
                                            val aloeName = selectedAloeFlavor?.let(::formatFlavorDisplayName) ?: "Default"
                                            val teaName = selectedTeaFlavor?.let(::formatFlavorDisplayName) ?: "Default"
                                            Text(
                                                text = "Aloe: $aloeName | Teh: $teaName",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary
                                            )
                                        }
                                        ShakifyButton(
                                            text = if (expandAloeTeaCustomizer) "Ringkas" else "Ubah",
                                            onClick = { expandAloeTeaCustomizer = !expandAloeTeaCustomizer },
                                            variant = ShakifyButtonVariant.SECONDARY
                                        )
                                    }

                                    if (expandAloeTeaCustomizer) {
                                        HorizontalDivider(color = BorderSubtle)
                                        if (aloeFlavors.isNotEmpty()) {
                                            FlavorSwatchGrid(
                                                title = "Varian Aloe",
                                                flavors = aloeFlavors,
                                                selectedFlavor = selectedAloeFlavor,
                                                inventoryById = inventoryById,
                                                labelFormatter = ::formatFlavorDisplayName,
                                                onSelect = { selectedAloeFlavor = it }
                                            )
                                        }
                                        if (teaFlavors.isNotEmpty()) {
                                            FlavorSwatchGrid(
                                                title = "Varian Teh",
                                                flavors = teaFlavors,
                                                selectedFlavor = selectedTeaFlavor,
                                                inventoryById = inventoryById,
                                                labelFormatter = ::formatFlavorDisplayName,
                                                onSelect = { selectedTeaFlavor = it }
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (showAloe || showTea) {
                            if (showAloe && aloeFlavors.isNotEmpty()) {
                                FlavorSwatchGrid(
                                    title = "Varian Aloe",
                                    flavors = aloeFlavors,
                                    selectedFlavor = selectedAloeFlavor,
                                    inventoryById = inventoryById,
                                    labelFormatter = ::formatFlavorDisplayName,
                                    onSelect = { selectedAloeFlavor = if (selectedAloeFlavor?.id == it.id) null else it }
                                )
                            }
                            if (showTea && teaFlavors.isNotEmpty()) {
                                FlavorSwatchGrid(
                                    title = "Varian Teh",
                                    flavors = teaFlavors,
                                    selectedFlavor = selectedTeaFlavor,
                                    inventoryById = inventoryById,
                                    labelFormatter = ::formatFlavorDisplayName,
                                    onSelect = { selectedTeaFlavor = if (selectedTeaFlavor?.id == it.id) null else it }
                                )
                            }
                        }
                    }

                    if (addonProducts.isNotEmpty()) {
                        Text(
                            text = "Tambahan / Booster",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextCharcoal
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
                            addonProducts.forEach { addon ->
                                val qty = addonQuantities[addon.id] ?: 0
                                val price = effectivePrice(addon)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                                ) {
                                    AddonQuantityChip(
                                        label = addon.name,
                                        colorHex = addon.colorHex,
                                        qty = qty,
                                        unitPrice = if (autoPromotedToPaket && qty == 1) 0L else price,
                                        priceNote = if (autoPromotedToPaket && qty >= 1) "Termasuk paket" else null,
                                        onIncrement = {
                                            addonQuantities[addon.id] = qty + 1
                                            syncShakeWithAllAddonsRule()
                                        },
                                        onDecrement = {
                                            if (qty <= 1) addonQuantities.remove(addon.id)
                                            else addonQuantities[addon.id] = qty - 1
                                            syncShakeWithAllAddonsRule()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (qty > 0 && price == 0L && !autoPromotedToPaket) {
                                        IconButton(
                                            onClick = { priceEditTarget = addon },
                                            modifier = Modifier.size(ShakifyDimensions.touchMin)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "Ubah harga ${addon.name}",
                                                tint = PrimaryGreen
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
                        retailProducts.forEach { retail ->
                            val qty = retailQuantities[retail.id] ?: 0
                            val sealedQty = retail.inventoryItemId?.let { inventoryById[it]?.sealedQty }
                            RetailOrderRow(
                                product = retail,
                                qty = qty,
                                unitPrice = effectivePrice(retail),
                                sealedQty = sealedQty,
                                onEditPrice = { priceEditTarget = retail },
                                onIncrement = { retailQuantities[retail.id] = qty + 1 },
                                onDecrement = {
                                    if (qty <= 1) retailQuantities.remove(retail.id)
                                    else retailQuantities[retail.id] = qty - 1
                                }
                            )
                        }
                    }
                }
            }

            errorMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ErrorForeground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                        .background(ErrorBackground)
                        .padding(ShakifyDimensions.spaceMd)
                )
            }
        }
    }

    if (showCustomerPickerDialog) {
        CustomerPickerOrAddDialog(
            customers = customers,
            initialAddMode = openAddCustomerInDialog,
            onDismiss = { showCustomerPickerDialog = false },
            onSelectCustomer = { id ->
                selectedCustomerId = id
                errorMessage = null
                showCustomerPickerDialog = false
            },
            onCreateQuickCustomer = { name, phone, fav, onCreated, onErr ->
                onCreateQuickCustomer(
                    name,
                    phone,
                    fav,
                    { newId ->
                        selectedCustomerId = newId
                        errorMessage = null
                        showCustomerPickerDialog = false
                        onCreated(newId)
                    },
                    onErr
                )
            }
        )
    }

    priceEditTarget?.let { target ->
        EditPriceDialog(
            product = target,
            initialPrice = effectivePrice(target),
            onDismiss = { priceEditTarget = null },
            onConfirm = { newPrice, saveAsDefault ->
                customPrices[target.id] = newPrice
                if (saveAsDefault) {
                    onUpdateProductDefaultPrice(target.id, newPrice)
                }
                priceEditTarget = null
            }
        )
    }

    if (lowStockWarnings.isNotEmpty()) {
        val firstWarning = lowStockWarnings.first()
        ShakifyDialog(
            title = "Stok tercatat ${firstWarning.second}, tetap lanjutkan?",
            onDismiss = { lowStockWarnings = emptyList() },
            actions = {
                ShakifyButton(
                    text = "Batal",
                    onClick = { lowStockWarnings = emptyList() },
                    variant = ShakifyButtonVariant.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                ShakifyButton(
                    text = "Lanjutkan",
                    onClick = {
                        lowStockWarnings = emptyList()
                        executeSubmit()
                    },
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
            }
        ) {
            Text(
                text = "Stok kaleng segel untuk ${firstWarning.first.name} tercatat ${firstWarning.second}. Transaksi tetap dapat dilanjutkan.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun BaseMenuVisualGrid(
    baseMenus: List<ProductEntity>,
    selectedId: Long?,
    effectivePrice: (ProductEntity) -> Long,
    onSelectBase: (ProductEntity) -> Unit
) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth < 320.dp || fontScale >= 1.25f) 1 else 2
        val rows = baseMenus.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                ) {
                    rowItems.forEach { base ->
                        val selected = base.id == selectedId
                        BaseMenuCard(
                            product = base,
                            price = effectivePrice(base),
                            selected = selected,
                            onClick = { onSelectBase(base) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    if (columns == 2 && rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun BaseMenuCard(
    product: ProductEntity,
    price: Long,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nameLower = product.name.lowercase()
    val icon: ImageVector = when {
        "antar" in nameLower -> Icons.Outlined.LocalShipping
        "paket" in nameLower -> Icons.Outlined.LocalCafe
        "shake" in nameLower -> Icons.Outlined.LocalDrink
        "aloe" in nameLower -> Icons.Outlined.Spa
        else -> Icons.Outlined.EmojiFoodBeverage
    }
    val shape = RoundedCornerShape(ShakifyDimensions.radiusCard)
    val bgColor = if (selected) PrimaryContainer else SurfaceWhite
    val borderColor = if (selected) PrimaryGreen else BorderControl
    val borderWidth = if (selected) ShakifyDimensions.focusBorderWidth else ShakifyDimensions.borderWidth

    Surface(
        modifier = modifier
            .heightIn(min = 76.dp)
            .clip(shape)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(ShakifyDimensions.spaceMd),
            verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) PrimaryGreen else TextSecondary,
                    modifier = Modifier.size(ShakifyDimensions.iconDefault)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) OnPrimaryContainer else TextCharcoal
            )
            Text(
                text = if (price > 0L) formatRupiah(price) else "Atur harga",
                style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                color = if (selected) OnPrimaryContainer else TextSecondary
            )
        }
    }
}

@Composable
private fun DeliveryFeeToggleCard(
    product: ProductEntity,
    price: Long,
    selected: Boolean,
    onToggle: (Boolean) -> Unit,
    onEditPrice: () -> Unit
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
    val containerColor = if (selected) PrimaryContainer else SurfaceWhite
    val borderColor = if (selected) PrimaryGreen else BorderControl
    val borderWidth = if (selected) ShakifyDimensions.focusBorderWidth else ShakifyDimensions.borderWidth

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ShakifyDimensions.ctaMin)
            .clip(shape)
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = onToggle
            )
            .semantics {
                val stateLabel = if (selected) "aktif" else "tidak aktif"
                contentDescription = "${product.name}, ${formatRupiah(price)}, $stateLabel"
            },
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = ShakifyDimensions.spaceMd, end = ShakifyDimensions.spaceXs, top = ShakifyDimensions.spaceSm, bottom = ShakifyDimensions.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            Icon(
                imageVector = Icons.Outlined.LocalShipping,
                contentDescription = null,
                tint = if (selected) PrimaryGreen else TextSecondary,
                modifier = Modifier.size(ShakifyDimensions.iconDefault)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) OnPrimaryContainer else TextCharcoal
                )
                Text(
                    text = if (selected) "+${formatRupiah(price)} disertakan" else "Tambah ${formatRupiah(price)} ongkir",
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = if (selected) OnPrimaryContainer else TextSecondary
                )
            }
            IconButton(
                onClick = onEditPrice,
                modifier = Modifier.size(ShakifyDimensions.touchMin)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Ubah nominal ongkos kirim",
                    tint = if (selected) PrimaryGreen else TextSecondary
                )
            }
        }
    }
}

private fun formatFlavorDisplayName(product: ProductEntity): String {
    val raw = product.name.trim()
    val lower = raw.lowercase()
    return when (product.subGroup) {
        "ALOE_FLAVOR" -> when {
            "original" in lower -> "Aloe Original"
            "mandarin" in lower -> "Aloe Mandarin"
            "mango" in lower -> "Aloe Mango"
            else -> raw.removePrefix("Herbal Aloe Concentrate - ").trim()
        }
        "TEA_FLAVOR" -> when {
            "honey ginger" in lower -> "Teh Honey Ginger"
            "n.r.g" in lower || "guarana" in lower -> "Teh N.R.G"
            "pomegranate" in lower -> "Teh Pomegranate"
            else -> raw.replace(Regex("""\s*\([^)]+\)\s*$"""), "").trim()
        }
        else -> raw
    }
}

@Composable
private fun FlavorSwatchGrid(
    title: String,
    flavors: List<ProductEntity>,
    selectedFlavor: ProductEntity?,
    inventoryById: Map<Long, InventoryItemEntity>,
    onSelect: (ProductEntity) -> Unit,
    labelFormatter: (ProductEntity) -> String = { it.name }
) {
    val fontScale = LocalDensity.current.fontScale
    Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TextCharcoal
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useSingleCol = maxWidth < 330.dp || fontScale >= 1.25f
            if (useSingleCol) {
                Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
                    flavors.forEach { flavor ->
                        val sealedQty = flavor.inventoryItemId?.let { inventoryById[it]?.sealedQty }
                        FlavorChip(
                            label = labelFormatter(flavor),
                            colorHex = flavor.colorHex,
                            selected = selectedFlavor?.id == flavor.id,
                            isSealedZero = sealedQty != null && sealedQty <= 0,
                            onClick = { onSelect(flavor) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                val rows = flavors.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                        ) {
                            rowItems.forEach { flavor ->
                                val sealedQty = flavor.inventoryItemId?.let { inventoryById[it]?.sealedQty }
                                FlavorChip(
                                    label = labelFormatter(flavor),
                                    colorHex = flavor.colorHex,
                                    selected = selectedFlavor?.id == flavor.id,
                                    isSealedZero = sealedQty != null && sealedQty <= 0,
                                    onClick = { onSelect(flavor) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusControl)
    Surface(
        modifier = modifier
            .heightIn(min = ShakifyDimensions.touchMin)
            .clip(shape)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            ),
        shape = shape,
        color = if (selected) PrimaryContainer else SurfaceWhite,
        border = BorderStroke(
            width = if (selected) ShakifyDimensions.focusBorderWidth else ShakifyDimensions.borderWidth,
            color = if (selected) PrimaryGreen else BorderControl
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = ShakifyDimensions.spaceMd,
                vertical = ShakifyDimensions.spaceSm
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) OnPrimaryContainer else TextCharcoal
            )
        }
    }
}

@Composable
private fun NewOrderStickyFooter(
    totalAmount: Long,
    paymentOption: OrderPaymentOption,
    isSaving: Boolean,
    onSelectPayment: (OrderPaymentOption) -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            HorizontalDivider(thickness = ShakifyDimensions.borderWidth, color = BorderSubtle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ShakifyDimensions.screenPadding, vertical = ShakifyDimensions.spaceMd),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                ) {
                    PaymentOptionPill(
                        label = "Uang Tunai",
                        selected = paymentOption == OrderPaymentOption.CASH,
                        isDebt = false,
                        onClick = { onSelectPayment(OrderPaymentOption.CASH) },
                        modifier = Modifier.weight(1f)
                    )
                    PaymentOptionPill(
                        label = "Transfer",
                        selected = paymentOption == OrderPaymentOption.TRANSFER,
                        isDebt = false,
                        onClick = { onSelectPayment(OrderPaymentOption.TRANSFER) },
                        modifier = Modifier.weight(1f)
                    )
                    PaymentOptionPill(
                        label = "Kasbon",
                        selected = paymentOption == OrderPaymentOption.KASBON,
                        isDebt = true,
                        onClick = { onSelectPayment(OrderPaymentOption.KASBON) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Tagihan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        RupiahText(
                            amount = totalAmount,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    ShakifyButton(
                        text = if (isSaving) "Menyimpan..." else "Simpan Order",
                        onClick = onSubmit,
                        enabled = !isSaving,
                        leadingIcon = ShakifyIcons.Check,
                        variant = ShakifyButtonVariant.PRIMARY,
                        isCta = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentOptionPill(
    label: String,
    selected: Boolean,
    isDebt: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(ShakifyDimensions.radiusChip)
    val bgColor = when {
        selected && isDebt -> DebtBackground
        selected -> PrimaryContainer
        else -> SurfaceWhite
    }
    val borderColor = when {
        selected && isDebt -> DebtForeground
        selected -> PrimaryGreen
        else -> BorderControl
    }
    val textColor = when {
        selected && isDebt -> DebtForeground
        selected -> OnPrimaryContainer
        else -> TextCharcoal
    }
    Surface(
        modifier = modifier
            .heightIn(min = ShakifyDimensions.touchMin)
            .clip(shape)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        border = BorderStroke(
            width = if (selected) ShakifyDimensions.focusBorderWidth else ShakifyDimensions.borderWidth,
            color = borderColor
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = ShakifyDimensions.spaceSm, vertical = ShakifyDimensions.spaceSm)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor
            )
        }
    }
}

@Composable
private fun RetailOrderRow(
    product: ProductEntity,
    qty: Int,
    unitPrice: Long,
    sealedQty: Int?,
    onEditPrice: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    ShakifyCard(
        containerColor = if (qty > 0) PrimaryContainer else SurfaceWhite,
        borderColor = if (qty > 0) PrimaryGreen else BorderSubtle
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ShakifyDimensions.cardPadding, vertical = ShakifyDimensions.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceMd)
        ) {
            ProductThumbnail(
                name = product.name,
                colorHex = product.colorHex,
                size = 52.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceXs)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextCharcoal
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
                ) {
                    Text(
                        text = formatRupiah(unitPrice),
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                        color = PrimaryGreen,
                        modifier = Modifier
                            .clip(RoundedCornerShape(ShakifyDimensions.radiusChip))
                            .clickable(onClick = onEditPrice)
                            .padding(vertical = 2.dp)
                    )
                    if (sealedQty != null) {
                        if (sealedQty <= 0) {
                            StatusChip(type = StatusChipType.SEGEL_KOSONG)
                        } else {
                            Text(
                                text = formatStockCount(sealedQty),
                                style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
            QuantityStepper(
                qty = qty,
                itemName = product.name,
                onIncrement = onIncrement,
                onDecrement = onDecrement
            )
        }
    }
}

@Composable
private fun CustomerPickerOrAddDialog(
    customers: List<CustomerEntity>,
    initialAddMode: Boolean,
    onDismiss: () -> Unit,
    onSelectCustomer: (Long) -> Unit,
    onCreateQuickCustomer: (String, String, String, (Long) -> Unit, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var addMode by remember { mutableStateOf(initialAddMode) }
    var searchQuery by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newFav by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val contactPickLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            runCatching { PhoneContactLoader.readSinglePickedContact(context, uri) }
                .onSuccess { entry ->
                    if (entry != null) {
                        if (entry.name.isNotBlank()) newName = entry.name
                        if (entry.phone.isNotBlank()) newPhone = entry.phone
                        errorMsg = null
                    }
                }
                .onFailure {
                    errorMsg = "Gagal membaca kontak yang dipilih."
                }
        }
    }

    val filtered = remember(customers, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) customers else customers.filter {
            it.name.lowercase().contains(q) || it.phone.lowercase().contains(q)
        }
    }

    ShakifyDialog(
        title = if (addMode) "Pelanggan Baru" else "Pilih Pelanggan",
        onDismiss = onDismiss,
        actions = {
            ShakifyButton(
                text = "Batal",
                onClick = onDismiss,
                variant = ShakifyButtonVariant.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            if (addMode) {
                ShakifyButton(
                    text = "Simpan",
                    onClick = {
                        if (newName.isBlank()) {
                            errorMsg = "Masukkan nama pelanggan."
                        } else {
                            onCreateQuickCustomer(
                                newName,
                                newPhone,
                                newFav,
                                {},
                                { msg -> errorMsg = msg }
                            )
                        }
                    },
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
            } else {
                ShakifyButton(
                    text = "Tambah Baru",
                    onClick = { addMode = true },
                    leadingIcon = ShakifyIcons.UserPlus,
                    variant = ShakifyButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    ) {
        if (addMode) {
            ShakifyButton(
                text = "Isi dari Kontak HP",
                onClick = {
                    runCatching {
                        contactPickLauncher.launch(PhoneContactLoader.createSinglePhonePickIntent())
                    }.onFailure {
                        errorMsg = "Aplikasi kontak tidak tersedia di perangkat ini."
                    }
                },
                leadingIcon = Icons.Outlined.Contacts,
                variant = ShakifyButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth()
            )
            ShakifyTextField(
                value = newName,
                onValueChange = {
                    newName = it
                    errorMsg = null
                },
                label = "Nama pelanggan",
                placeholder = "Contoh: Ibu Sari",
                errorText = errorMsg
            )
            ShakifyTextField(
                value = newPhone,
                onValueChange = { newPhone = it },
                label = "Nomor WhatsApp (opsional)",
                placeholder = "08123456789",
                isNumeric = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            ShakifyTextField(
                value = newFav,
                onValueChange = { newFav = it },
                label = "Catatan favorit (opsional)",
                placeholder = "Shake Choco + PPP 1 scoop"
            )
        } else {
            ShakifyTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Cari nama atau nomor WA",
                placeholder = "Ketik nama pelanggan...",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                items(filtered, key = { it.id }) { cust ->
                    ShakifyCard(onClick = { onSelectCustomer(cust.id) }) {
                        Column(
                            modifier = Modifier.padding(ShakifyDimensions.spaceMd),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = cust.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextCharcoal
                            )
                            if (cust.phone.isNotBlank()) {
                                Text(
                                    text = cust.phone,
                                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditPriceDialog(
    product: ProductEntity,
    initialPrice: Long,
    onDismiss: () -> Unit,
    onConfirm: (newPrice: Long, saveAsDefault: Boolean) -> Unit
) {
    var priceText by remember { mutableStateOf(if (initialPrice > 0L) initialPrice.toString() else "") }
    var saveAsDefault by remember { mutableStateOf(true) }

    ShakifyDialog(
        title = "Ubah Harga",
        onDismiss = onDismiss,
        actions = {
            ShakifyButton(
                text = "Batal",
                onClick = onDismiss,
                variant = ShakifyButtonVariant.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            ShakifyButton(
                text = "Terapkan",
                onClick = { onConfirm(priceText.toLongOrNull() ?: 0L, saveAsDefault) },
                variant = ShakifyButtonVariant.PRIMARY,
                modifier = Modifier.weight(1f)
            )
        }
    ) {
        Text(
            text = product.name,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        ShakifyTextField(
            value = priceText,
            onValueChange = { input -> priceText = input.filter { it.isDigit() } },
            label = "Harga satuan (Rp)",
            placeholder = "25000",
            isNumeric = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Surface(
            onClick = { saveAsDefault = !saveAsDefault },
            shape = RoundedCornerShape(ShakifyDimensions.radiusControl),
            color = if (saveAsDefault) PrimaryContainer else SecondaryContainer,
            border = BorderStroke(
                ShakifyDimensions.borderWidth,
                if (saveAsDefault) PrimaryGreen else BorderSubtle
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ShakifyDimensions.touchMin)
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = ShakifyDimensions.spaceMd,
                    vertical = ShakifyDimensions.spaceSm
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ShakifyDimensions.spaceSm)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = if (saveAsDefault) PrimaryGreen else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Simpan sebagai harga standar menu",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextCharcoal
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun NewOrderScreenPreview() {
    val sampleProducts = listOf(
        ProductEntity(
            id = 1L,
            name = "Paket Harian Lengkap",
            category = ProductCategory.SERVING_MAIN,
            subGroup = "BASE_PACKAGE",
            defaultPrice = 50000L,
            colorHex = "#2E7D32"
        ),
        ProductEntity(
            id = 2L,
            name = "Shake Satuan",
            category = ProductCategory.SERVING_MAIN,
            subGroup = "BASE_SINGLE",
            defaultPrice = 30000L,
            colorHex = "#388E3C"
        ),
        ProductEntity(
            id = 3L,
            name = "Dutch Chocolate",
            category = ProductCategory.SERVING_MAIN,
            subGroup = "SHAKE_FLAVOR",
            colorHex = "#5D4037"
        )
    )
    ShakifyTheme {
        NewOrderScreen(
            state = UiState.Success(
                TodayUiContent(
                    activeQueue = emptyList(),
                    completedToday = emptyList(),
                    metrics = TodaySummaryMetrics(0, 0, 0L, 0L, 0L),
                    customers = listOf(CustomerEntity(id = 1L, name = "Ibu Sari", favoriteNote = "Shake Choco")),
                    activeProducts = sampleProducts,
                    inventoryById = emptyMap()
                )
            ),
            onBack = {},
            onRetry = {},
            onCreateQuickCustomer = { _, _, _, _, _ -> },
            onUpdateProductDefaultPrice = { _, _ -> },
            onSubmitOrder = { _, _, _, _, _, _ -> }
        )
    }
}
