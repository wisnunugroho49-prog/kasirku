package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.TransactionRecord
import com.example.ui.components.CashFlowBottomSheet
import com.example.ui.components.ReceiptPreviewDialog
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
import com.example.util.Formatters
import com.example.util.MonthlyOmzetExportRow
import com.example.util.ReportExcelCodec
import com.example.util.ReportExcelType
import com.example.util.SoldProductExportRow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LaporanSectionOrange = Color(0xFFE65100)
private val LaporanCanvasBg = Color(0xFFF5F6FA)

enum class LaporanSubPage(val title: String) {
    MENU("Laporan"),
    TRANSAKSI_PENJUALAN("Transaksi Penjualan"),
    OMZET_PER_BULAN("Omzet Per Bulan"),
    PRODUK_TERLARIS("Produk Terlaris"),
    PENJUALAN_TERBESAR("Penjualan Terbesar"),
    PRODUK_TERJUAL("Produk Terjual"),
    TRANSAKSI_PELANGGAN("Transaksi Pelanggan"),
    GUDANG("Gudang"),
    RIWAYAT_STOK("Riwayat Stok"),
    MASA_BERLAKU("Masa Berlaku Produk"),
    ARUS_KAS("Arus Kas"),
    RIWAYAT_TUTUP_KASIR("Riwayat Tutup Kasir"),
    LAPORAN_TOTAL("Laporan Total")
}

