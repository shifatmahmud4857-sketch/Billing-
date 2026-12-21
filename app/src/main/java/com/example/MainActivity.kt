package com.example

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.AppConstants
import com.example.core.FormatUtils
import com.example.data.BillEntity
import com.example.export.BackupExportManager
import com.example.export.PdfReportGenerator
import com.example.security.BiometricAvailability
import com.example.security.BiometricHelper
import com.example.ui.AppScreen
import com.example.ui.BillCollectViewModel
import com.example.ui.LockState
import com.example.ui.components.DeleteBillConfirmDialog
import com.example.ui.components.DeveloperFooter
import com.example.ui.screens.AllBillsAndAuditScreen
import com.example.ui.screens.CustomerHistoryScreen
import com.example.ui.screens.DailyReportScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MonthlyReportScreen
import com.example.ui.screens.NewBillScreen
import com.example.ui.screens.OfficeHandoverScreen
import com.example.ui.screens.PdfReportsScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.YearlyHistoryScreen
import com.example.ui.theme.BillCollectTheme
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : FragmentActivity() {
    private var appViewModel: BillCollectViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as BillCollectApp
        setContent {
            val vm: BillCollectViewModel = viewModel(
                factory = BillCollectViewModel.factory(app.repository, app.securityPrefs)
            )
            appViewModel = vm
            val settings by vm.securitySettings.collectAsStateWithLifecycle()

            BillCollectTheme(darkTheme = settings.darkTheme) {
                BillCollectRoot(
                    activity = this,
                    viewModel = vm
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        appViewModel?.onAppBackgrounded()
    }

    override fun onStart() {
        super.onStart()
        appViewModel?.onAppForegrounded()
    }
}

private sealed class PendingSaveAction {
    data class DailyPdf(val dateKey: String, val bills: List<BillEntity>) : PendingSaveAction()
    data class MonthlyPdf(val year: Int, val month: Int, val bills: List<BillEntity>) : PendingSaveAction()
    data object JsonBackup : PendingSaveAction()
    data object CsvExport : PendingSaveAction()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BillCollectRoot(
    activity: FragmentActivity,
    viewModel: BillCollectViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val lockState by viewModel.lockState.collectAsStateWithLifecycle()
    val securitySettings by viewModel.securitySettings.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val allBills by viewModel.allBills.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val selectedDailyDate by viewModel.selectedDailyDate.collectAsStateWithLifecycle()
    val selectedHandoverDate by viewModel.selectedHandoverDate.collectAsStateWithLifecycle()
    val selectedMonthYear by viewModel.selectedMonthYear.collectAsStateWithLifecycle()
    val selectedCustomerHistoryId by viewModel.selectedCustomerHistoryId.collectAsStateWithLifecycle()
    val editingBill by viewModel.editingBill.collectAsStateWithLifecycle()

    var pendingDeleteBill by remember { mutableStateOf<BillEntity?>(null) }
    var pendingSaveAction by remember { mutableStateOf<PendingSaveAction?>(null) }

    val biometricAvailable = remember(context) {
        BiometricHelper.checkAvailability(context) == BiometricAvailability.AVAILABLE
    }

    // Observe transient toast/snackbar messages
    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // In-app inactivity auto-lock watchdog (checks every 30s)
    LaunchedEffect(lockState, securitySettings.autoLockMinutes) {
        if (lockState is LockState.Unlocked) {
            while (true) {
                delay(30_000L)
                viewModel.onAppForegrounded()
            }
        }
    }

    // SAF Document Launchers for PDF, CSV, JSON Backup & Restore
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val action = pendingSaveAction
        pendingSaveAction = null
        if (uri != null && action != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            when (action) {
                                is PendingSaveAction.DailyPdf ->
                                    PdfReportGenerator.writeDailyReportPdf(out, action.dateKey, action.bills)
                                is PendingSaveAction.MonthlyPdf ->
                                    PdfReportGenerator.writeMonthlyReportPdf(out, action.year, action.month, action.bills)
                                else -> {}
                            }
                        } ?: error("Cannot open output stream")
                    }.isSuccess
                }
                viewModel.emitMessage(
                    if (ok) "PDF সফলভাবে সেভ হয়েছে" else "PDF সেভ করতে সমস্যা হয়েছে"
                )
            }
        }
    }

    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        pendingSaveAction = null
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val payload = viewModel.getBackupPayload()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            BackupExportManager.writeJsonBackup(out, payload)
                        } ?: error("Cannot open output stream")
                    }.isSuccess
                }
                viewModel.emitMessage(
                    if (ok) "ব্যাকআপ JSON ফাইল সফলভাবে সেভ হয়েছে" else "ব্যাকআপ সেভ করতে ব্যর্থ হয়েছে"
                )
            }
        }
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val parsed = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val text = input.bufferedReader(Charsets.UTF_8).readText()
                            BackupExportManager.parseJsonBackup(text)
                        } ?: error("Cannot open file")
                    }.getOrNull()
                }
                if (parsed != null) {
                    viewModel.restoreBackup(parsed)
                } else {
                    viewModel.emitMessage("ব্যাকআপ ফাইলটি সঠিক নয় বা পড়া যায়নি")
                }
            }
        }
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        pendingSaveAction = null
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val bills = viewModel.getAllBillsOnce()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            BackupExportManager.writeCsvExport(out, bills)
                        } ?: error("Cannot open output stream")
                    }.isSuccess
                }
                viewModel.emitMessage(
                    if (ok) "CSV / Excel ফাইল সফলভাবে সেভ হয়েছে" else "CSV সেভ করতে ব্যর্থ হয়েছে"
                )
            }
        }
    }

    fun triggerSaveDailyPdf(dateKey: String, bills: List<BillEntity>) {
        pendingSaveAction = PendingSaveAction.DailyPdf(dateKey, bills)
        createPdfLauncher.launch("BillCollect_Daily_$dateKey.pdf")
    }

    fun triggerShareDailyPdf(dateKey: String, bills: List<BillEntity>) {
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                runCatching {
                    PdfReportGenerator.generateDailyReportCacheFile(context, dateKey, bills)
                }.getOrNull()
            }
            if (file != null) {
                PdfReportGenerator.shareFile(context, file, "application/pdf", "Share Daily PDF Report")
            } else {
                viewModel.emitMessage("PDF তৈরি করতে সমস্যা হয়েছে")
            }
        }
    }

    fun triggerSaveMonthlyPdf(year: Int, month: Int, bills: List<BillEntity>) {
        pendingSaveAction = PendingSaveAction.MonthlyPdf(year, month, bills)
        createPdfLauncher.launch("BillCollect_Monthly_${FormatUtils.formatMonthKey(year, month)}.pdf")
    }

    fun triggerShareMonthlyPdf(year: Int, month: Int, bills: List<BillEntity>) {
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                runCatching {
                    PdfReportGenerator.generateMonthlyReportCacheFile(context, year, month, bills)
                }.getOrNull()
            }
            if (file != null) {
                PdfReportGenerator.shareFile(context, file, "application/pdf", "Share Monthly PDF Report")
            } else {
                viewModel.emitMessage("PDF তৈরি করতে সমস্যা হয়েছে")
            }
        }
    }

    fun triggerShareCsv() {
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                runCatching {
                    BackupExportManager.writeCsvCacheFile(context, viewModel.getAllBillsOnce())
                }.getOrNull()
            }
            if (file != null) {
                PdfReportGenerator.shareFile(context, file, "text/csv", "Share CSV / Excel Report")
            } else {
                viewModel.emitMessage("CSV তৈরি করতে সমস্যা হয়েছে")
            }
        }
    }

    // Lock / Setup PIN gating
    when (lockState) {
        LockState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NavyPrimary)
            }
            return
        }

        LockState.SetupPin -> {
            PinLockScreen(
                isSetupMode = true,
                biometricEnabled = false,
                biometricAvailable = biometricAvailable,
                onSetupPin = { pin -> viewModel.setupInitialPin(pin) },
                onVerifyPin = { _, _ -> },
                onRequestBiometric = {}
            )
            return
        }

        LockState.Locked -> {
            PinLockScreen(
                isSetupMode = false,
                biometricEnabled = securitySettings.biometricEnabled,
                biometricAvailable = biometricAvailable,
                onSetupPin = {},
                onVerifyPin = { pin, cb -> viewModel.verifyAndUnlock(pin, cb) },
                onRequestBiometric = {
                    BiometricHelper.showBiometricPrompt(
                        activity = activity,
                        onSuccess = { viewModel.unlockWithBiometric() },
                        onError = { msg -> viewModel.emitMessage(msg) }
                    )
                }
            )
            return
        }

        LockState.Unlocked -> Unit
    }

    // Handle Back press cleanly inside secondary screens
    BackHandler(enabled = drawerState.isOpen || currentScreen != AppScreen.DASHBOARD || selectedCustomerHistoryId != null) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            currentScreen == AppScreen.CUSTOMER_HISTORY && selectedCustomerHistoryId != null ->
                viewModel.clearSelectedCustomerHistory()
            currentScreen != AppScreen.DASHBOARD -> viewModel.navigateTo(AppScreen.DASHBOARD)
        }
    }

    // Navigation Menu Items (exact 10 requested items)
    val drawerItems = remember {
        listOf(
            Triple(AppScreen.DASHBOARD, Icons.Outlined.Dashboard, "1. Dashboard"),
            Triple(AppScreen.NEW_BILL, Icons.Outlined.AddCircleOutline, "2. New Bill Collection"),
            Triple(AppScreen.ALL_BILLS, Icons.Outlined.ReceiptLong, "3. All Bills"),
            Triple(AppScreen.DAILY_REPORT, Icons.Outlined.Today, "4. Daily Report"),
            Triple(AppScreen.MONTHLY_REPORT, Icons.Outlined.CalendarMonth, "5. Monthly Report"),
            Triple(AppScreen.CUSTOMER_HISTORY, Icons.Outlined.Group, "6. Customer History"),
            Triple(AppScreen.YEARLY_HISTORY, Icons.Outlined.HistoryEdu, "7. Yearly History"),
            Triple(AppScreen.OFFICE_HANDOVER, Icons.Outlined.FactCheck, "8. Office Handover"),
            Triple(AppScreen.PDF_REPORTS, Icons.Outlined.PictureAsPdf, "9. PDF Reports"),
            Triple(AppScreen.SETTINGS, Icons.Outlined.Settings, "10. Settings")
        )
    }

    val bottomNavItems = remember {
        listOf(
            Triple(AppScreen.DASHBOARD, Icons.Outlined.Dashboard, "হোম"),
            Triple(AppScreen.NEW_BILL, Icons.Outlined.AddCircleOutline, "নতুন বিল"),
            Triple(AppScreen.DAILY_REPORT, Icons.Outlined.Today, "দৈনিক"),
            Triple(AppScreen.OFFICE_HANDOVER, Icons.Outlined.FactCheck, "জমা"),
            Triple(AppScreen.ALL_BILLS, Icons.Outlined.ReceiptLong, "সকল বিল")
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(290.dp)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Dark Blue Drawer Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyPrimary)
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SkyAccent.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = CrispWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Bill Collect",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = CrispWhite
                    )
                    Text(
                        text = "WiFi / ISP Bill Collection",
                        style = MaterialTheme.typography.bodySmall,
                        color = SkyContainer
                    )
                    Text(
                        text = AppConstants.DEVELOPER_LOCATION,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispWhite.copy(alpha = 0.72f)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp, horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    drawerItems.forEach { (screen, icon, label) ->
                        NavigationDrawerItem(
                            icon = { Icon(icon, contentDescription = null) },
                            label = {
                                Text(
                                    text = "$label (${screen.titleBn})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            selected = currentScreen == screen,
                            onClick = {
                                viewModel.navigateTo(screen)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.testTag("drawer_item_${screen.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${AppConstants.DEVELOPER_BY} ${AppConstants.DEVELOPER_NAME}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = AppConstants.DEVELOPER_CONTACT,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent()
                            viewModel.touchUserActivity()
                        }
                    }
                },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = currentScreen.titleBn,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Bill Collect • ${currentScreen.titleEn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("open_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open Menu",
                                tint = CrispWhite
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.lockNow() },
                            modifier = Modifier.testTag("top_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Lock App",
                                tint = CrispWhite
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NavyPrimary,
                        titleContentColor = CrispWhite
                    )
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentScreen == AppScreen.DASHBOARD ||
                    currentScreen == AppScreen.ALL_BILLS ||
                    currentScreen == AppScreen.DAILY_REPORT
                ) {
                    FloatingActionButton(
                        onClick = { viewModel.navigateTo(AppScreen.NEW_BILL) },
                        containerColor = NavyPrimary,
                        contentColor = CrispWhite,
                        modifier = Modifier.testTag("fab_new_bill")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "New Bill Collection")
                    }
                }
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    DeveloperFooter()
                    NavigationBar(
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomNavItems.forEach { (screen, icon, shortLabel) ->
                            NavigationBarItem(
                                selected = currentScreen == screen,
                                onClick = { viewModel.navigateTo(screen) },
                                icon = { Icon(icon, contentDescription = shortLabel) },
                                label = {
                                    Text(
                                        text = shortLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("bottom_nav_${screen.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    AppScreen.DASHBOARD -> DashboardScreen(
                        stats = stats,
                        recentBills = allBills,
                        onNavigate = { viewModel.navigateTo(it) },
                        onCustomerClick = { viewModel.openCustomerHistory(it) },
                        onToggleHandedOver = { bill, checked -> viewModel.toggleHandedOver(bill, checked) },
                        onEditBill = { viewModel.startEditBill(it) },
                        onDeleteBill = { pendingDeleteBill = it }
                    )

                    AppScreen.NEW_BILL -> NewBillScreen(
                        viewModel = viewModel,
                        allCustomers = allCustomers,
                        editingBill = editingBill,
                        onSaved = {
                            if (editingBill != null) {
                                viewModel.navigateTo(AppScreen.ALL_BILLS)
                            }
                        },
                        onCancelEdit = {
                            viewModel.cancelEditBill()
                            viewModel.navigateTo(AppScreen.ALL_BILLS)
                        }
                    )

                    AppScreen.ALL_BILLS -> AllBillsAndAuditScreen(
                        allBills = allBills,
                        auditLogs = auditLogs,
                        onCustomerClick = { viewModel.openCustomerHistory(it) },
                        onToggleHandedOver = { bill, checked -> viewModel.toggleHandedOver(bill, checked) },
                        onEditBill = { viewModel.startEditBill(it) },
                        onDeleteBill = { pendingDeleteBill = it },
                        onAddBillClick = { viewModel.navigateTo(AppScreen.NEW_BILL) }
                    )

                    AppScreen.DAILY_REPORT -> DailyReportScreen(
                        selectedDate = selectedDailyDate,
                        allBills = allBills,
                        onDateChanged = { viewModel.setDailyDate(it) },
                        onCustomerClick = { viewModel.openCustomerHistory(it) },
                        onToggleHandedOver = { bill, checked -> viewModel.toggleHandedOver(bill, checked) },
                        onEditBill = { viewModel.startEditBill(it) },
                        onDeleteBill = { pendingDeleteBill = it },
                        onSaveDailyPdf = ::triggerSaveDailyPdf,
                        onShareDailyPdf = ::triggerShareDailyPdf
                    )

                    AppScreen.MONTHLY_REPORT -> {
                        val (year, month) = selectedMonthYear
                        val summaries = remember(allBills, year, month) {
                            viewModel.buildMonthlyDaySummaries(allBills, year, month)
                        }
                        MonthlyReportScreen(
                            year = year,
                            month = month,
                            allBills = allBills,
                            daySummaries = summaries,
                            onShiftMonth = { viewModel.shiftMonth(it) },
                            onDayClick = { dateKey -> viewModel.openDailyReportForDate(dateKey) },
                            onSaveMonthlyPdf = ::triggerSaveMonthlyPdf,
                            onShareMonthlyPdf = ::triggerShareMonthlyPdf
                        )
                    }

                    AppScreen.CUSTOMER_HISTORY -> CustomerHistoryScreen(
                        allCustomers = allCustomers,
                        allBills = allBills,
                        selectedCustomerId = selectedCustomerHistoryId,
                        onSelectCustomer = { viewModel.openCustomerHistory(it) },
                        onClearSelection = { viewModel.clearSelectedCustomerHistory() },
                        onToggleHandedOver = { bill, checked -> viewModel.toggleHandedOver(bill, checked) },
                        onEditBill = { viewModel.startEditBill(it) },
                        onDeleteBill = { pendingDeleteBill = it }
                    )

                    AppScreen.YEARLY_HISTORY -> YearlyHistoryScreen(
                        allBills = allBills,
                        onCustomerClick = { viewModel.openCustomerHistory(it) },
                        onToggleHandedOver = { bill, checked -> viewModel.toggleHandedOver(bill, checked) },
                        onEditBill = { viewModel.startEditBill(it) },
                        onDeleteBill = { pendingDeleteBill = it }
                    )

                    AppScreen.OFFICE_HANDOVER -> OfficeHandoverScreen(
                        selectedDate = selectedHandoverDate,
                        allBills = allBills,
                        onDateChanged = { viewModel.setHandoverDate(it) },
                        onToggleHandedOver = { bill, checked -> viewModel.toggleHandedOver(bill, checked) },
                        onMarkAllForDate = { dateKey, handed -> viewModel.markAllForDateHandedOver(dateKey, handed) },
                        onCustomerClick = { viewModel.openCustomerHistory(it) }
                    )

                    AppScreen.PDF_REPORTS -> PdfReportsScreen(
                        allBills = allBills,
                        dailyDate = selectedDailyDate,
                        monthYear = selectedMonthYear,
                        onDailyDateChange = { viewModel.setDailyDate(it) },
                        onShiftMonth = { viewModel.shiftMonth(it) },
                        onSaveDailyPdf = ::triggerSaveDailyPdf,
                        onShareDailyPdf = ::triggerShareDailyPdf,
                        onSaveMonthlyPdf = ::triggerSaveMonthlyPdf,
                        onShareMonthlyPdf = ::triggerShareMonthlyPdf,
                        onExportCsvSave = {
                            pendingSaveAction = PendingSaveAction.CsvExport
                            createCsvLauncher.launch("BillCollect_Export_${FormatUtils.todayDateKey()}.csv")
                        },
                        onExportCsvShare = { triggerShareCsv() }
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        settings = securitySettings,
                        totalBillsCount = allBills.size,
                        totalCustomersCount = allCustomers.size,
                        onSetAutoLock = { mins, isCustom -> viewModel.setAutoLockMinutes(mins, isCustom) },
                        onToggleBiometric = { viewModel.setBiometricEnabled(it) },
                        onToggleDarkTheme = { viewModel.setDarkTheme(it) },
                        onChangePin = { old, new, cb -> viewModel.changePin(old, new, cb) },
                        onLockNow = { viewModel.lockNow() },
                        onBackupJson = {
                            pendingSaveAction = PendingSaveAction.JsonBackup
                            createJsonLauncher.launch("BillCollect_Backup_${FormatUtils.todayDateKey()}.json")
                        },
                        onRestoreJson = {
                            openJsonLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        onExportCsv = {
                            pendingSaveAction = PendingSaveAction.CsvExport
                            createCsvLauncher.launch("BillCollect_Export_${FormatUtils.todayDateKey()}.csv")
                        }
                    )
                }
            }
        }
    }

    // Delete Confirmation Popup (exact Bengali text)
    val billToDelete = pendingDeleteBill
    if (billToDelete != null) {
        DeleteBillConfirmDialog(
            bill = billToDelete,
            onDismiss = { pendingDeleteBill = null },
            onConfirm = {
                viewModel.deleteBill(billToDelete)
                pendingDeleteBill = null
            }
        )
    }
}
