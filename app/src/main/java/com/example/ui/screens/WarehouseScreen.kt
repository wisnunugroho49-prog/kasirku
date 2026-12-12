package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.OpnameDraftEntry
import com.example.domain.model.Product
import com.example.domain.model.StockMovement
import com.example.domain.model.StockOpnameRecord
import com.example.domain.model.Supplier
import com.example.domain.model.WarehouseSummary
import com.example.ui.components.CameraBarcodeScannerDialog
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.ReportExcelActionBar
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.viewmodel.KasirViewModel
import com.example.util.ExcelManager
import com.example.util.Formatters
import com.example.util.PdfExporter
import com.example.util.ReportExcelCodec
import com.example.util.ReportExcelType

private enum class WarehouseTab(val label: String) {
    RINGKASAN("Ringkasan"),
    BARANG_MASUK("Barang Masuk"),
    STOK_KELUAR("Stok Keluar"),
    STOCK_OPNAME("Stock Opname"),
    SUPPLIER("Supplier"),
    KARTU_STOK("Kartu Stok")
}

private val OUTBOUND_REASONS = listOf(
    "Rusak / Cacat",
    "Kedaluwarsa",
    "Hilang / Susut",
    "Pemakaian Internal",
    "Retur Supplier",
    "Koreksi Stok"
)

@Composable
fun WarehouseScreen(viewModel: KasirViewModel) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsStateWithLifecycle()
    val suppliers by viewModel.suppliers.collectAsStateWithLifecycle()
    val movements by viewModel.stockMovements.collectAsStateWithLifecycle()
    val opnames by viewModel.stockOpnames.collectAsStateWithLifecycle()
    val summary by viewModel.warehouseSummary.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(WarehouseTab.RINGKASAN) }
    var preselectedInboundProductId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .navigationBarsPadding()
    ) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            ScrollableTabRow(
                selectedTabIndex = WarehouseTab.entries.indexOf(activeTab),
                containerColor = PureWhite,
                contentColor = PrimaryBlue,
                edgePadding = 12.dp
            ) {
                WarehouseTab.entries.forEach { tab ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        text = {
                            Text(
                                text = tab.label,
                                fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("warehouse_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                WarehouseTab.RINGKASAN -> WarehouseOverviewTab(
                    viewModel = viewModel,
                    storeName = storeSettings.namaWarung,
                    summary = summary,
                    products = products,
                    onQuickRestock = { prod ->
                        preselectedInboundProductId = prod.id
                        activeTab = WarehouseTab.BARANG_MASUK
                    },
                    onExportPdf = {
                        viewModel.runExportWithCoinCharge(
                            refCode = "PDF-GUDANG-${System.currentTimeMillis()}",
                            exportLabel = "Ekspor PDF Gudang"
                        ) {
                            val file = PdfExporter.exportWarehouseReportPdf(
                                context = context,
                                storeName = storeSettings.namaWarung,
                                summary = summary,
                                products = products,
                                movements = movements
                            )
                            PdfExporter.shareOrOpenFile(
                                context, file, "application/pdf", "Laporan Gudang PDF"
                            )
                        }
                    }
                )

                WarehouseTab.BARANG_MASUK -> WarehouseInboundTab(
                    products = products,
                    suppliers = suppliers,
                    preselectedProductId = preselectedInboundProductId,
                    onConsumePreselected = { preselectedInboundProductId = null },
                    onSubmitInbound = { product, qty, hargaBeli, supplier, noRef, catatan, catatKas, metodeKas, onDone ->
                        viewModel.submitStockInbound(
                            product = product,
                            qtyMasuk = qty,
                            hargaBeliBaru = hargaBeli,
                            supplier = supplier,
                            noReferensi = noRef,
                            catatan = catatan,
                            catatKasKeluar = catatKas,
                            metodeKas = metodeKas,
                            onDone = onDone
                        )
                    }
                )

                WarehouseTab.STOK_KELUAR -> WarehouseOutboundTab(
                    products = products,
                    onSubmitOutbound = { product, qty, alasan, catatan, onDone ->
                        viewModel.submitStockOutbound(
                            product = product,
                            qtyKeluar = qty,
                            alasan = alasan,
                            catatan = catatan,
                            onDone = onDone
                        )
                    }
                )

                WarehouseTab.STOCK_OPNAME -> WarehouseOpnameTab(
                    products = products,
                    opnames = opnames,
                    onSubmitOpname = { entries, catatanUmum, onDone ->
                        viewModel.submitStockOpname(entries, catatanUmum, onDone)
                    }
                )

                WarehouseTab.SUPPLIER -> WarehouseSupplierTab(
                    suppliers = suppliers,
                    onSaveSupplier = { id, nama, kontak, telp, alamat, kategori, catatan, onDone ->
                        viewModel.saveSupplier(id, nama, kontak, telp, alamat, kategori, catatan, onDone)
                    },
                    onDeleteSupplier = { viewModel.deleteSupplier(it) }
                )

                WarehouseTab.KARTU_STOK -> WarehouseStockCardTab(movements = movements)
            }
        }
    }
}