private data class LaporanMenuItem(
    val subPage: LaporanSubPage,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

@Composable
fun LaporanHubScreen(
    viewModel: KasirViewModel,
    requestedSubPage: LaporanSubPage = LaporanSubPage.MENU,
    navigationNonce: Int = 0,
    onSubPageChange: (LaporanSubPage) -> Unit = {}
) {
    var currentSubPage by remember { mutableStateOf(requestedSubPage) }

    LaunchedEffect(requestedSubPage, navigationNonce) {
        currentSubPage = requestedSubPage
    }

    fun navigateTo(sub: LaporanSubPage) {
        currentSubPage = sub
        onSubPageChange(sub)
    }

    BackHandler(enabled = currentSubPage != LaporanSubPage.MENU) {
        navigateTo(LaporanSubPage.MENU)
    }

    if (currentSubPage == LaporanSubPage.MENU) {
        val penjualanItems = remember {
            listOf(
                LaporanMenuItem(
                    LaporanSubPage.TRANSAKSI_PENJUALAN,
                    "Transaksi Penjualan",
                    "Ringkasan transaksi, omzet, profit, dan piutang.",
                    Icons.Default.ReceiptLong
                ),
                LaporanMenuItem(
                    LaporanSubPage.OMZET_PER_BULAN,
                    "Omzet Per Bulan",
                    "Lihat perkembangan omzet dari bulan ke bulan.",
                    Icons.Default.CalendarMonth
                ),
                LaporanMenuItem(
                    LaporanSubPage.PRODUK_TERLARIS,
                    "Produk Terlaris",
                    "Lihat produk yang paling banyak terjual.",
                    Icons.Default.TrendingUp
                ),
                LaporanMenuItem(
                    LaporanSubPage.PENJUALAN_TERBESAR,
                    "Penjualan Terbesar",
                    "Lihat transaksi dengan nilai penjualan terbesar.",
                    Icons.Default.EmojiEvents
                ),
                LaporanMenuItem(
                    LaporanSubPage.PRODUK_TERJUAL,
                    "Produk Terjual",
                    "Lihat jumlah dan nilai penjualan setiap produk.",
                    Icons.Default.ShoppingBag
                ),
                LaporanMenuItem(
                    LaporanSubPage.TRANSAKSI_PELANGGAN,
                    "Transaksi Pelanggan",
                    "Lihat transaksi berdasarkan pelanggan.",
                    Icons.Default.People
                )
            )
        }
        val stokItems = remember {
            listOf(
                LaporanMenuItem(
                    LaporanSubPage.GUDANG,
                    "Gudang",
                    "Lihat laporan produk dan stok di gudang.",
                    Icons.Default.Inventory
                ),
                LaporanMenuItem(
                    LaporanSubPage.RIWAYAT_STOK,
                    "Riwayat Stok",
                    "Pantau perubahan stok masuk dan keluar.",
                    Icons.Default.History
                ),
                LaporanMenuItem(
                    LaporanSubPage.MASA_BERLAKU,
                    "Masa Berlaku Produk",
                    "Pantau produk yang mendekati masa kedaluwarsa.",
                    Icons.Default.EventBusy
                )
            )
        }
        val keuanganItems = remember {
            listOf(
                LaporanMenuItem(
                    LaporanSubPage.ARUS_KAS,
                    "Arus Kas",
                    "Lihat pemasukan dan pengeluaran usaha.",
                    Icons.Default.AccountBalanceWallet
                ),
                LaporanMenuItem(
                    LaporanSubPage.RIWAYAT_TUTUP_KASIR,
                    "Riwayat Tutup Kasir",
                    "Lihat riwayat penutupan kasir karyawan.",
                    Icons.Default.LockClock
                ),
                LaporanMenuItem(
                    LaporanSubPage.LAPORAN_TOTAL,
                    "Laporan Total",
                    "Laporan akuntansi total, neraca, PDF & Excel.",
                    Icons.Default.Assessment
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LaporanCanvasBg)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LaporanSectionTitle("Penjualan")
            LaporanGroupedCard(items = penjualanItems, onSelect = ::navigateTo)

            LaporanSectionTitle("Stok & Gudang")
            LaporanGroupedCard(items = stokItems, onSelect = ::navigateTo)

            LaporanSectionTitle("Keuangan")
            LaporanGroupedCard(items = keuanganItems, onSelect = ::navigateTo)
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = PureWhite, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navigateTo(LaporanSubPage.MENU) },
                        modifier = Modifier.testTag("laporan_hub_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke Menu Laporan",
                            tint = PrimaryBlue
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentSubPage.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SlateTextPrimary
                        )
                        Text(
                            text = "Laporan / ${currentSubPage.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateTextMuted
                        )
                    }
                }
            }
            HorizontalDivider(color = SlateBorder)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (currentSubPage) {
                    LaporanSubPage.MENU -> Unit
                    LaporanSubPage.TRANSAKSI_PENJUALAN -> TransaksiPenjualanReportView(viewModel)
                    LaporanSubPage.OMZET_PER_BULAN -> OmzetPerBulanReportView(viewModel)
                    LaporanSubPage.PRODUK_TERLARIS -> ProdukTerlarisReportView(viewModel)
                    LaporanSubPage.PENJUALAN_TERBESAR -> PenjualanTerbesarReportView(viewModel)
                    LaporanSubPage.PRODUK_TERJUAL -> ProdukTerjualReportView(viewModel)
                    LaporanSubPage.TRANSAKSI_PELANGGAN -> CustomerTransactionsReportContent(viewModel)
                    LaporanSubPage.GUDANG -> WarehouseScreen(viewModel)
                    LaporanSubPage.RIWAYAT_STOK -> RiwayatStokReportView(viewModel)
                    LaporanSubPage.MASA_BERLAKU -> MasaBerlakuProdukView(viewModel)
                    LaporanSubPage.ARUS_KAS -> ArusKasReportView(viewModel)
                    LaporanSubPage.RIWAYAT_TUTUP_KASIR -> RiwayatTutupKasirContent(viewModel)
                    LaporanSubPage.LAPORAN_TOTAL -> FinancialReportScreen(viewModel)
                }
            }
        }
    }
}

