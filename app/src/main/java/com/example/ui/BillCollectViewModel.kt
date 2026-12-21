package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.FormatUtils
import com.example.data.AuditLogEntity
import com.example.data.BackupPayload
import com.example.data.BillEntity
import com.example.data.BillRepository
import com.example.data.CustomerEntity
import com.example.security.SecurityPreferences
import com.example.security.SecuritySettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen(val titleBn: String, val titleEn: String) {
    DASHBOARD("ড্যাশবোর্ড", "Dashboard"),
    NEW_BILL("নতুন বিল সংগ্রহ", "New Bill Collection"),
    ALL_BILLS("সকল বিল", "All Bills"),
    DAILY_REPORT("দৈনিক রিপোর্ট", "Daily Report"),
    MONTHLY_REPORT("মাসিক রিপোর্ট", "Monthly Report"),
    CUSTOMER_HISTORY("গ্রাহকের ইতিহাস", "Customer History"),
    YEARLY_HISTORY("বার্ষিক ইতিহাস", "Yearly History"),
    OFFICE_HANDOVER("অফিসে জমা", "Office Handover"),
    PDF_REPORTS("PDF রিপোর্ট", "PDF Reports"),
    SETTINGS("সেটিংস", "Settings")
}

data class DashboardStats(
    val todayTotal: Int = 0,
    val monthTotal: Int = 0,
    val todayCustomersCount: Int = 0,
    val monthBillsCount: Int = 0,
    val todayHandedOverAmount: Int = 0,
    val todayPendingAmount: Int = 0,
    val todayBillsCount: Int = 0,
    val todayHandedOverCount: Int = 0,
    val todayPendingCount: Int = 0,
    val monthHandedOverAmount: Int = 0,
    val monthPendingAmount: Int = 0,
    val totalCustomersSaved: Int = 0
)

data class MonthlyDaySummary(
    val day: Int,
    val dateKey: String,
    val totalAmount: Int,
    val billCount: Int,
    val customerCount: Int
)

sealed interface LockState {
    data object Loading : LockState
    data object SetupPin : LockState
    data object Locked : LockState
    data object Unlocked : LockState
}