@Composable
private fun WarehouseOverviewTab(
    viewModel: KasirViewModel,
    storeName: String,
    summary: WarehouseSummary,
    products: List<Product>,
    onQuickRestock: (Product) -> Unit,
    onExportPdf: () -> Unit
) {
    val alertProducts = remember(products) {
        products.filter { !it.isUnlimitedStock && it.stok <= 5 }.sortedBy { it.stok }
    }
    val categoryBreakdowns = remember(products) {
        products.groupBy { it.kategori.ifBlank { "Umum" } }
            .map { (cat, list) ->
                val units = list.sumOf { it.stok.coerceAtLeast(0) }
                val valueModal = list.sumOf { it.hargaBeli * it.stok.coerceAtLeast(0) }
                Triple(cat, list.size to units, valueModal)
            }
            .sortedByDescending { it.third }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WarehouseKpiCard(
                    label = "Total SKU & Unit",
                    value = "${summary.totalSku} SKU",
                    subvalue = "${Formatters.number(summary.totalUnit.toLong())} unit stok",
                    accentColor = PrimaryBlue,
                    modifier = Modifier.weight(1f)
                )
                WarehouseKpiCard(
                    label = "Stok Kritis (<= 5)",
                    value = "${summary.outOfStockCount + summary.lowStockCount} SKU",
                    subvalue = "${summary.outOfStockCount} habis • ${summary.lowStockCount} menipis",
                    accentColor = if (summary.outOfStockCount > 0) DangerRed else WarningAmber,
                    modifier = Modifier.weight(1f)
                )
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Valuasi Aset Gudang",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SlateTextPrimary
                    )
                    MetricRow("Nilai Aset Modal (HPP)", Formatters.rupiah(summary.totalAssetModal), PrimaryBlue)
                    MetricRow("Potensi Nilai Jual", Formatters.rupiah(summary.totalAssetJual), SlateTextPrimary)
                    HorizontalDivider(color = SlateBorder)
                    MetricRow("Estimasi Potensi Laba", Formatters.rupiah(summary.potentialProfit), SuccessGreen)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("warehouse_export_pdf_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export PDF Gudang", maxLines = 1)
                }
                ReportExcelActionBar(
                    reportType = ReportExcelType.GUDANG,
                    viewModel = viewModel,
                    onBuildExportRows = {
                        ReportExcelCodec.buildWarehouseProductsExportRows(
                            products = products,
                            storeName = storeName
                        )
                    }
                )
            }
        }

        item {
            Text(
                text = "Peringatan Stok Habis & Menipis (${alertProducts.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SlateTextPrimary
            )
        }

        if (alertProducts.isEmpty()) {
            item {
                Surface(
                    color = SuccessGreenContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Semua produk memiliki stok aman (> 5 unit).",
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(alertProducts, key = { "alert_${it.id}" }) { prod ->
                val isEmpty = prod.stok <= 0
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, if (isEmpty) DangerRed.copy(alpha = 0.5f) else WarningAmber.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProductThumbnail(
                            fotoUrl = prod.fotoUrl,
                            name = prod.namaProduk,
                            modifier = Modifier.size(44.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.namaProduk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${prod.kategori} • Sisa: ${prod.stok} ${prod.satuan}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isEmpty) DangerRed else WarningAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(
                            onClick = { onQuickRestock(prod) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PrimaryBlue),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("Restok", color = PrimaryBlue, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (categoryBreakdowns.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Valuasi per Kategori",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SlateTextPrimary
                )
            }
            items(categoryBreakdowns, key = { "cat_${it.first}" }) { (cat, counts, assetModal) ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(cat, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${counts.first} SKU • ${counts.second} unit",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                        }
                        Text(
                            text = Formatters.rupiah(assetModal),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WarehouseInboundTab(
    products: List<Product>,
    suppliers: List<Supplier>,
    preselectedProductId: String?,
    onConsumePreselected: () -> Unit,
    onSubmitInbound: (
        product: Product,
        qty: Int,
        hargaBeliBaru: Long?,
        supplier: Supplier?,
        noReferensi: String,
        catatan: String,
        catatKasKeluar: Boolean,
        metodeKas: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var selectedProductId by remember(products, preselectedProductId) {
        val initial = preselectedProductId?.takeIf { id -> products.any { it.id == id } }
            ?: products.firstOrNull()?.id
        if (preselectedProductId != null) onConsumePreselected()
        mutableStateOf(initial)
    }
    val selectedProduct = remember(products, selectedProductId) {
        products.firstOrNull { it.id == selectedProductId }
    }

    var selectedSupplierId by remember { mutableStateOf<String?>(null) }
    val selectedSupplier = remember(suppliers, selectedSupplierId) {
        suppliers.firstOrNull { it.id == selectedSupplierId }
    }

    var qtyText by remember { mutableStateOf("") }
    var hargaBeliText by remember(selectedProductId) {
        mutableStateOf(selectedProduct?.hargaBeli?.toString().orEmpty())
    }
    var noReferensi by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var catatKasKeluar by remember { mutableStateOf(true) }
    var metodeKas by remember { mutableStateOf("Tunai") }
    var showScanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = SuccessGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Catat Barang Masuk (Restok)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                ProductSelectorField(
                    products = products,
                    selectedProduct = selectedProduct,
                    onSelect = {
                        selectedProductId = it.id
                        hargaBeliText = it.hargaBeli.toString()
                    },
                    onOpenScanner = { showScanner = true }
                )

                SupplierSelectorField(
                    suppliers = suppliers,
                    selectedSupplier = selectedSupplier,
                    onSelect = { selectedSupplierId = it?.id }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { c -> c.isDigit() } },
                        label = { Text("Qty Masuk *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("warehouse_inbound_qty_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = hargaBeliText,
                        onValueChange = { hargaBeliText = it.filter { c -> c.isDigit() } },
                        label = { Text("HPP / Harga Beli") },
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("warehouse_inbound_hpp_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = noReferensi,
                    onValueChange = { noReferensi = it },
                    label = { Text("No. Faktur / PO (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan Gudang") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                HorizontalDivider(color = SlateBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Catat sebagai Kas Keluar", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Otomatis memotong saldo kas sebesar Qty x HPP",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextSecondary
                        )
                    }
                    Switch(checked = catatKasKeluar, onCheckedChange = { catatKasKeluar = it })
                }

                if (catatKasKeluar) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tunai", "Non-Tunai").forEach { m ->
                            FilterChip(
                                selected = metodeKas == m,
                                onClick = { metodeKas = m },
                                label = { Text(m) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryBlueContainer,
                                    selectedLabelColor = PrimaryBlue
                                )
                            )
                        }
                    }
                }

                val qtyInt = qtyText.toIntOrNull() ?: 0
                val hppLong = hargaBeliText.toLongOrNull() ?: selectedProduct?.hargaBeli ?: 0L
                val isSelectedUnlimited = selectedProduct?.isUnlimitedStock == true
                if (isSelectedUnlimited) {
                    Surface(
                        color = WarningAmberContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Produk ini menggunakan Stok Tak Terbatas sehingga tidak perlu pencatatan barang masuk.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (qtyInt > 0 && selectedProduct != null) {
                    Text(
                        text = "Total Nilai Pembelian: ${Formatters.rupiah(qtyInt * hppLong)} • Stok menjadi ${selectedProduct.stok + qtyInt} ${selectedProduct.satuan}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SuccessGreen
                    )
                }

                Button(
                    onClick = {
                        val prod = selectedProduct ?: return@Button
                        onSubmitInbound(
                            prod,
                            qtyInt,
                            hargaBeliText.toLongOrNull(),
                            selectedSupplier,
                            noReferensi,
                            catatan,
                            catatKasKeluar,
                            metodeKas
                        ) {
                            qtyText = ""
                            noReferensi = ""
                            catatan = ""
                        }
                    },
                    enabled = selectedProduct != null && !selectedProduct.isUnlimitedStock && qtyInt > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("warehouse_inbound_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text("Simpan Barang Masuk", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showScanner) {
        CameraBarcodeScannerDialog(
            onDismiss = { showScanner = false },
            onCodeDetected = { code ->
                showScanner = false
                val match = products.firstOrNull {
                    it.kodeBarcode.equals(code, true) || it.id.equals(code, true)
                }
                if (match != null) {
                    selectedProductId = match.id
                    hargaBeliText = match.hargaBeli.toString()
                }
            }
        )
    }
}

@Composable
private fun WarehouseOutboundTab(
    products: List<Product>,
    onSubmitOutbound: (
        product: Product,
        qtyKeluar: Int,
        alasan: String,
        catatan: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var selectedProductId by remember(products) { mutableStateOf(products.firstOrNull()?.id) }
    val selectedProduct = remember(products, selectedProductId) {
        products.firstOrNull { it.id == selectedProductId }
    }
    var selectedReason by remember { mutableStateOf(OUTBOUND_REASONS.first()) }
    var qtyText by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var showScanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = DangerRed)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Catat Stok Keluar / Koreksi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                ProductSelectorField(
                    products = products,
                    selectedProduct = selectedProduct,
                    onSelect = { selectedProductId = it.id },
                    onOpenScanner = { showScanner = true }
                )

                Text("Alasan Pengeluaran Stok", style = MaterialTheme.typography.labelLarge, color = SlateTextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OUTBOUND_REASONS.forEach { reason ->
                        FilterChip(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            label = { Text(reason) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DangerRedContainer,
                                selectedLabelColor = DangerRed
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { c -> c.isDigit() } },
                    label = { Text("Jumlah Stok Keluar *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warehouse_outbound_qty_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan Detail (Opsional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                val qtyInt = qtyText.toIntOrNull() ?: 0
                val isSelectedUnlimited = selectedProduct?.isUnlimitedStock == true
                if (isSelectedUnlimited) {
                    Surface(
                        color = WarningAmberContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Produk ini menggunakan Stok Tak Terbatas sehingga stok keluar tidak dihitung.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (qtyInt > 0 && selectedProduct != null) {
                    val after = (selectedProduct.stok - qtyInt).coerceAtLeast(0)
                    Text(
                        text = "Stok setelah pengurangan: $after ${selectedProduct.satuan} (Sebelumnya ${selectedProduct.stok})",
                        style = MaterialTheme.typography.labelMedium,
                        color = DangerRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        val prod = selectedProduct ?: return@Button
                        onSubmitOutbound(prod, qtyInt, selectedReason, catatan) {
                            qtyText = ""
                            catatan = ""
                        }
                    },
                    enabled = selectedProduct != null && !selectedProduct.isUnlimitedStock && qtyInt > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("warehouse_outbound_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Simpan Stok Keluar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showScanner) {
        CameraBarcodeScannerDialog(
            onDismiss = { showScanner = false },
            onCodeDetected = { code ->
                showScanner = false
                products.firstOrNull {
                    it.kodeBarcode.equals(code, true) || it.id.equals(code, true)
                }?.let { selectedProductId = it.id }
            }
        )
    }
}

@Composable
private fun WarehouseOpnameTab(
    products: List<Product>,
    opnames: List<StockOpnameRecord>,
    onSubmitOpname: (entries: List<OpnameDraftEntry>, catatanUmum: String, onDone: () -> Unit) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var catatanUmum by remember { mutableStateOf("") }
    var showScanner by remember { mutableStateOf(false) }
    val physicalCounts = remember { mutableStateMapOf<String, String>() }

    val opnameProducts = remember(products) {
        products.filter { !it.isUnlimitedStock }
    }

    val filteredProducts = remember(opnameProducts, searchQuery) {
        if (searchQuery.isBlank()) opnameProducts
        else opnameProducts.filter {
            it.namaProduk.contains(searchQuery, true) ||
                it.kodeBarcode.contains(searchQuery, true) ||
                it.kategori.contains(searchQuery, true)
        }
    }

    val entries = remember(opnameProducts, physicalCounts.toMap()) {
        opnameProducts.mapNotNull { prod ->
            val raw = physicalCounts[prod.id] ?: return@mapNotNull null
            val fisik = raw.toIntOrNull() ?: return@mapNotNull null
            OpnameDraftEntry(product = prod, stokFisik = fisik)
        }
    }
    val totalSelisihNilai = remember(entries) {
        entries.sumOf { (it.stokFisik - it.product.stok) * it.product.hargaBeli }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FactCheck, contentDescription = null, tint = PrimaryBlue)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Stock Opname Fisik",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari SKU / barcode...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedButton(
                            onClick = { showScanner = true },
                            modifier = Modifier.height(54.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Barcode Opname")
                        }
                    }

                    OutlinedTextField(
                        value = catatanUmum,
                        onValueChange = { catatanUmum = it },
                        label = { Text("Catatan Sesi Opname (Opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${entries.size} SKU diisi • Selisih nilai: ${Formatters.rupiah(totalSelisihNilai)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (totalSelisihNilai < 0) DangerRed else PrimaryBlue
                        )
                        Button(
                            onClick = {
                                onSubmitOpname(entries, catatanUmum) {
                                    physicalCounts.clear()
                                    catatanUmum = ""
                                }
                            },
                            enabled = entries.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("warehouse_opname_submit_button")
                        ) {
                            Text("Simpan Opname")
                        }
                    }
                }
            }
        }

        items(filteredProducts, key = { "op_${it.id}" }) { prod ->
            val rawInput = physicalCounts[prod.id].orEmpty()
            val fisikInt = rawInput.toIntOrNull()
            val diff = fisikInt?.minus(prod.stok)

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prod.namaProduk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Sistem: ${prod.stok} ${prod.satuan} • HPP ${Formatters.rupiah(prod.hargaBeli)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextSecondary
                        )
                        if (diff != null) {
                            val diffColor = when {
                                diff == 0 -> SuccessGreen
                                diff > 0 -> PrimaryBlue
                                else -> DangerRed
                            }
                            Text(
                                text = "Selisih: ${if (diff > 0) "+$diff" else "$diff"} (${Formatters.rupiah(diff * prod.hargaBeli)})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = diffColor
                            )
                        }
                    }

                    OutlinedTextField(
                        value = rawInput,
                        onValueChange = { physicalCounts[prod.id] = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Fisik") },
                        placeholder = { Text(prod.stok.toString()) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(96.dp),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        if (opnames.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Riwayat Stock Opname (${opnames.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(opnames.take(30), key = { "oph_${it.id}" }) { rec ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.namaProduk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${rec.tanggal} ${rec.waktu} • Sistem ${rec.stokSistem} -> Fisik ${rec.stokFisik} • ${rec.petugas}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                            if (rec.catatan.isNotBlank()) {
                                Text(rec.catatan, style = MaterialTheme.typography.labelSmall, color = SlateTextMuted)
                            }
                        }
                        val sign = if (rec.selisih > 0) "+${rec.selisih}" else "${rec.selisih}"
                        Text(
                            text = sign,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                rec.selisih == 0 -> SuccessGreen
                                rec.selisih > 0 -> PrimaryBlue
                                else -> DangerRed
                            }
                        )
                    }
                }
            }
        }
    }

    if (showScanner) {
        CameraBarcodeScannerDialog(
            onDismiss = { showScanner = false },
            onCodeDetected = { code ->
                showScanner = false
                searchQuery = code
            }
        )
    }
}

@Composable
private fun WarehouseSupplierTab(
    suppliers: List<Supplier>,
    onSaveSupplier: (
        existingId: String?,
        nama: String,
        kontak: String,
        noTelepon: String,
        alamat: String,
        kategoriPasokan: String,
        catatan: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteSupplier: (Supplier) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var editingSupplier by remember { mutableStateOf<Supplier?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deletingSupplier by remember { mutableStateOf<Supplier?>(null) }

    val filtered = remember(suppliers, searchQuery) {
        if (searchQuery.isBlank()) suppliers
        else suppliers.filter {
            it.nama.contains(searchQuery, true) ||
                it.kategoriPasokan.contains(searchQuery, true) ||
                it.kontak.contains(searchQuery, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = PureWhite, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari supplier...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("warehouse_add_supplier_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Supplier")
                    Spacer(Modifier.width(4.dp))
                    Text("Supplier")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = SlateTextMuted, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Belum ada data supplier.", color = SlateTextSecondary)
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { sup ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(sup.nama, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (sup.kategoriPasokan.isNotBlank()) {
                                        Surface(color = PrimaryBlueContainer, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = sup.kategoriPasokan,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PrimaryBlue,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                val contactLine = listOfNotNull(
                                    sup.kontak.takeIf(String::isNotBlank),
                                    sup.noTelepon.takeIf(String::isNotBlank)
                                ).joinToString(" • ")
                                if (contactLine.isNotBlank()) {
                                    Text(contactLine, style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                                }
                                if (sup.alamat.isNotBlank()) {
                                    Text(sup.alamat, style = MaterialTheme.typography.bodySmall, color = SlateTextMuted)
                                }
                            }
                            IconButton(onClick = { editingSupplier = sup }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Supplier", tint = PrimaryBlue)
                            }
                            IconButton(onClick = { deletingSupplier = sup }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus Supplier", tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingSupplier != null) {
        val current = editingSupplier
        var nama by remember(current) { mutableStateOf(current?.nama.orEmpty()) }
        var kontak by remember(current) { mutableStateOf(current?.kontak.orEmpty()) }
        var telp by remember(current) { mutableStateOf(current?.noTelepon.orEmpty()) }
        var alamat by remember(current) { mutableStateOf(current?.alamat.orEmpty()) }
        var kategori by remember(current) { mutableStateOf(current?.kategoriPasokan.orEmpty()) }
        var catatan by remember(current) { mutableStateOf(current?.catatan.orEmpty()) }

        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                editingSupplier = null
            },
            title = { Text(if (current == null) "Tambah Supplier" else "Edit Supplier") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Perusahaan / Supplier *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("supplier_name_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = kontak,
                        onValueChange = { kontak = it },
                        label = { Text("Nama Sales / PIC") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = telp,
                        onValueChange = { telp = it },
                        label = { Text("No. Telepon / WA") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = kategori,
                        onValueChange = { kategori = it },
                        label = { Text("Kategori Pasokan (mis. Sembako)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = alamat,
                        onValueChange = { alamat = it },
                        label = { Text("Alamat") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("Catatan") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSupplier(current?.id, nama, kontak, telp, alamat, kategori, catatan) {
                            showCreateDialog = false
                            editingSupplier = null
                        }
                    },
                    modifier = Modifier.testTag("supplier_save_button")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        editingSupplier = null
                    }
                ) { Text("Batal") }
            }
        )
    }

    if (deletingSupplier != null) {
        val sup = deletingSupplier!!
        AlertDialog(
            onDismissRequest = { deletingSupplier = null },
            title = { Text("Hapus Supplier?") },
            text = { Text("Supplier '${sup.nama}' akan dihapus dari daftar gudang.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSupplier(sup)
                        deletingSupplier = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deletingSupplier = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun WarehouseStockCardTab(movements: List<StockMovement>) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("Semua") }
    val types = listOf("Semua", "MASUK", "KELUAR", "PENJUALAN", "OPNAME")

    val filtered = remember(movements, query, typeFilter) {
        movements.filter { m ->
            val matchType = typeFilter == "Semua" || m.jenis.equals(typeFilter, true)
            val matchQuery = query.isBlank() ||
                m.namaProduk.contains(query, true) ||
                m.catatan.contains(query, true) ||
                m.supplierNama.contains(query, true) ||
                m.noReferensi.contains(query, true)
            matchType && matchQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = PureWhite, shadowElevation = 1.dp) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari produk, supplier, ref, atau catatan...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    types.forEach { t ->
                        FilterChip(
                            selected = typeFilter == t,
                            onClick = { typeFilter = t },
                            label = { Text(t) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlueContainer,
                                selectedLabelColor = PrimaryBlue
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = SlateTextMuted, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Belum ada riwayat kartu stok.", color = SlateTextSecondary)
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { m ->
                    val isPositive = m.qtyPerubahan > 0
                    val badgeBg = when {
                        m.jenis.equals("MASUK", true) -> SuccessGreenContainer
                        m.jenis.equals("OPNAME", true) -> PrimaryBlueContainer
                        else -> DangerRedContainer
                    }
                    val badgeFg = when {
                        m.jenis.equals("MASUK", true) -> SuccessGreen
                        m.jenis.equals("OPNAME", true) -> PrimaryBlue
                        else -> DangerRed
                    }
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = m.jenis,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeFg,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = m.namaProduk,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (isPositive) "+${m.qtyPerubahan}" else "${m.qtyPerubahan}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPositive) SuccessGreen else DangerRed
                                )
                            }
                            Text(
                                text = "Stok: ${m.stokSebelum} -> ${m.stokSesudah} • ${m.tanggal} ${m.waktu} • ${m.petugas}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                            val extra = listOfNotNull(
                                m.supplierNama.takeIf(String::isNotBlank)?.let { "Supplier: $it" },
                                m.noReferensi.takeIf(String::isNotBlank)?.let { "Ref: $it" },
                                m.catatan.takeIf(String::isNotBlank)
                            ).joinToString(" • ")
                            if (extra.isNotBlank()) {
                                Text(extra, style = MaterialTheme.typography.labelSmall, color = SlateTextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WarehouseKpiCard(
    label: String,
    value: String,
    subvalue: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accentColor)
            Text(subvalue, style = MaterialTheme.typography.labelSmall, color = SlateTextMuted)
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SlateTextSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
private fun ProductSelectorField(
    products: List<Product>,
    selectedProduct: Product?,
    onSelect: (Product) -> Unit,
    onOpenScanner: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Surface(
                color = SlateBackground,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = products.isNotEmpty()) { expanded = true }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Produk", style = MaterialTheme.typography.labelSmall, color = SlateTextMuted)
                        Text(
                            text = selectedProduct?.let { "${it.namaProduk} (Stok: ${it.displayStock()})" }
                                ?: "Belum ada produk",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Default.Inventory, contentDescription = null, tint = PrimaryBlue)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                products.forEach { prod ->
                    DropdownMenuItem(
                        text = { Text("${prod.namaProduk} (${prod.displayStock()})") },
                        onClick = {
                            onSelect(prod)
                            expanded = false
                        }
                    )
                }
            }
        }
        OutlinedButton(
            onClick = onOpenScanner,
            modifier = Modifier.height(54.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Barcode Produk")
        }
    }
}

@Composable
private fun SupplierSelectorField(
    suppliers: List<Supplier>,
    selectedSupplier: Supplier?,
    onSelect: (Supplier?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = SlateBackground,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Supplier (Opsional)", style = MaterialTheme.typography.labelSmall, color = SlateTextMuted)
                    Text(
                        text = selectedSupplier?.nama ?: "Tanpa Supplier / Pembelian Umum",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = SlateTextSecondary)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Tanpa Supplier") },
                onClick = {
                    onSelect(null)
                    expanded = false
                }
            )
            suppliers.forEach { sup ->
                DropdownMenuItem(
                    text = { Text(sup.nama) },
                    onClick = {
                        onSelect(sup)
                        expanded = false
                    }
                )
            }
        }
    }
}