@Composable
private fun LaporanSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = LaporanSectionOrange,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun LaporanGroupedCard(
    items: List<LaporanMenuItem>,
    onSelect: (LaporanSubPage) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(item.subPage) }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("laporan_menu_${item.subPage.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SlateBackground,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = SlateTextSecondary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SlateTextPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = SlateTextMuted
                    )
                }
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        color = SlateBorder.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 70.dp, end = 14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransaksiPenjualanReportView(viewModel: KasirViewModel) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()

    var period by remember { mutableStateOf("Semua") }
    var startDate by remember { mutableStateOf(Formatters.todayDate()) }
    var endDate by remember { mutableStateOf(Formatters.todayDate()) }
    var dateTarget by remember { mutableStateOf<String?>(null) }
    var selectedReceipt by remember { mutableStateOf<TransactionRecord?>(null) }

    val today = remember { Formatters.todayDate() }
    val month = remember { Formatters.currentMonthYear() }
    val costById = remember(products) { products.associate { it.id to it.hargaBeli } }

    val periodSales = remember(transactions, period, startDate, endDate, today, month) {
        transactions.filter { trx ->
            if (trx.status.equals("Digabung", true)) return@filter false
            when (period) {
                "Hari Ini" -> trx.tanggal == today
                "Bulan Ini" -> trx.tanggal.startsWith(month)
                "Rentang" -> trx.tanggal in startDate..endDate
                else -> true
            }
        }
    }

    val paidSales = remember(periodSales) {
        periodSales.filter { it.status.equals("Selesai", true) || it.status.equals("Lunas", true) }
    }
    val unpaidSales = remember(periodSales) {
        periodSales.filterNot { it.status.equals("Selesai", true) || it.status.equals("Lunas", true) }
    }
    val grossRevenue = remember(paidSales) { paidSales.sumOf { it.totalHarga } }
    val totalCogs = remember(paidSales, costById) {
        paidSales.sumOf { trx ->
            trx.parseItems().sumOf { item -> (costById[item.productId] ?: 0L) * item.qty }
        }
    }
    val grossProfit = grossRevenue - totalCogs
    val grossMarginPct = if (grossRevenue > 0L) (grossProfit * 100.0) / grossRevenue else 0.0
    val aov = if (paidSales.isNotEmpty()) grossRevenue / paidSales.size else 0L
    val piutang = remember(unpaidSales) {
        unpaidSales.sumOf { (it.totalHarga - it.bayar).coerceAtLeast(0L) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SlateBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Semua", "Hari Ini", "Bulan Ini", "Rentang").forEach { opt ->
                            FilterChip(
                                selected = period == opt,
                                onClick = { period = opt },
                                label = { Text(opt) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryBlueContainer,
                                    selectedLabelColor = PrimaryBlue
                                )
                            )
                        }
                    }
                    if (period == "Rentang") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { dateTarget = "start" }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text("Dari: $startDate", maxLines = 1)
                            }
                            OutlinedButton(onClick = { dateTarget = "end" }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text("Sampai: $endDate", maxLines = 1)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EconomistKpiTile("Omzet Lunas", Formatters.rupiah(grossRevenue), "${paidSales.size} trx lunas", PrimaryBlue, Modifier.weight(1f))
                        EconomistKpiTile("Laba Kotor", Formatters.rupiah(grossProfit), "Margin ${String.format(Locale.US, "%.1f", grossMarginPct)}%", SuccessGreen, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EconomistKpiTile("Rata-rata (AOV)", Formatters.rupiah(aov), "HPP ${Formatters.rupiah(totalCogs)}", SlateTextPrimary, Modifier.weight(1f))
                        EconomistKpiTile("Piutang Berjalan", Formatters.rupiah(piutang), "${unpaidSales.size} blm lunas", DangerRed, Modifier.weight(1f))
                    }
                    ReportExcelActionBar(
                        reportType = ReportExcelType.TRANSAKSI_PENJUALAN,
                        viewModel = viewModel,
                        onBuildExportRows = { ReportExcelCodec.buildTransactionsExportRows(periodSales) }
                    )
                }
            }
        }

        if (periodSales.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder), modifier = Modifier.fillMaxWidth()) {
                    Text("Belum ada transaksi pada periode ini.", color = SlateTextMuted, modifier = Modifier.padding(20.dp))
                }
            }
        } else {
            items(periodSales, key = { it.idTransaksi }) { trx ->
                val isPaid = trx.status.equals("Selesai", true) || trx.status.equals("Lunas", true)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth().clickable { selectedReceipt = trx }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = trx.parseCustomerName().ifBlank { trx.idTransaksi },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${trx.tanggal} ${trx.waktu} • ${trx.metodeBayar} • ${trx.kasir}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.rupiah(trx.totalHarga), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (isPaid) SuccessGreen else DangerRed)
                            Text(if (isPaid) "Lunas" else trx.status, style = MaterialTheme.typography.labelSmall, color = if (isPaid) SuccessGreen else DangerRed)
                        }
                    }
                }
            }
        }
    }

    if (dateTarget != null) {
        val state = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { dateTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        val f = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it))
                        if (dateTarget == "start") startDate = f else endDate = f
                    }
                    dateTarget = null
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { dateTarget = null }) { Text("Batal") } }
        ) { DatePicker(state = state) }
    }

    if (selectedReceipt != null) {
        ReceiptPreviewDialog(
            transaction = selectedReceipt!!,
            settings = storeSettings,
            onDismiss = { selectedReceipt = null },
            onPrintClick = { viewModel.printTransactionReceipt(selectedReceipt!!) }
        )
    }
}

