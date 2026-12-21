package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppConstants
import com.example.core.FormatUtils
import com.example.data.BillEntity
import com.example.ui.components.BillCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SummaryMiniTile
import com.example.ui.components.showNativeDatePicker
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearlyHistoryScreen(
    allBills: List<BillEntity>,
    onCustomerClick: (String) -> Unit,
    onToggleHandedOver: (BillEntity, Boolean) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedYear by remember { mutableIntStateOf(FormatUtils.currentYear()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedAddress by remember { mutableStateOf("সব ঠিকানা (All)") }
    var selectedMonth by remember { mutableIntStateOf(0) } // 0 = All Months
    var selectedDate by remember { mutableStateOf<String?>(null) }

    var addressExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }

    val filteredBills = remember(allBills, selectedYear, searchQuery, selectedAddress, selectedMonth, selectedDate) {
        val q = searchQuery.trim()
        allBills.filter { bill ->
            val matchYear = bill.billingYear == selectedYear
            val matchQuery = q.isEmpty() ||
                bill.customerId.contains(q, ignoreCase = true) ||
                bill.customerName.contains(q, ignoreCase = true)
            val matchAddress = selectedAddress == "সব ঠিকানা (All)" || bill.address == selectedAddress
            val matchMonth = selectedMonth == 0 ||
                bill.billingMonth == FormatUtils.formatMonthKey(selectedYear, selectedMonth)
            val matchDate = selectedDate == null || bill.collectionDate == selectedDate
            matchYear && matchQuery && matchAddress && matchMonth && matchDate
        }
    }

    val totalAmount = remember(filteredBills) { filteredBills.sumOf { it.billAmount } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Year Selector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { selectedYear -= 1 },
                        modifier = Modifier.testTag("prev_year_button")
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous Year", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "বছর: ${FormatUtils.toBengaliDigits(selectedYear.toString())} ($selectedYear)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "বার্ষিক হিসাব ও অ্যাডভান্স সার্চ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { selectedYear += 1 },
                        modifier = Modifier.testTag("next_year_button")
                    ) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next Year", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Multi-criteria Search & Filter Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Customer ID বা নাম (আংশিক বা সম্পূর্ণ)") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("yearly_search_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Address filter
                        ExposedDropdownMenuBox(
                            expanded = addressExpanded,
                            onExpandedChange = { addressExpanded = !addressExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedAddress,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("ঠিকানা") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = addressExpanded) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = addressExpanded,
                                onDismissRequest = { addressExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("সব ঠিকানা (All)") },
                                    onClick = {
                                        selectedAddress = "সব ঠিকানা (All)"
                                        addressExpanded = false
                                    }
                                )
                                AppConstants.ADDRESSES.forEach { addr ->
                                    DropdownMenuItem(
                                        text = { Text(addr) },
                                        onClick = {
                                            selectedAddress = addr
                                            addressExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Month filter
                        ExposedDropdownMenuBox(
                            expanded = monthExpanded,
                            onExpandedChange = { monthExpanded = !monthExpanded },
                            modifier = Modifier.weight(0.85f)
                        ) {
                            OutlinedTextField(
                                value = if (selectedMonth == 0) "সব মাস"
                                else AppConstants.BENGALI_MONTHS[selectedMonth - 1],
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("মাস") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = monthExpanded,
                                onDismissRequest = { monthExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("সব মাস (All)") },
                                    onClick = {
                                        selectedMonth = 0
                                        monthExpanded = false
                                    }
                                )
                                AppConstants.BENGALI_MONTHS.forEachIndexed { idx, name ->
                                    DropdownMenuItem(
                                        text = { Text(name) },
                                        onClick = {
                                            selectedMonth = idx + 1
                                            monthExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    showNativeDatePicker(context, selectedDate ?: FormatUtils.todayDateKey()) { picked ->
                                        selectedDate = picked
                                        selectedYear = FormatUtils.yearFromDateKey(picked)
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = selectedDate?.let { FormatUtils.displayDateBn(it) } ?: "নির্দিষ্ট তারিখ নির্বাচন",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        if (selectedDate != null || selectedAddress != "সব ঠিকানা (All)" || selectedMonth != 0 || searchQuery.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedAddress = "সব ঠিকানা (All)"
                                    selectedMonth = 0
                                    selectedDate = null
                                }
                            ) {
                                Text("Reset")
                            }
                        }
                    }
                }
            }
        }

        // Totals Row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryMiniTile(
                    label = "পাওয়া বিল",
                    value = "${filteredBills.size} টি",
                    accentColor = NavyPrimary,
                    containerColor = SkyLight,
                    modifier = Modifier.weight(1f)
                )
                SummaryMiniTile(
                    label = "মোট সংগ্রহ",
                    value = FormatUtils.formatTaka(totalAmount),
                    accentColor = StatusPaid,
                    containerColor = StatusPaidBg,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (filteredBills.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "কোনো রেকর্ড পাওয়া যায়নি",
                    subtitle = "ফিল্টার পরিবর্তন করে অথবা অন্য বছর/মাস নির্বাচন করে চেষ্টা করুন।",
                    icon = Icons.Outlined.HistoryEdu
                )
            }
        } else {
            items(filteredBills, key = { it.id }) { bill ->
                BillCard(
                    bill = bill,
                    onCustomerClick = { onCustomerClick(bill.customerId) },
                    onToggleHandedOver = { checked -> onToggleHandedOver(bill, checked) },
                    onEditClick = { onEditBill(bill) },
                    onDeleteClick = { onDeleteBill(bill) }
                )
            }
        }
    }
}
