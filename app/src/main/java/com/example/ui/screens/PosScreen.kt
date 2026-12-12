package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.CartItem
import com.example.domain.model.CoinRuleHelper
import com.example.domain.model.Product
import com.example.domain.model.ProductDiscount
import com.example.domain.model.ScannerMode
import com.example.domain.model.TransactionRecord
import com.example.ui.components.CameraBarcodeScannerDialog
import com.example.ui.components.ReceiptPreviewDialog
import com.example.ui.components.SplitBillOrderDialog
import com.example.ui.components.hardwareBarcodeScanner
import com.example.ui.components.playBarcodeFeedback
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.viewmodel.KasirViewModel
import com.example.util.Formatters

private enum class PosEntryMode(val label: String) {
    NORMAL("Normal"),
    CUSTOM("Costum")
}

private enum class PosCatalogViewMode(val label: String) {
    THUMBNAIL("Thumbnail"),
    LIST("List")
}

@Composable
fun PosScreen(
    viewModel: KasirViewModel,
    onNavigateToCheckout: () -> Unit
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsStateWithLifecycle()
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val discounts by viewModel.productDiscounts.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()
    val scannerSettings by viewModel.scannerSettings.collectAsStateWithLifecycle()
    val customItemsHistory by viewModel.customItemsHistory.collectAsStateWithLifecycle()
    val coinState by viewModel.coinUiState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var posEntryMode by remember { mutableStateOf(PosEntryMode.NORMAL) }
    var catalogViewMode by remember { mutableStateOf(PosCatalogViewMode.THUMBNAIL) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var showScannerDialog by remember { mutableStateOf(false) }
    var showSplitItemDialog by remember { mutableStateOf(false) }
    var editingCartItem by remember { mutableStateOf<CartItem?>(null) }
    var completedSplitReceipt by remember { mutableStateOf<TransactionRecord?>(null) }

    val activeDiscountMap = remember(discounts) {
        discounts.filter { it.active }.associateBy { it.productId }
    }

    val isCadanganDepleted = CoinRuleHelper.isCadanganDepleted(coinState.statusSnapshot?.client)
    val isDeviceLocked = coinState.isDeviceLocked
    val isPurchaseBlocked = isCadanganDepleted || isDeviceLocked
    val totalItems = remember(cart) { cart.sumOf { it.qty } }
    val totalPrice = remember(cart) { cart.sumOf { it.subtotal } }
    val totalDiscountSaved = remember(cart) { cart.sumOf { it.diskonSubtotal } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .hardwareBarcodeScanner(
                enabled = scannerSettings.mode != ScannerMode.CAMERA_ONLY &&
                    !showScannerDialog && !showSplitItemDialog && editingCartItem == null,
                autoSubmitEnterTab = scannerSettings.autoSubmitHid
            ) { code ->
                val match = viewModel.scanBarcodeAddToCart(code)
                if (match != null) {
                    playBarcodeFeedback(context, scannerSettings)
                }
            }
    ) {
        // Header Ringkas + Mode Normal (Default) & Costum + Tombol Switch Thumbnail/List disamping Barcode
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (posEntryMode == PosEntryMode.NORMAL) {
                                "Transaksi POS (Mode Normal)"
                            } else {
                                "Transaksi POS (Mode Costum)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SlateTextPrimary
                        )
                        Text(
                            text = if (posEntryMode == PosEntryMode.NORMAL) {
                                "Pilih produk dari katalog atau scan barcode ke keranjang"
                            } else {
                                "Input produk/jasa manual ke keranjang"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextSecondary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (posEntryMode == PosEntryMode.NORMAL) {
                            Surface(
                                color = SlateBackground,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        catalogViewMode = if (catalogViewMode == PosCatalogViewMode.THUMBNAIL) {
                                            PosCatalogViewMode.LIST
                                        } else {
                                            PosCatalogViewMode.THUMBNAIL
                                        }
                                    }
                                    .testTag("pos_catalog_view_mode_switch")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (catalogViewMode == PosCatalogViewMode.THUMBNAIL) Icons.Default.Add else Icons.Default.Remove,
                                        contentDescription = "Switch View Mode",
                                        tint = PrimaryBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (catalogViewMode == PosCatalogViewMode.THUMBNAIL) "Thumbnail" else "List",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SlateTextPrimary
                                    )
                                }
                            }
                        }

                        Surface(
                            color = PrimaryBlueContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showScannerDialog = true }
                                .testTag("pos_scan_toggle_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.QrCodeScanner,
                                    contentDescription = "Scan QR/Barcode",
                                    tint = PrimaryBlue
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isNormalSelected = posEntryMode == PosEntryMode.NORMAL
                    Button(
                        onClick = { posEntryMode = PosEntryMode.NORMAL },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNormalSelected) PrimaryBlue else SlateBackground,
                            contentColor = if (isNormalSelected) PureWhite else SlateTextPrimary
                        ),
                        border = if (isNormalSelected) null else BorderStroke(1.dp, SlateBorder),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pos_mode_normal_button")
                    ) {
                        Text("Normal", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { posEntryMode = PosEntryMode.CUSTOM },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isNormalSelected) PrimaryBlue else SlateBackground,
                            contentColor = if (!isNormalSelected) PureWhite else SlateTextPrimary
                        ),
                        border = if (!isNormalSelected) null else BorderStroke(1.dp, SlateBorder),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pos_mode_custom_button")
                    ) {
                        Text("Costum", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Body: Normal (Default Katalog Produk + Keranjang) vs Costum (Input Manual + Keranjang)
        Box(modifier = Modifier.weight(1f)) {
            if (posEntryMode == PosEntryMode.NORMAL) {
                NormalPosCatalogPanel(
                    products = products,
                    cart = cart,
                    activeDiscountMap = activeDiscountMap,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    isCadanganDepleted = isCadanganDepleted,
                    isDeviceLocked = isDeviceLocked,
                    onAddProduct = { viewModel.addToCart(it) },
                    onIncrementCart = { viewModel.incrementCartItem(it) },
                    onDecrementCart = { viewModel.decrementCartItem(it) },
                    onEditCartItem = { editingCartItem = it },
                    onDeleteCartItem = { viewModel.removeCartItem(it.productId) },
                    onSwitchToCustom = { posEntryMode = PosEntryMode.CUSTOM }
                )
            } else {
                CustomPosModePanel(
                    history = customItemsHistory,
                    cart = cart,
                    isCadanganDepleted = isCadanganDepleted,
                    isDeviceLocked = isDeviceLocked,
                    onAddCustom = { name, price, qty, unit ->
                        viewModel.addCustomProductToCart(name, price, qty, unit)
                    },
                    onIncrementCart = { viewModel.incrementCartItem(it) },
                    onDecrementCart = { viewModel.decrementCartItem(it) },
                    onEditCartItem = { editingCartItem = it },
                    onDeleteCartItem = { viewModel.removeCartItem(it.productId) }
                )
            }
        }

        // Frozen Bottom Bar
        Surface(
            color = PureWhite,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            color = PrimaryBlueContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = PrimaryBlue)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (totalDiscountSaved > 0L) {
                                    "$totalItems Item • Hemat ${Formatters.rupiah(totalDiscountSaved)}"
                                } else {
                                    "$totalItems Item dipilih"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (totalDiscountSaved > 0L) SuccessGreen else SlateTextSecondary,
                                fontWeight = if (totalDiscountSaved > 0L) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = Formatters.rupiah(totalPrice),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue,
                                modifier = Modifier.testTag("pos_total_price")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.weight(1.15f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showSplitItemDialog = true },
                            enabled = !isPurchaseBlocked,
                            modifier = Modifier
                                .weight(0.85f)
                                .height(46.dp)
                                .testTag("pos_split_pay_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, if (isPurchaseBlocked) SlateBorder else PrimaryBlue),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.Group,
                                contentDescription = "Bayar Terpisah",
                                tint = if (isPurchaseBlocked) SlateTextMuted else PrimaryBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Terpisah",
                                color = if (isPurchaseBlocked) SlateTextMuted else PrimaryBlue,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = onNavigateToCheckout,
                            enabled = totalItems > 0 && !isPurchaseBlocked,
                            modifier = Modifier
                                .weight(1.45f)
                                .height(54.dp)
                                .testTag("pos_beli_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Text(
                                text = "Beli",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showScannerDialog) {
        CameraBarcodeScannerDialog(
            onDismiss = { showScannerDialog = false },
            scannerSettings = scannerSettings,
            allowContinuous = true,
            onCodeDetected = { code ->
                viewModel.scanBarcodeAddToCart(code)
            }
        )
    }

    if (showSplitItemDialog) {
        SplitBillOrderDialog(
            initialCartItems = cart,
            products = products,
            activeDiscountMap = activeDiscountMap,
            storeSettings = storeSettings,
            isBusy = isBusy,
            onDismiss = { showSplitItemDialog = false },
            onConfirm = { input, custName, custPhone, custNote ->
                viewModel.checkoutRevampedSplitBill(
                    input = input,
                    customerName = custName,
                    customerPhone = custPhone,
                    customerNote = custNote
                ) { savedTrx ->
                    showSplitItemDialog = false
                    completedSplitReceipt = savedTrx
                }
            }
        )
    }

    editingCartItem?.let { target ->
        EditCartItemDialog(
            item = target,
            onDismiss = { editingCartItem = null },
            onSave = { newName, newPrice, newQty, newUnit ->
                viewModel.updateCartItem(
                    productId = target.productId,
                    name = newName,
                    price = newPrice,
                    qty = newQty,
                    unit = newUnit
                )
                editingCartItem = null
            }
        )
    }

    if (completedSplitReceipt != null) {
        ReceiptPreviewDialog(
            transaction = completedSplitReceipt!!,
            settings = storeSettings,
            onDismiss = { completedSplitReceipt = null },
            onPrintClick = { viewModel.printTransactionReceipt(completedSplitReceipt!!) }
        )
    }
}

@Composable
private fun NormalPosCatalogPanel(
    products: List<Product>,
    cart: List<CartItem>,
    activeDiscountMap: Map<String, ProductDiscount>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    isCadanganDepleted: Boolean,
    isDeviceLocked: Boolean,
    onAddProduct: (Product) -> Unit,
    onIncrementCart: (String) -> Unit,
    onDecrementCart: (String) -> Unit,
    onEditCartItem: (CartItem) -> Unit,
    onDeleteCartItem: (CartItem) -> Unit,
    onSwitchToCustom: () -> Unit
) {
    val categories = remember(products) {
        listOf("Semua") + products.mapNotNull { it.kategori.trim().takeIf(String::isNotBlank) }.distinct().sorted()
    }
    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        products.filter { p ->
            val matchCat = selectedCategory == "Semua" || p.kategori.equals(selectedCategory, ignoreCase = true)
            val matchQ = q.isBlank() ||
                p.namaProduk.contains(q, ignoreCase = true) ||
                p.kategori.contains(q, ignoreCase = true) ||
                p.kodeBarcode.contains(q, ignoreCase = true)
            matchCat && matchQ
        }
    }
    val cartMap = remember(cart) { cart.associateBy { it.productId } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("pos_normal_catalog_panel")
    ) {
        if (isDeviceLocked) {
            item {
                Surface(
                    color = DangerRedContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, DangerRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_device_locked_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = DangerRed)
                        Text(
                            text = CoinRuleHelper.DEVICE_LOCKED_MESSAGE,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DangerRed
                        )
                    }
                }
            }
        } else if (isCadanganDepleted) {
            item {
                Surface(
                    color = DangerRedContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, DangerRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_cadangan_depleted_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = DangerRed)
                        Text(
                            text = "Koin Cadangan Anda sudah habis (0). Isi koin atau beli Paket Unlimited di Pusat Coin agar dapat melanjutkan transaksi.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DangerRed
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text("Cari Produk / Barcode / Kategori") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pos_normal_search_input")
            )
        }

        if (categories.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories, key = { it }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onCategorySelected(cat) },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlueContainer,
                                selectedLabelColor = PrimaryBlue
                            ),
                            modifier = Modifier.testTag("pos_category_chip_$cat")
                        )
                    }
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (products.isEmpty()) "Belum ada produk di katalog." else "Produk tidak ditemukan.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SlateTextPrimary
                        )
                        Text(
                            text = "Tambahkan produk di menu Produk atau gunakan Mode Costum untuk input manual.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextSecondary
                        )
                        OutlinedButton(
                            onClick = onSwitchToCustom,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Gunakan Mode Costum", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(filteredProducts, key = { it.id }) { prod ->
                val discount = activeDiscountMap[prod.id]
                val finalPrice = discount?.applyToPrice(prod.hargaJual) ?: prod.hargaJual
                val cartItem = cartMap[prod.id]
                val outOfStock = !prod.isUnlimitedStock && prod.stok <= 0

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(
                        width = if (cartItem != null) 1.5.dp else 1.dp,
                        color = if (cartItem != null) PrimaryBlue else SlateBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_catalog_product_${prod.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !outOfStock && !isCadanganDepleted) {
                                onAddProduct(prod)
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = prod.namaProduk,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateTextPrimary,
                                    modifier = Modifier.weight(1f, fill = false),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (discount != null) {
                                    Surface(color = SuccessGreenContainer, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "Diskon",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = listOfNotNull(
                                    prod.kategori.takeIf { it.isNotBlank() },
                                    when {
                                        prod.isUnlimitedStock -> "Stok Unlimited"
                                        outOfStock -> "Stok Habis"
                                        else -> "Stok: ${prod.stok} ${prod.satuan}".trim()
                                    }
                                ).joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (outOfStock) DangerRed else SlateTextSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (discount != null && finalPrice < prod.hargaJual) {
                                    Text(
                                        text = Formatters.rupiah(prod.hargaJual),
                                        style = MaterialTheme.typography.labelSmall,
                                        textDecoration = TextDecoration.LineThrough,
                                        color = SlateTextMuted
                                    )
                                }
                                Text(
                                    text = Formatters.rupiah(finalPrice),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrimaryBlue
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        if (cartItem != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onDecrementCart(prod.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("pos_catalog_dec_${prod.id}")
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurangi ${prod.namaProduk}")
                                }
                                Text(
                                    text = cartItem.qty.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrimaryBlue,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(
                                    onClick = { onIncrementCart(prod.id) },
                                    enabled = !isCadanganDepleted,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("pos_catalog_inc_${prod.id}")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah ${prod.namaProduk}", tint = PrimaryBlue)
                                }
                            }
                        } else {
                            Button(
                                onClick = { onAddProduct(prod) },
                                enabled = !outOfStock && !isCadanganDepleted,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("pos_catalog_add_${prod.id}")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (outOfStock) "Habis" else "Tambah", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (cart.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, start = 2.dp, end = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Keranjang (${cart.size} item)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SlateTextPrimary
                    )
                    Text(
                        text = "Ketuk Ubah untuk menyesuaikan item",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateTextMuted
                    )
                }
            }

            items(cart, key = { "normal_cart_${it.productId}" }) { item ->
                val cleanUnit = item.satuan.trim()
                val unitSuffix = if (cleanUnit.isNotBlank()) " $cleanUnit" else ""
                val pricePerLabel = if (cleanUnit.isNotBlank()) {
                    "${Formatters.rupiah(item.hargaJual)}/$cleanUnit"
                } else {
                    Formatters.rupiah(item.hargaJual)
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.namaProduk,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateTextPrimary
                                )
                                Text(
                                    text = "${item.qty}$unitSuffix × $pricePerLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateTextSecondary
                                )
                            }
                            Text(
                                text = Formatters.rupiah(item.subtotal),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryBlue
                            )
                        }

                        HorizontalDivider(color = SlateBorder.copy(alpha = 0.65f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onDecrementCart(item.productId) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurangi Jumlah")
                                }
                                Text(
                                    text = "${item.qty}$unitSuffix",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                IconButton(
                                    onClick = { onIncrementCart(item.productId) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah Jumlah", tint = PrimaryBlue)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { onEditCartItem(item) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.6f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Ubah Item", tint = PrimaryBlue, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ubah", style = MaterialTheme.typography.labelMedium, color = PrimaryBlue)
                                }
                                IconButton(
                                    onClick = { onDeleteCartItem(item) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus Item", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomPosModePanel(
    history: List<com.example.domain.model.CustomItemHistory>,
    cart: List<CartItem>,
    isCadanganDepleted: Boolean,
    isDeviceLocked: Boolean,
    onAddCustom: (name: String, price: Long, qty: Int, unit: String) -> Unit,
    onIncrementCart: (String) -> Unit,
    onDecrementCart: (String) -> Unit,
    onEditCartItem: (CartItem) -> Unit,
    onDeleteCartItem: (CartItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }

    val parsedPrice = priceText.toLongOrNull() ?: 0L
    val parsedQty = (qtyText.toIntOrNull() ?: 0).coerceAtLeast(0)
    val isValid = name.trim().isNotEmpty() && parsedQty > 0 && priceText.isNotBlank() && parsedPrice >= 0L

    val suggestions = remember(history, name) {
        val q = name.trim()
        val list = if (q.isBlank()) history else history.filter {
            it.namaProduk.contains(q, ignoreCase = true)
        }
        list.take(8)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (isDeviceLocked) {
            item {
                Surface(
                    color = DangerRedContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, DangerRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_device_locked_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = DangerRed)
                        Text(
                            text = CoinRuleHelper.DEVICE_LOCKED_MESSAGE,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DangerRed
                        )
                    }
                }
            }
        } else if (isCadanganDepleted) {
            item {
                Surface(
                    color = DangerRedContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, DangerRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_cadangan_depleted_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = DangerRed)
                        Text(
                            text = "Koin Cadangan Anda sudah habis (0). Isi koin atau beli Paket Unlimited di Pusat Coin agar dapat melanjutkan transaksi.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DangerRed
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Mode Kasir Custom",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Text(
                        text = "Tambahkan produk atau jasa manual ke keranjang. Jumlah & satuan dapat diisi sesuai kebutuhan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Produk / Jasa *") },
                        placeholder = { Text("Misal: Jasa Kirim / Kopi Susu / Custom Order") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_custom_mode_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (suggestions.isNotEmpty()) {
                        Text(
                            text = "Saran Riwayat Custom (Ketuk untuk isi otomatis):",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = SlateTextSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(suggestions, key = { it.id }) { item ->
                                FilterChip(
                                    selected = name.equals(item.namaProduk, ignoreCase = true),
                                    onClick = {
                                        name = item.namaProduk
                                        unit = item.satuan
                                        priceText = item.hargaTerakhir.toString()
                                    },
                                    label = {
                                        val unitSuffix = item.satuan.trim().takeIf { it.isNotEmpty() }?.let { "/$it" } ?: ""
                                        Text("${item.namaProduk} (${Formatters.rupiah(item.hargaTerakhir)}$unitSuffix)")
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryBlueContainer,
                                        selectedLabelColor = PrimaryBlue
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = qtyText,
                            onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Jumlah *") },
                            placeholder = { Text("Contoh: 1") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pos_custom_mode_qty_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Satuan") },
                            placeholder = { Text("Opsional (pcs/kg/dll)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pos_custom_mode_unit_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Harga Satuan (Rp) *") },
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_custom_mode_price_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (parsedQty > 0 && priceText.isNotBlank()) {
                        Text(
                            text = "Subtotal: ${Formatters.rupiah(parsedPrice * parsedQty)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }

                    Button(
                        onClick = {
                            onAddCustom(name, parsedPrice, parsedQty, unit)
                            name = ""
                            priceText = ""
                            qtyText = ""
                            unit = ""
                        },
                        enabled = isValid,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pos_custom_mode_add_button")
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Tambah ke Keranjang", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Daftar Keranjang Langsung Di Bawah Tombol "Tambah ke Keranjang" (Bisa Diubah / Dihapus)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 2.dp, end = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Keranjang (${cart.size} item)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SlateTextPrimary
                )
                if (cart.isNotEmpty()) {
                    Text(
                        text = "Ketuk Edit untuk ubah nama, qty, satuan & harga",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateTextMuted
                    )
                }
            }
        }

        if (cart.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_custom_empty_cart_card")
                ) {
                    Text(
                        text = "Belum ada item di keranjang. Tambahkan produk di atas untuk mulai transaksi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(cart, key = { it.productId }) { item ->
                val cleanUnit = item.satuan.trim()
                val unitSuffix = if (cleanUnit.isNotBlank()) " $cleanUnit" else ""
                val pricePerLabel = if (cleanUnit.isNotBlank()) {
                    "${Formatters.rupiah(item.hargaJual)}/$cleanUnit"
                } else {
                    Formatters.rupiah(item.hargaJual)
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_cart_item_${item.productId}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.namaProduk,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateTextPrimary
                                )
                                Text(
                                    text = "${item.qty}$unitSuffix × $pricePerLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateTextSecondary
                                )
                            }
                            Text(
                                text = Formatters.rupiah(item.subtotal),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryBlue
                            )
                        }

                        HorizontalDivider(color = SlateBorder.copy(alpha = 0.65f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onDecrementCart(item.productId) },
                                    modifier = Modifier.size(40.dp).testTag("pos_cart_dec_${item.productId}")
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurangi Jumlah")
                                }
                                Text(
                                    text = "${item.qty}$unitSuffix",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                IconButton(
                                    onClick = { onIncrementCart(item.productId) },
                                    modifier = Modifier.size(40.dp).testTag("pos_cart_inc_${item.productId}")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah Jumlah", tint = PrimaryBlue)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { onEditCartItem(item) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.6f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(36.dp).testTag("pos_cart_edit_${item.productId}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Ubah Item", tint = PrimaryBlue, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ubah", style = MaterialTheme.typography.labelMedium, color = PrimaryBlue)
                                }
                                IconButton(
                                    onClick = { onDeleteCartItem(item) },
                                    modifier = Modifier.size(36.dp).testTag("pos_cart_delete_${item.productId}")
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus Item", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditCartItemDialog(
    item: CartItem,
    onDismiss: () -> Unit,
    onSave: (name: String, price: Long, qty: Int, unit: String) -> Unit
) {
    var name by remember(item) { mutableStateOf(item.namaProduk) }
    var priceText by remember(item) { mutableStateOf(item.hargaJual.toString()) }
    var qtyText by remember(item) { mutableStateOf(item.qty.toString()) }
    var unit by remember(item) { mutableStateOf(item.satuan) }

    val parsedPrice = priceText.toLongOrNull() ?: 0L
    val parsedQty = qtyText.toIntOrNull() ?: 0
    val isValid = name.trim().isNotBlank() && parsedQty > 0 && priceText.isNotBlank() && parsedPrice >= 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Edit, contentDescription = null, tint = PrimaryBlue) },
        title = { Text("Ubah Item Keranjang") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk / Jasa *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pos_edit_cart_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Jumlah *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("pos_edit_cart_qty_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Satuan") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("pos_edit_cart_unit_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga Satuan (Rp) *") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pos_edit_cart_price_input"),
                    shape = RoundedCornerShape(12.dp)
                )
                if (parsedQty > 0 && priceText.isNotBlank()) {
                    Text(
                        text = "Subtotal Baru: ${Formatters.rupiah(parsedPrice * parsedQty)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), parsedPrice, parsedQty, unit.trim()) },
                enabled = isValid,
                modifier = Modifier.testTag("pos_edit_cart_save_button")
            ) {
                Text("Simpan Perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
