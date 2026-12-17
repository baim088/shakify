package com.shakify.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shakify.app.data.local.entity.CustomerEntity
import com.shakify.app.data.local.entity.InventoryItemEntity
import com.shakify.app.data.local.entity.OrderType
import com.shakify.app.data.local.entity.ProductCategory
import com.shakify.app.data.local.entity.ProductEntity
import com.shakify.app.data.repository.OrderDraftLine
import com.shakify.app.data.repository.OrderPaymentOption
import com.shakify.app.ui.components.AddonQuantityChip
import com.shakify.app.ui.components.FlavorChip
import com.shakify.app.ui.components.RupiahText
import com.shakify.app.ui.components.ShakifyButton
import com.shakify.app.ui.components.ShakifyButtonVariant
import com.shakify.app.ui.components.StatusChip
import com.shakify.app.ui.components.StatusChipType
import com.shakify.app.ui.components.formatRupiah
import com.shakify.app.ui.components.parseCatalogColor
import com.shakify.app.ui.theme.ShakifyColors
import com.shakify.app.ui.theme.ShakifyRadius
import com.shakify.app.ui.theme.ShakifySpacing
import com.shakify.app.ui.theme.ShakifyTextStyles

private enum class CatalogTab {
    DRINK,
    RETAIL
}

private enum class DrinkTemp(val label: String) {
    COLD("Dingin (Es)"),
    WARM("Hangat")
}

