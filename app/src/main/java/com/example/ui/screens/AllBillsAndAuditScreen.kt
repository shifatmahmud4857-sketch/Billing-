package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.data.AuditLogEntity
import com.example.data.BillEntity
import com.example.ui.components.BillCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SummaryMiniTile
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidBg
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBg

@Composable
fun AllBillsAndAuditScreen(
    allBills: List<BillEntity>,
    auditLogs: List<AuditLogEntity>,
    onCustomerClick: (String) -> Unit,
    onToggleHandedOver: (BillEntity, Boolean) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit,
    onAddBillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredBills = remember(allBills, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allBills
        else allBills.filter {
            it.customerId.contains(q, ignoreCase = true) ||
                it.customerName.contains(q, ignoreCase = true) ||
                it.address.contains(q, ignoreCase = true) ||
                it.collectionDate.contains(q, ignoreCase = true)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("সকল বিল (${allBills.size})") },
                modifier = Modifier.testTag("tab_all_bills")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Edit/Delete History (${auditLogs.size})") },
                modifier = Modifier.testTag("tab_audit_history")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ID, নাম, ঠিকানা বা তারিখ দিয়ে খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("all_bills_search_input")
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryMiniTile(
                            label = "মোট বিল",
                            value = "${filteredBills.size} টি",
                            accentColor = NavyPrimary,
                            containerColor = SkyLight,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "মোট পরিমাণ",
                            value = FormatUtils.formatTaka(filteredBills.sumOf { it.billAmount }),
                            accentColor = StatusPaid,
                            containerColor = StatusPaidBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (filteredBills.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = if (searchQuery.isNotEmpty()) "কোনো বিল পাওয়া যায়নি" else "কোনো বিল সংরক্ষিত নেই",
                            subtitle = if (searchQuery.isNotEmpty()) "অন্য কোনো শব্দ বা ID দিয়ে চেষ্টা করুন।"
                            else "নতুন বিল সংগ্রহ করলে এখানে তালিকা দেখা যাবে।",
                            icon = Icons.Outlined.ReceiptLong,
                            actionLabel = if (searchQuery.isEmpty()) "নতুন বিল যোগ করুন" else null,
                            onAction = if (searchQuery.isEmpty()) onAddBillClick else null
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
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (auditLogs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "কোনো Edit বা Delete History নেই",
                            subtitle = "কোনো বিল পরিবর্তন বা মুছে ফেলা হলে আগের ও নতুন তথ্যের তুলনা এখানে স্থায়ীভাবে সংরক্ষিত থাকবে।",
                            icon = Icons.Outlined.History
                        )
                    }
                } else {
                    items(auditLogs, key = { it.id }) { log ->
                        AuditLogCard(log = log)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogCard(log: AuditLogEntity) {
    val isDelete = log.action == "DELETE"
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isDelete) StatusDanger.copy(alpha = 0.35f) else StatusPending.copy(alpha = 0.35f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    label = if (isDelete) "DELETED (মুছে ফেলা হয়েছে)" else "EDITED (পরিবর্তন)",
                    fgColor = if (isDelete) StatusDanger else StatusPending,
                    bgColor = if (isDelete) StatusDangerBg else StatusPendingBg
                )
                Text(
                    text = FormatUtils.displayTimestamp(log.changedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isDelete) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StatusDangerBg.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "মুছে ফেলা বিলের তথ্য:",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusDanger,
                            fontWeight = FontWeight.Bold
                        )
                        Text("${log.oldCustomerId} — ${log.oldCustomerName}", style = MaterialTheme.typography.bodyMedium)
                        Text("${log.oldAddress} • ${FormatUtils.formatTaka(log.oldBillAmount)}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "তারিখ: ${log.oldCollectionDate} • Prev Pay: ${if (log.oldIsPreviousPaid) "Paid" else "Not Paid"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "আগের তথ্য (Old)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            Text(log.oldCustomerId, style = MaterialTheme.typography.labelLarge)
                            Text(log.oldCustomerName, style = MaterialTheme.typography.bodySmall)
                            Text(log.oldAddress, style = MaterialTheme.typography.bodySmall)
                            Text(FormatUtils.formatTaka(log.oldBillAmount), style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (log.oldIsPreviousPaid) "Paid" else "Not Paid",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(log.oldCollectionDate, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusPaidBg.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "নতুন তথ্য (New)",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusPaid,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            Text(log.newCustomerId.orEmpty(), style = MaterialTheme.typography.labelLarge)
                            Text(log.newCustomerName.orEmpty(), style = MaterialTheme.typography.bodySmall)
                            Text(log.newAddress.orEmpty(), style = MaterialTheme.typography.bodySmall)
                            Text(
                                FormatUtils.formatTaka(log.newBillAmount ?: 0),
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusPaid
                            )
                            Text(
                                if (log.newIsPreviousPaid == true) "Paid" else "Not Paid",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(log.newCollectionDate.orEmpty(), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