private data class MonthlyRevenueStat(
    val yearMonth: String,
    val revenue: Long,
    val cogs: Long,
    val txCount: Int,
    val momGrowthPct: Double?
)

@Composable
private fun OmzetPerBulanReportView(viewModel: KasirViewModel) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val costById = remember(products) { products.associate { it.id to it.hargaBeli } }

    val monthlyStats = remember(transactions, costById) {
        val grouped = transactions
            .filter { (it.status.equals("Selesai", true) || it.status.equals("Lunas", true)) && it.tanggal.length >= 7 }
            .groupBy { it.tanggal.take(7) }
        val sortedAsc = grouped.keys.sorted()
        var prevRev: Long? = null
        val computedAsc = sortedAsc.map { ym ->
            val list = grouped[ym].orEmpty()
            val rev = list.sumOf { it.totalHarga }
            val cogs = list.sumOf { trx -> trx.parseItems().sumOf { (costById[it.productId] ?: 0L) * it.qty } }
            val mom = if (prevRev != null && prevRev!! > 0L) ((rev - prevRev!!) * 100.0) / prevRev!! else null
            prevRev = rev
            MonthlyRevenueStat(ym, rev, cogs, list.size, mom)
        }
        computedAsc.reversed()
    }

    val maxRev = remember(monthlyStats) { monthlyStats.maxOfOrNull { it.revenue }?.coerceAtLeast(1L) ?: 1L }
    val totalAllRev = remember(monthlyStats) { monthlyStats.sumOf { it.revenue } }
    val bestMonth = remember(monthlyStats) { monthlyStats.maxByOrNull { it.revenue } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SlateBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EconomistKpiTile(
                    title = "Total Akumulasi Omzet",
                    value = Formatters.rupiah(totalAllRev),
                    subtitle = "${monthlyStats.size} bulan tercatat",
                    accent = PrimaryBlue,
                    modifier = Modifier.weight(1f)
                )
                EconomistKpiTile(
                    title = "Bulan Terbaik",
                    value = bestMonth?.yearMonth ?: "-",
                    subtitle = bestMonth?.let { Formatters.rupiah(it.revenue) } ?: "Rp 0",
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                ReportExcelActionBar(
                    reportType = ReportExcelType.OMZET_PER_BULAN,
                    viewModel = viewModel,
                    onBuildExportRows = {
                        ReportExcelCodec.buildMonthlyOmzetExportRows(
                            monthlyStats.map { st ->
                                MonthlyOmzetExportRow(
                                    yearMonth = st.yearMonth,
                                    txCount = st.txCount,
                                    revenue = st.revenue,
                                    cogs = st.cogs,
                                    avgTicket = if (st.txCount > 0) st.revenue / st.txCount else 0L,
                                    grossProfit = st.revenue - st.cogs
                                )
                            }
                        )
                    },
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (monthlyStats.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder), modifier = Modifier.fillMaxWidth()) {
                    Text("Belum ada data penjualan bulanan.", color = SlateTextMuted, modifier = Modifier.padding(20.dp))
                }
            }
        } else {
            items(monthlyStats, key = { it.yearMonth }) { st ->
                val profit = st.revenue - st.cogs
                val aov = if (st.txCount > 0) st.revenue / st.txCount else 0L
                val ratio = (st.revenue.toFloat() / maxRev.toFloat()).coerceIn(0f, 1f)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(st.yearMonth, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                st.momGrowthPct?.let { g ->
                                    val pos = g >= 0.0
                                    Surface(color = if (pos) SuccessGreenContainer else DangerRedContainer, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "${if (pos) "+" else ""}${String.format(Locale.US, "%.1f", g)}% MoM",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (pos) SuccessGreen else DangerRed,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(Formatters.rupiah(st.revenue), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = PrimaryBlue,
                            trackColor = SlateSurfaceVariant
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${st.txCount} transaksi • AOV ${Formatters.rupiah(aov)}", style = MaterialTheme.typography.labelSmall, color = SlateTextSecondary)
                            Text("Laba Kotor: ${Formatters.rupiah(profit)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = SuccessGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProdukTerlarisReportView(viewModel: KasirViewModel) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val costById = remember(products) { products.associate { it.id to it.hargaBeli } }

    val ranked = remember(transactions, costById) {
        val map = linkedMapOf<String, SoldSkuAggregate>()
        transactions.filter { it.status.equals("Selesai", true) || it.status.equals("Lunas", true) }
            .forEach { trx ->
                trx.parseItems().forEach { item ->
                    val key = item.productId.ifBlank { item.namaProduk.lowercase() }
                    val cogs = (costById[item.productId] ?: 0L) * item.qty
                    val prev = map[key]
                    map[key] = if (prev == null) {
                        SoldSkuAggregate(key, item.namaProduk, item.satuan, item.qty, item.subtotal, cogs, 1)
                    } else {
                        prev.copy(
                            qty = prev.qty + item.qty,
                            revenue = prev.revenue + item.subtotal,
                            estimatedCogs = prev.estimatedCogs + cogs,
                            transactionCount = prev.transactionCount + 1
                        )
                    }
                }
            }
        map.values.sortedByDescending { it.qty }
    }
    val totalUnits = remember(ranked) { ranked.sumOf { it.qty }.coerceAtLeast(1) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SlateBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                ReportExcelActionBar(
                    reportType = ReportExcelType.PRODUK_TERJUAL,
                    viewModel = viewModel,
                    onBuildExportRows = {
                        ReportExcelCodec.buildSoldProductsExportRows(
                            ranked.map { item ->
                                SoldProductExportRow(
                                    productCode = item.key,
                                    productName = item.name,
                                    unit = item.unit,
                                    qty = item.qty,
                                    transactionCount = item.transactionCount,
                                    revenue = item.revenue,
                                    cogs = item.estimatedCogs,
                                    grossProfit = item.grossProfit
                                )
                            }
                        )
                    },
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (ranked.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder), modifier = Modifier.fillMaxWidth()) {
                    Text("Belum ada data penjualan produk.", color = SlateTextMuted, modifier = Modifier.padding(20.dp))
                }
            }
        } else {
            itemsIndexed(ranked, key = { _, item -> item.key }) { idx, item ->
                val sharePct = (item.qty * 100f) / totalUnits.toFloat()
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (idx < 3) WarningAmberContainer else PrimaryBlueContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx < 3) WarningAmber else PrimaryBlue
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Terjual ${item.qty} ${item.unit} (${String.format(Locale.US, "%.1f", sharePct)}% porsi)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateTextSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(Formatters.rupiah(item.revenue), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                Text("Laba ${Formatters.rupiah(item.grossProfit)}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (sharePct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = if (idx == 0) SuccessGreen else PrimaryBlue,
                            trackColor = SlateSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PenjualanTerbesarReportView(viewModel: KasirViewModel) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()
    var selectedReceipt by remember { mutableStateOf<TransactionRecord?>(null) }

    val paid = remember(transactions) {
        transactions.filter { it.status.equals("Selesai", true) || it.status.equals("Lunas", true) }
            .sortedByDescending { it.totalHarga }
    }
    val avgTicket = remember(paid) {
        if (paid.isNotEmpty()) paid.sumOf { it.totalHarga } / paid.size else 0L
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SlateBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EconomistKpiTile(
                    title = "Transaksi Tertinggi",
                    value = paid.firstOrNull()?.let { Formatters.rupiah(it.totalHarga) } ?: "Rp 0",
                    subtitle = paid.firstOrNull()?.parseCustomerName()?.ifBlank { "Tanpa Nama" } ?: "-",
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                EconomistKpiTile(
                    title = "Rata-rata Nilai Struk",
                    value = Formatters.rupiah(avgTicket),
                    subtitle = "Benchmark ${paid.size} trx",
                    accent = PrimaryBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                ReportExcelActionBar(
                    reportType = ReportExcelType.TRANSAKSI_PENJUALAN,
                    viewModel = viewModel,
                    onBuildExportRows = { ReportExcelCodec.buildTransactionsExportRows(paid) },
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (paid.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder), modifier = Modifier.fillMaxWidth()) {
                    Text("Belum ada transaksi lunas tercatat.", color = SlateTextMuted, modifier = Modifier.padding(20.dp))
                }
            }
        } else {
            itemsIndexed(paid.take(50), key = { _, trx -> trx.idTransaksi }) { idx, trx ->
                val itemsCount = trx.parseItems().sumOf { it.qty }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth().clickable { selectedReceipt = trx }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(color = if (idx < 3) WarningAmberContainer else SlateSurfaceVariant, shape = RoundedCornerShape(8.dp), modifier = Modifier.size(34.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("#${idx + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (idx < 3) WarningAmber else SlateTextPrimary)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(trx.parseCustomerName().ifBlank { trx.idTransaksi }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${trx.tanggal} ${trx.waktu} • $itemsCount item • ${trx.metodeBayar}", style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                            }
                        }
                        Text(Formatters.rupiah(trx.totalHarga), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }
                }
            }
        }
    }

    if (selectedReceipt != null) {
        ReceiptPreviewDialog(
            transaction = selectedReceipt!!,
            settings = storeSettings,
            onDismiss = { selectedReceipt = null },
            onPrintClick = { viewModel.printTransactionReceipt(selectedReceipt!!) }
        )
    }
}

@Composable
private fun ArusKasReportView(viewModel: KasirViewModel) {
    val cashFlows by viewModel.cashFlows.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val summary by viewModel.financialSummary.collectAsStateWithLifecycle()
    var showSheet by remember { mutableStateOf(false) }

    val today = remember { Formatters.todayDate() }
    val todayMasuk = remember(cashFlows, today) {
        cashFlows.filter { it.tanggal == today && it.jenisTransaksi.equals("Masuk", true) }.sumOf { it.nominal }
    }
    val todayKeluar = remember(cashFlows, today) {
        cashFlows.filter { it.tanggal == today && it.jenisTransaksi.equals("Keluar", true) }.sumOf { it.nominal }
    }
    val salesCash = remember(transactions) {
        transactions.filter { it.status.equals("Selesai", true) || it.status.equals("Lunas", true) }
            .sumOf { it.totalHarga }
    }

    Column(modifier = Modifier.fillMaxSize().background(SlateBackground)) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Laporan Arus Kas Operasional", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Hari ini: +${Formatters.rupiah(todayMasuk)} / -${Formatters.rupiah(todayKeluar)}", style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                    }
                    Button(
                        onClick = { showSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Catat Kas")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EconomistKpiTile("Saldo Tunai", Formatters.rupiah(summary.saldoTunai), "Penjualan ${Formatters.rupiah(salesCash)}", SuccessGreen, Modifier.weight(1f))
                    EconomistKpiTile("Saldo Non-Tunai", Formatters.rupiah(summary.saldoNonTunai), "Total ${Formatters.rupiah(summary.totalSaldo)}", PrimaryBlue, Modifier.weight(1f))
                }
                ReportExcelActionBar(
                    reportType = ReportExcelType.ARUS_KAS,
                    viewModel = viewModel,
                    onBuildExportRows = { ReportExcelCodec.buildCashFlowExportRows(cashFlows) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (cashFlows.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder), modifier = Modifier.fillMaxWidth()) {
                        Text("Belum ada catatan arus kas masuk atau keluar.", color = SlateTextMuted, modifier = Modifier.padding(20.dp))
                    }
                }
            } else {
                items(cashFlows, key = { it.idKas }) { kas ->
                    val isMasuk = kas.jenisTransaksi.equals("Masuk", true)
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(kas.keterangan.ifBlank { "Arus Kas (${kas.jenisTransaksi})" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${kas.tanggal} ${kas.waktu} • ${kas.metode} • ${kas.inputOleh}", style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                            }
                            Text(
                                text = "${if (isMasuk) "+ " else "- "}${Formatters.rupiah(kas.nominal)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isMasuk) SuccessGreen else DangerRed
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        CashFlowBottomSheet(
            onDismiss = { showSheet = false },
            onSave = { metode, nominal, jenis, tanggal, waktu, keterangan ->
                viewModel.addCashFlow(metode, nominal, jenis, tanggal, waktu, keterangan) {
                    showSheet = false
                }
            }
        )
    }
}

@Composable
fun RiwayatTutupKasirContent(viewModel: KasirViewModel) {
    val records by viewModel.tutupKasirRecords.collectAsStateWithLifecycle()
    var showTutupKasirModal by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(SlateBackground)) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Audit Penutupan Kasir", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${records.size} riwayat shift tersimpan", style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                    }
                    Button(
                        onClick = { showTutupKasirModal = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.height(48.dp).testTag("open_tutup_kasir_dialog_button")
                    ) {
                        Icon(Icons.Default.LockClock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tutup Kasir")
                    }
                }
                ReportExcelActionBar(
                    reportType = ReportExcelType.RIWAYAT_TUTUP_KASIR,
                    viewModel = viewModel,
                    onBuildExportRows = { ReportExcelCodec.buildShiftClosingExportRows(records) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (records.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Belum ada riwayat tutup kasir. Tekan tombol 'Tutup Kasir' di atas untuk merekam audit shift.",
                            color = SlateTextMuted,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(records, key = { it.id }) { rec ->
                    val diffColor = when {
                        rec.selisih == 0L -> PrimaryBlue
                        rec.selisih > 0L -> SuccessGreen
                        else -> DangerRed
                    }
                    val diffBg = when {
                        rec.selisih == 0L -> PrimaryBlueContainer
                        rec.selisih > 0L -> SuccessGreenContainer
                        else -> DangerRedContainer
                    }
                    val diffLabel = when {
                        rec.selisih == 0L -> "Pas (Rp 0)"
                        rec.selisih > 0L -> "Lebih +${Formatters.rupiah(rec.selisih)}"
                        else -> "Kurang -${Formatters.rupiah(kotlin.math.abs(rec.selisih))}"
                    }
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("${rec.kasir} • ${rec.tanggal} ${rec.waktu}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${rec.totalTransaksi} Transaksi Lunas", style = MaterialTheme.typography.labelSmall, color = SlateTextSecondary)
                                }
                                Surface(color = diffBg, shape = RoundedCornerShape(6.dp)) {
                                    Text(diffLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = diffColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                            HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Modal Awal: ${Formatters.rupiah(rec.modalAwal)}", style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                                Text("Non-Tunai: ${Formatters.rupiah(rec.penjualanNonTunai)}", style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Sistem: ${Formatters.rupiah(rec.kasSeharusnya)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Text("Fisik Laci: ${Formatters.rupiah(rec.kasFisik)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            }
                            if (rec.catatan.isNotBlank()) {
                                Text("Catatan: ${rec.catatan}", style = MaterialTheme.typography.labelSmall, color = SlateTextMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTutupKasirModal) {
        TutupKasirDialog(
            viewModel = viewModel,
            onDismiss = { showTutupKasirModal = false }
        )
    }
}

@Composable
fun TutupKasirDialog(
    viewModel: KasirViewModel,
    onDismiss: () -> Unit
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val cashFlows by viewModel.cashFlows.collectAsStateWithLifecycle()
    val today = remember { Formatters.todayDate() }

    val shiftPreview = remember(transactions, cashFlows, today) {
        val todayPaid = transactions.filter {
            it.tanggal == today && (it.status.equals("Selesai", true) || it.status.equals("Lunas", true))
        }
        var salesCash = 0L
        var salesNonCash = 0L
        todayPaid.forEach { trx ->
            val splits = trx.parseSplitPayments()
            if (splits.isNotEmpty()) {
                splits.forEach { sp ->
                    if (sp.method.equals("Tunai", true)) salesCash += sp.amount else salesNonCash += sp.amount
                }
            } else if (trx.metodeBayar.equals("Tunai", true)) {
                salesCash += trx.totalHarga
            } else {
                salesNonCash += trx.totalHarga
            }
        }
        val todayCash = cashFlows.filter { it.tanggal == today }
        val inTunai = todayCash.filter { it.jenisTransaksi.equals("Masuk", true) && it.metode.equals("Tunai", true) }.sumOf { it.nominal }
        val outTunai = todayCash.filter { it.jenisTransaksi.equals("Keluar", true) && it.metode.equals("Tunai", true) }.sumOf { it.nominal }
        Triple(salesCash, salesNonCash, inTunai - outTunai)
    }

    var modalAwalText by remember { mutableStateOf("0") }
    var kasFisikText by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }

    val modalAwal = modalAwalText.toLongOrNull() ?: 0L
    val kasSeharusnya = (modalAwal + shiftPreview.first + shiftPreview.third).coerceAtLeast(0L)
    val kasFisik = kasFisikText.toLongOrNull() ?: 0L
    val selisih = kasFisik - kasSeharusnya

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.LockClock, contentDescription = null, tint = PrimaryBlue) },
        title = { Text("Tutup Kasir Shift Hari Ini") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = SlateBackground, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, SlateBorder)) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Penjualan Tunai: ${Formatters.rupiah(shiftPreview.first)}", style = MaterialTheme.typography.bodySmall)
                        Text("Penjualan Non-Tunai: ${Formatters.rupiah(shiftPreview.second)}", style = MaterialTheme.typography.bodySmall)
                        Text("Net Arus Kas Tunai: ${Formatters.rupiah(shiftPreview.third)}", style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider(color = SlateBorder)
                        Text("Kas Seharusnya di Laci: ${Formatters.rupiah(kasSeharusnya)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
                OutlinedTextField(
                    value = modalAwalText,
                    onValueChange = { modalAwalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Modal Awal Laci (Rp)") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = kasFisikText,
                    onValueChange = { kasFisikText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Kas Fisik Dihitung (Rp)") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("tutup_kasir_fisik_input"),
                    shape = RoundedCornerShape(12.dp)
                )
                Surface(
                    color = when {
                        selisih == 0L -> PrimaryBlueContainer
                        selisih > 0L -> SuccessGreenContainer
                        else -> DangerRedContainer
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Selisih Audit: ${if (selisih >= 0L) "+" else "-"}${Formatters.rupiah(kotlin.math.abs(selisih))}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            selisih == 0L -> PrimaryBlue
                            selisih > 0L -> SuccessGreen
                            else -> DangerRed
                        },
                        modifier = Modifier.padding(10.dp)
                    )
                }
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan Shift (Opsional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.performTutupKasir(
                        modalAwal = modalAwal,
                        kasFisik = kasFisik,
                        catatan = catatan
                    ) { onDismiss() }
                },
                enabled = kasFisikText.isNotBlank(),
                modifier = Modifier.testTag("tutup_kasir_confirm_button")
            ) {
                Text("Simpan Tutup Kasir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun EconomistKpiTile(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateBackground,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = SlateTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SlateTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