// Shake is never served warm: only cold with ice cubes or room-temp without ice cubes.
private enum class ShakeIceOption(val label: String) {
    WITH_ICE("Dingin (Pakai Es Batu)"),
    NO_ICE("Tanpa Es Batu")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewOrderSheet(
    customers: List<CustomerEntity>,
    activeProducts: List<ProductEntity>,
    inventoryById: Map<Long, InventoryItemEntity>,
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
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val baseMenus = remember(activeProducts) {
        activeProducts.filter {
            it.category == ProductCategory.SERVING_MAIN &&
                (it.subGroup == "BASE_PACKAGE" || it.subGroup == "BASE_SINGLE")
        }
    }
    val paketLengkapProduct = remember(baseMenus) {
        baseMenus.firstOrNull { "paket" in it.name.lowercase() }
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
        activeProducts.filter { it.category == ProductCategory.SERVING_ADDON }
    }
    val retailProducts = remember(activeProducts) {
        activeProducts.filter { it.category == ProductCategory.RETAIL_UNIT }
    }

    var customerQuery by remember { mutableStateOf("") }
    var selectedCustomerId by remember { mutableStateOf<Long?>(null) }
    var showAddCustomerForm by remember { mutableStateOf(false) }
    var newCustomerName by remember { mutableStateOf("") }
    var newCustomerPhone by remember { mutableStateOf("") }
    var newCustomerFav by remember { mutableStateOf("") }

    var activeTab by remember { mutableStateOf(CatalogTab.DRINK) }
    var drinkOrderType by remember { mutableStateOf(OrderType.DINE_IN) }
    var selectedBaseProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var autoPromotedToPaket by remember { mutableStateOf(false) }
    var selectedDrinkTemp by remember { mutableStateOf(DrinkTemp.COLD) }
    var selectedShakeIce by remember { mutableStateOf(ShakeIceOption.WITH_ICE) }
    var selectedAloeFlavor by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedTeaFlavor by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedShakeFlavor by remember { mutableStateOf<ProductEntity?>(null) }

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
    val filteredCustomers = remember(customers, customerQuery) {
        val q = customerQuery.trim().lowercase()
        if (q.isEmpty()) customers else customers.filter {
            it.name.lowercase().contains(q) || it.phone.lowercase().contains(q)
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
        selectedDrinkTemp,
        selectedShakeIce,
        addonQuantities.toMap(),
        retailQuantities.toMap(),
        customPrices.toMap(),
        activeProducts
    ) {
        buildList {
            selectedBaseProduct?.let { base ->
                val baseNameLower = base.name.lowercase()
                val hasAloeOrTea = "paket" in baseNameLower || "aloe" in baseNameLower || "teh" in baseNameLower
                val hasShake = "paket" in baseNameLower || "shake" in baseNameLower
                val noteParts = buildList {
                    if (hasAloeOrTea) {
                        val tempPrefix = if (hasShake) "Aloe/Teh: ${selectedDrinkTemp.label}" else selectedDrinkTemp.label
                        add(tempPrefix)
                    }
                    if (hasShake) {
                        add("Shake: ${selectedShakeIce.label}")
                    }
                    selectedAloeFlavor?.let { add("Aloe: ${it.name}") }
                    selectedTeaFlavor?.let { add("Teh: ${it.name}") }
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
                onDismiss()
            },
            { msg ->
                isSaving = false
                errorMessage = msg
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ShakifyColors.Surface,
        shape = RoundedCornerShape(topStart = ShakifyRadius.modal, topEnd = ShakifyRadius.modal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ShakifySpacing.space5),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Catat Order Baru",
                    style = ShakifyTextStyles.sectionTitle,
                    color = ShakifyColors.TextPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup form order",
                        tint = ShakifyColors.TextSecondary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space2),
                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space4)
            ) {
                // 1. Customer selection & inline quick-add
                Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1. Pelanggan",
                            style = ShakifyTextStyles.cardTitle,
                            color = ShakifyColors.TextPrimary
                        )
                        ShakifyButton(
                            text = if (showAddCustomerForm) "Batal Tambah" else "Pelanggan Baru",
                            onClick = { showAddCustomerForm = !showAddCustomerForm },
                            variant = ShakifyButtonVariant.SECONDARY,
                            leadingIcon = if (showAddCustomerForm) Icons.Rounded.Close else Icons.Rounded.PersonAdd
                        )
                    }

                    if (showAddCustomerForm) {
                        QuickAddCustomerCard(
                            name = newCustomerName,
                            phone = newCustomerPhone,
                            favoriteNote = newCustomerFav,
                            onNameChange = { newCustomerName = it },
                            onPhoneChange = { newCustomerPhone = it },
                            onFavoriteNoteChange = { newCustomerFav = it },
                            onSave = {
                                if (newCustomerName.isBlank()) {
                                    errorMessage = "Isi nama pelanggan terlebih dahulu."
                                } else {
                                    onCreateQuickCustomer(
                                        newCustomerName,
                                        newCustomerPhone,
                                        newCustomerFav,
                                        { newId ->
                                            selectedCustomerId = newId
                                            newCustomerName = ""
                                            newCustomerPhone = ""
                                            newCustomerFav = ""
                                            showAddCustomerForm = false
                                            errorMessage = null
                                        },
                                        { msg -> errorMessage = msg }
                                    )
                                }
                            }
                        )
                    } else {
                        OutlinedTextField(
                            value = customerQuery,
                            onValueChange = { customerQuery = it },
                            label = { Text("Cari nama atau nomor WA") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = ShakifyColors.TextMuted
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(ShakifyRadius.small),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ShakifyColors.Primary,
                                unfocusedBorderColor = ShakifyColors.Border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        )

                        if (filteredCustomers.isEmpty()) {
                            Text(
                                text = "Belum ada pelanggan cocok. Ketuk Pelanggan Baru untuk menambahkan.",
                                style = ShakifyTextStyles.supporting,
                                color = ShakifyColors.TextSecondary
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                            ) {
                                filteredCustomers.take(12).forEach { customer ->
                                    val isSelected = customer.id == selectedCustomerId
                                    CustomerPillChip(
                                        name = customer.name,
                                        selected = isSelected,
                                        onClick = {
                                            selectedCustomerId = customer.id
                                            errorMessage = null
                                        }
                                    )
                                }
                            }
                        }

                        if (selectedCustomer != null && selectedCustomer.favoriteNote.isNotBlank()) {
                            Text(
                                text = "Favorit ${selectedCustomer.name}: ${selectedCustomer.favoriteNote}",
                                style = ShakifyTextStyles.supporting,
                                color = ShakifyColors.PrimaryStrong,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(ShakifyRadius.small))
                                    .background(ShakifyColors.PrimarySoft)
                                    .padding(ShakifySpacing.space3)
                            )
                        }
                    }
                }

                HorizontalDivider(color = ShakifyColors.Border)

                // 2. Menu category switcher (Drinks vs Retail Units)
                Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)) {
                    Text(
                        text = "2. Pilih Menu",
                        style = ShakifyTextStyles.cardTitle,
                        color = ShakifyColors.TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                    ) {
                        SegmentTogglePill(
                            label = if (hasDrinks) "Minuman (Aktif)" else "Minuman",
                            selected = activeTab == CatalogTab.DRINK,
                            onClick = { activeTab = CatalogTab.DRINK },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentTogglePill(
                            label = if (retailSelectedCount > 0) "Produk Utuh ($retailSelectedCount)" else "Produk Utuh",
                            selected = activeTab == CatalogTab.RETAIL,
                            onClick = { activeTab = CatalogTab.RETAIL },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (activeTab == CatalogTab.DRINK) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                        ) {
                            SegmentTogglePill(
                                label = "Minum di Tempat",
                                selected = drinkOrderType == OrderType.DINE_IN,
                                onClick = { drinkOrderType = OrderType.DINE_IN },
                                modifier = Modifier.weight(1f)
                            )
                            SegmentTogglePill(
                                label = "Bungkus",
                                selected = drinkOrderType == OrderType.TAKE_AWAY,
                                onClick = { drinkOrderType = OrderType.TAKE_AWAY },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text(
                            text = "Menu Seduhan",
                            style = ShakifyTextStyles.supporting.copy(fontWeight = FontWeight.SemiBold),
                            color = ShakifyColors.TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                        ) {
                            baseMenus.forEach { base ->
                                val isSelected = selectedBaseProduct?.id == base.id
                                val price = effectivePrice(base)
                                val label = if (price > 0L) "${base.name} (${formatRupiah(price)})" else base.name
                                FlavorChip(
                                    label = label,
                                    colorHex = base.colorHex,
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected) {
                                            selectedBaseProduct = null
                                            autoPromotedToPaket = false
                                            selectedAloeFlavor = null
                                            selectedTeaFlavor = null
                                            selectedShakeFlavor = null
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
                                            errorMessage = null
                                        }
                                    }
                                )
                            }
                        }

                        if (autoPromotedToPaket) {
                            Text(
                                text = "Shake dengan semua add-on otomatis menjadi Paket Harian Lengkap.",
                                style = ShakifyTextStyles.supporting,
                                color = ShakifyColors.Success,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(ShakifyRadius.small))
                                    .background(ShakifyColors.SuccessSoft)
                                    .padding(ShakifySpacing.space3)
                            )
                        }

                        selectedBaseProduct?.let { base ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Harga ${base.name}: ${formatRupiah(effectivePrice(base))}",
                                    style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                                    color = ShakifyColors.TextSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                ShakifyButton(
                                    text = "Atur Harga",
                                    onClick = { priceEditTarget = base },
                                    variant = ShakifyButtonVariant.SECONDARY,
                                    leadingIcon = Icons.Rounded.Edit
                                )
                            }

                            val baseNameLower = base.name.lowercase()
                            val showAloe = "paket" in baseNameLower || "aloe" in baseNameLower
                            val showTea = "paket" in baseNameLower || "teh" in baseNameLower
                            val showShake = "paket" in baseNameLower || "shake" in baseNameLower

                            if (showAloe || showTea) {
                                Text(
                                    text = if (showShake) "Suhu Aloe & Teh" else "Suhu Penyajian",
                                    style = ShakifyTextStyles.supporting.copy(fontWeight = FontWeight.SemiBold),
                                    color = ShakifyColors.TextSecondary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                                ) {
                                    DrinkTemp.entries.forEach { temp ->
                                        SegmentTogglePill(
                                            label = temp.label,
                                            selected = selectedDrinkTemp == temp,
                                            onClick = { selectedDrinkTemp = temp },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            if (showShake) {
                                Text(
                                    text = "Penyajian Shake (Hanya Dingin / Tanpa Es)",
                                    style = ShakifyTextStyles.supporting.copy(fontWeight = FontWeight.SemiBold),
                                    color = ShakifyColors.TextSecondary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                                ) {
                                    ShakeIceOption.entries.forEach { iceOption ->
                                        SegmentTogglePill(
                                            label = iceOption.label,
                                            selected = selectedShakeIce == iceOption,
                                            onClick = { selectedShakeIce = iceOption },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            if (showAloe && aloeFlavors.isNotEmpty()) {
                                FlavorSelectionGroup(
                                    title = "Varian Aloe",
                                    flavors = aloeFlavors,
                                    selectedFlavor = selectedAloeFlavor,
                                    inventoryById = inventoryById,
                                    onSelect = { selectedAloeFlavor = if (selectedAloeFlavor?.id == it.id) null else it }
                                )
                            }
                            if (showTea && teaFlavors.isNotEmpty()) {
                                FlavorSelectionGroup(
                                    title = "Varian Teh",
                                    flavors = teaFlavors,
                                    selectedFlavor = selectedTeaFlavor,
                                    inventoryById = inventoryById,
                                    onSelect = { selectedTeaFlavor = if (selectedTeaFlavor?.id == it.id) null else it }
                                )
                            }
                            if (showShake && shakeFlavors.isNotEmpty()) {
                                FlavorSelectionGroup(
                                    title = "Varian Rasa Shake",
                                    flavors = shakeFlavors,
                                    selectedFlavor = selectedShakeFlavor,
                                    inventoryById = inventoryById,
                                    onSelect = { selectedShakeFlavor = if (selectedShakeFlavor?.id == it.id) null else it }
                                )
                            }
                        }

                        if (addonProducts.isNotEmpty()) {
                            Text(
                                text = "Tambahan (Booster per Scoop)",
                                style = ShakifyTextStyles.supporting.copy(fontWeight = FontWeight.SemiBold),
                                color = ShakifyColors.TextSecondary
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
                                addonProducts.forEach { addon ->
                                    val qty = addonQuantities[addon.id] ?: 0
                                    val price = effectivePrice(addon)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                                    ) {
                                        AddonQuantityChip(
                                            label = addon.name,
                                            colorHex = addon.colorHex,
                                            qty = qty,
                                            unitPrice = if (autoPromotedToPaket && qty == 1) 0L else price,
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
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Atur harga ${addon.name}",
                                                    tint = ShakifyColors.PrimaryStrong
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
                            retailProducts.forEach { retail ->
                                val qty = retailQuantities[retail.id] ?: 0
                                val sealedQty = retail.inventoryItemId?.let { inventoryById[it]?.sealedQty }
                                val price = effectivePrice(retail)
                                RetailOrderRow(
                                    product = retail,
                                    qty = qty,
                                    unitPrice = price,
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

                HorizontalDivider(color = ShakifyColors.Border)

                // 3. Payment options
                Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
                    Text(
                        text = "3. Status Pembayaran",
                        style = ShakifyTextStyles.cardTitle,
                        color = ShakifyColors.TextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
                        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                    ) {
                        SegmentTogglePill(
                            label = "Lunas Tunai",
                            selected = paymentOption == OrderPaymentOption.CASH,
                            onClick = { paymentOption = OrderPaymentOption.CASH }
                        )
                        SegmentTogglePill(
                            label = "Lunas Transfer",
                            selected = paymentOption == OrderPaymentOption.TRANSFER,
                            onClick = { paymentOption = OrderPaymentOption.TRANSFER }
                        )
                        SegmentTogglePill(
                            label = "Kasbon (Belum Bayar)",
                            selected = paymentOption == OrderPaymentOption.KASBON,
                            onClick = { paymentOption = OrderPaymentOption.KASBON }
                        )
                    }
                }

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.Error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ShakifyRadius.small))
                            .background(ShakifyColors.ErrorSoft)
                            .padding(ShakifySpacing.space3)
                    )
                }
            }

            HorizontalDivider(color = ShakifyColors.Border)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ShakifySpacing.space5, vertical = ShakifySpacing.space3),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Total Tagihan",
                        style = ShakifyTextStyles.supporting,
                        color = ShakifyColors.TextSecondary
                    )
                    RupiahText(
                        amount = totalAmount,
                        style = ShakifyTextStyles.nominal,
                        color = ShakifyColors.TextPrimary
                    )
                }
                ShakifyButton(
                    text = if (isSaving) "Menyimpan..." else "Simpan Order",
                    onClick = {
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
                    },
                    enabled = !isSaving,
                    leadingIcon = Icons.Rounded.Check,
                    variant = ShakifyButtonVariant.PRIMARY
                )
            }
        }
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
        AlertDialog(
            onDismissRequest = { lowStockWarnings = emptyList() },
            containerColor = ShakifyColors.Surface,
            title = {
                Text(
                    text = "Stok tercatat ${firstWarning.second}, tetap lanjutkan?",
                    style = ShakifyTextStyles.sectionTitle,
                    color = ShakifyColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Stok kaleng segel untuk ${firstWarning.first.name} tercatat ${firstWarning.second}. Transaksi tetap dapat dilanjutkan.",
                    style = ShakifyTextStyles.body,
                    color = ShakifyColors.TextSecondary
                )
            },
            confirmButton = {
                ShakifyButton(
                    text = "Tetap Lanjutkan",
                    onClick = {
                        lowStockWarnings = emptyList()
                        executeSubmit()
                    },
                    variant = ShakifyButtonVariant.PRIMARY
                )
            },
            dismissButton = {
                ShakifyButton(
                    text = "Batal",
                    onClick = { lowStockWarnings = emptyList() },
                    variant = ShakifyButtonVariant.SECONDARY
                )
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlavorSelectionGroup(
    title: String,
    flavors: List<ProductEntity>,
    selectedFlavor: ProductEntity?,
    inventoryById: Map<Long, InventoryItemEntity>,
    onSelect: (ProductEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)) {
        Text(
            text = title,
            style = ShakifyTextStyles.supporting.copy(fontWeight = FontWeight.SemiBold),
            color = ShakifyColors.TextSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2),
            verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
        ) {
            flavors.forEach { flavor ->
                val sealedQty = flavor.inventoryItemId?.let { inventoryById[it]?.sealedQty }
                FlavorChip(
                    label = flavor.name,
                    colorHex = flavor.colorHex,
                    selected = selectedFlavor?.id == flavor.id,
                    isSealedZero = sealedQty != null && sealedQty <= 0,
                    onClick = { onSelect(flavor) }
                )
            }
        }
    }
}

@Composable
private fun CustomerPillChip(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(ShakifyRadius.pill),
        color = if (selected) ShakifyColors.PrimarySoft else ShakifyColors.Surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ShakifyColors.Primary else ShakifyColors.Border
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = ShakifySpacing.space4, vertical = ShakifySpacing.space2)
        ) {
            Text(
                text = name,
                style = ShakifyTextStyles.button,
                color = if (selected) ShakifyColors.PrimaryStrong else ShakifyColors.TextPrimary
            )
        }
    }
}

@Composable
private fun SegmentTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(ShakifyRadius.pill),
        color = if (selected) ShakifyColors.PrimarySoft else ShakifyColors.Surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ShakifyColors.Primary else ShakifyColors.Border
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = ShakifySpacing.space3, vertical = ShakifySpacing.space2)
        ) {
            Text(
                text = label,
                style = ShakifyTextStyles.button,
                color = if (selected) ShakifyColors.PrimaryStrong else ShakifyColors.TextPrimary
            )
        }
    }
}