class BillCollectViewModel(
    private val repository: BillRepository,
    private val securityPrefs: SecurityPreferences
) : ViewModel() {

    val allBills: StateFlow<List<BillEntity>> = repository.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomers: StateFlow<List<CustomerEntity>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val securitySettings: StateFlow<SecuritySettings> = securityPrefs.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SecuritySettings())

    val dashboardStats: StateFlow<DashboardStats> = combine(allBills, allCustomers) { bills, customers ->
        val today = FormatUtils.todayDateKey()
        val month = FormatUtils.currentMonthKey()
        val todayBills = bills.filter { it.collectionDate == today }
        val monthBills = bills.filter { it.billingMonth == month }
        val todayHanded = todayBills.filter { it.isHandedOver }
        val todayPending = todayBills.filter { !it.isHandedOver }
        val monthHanded = monthBills.filter { it.isHandedOver }.sumOf { it.billAmount }
        val monthTotal = monthBills.sumOf { it.billAmount }
        DashboardStats(
            todayTotal = todayBills.sumOf { it.billAmount },
            monthTotal = monthTotal,
            todayCustomersCount = todayBills.map { it.customerId }.distinct().size,
            monthBillsCount = monthBills.size,
            todayHandedOverAmount = todayHanded.sumOf { it.billAmount },
            todayPendingAmount = todayPending.sumOf { it.billAmount },
            todayBillsCount = todayBills.size,
            todayHandedOverCount = todayHanded.size,
            todayPendingCount = todayPending.size,
            monthHandedOverAmount = monthHanded,
            monthPendingAmount = monthTotal - monthHanded,
            totalCustomersSaved = customers.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedDailyDate = MutableStateFlow(FormatUtils.todayDateKey())
    val selectedDailyDate: StateFlow<String> = _selectedDailyDate.asStateFlow()

    private val _selectedHandoverDate = MutableStateFlow(FormatUtils.todayDateKey())
    val selectedHandoverDate: StateFlow<String> = _selectedHandoverDate.asStateFlow()

    private val _selectedMonthYear = MutableStateFlow(FormatUtils.currentYear() to FormatUtils.currentMonth())
    val selectedMonthYear: StateFlow<Pair<Int, Int>> = _selectedMonthYear.asStateFlow()

    private val _selectedCustomerHistoryId = MutableStateFlow<String?>(null)
    val selectedCustomerHistoryId: StateFlow<String?> = _selectedCustomerHistoryId.asStateFlow()

    private val _editingBill = MutableStateFlow<BillEntity?>(null)
    val editingBill: StateFlow<BillEntity?> = _editingBill.asStateFlow()

    private val _lockState = MutableStateFlow<LockState>(LockState.Loading)
    val lockState: StateFlow<LockState> = _lockState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var lastBackgroundTimestamp: Long = 0L

    init {
        viewModelScope.launch {
            securityPrefs.settings.collect { settings ->
                if (_lockState.value is LockState.Loading) {
                    _lockState.value = if (settings.isPinSet) LockState.Locked else LockState.SetupPin
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen != AppScreen.NEW_BILL) {
            _editingBill.value = null
        }
        _currentScreen.value = screen
        touchUserActivity()
    }

    fun openCustomerHistory(customerId: String) {
        _selectedCustomerHistoryId.value = customerId
        _currentScreen.value = AppScreen.CUSTOMER_HISTORY
        touchUserActivity()
    }

    fun clearSelectedCustomerHistory() {
        _selectedCustomerHistoryId.value = null
    }

    fun openDailyReportForDate(dateKey: String) {
        _selectedDailyDate.value = dateKey
        _currentScreen.value = AppScreen.DAILY_REPORT
        touchUserActivity()
    }

    fun setDailyDate(dateKey: String) {
        _selectedDailyDate.value = dateKey
        touchUserActivity()
    }

    fun setHandoverDate(dateKey: String) {
        _selectedHandoverDate.value = dateKey
        touchUserActivity()
    }

    fun shiftMonth(delta: Int) {
        val (y, m) = _selectedMonthYear.value
        val totalMonths = y * 12 + (m - 1) + delta
        val newY = totalMonths / 12
        val newM = (totalMonths % 12) + 1
        _selectedMonthYear.value = newY to newM
        touchUserActivity()
    }

    fun setMonthYear(year: Int, month: Int) {
        _selectedMonthYear.value = year to month.coerceIn(1, 12)
        touchUserActivity()
    }

    fun startEditBill(bill: BillEntity) {
        _editingBill.value = bill
        _currentScreen.value = AppScreen.NEW_BILL
        touchUserActivity()
    }

    fun cancelEditBill() {
        _editingBill.value = null
    }

    suspend fun findCustomerById(customerId: String): CustomerEntity? =
        repository.getCustomer(customerId)

    suspend fun isDuplicateForMonth(customerId: String, dateKey: String): Boolean =
        repository.checkDuplicateForMonth(customerId, dateKey)

    fun saveNewBill(
        customerId: String,
        customerName: String,
        address: String,
        amount: Int,
        isPreviousPaid: Boolean,
        collectionDate: String,
        isDuplicate: Boolean,
        notes: String = "",
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveNewBill(
                customerId = customerId,
                customerName = customerName,
                address = address,
                amount = amount,
                isPreviousPaid = isPreviousPaid,
                collectionDate = collectionDate,
                isDuplicate = isDuplicate,
                notes = notes
            )
            emitMessage("বিল সফলভাবে সংরক্ষিত হয়েছে ($customerId — ${FormatUtils.formatTaka(amount)})")
            touchUserActivity()
            onDone()
        }
    }

    fun saveEditedBill(
        original: BillEntity,
        newCustomerId: String,
        newCustomerName: String,
        newAddress: String,
        newAmount: Int,
        newIsPreviousPaid: Boolean,
        newCollectionDate: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.editBill(
                original = original,
                newCustomerId = newCustomerId,
                newCustomerName = newCustomerName,
                newAddress = newAddress,
                newAmount = newAmount,
                newIsPreviousPaid = newIsPreviousPaid,
                newCollectionDate = newCollectionDate,
                updateCustomerProfile = true
            )
            _editingBill.value = null
            emitMessage("বিল আপডেট করা হয়েছে এবং Edit History সংরক্ষিত হয়েছে")
            touchUserActivity()
            onDone()
        }
    }

    fun deleteBill(bill: BillEntity) {
        viewModelScope.launch {
            repository.deleteBillWithAudit(bill)
            emitMessage("বিল মুছে ফেলা হয়েছে (Audit History-তে সংরক্ষিত আছে)")
            touchUserActivity()
        }
    }

    fun toggleHandedOver(bill: BillEntity, handedOver: Boolean) {
        viewModelScope.launch {
            repository.toggleHandedOver(bill.id, handedOver)
            touchUserActivity()
        }
    }

    fun markAllForDateHandedOver(dateKey: String, handedOver: Boolean) {
        viewModelScope.launch {
            repository.markAllForDateHandedOver(dateKey, handedOver)
            emitMessage(
                if (handedOver) "সব বিল অফিসে জমা হিসেবে চিহ্নিত হয়েছে"
                else "সব বিল বাকি হিসেবে চিহ্নিত হয়েছে"
            )
            touchUserActivity()
        }
    }

    // --- Backup & Restore ---
    suspend fun getBackupPayload(): BackupPayload = repository.getBackupSnapshot()

    suspend fun getAllBillsOnce(): List<BillEntity> = repository.getAllBillsOnce()

    fun restoreBackup(payload: BackupPayload) {
        viewModelScope.launch {
            repository.restoreSnapshot(payload)
            emitMessage("ব্যাকআপ সফলভাবে রিস্টোর হয়েছে (${payload.bills.size} টি বিল)")
        }
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    // --- Security / PIN / Auto-Lock ---
    fun setupInitialPin(pin: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            securityPrefs.savePin(pin)
            securityPrefs.updateLastActive()
            _lockState.value = LockState.Unlocked
            emitMessage("PIN সফলভাবে সেট করা হয়েছে")
            onComplete()
        }
    }

    fun verifyAndUnlock(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = securityPrefs.verifyPin(pin)
            if (ok) {
                securityPrefs.updateLastActive()
                _lockState.value = LockState.Unlocked
            }
            onResult(ok)
        }
    }

    fun unlockWithBiometric() {
        viewModelScope.launch {
            securityPrefs.updateLastActive()
            _lockState.value = LockState.Unlocked
        }
    }

    fun changePin(oldPin: String, newPin: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (!securityPrefs.verifyPin(oldPin)) {
                onResult(false, "বর্তমান PIN সঠিক নয়")
                return@launch
            }
            securityPrefs.savePin(newPin)
            emitMessage("PIN সফলভাবে পরিবর্তন করা হয়েছে")
            onResult(true, "PIN সফলভাবে পরিবর্তন করা হয়েছে")
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            securityPrefs.setBiometricEnabled(enabled)
            emitMessage(if (enabled) "Fingerprint আনলক চালু হয়েছে" else "Fingerprint আনলক বন্ধ হয়েছে")
        }
    }

    fun setAutoLockMinutes(minutes: Int, isCustom: Boolean) {
        viewModelScope.launch {
            securityPrefs.setAutoLockMinutes(minutes, isCustom)
            emitMessage("Auto Lock সময় সেট হয়েছে: $minutes মিনিট")
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            securityPrefs.setDarkTheme(enabled)
        }
    }

    fun lockNow() {
        if (securitySettings.value.isPinSet) {
            _lockState.value = LockState.Locked
        }
    }

    fun touchUserActivity() {
        if (_lockState.value is LockState.Unlocked) {
            viewModelScope.launch {
                securityPrefs.updateLastActive()
            }
        }
    }

    fun onAppBackgrounded() {
        lastBackgroundTimestamp = System.currentTimeMillis()
        if (_lockState.value is LockState.Unlocked) {
            viewModelScope.launch {
                securityPrefs.updateLastActive(lastBackgroundTimestamp)
            }
        }
    }

    fun onAppForegrounded() {
        viewModelScope.launch {
            if (_lockState.value is LockState.Unlocked) {
                val shouldLock = securityPrefs.shouldAutoLockNow()
                if (shouldLock) {
                    _lockState.value = LockState.Locked
                } else {
                    securityPrefs.updateLastActive()
                }
            }
        }
    }

    fun buildMonthlyDaySummaries(bills: List<BillEntity>, year: Int, month: Int): List<MonthlyDaySummary> {
        val monthKey = FormatUtils.formatMonthKey(year, month)
        val monthBills = bills.filter { it.billingMonth == monthKey }
        val byDate = monthBills.groupBy { it.collectionDate }
        val maxDays = FormatUtils.daysInMonth(year, month)
        return (1..maxDays).map { day ->
            val key = FormatUtils.formatDateKey(year, month, day)
            val list = byDate[key].orEmpty()
            MonthlyDaySummary(
                day = day,
                dateKey = key,
                totalAmount = list.sumOf { it.billAmount },
                billCount = list.size,
                customerCount = list.map { it.customerId }.distinct().size
            )
        }
    }

    companion object {
        fun factory(
            repository: BillRepository,
            securityPrefs: SecurityPreferences
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BillCollectViewModel(repository, securityPrefs) as T
            }
        }
    }
}