@Composable
private fun QuickAddCustomerCard(
    name: String,
    phone: String,
    favoriteNote: String,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onFavoriteNoteChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ShakifyRadius.card))
            .background(ShakifyColors.Background)
            .border(1.dp, ShakifyColors.Border, RoundedCornerShape(ShakifyRadius.card))
            .padding(ShakifySpacing.space4),
        verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Nama pelanggan (wajib)") },
            singleLine = true,
            shape = RoundedCornerShape(ShakifyRadius.small),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = { Text("Nomor WhatsApp (opsional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(ShakifyRadius.small),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = favoriteNote,
            onValueChange = onFavoriteNoteChange,
            label = { Text("Catatan menu favorit (opsional)") },
            singleLine = true,
            shape = RoundedCornerShape(ShakifyRadius.small),
            modifier = Modifier.fillMaxWidth()
        )
        ShakifyButton(
            text = "Simpan & Pilih Pelanggan",
            onClick = onSave,
            leadingIcon = Icons.Rounded.Check,
            variant = ShakifyButtonVariant.PRIMARY,
            modifier = Modifier.fillMaxWidth()
        )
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
    Surface(
        shape = RoundedCornerShape(ShakifyRadius.card),
        color = ShakifyColors.Surface,
        border = BorderStroke(
            width = if (qty > 0) 1.5.dp else 1.dp,
            color = if (qty > 0) ShakifyColors.Primary else ShakifyColors.Border
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ShakifySpacing.space4, vertical = ShakifySpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(parseCatalogColor(product.colorHex))
                    .border(1.dp, ShakifyColors.Border, CircleShape)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space1)
            ) {
                Text(
                    text = product.name,
                    style = ShakifyTextStyles.cardTitle,
                    color = ShakifyColors.TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                ) {
                    Text(
                        text = formatRupiah(unitPrice),
                        style = ShakifyTextStyles.supporting.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = ShakifyColors.PrimaryStrong,
                        modifier = Modifier
                            .clip(RoundedCornerShape(ShakifyRadius.small))
                            .clickable(onClick = onEditPrice)
                            .padding(vertical = 2.dp)
                    )
                    if (sealedQty != null) {
                        if (sealedQty <= 0) {
                            StatusChip(type = StatusChipType.SEGEL_KOSONG)
                        } else {
                            Text(
                                text = "Segel: $sealedQty",
                                style = ShakifyTextStyles.supporting.copy(fontFeatureSettings = "tnum"),
                                color = ShakifyColors.TextSecondary
                            )
                        }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (qty > 0) {
                    IconButton(
                        onClick = onDecrement,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Kurangi ${product.name}",
                            tint = ShakifyColors.PrimaryStrong
                        )
                    }
                    Text(
                        text = qty.toString(),
                        style = ShakifyTextStyles.cardTitle.copy(fontFeatureSettings = "tnum"),
                        color = ShakifyColors.TextPrimary
                    )
                }
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah ${product.name}",
                        tint = ShakifyColors.PrimaryStrong
                    )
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShakifyColors.Surface,
        title = {
            Text(
                text = "Atur Harga",
                style = ShakifyTextStyles.sectionTitle,
                color = ShakifyColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ShakifySpacing.space3)) {
                Text(
                    text = product.name,
                    style = ShakifyTextStyles.body,
                    color = ShakifyColors.TextSecondary
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input -> priceText = input.filter { it.isDigit() } },
                    label = { Text("Harga satuan (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    onClick = { saveAsDefault = !saveAsDefault },
                    shape = RoundedCornerShape(ShakifyRadius.small),
                    color = if (saveAsDefault) ShakifyColors.PrimarySoft else ShakifyColors.Background,
                    border = BorderStroke(1.dp, if (saveAsDefault) ShakifyColors.Primary else ShakifyColors.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = ShakifySpacing.space3, vertical = ShakifySpacing.space2),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShakifySpacing.space2)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (saveAsDefault) ShakifyColors.PrimaryStrong else ShakifyColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Simpan sebagai harga standar menu",
                            style = ShakifyTextStyles.supporting,
                            color = ShakifyColors.TextPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            ShakifyButton(
                text = "Terapkan",
                onClick = {
                    val parsed = priceText.toLongOrNull() ?: 0L
                    onConfirm(parsed, saveAsDefault)
                },
                variant = ShakifyButtonVariant.PRIMARY
            )
        },
        dismissButton = {
            ShakifyButton(
                text = "Batal",
                onClick = onDismiss,
                variant = ShakifyButtonVariant.SECONDARY
            )
        }
    )
}
